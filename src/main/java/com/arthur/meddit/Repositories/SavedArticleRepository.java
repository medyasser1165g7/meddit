package com.arthur.meddit.Repositories;

import com.arthur.meddit.Entities.SavedArticle;
import com.arthur.meddit.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedArticleRepository extends JpaRepository<SavedArticle, Long> {
    boolean existsByUser_IdAndArticle_Id(Long userId, Long articleId);
    Optional<SavedArticle> findByUser_IdAndArticle_Id(Long userId, Long articleId);
    List<SavedArticle> findByUserOrderBySavedAtDesc(User user);
    void deleteAllByArticle_Id(Long articleId);
}
