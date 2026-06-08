package com.example.ragdemo.model;

import java.util.List;

public record RagResponse(String provider, String query, String answer, List<Source> sources) {
}
