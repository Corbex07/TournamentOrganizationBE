package nl.fontys.tournamentorganization.Misc;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.invocation.HandlerMethodArgumentResolver;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.AuthorizationChannelInterceptor;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;
import org.springframework.security.messaging.context.AuthenticationPrincipalArgumentResolver;
import org.springframework.security.messaging.context.SecurityContextChannelInterceptor;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;

@Configuration
public class WebSocketSecurityConfig
        implements WebSocketMessageBrokerConfigurer {


    private final TeamChatAuthorizationManager teamChatAuthorizationManager;

    public WebSocketSecurityConfig(
            TeamChatAuthorizationManager teamChatAuthorizationManager) {

        this.teamChatAuthorizationManager = teamChatAuthorizationManager;
    }

    private AuthorizationManager<Message<?>> messageAuthorizationManager() {

        return MessageMatcherDelegatingAuthorizationManager.builder()

                .nullDestMatcher().authenticated()

                .simpSubscribeDestMatchers(
                        "/topic/team/{teamId}/chat"
                ).access(teamChatAuthorizationManager)

                .simpTypeMatchers(
                        SimpMessageType.SUBSCRIBE
                ).denyAll()

                .simpDestMatchers(
                        "/app/team/{teamId}/chat"
                ).access(teamChatAuthorizationManager)

                .anyMessage().denyAll()

                .build();
    }

    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration) {

        AuthorizationChannelInterceptor authorizationInterceptor =
                new AuthorizationChannelInterceptor(
                        messageAuthorizationManager()
                );

        registration.interceptors(
                new SecurityContextChannelInterceptor(),
                authorizationInterceptor
        );
    }

    @Override
    public void addArgumentResolvers(
            List<HandlerMethodArgumentResolver> argumentResolvers) {

        argumentResolvers.add(
                new AuthenticationPrincipalArgumentResolver()
        );
    }
}