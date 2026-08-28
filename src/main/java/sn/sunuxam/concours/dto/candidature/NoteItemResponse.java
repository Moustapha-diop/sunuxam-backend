package sn.sunuxam.concours.dto.candidature;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.model.Note;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteItemResponse {
    private Long id;
    private Long epreuveId;
    private String epreuveIntitule;
    private Double coefficient;
    private Double valeur;
    private String appreciation;
    private LocalDateTime dateSaisie;

    public static NoteItemResponse fromEntity(Note n) {
        if (n == null) return null;
        return NoteItemResponse.builder()
                .id(n.getId())
                .epreuveId(n.getEpreuve() != null ? n.getEpreuve().getId() : null)
                .epreuveIntitule(n.getEpreuve() != null ? n.getEpreuve().getIntitule() : null)
                .coefficient(n.getEpreuve() != null ? n.getEpreuve().getCoefficient() : 1.0)
                .valeur(n.getValeur())
                .appreciation(n.getAppreciation())
                .dateSaisie(n.getDateSaisie())
                .build();
    }
}
