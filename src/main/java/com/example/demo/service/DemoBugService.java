package com.example.demo.service;

import com.example.demo.model.DemoBugDocument;
import com.example.demo.repository.DemoBugRepository;
import com.example.demo.model.DemoBug;
import com.example.demo.repository.DemoBugSearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DemoBugService {

    @Autowired
    private DemoBugRepository demoBugRepository;
    @Autowired
    private DemoBugSearchRepository searchRepository;

    private ElasticsearchOperations elasticsearchOperations;

    public DemoBugService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public DemoBug saveBug(DemoBug bug) {
        DemoBug savedBug = demoBugRepository.save(bug);

        // conversion vers document Elasticsearch
        DemoBugDocument doc = new DemoBugDocument();
        doc.setId(savedBug.getId());
        doc.setJiraKey(savedBug.getJiraKey());
        doc.setTitle(savedBug.getTitle());
        doc.setStatus(savedBug.getStatus());
        doc.setPriority(savedBug.getPriority());
        doc.setDescription(savedBug.getDescription());
        doc.setLogs(savedBug.getLogs());
        doc.setReproductionScenario(savedBug.getReproductionScenario());

        // indexation Elasticsearch
        searchRepository.save(doc);

        return savedBug;
    }

    public List<DemoBug> getAllBugs() {
        return demoBugRepository.findAll();
    }

    public List<DemoBugDocument> searchBugs(String keyword) {

        Criteria criteria = new Criteria("title").contains(keyword)
                .or(new Criteria("description").contains(keyword))
                .or(new Criteria("logs").contains(keyword));

        CriteriaQuery query = new CriteriaQuery(criteria);

        SearchHits<DemoBugDocument> hits =
                elasticsearchOperations.search(query, DemoBugDocument.class);

        return hits.stream().map(SearchHit::getContent).toList();
    }

}
