package com.arthur.meddit;

import com.arthur.meddit.Repositories.UserRepository;
import com.arthur.meddit.Repositories.ArticleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BlogApiTests {
    private static final String PASSWORD = "correct-horse-72";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registrationHashesPasswordAndRejectsDuplicateUsernameOrEmail() throws Exception {
        String username = username();
        String email = username + "@example.test";
        register(username, email);

        var stored = userRepository.findByEmail(email).orElseThrow();
        org.junit.jupiter.api.Assertions.assertNotEquals(PASSWORD, stored.getPasswordHash());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(PASSWORD, stored.getPasswordHash()));
        org.junit.jupiter.api.Assertions.assertTrue(stored.getLegacyActive());

        register(username + "other", email, 409);
        register(username, username + "other@example.test", 409);
    }

    @Test
    void publicFeedAndDetailAreReadableButWritesNeedBasicAuthentication() throws Exception {
        String username = username();
        String email = username + "@example.test";
        register(username, email);
        long articleId = createArticle(email, "Public story", "Visible to everyone.");
        org.junit.jupiter.api.Assertions.assertEquals(
                "PUBLISHED", articleRepository.findById(articleId).orElseThrow().getLegacyStatus());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
        mockMvc.perform(get("/api/articles").param("q", "Public story"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Public story"))
                .andExpect(jsonPath("$.content[0].content").doesNotExist());
        mockMvc.perform(get("/api/articles/{id}", articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Visible to everyone."));
        mockMvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"No auth\",\"content\":\"No auth\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/articles"))
                .andExpect(header().doesNotExist("WWW-Authenticate"));
        mockMvc.perform(post("/api/articles").with(httpBasic(email, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"content\":\"Missing a title\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/articles"));
    }

    @Test
    void onlyArticleOwnerCanUpdateOrDelete() throws Exception {
        String owner = username();
        String other = username();
        String ownerEmail = owner + "@example.test";
        String otherEmail = other + "@example.test";
        register(owner, ownerEmail);
        register(other, otherEmail);
        long id = createArticle(ownerEmail, "Before", "Content");

        mockMvc.perform(put("/api/articles/{id}", id).with(httpBasic(otherEmail, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Intrusion\",\"content\":\"No\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/articles/{id}", id).with(httpBasic(ownerEmail, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"After\",\"content\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("After"));
        mockMvc.perform(delete("/api/articles/{id}", id).with(httpBasic(otherEmail, PASSWORD)))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/articles/{id}", id).with(httpBasic(ownerEmail, PASSWORD)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/articles/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void savingIsIdempotentAndSavedArticlesArePrivateToTheCurrentUser() throws Exception {
        String username = username();
        String email = username + "@example.test";
        register(username, email);
        long id = createArticle(email, "Keep this", "Read later.");

        mockMvc.perform(post("/api/articles/{id}/save", id).with(httpBasic(email, PASSWORD)))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/articles/{id}/save", id).with(httpBasic(email, PASSWORD)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/me/saved").with(httpBasic(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].content").doesNotExist());
        mockMvc.perform(get("/api/me/saved")).andExpect(status().isUnauthorized());
    }

    @Test
    void commentCanOnlyBeDeletedByItsAuthor() throws Exception {
        String owner = username();
        String commenter = username();
        String other = username();
        String ownerEmail = owner + "@example.test";
        String commenterEmail = commenter + "@example.test";
        String otherEmail = other + "@example.test";
        register(owner, ownerEmail);
        register(commenter, commenterEmail);
        register(other, otherEmail);
        long articleId = createArticle(ownerEmail, "Conversation", "A public thought.");
        String created = mockMvc.perform(post("/api/articles/{id}/comments", articleId)
                        .with(httpBasic(commenterEmail, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"A reply\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long commentId = Long.parseLong(created.replaceAll(".*\"id\":(\\d+).*", "$1"));
        var storedAuthors = jdbcTemplate.queryForMap(
                "select user_id as canonical_author, author_id as compatibility_author from comments where id = ?",
                commentId);
        org.junit.jupiter.api.Assertions.assertEquals(
                storedAuthors.get("canonical_author"), storedAuthors.get("compatibility_author"));

        mockMvc.perform(get("/api/articles/{id}/comments", articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("A reply"));
        mockMvc.perform(delete("/api/comments/{id}", commentId).with(httpBasic(otherEmail, PASSWORD)))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/comments/{id}", commentId).with(httpBasic(commenterEmail, PASSWORD)))
                .andExpect(status().isNoContent());
    }

    private long createArticle(String email, String title, String content) throws Exception {
        String body = mockMvc.perform(post("/api/articles").with(httpBasic(email, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"content\":\"" + content + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    private void register(String username, String email) throws Exception {
        register(username, email, 201);
    }

    private void register(String username, String email, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + email
                                + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().string(not(containsString("passwordHash"))));
    }

    private String username() {
        return "reader_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
