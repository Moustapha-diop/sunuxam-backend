package sn.sunuxam.concours.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.sunuxam.concours.dto.concours.ConcoursRequest;
import sn.sunuxam.concours.dto.concours.ConcoursResponse;
import sn.sunuxam.concours.dto.concours.EpreuveRequest;
import sn.sunuxam.concours.model.Concours;
import sn.sunuxam.concours.model.Epreuve;
import sn.sunuxam.concours.model.StatutConcours;
import sn.sunuxam.concours.repository.ConcoursRepository;
import sn.sunuxam.concours.repository.EpreuveRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConcoursService {

    private final ConcoursRepository concoursRepository;
    private final EpreuveRepository epreuveRepository;

    public List<ConcoursResponse> getAllConcours() {
        return concoursRepository.findAll().stream()
                .map(ConcoursResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ConcoursResponse> getActiveConcours() {
        return concoursRepository.findActiveConcours(LocalDate.now()).stream()
                .map(ConcoursResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public ConcoursResponse getConcoursById(Long id) {
        Concours concours = concoursRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Concours introuvable avec l'ID: " + id));
        return ConcoursResponse.fromEntity(concours);
    }

    @Transactional
    public ConcoursResponse createConcours(ConcoursRequest request) {
        Concours concours = Concours.builder()
                .titre(request.getTitre())
                .description(request.getDescription())
                .conditions(request.getConditions())
                .filiere(request.getFiliere())
                .dateOuverture(request.getDateOuverture())
                .dateCloture(request.getDateCloture())
                .dateDeliberation(request.getDateDeliberation())
                .placesDisponibles(request.getPlacesDisponibles())
                .statut(request.getStatut() != null ? request.getStatut() : StatutConcours.OUVERT)
                .epreuves(new ArrayList<>())
                .build();

        if (request.getEpreuves() != null) {
            for (EpreuveRequest epReq : request.getEpreuves()) {
                Epreuve epreuve = Epreuve.builder()
                        .intitule(epReq.getIntitule())
                        .coefficient(epReq.getCoefficient())
                        .dureeMinutes(epReq.getDureeMinutes())
                        .noteEliminatoire(epReq.getNoteEliminatoire() != null ? epReq.getNoteEliminatoire() : 0.0)
                        .description(epReq.getDescription())
                        .concours(concours)
                        .build();
                concours.getEpreuves().add(epreuve);
            }
        }

        Concours saved = concoursRepository.save(concours);
        return ConcoursResponse.fromEntity(saved);
    }

    @Transactional
    public ConcoursResponse updateConcours(Long id, ConcoursRequest request) {
        Concours concours = concoursRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Concours introuvable avec l'ID: " + id));

        concours.setTitre(request.getTitre());
        concours.setDescription(request.getDescription());
        concours.setConditions(request.getConditions());
        concours.setFiliere(request.getFiliere());
        concours.setDateOuverture(request.getDateOuverture());
        concours.setDateCloture(request.getDateCloture());
        concours.setDateDeliberation(request.getDateDeliberation());
        concours.setPlacesDisponibles(request.getPlacesDisponibles());
        if (request.getStatut() != null) {
            concours.setStatut(request.getStatut());
        }

        if (request.getEpreuves() != null) {
            concours.getEpreuves().clear();
            for (EpreuveRequest epReq : request.getEpreuves()) {
                Epreuve epreuve = Epreuve.builder()
                        .intitule(epReq.getIntitule())
                        .coefficient(epReq.getCoefficient())
                        .dureeMinutes(epReq.getDureeMinutes())
                        .noteEliminatoire(epReq.getNoteEliminatoire() != null ? epReq.getNoteEliminatoire() : 0.0)
                        .description(epReq.getDescription())
                        .concours(concours)
                        .build();
                concours.getEpreuves().add(epreuve);
            }
        }

        Concours saved = concoursRepository.save(concours);
        return ConcoursResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteConcours(Long id) {
        if (!concoursRepository.existsById(id)) {
            throw new IllegalArgumentException("Concours introuvable avec l'ID: " + id);
        }
        concoursRepository.deleteById(id);
    }
}
