package sn.sunuxam.concours.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"candidature_id", "epreuve_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidature_id", nullable = false)
    @JsonIgnoreProperties({"notes", "piecesJointes", "candidat", "concours"})
    private Candidature candidature;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "epreuve_id", nullable = false)
    @JsonIgnoreProperties("concours")
    private Epreuve epreuve;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    @Column(nullable = false)
    private Double valeur;

    private String appreciation;

    @Column(name = "date_saisie")
    private LocalDateTime dateSaisie;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.dateSaisie = LocalDateTime.now();
    }
}
