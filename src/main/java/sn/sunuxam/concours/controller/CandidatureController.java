package sn.sunuxam.concours.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sn.sunuxam.concours.dto.candidature.CandidatureResponse;
import sn.sunuxam.concours.dto.candidature.StatutUpdateRequest;
import sn.sunuxam.concours.model.Role;
import sn.sunuxam.concours.model.User;
import sn.sunuxam.concours.service.CandidatureService;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
@RequiredArgsConstructor
@Tag(name = "Candidatures", description = "Dépôt de dossier, suivi de statut et validation des candidatures")
public class CandidatureController {

    private final CandidatureService candidatureService;

    @GetMapping("/my")
    @Operation(summary = "Lister les candidatures du candidat connecté")
    public ResponseEntity<List<CandidatureResponse>> getMyCandidatures(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(candidatureService.getCandidaturesForUser(user.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Lister toutes les candidatures (Admin)")
    public ResponseEntity<List<CandidatureResponse>> getAllCandidatures() {
        return ResponseEntity.ok(candidatureService.getAllCandidatures());
    }

    @GetMapping("/concours/{concoursId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Lister les candidatures d'un concours spécifique (Admin)")
    public ResponseEntity<List<CandidatureResponse>> getCandidaturesByConcours(@PathVariable Long concoursId) {
        return ResponseEntity.ok(candidatureService.getCandidaturesByConcours(concoursId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter les détails d'une candidature par son ID")
    public ResponseEntity<CandidatureResponse> getCandidatureById(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        CandidatureResponse res = candidatureService.getCandidatureById(id);
        if (user.getRole() != Role.ROLE_ADMIN && !res.getCandidat().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(res);
    }

    @GetMapping("/public/suivi/{numeroDossier}")
    @Operation(summary = "Suivi public d'une candidature par numéro de dossier (Accessible sans login)")
    public ResponseEntity<CandidatureResponse> suiviPublicDossier(@PathVariable String numeroDossier) {
        return ResponseEntity.ok(candidatureService.getCandidatureByNumero(numeroDossier));
    }

    @GetMapping("/public/resultats/{concoursId}")
    @Operation(summary = "Résultats et délibérations publics d'un concours (Accessible sans login)")
    public ResponseEntity<List<CandidatureResponse>> getPublicResultatsByConcours(@PathVariable Long concoursId) {
        return ResponseEntity.ok(candidatureService.getCandidaturesByConcours(concoursId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Dépôt d'une candidature avec upload de pièces justificatives (CV, diplôme, photo, CNI)")
    public ResponseEntity<CandidatureResponse> postuler(
            @AuthenticationPrincipal User user,
            @RequestParam("concoursId") Long concoursId,
            @RequestParam(value = "cvFile", required = false) MultipartFile cvFile,
            @RequestParam(value = "diplomeFile", required = false) MultipartFile diplomeFile,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            @RequestParam(value = "cniFile", required = false) MultipartFile cniFile
    ) {
        CandidatureResponse created = candidatureService.createCandidature(
                user.getId(),
                concoursId,
                cvFile,
                diplomeFile,
                photoFile,
                cniFile
        );
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Valider/Rejeter ou changer le statut d'une candidature (Admin)")
    public ResponseEntity<CandidatureResponse> updateStatut(
            @PathVariable Long id,
            @Valid @RequestBody StatutUpdateRequest request
    ) {
        return ResponseEntity.ok(candidatureService.updateStatut(id, request));
    }
}
