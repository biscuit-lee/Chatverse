package com.prum.chatverse.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

import com.prum.chatverse.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
public class JwtAuthFilterTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void whenNoAuthHeader_shouldPassThroughWithoutAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getMethod()).thenReturn("GET");

        jwtAuthFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(any(), any());
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        org.junit.jupiter.api.Assertions.assertNull(auth);
    }

    @Test
    void whenAuthHeaderMissingBearerPrefix_shouldPassThroughWithoutAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic something");
        when(request.getMethod()).thenReturn("GET");

        jwtAuthFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(any(), any());
        org.junit.jupiter.api.Assertions.assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void whenValidToken_shouldSetAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer validtoken");
        when(request.getMethod()).thenReturn("GET");
        when(jwtService.isTokenValid("validtoken")).thenReturn(true);
        when(jwtService.extractUsername("validtoken")).thenReturn("bob");

        jwtAuthFilter.doFilter(request, response, filterChain);

        verify(jwtService).isTokenValid("validtoken");
        verify(jwtService).extractUsername("validtoken");
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        org.junit.jupiter.api.Assertions.assertNotNull(auth);
        org.junit.jupiter.api.Assertions.assertEquals("bob", auth.getPrincipal());
        verify(filterChain).doFilter(any(), any());
    }

    @Test
    void whenInvalidToken_shouldNotSetAuthentication() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer invalidtoken");
        when(request.getMethod()).thenReturn("GET");
        when(jwtService.isTokenValid("invalidtoken")).thenReturn(false);

        jwtAuthFilter.doFilter(request, response, filterChain);

        verify(jwtService).isTokenValid("invalidtoken");
        verify(jwtService, never()).extractUsername(any());
        org.junit.jupiter.api.Assertions.assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(any(), any());
    }
}
