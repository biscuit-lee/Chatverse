package com.prum.chatverse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.prum.chatverse.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment,Long>{
    List<Comment> findByPostId(Long id);

    @Modifying
    @Query("UPDATE Comment c SET c.likes = c.likes + 1 WHERE c.id = :id")
    int addLikesById(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Comment c SET c.dislikes = c.dislikes + 1 WHERE c.id = :id")
    int addDislikesById(@Param("id") Long id);
} 

