package com.example.chatexam.dto;


import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ChatInboundDto {

    public enum  MessageType {JOIN,LEAVE,MESSAGE}
    private MessageType messageType;
    private String roomId;
    private String senderId;
    private String content;
    @Builder
    public ChatInboundDto(MessageType messageType, String roomId, String senderId, String content) {
        this.messageType = messageType;
        this.roomId = roomId;
        this.senderId = senderId;
        this.content = content;
    }

}
