package com.arthur.meddit.Repositories;

import com.arthur.meddit.Entities.Comment;
import com.arthur.meddit.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByArticle_IdOrderByCreatedAtAsc(Long articleId);
    List<Comment> findByArticle_IdAndAuthorOrderByCreatedAtAsc(Long articleId, User author);
    void deleteAllByArticle_Id(Long articleId);
}
