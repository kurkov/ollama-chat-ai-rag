package com.github.kurkov.ollamachatairag.controller;

import com.github.kurkov.ollamachatairag.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * REST controller for handling AI-related requests.
 */
@RestController
public class AiController {
    
    private static final Logger log = LoggerFactory.getLogger(AiController.class);
    
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    /**
     * Handles GET requests to /ask-stream endpoint.
     *
     * @param question the question to ask the AI
     * @return a Flux of AI-generated responses
     */
    @GetMapping("/ask-stream")
    public Flux<String> askStream(@RequestParam String question) {
        log.info("Received question: {}", question);
        return aiService.processQuestionStream(question);
    }
}
