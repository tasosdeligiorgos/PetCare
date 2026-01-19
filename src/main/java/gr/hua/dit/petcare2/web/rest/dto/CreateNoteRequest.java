package gr.hua.dit.petcare2.web.rest.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateNoteRequest {
    @NotBlank
    public String text;
}
