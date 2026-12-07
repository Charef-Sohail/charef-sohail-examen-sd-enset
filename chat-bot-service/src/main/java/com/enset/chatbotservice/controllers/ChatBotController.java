package com.enset.chatbotservice.controllers;

import com.enset.chatbotservice.dtos.ChatRequestDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatBotController {

    private final ChatClient chatClient;

    public ChatBotController(ChatClient.Builder chatClientBuilder, ToolCallbackProvider mcpTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Tu es l'assistant bancaire ENSET Bank.
                        Utilise les outils MCP mis à disposition par les services bénéficiaires et virements pour répondre aux questions.
                        """)
                .defaultTools(mcpTools)
                .build();
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody ChatRequestDTO request) {
        String answer = chatClient.prompt().user(request.question()).call().content();
        return Map.of("question", request.question(), "answer", answer);
    }
}