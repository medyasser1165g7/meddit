package com.arthur.meddit.Mapppers;

import com.arthur.meddit.DTOs.UserRegisterDto;
import com.arthur.meddit.DTOs.UserResponseDto;
import com.arthur.meddit.Entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "passwordHash", ignore = true)
    User toUser(UserRegisterDto userRegisterDto);
    UserResponseDto toResponse(User user);
}
