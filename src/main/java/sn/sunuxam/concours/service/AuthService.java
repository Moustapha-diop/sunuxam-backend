package sn.sunuxam.concours.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.sunuxam.concours.dto.auth.AuthResponse;
import sn.sunuxam.concours.dto.auth.LoginRequest;
import sn.sunuxam.concours.dto.auth.RegisterRequest;
import sn.sunuxam.concours.model.Role;
import sn.sunuxam.concours.model.User;
import sn.sunuxam.concours.repository.UserRepository;
import sn.sunuxam.concours.security.JwtUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Un compte avec cette adresse email existe déjà.");
        }

        Role userRole = request.getRole() != null ? request.getRole() : Role.ROLE_CANDIDAT;

        User user = User.builder()
                .nom(request.getNom().trim())
                .prenom(request.getPrenom().trim())
                .email(request.getEmail().trim().toLowerCase())
                .telephone(request.getTelephone().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("id", savedUser.getId());
        extraClaims.put("role", savedUser.getRole().name());
        extraClaims.put("nom", savedUser.getNom());
        extraClaims.put("prenom", savedUser.getPrenom());

        String jwt = jwtUtils.generateToken(savedUser, extraClaims);

        return AuthResponse.builder()
                .token(jwt)
                .type("Bearer")
                .id(savedUser.getId())
                .nom(savedUser.getNom())
                .prenom(savedUser.getPrenom())
                .email(savedUser.getEmail())
                .telephone(savedUser.getTelephone())
                .role(savedUser.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Email ou mot de passe incorrect"));

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("id", user.getId());
        extraClaims.put("role", user.getRole().name());
        extraClaims.put("nom", user.getNom());
        extraClaims.put("prenom", user.getPrenom());

        String jwt = jwtUtils.generateToken(user, extraClaims);

        return AuthResponse.builder()
                .token(jwt)
                .type("Bearer")
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .role(user.getRole())
                .build();
    }
}
