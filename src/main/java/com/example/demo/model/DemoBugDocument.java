package com.example.demo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Document(indexName = "demobug")
public class DemoBugDocument {

    @Id
    private Long id;

    @Field(type = FieldType.Keyword)
    private String jiraKey;

    @Field(type = FieldType.Text)
    private String title;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Keyword)
    private String priority;

    @Field(type = FieldType.Text)
    private String description;

    @Field(type = FieldType.Text)
    private String logs;

    @Field(type = FieldType.Text)
    private String reproductionScenario;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJiraKey() { return jiraKey; }
    public void setJiraKey(String jiraKey) { this.jiraKey = jiraKey; }
    public void setTitle(String title) { this.title = title; }
    public void setStatus(String status) { this.status = status; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDescription(String description) { this.description = description; }
    public void setLogs(String logs) { this.logs = logs; }
    public void setReproductionScenario(String reproductionScenario) { this.reproductionScenario = reproductionScenario; }

    // Getters / Setters ou @Data Lombok
}
