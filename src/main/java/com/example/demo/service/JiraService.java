package com.example.demo.service;

import com.example.demo.model.LogProducer;
import com.example.demo.repository.DemoBugRepository;
import com.example.demo.JiraBugMapper;
import com.example.demo.dto.JiraIssue;
import com.example.demo.dto.JiraSearchResponse;
import com.example.demo.model.DemoBug;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JiraService {

    private final DemoBugRepository repository;
    private final JiraBugMapper mapper;
    private final LogProducer producer;
    private final ObjectMapper objectMapper;


    @Value("${jira.base-url}")
    private String baseUrl;

    @Value("${jira.email}")
    private String email;

    @Value("${jira.token}")
    private String token;

    public String getOnlyBugTickets() throws Exception {

        String url = baseUrl + "/rest/api/3/search/jql";

        String auth = email + ":" + token;
        String encodedAuth = Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));

        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost request = new HttpPost(url);

        request.setHeader("Authorization", "Basic " + encodedAuth);
        request.setHeader("Accept", "application/json");
        request.setHeader("Content-Type", "application/json");

        String body = """
                {
                  "jql": "project = KAN AND issuetype = Bug",
                  "fields": [
                    "summary",
                    "description",
                    "status",
                    "priority",
                    "created",
                    "updated"
                  ],
                  "maxResults": 20
                }
                
        """;

        request.setEntity(new StringEntity(body, StandardCharsets.UTF_8));

        return EntityUtils.toString(
                client.execute(request).getEntity()
        );
    }
    public List<DemoBug> fetchAndSaveBugs() throws Exception {

        String json = getOnlyBugTickets();

        ObjectMapper mapperJson = new ObjectMapper();
        JiraSearchResponse response =
        objectMapper.readValue(json, JiraSearchResponse.class);

        for (JiraIssue issue : response.getIssues()) {

            DemoBug bug = mapper.fromJiraIssue(issue);

            // 1️⃣ stockage PostgreSQL
            DemoBug savedBug = repository.findByJiraKey(bug.getJiraKey())
                    .orElseGet(() -> repository.save(bug));

            // 2️⃣ envoi ActiveMQ
            String bugJson = objectMapper.writeValueAsString(savedBug);
            producer.sendTicket(bugJson);
        }

        return repository.findAll();
    }


    public void saveIfNotExists(JiraIssue issue) {
        repository.findByJiraKey(issue.getKey())
                .orElseGet(() -> repository.save(mapper.fromJiraIssue(issue)));
    }

}
