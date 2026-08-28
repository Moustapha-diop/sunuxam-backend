package sn.sunuxam.concours.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "candidatures", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "concours_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_dossier", nullable = false, unique = true)
    private String numeroDossier;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password", "authorities"})
    private User candidat;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "concours_id", nullable = false)
    @JsonIgnoreProperties({"candidatures"})
    private Concours concours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    @Column(name = "commentaire_admin", columnDefinition = "TEXT")
    private String commentaireAdmin;

    @Column(name = "date_depot", updatable = false)
    private LocalDateTime dateDepot;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "moyenne_generale")
    private Double moyenneGenerale;

    @Column(name = "rang_classement")
    private Integer rang;

    @OneToMany(mappedBy = "candidature", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnoreProperties("candidature")
    @Builder.Default
    private List<PieceJointe> piecesJointes = new ArrayList<>();

    @OneToMany(mappedBy = "candidature", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnoreProperties("candidature")
    @Builder.Default
    private List<Note> notes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.dateDepot = LocalDateTime.now();
        if (this.statut == null) {
            this.statut = StatutCandidature.EN_ATTENTE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }
}
