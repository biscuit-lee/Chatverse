package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.dto.UserInfoResponse;
import com.prum.chatverse.entity.Post;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.PostRepository;
import com.prum.chatverse.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private UserService userService;

    private User buildUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("bob");
        user.setBio("Hello there");
        user.setFollowers(10);
        user.setFollowing(5);
        user.setProfilePictureUrl("http://example.com/bob.png");
        return user;
    }

    @Test
    void whenGetUserInfo_shouldReturnMappedResponse() {
        User user = buildUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserInfoResponse response = userService.getUserInfo(1L);

        assertEquals(1L, response.id());
        assertEquals("bob", response.username());
        assertEquals("Hello there", response.bio());
        assertEquals(10, response.followers());
        assertEquals(5, response.following());
        assertEquals("http://example.com/bob.png", response.profilePictureUrl());
    }

    @Test
    void whenGetUserInfoUserNotFound_shouldThrowException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> userService.getUserInfo(99L));
    }

    @Test
    void whenGetUserByUsername_shouldReturnUser() {
        User user = buildUser();
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(user));

        User result = userService.getUserByUsername("bob");

        assertEquals("bob", result.getUsername());
    }

    @Test
    void whenGetUserByUsernameNotFound_shouldThrowException() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> userService.getUserByUsername("ghost"));
    }

    @Test
    void whenGetPostByUserId_shouldReturnMappedPage() {
        User author = buildUser();

        Post post = new Post();
        post.setId(10L);
        post.setContent("My first post");
        post.setAuthor(author);
        post.setLikes(3);
        post.setDislikes(1);
        post.setCommentsCount(2);

        Page<Post> page = new PageImpl<>(List.of(post));
        PageRequest pageable = PageRequest.of(0, 10);

        when(postRepository.findByAuthorId(eq(1L), any())).thenReturn(page);

        Page<PostResponse> result = userService.getPostbyUserId(1L, pageable);

        assertEquals(1, result.getTotalElements());
        PostResponse first = result.getContent().get(0);
        assertEquals(10L, first.id());
        assertEquals("My first post", first.text());
        assertEquals("bob", first.username());
        assertEquals(3, first.likes());
        assertEquals(1, first.dislikes());
        assertEquals(2, first.commentCount());
    }
}
