package com.prum.chatverse.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import com.prum.chatverse.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import com.prum.chatverse.dto.*;
import com.prum.chatverse.entity.*;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final DislikeRepository dislikeRepository;
    private final RealtimeService realtimeService;
    private final EntityManager entityManager;
    public PostService(PostRepository postRepository, UserRepository userRepository, LikeRepository likeRepository, DislikeRepository dislikeRepository, RealtimeService realtimeService, EntityManager entityManager) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.likeRepository = likeRepository;
        this.dislikeRepository = dislikeRepository;
        this.realtimeService = realtimeService;
        this.entityManager = entityManager;
    }
    
    public PostResponse createPost(CreatePostRequest createPostRequest, String username){
        Post newPost = new Post();

        User author = userRepository.findByUsername(username).orElseThrow();
        
        newPost.setContent(createPostRequest.content());
        newPost.setAuthor(author);
        Post savedPost = this.postRepository.save(newPost);

        PostResponse response = new PostResponse(
            savedPost.getId(),
            savedPost.getContent(),
            savedPost.getCreatedAt(),
            savedPost.getAuthor().getUsername(),
            savedPost.getAuthor().getId(),
            savedPost.getLikes(), 
            savedPost.getDislikes(), 
            savedPost.getCommentsCount(),
            savedPost.getAuthor().getProfilePictureUrl()
        );

        realtimeService.publishNewPost(response);

        return response;

    }

    @Transactional
    public Post likePost(Long id, String username){
        User liker = userRepository.findByUsername(username).orElseThrow();
        Post targetPost = postRepository.findById(id).orElseThrow();

        // Check if already liked the post 
        if (likeRepository.existsByLikerAndPost(liker, targetPost)){
            throw new IllegalStateException("You already liked the post");
        }

        
        Like likeObj = new Like();
        likeObj.setLiker(liker);
        likeObj.setPost(targetPost);


        try {
            likeRepository.save(likeObj);
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("You already liked the post", exception);
        }
        postRepository.addLikesById(targetPost.getId());
        entityManager.refresh(targetPost);
        realtimeService.publishReaction(new ReactionUpdate(
            "post", targetPost.getId(), targetPost.getLikes(), targetPost.getDislikes()
        ));

        return targetPost;
    }

    @Transactional
    public Post dislikePost(Long id, String username){
    User disliker = userRepository.findByUsername(username).orElseThrow();
    Post targetPost = postRepository.findById(id).orElseThrow();

    // Check if already liked the post 
    if (dislikeRepository.existsByDislikerAndPost(disliker, targetPost)){
        throw new IllegalStateException("You already disliked the post");
    }

    
    Dislike dislikeObj = new Dislike();
    dislikeObj.setDisliker(disliker);
    dislikeObj.setPost(targetPost);



    try {
        dislikeRepository.save(dislikeObj);
    } catch (DataIntegrityViolationException exception) {
        throw new IllegalStateException("You already disliked the post", exception);
    }
    postRepository.addDislikesById(targetPost.getId());
    entityManager.refresh(targetPost);

    realtimeService.publishReaction(new ReactionUpdate(
        "post", targetPost.getId(), targetPost.getLikes(), targetPost.getDislikes()
    ));

    return targetPost;
}
    
}
