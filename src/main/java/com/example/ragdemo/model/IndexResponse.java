package com.example.ragdemo.model;

public record IndexResponse(int indexedDocuments, String embeddingModel, String vectorStore) {
}
