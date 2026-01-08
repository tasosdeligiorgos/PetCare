package gr.hua.dit.petcare2.web.ui.dto;

public class VisitForm {
    private Long vetId;
    private String startTime;   // θα έρχεται από <input type="datetime-local">
    private String description;

    public Long getVetId() { return vetId; }
    public void setVetId(Long vetId) { this.vetId = vetId; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
