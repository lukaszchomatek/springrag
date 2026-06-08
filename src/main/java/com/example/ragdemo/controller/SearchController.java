package com.example.ragdemo.controller;

import com.example.ragdemo.model.SearchRequest;
import com.example.ragdemo.model.SearchResponse;
import com.example.ragdemo.service.VectorSearchService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    private final VectorSearchService vectorSearchService;

    public SearchController(VectorSearchService vectorSearchService) {
        this.vectorSearchService = vectorSearchService;
    }

    @PostMapping("/search")
    public SearchResponse search(@RequestBody SearchRequest request) {
        return vectorSearchService.search(request);
    }
}
