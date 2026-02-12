package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JiraIssue {
    private String key;
    private JiraFields fields;

    // getters & setters
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public JiraFields getFields() { return fields; }
    public void setFields(JiraFields fields) { this.fields = fields; }
}
