package com.example.socket_server.service;

import com.example.socket_server.models.WebSocketMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class WebSocketSessionService {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Autowired
    private ObjectMapper objectMapper;

    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }

    public WebSocketSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public int getActiveSessionCount() {
        return sessions.size();
    }

    public Map<String, WebSocketSession> getAllSessions() {
        return new ConcurrentHashMap<>(sessions);
    }

    public void sendMessageToSession(String sessionId, WebSocketMessage message) {
        WebSocketSession session = sessions.get(sessionId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(message)));
            } catch (IOException e) {
                log.error("Error sending message to session {}: {}", sessionId, e.getMessage());
            }
        }
    }

    public void broadcastMessage(WebSocketMessage message) {
        broadcastMessage(message, null);
    }

    public void broadcastMessage(WebSocketMessage message, String excludeSessionId) {
        sessions.forEach((sessionId, session) -> {
            if (session.isOpen() && !sessionId.equals(excludeSessionId)) {
                try {
                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(message)));
                } catch (IOException e) {
                    log.error("Error broadcasting message to session {}: {}", sessionId, e.getMessage());
                }
            }
        });
    }

    public void broadcastSystemMessage(String content) {
        WebSocketMessage systemMessage = WebSocketMessage.builder()
                .type("SYSTEM")
                .content(content)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .sender("SERVER")
                .build();

        broadcastMessage(systemMessage);
    }
}