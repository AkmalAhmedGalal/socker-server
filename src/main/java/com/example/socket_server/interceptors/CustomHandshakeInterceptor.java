package com.example.socket_server.interceptors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Slf4j
@Component
public class CustomHandshakeInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        log.info("Handshake started from: {}", request.getRemoteAddress());

        // You can extract and store additional attributes here
        String query = request.getURI().getQuery();
        if (query != null) {
            attributes.put("query", query);
        }

        // Extract client IP
        String clientIp = request.getRemoteAddress() != null ?
                request.getRemoteAddress().toString() : "unknown";
        attributes.put("clientIp", clientIp);

        return true; // Allow all connections
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        log.info("Handshake completed from: {}", request.getRemoteAddress());
    }
}
