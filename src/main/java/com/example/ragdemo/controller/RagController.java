package com.example.ragdemo.controller;

import com.example.ragdemo.model.RagRequest;
import com.example.ragdemo.model.RagResponse;
import com.example.ragdemo.service.RagService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/rag/openai")
    public RagResponse ragOpenAi(@RequestBody RagRequest request) {
        return ragService.answerWithOpenAi(request);
    }
}
