package sn.sunuxam.concours.dto.concours;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EpreuveRequest {
    private Long id;

    @NotBlank(message = "L'intitulé de l'épreuve est obligatoire")
    private String intitule;

    @NotNull(message = "Le coefficient est obligatoire")
    private Double coefficient;

    private Integer dureeMinutes;
    private Double noteEliminatoire;
    private String description;
}
