package sn.sunuxam.concours.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.sunuxam.concours.dto.candidature.CandidatureResponse;
import sn.sunuxam.concours.dto.note.DeliberationRequest;
import sn.sunuxam.concours.dto.note.DeliberationResponse;
import sn.sunuxam.concours.dto.note.NoteInputDto;
import sn.sunuxam.concours.dto.note.SaisieNotesBatchRequest;
import sn.sunuxam.concours.model.*;
import sn.sunuxam.concours.repository.CandidatureRepository;
import sn.sunuxam.concours.repository.ConcoursRepository;
import sn.sunuxam.concours.repository.EpreuveRepository;
import sn.sunuxam.concours.repository.NoteRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteService {

    private final NoteRepository noteRepository;
    private final CandidatureRepository candidatureRepository;
    private final EpreuveRepository epreuveRepository;
    private final ConcoursRepository concoursRepository;

    @Transactional
    public void enregistrerNotes(SaisieNotesBatchRequest request) {
        for (NoteInputDto dto : request.getNotes()) {
            Candidature candidature = candidatureRepository.findById(dto.getCandidatureId())
                    .orElseThrow(() -> new IllegalArgumentException("Candidature introuvable ID: " + dto.getCandidatureId()));

            Epreuve epreuve = epreuveRepository.findById(dto.getEpreuveId())
                    .orElseThrow(() -> new IllegalArgumentException("Épreuve introuvable ID: " + dto.getEpreuveId()));

            Optional<Note> existingNoteOpt = noteRepository.findByCandidatureIdAndEpreuveId(candidature.getId(), epreuve.getId());

            Note note;
            if (existingNoteOpt.isPresent()) {
                note = existingNoteOpt.get();
                note.setValeur(dto.getValeur());
                note.setAppreciation(dto.getAppreciation());
            } else {
                note = Note.builder()
                        .candidature(candidature)
                        .epreuve(epreuve)
                        .valeur(dto.getValeur())
                        .appreciation(dto.getAppreciation())
                        .build();
            }
            noteRepository.save(note);
        }

        // Recalculate average for affected candidatures
        Set<Long> candidatureIds = request.getNotes().stream()
                .map(NoteInputDto::getCandidatureId)
                .collect(Collectors.toSet());

        for (Long cId : candidatureIds) {
            calculerMoyenneCandidature(cId);
        }
    }

    @Transactional
    public Double calculerMoyenneCandidature(Long candidatureId) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature introuvable"));

        List<Note> notes = noteRepository.findByCandidatureId(candidatureId);
        if (notes.isEmpty()) {
            candidature.setMoyenneGenerale(null);
            candidatureRepository.save(candidature);
            return null;
        }

        double totalPoints = 0.0;
        double totalCoefficients = 0.0;

        for (Note n : notes) {
            double coeff = (n.getEpreuve() != null && n.getEpreuve().getCoefficient() != null)
                    ? n.getEpreuve().getCoefficient() : 1.0;
            totalPoints += (n.getValeur() * coeff);
            totalCoefficients += coeff;
        }

        if (totalCoefficients == 0.0) {
            candidature.setMoyenneGenerale(0.0);
        } else {
            double moyenne = totalPoints / totalCoefficients;
            BigDecimal bd = BigDecimal.valueOf(moyenne).setScale(2, RoundingMode.HALF_UP);
            candidature.setMoyenneGenerale(bd.doubleValue());
        }

        candidatureRepository.save(candidature);
        return candidature.getMoyenneGenerale();
    }

    @Transactional
    public DeliberationResponse delibererConcours(DeliberationRequest request) {
        Concours concours = concoursRepository.findById(request.getConcoursId())
                .orElseThrow(() -> new IllegalArgumentException("Concours introuvable"));

        List<Candidature> candidatures = candidatureRepository.findByConcoursId(concours.getId());
        List<Epreuve> epreuves = epreuveRepository.findByConcoursId(concours.getId());

        // Step 1: Ensure all averages are computed
        for (Candidature c : candidatures) {
            calculerMoyenneCandidature(c.getId());
        }

        // Refresh candidatures list
        candidatures = candidatureRepository.findByConcoursId(concours.getId());

        // Step 2: Sort descending by average
        candidatures.sort((c1, c2) -> {
            Double m1 = c1.getMoyenneGenerale() != null ? c1.getMoyenneGenerale() : -1.0;
            Double m2 = c2.getMoyenneGenerale() != null ? c2.getMoyenneGenerale() : -1.0;
            return m2.compareTo(m1);
        });

        int quotaAdmis = request.getQuotaAdmis() != null ? request.getQuotaAdmis()
                : (concours.getPlacesDisponibles() != null ? concours.getPlacesDisponibles() : 10);
        int quotaAttente = request.getQuotaListeAttente() != null ? request.getQuotaListeAttente() : 5;
        double seuilMin = request.getSeuilAdmission() != null ? request.getSeuilAdmission() : 10.0;

        int totalAdmis = 0;
        int totalListeAttente = 0;
        int totalAjournes = 0;

        int rank = 1;
        for (Candidature c : candidatures) {
            c.setRang(rank++);

            // Check eliminatory mark
            boolean hasEliminatory = false;
            for (Note n : c.getNotes()) {
                if (n.getEpreuve() != null && n.getEpreuve().getNoteEliminatoire() != null && n.getEpreuve().getNoteEliminatoire() > 0) {
                    if (n.getValeur() < n.getEpreuve().getNoteEliminatoire()) {
                        hasEliminatory = true;
                        break;
                    }
                }
            }

            Double moyenne = c.getMoyenneGenerale();

            if (moyenne == null || hasEliminatory || moyenne < seuilMin) {
                c.setStatut(StatutCandidature.AJOURNE);
                totalAjournes++;
            } else if (totalAdmis < quotaAdmis) {
                c.setStatut(StatutCandidature.ADMIS);
                totalAdmis++;
            } else if (totalListeAttente < quotaAttente) {
                c.setStatut(StatutCandidature.LISTE_ATTENTE);
                totalListeAttente++;
            } else {
                c.setStatut(StatutCandidature.AJOURNE);
                totalAjournes++;
            }

            candidatureRepository.save(c);
        }

        concours.setStatut(StatutConcours.EN_DELIBERATION);
        concoursRepository.save(concours);

        List<CandidatureResponse> classement = candidatures.stream()
                .map(CandidatureResponse::fromEntity)
                .collect(Collectors.toList());

        return DeliberationResponse.builder()
                .concoursId(concours.getId())
                .concoursTitre(concours.getTitre())
                .totalCandidatsEvalues(candidatures.size())
                .totalAdmis(totalAdmis)
                .totalListeAttente(totalListeAttente)
                .totalAjournes(totalAjournes)
                .classement(classement)
                .build();
    }

    @Transactional
    public Concours publierResultats(Long concoursId) {
        Concours concours = concoursRepository.findById(concoursId)
                .orElseThrow(() -> new IllegalArgumentException("Concours introuvable"));

        concours.setStatut(StatutConcours.RESULTATS_PUBLIES);
        return concoursRepository.save(concours);
    }
}
