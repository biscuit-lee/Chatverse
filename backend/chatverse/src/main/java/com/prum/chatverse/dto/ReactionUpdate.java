package com.prum.chatverse.dto;

public record ReactionUpdate(
    String type,
    Long id,
    int likes,
    int dislikes
) {}