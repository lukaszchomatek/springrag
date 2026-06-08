package com.example.ragdemo.controller;

import com.example.ragdemo.model.IndexResponse;
import com.example.ragdemo.service.PaperIndexingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IndexController {

    private final PaperIndexingService paperIndexingService;

    public IndexController(PaperIndexingService paperIndexingService) {
        this.paperIndexingService = paperIndexingService;
    }

    @PostMapping("/index")
    public IndexResponse index() {
        return paperIndexingService.indexPapers();
    }
}
