package com.example.chatexam.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ChatOutboundDto {
    public enum TYPE {SYSTEM,MESSAGE}
    private TYPE messageType;
    private String roomId;
    private String senderId;
    private String content;
    private LocalDateTime createdAt;

    @Builder
    public ChatOutboundDto(TYPE messageType,String roomId,String senderId ,String content, LocalDateTime createdAt) {
        this.messageType = messageType;
        this.roomId = roomId;
        this.senderId = senderId;
        this.content = content;
        this.createdAt = createdAt;


    }


}
