package com.example.chatexam.config;

import com.example.chatexam.handler.ChatWebSocketHandler;
import com.example.chatexam.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ChatService chatService;
    private final ObjectMapper objectMapper;



    public WebSocketConfig(ChatService chatService,ObjectMapper objectMapper) {this.chatService = chatService; this.objectMapper = objectMapper;}

    @Bean public ChatWebSocketHandler chatWebSocketHandler(ObjectMapper objectMapper) {
        return new ChatWebSocketHandler(chatService, objectMapper);
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(chatWebSocketHandler(objectMapper), "/chat").setAllowedOrigins("*");
    }
}
