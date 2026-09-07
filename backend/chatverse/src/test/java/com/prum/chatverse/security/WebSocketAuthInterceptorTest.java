package com.prum.chatverse.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;

import com.prum.chatverse.service.JwtService;

@ExtendWith(MockitoExtension.class)
public class WebSocketAuthInterceptorTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private WebSocketAuthInterceptor interceptor;

    @Test
    void whenValidConnectToken_shouldSetAuthenticatedUser() {
        Message<byte[]> message = connectMessage("Bearer validtoken");

        when(jwtService.isTokenValid("validtoken")).thenReturn(true);
        when(jwtService.extractUsername("validtoken")).thenReturn("bob");

        Message<?> result = interceptor.preSend(message, mock(MessageChannel.class));

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(result);
        assertEquals("bob", accessor.getUser().getName());
    }

    @Test
    void whenMissingAuthHeader_shouldThrowAccessDenied() {
        Message<byte[]> message = connectMessage(null);

        assertThrows(AccessDeniedException.class,
            () -> interceptor.preSend(message, mock(MessageChannel.class)));
    }

    @Test
    void whenNonBearerAuthHeader_shouldThrowAccessDenied() {
        Message<byte[]> message = connectMessage("Basic abc123");

        assertThrows(AccessDeniedException.class,
            () -> interceptor.preSend(message, mock(MessageChannel.class)));
    }

    @Test
    void whenInvalidToken_shouldThrowAccessDenied() {
        Message<byte[]> message = connectMessage("Bearer invalidtoken");

        when(jwtService.isTokenValid("invalidtoken")).thenReturn(false);

        assertThrows(AccessDeniedException.class,
            () -> interceptor.preSend(message, mock(MessageChannel.class)));
    }

    @Test
    void whenNotConnectCommand_shouldPassThrough() {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setSessionId("s1");
        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        Message<?> result = interceptor.preSend(message, mock(MessageChannel.class));

        assertEquals(message, result);
    }

    private Message<byte[]> connectMessage(String authHeader) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        if (authHeader != null) {
            accessor.setNativeHeader("Authorization", authHeader);
        }
        accessor.setSessionId("s1");
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }
}