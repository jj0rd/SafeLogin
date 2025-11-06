package com.webproject.safelogin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;

import java.util.Map;


@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        System.out.println("✅ WebSocket endpoint /ws registered");

        registry.addEndpoint("/ws/websocket")
                .addInterceptors(new HttpSessionHandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(
                            ServerHttpRequest request,
                            ServerHttpResponse response,
                            WebSocketHandler wsHandler,
                            Map<String, Object> attributes) throws Exception {

                        System.out.println("🔗 Handshake request from: " + request.getHeaders().getOrigin());
                        System.out.println("🔑 Session attributes will be copied to WebSocket session");

                        // This will copy HTTP session attributes (including authentication) to WebSocket session
                        return super.beforeHandshake(request, response, wsHandler, attributes);
                    }

                    @Override
                    public void afterHandshake(
                            ServerHttpRequest request,
                            ServerHttpResponse response,
                            WebSocketHandler wsHandler,
                            Exception exception) {
                        System.out.println("✅ Handshake completed successfully");
                        super.afterHandshake(request, response, wsHandler, exception);
                    }
                })
                .setAllowedOriginPatterns("http://localhost:5173", "http://127.0.0.1:5173");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Prefix for messages sent from client to server
        registry.setApplicationDestinationPrefixes("/app");

        // Enable simple in-memory broker for broadcasting
        registry.enableSimpleBroker("/topic", "/queue");

        // Prefix for user-specific destinations
        registry.setUserDestinationPrefix("/user");
    }
}
