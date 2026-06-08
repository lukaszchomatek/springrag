package com.example.ragdemo.model;

public record RagRequest(String query, Integer topK) {
    public SearchRequest toSearchRequest() {
        return new SearchRequest(query, topK);
    }
}
