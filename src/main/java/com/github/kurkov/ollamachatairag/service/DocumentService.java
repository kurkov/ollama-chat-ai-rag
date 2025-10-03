package com.github.kurkov.ollamachatairag.service;

import com.github.kurkov.ollamachatairag.repository.VectorStoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentService implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final VectorStore vectorStore;
    private final VectorStoreRepository vectorStoreRepository;

    @Value("classpath:/files/*")
    private Resource[] resources;

    public DocumentService(VectorStore vectorStore, VectorStoreRepository vectorStoreRepository) {
        this.vectorStore = vectorStore;
        this.vectorStoreRepository = vectorStoreRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        TextSplitter textSplitter = new TokenTextSplitter(500, 200, 5, 1000, true);

        for (Resource resource : resources) {
            String filename = resource.getFilename();

            if (vectorStoreRepository.containsDocument(filename)) {
                log.info("Document '{}' already exists in database", filename);
                continue;
            }

            log.info("Processing document: {}", filename);
            try {
                TikaDocumentReader reader = new TikaDocumentReader(resource);
                List<Document> documents = reader.get();
                List<Document> chunks = textSplitter.apply(documents);
                vectorStore.accept(chunks);
                log.info("Successfully processed and stored document: {}", filename);
            } catch (Exception e) {
                log.error("Error processing document: " + filename, e);
            }
        }
    }
}
