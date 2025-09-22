package com.example.chatexam.handler;


import com.example.chatexam.dto.ChatInboundDto;
import com.example.chatexam.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.DialectOverride;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    //세선을 통해 들어오는 메세지를 DTO 로 변환 후 service 에서 처리
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        ChatInboundDto inboundDto = objectMapper.readValue(message.getPayload(), ChatInboundDto.class);
        chatService.handleMessage(session, inboundDto);

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        chatService.disconnect(session);
    }
}
