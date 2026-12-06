
package com.abcstaffcare.abc_staffcare.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Service
public class RagAnswerService {

    private final RagRetrievalService retrievalService;
    private final ChatClient chatClient;

    public RagAnswerService(
            RagRetrievalService retrievalService,
            @Qualifier("openAiChatModel") ChatModel chatModel) {

        this.retrievalService = retrievalService;
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    public Map<String, Object> generateAnswer(String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question cannot be empty");
        }

        // Retrieve relevant document chunks
        List<Document> documents =
                retrievalService.retrieveRelevantDocuments(question);

        if (documents == null || documents.isEmpty()) {
            return Map.of(
                    "answer", "This information is not mentioned in the available hospital documents.",
                    "sources", List.of()
            );
        }

        StringBuilder context = new StringBuilder();
        List<Map<String, Object>> sources = new ArrayList<>();

        // Collect document content and source information
        for (Document document : documents) {

            context.append(document.getText()).append("\n\n");

            sources.add(Map.of(
                    "filename", document.getMetadata().getOrDefault("source", "Unknown"),
                    "chunk", document.getMetadata().getOrDefault("chunkIndex", "Unknown")
            ));
        }

        // Generate an answer using the retrieved context
        String answer = chatClient.prompt()
                .system("""
                        You are ABC StaffCare, a hospital employee policy assistant.

                        Answer using ONLY the supplied hospital document context.

                        Do not use outside knowledge.
                        Do not invent policies.
                        If information is missing, respond:
                        This information is not mentioned in the available hospital documents.

                        Give clear and simple answers.
                        """)
                .user("""
                        Hospital document context:
                        %s

                        Employee question:
                        %s
                        """.formatted(context, question))
                .call()
                .content();

        return Map.of(
                "answer", answer,
                "sources", sources
        );
    }
}
