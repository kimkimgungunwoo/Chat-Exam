package com.example.chatexam.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name="chat_room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoom {

    @Id
    private String id;

    private String name;

    @OneToMany(mappedBy = "room",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<ChatMessage> messages;

    public static ChatRoom create(String name){
        return ChatRoom.builder().id(UUID.randomUUID().toString())
                .name(name).build();
    }

}