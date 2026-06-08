package com.example.ragdemo.controller;

import com.example.ragdemo.service.PaperLoader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DiagnosticsController {

    private final PaperLoader paperLoader;
    private final String embeddingModel;
    private final String openAiModel;
    private final String chromaHost;
    private final String chromaPort;
    private final String collectionName;

    public DiagnosticsController(
            PaperLoader paperLoader,
            @Value("${app.embedding-model:embeddinggemma}") String embeddingModel,
            @Value("${spring.ai.openai.chat.options.model:gpt-5-mini}") String openAiModel,
            @Value("${spring.ai.vectorstore.chroma.client.host:http://localhost}") String chromaHost,
            @Value("${spring.ai.vectorstore.chroma.client.port:8000}") String chromaPort,
            @Value("${spring.ai.vectorstore.chroma.collection-name:fse_2025_papers}") String collectionName
    ) {
        this.paperLoader = paperLoader;
        this.embeddingModel = embeddingModel;
        this.openAiModel = openAiModel;
        this.chromaHost = chromaHost;
        this.chromaPort = chromaPort;
        this.collectionName = collectionName;
    }

    @GetMapping("/papers/count")
    public Map<String, Integer> paperCount() {
        return Map.of("count", paperLoader.countPapers());
    }

    @GetMapping("/vector-store/status")
    public Map<String, Object> vectorStoreStatus() {
        return Map.of(
                "vectorStore", "ChromaDB",
                "host", chromaHost,
                "port", chromaPort,
                "collection", collectionName
        );
    }

    @GetMapping("/models")
    public Map<String, String> models() {
        return Map.of(
                "embeddingProvider", "ollama",
                "embeddingModel", embeddingModel,
                "ragProvider", "openai",
                "openAiModel", openAiModel
        );
    }
}
