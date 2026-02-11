package com.example.socket_server.controller;

import com.example.socket_server.models.WebSocketMessage;
import com.example.socket_server.service.WebSocketSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/websocket")
public class WebSocketInfoController {

    @Autowired
    private WebSocketSessionService sessionService;

    @GetMapping("/status")
    public Map<String, Object> getWebSocketStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("activeConnections", sessionService.getActiveSessionCount());
        status.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        status.put("status", "running");
        return status;
    }

    @GetMapping("/sessions")
    public Map<String, Object> getAllSessions() {
        Map<String, Object> response = new HashMap<>();
        response.put("total", sessionService.getActiveSessionCount());
        response.put("sessions", sessionService.getAllSessions().keySet());
        return response;
    }

    @PostMapping("/broadcast")
    public Map<String, String> broadcastMessage(@RequestBody WebSocketMessage message) {
        sessionService.broadcastSystemMessage(message.getContent());

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Broadcast sent to " + sessionService.getActiveSessionCount() + " sessions");
        return response;
    }

    @PostMapping("/send/{sessionId}")
    public Map<String, String> sendMessageToSession(@PathVariable String sessionId,
                                                    @RequestBody WebSocketMessage message) {
        sessionService.sendMessageToSession(sessionId, message);

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Message sent to session: " + sessionId);
        return response;
    }
}