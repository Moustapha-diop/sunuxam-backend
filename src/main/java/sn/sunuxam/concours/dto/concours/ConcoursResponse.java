package sn.sunuxam.concours.dto.concours;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.model.Concours;
import sn.sunuxam.concours.model.StatutConcours;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcoursResponse {
    private Long id;
    private String titre;
    private String description;
    private String conditions;
    private String filiere;
    private LocalDate dateOuverture;
    private LocalDate dateCloture;
    private LocalDate dateDeliberation;
    private Integer placesDisponibles;
    private StatutConcours statut;
    private List<EpreuveResponse> epreuves;
    private Integer nombreCandidatures;
    private LocalDateTime dateCreation;

    public static ConcoursResponse fromEntity(Concours c) {
        if (c == null) return null;
        return ConcoursResponse.builder()
                .id(c.getId())
                .titre(c.getTitre())
                .description(c.getDescription())
                .conditions(c.getConditions())
                .filiere(c.getFiliere())
                .dateOuverture(c.getDateOuverture())
                .dateCloture(c.getDateCloture())
                .dateDeliberation(c.getDateDeliberation())
                .placesDisponibles(c.getPlacesDisponibles())
                .statut(c.getStatut())
                .epreuves(c.getEpreuves() != null
                        ? c.getEpreuves().stream().map(EpreuveResponse::fromEntity).collect(Collectors.toList())
                        : Collections.emptyList())
                .nombreCandidatures(c.getCandidatures() != null ? c.getCandidatures().size() : 0)
                .dateCreation(c.getDateCreation())
                .build();
    }
}
