package com.example.chatexam.service;

import com.example.chatexam.dto.ChatInboundDto;
import com.example.chatexam.dto.ChatOutboundDto;
import com.example.chatexam.dto.ChatRoomDto;
import com.example.chatexam.entity.ChatMessage;
import com.example.chatexam.entity.ChatRoom;
import com.example.chatexam.repository.ChatMessageRepository;
import com.example.chatexam.repository.ChatRoomRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ObjectMapper objectMapper;

    /*
    WebSocket 연결시 생덩되는 WebSocketSession 을 채팅방의 ID와 ConcurrentHashMap 을 사용하여 관리한다
     */
    private final Map<String, Set<WebSocketSession>> roomSessions= new ConcurrentHashMap<>();

    public ChatRoom createChatRoom(String name){
        return chatRoomRepository.save(ChatRoom.create(name));
    }

    public List<ChatRoomDto> GetRoomList(){
        List<ChatRoomDto> list=new ArrayList<>();
        for(ChatRoom room:chatRoomRepository.findAll()){
            list.add(ChatRoomDto.builder()
                    .id(room.getId())
                    .name(room.getName())
                    .participants(roomSessions.getOrDefault(room.getId(),Set.of()).size())
                    .build());
        }
        return list;
    }

    // 기본적으로 들어오는 메세지를 받아오고, messageType 에 따라 정리
    public void handleMessage(WebSocketSession session, ChatInboundDto inboundDto) throws Exception{
        ChatRoom chatRoom=chatRoomRepository.findById(inboundDto.getRoomId()).orElseThrow(()->new IllegalArgumentException("Room not found"));

        switch (inboundDto.getMessageType()){
            case JOIN -> join(session,chatRoom,inboundDto);
            case LEAVE -> leave(session,chatRoom,inboundDto);
            case MESSAGE -> message(session,chatRoom,inboundDto);
        }

    }

    public void disconnect(WebSocketSession session){
        roomSessions.values().forEach(s->s.remove(session));
    }

    //메세지를 DB에 저장하고 채팅방에 뿌리기 위한 코드
    private void saveAndBroadcast(ChatRoom chatroom, String senderId, ChatMessage.MessageType type, String content) throws Exception{
        ChatMessage msg=ChatMessage.builder()
                .room(chatroom)
                .senderId(senderId)
                .type(type)
                .content(content)
                .build();
        chatMessageRepository.save(msg);

        ChatOutboundDto outboundDto=ChatOutboundDto.builder()
                .messageType(type==ChatMessage.MessageType.MESSAGE ? ChatOutboundDto.TYPE.MESSAGE : ChatOutboundDto.TYPE.SYSTEM )
                .content(content)
                .roomId(msg.getRoom().getId())
                .senderId(msg.getSenderId())
                .createdAt(LocalDateTime.now())
                .build();
        //OutBoundDto 를 문자열로 만들어 세션을 통해 보냄(WebSocket 은 항상 문자열만 보냄)
        String payload =objectMapper.writeValueAsString(outboundDto);
        for(WebSocketSession session: roomSessions.getOrDefault(chatroom.getId(),Set.of())){
            if(session.isOpen()){
                session.sendMessage(new TextMessage(payload));
            }
        }

    }

    private void join(WebSocketSession session, ChatRoom chatRoom, ChatInboundDto inboundDto) throws Exception{
        roomSessions.computeIfAbsent(chatRoom.getId(),k->ConcurrentHashMap.newKeySet()).add(session);
        saveAndBroadcast(chatRoom,inboundDto.getSenderId(),ChatMessage.MessageType.JOIN,inboundDto.getSenderId()+"님이 채팅에 참여하셨습니다");
    }

    private void leave(WebSocketSession session,ChatRoom chatRoom,ChatInboundDto inboundDto) throws Exception{
        roomSessions.getOrDefault(chatRoom.getId(),Set.of()).remove(session);
        saveAndBroadcast(chatRoom,inboundDto.getSenderId(),ChatMessage.MessageType.LEAVE,inboundDto.getSenderId()+"님이 대화방을 떠나셨습니다");

    }

    private void message(WebSocketSession session,ChatRoom chatRoom,ChatInboundDto inboundDto) throws Exception{
        saveAndBroadcast(chatRoom,inboundDto.getSenderId(),ChatMessage.MessageType.MESSAGE,inboundDto.getContent());
    }

}

