package sn.sunuxam.concours.dto.candidature;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.dto.auth.UserDto;
import sn.sunuxam.concours.dto.concours.ConcoursResponse;
import sn.sunuxam.concours.model.Candidature;
import sn.sunuxam.concours.model.StatutCandidature;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidatureResponse {
    private Long id;
    private String numeroDossier;
    private UserDto candidat;
    private ConcoursResponse concours;
    private StatutCandidature statut;
    private String commentaireAdmin;
    private LocalDateTime dateDepot;
    private LocalDateTime dateModification;
    private Double moyenneGenerale;
    private Integer rang;
    private List<PieceJointeResponse> piecesJointes;
    private List<NoteItemResponse> notes;

    public static CandidatureResponse fromEntity(Candidature c) {
        if (c == null) return null;
        return CandidatureResponse.builder()
                .id(c.getId())
                .numeroDossier(c.getNumeroDossier())
                .candidat(UserDto.fromEntity(c.getCandidat()))
                .concours(ConcoursResponse.fromEntity(c.getConcours()))
                .statut(c.getStatut())
                .commentaireAdmin(c.getCommentaireAdmin())
                .dateDepot(c.getDateDepot())
                .dateModification(c.getDateModification())
                .moyenneGenerale(c.getMoyenneGenerale())
                .rang(c.getRang())
                .piecesJointes(c.getPiecesJointes() != null
                        ? c.getPiecesJointes().stream().map(PieceJointeResponse::fromEntity).collect(Collectors.toList())
                        : Collections.emptyList())
                .notes(c.getNotes() != null
                        ? c.getNotes().stream().map(NoteItemResponse::fromEntity).collect(Collectors.toList())
                        : Collections.emptyList())
                .build();
    }
}
