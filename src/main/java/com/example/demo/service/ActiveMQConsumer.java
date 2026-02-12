package com.example.demo.service;

import com.example.demo.model.DemoBug;
import com.example.demo.model.DemoBugDocument;
import com.example.demo.repository.DemoBugRepository;
import com.example.demo.repository.DemoBugSearchRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class ActiveMQConsumer {


    private final DemoBugRepository repository;

    // ObjectMapper global pour gérer LocalDateTime
    private final ObjectMapper mapper;

    @Autowired
    private DemoBugSearchRepository searchRepository;

    private final OllamaService ollamaService;

    // Constructeur pour initialiser ObjectMapper si non injecté
    public ActiveMQConsumer(DemoBugRepository repository , OllamaService ollamaService) {
        this.repository = repository;
        this.mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        this.ollamaService = ollamaService;
    }

    @JmsListener(destination = "tickets-queue")
    public void consumeTicket(String message) throws Exception {

        DemoBug bug = mapper.readValue(message, DemoBug.class);

        DemoBug savedBug = repository.findByJiraKey(bug.getJiraKey())
                .orElseGet(() -> repository.save(bug));

        System.out.println("Ticket Jira consommé => " + savedBug.getJiraKey());

        // Analyse intelligente avec LLM
        String analysis = ollamaService.analyzeLog(
                "Analyse ce ticket logiciel et donne la cause probable et les étapes de reproduction :\n"
                        + "Titre: " + savedBug.getTitle()
                        + "\nDescription: " + savedBug.getDescription()
        );
        System.out.println("Analyse Ollama ticket => " + analysis);

        savedBug.setReproductionScenario(analysis);
        repository.save(savedBug);

        // Indexation Elasticsearch pour recherche intelligente
        indexBug(savedBug);

        System.out.println("Ticket analysé et indexé !");
    }


    // Consommer les logs
    @JmsListener(destination = "logs-queue")
    public void consumeLog(String message) {
        System.out.println("Log reçu => " + message);

        // 1️⃣ Analyse via Ollama
        String analysis = ollamaService.analyzeLog(message);
        System.out.println("Analyse Ollama => " + analysis);

        // 2️⃣ Enregistrement dans Elasticsearch
        DemoBugDocument doc = new DemoBugDocument();
        doc.setLogs(message);
        doc.setDescription(analysis); // Stocke l'analyse dans la description
        searchRepository.save(doc);
        System.out.println("Log enregistré dans Elasticsearch !");
    }

    public void indexBug(DemoBug bug) {
        DemoBugDocument doc = new DemoBugDocument();
        doc.setId(bug.getId());
        doc.setJiraKey(bug.getJiraKey());
        doc.setTitle(bug.getTitle());
        doc.setStatus(bug.getStatus());
        doc.setPriority(bug.getPriority());
        doc.setDescription(bug.getDescription());
        doc.setLogs(bug.getLogs());
        doc.setReproductionScenario(bug.getReproductionScenario());

        searchRepository.save(doc);
    }
}
