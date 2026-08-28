package sn.sunuxam.concours.dto.concours;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import sn.sunuxam.concours.model.StatutConcours;

import java.time.LocalDate;
import java.util.List;

@Data
public class ConcoursRequest {
    @NotBlank(message = "Le titre du concours est obligatoire")
    private String titre;

    private String description;
    private String conditions;
    private String filiere;

    @NotNull(message = "La date d'ouverture est obligatoire")
    private LocalDate dateOuverture;

    @NotNull(message = "La date de clôture est obligatoire")
    private LocalDate dateCloture;

    private LocalDate dateDeliberation;
    private Integer placesDisponibles;
    private StatutConcours statut;
    private List<EpreuveRequest> epreuves;
}
