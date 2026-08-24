package com.prum.chatverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.prum.chatverse.entity.Comment;
import com.prum.chatverse.entity.CommentLike;
import com.prum.chatverse.entity.User;

public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {

    boolean existsByLikerAndComment(User liker, Comment comment);
}
