package com.omnimind.backend.controller;

import com.omnimind.backend.service.VertexAIService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173") // Enables CORS for your Vite frontend
public class ChatController {

    @Autowired
    private VertexAIService vertexAIService;

    @PostMapping("/document")
    public ResponseEntity<?> askDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("prompt") String userPrompt) {

        try {
            // 1. Check if a PDF was actually uploaded
            if (file.isEmpty() || !file.getContentType().equalsIgnoreCase("application/pdf")) {
                return ResponseEntity.badRequest().body(Map.of("reply", "Please upload a valid PDF file."));
            }

            // 2. Parse the PDF using PDFBox (already bundled in your Maven dependencies!)
            String extractedText;
            try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                PDFTextStripper stripper = new PDFTextStripper();
                extractedText = stripper.getText(document);
            }

            // 3. Create a smart context-aware prompt wrapper for Gemini
            String augmentedPrompt = "You are an expert AI document analyzer. "
                    + "Use the following context extracted from a file to answer the user's question accurately.\n\n"
                    + "=== DOCUMENT CONTEXT ===\n"
                    + extractedText + "\n"
                    + "========================\n\n"
                    + "User Question: " + userPrompt;

            // 4. Send the whole thing over to Vertex AI
            String aiReply = vertexAIService.generateAIResponse(augmentedPrompt);

            // 5. Send back the answer payload
            return ResponseEntity.ok(Map.of("reply", aiReply));

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("reply", "Error reading PDF file data: " + e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("reply", "AI Service error: " + e.getMessage()));
        }
    }
}