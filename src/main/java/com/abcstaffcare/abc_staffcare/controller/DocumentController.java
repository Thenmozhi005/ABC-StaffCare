
package com.abcstaffcare.abc_staffcare.controller;

import com.abcstaffcare.abc_staffcare.service.DocumentIngestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin
public class DocumentController {

    private final DocumentIngestionService ingestionService;

    public DocumentController(DocumentIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    // Upload a hospital policy document
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Please select a document"));
        }

        try {
            // Get the original uploaded filename
            String originalName = Path.of(file.getOriginalFilename())
                    .getFileName().toString();

            // Create a temporary file
            Path tempFile = Files.createTempFile(
                    "staffcare-", "-" + originalName
            );

            try {
                Files.write(tempFile, file.getBytes());

                // Process the document using its original filename
                int chunks = ingestionService.ingestDocument(
                        tempFile.toFile(),
                        originalName
                );

                return ResponseEntity.ok(Map.of(
                        "message", "Document uploaded and processed successfully",
                        "filename", originalName,
                        "chunksStored", chunks
                ));

            } finally {
                // Delete the temporary file
                Files.deleteIfExists(tempFile);
            }

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "error", "Document processing failed: " + e.getMessage()
                    ));
        }
    }
}
