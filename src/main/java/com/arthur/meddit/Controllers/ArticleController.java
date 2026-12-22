package com.arthur.meddit.Controllers;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import com.arthur.meddit.DTOs.ArticleDto;
import com.arthur.meddit.DTOs.ArticleResponseDto;
import com.arthur.meddit.Services.ArticleService;
import com.arthur.meddit.Services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.access.AuthorizationManagerWebInvocationPrivilegeEvaluator;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
public class ArticleController {
    private final ArticleService articleService;
    private final AuthService authService;

    @PostMapping("/") // user profile url
    public ResponseEntity<ArticleResponseDto> createArticle(@Valid @RequestBody ArticleDto request, Authentication authentication){
        ArticleResponseDto responseDto = articleService.createArticle(request, authentication);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/id")
                .buildAndExpand(responseDto.id())
                .toUri();
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponseDto> getArticleById(@PathVariable Long id){
        return ResponseEntity.ok(articleService.getArticleById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponseDto> updateArticleById(@PathVariable Long id, @Valid @RequestBody ArticleDto updateRequest, Authentication authentication){


        ArticleResponseDto articleResponseDto = articleService.updateArticleById(updateRequest, id, authentication);

        return ResponseEntity.ok(articleResponseDto);
    }
}
