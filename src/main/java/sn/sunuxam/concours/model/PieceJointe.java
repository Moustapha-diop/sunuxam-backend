package sn.sunuxam.concours.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pieces_jointes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PieceJointe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_piece", nullable = false)
    private TypePiece typePiece;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "nom_original")
    private String nomOriginal;

    @Column(name = "url_fichier", nullable = false)
    private String urlFichier;

    @Column(name = "type_mime")
    private String typeMime;

    private Long taille;

    @Column(name = "date_upload", updatable = false)
    private LocalDateTime dateUpload;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidature_id", nullable = false)
    @JsonIgnoreProperties({"piecesJointes", "notes"})
    private Candidature candidature;

    @PrePersist
    protected void onCreate() {
        this.dateUpload = LocalDateTime.now();
    }
}
