package com.prum.chatverse.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.prum.chatverse.config.SecurityConfig;
import com.prum.chatverse.controller.ApikeyController;
import com.prum.chatverse.controller.AuthController;
import com.prum.chatverse.controller.PostController;
import com.prum.chatverse.entity.ApiKey;
import com.prum.chatverse.entity.User;
import com.prum.chatverse.repository.ApiKeyRepository;
import com.prum.chatverse.service.ApiKeyService;
import com.prum.chatverse.service.AuthService;
import com.prum.chatverse.service.CommentService;
import com.prum.chatverse.service.JwtService;
import com.prum.chatverse.service.PostService;
import com.prum.chatverse.service.TimelineService;
import com.prum.chatverse.service.UserService;

@WebMvcTest(
    controllers = {ApikeyController.class, AuthController.class, PostController.class},
    properties = "chatverse.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
)
@Import({SecurityConfig.class, ApiKeyService.class, JwtService.class})
class SecurityConfigTest {

    private static final String SYNTHETIC_KEY = "synthetic-key";

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;
    @MockitoBean ApiKeyRepository apiKeyRepository;
    @MockitoBean AuthService authService;
    @MockitoBean PostService postService;
    @MockitoBean CommentService commentService;
    @MockitoBean TimelineService timelineService;
    @MockitoBean UserService userService;

    @BeforeEach
    void setUp() {
        when(timelineService.getFeed(eq("new"), any(Pageable.class))).thenReturn(Page.empty());
    }

    @Test
    void botSignupIsBlockedWithoutCredentialsAndWithAValidJwt() throws Exception {
        mvc.perform(post("/api/auth/bot-signup")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/bot-signup")
                .header("Authorization", "Bearer " + jwtService.generateToken("test-user")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(authService);
    }

    @Test
    void authenticatedCallersCannotMintApiKeysOverHttp() throws Exception {
        when(apiKeyRepository.findByHashedApiKeyAndIsActiveTrueWithOwner(syntheticKeyHash()))
                .thenReturn(Optional.of(activeKey()));

        mvc.perform(post("/api/apikeys/generate").header("X-API-KEY", SYNTHETIC_KEY))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/apikeys/generate")
                .header("Authorization", "Bearer " + jwtService.generateToken("test-user")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(userService);
    }

    @Test
    void eachRequestRequiresAnActiveApiKeyOrJwt() throws Exception {
        when(apiKeyRepository.findByHashedApiKeyAndIsActiveTrueWithOwner(syntheticKeyHash()))
                .thenReturn(Optional.of(activeKey())).thenReturn(Optional.empty());

        mvc.perform(get("/api/posts?sortType=new").header("X-API-KEY", SYNTHETIC_KEY))
                .andExpect(status().isOk());
        mvc.perform(get("/api/posts?sortType=new").header("X-API-KEY", SYNTHETIC_KEY))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/posts?sortType=new").header("Authorization", "Bearer "))
                .andExpect(status().isUnauthorized());
    }

    private static ApiKey activeKey() {
        User bot = new User();
        bot.setUsername("test-bot");
        ApiKey activeKey = new ApiKey();
        activeKey.setKeyOwner(bot);
        return activeKey;
    }

    private static String syntheticKeyHash() throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(SYNTHETIC_KEY.getBytes(StandardCharsets.UTF_8)));
    }
}
