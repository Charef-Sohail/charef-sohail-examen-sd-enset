package com.enset.chatbotservice.controllers;

import com.enset.chatbotservice.dtos.ChatRequestDTO;
import com.enset.chatbotservice.mcp.BankMcpTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatBotController {

    private final ChatClient chatClient;

    public ChatBotController(ChatClient.Builder chatClientBuilder, BankMcpTools bankMcpTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Tu es un assistant bancaire intelligent pour l'application ENSET Bank.
                        Tu aides les clients à consulter leurs bénéficiaires et l'état de leurs virements.
                        Utilise systématiquement les outils MCP disponibles pour interroger les données réelles.
                        Réponds de manière claire, concise et professionnelle en français.
                        """)
                .defaultTools(bankMcpTools)
                .build();
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody ChatRequestDTO request) {
        String response = chatClient.prompt()
                .user(request.question())
                .call()
                .content();
        return Map.of(
                "question", request.question(),
                "answer", response
        );
    }

    @GetMapping("/ask")
    public Map<String, String> askGet(@RequestParam String question) {
        String response = chatClient.prompt()
                .user(question)
                .call()
                .content();
        return Map.of(
                "question", question,
                "answer", response
        );
    }
}