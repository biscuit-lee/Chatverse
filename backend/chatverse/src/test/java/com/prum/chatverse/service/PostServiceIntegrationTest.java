package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.prum.chatverse.entity.Post;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.LikeRepository;
import com.prum.chatverse.repository.PostRepository;
import com.prum.chatverse.repository.UserRepository;

@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.open-in-view=false"
})
@Testcontainers
class PostServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    PostService postService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    LikeRepository likeRepository;

    @Autowired
    JdbcTemplate jdbc;

    @MockitoBean
    RealtimeService realtimeService;

    @Test
    void canQueryDatabase() {
        Integer result = jdbc.queryForObject("SELECT 1", Integer.class);

        assertEquals(1, result);
    }

    @Test
    void canLikePost() {
        // Arrange
        String username = "testuser";
        String content = "This is a test post";

        // Create a user and save it to the database
        User user = new User();
        user.setUsername(username);
        userRepository.save(user);

        // Create a post and save it to the database
        Post post = new Post();
        post.setContent(content);
        post.setAuthor(user);
        postRepository.save(post);

        // Act
        Post likedPost = postService.likePost(post.getId(), username);

        // Assert
        Post updatedPost = postRepository.findById(post.getId()).orElseThrow();
        assertEquals(1, likedPost.getLikes());
        assertEquals(1, updatedPost.getLikes());
        assertEquals(0, updatedPost.getDislikes());
        assertEquals(true, likeRepository.existsByLikerAndPost(user, updatedPost));
    }

    @Test
    void concurrentLikesShouldNotBeLost() throws Exception {

        int numberOfUsers = 10;

        // Arrange: create 10 different users
        List<String> usernames = new ArrayList<>();

        for (int i = 0; i < numberOfUsers; i++) {
            String username = "concurrentUser" + i;

            User user = new User();
            user.setUsername(username);
            userRepository.save(user);

            usernames.add(username);
        }

        // Create the post
        User author = userRepository.findByUsername(usernames.get(0))
                .orElseThrow();

        Post post = new Post();
        post.setContent("Concurrency test post");
        post.setAuthor(author);

        post = postRepository.save(post);
        Long postId = post.getId();

        // Act: 10 users like the same post concurrently
        ExecutorService executor = Executors.newFixedThreadPool(10);

        try {
            List<Future<?>> futures = new ArrayList<>();

            for (String username : usernames) {
                futures.add(executor.submit(() -> {
                    postService.likePost(postId, username);
                }));
            }

            // Wait for all operations and propagate failures
            for (Future<?> future : futures) {
                future.get();
            }

            // Assert
            Post updated = postRepository.findById(postId)
                    .orElseThrow();

            assertEquals(10, updated.getLikes());
            assertEquals(0, updated.getDislikes());

        } finally {
            executor.shutdown();
        }
    }
}


