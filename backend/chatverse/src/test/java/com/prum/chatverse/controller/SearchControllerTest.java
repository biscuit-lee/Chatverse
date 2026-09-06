package com.prum.chatverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.prum.chatverse.config.SecurityConfig;
import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.dto.UserInfoResponse;
import com.prum.chatverse.security.ApiKeyFilter;
import com.prum.chatverse.security.JwtAuthFilter;
import com.prum.chatverse.service.ApiKeyService;
import com.prum.chatverse.service.JwtService;
import com.prum.chatverse.service.SearchService;

@WebMvcTest(SearchController.class)
@AutoConfigureMockMvc(addFilters = false)
public class SearchControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SearchService searchService;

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
    void shouldSearchPosts() throws Exception {
        PostResponse post = new PostResponse(
                1L, "hello world", LocalDateTime.now(), "bob", 1L, 2, 0, 1, null
        );
        when(searchService.searchPost(eq("hello"), any()))
                .thenReturn(new PageImpl<>(List.of(post)));

        mockMvc.perform(get("/api/search/posts").param("q", "hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].text").value("hello world"));
    }

    @Test
    void shouldSearchUsers() throws Exception {
        UserInfoResponse user = new UserInfoResponse(5L, "bobby", "bio", 1, 2, null);
        when(searchService.searchUser(eq("bo"), any()))
                .thenReturn(new PageImpl<>(List.of(user)));

        mockMvc.perform(get("/api/search/users").param("q", "bo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(5))
                .andExpect(jsonPath("$.content[0].username").value("bobby"));
    }
}
