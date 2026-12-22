package com.arthur.meddit.Services;

import com.arthur.meddit.DTOs.ArticleDto;
import com.arthur.meddit.DTOs.ArticleResponseDto;
import com.arthur.meddit.Entities.Article;
import com.arthur.meddit.Entities.User;
import com.arthur.meddit.Exceptions.ArticleNotFoundException;
import com.arthur.meddit.Exceptions.UserNotFoundException;
import com.arthur.meddit.Mapppers.ArticleMapper;
import com.arthur.meddit.Repositories.ArticleRepository;
import com.arthur.meddit.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;
    private final UserRepository userRepository;


    public String getAuthenticatedUserEmail(Authentication authentication){
        if( authentication == null || !authentication.isAuthenticated() )
            throw new InsufficientAuthenticationException("user is not authenticated!");
        String userEmail = authentication.getName();
        return userEmail;
    }

    //create article
    public ArticleResponseDto createArticle(ArticleDto request, Authentication authentication){



        Article article = articleMapper.toEntity(request);
        article.setCreatedAt(OffsetDateTime.now());
        article.setUser(userRepository.findUserByEmail(getAuthenticatedUserEmail(authentication)).orElseThrow(() -> new UserNotFoundException("User Not Found")));

        ArticleResponseDto savedArticle = articleMapper.toDto(articleRepository.save(article));
        return savedArticle;
    }
    //get article
    public ArticleResponseDto getArticleById(Long articleId){
        Article article =  articleRepository.findById(articleId).orElseThrow(() -> new ArticleNotFoundException("article not found with id" + articleId));

        return articleMapper.toDto(article);
    }
    //update article by id and check whether user exists by id
    public ArticleResponseDto updateArticleById(ArticleDto articleDto, Long articleId, Authentication authentication){

        Article articleFromRepo = articleRepository.findById(articleId).orElseThrow(() -> new ArticleNotFoundException("Article not found with id: " + articleId));

        if (!articleFromRepo.getUser().getEmail().equals(getAuthenticatedUserEmail(authentication)) )
            throw new AccessDeniedException("Authenticated user does not match request user");
        articleFromRepo.setTitle(articleDto.title());
        articleFromRepo.setContent(articleDto.content());
        articleFromRepo.setUpdatedAt(OffsetDateTime.now());
        Article updatedArticle = articleRepository.save(articleFromRepo);
        return articleMapper.toDto(updatedArticle);
    }
}
