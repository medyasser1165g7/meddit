package com.arthur.meddit.Controllers;

import com.arthur.meddit.DTOs.ArticleDto;
import com.arthur.meddit.DTOs.ArticleListItemDto;
import com.arthur.meddit.DTOs.ArticleResponseDto;
import com.arthur.meddit.DTOs.CommentDto;
import com.arthur.meddit.DTOs.CommentResponseDto;
import com.arthur.meddit.DTOs.PaginatedResponse;
import com.arthur.meddit.DTOs.UserResponseDto;
import com.arthur.meddit.Services.ArticleService;
import com.arthur.meddit.Services.CommentService;
import com.arthur.meddit.Services.SavedArticleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class ArticleController {
    private final ArticleService articleService;
    private final CommentService commentService;
    private final SavedArticleService savedArticleService;

    @GetMapping("/articles")
    public PaginatedResponse<ArticleListItemDto> listArticles(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(required = false) String q) {
        return articleService.getArticles(page, size, q);
    }

    @PostMapping("/articles")
    public ResponseEntity<ArticleResponseDto> createArticle(
            @Valid @RequestBody ArticleDto request, Authentication authentication) {
        ArticleResponseDto created = articleService.createArticle(request, authentication);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/articles/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/articles/{id}")
    public ArticleResponseDto getArticle(@PathVariable Long id) {
        return articleService.getArticle(id);
    }

    @PutMapping("/articles/{id}")
    public ArticleResponseDto updateArticle(@PathVariable Long id, @Valid @RequestBody ArticleDto request,
                                             Authentication authentication) {
        return articleService.updateArticle(id, request, authentication);
    }

    @DeleteMapping("/articles/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id, Authentication authentication) {
        articleService.deleteArticle(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/articles")
    public List<ArticleListItemDto> myArticles(Authentication authentication) {
        return articleService.getMyArticles(authentication);
    }

    @GetMapping("/me")
    public UserResponseDto currentUser(Authentication authentication) {
        return articleService.getCurrentUser(authentication);
    }

    @GetMapping("/articles/{id}/comments")
    public List<CommentResponseDto> getComments(@PathVariable Long id) {
        return commentService.getComments(id);
    }

    @PostMapping("/articles/{id}/comments")
    public ResponseEntity<CommentResponseDto> createComment(@PathVariable Long id,
            @Valid @RequestBody CommentDto request, Authentication authentication) {
        CommentResponseDto created = commentService.createComment(id, request, authentication);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/comments/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id, Authentication authentication) {
        commentService.deleteComment(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/articles/{id}/save")
    public ResponseEntity<Void> saveArticle(@PathVariable Long id, Authentication authentication) {
        savedArticleService.save(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/articles/{id}/save")
    public ResponseEntity<Void> unsaveArticle(@PathVariable Long id, Authentication authentication) {
        savedArticleService.unsave(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/saved")
    public List<ArticleListItemDto> savedArticles(Authentication authentication) {
        return savedArticleService.getSaved(authentication);
    }
}
