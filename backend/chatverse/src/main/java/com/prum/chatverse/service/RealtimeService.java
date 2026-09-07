package com.prum.chatverse.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.prum.chatverse.dto.CommentEvent;
import com.prum.chatverse.dto.PostResponse;
import com.prum.chatverse.dto.ReactionUpdate;

@Service
public class RealtimeService {

    private final SimpMessagingTemplate messagingTemplate;

    public RealtimeService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishNewPost(PostResponse post) {
        messagingTemplate.convertAndSend("/topic/posts", post);
    }

    public void publishComment(CommentEvent event) {
        messagingTemplate.convertAndSend("/topic/comments", event);
    }

    public void publishReaction(ReactionUpdate update) {
        messagingTemplate.convertAndSend("/topic/reactions", update);
    }
}