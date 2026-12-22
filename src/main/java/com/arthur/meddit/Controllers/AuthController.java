package com.arthur.meddit.Controllers;

import com.arthur.meddit.DTOs.LoginRequest;
import com.arthur.meddit.DTOs.LoginResponse;
import com.arthur.meddit.DTOs.UserRegisterDto;
import com.arthur.meddit.DTOs.UserResponseDto;
import com.arthur.meddit.Services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRegisterDto registerRequest){

        UserResponseDto created =  authService.register(registerRequest);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponseDto> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response){

        LoginResponse loginResponse = authService.login(loginRequest);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(loginResponse.authentication());
        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(context,request,response);

        return ResponseEntity.ok(loginResponse.userResponseDto());
    }
}
