package sn.sunuxam.concours.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "concours")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Concours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String conditions;

    @Column(name = "filiere_ou_departement")
    private String filiere;

    @NotNull
    @Column(name = "date_ouverture", nullable = false)
    private LocalDate dateOuverture;

    @NotNull
    @Column(name = "date_cloture", nullable = false)
    private LocalDate dateCloture;

    @Column(name = "date_deliberation")
    private LocalDate dateDeliberation;

    @Column(name = "places_disponibles")
    private Integer placesDisponibles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutConcours statut = StatutConcours.OUVERT;

    @OneToMany(mappedBy = "concours", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnoreProperties("concours")
    @Builder.Default
    private List<Epreuve> epreuves = new ArrayList<>();

    @OneToMany(mappedBy = "concours", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("concours")
    @Builder.Default
    private List<Candidature> candidatures = new ArrayList<>();

    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
        if (this.statut == null) {
            this.statut = StatutConcours.OUVERT;
        }
    }
}
