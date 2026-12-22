package com.arthur.meddit.Services;

import com.arthur.meddit.DTOs.*;
import com.arthur.meddit.Entities.Article;
import com.arthur.meddit.Entities.User;
import com.arthur.meddit.Exceptions.ResourceNotFoundException;
import com.arthur.meddit.Repositories.ArticleRepository;
import com.arthur.meddit.Repositories.CommentRepository;
import com.arthur.meddit.Repositories.SavedArticleRepository;
import com.arthur.meddit.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final SavedArticleRepository savedArticleRepository;

    @Transactional(readOnly = true)
    public PaginatedResponse<ArticleListItemDto> getArticles(int page, int size, String query) {
        PageRequest paging = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        String normalized = query == null ? "" : query.trim();
        Page<Article> result = normalized.isEmpty()
                ? articleRepository.findAll(paging)
                : articleRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrUser_UsernameContainingIgnoreCase(
                        normalized, normalized, normalized, paging);
        return new PaginatedResponse<>(
                result.getContent().stream().map(this::toListItem).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ArticleResponseDto getArticle(Long id) {
        return toDetail(findArticle(id));
    }

    @Transactional
    public ArticleResponseDto createArticle(ArticleDto request, Authentication authentication) {
        User author = getUser(authentication);
        Article article = new Article();
        article.setTitle(request.title().trim());
        article.setContent(request.content());
        article.setCreatedAt(OffsetDateTime.now());
        article.setLegacyStatus("PUBLISHED");
        article.setUser(author);
        return toDetail(articleRepository.save(article));
    }

    @Transactional(readOnly = true)
    public List<ArticleListItemDto> getMyArticles(Authentication authentication) {
        return articleRepository.findByUserOrderByCreatedAtDesc(getUser(authentication))
                .stream().map(this::toListItem).toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDto getCurrentUser(Authentication authentication) {
        User user = getUser(authentication);
        return new UserResponseDto(user.getId(), user.getUsername(), user.getRole(), user.getCreatedAt());
    }

    @Transactional
    public ArticleResponseDto updateArticle(Long id, ArticleDto request, Authentication authentication) {
        Article article = findArticle(id);
        requireOwner(article.getUser(), authentication);
        article.setTitle(request.title().trim());
        article.setContent(request.content());
        article.setUpdatedAt(OffsetDateTime.now());
        return toDetail(articleRepository.save(article));
    }

    @Transactional
    public void deleteArticle(Long id, Authentication authentication) {
        Article article = findArticle(id);
        requireOwner(article.getUser(), authentication);
        commentRepository.deleteAllByArticle_Id(id);
        savedArticleRepository.deleteAllByArticle_Id(id);
        articleRepository.delete(article);
    }

    @Transactional(readOnly = true)
    public Article findArticle(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found."));
    }

    @Transactional(readOnly = true)
    public User getUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.authentication.InsufficientAuthenticationException(
                    "Authentication is required.");
        }
        return userRepository.findByEmail(authentication.getName().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void requireOwner(User owner, Authentication authentication) {
        if (!owner.getId().equals(getUser(authentication).getId())) {
            throw new AccessDeniedException("Only the author can change this article.");
        }
    }

    private ArticleListItemDto toListItem(Article article) {
        return new ArticleListItemDto(article.getId(), article.getTitle(), article.getCreatedAt(),
                article.getUpdatedAt(), article.getUser().getUsername());
    }

    private ArticleResponseDto toDetail(Article article) {
        return new ArticleResponseDto(article.getId(), article.getTitle(), article.getContent(),
                article.getCreatedAt(), article.getUpdatedAt(), article.getUser().getUsername());
    }
}
