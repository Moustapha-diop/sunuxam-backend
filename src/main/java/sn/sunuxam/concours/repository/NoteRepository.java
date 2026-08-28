package sn.sunuxam.concours.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.sunuxam.concours.model.Note;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByCandidatureId(Long candidatureId);
    Optional<Note> findByCandidatureIdAndEpreuveId(Long candidatureId, Long epreuveId);
}
