package com.prum.chatverse.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.*;

import com.prum.chatverse.dto.DislikeResponse;
import com.prum.chatverse.dto.LikeResponse;
import com.prum.chatverse.entity.Comment;
import com.prum.chatverse.service.CommentService;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    private final CommentService commentService;
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/{commentId}/like")
    public LikeResponse likeComment(@PathVariable Long commentId, Principal principal) {
        String username = principal.getName();
        Comment resultComment = commentService.likeComment(commentId, username);
        return new LikeResponse(true, resultComment.getLikes());
    }

    @PostMapping("/{commentId}/dislike")
    public DislikeResponse dislikeComment(@PathVariable Long commentId, Principal principal) {
        String username = principal.getName();
        Comment resultComment = commentService.dislikeComment(commentId, username);
        return new DislikeResponse(true, resultComment.getDislikes());
    }
}
