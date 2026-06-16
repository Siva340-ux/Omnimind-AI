package com.omnimind.backend.service;

import com.omnimind.backend.model.Document;
import com.omnimind.backend.repository.DocumentRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable; // Import this
import org.springframework.stereotype.Service;

@Service
public class AiSearchService {

    private final DocumentRepository documentRepository;
    private final ChatClient chatClient;

    public AiSearchService(DocumentRepository documentRepository,
                           @Qualifier("ollamaChatModel") ChatModel chatModel) {
        this.documentRepository = documentRepository;
        this.chatClient = ChatClient.create(chatModel);
    }

    // Add the cache annotation here
    @Cacheable(value = "aiResponses", key = "{#documentId, #userQuestion}")
    public String searchAndAnswer(Long documentId, String userQuestion) {
        // Your existing logic remains exactly the same...
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        String systemPrompt = """
                You are an advanced AI document assistant. Answer the user's question using ONLY the provided text context below.
                If the answer cannot be found in the text, politely respond with "I cannot find that information in the document."
                
                ---
                DOCUMENT CONTEXT:
                {context}
                ---
                
                USER QUESTION: 
                {question}
                
                AI ANSWER:
                """;

        return this.chatClient.prompt()
                .user(userSpec -> userSpec
                        .text(systemPrompt)
                        .param("context", document.getRawContent())
                        .param("question", userQuestion)
                )
                .call()
                .content();
    }
}