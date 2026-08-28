package sn.sunuxam.concours.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sn.sunuxam.concours.model.Candidature;
import sn.sunuxam.concours.model.StatutCandidature;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByCandidatId(Long userId);
    List<Candidature> findByConcoursId(Long concoursId);
    Optional<Candidature> findByNumeroDossier(String numeroDossier);
    boolean existsByCandidatIdAndConcoursId(Long userId, Long concoursId);
    List<Candidature> findByStatut(StatutCandidature statut);
    long countByStatut(StatutCandidature statut);

    @Query("SELECT c FROM Candidature c WHERE c.concours.id = :concoursId ORDER BY c.moyenneGenerale DESC NULLS LAST")
    List<Candidature> findByConcoursIdOrderByMoyenneDesc(Long concoursId);
}
