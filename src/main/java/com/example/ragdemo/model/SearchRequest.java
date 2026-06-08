package com.example.ragdemo.model;

public record SearchRequest(String query, Integer topK) {
    public int effectiveTopK() {
        if (topK == null || topK < 1) {
            return 5;
        }
        return Math.min(topK, 20);
    }
}
