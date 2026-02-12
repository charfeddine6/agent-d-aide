package com.example.demo.controller;

import com.example.demo.model.LogProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogReceiverController {

    private final LogProducer producer;
    @PostMapping
    public ResponseEntity<String> receiveLog(@RequestBody Map<String, String> log) throws Exception {
        // Convertir en JSON et envoyer à ActiveMQ
        ObjectMapper mapper = new ObjectMapper();
        String logJson = mapper.writeValueAsString(log);
        producer.sendLog(logJson);

        System.out.println("LOG ENVOYÉ à ActiveMQ => " + logJson);
        return ResponseEntity.ok("OK");
    }
}
