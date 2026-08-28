package sn.sunuxam.concours.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalConcours;
    private long concoursOuverts;
    private long totalCandidatures;
    private long candidaturesEnAttente;
    private long candidaturesValidees;
    private long candidaturesAdmis;
    private long totalCandidatsInscrits;
    private Map<String, Long> candidaturesParStatut;
    private Map<String, Long> candidaturesParConcours;
}
