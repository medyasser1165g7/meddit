package com.arthur.meddit.Repositories;

import com.arthur.meddit.Entities.Article;
import com.arthur.meddit.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Page<Article> findAllBy(Pageable pageable);
    Page<Article> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrUser_UsernameContainingIgnoreCase(
            String title, String content, String username, Pageable pageable);
    List<Article> findByUserOrderByCreatedAtDesc(User user);
}
