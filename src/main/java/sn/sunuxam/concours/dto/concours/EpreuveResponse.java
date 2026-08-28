package sn.sunuxam.concours.dto.concours;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.model.Epreuve;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EpreuveResponse {
    private Long id;
    private String intitule;
    private Double coefficient;
    private Integer dureeMinutes;
    private Double noteEliminatoire;
    private String description;

    public static EpreuveResponse fromEntity(Epreuve e) {
        if (e == null) return null;
        return EpreuveResponse.builder()
                .id(e.getId())
                .intitule(e.getIntitule())
                .coefficient(e.getCoefficient())
                .dureeMinutes(e.getDureeMinutes())
                .noteEliminatoire(e.getNoteEliminatoire())
                .description(e.getDescription())
                .build();
    }
}
