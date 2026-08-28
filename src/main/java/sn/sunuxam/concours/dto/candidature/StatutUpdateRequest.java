package sn.sunuxam.concours.dto.candidature;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import sn.sunuxam.concours.model.StatutCandidature;

@Data
public class StatutUpdateRequest {
    @NotNull(message = "Le statut est obligatoire")
    private StatutCandidature statut;

    private String commentaire;
}
