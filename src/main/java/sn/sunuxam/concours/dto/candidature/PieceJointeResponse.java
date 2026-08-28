package sn.sunuxam.concours.dto.candidature;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.model.PieceJointe;
import sn.sunuxam.concours.model.TypePiece;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PieceJointeResponse {
    private Long id;
    private TypePiece typePiece;
    private String nomFichier;
    private String nomOriginal;
    private String urlFichier;
    private String typeMime;
    private Long taille;
    private LocalDateTime dateUpload;

    public static PieceJointeResponse fromEntity(PieceJointe p) {
        if (p == null) return null;
        return PieceJointeResponse.builder()
                .id(p.getId())
                .typePiece(p.getTypePiece())
                .nomFichier(p.getNomFichier())
                .nomOriginal(p.getNomOriginal())
                .urlFichier(p.getUrlFichier())
                .typeMime(p.getTypeMime())
                .taille(p.getTaille())
                .dateUpload(p.getDateUpload())
                .build();
    }
}
