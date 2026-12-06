
package com.abcstaffcare.abc_staffcare.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DocumentIngestionService {

    private final DocumentExtractionService extractionService;
    private final TextChunkingService chunkingService;
    private final VectorStore vectorStore;

    public DocumentIngestionService(
            DocumentExtractionService extractionService,
            TextChunkingService chunkingService,
            VectorStore vectorStore) {

        this.extractionService = extractionService;
        this.chunkingService = chunkingService;
        this.vectorStore = vectorStore;
    }

    // Extract, split and store a document in ChromaDB
    public int ingestDocument(File file, String originalFilename)
            throws Exception {

        // Step 1: Extract text
        String text = extractionService.extractText(file);

        // Step 2: Split text into chunks
        List<String> chunks = chunkingService.splitIntoChunks(text);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException("No text chunks found");
        }

        // Step 3: Remove old temporary-filename entries
        vectorStore.delete(
                "source == 'staffcare-7396464938152348322-employee_policy.pdf'"
        );

        // Remove any previous upload with the original filename
        vectorStore.delete(
                "source == '" + originalFilename + "'"
        );

        // Step 4: Create document chunks with metadata
        List<Document> documents = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            Document document = Document.builder()
                    .text(chunks.get(i))
                    .metadata(Map.of(
                            "source", originalFilename,
                            "chunkIndex", i
                    ))
                    .build();

            documents.add(document);
        }

        // Step 5: Store the new chunks
        vectorStore.add(documents);

        return documents.size();
    }
}
