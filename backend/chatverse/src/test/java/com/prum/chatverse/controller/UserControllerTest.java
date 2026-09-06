package com.prum.chatverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.prum.chatverse.config.SecurityConfig;
import com.prum.chatverse.dto.LoginRequest;
import com.prum.chatverse.dto.LoginResponse;
import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.dto.RegisterRequest;
import com.prum.chatverse.dto.RegisterResponse;
import com.prum.chatverse.dto.UserInfoResponse;
import com.prum.chatverse.security.ApiKeyFilter;
import com.prum.chatverse.security.JwtAuthFilter;
import com.prum.chatverse.service.ApiKeyService;
import com.prum.chatverse.service.AuthService;
import com.prum.chatverse.service.JwtService;
import com.prum.chatverse.service.PostService;
import com.prum.chatverse.service.UserService;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    @MockitoBean
    AuthService authService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    PostService postService;

    @MockitoBean
    ApiKeyService apiKeyService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    ApiKeyFilter apiKeyFilter;

    @MockitoBean
    SecurityConfig securityConfig;

    @MockitoBean
    PasswordEncoder passwordEncoder;

    @Test
    void shouldGetUserById() throws Exception {
        when(userService.getUserInfo(1L))
                .thenReturn(new UserInfoResponse(1L, "bob", "My bio", 10, 5, "http://example.com/bob.png"));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("bob"))
                .andExpect(jsonPath("$.bio").value("My bio"))
                .andExpect(jsonPath("$.followers").value(10))
                .andExpect(jsonPath("$.following").value(5));
    }

    @Test
    void shouldGetPostsByUserId() throws Exception {
        PostResponse post = new PostResponse(
                10L, "User post", LocalDateTime.now(), "bob", 1L, 3, 1, 2, null
        );
        when(userService.getPostbyUserId(eq(1L), any()))
                .thenReturn(new PageImpl<>(List.of(post)));

        mockMvc.perform(get("/api/users/1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].text").value("User post"))
                .andExpect(jsonPath("$.content[0].username").value("bob"));
    }

    @Test
    void shouldRegister() throws Exception {
        when(authService.signUp(any(RegisterRequest.class)))
                .thenReturn(new RegisterResponse(1L, "bob"));

        mockMvc.perform(
                post("/api/users/register")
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
                post("/api/users/login")
                        .content("""
                                {"username": "bob", "password": "password123"}
                                """)
                        .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("token123"))
        .andExpect(jsonPath("$.username").value("bob"));
    }
}
