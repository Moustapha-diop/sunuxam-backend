package sn.sunuxam.concours.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import sn.sunuxam.concours.dto.candidature.CandidatureResponse;
import sn.sunuxam.concours.dto.candidature.StatutUpdateRequest;
import sn.sunuxam.concours.model.*;
import sn.sunuxam.concours.repository.CandidatureRepository;
import sn.sunuxam.concours.repository.ConcoursRepository;
import sn.sunuxam.concours.repository.PieceJointeRepository;
import sn.sunuxam.concours.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final ConcoursRepository concoursRepository;
    private final UserRepository userRepository;
    private final PieceJointeRepository pieceJointeRepository;
    private final FileStorageService fileStorageService;

    public List<CandidatureResponse> getCandidaturesForUser(Long userId) {
        return candidatureRepository.findByCandidatId(userId).stream()
                .map(CandidatureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CandidatureResponse> getAllCandidatures() {
        return candidatureRepository.findAll().stream()
                .map(CandidatureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CandidatureResponse> getCandidaturesByConcours(Long concoursId) {
        return candidatureRepository.findByConcoursId(concoursId).stream()
                .map(CandidatureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public CandidatureResponse getCandidatureById(Long id) {
        Candidature candidature = candidatureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Candidature introuvable avec l'ID: " + id));
        return CandidatureResponse.fromEntity(candidature);
    }

    public CandidatureResponse getCandidatureByNumero(String numeroDossier) {
        Candidature candidature = candidatureRepository.findByNumeroDossier(numeroDossier)
                .orElseThrow(() -> new IllegalArgumentException("Dossier introuvable avec le numéro : " + numeroDossier));
        return CandidatureResponse.fromEntity(candidature);
    }

    @Transactional
    public CandidatureResponse createCandidature(
            Long userId,
            Long concoursId,
            MultipartFile cvFile,
            MultipartFile diplomeFile,
            MultipartFile photoFile,
            MultipartFile cniFile
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        Concours concours = concoursRepository.findById(concoursId)
                .orElseThrow(() -> new IllegalArgumentException("Concours introuvable"));

        if (candidatureRepository.existsByCandidatIdAndConcoursId(userId, concoursId)) {
            throw new IllegalArgumentException("Vous avez déjà déposé une candidature pour ce concours.");
        }

        if (concours.getDateCloture().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Les dépôts de candidatures pour ce concours sont clôturés.");
        }

        // Generate unique dossier number: SNX-{YEAR}-{CONCOURS_ID}-{RANDOM}
        String numeroDossier = String.format("SNX-%d-%03d-%s",
                LocalDate.now().getYear(),
                concoursId,
                UUID.randomUUID().toString().substring(0, 6).toUpperCase());

        Candidature candidature = Candidature.builder()
                .candidat(user)
                .concours(concours)
                .numeroDossier(numeroDossier)
                .statut(StatutCandidature.EN_ATTENTE)
                .build();

        Candidature savedCandidature = candidatureRepository.save(candidature);

        // Upload and attach files if provided
        attachFile(savedCandidature, cvFile, TypePiece.CV);
        attachFile(savedCandidature, diplomeFile, TypePiece.DIPLOME);
        attachFile(savedCandidature, photoFile, TypePiece.PHOTO);
        attachFile(savedCandidature, cniFile, TypePiece.CNI);

        return CandidatureResponse.fromEntity(candidatureRepository.findById(savedCandidature.getId()).orElse(savedCandidature));
    }

    private void attachFile(Candidature candidature, MultipartFile file, TypePiece typePiece) {
        if (file != null && !file.isEmpty()) {
            String storedFileName = fileStorageService.store(file);
            PieceJointe piece = PieceJointe.builder()
                    .candidature(candidature)
                    .typePiece(typePiece)
                    .nomFichier(storedFileName)
                    .nomOriginal(file.getOriginalFilename())
                    .urlFichier("/api/files/" + storedFileName)
                    .typeMime(file.getContentType())
                    .taille(file.getSize())
                    .build();
            pieceJointeRepository.save(piece);
            candidature.getPiecesJointes().add(piece);
        }
    }

    @Transactional
    public CandidatureResponse updateStatut(Long candidatureId, StatutUpdateRequest request) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new IllegalArgumentException("Candidature introuvable"));

        candidature.setStatut(request.getStatut());
        if (request.getCommentaire() != null) {
            candidature.setCommentaireAdmin(request.getCommentaire());
        }

        return CandidatureResponse.fromEntity(candidatureRepository.save(candidature));
    }
}
