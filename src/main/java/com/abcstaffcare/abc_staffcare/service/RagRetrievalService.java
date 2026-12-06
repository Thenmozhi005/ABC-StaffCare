
package com.abcstaffcare.abc_staffcare.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagRetrievalService {

    private final VectorStore vectorStore;

    public RagRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // Search ChromaDB for relevant policy information
    public List<Document> retrieveRelevantDocuments(String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question cannot be empty");
        }

        // Retrieve the 4 most relevant document chunks
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(4)
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }
}
