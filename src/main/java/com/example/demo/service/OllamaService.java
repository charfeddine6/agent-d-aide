package com.example.demo.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class OllamaService {

    private final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private final String MODEL = "llama2";

    public String analyzeLog(String logMessage) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            Map<String, Object> body = Map.of(
                    "model", MODEL,
                    "prompt", "Analyse ce log et explique le problème possible : " + logMessage,
                    "stream", false
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    OLLAMA_URL,
                    request,
                    Map.class
            );

            return response.getBody().get("response").toString();

        } catch (Exception e) {
            return "Erreur Ollama : " + e.getMessage();
        }
    }
}
