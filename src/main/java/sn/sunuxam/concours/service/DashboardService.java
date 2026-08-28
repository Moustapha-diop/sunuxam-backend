package sn.sunuxam.concours.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.sunuxam.concours.dto.dashboard.DashboardStatsDto;
import sn.sunuxam.concours.model.Role;
import sn.sunuxam.concours.model.StatutCandidature;
import sn.sunuxam.concours.model.StatutConcours;
import sn.sunuxam.concours.repository.CandidatureRepository;
import sn.sunuxam.concours.repository.ConcoursRepository;
import sn.sunuxam.concours.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final ConcoursRepository concoursRepository;
    private final CandidatureRepository candidatureRepository;
    private final UserRepository userRepository;

    public DashboardStatsDto getDashboardStats() {
        long totalConcours = concoursRepository.count();
        long concoursOuverts = concoursRepository.countByStatut(StatutConcours.OUVERT);
        long totalCandidatures = candidatureRepository.count();
        long candidaturesEnAttente = candidatureRepository.countByStatut(StatutCandidature.EN_ATTENTE);
        long candidaturesValidees = candidatureRepository.countByStatut(StatutCandidature.DOSSIER_VALIDE);
        long candidaturesAdmis = candidatureRepository.countByStatut(StatutCandidature.ADMIS);
        long totalCandidats = userRepository.countByRole(Role.ROLE_CANDIDAT);

        Map<String, Long> statuts = new HashMap<>();
        for (StatutCandidature sc : StatutCandidature.values()) {
            statuts.put(sc.name(), candidatureRepository.countByStatut(sc));
        }

        Map<String, Long> parConcours = new HashMap<>();
        concoursRepository.findAll().forEach(c -> {
            parConcours.put(c.getTitre(), (long) (c.getCandidatures() != null ? c.getCandidatures().size() : 0));
        });

        return DashboardStatsDto.builder()
                .totalConcours(totalConcours)
                .concoursOuverts(concoursOuverts)
                .totalCandidatures(totalCandidatures)
                .candidaturesEnAttente(candidaturesEnAttente)
                .candidaturesValidees(candidaturesValidees)
                .candidaturesAdmis(candidaturesAdmis)
                .totalCandidatsInscrits(totalCandidats)
                .candidaturesParStatut(statuts)
                .candidaturesParConcours(parConcours)
                .build();
    }
}
