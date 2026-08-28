package sn.sunuxam.concours.dto.note;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.dto.candidature.CandidatureResponse;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliberationResponse {
    private Long concoursId;
    private String concoursTitre;
    private Integer totalCandidatsEvalues;
    private Integer totalAdmis;
    private Integer totalListeAttente;
    private Integer totalAjournes;
    private List<CandidatureResponse> classement;
}
