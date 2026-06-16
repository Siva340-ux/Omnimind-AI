package com.omnimind.backend.controller;

import com.omnimind.backend.model.Document;
import com.omnimind.backend.service.AiSearchService;
import com.omnimind.backend.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "http://localhost:5173")
public class DocumentController {

    private final DocumentService documentService;
    private final AiSearchService aiSearchService;

    public DocumentController(DocumentService documentService, AiSearchService aiSearchService) {
        this.documentService = documentService;
        this.aiSearchService = aiSearchService;
    }

    // 1. Handles PDF uploading and text extraction to H2
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            // 🔍 Debug log to confirm endpoint is reached
            System.out.println("Upload endpoint hit! File received: " + file.getOriginalFilename());

            Document savedDoc = documentService.processAndSavePdf(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedDoc);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to process file: " + e.getMessage());
        }
    }

    // 2. Fetch all metadata of uploaded files for your frontend UI sidebar
    @GetMapping("/all")
    public ResponseEntity<List<Document>> getAllDocuments() {
        try {
            List<Document> documents = documentService.getAllDocuments();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // 3. AI Search Endpoint targeting specific parsed items
    @GetMapping("/{id}/search")
    public ResponseEntity<String> askDocument(
            @PathVariable Long id,
            @RequestParam("question") String question) {
        try {
            String aiAnswer = aiSearchService.searchAndAnswer(id, question);
            return ResponseEntity.ok(aiAnswer);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("AI Processing Error: " + e.getMessage());
        }
    }
    @PostMapping
    public ResponseEntity<String> handlePrompt(@RequestParam("prompt") String prompt) {
        // process prompt without file
        return ResponseEntity.ok("Processed prompt: " + prompt);
    }
    @PostMapping("/ask")
    public ResponseEntity<String> askQuestion(
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam("question") String question) {
        try {
            // If ID is provided, use document context, otherwise use general AI
            String answer = (id != null)
                    ? aiSearchService.searchAndAnswer(id, question)
                    : "Please upload a document to analyze.";
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
