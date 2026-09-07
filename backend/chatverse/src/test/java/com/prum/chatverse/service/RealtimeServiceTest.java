package com.prum.chatverse.service;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.prum.chatverse.dto.CommentEvent;
import com.prum.chatverse.dto.CommentResponse;
import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.dto.ReactionUpdate;

import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public class RealtimeServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private RealtimeService realtimeService;

    @Test
    void whenPublishNewPost_shouldSendToTopicPosts() {
        PostResponse post = new PostResponse(
            1L, "hello", LocalDateTime.now(), "bob", 2L, 0, 0, 0, null
        );

        realtimeService.publishNewPost(post);

        verify(messagingTemplate).convertAndSend("/topic/posts", post);
    }

    @Test
    void whenPublishComment_shouldSendToTopicComments() {
        CommentResponse comment = new CommentResponse(
            1L, "nice", 2L, "bob", LocalDateTime.now(), 0, 0, null
        );
        CommentEvent event = new CommentEvent(3L, comment, 1);

        realtimeService.publishComment(event);

        verify(messagingTemplate).convertAndSend("/topic/comments", event);
    }

    @Test
    void whenPublishReaction_shouldSendToTopicReactions() {
        ReactionUpdate update = new ReactionUpdate("post", 4L, 5, 2);

        realtimeService.publishReaction(update);

        verify(messagingTemplate).convertAndSend("/topic/reactions", update);
    }
}