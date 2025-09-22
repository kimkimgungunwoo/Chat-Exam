package com.example.chatexam.controller;


import com.example.chatexam.dto.ChatRoomDto;
import com.example.chatexam.entity.ChatRoom;
import com.example.chatexam.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/rooms")
    public ChatRoom createRoom(@RequestParam String name){
        return chatService.createChatRoom(name);
    }

    @GetMapping("/rooms")
    public List<ChatRoomDto> list(){return chatService.GetRoomList();}
}
