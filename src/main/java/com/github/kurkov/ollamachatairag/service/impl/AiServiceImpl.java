package com.github.kurkov.ollamachatairag.service.impl;

import com.github.kurkov.ollamachatairag.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * Implementation of the AI service.
 */
@Service
public class AiServiceImpl implements AiService {
    private static final Logger log = LoggerFactory.getLogger(AiServiceImpl.class);

    private final OllamaChatModel chatModel;
    private final VectorStore vectorStore;

    public AiServiceImpl(OllamaChatModel chatModel, VectorStore vectorStore) {
        this.chatModel = chatModel;
        this.vectorStore = vectorStore;
    }

    @Override
    public Flux<String> processQuestionStream(String question) {
        log.info("Starting to process streaming question: {}", question);

        if (question == null || question.trim().isEmpty()) {
            String errorMsg = "Question parameter is required";
            log.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }

        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor
                .builder(vectorStore)
                .searchRequest(SearchRequest
                        .builder()
                        .similarityThreshold(0.6)
                        .topK(5)
                        .build())
                .build();

        return ChatClient.builder(chatModel).build()
                .prompt()
                .advisors(questionAnswerAdvisor)
                .user(question)
                .stream().content();
    }
}
