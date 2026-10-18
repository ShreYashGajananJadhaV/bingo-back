package com.example.bingo_back.config;

import com.example.bingo_back.components.WebSocketHandshakeInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ConcurrentTaskScheduler;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.sockjs.transport.handler.DefaultSockJsService;

import java.util.concurrent.ThreadFactory;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfigutation implements WebSocketMessageBrokerConfigurer {

//"https://shreyashgajananjadhav.github.io",

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry){
        registry.addEndpoint("/ws")
                .setAllowedOrigins("https://shreyashgajananjadhav.github.io")
                .addInterceptors(webSocketHandshakeInterceptor())
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/queue", "/user");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
        registration.setSendTimeLimit(15 * 1000);
    }
    @Bean
    public WebSocketHandshakeInterceptor webSocketHandshakeInterceptor(){
        return new WebSocketHandshakeInterceptor();
    }
}
