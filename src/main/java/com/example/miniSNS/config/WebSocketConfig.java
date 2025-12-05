package com.example.miniSNS.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker   // STOMP 기반 웹소켓 메시징 활성화
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        // 클라이언트에서 연결할 엔드포인트 (SockJS가 붙는 지점)
        // React: new SockJS("http://localhost:8080/ws/chat")
        registry.addEndpoint("/ws/chat")
                // 개발 단계: React 로컬 호스트 허용
                .setAllowedOriginPatterns("http://localhost:3000")
                .withSockJS(); // SockJS 사용 (브라우저 호환성 ↑)
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 클라이언트가 구독(subscribe)할 prefix
        // 예: /topic/chatroom/{roomId}
        registry.enableSimpleBroker("/topic");
        // 클라이언트가 send 할 때 사용하는 prefix
        // 예: /app/chat.send
        registry.setApplicationDestinationPrefixes("/app");
    }
}
