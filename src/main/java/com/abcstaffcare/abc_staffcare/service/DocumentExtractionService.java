
package com.abcstaffcare.abc_staffcare.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class DocumentExtractionService {

    private final Tika tika = new Tika();

    // Extract text from PDF, DOCX or TXT files
    public String extractText(File file) throws Exception  {

        if (file == null || !file.exists()) {
            throw new IOException("Document file not found");
        }

        String text = tika.parseToString(file);

        if (text == null || text.isBlank()) {
            throw new IOException("No readable text found in document");
        }

        return text.trim();
    }
}
