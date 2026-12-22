package com.arthur.meddit.Services;

import com.arthur.meddit.DTOs.CommentDto;
import com.arthur.meddit.DTOs.CommentResponseDto;
import com.arthur.meddit.Entities.Article;
import com.arthur.meddit.Entities.Comment;
import com.arthur.meddit.Entities.User;
import com.arthur.meddit.Exceptions.ResourceNotFoundException;
import com.arthur.meddit.Repositories.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final ArticleService articleService;
    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public List<CommentResponseDto> getComments(Long articleId) {
        articleService.findArticle(articleId);
        return commentRepository.findByArticle_IdOrderByCreatedAtAsc(articleId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public CommentResponseDto createComment(Long articleId, CommentDto request, Authentication authentication) {
        Article article = articleService.findArticle(articleId);
        User author = articleService.getUser(authentication);
        Comment comment = new Comment();
        comment.setArticle(article);
        comment.setAuthor(author);
        comment.setCompatibilityAuthor(author);
        comment.setContent(request.content());
        comment.setCreatedAt(OffsetDateTime.now());
        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long commentId, Authentication authentication) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found."));
        if (!comment.getAuthor().getId().equals(articleService.getUser(authentication).getId())) {
            throw new AccessDeniedException("Only the author can delete this comment.");
        }
        commentRepository.delete(comment);
    }

    private CommentResponseDto toResponse(Comment comment) {
        return new CommentResponseDto(comment.getId(), comment.getContent(), comment.getCreatedAt(),
                comment.getAuthor().getUsername(), comment.getArticle().getId());
    }
}
