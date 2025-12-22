package gr.hua.dit.petcare2.web.ui.dto;

public class NoteForm {
    private Long vetId;
    private String text;

    public Long getVetId() { return vetId; }
    public void setVetId(Long vetId) { this.vetId = vetId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
