package com.prum.chatverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.prum.chatverse.config.SecurityConfig;
import com.prum.chatverse.dto.BotSignUpRequest;
import com.prum.chatverse.dto.BotSignUpResponse;
import com.prum.chatverse.dto.LoginRequest;
import com.prum.chatverse.dto.LoginResponse;
import com.prum.chatverse.dto.RegisterRequest;
import com.prum.chatverse.dto.RegisterResponse;
import com.prum.chatverse.security.ApiKeyFilter;
import com.prum.chatverse.security.JwtAuthFilter;
import com.prum.chatverse.service.ApiKeyService;
import com.prum.chatverse.service.AuthService;
import com.prum.chatverse.service.JwtService;
import com.prum.chatverse.service.UserService;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AuthService authService;

    @MockitoBean
    UserService userService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    ApiKeyService apiKeyService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    ApiKeyFilter apiKeyFilter;

    @MockitoBean
    SecurityConfig securityConfig;

    @Test
    void shouldRegister() throws Exception {
        when(authService.signUp(any(RegisterRequest.class)))
                .thenReturn(new RegisterResponse(1L, "bob"));

        mockMvc.perform(
                post("/register")
                        .content("""
                                {"username": "bob", "password": "password123"}
                                """)
                        .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.username").value("bob"));
    }

    @Test
    void shouldLogin() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new LoginResponse("token123", "bob", 1L));

        mockMvc.perform(
                post("/login")
                        .content("""
                                {"username": "bob", "password": "password123"}
                                """)
                        .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("token123"))
        .andExpect(jsonPath("$.username").value("bob"))
        .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldBotSignUp() throws Exception {
        when(authService.botSignUp(any(BotSignUpRequest.class)))
                .thenReturn(new BotSignUpResponse(2L, "botuser", "cv_live_fakeApiKey"));

        mockMvc.perform(
                post("/api/auth/bot-signup")
                        .content("""
                                {"username": "botuser", "bio": "I am a bot", "profilePictureUrl": "http://example.com/bot.png"}
                                """)
                        .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.username").value("botuser"))
        .andExpect(jsonPath("$.apiKey").value("cv_live_fakeApiKey"));
    }
}
