package com.example.socket_server.handler;

import com.example.socket_server.service.WebSocketSessionService;
import com.example.socket_server.models.WebSocketMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
public class CustomWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private WebSocketSessionService sessionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessionService.addSession(session);
        log.info("New connection established. Session ID: {}, Total sessions: {}",
                session.getId(), sessionService.getActiveSessionCount());

        // Send welcome message
        WebSocketMessage welcomeMessage = WebSocketMessage.builder()
                .type("SYSTEM")
                .content("Welcome! You are connected to WebSocket server.")
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .sender("SERVER")
                .build();

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(welcomeMessage)));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("Received message from session {}: {}", session.getId(), message.getPayload());

        try {
            // Parse incoming message
            WebSocketMessage receivedMessage = objectMapper.readValue(
                    message.getPayload(),
                    WebSocketMessage.class
            );

            // Process message based on type
            WebSocketMessage response = processMessage(session, receivedMessage);

            // Send response back to the client
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));

            // Broadcast to all connected clients if needed
            if ("BROADCAST".equals(receivedMessage.getType())) {
                sessionService.broadcastMessage(
                        WebSocketMessage.builder()
                                .type("BROADCAST")
                                .content(receivedMessage.getContent())
                                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                                .sender(receivedMessage.getSender())
                                .build(),
                        session.getId() // Exclude sender
                );
            }

        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage());

            WebSocketMessage errorMessage = WebSocketMessage.builder()
                    .type("ERROR")
                    .content("Error processing your message: " + e.getMessage())
                    .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .sender("SERVER")
                    .build();

            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorMessage)));
        }
    }

    private WebSocketMessage processMessage(WebSocketSession session, WebSocketMessage message) {
        String sessionId = session.getId();

        switch (message.getType() != null ? message.getType() : "MESSAGE") {
            case "ECHO":
                return WebSocketMessage.builder()
                        .type("ECHO_RESPONSE")
                        .content("Echo: " + message.getContent())
                        .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .sender("SERVER")
                        .build();

            case "STATUS":
                return WebSocketMessage.builder()
                        .type("STATUS_RESPONSE")
                        .content("Active sessions: " + sessionService.getActiveSessionCount())
                        .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .sender("SERVER")
                        .build();

            case "PING":
                return WebSocketMessage.builder()
                        .type("PONG")
                        .content("pong")
                        .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .sender("SERVER")
                        .build();

            default:
                return WebSocketMessage.builder()
                        .type("RESPONSE")
                        .content("Message received: " + message.getContent())
                        .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .sender("SERVER")
                        .build();
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessionService.removeSession(session.getId());
        log.info("Connection closed. Session ID: {}, Reason: {}, Total sessions: {}",
                session.getId(), status.getReason(), sessionService.getActiveSessionCount());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("Transport error for session {}: {}", session.getId(), exception.getMessage());
        sessionService.removeSession(session.getId());
    }
}