package com.arthur.meddit.Services;

import com.arthur.meddit.DTOs.UserRegisterDto;
import com.arthur.meddit.DTOs.UserResponseDto;
import com.arthur.meddit.Entities.User;
import com.arthur.meddit.Exceptions.ConflictException;
import com.arthur.meddit.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto register(UserRegisterDto request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("That username is already in use.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("That email is already registered.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");
        user.setCreatedAt(OffsetDateTime.now());
        user.setLegacyActive(true);
        return toResponse(userRepository.save(user));
    }

    private UserResponseDto toResponse(User user) {
        return new UserResponseDto(user.getId(), user.getUsername(), user.getRole(), user.getCreatedAt());
    }
}
