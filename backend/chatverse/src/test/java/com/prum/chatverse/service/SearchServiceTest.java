package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.dto.UserInfoResponse;
import com.prum.chatverse.entity.Post;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.PostRepository;
import com.prum.chatverse.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class SearchServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SearchService searchService;

    private User buildUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("bob");
        user.setBio("Hello there");
        user.setFollowers(3);
        user.setFollowing(2);
        user.setProfilePictureUrl("http://example.com/bob.png");
        return user;
    }

    private Post buildPost() {
        Post post = new Post();
        post.setId(10L);
        post.setContent("funny cat video");
        post.setAuthor(buildUser());
        post.setLikes(5);
        post.setDislikes(1);
        post.setCommentsCount(4);
        return post;
    }

    @Test
    void whenSearchPost_shouldReturnMappedPosts() {
        Post post = buildPost();
        Page<Post> page = new PageImpl<>(List.of(post));
        PageRequest pageable = PageRequest.of(0, 10);

        when(postRepository.search(eq("funny"), any())).thenReturn(page);

        Page<PostResponse> result = searchService.searchPost("funny", pageable);

        assertEquals(1, result.getTotalElements());
        PostResponse first = result.getContent().get(0);
        assertEquals(10L, first.id());
        assertEquals("funny cat video", first.text());
        assertEquals("bob", first.username());
        assertEquals(5, first.likes());
        assertEquals(1, first.dislikes());
        assertEquals(4, first.commentCount());

        verify(postRepository).search(eq("funny"), any());
    }

    @Test
    void whenSearchUser_shouldReturnMappedUsers() {
        User user = buildUser();
        Page<User> page = new PageImpl<>(List.of(user));
        PageRequest pageable = PageRequest.of(0, 10);

        when(userRepository.findByUsernameContainingIgnoreCase(eq("bo"), any())).thenReturn(page);

        Page<UserInfoResponse> result = searchService.searchUser("bo", pageable);

        assertEquals(1, result.getTotalElements());
        UserInfoResponse first = result.getContent().get(0);
        assertEquals(1L, first.id());
        assertEquals("bob", first.username());
        assertEquals("Hello there", first.bio());
        assertEquals(3, first.followers());
        assertEquals(2, first.following());
        assertEquals("http://example.com/bob.png", first.profilePictureUrl());

        verify(userRepository).findByUsernameContainingIgnoreCase(eq("bo"), any());
    }
}
