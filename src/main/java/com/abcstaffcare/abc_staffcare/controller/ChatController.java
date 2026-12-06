
package com.abcstaffcare.abc_staffcare.controller;

import com.abcstaffcare.abc_staffcare.service.RagAnswerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatController {

    private final RagAnswerService ragAnswerService;

    public ChatController(RagAnswerService ragAnswerService) {
        this.ragAnswerService = ragAnswerService;
    }

    // Receive employee questions and return AI-generated answers
    @PostMapping("/ask")
    public ResponseEntity<?> askQuestion(
            @RequestBody Map<String, String> request) {

        String question = request.get("question");

        if (question == null || question.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Question cannot be empty"));
        }

        try {
            // Generate an answer using the RAG service
           Map<String, Object> result =
        ragAnswerService.generateAnswer(question);

return ResponseEntity.ok(Map.of(
        "question", question,
        "answer", result.get("answer"),
        "sources", result.get("sources")
));

           
        } catch (Exception e) {

    e.printStackTrace(); // Print the actual error in the terminal

    return ResponseEntity.internalServerError()
            .body(Map.of(
                    "error", "Unable to process your question",
                    "details", e.getMessage()
            ));
}
    }
}

