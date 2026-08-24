package com.prum.chatverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.prum.chatverse.entity.Comment;
import com.prum.chatverse.entity.CommentDislike;
import com.prum.chatverse.entity.User;

public interface CommentDislikeRepository extends JpaRepository<CommentDislike, Long> {

    boolean existsByDislikerAndComment(User disliker, Comment comment);
}
