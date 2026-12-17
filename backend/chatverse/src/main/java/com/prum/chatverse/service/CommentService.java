package com.prum.chatverse.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.prum.chatverse.dto.CommentEvent;
import com.prum.chatverse.dto.CommentResponse;
import com.prum.chatverse.dto.CreateCommentRequest;
import com.prum.chatverse.dto.ReactionUpdate;
import com.prum.chatverse.entity.*;
import com.prum.chatverse.repository.*;

import jakarta.validation.Valid;
import jakarta.persistence.EntityManager;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentLikeRepository commentLikeRepository;
    private final CommentDislikeRepository commentDislikeRepository;
    private final RealtimeService realtimeService;
    private final EntityManager entityManager;
    private final ApplicationEventPublisher events;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository,
            PostRepository postRepository, CommentLikeRepository commentLikeRepository,
            CommentDislikeRepository commentDislikeRepository, RealtimeService realtimeService,
            EntityManager entityManager, ApplicationEventPublisher events) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentLikeRepository = commentLikeRepository;
        this.commentDislikeRepository = commentDislikeRepository;
        this.realtimeService = realtimeService;
        this.entityManager = entityManager;
        this.events = events;
    }

    @Transactional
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

        if (postRepository.addCommentsCountById(postId) != 1) {
            throw new IllegalStateException("Expected one parent post for comment");
        }
        entityManager.refresh(targetPost);

        CommentResponse response = mapToResponse(saved);

        events.publishEvent(new CommentEvent(targetPost.getId(), response, targetPost.getCommentsCount()));

        return response;
    }

    @TransactionalEventListener
    public void publishCommittedComment(CommentEvent event) {
        realtimeService.publishComment(event);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByPostId(Long postId){
        return commentRepository.findByPostId(postId)
        .stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public Comment likeComment(Long commentId, String username) {
        User liker = userRepository.findByUsername(username).orElseThrow();
        Comment targetComment = commentRepository.findById(commentId).orElseThrow();

        if (commentLikeRepository.existsByLikerAndComment(liker, targetComment)) {
            throw new IllegalStateException("You already liked this comment");
        }

        CommentLike commentLike = new CommentLike();
        commentLike.setLiker(liker);
        commentLike.setComment(targetComment);

        try {
            commentLikeRepository.save(commentLike);
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("You already liked this comment", exception);
        }
        commentRepository.addLikesById(targetComment.getId());
        entityManager.refresh(targetComment);

        realtimeService.publishReaction(new ReactionUpdate(
            "comment", targetComment.getId(), targetComment.getLikes(), targetComment.getDislikes()
        ));

        return targetComment;
    }

    @Transactional
    public Comment dislikeComment(Long commentId, String username) {
        User disliker = userRepository.findByUsername(username).orElseThrow();
        Comment targetComment = commentRepository.findById(commentId).orElseThrow();

        if (commentDislikeRepository.existsByDislikerAndComment(disliker, targetComment)) {
            throw new IllegalStateException("You already disliked this comment");
        }

        CommentDislike commentDislike = new CommentDislike();
        commentDislike.setDisliker(disliker);
        commentDislike.setComment(targetComment);

        try {
            commentDislikeRepository.save(commentDislike);
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("You already disliked this comment", exception);
        }
        commentRepository.addDislikesById(targetComment.getId());
        entityManager.refresh(targetComment);

        realtimeService.publishReaction(new ReactionUpdate(
            "comment", targetComment.getId(), targetComment.getLikes(), targetComment.getDislikes()
        ));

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
