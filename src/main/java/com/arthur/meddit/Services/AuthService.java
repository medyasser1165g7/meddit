package com.arthur.meddit.Services;

import com.arthur.meddit.DTOs.LoginRequest;
import com.arthur.meddit.DTOs.LoginResponse;
import com.arthur.meddit.DTOs.UserRegisterDto;
import com.arthur.meddit.DTOs.UserResponseDto;
import com.arthur.meddit.Entities.User;
import com.arthur.meddit.Exceptions.EmailAlreadyExistsException;
import com.arthur.meddit.Exceptions.UserNotFoundException;
import com.arthur.meddit.Mapppers.UserMapper;
import com.arthur.meddit.Repositories.UserRepository;
import com.arthur.meddit.Security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    public UserResponseDto register(UserRegisterDto registerRequest){

        if(userRepository.existsUserByEmail(registerRequest.email()))
            throw new EmailAlreadyExistsException("email already exists!");

        User user = userMapper.toUser(registerRequest);
        user.setPasswordHash(passwordEncoder.encode(registerRequest.password()));
        user.setRole("ROLE_USER");
        user.setCreatedAt(OffsetDateTime.now());

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);

    }

    public LoginResponse login(LoginRequest request){

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                ));
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();
        UserResponseDto responseDto = new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getCreatedAt()
        );

        return new LoginResponse(responseDto, authentication);
    }
}
