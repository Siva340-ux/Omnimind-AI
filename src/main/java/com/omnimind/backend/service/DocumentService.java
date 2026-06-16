package com.omnimind.backend.service;

import com.omnimind.backend.model.Document;
import com.omnimind.backend.repository.DocumentRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    // Constructor Injection
    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public Document processAndSavePdf(MultipartFile file) throws IOException {
        // 1. Verify it's actually a PDF
        if (!"application/pdf".equals(file.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are supported!");
        }

        // 2. Parse the PDF and extract text using PDFBox 3.x Loader
        String extractedText;
        try (PDDocument pdfDocument = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper textStripper = new PDFTextStripper();
            extractedText = textStripper.getText(pdfDocument);
        }

        // 3. Build the Document entity
        Document document = new Document();
        document.setFileName(file.getOriginalFilename());
        document.setFileType(file.getContentType());
        document.setRawContent(extractedText);

        // 4. Save to H2 Database
        return documentRepository.save(document);
    }
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }
}