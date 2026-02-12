package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JiraStatus {
    private String name;
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
