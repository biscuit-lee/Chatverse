package com.prum.chatverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.prum.chatverse.config.SecurityConfig;
import com.prum.chatverse.entity.Comment;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.security.ApiKeyFilter;
import com.prum.chatverse.security.JwtAuthFilter;
import com.prum.chatverse.service.ApiKeyService;
import com.prum.chatverse.service.CommentService;
import com.prum.chatverse.service.JwtService;

@WebMvcTest(CommentController.class)
@AutoConfigureMockMvc(addFilters = false)
public class CommentControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CommentService commentService;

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

    private Comment buildComment(int likes, int dislikes) {
        User author = new User();
        author.setId(1L);
        author.setUsername("bob");

        Comment comment = new Comment();
        comment.setId(10L);
        comment.setLikes(likes);
        comment.setDislikes(dislikes);
        comment.setAuthor(author);
        return comment;
    }

    @Test
    void shouldLikeComment() throws Exception {
        when(commentService.likeComment(eq(10L), eq("bob")))
                .thenReturn(buildComment(5, 1));

        mockMvc.perform(
                post("/api/comments/10/like")
                        .principal(() -> "bob")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.liked").value(true))
        .andExpect(jsonPath("$.likeCount").value(5));
    }

    @Test
    void shouldDislikeComment() throws Exception {
        when(commentService.dislikeComment(eq(10L), eq("bob")))
                .thenReturn(buildComment(2, 4));

        mockMvc.perform(
                post("/api/comments/10/dislike")
                        .principal(() -> "bob")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.disliked").value(true))
        .andExpect(jsonPath("$.dislikeCount").value(4));
    }
}
