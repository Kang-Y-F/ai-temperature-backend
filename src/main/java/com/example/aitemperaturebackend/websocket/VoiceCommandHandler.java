package com.example.aitemperaturebackend.websocket;

import com.example.aitemperaturebackend.Service.NluService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class VoiceCommandHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final NluService nluService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public VoiceCommandHandler(NluService nluService) {
        this.nluService = nluService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        System.out.println("Voice command connection established: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        String receivedText = message.getPayload();
        System.out.println("Received voice text from " + session.getId() + ": " + receivedText);

        // 使用NLU服务解析文本
        Object command = nluService.parseCommand(receivedText);

        // 将指令序列化为JSON并发送回前端
        String jsonCommand = objectMapper.writeValueAsString(command);
        session.sendMessage(new TextMessage(jsonCommand));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        System.out.println("Voice command connection closed: " + session.getId());
    }
}