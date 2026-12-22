package com.arthur.meddit.Mapppers;

import com.arthur.meddit.DTOs.ArticleDto;
import com.arthur.meddit.DTOs.ArticleResponseDto;
import com.arthur.meddit.Entities.Article;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ArticleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Article toEntity(ArticleDto dto);

    @Mapping(source = "user.username", target = "user")
    @Mapping(source = "id", target = "id")
    ArticleResponseDto toDto(Article article);
}
