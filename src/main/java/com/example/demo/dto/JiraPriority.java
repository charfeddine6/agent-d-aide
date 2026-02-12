package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JiraPriority {
    private String name;
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
