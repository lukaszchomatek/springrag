package com.example.ragdemo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record Paper(
        String title,
        String url,
        @JsonProperty("abstract") String abstractText,
        List<Author> authors,
        String presentation,
        String session,
        List<String> keywords,
        String domain,
        String problem,
        String solution,
        String results,
        String conclusion,
        String tools,
        String evaluation,
        String explanation
) {
    public String indexedText() {
        if (problem != null && !problem.isBlank()) {
            return problem;
        }
        if (abstractText != null && !abstractText.isBlank()) {
            return abstractText;
        }
        return title == null ? "" : title;
    }
}
