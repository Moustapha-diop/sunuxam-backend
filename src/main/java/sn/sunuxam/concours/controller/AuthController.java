package sn.sunuxam.concours.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import sn.sunuxam.concours.dto.auth.AuthResponse;
import sn.sunuxam.concours.dto.auth.LoginRequest;
import sn.sunuxam.concours.dto.auth.RegisterRequest;
import sn.sunuxam.concours.dto.auth.UserDto;
import sn.sunuxam.concours.model.User;
import sn.sunuxam.concours.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Endpoints d'inscription, de connexion et profil utilisateur")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Inscription d'un candidat ou d'un administrateur")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion sécurisée avec génération de token JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Récupérer le profil de l'utilisateur connecté")
    public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails instanceof User) {
            return ResponseEntity.ok(UserDto.fromEntity((User) userDetails));
        }
        return ResponseEntity.badRequest().build();
    }
}
