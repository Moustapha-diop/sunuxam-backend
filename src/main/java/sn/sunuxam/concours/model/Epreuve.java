package sn.sunuxam.concours.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "epreuves")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Epreuve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String intitule;

    @NotNull
    @Column(nullable = false)
    private Double coefficient;

    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    @Column(name = "note_eliminatoire")
    @Builder.Default
    private Double noteEliminatoire = 0.0;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "concours_id", nullable = false)
    @JsonIgnoreProperties({"epreuves", "candidatures"})
    private Concours concours;
}
