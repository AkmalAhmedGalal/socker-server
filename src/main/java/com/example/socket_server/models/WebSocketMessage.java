package com.example.socket_server.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {
    private String type;
    private String content;
    private String timestamp;
    private String sender;
    private String sessionId; // Optional
    private Object data; // Optional additional data
}
