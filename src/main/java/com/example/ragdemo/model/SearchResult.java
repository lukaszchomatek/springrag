package com.example.ragdemo.model;

import java.util.List;

public record SearchResult(
        String title,
        Double score,
        String problem,
        String solution,
        String url,
        String domain,
        List<String> keywords,
        String evaluation,
        String presentation,
        String session
) {
}
