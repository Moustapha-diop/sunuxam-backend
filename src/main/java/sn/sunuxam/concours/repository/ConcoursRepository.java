package sn.sunuxam.concours.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sn.sunuxam.concours.model.Concours;
import sn.sunuxam.concours.model.StatutConcours;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ConcoursRepository extends JpaRepository<Concours, Long> {
    List<Concours> findByStatut(StatutConcours statut);

    @Query("SELECT c FROM Concours c WHERE c.statut = 'OUVERT' AND c.dateCloture >= :today ORDER BY c.dateCloture ASC")
    List<Concours> findActiveConcours(LocalDate today);

    long countByStatut(StatutConcours statut);
}
