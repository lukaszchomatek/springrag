package com.example.ragdemo.service;

import com.example.ragdemo.model.Paper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PaperLoader {

    private final ObjectMapper objectMapper;
    private final Path papersPath;

    public PaperLoader(ObjectMapper objectMapper, @Value("${app.papers.path:data/papers}") String papersPath) {
        this.objectMapper = objectMapper;
        this.papersPath = Path.of(papersPath);
    }

    public List<Paper> loadPapers() {
        if (!Files.exists(papersPath)) {
            return List.of();
        }
        try {
            if (Files.isDirectory(papersPath)) {
                return loadDirectory();
            }
            return loadFile(papersPath);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot load papers from " + papersPath, ex);
        }
    }

    public int countPapers() {
        return loadPapers().size();
    }

    private List<Paper> loadDirectory() throws IOException {
        List<Paper> papers = new ArrayList<>();
        try (var paths = Files.list(papersPath)) {
            for (Path jsonFile : paths
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList()) {
                papers.addAll(loadFile(jsonFile));
            }
        }
        return papers;
    }

    private List<Paper> loadFile(Path file) throws IOException {
        String json = Files.readString(file);
        if (json.isBlank()) {
            return List.of();
        }
        if (json.stripLeading().startsWith("[")) {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        }
        return List.of(objectMapper.readValue(json, Paper.class));
    }
}
