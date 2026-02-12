package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JiraFields {
    private Object description; // Jira envoie un objet riche, pas juste un String
    private JiraStatus status;
    private JiraPriority priority;
    private String summary;

    // getters & setters
    public Object getDescription() { return description; }
    public void setDescription(Object description) { this.description = description; }

    public JiraStatus getStatus() { return status; }
    public void setStatus(JiraStatus status) { this.status = status; }

    public JiraPriority getPriority() { return priority; }
    public void setPriority(JiraPriority priority) { this.priority = priority; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
