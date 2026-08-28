package sn.sunuxam.concours.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.sunuxam.concours.dto.concours.ConcoursRequest;
import sn.sunuxam.concours.dto.concours.ConcoursResponse;
import sn.sunuxam.concours.service.ConcoursService;

import java.util.List;

@RestController
@RequestMapping("/api/concours")
@RequiredArgsConstructor
@Tag(name = "Concours", description = "Gestion et consultation des concours et épreuves")
public class ConcoursController {

    private final ConcoursService concoursService;

    @GetMapping
    @Operation(summary = "Lister tous les concours")
    public ResponseEntity<List<ConcoursResponse>> getAllConcours() {
        return ResponseEntity.ok(concoursService.getAllConcours());
    }

    @GetMapping("/active")
    @Operation(summary = "Lister les concours ouverts aux candidatures")
    public ResponseEntity<List<ConcoursResponse>> getActiveConcours() {
        return ResponseEntity.ok(concoursService.getActiveConcours());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter les détails d'un concours par son ID")
    public ResponseEntity<ConcoursResponse> getConcoursById(@PathVariable Long id) {
        return ResponseEntity.ok(concoursService.getConcoursById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau concours (Admin)")
    public ResponseEntity<ConcoursResponse> createConcours(@Valid @RequestBody ConcoursRequest request) {
        return new ResponseEntity<>(concoursService.createConcours(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un concours existant (Admin)")
    public ResponseEntity<ConcoursResponse> updateConcours(
            @PathVariable Long id,
            @Valid @RequestBody ConcoursRequest request
    ) {
        return ResponseEntity.ok(concoursService.updateConcours(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un concours (Admin)")
    public ResponseEntity<Void> deleteConcours(@PathVariable Long id) {
        concoursService.deleteConcours(id);
        return ResponseEntity.noContent().build();
    }
}
