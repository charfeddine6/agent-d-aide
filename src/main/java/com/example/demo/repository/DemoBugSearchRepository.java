package com.example.demo.repository;

import com.example.demo.model.DemoBugDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface DemoBugSearchRepository extends ElasticsearchRepository<DemoBugDocument, Long> {

    List<DemoBugDocument> findByTitleContaining(String keyword);

    List<DemoBugDocument> findByDescriptionContaining(String keyword);

    List<DemoBugDocument> findByLogsContaining(String keyword);
}
