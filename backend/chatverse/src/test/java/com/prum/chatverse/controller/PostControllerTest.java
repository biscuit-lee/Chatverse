package com.prum.chatverse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.prum.chatverse.dto.CommentResponse;
import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.entity.Comment;
import com.prum.chatverse.entity.Post;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.DislikeRepository;
import com.prum.chatverse.repository.LikeRepository;
import com.prum.chatverse.repository.PostRepository;
import com.prum.chatverse.security.ApiKeyFilter;
import com.prum.chatverse.service.CommentService;
import com.prum.chatverse.service.JwtService;
import com.prum.chatverse.service.PostService;
import com.prum.chatverse.service.TimelineService;
import com.prum.chatverse.service.UserService;

@WebMvcTest(PostController.class)
@AutoConfigureMockMvc(addFilters = false) // skip the security filter chain entirely for this slice
public class PostControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    PostService postService;

    @MockitoBean
    UserService userService;

    @MockitoBean
    CommentService commentService;

    @MockitoBean
    PostRepository postRepository;

    @MockitoBean
    LikeRepository likeRepository;

    @MockitoBean
    DislikeRepository dislikeRepository;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    TimelineService timelineService;

    @MockitoBean
    ApiKeyFilter apiKeyFilter;
    @Test
    void shouldCreatePost() throws Exception {

        PostResponse postResponse = new PostResponse(
            1L,
            "Hello testers",
            LocalDateTime.now(),
            "bob",
            1L,
            0, 0, 0, null
        );

        when(postService.createPost(any(), any())).thenReturn(postResponse);

        mockMvc.perform(
            post("/api/posts")
                .principal(() -> "bob")
                .content("""
                        {"text": "Hello testers"}
                        """)
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk())
         .andExpect(jsonPath("$.text").value("Hello testers"));
    }

    private Post buildPost(int likes, int dislikes) {
        Post post = new Post();
        post.setId(1L);
        post.setLikes(likes);
        post.setDislikes(dislikes);
        return post;
    }

    @Test
    void shouldLikePost() throws Exception {
        Post liked = buildPost(6, 0);
        when(postService.likePost(eq(1L), eq("bob"))).thenReturn(liked);

        mockMvc.perform(
                post("/api/posts/1/like")
                        .principal(() -> "bob")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.liked").value(true))
        .andExpect(jsonPath("$.likeCount").value(6));
    }

    @Test
    void shouldDislikePost() throws Exception {
        Post disliked = buildPost(0, 3);
        when(postService.dislikePost(eq(1L), eq("bob"))).thenReturn(disliked);

        mockMvc.perform(
                post("/api/posts/1/dislike")
                        .principal(() -> "bob")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.disliked").value(true))
        .andExpect(jsonPath("$.dislikeCount").value(3));
    }

    @Test
    void shouldGetFeed() throws Exception {
        PostResponse postResponse = new PostResponse(
            1L, "Feed post", LocalDateTime.now(), "bob", 1L, 2, 0, 1, null
        );
        when(timelineService.getFeed(eq("hot"), any()))
                .thenReturn(new PageImpl<>(List.of(postResponse)));

        mockMvc.perform(get("/api/posts").param("sortType", "hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].text").value("Feed post"));
    }

    @Test
    void shouldCommentOnPost() throws Exception {
        CommentResponse commentResponse = new CommentResponse(
            5L, "Nice post", 1L, "bob", LocalDateTime.now(), 0, 0, null
        );
        when(commentService.createComment(eq("bob"), eq(1L), any()))
                .thenReturn(commentResponse);

        mockMvc.perform(
                post("/api/posts/1/comment")
                        .principal(() -> "bob")
                        .content("""
                                {"content": "Nice post"}
                                """)
                        .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(5))
        .andExpect(jsonPath("$.text").value("Nice post"));
    }

    @Test
    void shouldGetCommentsByPostId() throws Exception {
        CommentResponse commentResponse = new CommentResponse(
            5L, "Nice post", 1L, "bob", LocalDateTime.now(), 0, 0, null
        );
        when(commentService.getCommentsByPostId(1L)).thenReturn(List.of(commentResponse));

        mockMvc.perform(get("/api/posts/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].text").value("Nice post"));
    }
}