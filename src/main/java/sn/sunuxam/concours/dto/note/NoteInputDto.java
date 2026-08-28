package sn.sunuxam.concours.dto.note;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteInputDto {
    @NotNull(message = "L'ID de la candidature est requis")
    private Long candidatureId;

    @NotNull(message = "L'ID de l'épreuve est requis")
    private Long epreuveId;

    @NotNull(message = "La note est obligatoire")
    @DecimalMin(value = "0.0", message = "La note minimale est 0")
    @DecimalMax(value = "20.0", message = "La note maximale est 20")
    private Double valeur;

    private String appreciation;
}
