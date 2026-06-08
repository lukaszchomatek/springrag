package com.example.ragdemo.service;

import com.example.ragdemo.model.RagRequest;
import com.example.ragdemo.model.RagResponse;
import com.example.ragdemo.model.Source;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private static final String SYSTEM_PROMPT = """
            You are an assistant helping users explore FSE 2025 research papers.

            Answer only using the provided context.
            Do not invent papers, results, authors or URLs.
            If the context is insufficient, say that the retrieved papers do not provide enough information.
            Always mention which papers support your answer.
            Return a concise, structured answer.
            """;

    private final VectorSearchService vectorSearchService;
    private final ChatClient openAiChatClient;

    public RagService(VectorSearchService vectorSearchService, OpenAiChatModel openAiChatModel) {
        this.vectorSearchService = vectorSearchService;
        this.openAiChatClient = ChatClient.builder(openAiChatModel).build();
    }

    public RagResponse answerWithOpenAi(RagRequest request) {
        List<Document> documents = vectorSearchService.findSimilarDocuments(request.toSearchRequest());
        String context = buildContext(documents);
        String answer = openAiChatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(user -> user.text("""
                        Question: {query}

                        Context:
                        {context}
                        """)
                        .param("query", request.query())
                        .param("context", context))
                .call()
                .content();
        return new RagResponse("openai", request.query(), answer, sources(documents));
    }

    private String buildContext(List<Document> documents) {
        if (documents.isEmpty()) {
            return "No papers were retrieved.";
        }
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < documents.size(); i++) {
            Document document = documents.get(i);
            Map<String, Object> metadata = document.getMetadata();
            context.append("[Paper ").append(i + 1).append("]\n");
            append(context, "Title", metadata.get("title"));
            append(context, "URL", metadata.get("url"));
            append(context, "Problem", metadata.getOrDefault("problem", document.getText()));
            append(context, "Solution", metadata.get("solution"));
            append(context, "Evaluation", metadata.get("evaluation"));
            context.append('\n');
        }
        return context.toString();
    }

    private List<Source> sources(List<Document> documents) {
        return documents.stream()
                .map(document -> new Source(stringValue(document.getMetadata(), "title"), stringValue(document.getMetadata(), "url")))
                .distinct()
                .toList();
    }

    private static void append(StringBuilder context, String label, Object value) {
        if (value != null && !value.toString().isBlank()) {
            context.append(label).append(": ").append(value).append('\n');
        }
    }

    private static String stringValue(Map<String, Object> metadata, String key) {
        Object value = metadata.get(key);
        return value == null ? null : value.toString();
    }
}
