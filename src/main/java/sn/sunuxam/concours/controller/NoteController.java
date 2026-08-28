package sn.sunuxam.concours.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.sunuxam.concours.dto.note.DeliberationRequest;
import sn.sunuxam.concours.dto.note.DeliberationResponse;
import sn.sunuxam.concours.dto.note.SaisieNotesBatchRequest;
import sn.sunuxam.concours.service.NoteService;

import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@Tag(name = "Notes & Délibération", description = "Saisie sécurisée des notes, calcul des moyennes et publication des résultats")
public class NoteController {

    private final NoteService noteService;

    @PostMapping("/batch")
    @Operation(summary = "Saisie ou mise à jour en lot des notes par épreuve (Admin)")
    public ResponseEntity<Map<String, String>> enregistrerNotes(@Valid @RequestBody SaisieNotesBatchRequest request) {
        noteService.enregistrerNotes(request);
        return ResponseEntity.ok(Map.of("message", "Notes enregistrées avec succès"));
    }

    @PostMapping("/deliberation")
    @Operation(summary = "Lancer la délibération automatique (calcul des moyennes, classements et attribution des statuts)")
    public ResponseEntity<DeliberationResponse> deliberer(@Valid @RequestBody DeliberationRequest request) {
        return ResponseEntity.ok(noteService.delibererConcours(request));
    }

    @PostMapping("/publier/{concoursId}")
    @Operation(summary = "Publication unique des résultats d'un concours pour les rendre visibles aux candidats")
    public ResponseEntity<Map<String, String>> publierResultats(@PathVariable Long concoursId) {
        noteService.publierResultats(concoursId);
        return ResponseEntity.ok(Map.of("message", "Les résultats du concours ont été publiés avec succès."));
    }
}
