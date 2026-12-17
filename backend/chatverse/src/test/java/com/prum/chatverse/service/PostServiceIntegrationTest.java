package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.prum.chatverse.dto.CreateCommentRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.prum.chatverse.entity.Post;
import com.prum.chatverse.entity.ApiKey;
import com.prum.chatverse.entity.Comment;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.CommentRepository;
import com.prum.chatverse.repository.ApiKeyRepository;
import com.prum.chatverse.repository.LikeRepository;
import com.prum.chatverse.repository.PostRepository;
import com.prum.chatverse.repository.UserRepository;

@SpringBootTest(properties = {
    "spring.jpa.open-in-view=false",
    "chatverse.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@AutoConfigureMockMvc
@Testcontainers
class PostServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    PostService postService;

    @Autowired
    CommentService commentService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    LikeRepository likeRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    MockMvc mvc;

    @Autowired
    ApiKeyService apiKeyService;

    @Autowired
    ApiKeyRepository apiKeyRepository;

    @MockitoBean
    RealtimeService realtimeService;

    @Autowired
    UserService userService;

    @Autowired
    TransactionTemplate transactions;

    @Test
    void committedCommentIsVisibleThroughFreshReads() throws Exception {
        String username = createUsers("reader", 1).getFirst();
        Post parent = createPost(username);
        Long authorId = parent.getAuthor().getId();
        var key = apiKeyService.generateApiKey(parent.getAuthor(), "fixture");

        mvc.perform(post("/api/posts/{id}/comment", parent.getId())
                .header("X-API-KEY", key.rawApiKey())
                .contentType("application/json").content("{\"content\":\"hello\"}"))
                .andExpect(status().isOk());
        assertCounts(parent.getId(), 1);
        verify(realtimeService).publishComment(argThat(event ->
                event.postId().equals(parent.getId()) && event.commentCount() == 1));

        var comment = commentService.getCommentsByPostId(parent.getId()).getFirst();
        assertEquals("hello", comment.text());
        assertNull(userService.getUserInfo(authorId).bio());
        jdbc.update("UPDATE comment SET likes = 1 WHERE id = ?", comment.id());
        jdbc.update("UPDATE users SET bio = 'updated' WHERE id = ?", authorId);
        assertEquals(1, commentService.getCommentsByPostId(parent.getId()).getFirst().likes());
        assertEquals("updated", userService.getUserInfo(authorId).bio());
    }

    @Test
    void concurrentCommentsIncrementTheSameParent() throws Exception {
        List<String> users = createUsers("writer", 10);
        Post parent = createPost(users.getFirst());
        runConcurrently(users, username -> commentService.createComment(
                username, parent.getId(), new CreateCommentRequest(username)));
        assertCounts(parent.getId(), 10);
    }

    @Test
    void rollbackDiscardsBothWritesAndSuppressesPublication() {
        String username = createUsers("rollback", 1).getFirst();
        Long id = createPost(username).getId();
        transactions.executeWithoutResult(status -> {
            commentService.createComment(username, id, new CreateCommentRequest("temporary"));
            assertCounts(id, 1);
            verifyNoInteractions(realtimeService);
            status.setRollbackOnly();
        });
        assertCounts(id, 0);
        verifyNoInteractions(realtimeService);
    }

    private void assertCounts(Long postId, int expected) {
        assertEquals(expected, jdbc.queryForObject(
                "SELECT count(*) FROM comment WHERE post_id = ?", Integer.class, postId));
        assertEquals(expected, jdbc.queryForObject(
                "SELECT comments_count FROM post WHERE id = ?", Integer.class, postId));
    }

    @Test
    void installedSchemaSupportsIndexedSearch() {
        assertEquals(3, jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE success AND type = 'SQL'", Integer.class));
        String username = createUsers("search", 1).getFirst();
        Post post = createPost(username);
        jdbc.update("UPDATE post SET content = 'Otters swimming' WHERE id = ?", post.getId());

        var hits = postRepository.search("otter", PageRequest.of(0, 1));
        assertEquals(1, hits.getTotalElements());
        assertEquals(post.getId(), hits.getContent().getFirst().getId());
        assertEquals(true, jdbc.queryForObject("""
                SELECT i.indisvalid AND am.amname = 'gin'
                FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid
                JOIN pg_am am ON am.oid = c.relam
                WHERE i.indexrelid = 'post_search_indx'::regclass
                """, Boolean.class));
    }

    @Test
    @Transactional
    void searchPredicateCanUseGin() {
        jdbc.execute("SET LOCAL enable_seqscan = off");
        var plan = jdbc.queryForList("""
                EXPLAIN SELECT * FROM post WHERE search_vector @@ plainto_tsquery('english', 'otter')
                ORDER BY ts_rank(search_vector, plainto_tsquery('english', 'otter')) DESC
                """, String.class);
        assertTrue(plan.stream().anyMatch(line -> line.contains("post_search_indx")));
    }

    @Test
    void canQueryDatabase() {
        Integer result = jdbc.queryForObject("SELECT 1", Integer.class);

        assertEquals(1, result);
    }

    @Test
    void deactivatingAStoredApiKeyDeniesTheNextRequest() throws Exception {
        User user = new User();
        user.setUsername("revocation-test-user");
        user = userRepository.save(user);
        var issued = apiKeyService.generateApiKey(user, "revocation-test");

        mvc.perform(get("/api/posts?sortType=new").header("X-API-KEY", issued.rawApiKey()))
                .andExpect(status().isOk());

        ApiKey stored = apiKeyRepository.findById(issued.id()).orElseThrow();
        stored.setActive(false);
        apiKeyRepository.save(stored);

        mvc.perform(get("/api/posts?sortType=new").header("X-API-KEY", issued.rawApiKey()))
                .andExpect(status().isUnauthorized());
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

    @Test
    void concurrentPostDislikesShouldNotBeLost() throws Exception {
        List<String> usernames = createUsers("postDislike", 10);
        Post post = createPost(usernames.get(0));

        runConcurrently(usernames, username -> postService.dislikePost(post.getId(), username));

        Post updated = postRepository.findById(post.getId()).orElseThrow();
        assertEquals(10, updated.getDislikes());
    }

    @Test
    void concurrentCommentLikesShouldNotBeLost() throws Exception {
        List<String> usernames = createUsers("commentLike", 10);
        Comment comment = createComment(usernames.get(0));

        runConcurrently(usernames, username -> commentService.likeComment(comment.getId(), username));

        Comment updated = commentRepository.findById(comment.getId()).orElseThrow();
        assertEquals(10, updated.getLikes());
    }

    @Test
    void concurrentCommentDislikesShouldNotBeLost() throws Exception {
        List<String> usernames = createUsers("commentDislike", 10);
        Comment comment = createComment(usernames.get(0));

        runConcurrently(usernames, username -> commentService.dislikeComment(comment.getId(), username));

        Comment updated = commentRepository.findById(comment.getId()).orElseThrow();
        assertEquals(10, updated.getDislikes());
    }

    @Test
    void concurrentDuplicateReactionsShouldReturnAlreadyReactedErrors() throws Exception {
        String username = createUsers("duplicateReaction", 1).get(0);
        User user = userRepository.findByUsername(username).orElseThrow();
        Post post = createPost(username);
        Comment comment = createComment(username);

        assertOneDuplicateRejected(() -> postService.likePost(post.getId(), username), "You already liked the post");
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM likes WHERE liker_id = ? AND post_id = ?",
                Integer.class, user.getId(), post.getId()));
        assertEquals(1, postRepository.findById(post.getId()).orElseThrow().getLikes());

        assertOneDuplicateRejected(() -> postService.dislikePost(post.getId(), username), "You already disliked the post");
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM dislike WHERE disliker_id = ? AND post_id = ?",
                Integer.class, user.getId(), post.getId()));
        assertEquals(1, postRepository.findById(post.getId()).orElseThrow().getDislikes());

        assertOneDuplicateRejected(() -> commentService.likeComment(comment.getId(), username), "You already liked this comment");
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM comment_likes WHERE liker_id = ? AND comment_id = ?",
                Integer.class, user.getId(), comment.getId()));
        assertEquals(1, commentRepository.findById(comment.getId()).orElseThrow().getLikes());

        assertOneDuplicateRejected(() -> commentService.dislikeComment(comment.getId(), username), "You already disliked this comment");
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM comment_dislikes WHERE disliker_id = ? AND comment_id = ?",
                Integer.class, user.getId(), comment.getId()));
        assertEquals(1, commentRepository.findById(comment.getId()).orElseThrow().getDislikes());
    }

    private List<String> createUsers(String prefix, int count) {
        String uniquePrefix = prefix + UUID.randomUUID().toString().replace("-", "");
        List<String> usernames = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            User user = new User();
            user.setUsername(uniquePrefix + i);
            userRepository.save(user);
            usernames.add(user.getUsername());
        }
        return usernames;
    }

    private Post createPost(String authorUsername) {
        User author = userRepository.findByUsername(authorUsername).orElseThrow();
        Post post = new Post();
        post.setContent("Reaction integration test post");
        post.setAuthor(author);
        return postRepository.save(post);
    }

    private Comment createComment(String authorUsername) {
        User author = userRepository.findByUsername(authorUsername).orElseThrow();
        Post post = createPost(authorUsername);
        Comment comment = new Comment();
        comment.setContent("Reaction integration test comment");
        comment.setAuthor(author);
        comment.setPost(post);
        return commentRepository.save(comment);
    }

    private void runConcurrently(List<String> usernames, Consumer<String> operation) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(usernames.size());
        CountDownLatch ready = new CountDownLatch(usernames.size());
        CountDownLatch start = new CountDownLatch(1);

        try {
            List<Future<?>> futures = new ArrayList<>();
            for (String username : usernames) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    operation.accept(username);
                    return null;
                }));
            }

            if (!ready.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Concurrent tasks did not become ready");
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private void assertOneDuplicateRejected(Runnable operation, String expectedMessage) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            List<Future<RuntimeException>> futures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    try {
                        operation.run();
                        return null;
                    } catch (RuntimeException exception) {
                        return exception;
                    }
                }));
            }

            if (!ready.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Duplicate reaction tasks did not become ready");
            }
            start.countDown();
            RuntimeException first = futures.get(0).get(30, TimeUnit.SECONDS);
            RuntimeException second = futures.get(1).get(30, TimeUnit.SECONDS);

            assertEquals(1, (first == null ? 1 : 0) + (second == null ? 1 : 0));
            RuntimeException rejection = first == null ? second : first;
            assertInstanceOf(IllegalStateException.class, rejection);
            assertEquals(expectedMessage, rejection.getMessage());
        } finally {
            executor.shutdownNow();
        }
    }
}


