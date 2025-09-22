package com.example.chatexam.entity;


import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.awt.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name="char_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderId;

    @Enumerated(EnumType.STRING)
    private MessageType type;

    private String content;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private ChatRoom room;

    /*
     참가·퇴장 이벤트까지 일반 메시지로 통합 처리-개발 단순화
     */
    public enum MessageType {JOIN,LEAVE,MESSAGE}

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Builder
    public ChatMessage(String senderId, MessageType type, String content, ChatRoom room) {
        this.senderId = senderId;
        this.type = type;
        this.content = content;
        this.room = room;
    }

}
