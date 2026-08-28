package sn.sunuxam.concours.dto.note;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeliberationRequest {
    @NotNull(message = "L'ID du concours est requis")
    private Long concoursId;

    private Integer quotaAdmis; // e.g. 10 admis
    private Integer quotaListeAttente; // e.g. 5 liste d'attente
    private Double seuilAdmission; // e.g. 12.0/20
}
