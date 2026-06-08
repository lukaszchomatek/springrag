package com.example.ragdemo.service;

import com.example.ragdemo.model.SearchRequest;
import com.example.ragdemo.model.SearchResponse;
import com.example.ragdemo.model.SearchResult;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class VectorSearchService {

    private final VectorStore vectorStore;

    public VectorSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public SearchResponse search(SearchRequest request) {
        validateQuery(request.query());
        List<SearchResult> results = findSimilarDocuments(request).stream()
                .map(this::toSearchResult)
                .toList();
        return new SearchResponse(request.query(), results);
    }

    public List<Document> findSimilarDocuments(SearchRequest request) {
        validateQuery(request.query());
        org.springframework.ai.vectorstore.SearchRequest searchRequest = org.springframework.ai.vectorstore.SearchRequest.builder()
                .query(request.query())
                .topK(request.effectiveTopK())
                .build();
        return vectorStore.similaritySearch(searchRequest);
    }

    private SearchResult toSearchResult(Document document) {
        Map<String, Object> metadata = document.getMetadata();
        String problem = stringValue(metadata, "problem");
        if (problem == null || problem.isBlank()) {
            problem = document.getText();
        }
        return new SearchResult(
                stringValue(metadata, "title"),
                document.getScore(),
                problem,
                stringValue(metadata, "solution"),
                stringValue(metadata, "url"),
                stringValue(metadata, "domain"),
                keywords(metadata),
                stringValue(metadata, "evaluation"),
                stringValue(metadata, "presentation"),
                stringValue(metadata, "session")
        );
    }

    private static List<String> keywords(Map<String, Object> metadata) {
        String keywords = stringValue(metadata, "keywords");
        if (keywords == null || keywords.isBlank()) {
            return List.of();
        }
        return Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(keyword -> !keyword.isBlank())
                .toList();
    }

    private static String stringValue(Map<String, Object> metadata, String key) {
        Object value = metadata.get(key);
        return value == null ? null : value.toString();
    }

    private static void validateQuery(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Query must not be blank");
        }
    }
}
