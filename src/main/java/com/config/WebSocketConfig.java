package com.config;

import org.springframework.context.annotation.Configuration;


@Configuration
public class WebSocketConfig {
    // WebSocket/STOMP yapılandırması opsiyonel olarak eklenebilir.
    // Eğer websocket çalıştırılacaksa aşağıdaki kodu geri getirin ve
    // mevcut classpath'e spring-websocket eklendiğinden emin olun.
    //
    // @EnableWebSocketMessageBroker
    // public class WebSocketConfigImpl implements WebSocketMessageBrokerConfigurer {
    //     @Override
    //     public void configureMessageBroker(MessageBrokerRegistry config) {
    //         config.enableSimpleBroker("/topic", "/queue");
    //         config.setApplicationDestinationPrefixes("/app");
    //     }
    //     @Override
    //     public void registerStompEndpoints(StompEndpointRegistry registry) {
    //         registry.addEndpoint("/ws").setAllowedOrigins("http://localhost:5173", "http://127.0.0.1:5173").withSockJS();
    //     }
    // }
}

