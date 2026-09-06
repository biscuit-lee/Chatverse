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
import com.prum.chatverse.entity.Post;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.DislikeRepository;
import com.prum.chatverse.repository.FollowRepository;
import com.prum.chatverse.repository.LikeRepository;
import com.prum.chatverse.repository.PostRepository;

@ExtendWith(MockitoExtension.class)
public class TimelineServiceTest {

    @Mock
    private FollowRepository followRepository;

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private DislikeRepository dislikeRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private TimelineService timelineService;

    private User buildUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("bob");
        user.setProfilePictureUrl("http://example.com/bob.png");
        return user;
    }

    private Post buildPost() {
        Post post = new Post();
        post.setId(10L);
        post.setContent("Timeline post");
        post.setAuthor(buildUser());
        post.setLikes(7);
        post.setDislikes(2);
        post.setCommentsCount(5);
        return post;
    }

    private Page<Post> buildPage() {
        return new PageImpl<>(List.of(buildPost()));
    }

    @Test
    void whenSortTypeHot_shouldUseScoreDesc() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(postRepository.findAllByScoreDesc(any())).thenReturn(buildPage());

        Page<PostResponse> result = timelineService.getFeed("hot", pageable);

        verify(postRepository).findAllByScoreDesc(any());
        assertEquals(1, result.getTotalElements());
        assertEquals("Timeline post", result.getContent().get(0).text());
    }

    @Test
    void whenSortTypeNew_shouldUseOrderByCreatedAtDesc() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Post> page = buildPage();
        when(postRepository.findAllByOrderByCreatedAtDesc(any())).thenReturn(page);

        Page<PostResponse> result = timelineService.getFeed("new", pageable);

        verify(postRepository).findAllByOrderByCreatedAtDesc(any());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void whenSortTypeDefault_shouldUseOrderByCreatedAtDesc() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(postRepository.findAllByOrderByCreatedAtDesc(any())).thenReturn(buildPage());

        Page<PostResponse> result = timelineService.getFeed("something", pageable);

        verify(postRepository).findAllByOrderByCreatedAtDesc(any());
        assertEquals(1, result.getTotalElements());
    }
}
