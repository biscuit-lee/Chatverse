package com.prum.chatverse.service;

import java.util.List;

import org.hibernate.annotations.Cache;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.prum.chatverse.dto.CommentResponse;
import com.prum.chatverse.dto.CreateCommentRequest;
import com.prum.chatverse.entity.*;
import com.prum.chatverse.repository.*;

import jakarta.validation.Valid;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentLikeRepository commentLikeRepository;
    private final CommentDislikeRepository commentDislikeRepository;
    public CommentService(CommentRepository commentRepository, UserRepository userRepository, PostRepository postRepository, CommentLikeRepository commentLikeRepository, CommentDislikeRepository commentDislikeRepository){
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentLikeRepository = commentLikeRepository;
        this.commentDislikeRepository = commentDislikeRepository;
    }

    public CommentResponse createComment(String username, Long postId, @Valid CreateCommentRequest createCommentRequest){
        Post targetPost = postRepository.findById(postId).orElseThrow();
        User commenter = userRepository.findByUsername(username).orElseThrow();
        String commentContent = createCommentRequest.content();

        if (commentContent == null || commentContent.isBlank()){
            throw new IllegalArgumentException("Comment cannot be blank");
        }
        
        Comment newComment = new Comment();
        newComment.setContent(commentContent);
        newComment.setAuthor(commenter);
        newComment.setPost(targetPost);

        Comment saved = commentRepository.save(newComment);

        return mapToResponse(saved);
    }

    @Cacheable(value = "comments", key = "#postId")
    public List<CommentResponse> getCommentsByPostId(Long postId){
        return commentRepository.findByPostId(postId)
        .stream().map(this::mapToResponse).toList();
    }

    public Comment likeComment(Long commentId, String username) {
        User liker = userRepository.findByUsername(username).orElseThrow();
        Comment targetComment = commentRepository.findById(commentId).orElseThrow();

        if (commentLikeRepository.existsByLikerAndComment(liker, targetComment)) {
            throw new IllegalStateException("You already liked this comment");
        }

        CommentLike commentLike = new CommentLike();
        commentLike.setLiker(liker);
        commentLike.setComment(targetComment);

        targetComment.setLikes(targetComment.getLikes() + 1);

        commentLikeRepository.save(commentLike);

        return targetComment;
    }

    public Comment dislikeComment(Long commentId, String username) {
        User disliker = userRepository.findByUsername(username).orElseThrow();
        Comment targetComment = commentRepository.findById(commentId).orElseThrow();

        if (commentDislikeRepository.existsByDislikerAndComment(disliker, targetComment)) {
            throw new IllegalStateException("You already disliked this comment");
        }

        CommentDislike commentDislike = new CommentDislike();
        commentDislike.setDisliker(disliker);
        commentDislike.setComment(targetComment);

        targetComment.setDislikes(targetComment.getDislikes() + 1);

        commentDislikeRepository.save(commentDislike);

        return targetComment;
    }

    private CommentResponse mapToResponse(Comment comment){

        return new CommentResponse(
            comment.getId(),
            comment.getContent(),
            comment.getAuthor().getId(),
            comment.getAuthor().getUsername(),
            comment.getCreatedAt(),
            comment.getLikes(),
            comment.getDislikes(),
            comment.getAuthor().getProfilePictureUrl()
        );
    }
}
