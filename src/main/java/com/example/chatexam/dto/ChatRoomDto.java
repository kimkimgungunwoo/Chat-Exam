package com.example.chatexam.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class ChatRoomDto {
    private String id;
    private String name;
    private int participants;

    @Builder
    public ChatRoomDto(String id, String name, int participants) {
        this.id = id;
        this.name = name;
        this.participants = participants;
    }

}
