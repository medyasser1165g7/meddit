package com.arthur.meddit.Services;

import com.arthur.meddit.DTOs.ArticleListItemDto;
import com.arthur.meddit.Entities.Article;
import com.arthur.meddit.Entities.SavedArticle;
import com.arthur.meddit.Entities.User;
import com.arthur.meddit.Exceptions.ResourceNotFoundException;
import com.arthur.meddit.Repositories.SavedArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SavedArticleService {
    private final ArticleService articleService;
    private final SavedArticleRepository savedArticleRepository;

    @Transactional
    public void save(Long articleId, org.springframework.security.core.Authentication authentication) {
        Article article = articleService.findArticle(articleId);
        User user = articleService.getUser(authentication);
        if (savedArticleRepository.existsByUser_IdAndArticle_Id(user.getId(), articleId)) {
            return;
        }
        SavedArticle saved = new SavedArticle();
        saved.setUser(user);
        saved.setArticle(article);
        saved.setSavedAt(OffsetDateTime.now());
        savedArticleRepository.save(saved);
    }

    @Transactional
    public void unsave(Long articleId, org.springframework.security.core.Authentication authentication) {
        User user = articleService.getUser(authentication);
        SavedArticle saved = savedArticleRepository.findByUser_IdAndArticle_Id(user.getId(), articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved article not found."));
        savedArticleRepository.delete(saved);
    }

    @Transactional(readOnly = true)
    public List<ArticleListItemDto> getSaved(org.springframework.security.core.Authentication authentication) {
        User user = articleService.getUser(authentication);
        return savedArticleRepository.findByUserOrderBySavedAtDesc(user).stream()
                .map(saved -> {
                    Article article = saved.getArticle();
                    return new ArticleListItemDto(article.getId(), article.getTitle(), article.getCreatedAt(),
                            article.getUpdatedAt(), article.getUser().getUsername());
                }).toList();
    }
}
