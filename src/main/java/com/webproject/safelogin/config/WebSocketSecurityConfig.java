package com.webproject.safelogin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.messaging.MessageSecurityMetadataSourceRegistry;
import org.springframework.security.config.annotation.web.socket.AbstractSecurityWebSocketMessageBrokerConfigurer;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

/**
 * WebSocket Security Configuration
 * This configuration uses the new Spring Security 6.x WebSocket API
 * and does NOT enforce CSRF protection on WebSocket messages
 */
@Configuration
@EnableWebSocketSecurity
public class WebSocketSecurityConfig {

    /**
     * Configure authorization for WebSocket messages
     * CSRF protection is NOT automatically added when using this approach
     */
    @Bean
    public AuthorizationManager<Message<?>> messageAuthorizationManager(
            MessageMatcherDelegatingAuthorizationManager.Builder messages) {

        messages
                // Allow to connect messages (null destination = handshake)
                .nullDestMatcher().permitAll()
                // Allow sending messages to /app/**
                .simpDestMatchers("/app/**").permitAll()
                // Allow subscriptions to /topic/** and /queue/**
                .simpSubscribeDestMatchers("/topic/**").permitAll()
                .simpSubscribeDestMatchers("/queue/**").permitAll()
                // Allow all other messages
                .anyMessage().permitAll();

        return messages.build();
    }}