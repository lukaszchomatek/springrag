package com.example.ragdemo.service;

import com.example.ragdemo.model.IndexResponse;
import com.example.ragdemo.model.Paper;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaperIndexingService {

    private final PaperLoader paperLoader;
    private final VectorStore vectorStore;
    private final String embeddingModel;
    private final String vectorStoreName;

    public PaperIndexingService(
            PaperLoader paperLoader,
            VectorStore vectorStore,
            @Value("${app.embedding-model:embeddinggemma}") String embeddingModel,
            @Value("${app.vector-store-name:ChromaDB}") String vectorStoreName
    ) {
        this.paperLoader = paperLoader;
        this.vectorStore = vectorStore;
        this.embeddingModel = embeddingModel;
        this.vectorStoreName = vectorStoreName;
    }

    public IndexResponse indexPapers() {
        List<Document> documents = paperLoader.loadPapers().stream()
                .filter(paper -> !paper.indexedText().isBlank())
                .map(this::toDocument)
                .toList();
        if (!documents.isEmpty()) {
            vectorStore.add(documents);
        }
        return new IndexResponse(documents.size(), embeddingModel, vectorStoreName);
    }

    private Document toDocument(Paper paper) {
        Map<String, Object> metadata = new HashMap<>();
        put(metadata, "title", paper.title());
        put(metadata, "url", paper.url());
        put(metadata, "domain", paper.domain());
        put(metadata, "keywords", paper.keywords() == null ? null : String.join(", ", paper.keywords()));
        put(metadata, "solution", paper.solution());
        put(metadata, "evaluation", paper.evaluation());
        put(metadata, "presentation", paper.presentation());
        put(metadata, "session", paper.session());
        put(metadata, "problem", paper.problem());
        return new Document(paper.indexedText(), metadata);
    }

    private static void put(Map<String, Object> metadata, String key, String value) {
        if (value != null && !value.isBlank()) {
            metadata.put(key, value);
        }
    }
}
