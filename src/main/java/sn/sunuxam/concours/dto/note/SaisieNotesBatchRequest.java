package sn.sunuxam.concours.dto.note;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class SaisieNotesBatchRequest {
    @NotEmpty(message = "La liste des notes ne peut pas être vide")
    @Valid
    private List<NoteInputDto> notes;
}
