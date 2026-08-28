package sn.sunuxam.concours.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.sunuxam.concours.dto.auth.UserDto;
import sn.sunuxam.concours.dto.dashboard.DashboardStatsDto;
import sn.sunuxam.concours.model.Role;
import sn.sunuxam.concours.model.User;
import sn.sunuxam.concours.repository.UserRepository;
import sn.sunuxam.concours.service.DashboardService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@Tag(name = "Administration", description = "Dashboard analytique et gestion des utilisateurs")
public class AdminController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard/stats")
    @Operation(summary = "Récupérer les statistiques globales pour le tableau de bord")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping("/users")
    @Operation(summary = "Lister tous les utilisateurs (Candidats et Admins)")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll().stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList()));
    }

    @PatchMapping("/users/{id}/toggle-active")
    @Operation(summary = "Activer ou désactiver un compte utilisateur")
    public ResponseEntity<UserDto> toggleUserActive(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        user.setActive(user.getActive() == null || !user.getActive());
        return ResponseEntity.ok(UserDto.fromEntity(userRepository.save(user)));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Supprimer un compte utilisateur")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé avec succès"));
    }
}
