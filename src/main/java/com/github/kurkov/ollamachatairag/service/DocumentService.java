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

    @Value("classpath:/files/Document.pdf")
    private Resource resource;

    public DocumentService(VectorStore vectorStore, VectorStoreRepository vectorStoreRepository) {
        this.vectorStore = vectorStore;
        this.vectorStoreRepository = vectorStoreRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        String filename = resource.getFilename();

        if (vectorStoreRepository.containsDocument(filename)) {
            log.info("Document already exists in database");
            return;
        }

        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> documents = reader.get();

        TextSplitter textSplitter = new TokenTextSplitter(500, 200, 5, 1000, true);
        List<Document> chunks = textSplitter.apply(documents);

        vectorStore.accept(chunks);
    }
}
