package com.github.kurkov.ollamachatairag.service;

import reactor.core.publisher.Flux;

/**
 * Service interface for AI-related operations.
 */
public interface AiService {
    /**
     * Processes a question and returns a stream of AI-generated response.
     *
     * @param question the question to process
     * @return a stream of AI-generated response
     * @throws IllegalArgumentException if the question is null or empty
     */
    Flux<String> processQuestionStream(String question);
}
