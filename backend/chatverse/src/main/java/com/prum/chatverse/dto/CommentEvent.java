package com.prum.chatverse.dto;

public record CommentEvent(
    Long postId,
    CommentResponse comment,
    int commentCount
) {}