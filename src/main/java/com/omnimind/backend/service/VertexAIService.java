package com.omnimind.backend.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier; // <-- Add this import
import org.springframework.stereotype.Service;

@Service
public class VertexAIService {

    private final ChatModel chatModel;

    // We add @Qualifier here to force Spring to pick Ollama over Vertex AI
    public VertexAIService(@Qualifier("ollamaChatModel") ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String generateAIResponse(String userPrompt) {
        try {
            return chatModel.call(userPrompt);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error calling AI Model: " + e.getMessage();
        }
    }
}