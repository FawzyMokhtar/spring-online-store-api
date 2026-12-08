package com.fm.onlinestore.auth.controllers;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fm.onlinestore.auth.config.JwtConfig;
import com.fm.onlinestore.auth.dtos.JwtResponse;
import com.fm.onlinestore.auth.dtos.LoginRequest;
import com.fm.onlinestore.auth.services.AuthService;
import com.fm.onlinestore.auth.services.JwtService;
import com.fm.onlinestore.auth.services.LoginAttemptService;
import com.fm.onlinestore.auth.services.TokenType;
import com.fm.onlinestore.common.dtos.ErrorDto;
import com.fm.onlinestore.users.mappers.UserMapper;
import com.fm.onlinestore.users.repositories.UserRepository;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Operations related to users' authentication")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuthService authService;
    private final LoginAttemptService loginAttemptService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request,

            HttpServletResponse response) {
        if (loginAttemptService.isBlocked(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException e) {
            loginAttemptService.recordFailure(request.getEmail());
            throw e;
        }
        loginAttemptService.reset(request.getEmail());

        var user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        var accessToken = jwtService.generateAccessToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);

        var jwtResponse = new JwtResponse();
        jwtResponse.setToken(accessToken.toString());

        var refreshTokenCookie = new Cookie("refreshToken", refreshToken.toString());
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setPath("/auth/refresh");
        refreshTokenCookie.setMaxAge(jwtConfig.getRefreshTokenExpiration().intValue());
        refreshTokenCookie.setSecure(true);
        response.addCookie(refreshTokenCookie);

        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refreshToken(@CookieValue("refreshToken") String refreshToken,
            HttpServletResponse response) {
        var jwt = jwtService.parseToken(refreshToken);
        if (jwt == null || jwt.isExpired() || !jwt.isOfType(TokenType.REFRESH)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var userId = Objects.requireNonNull(jwt.getUserId());
        var user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var accessToken = jwtService.generateAccessToken(user);

        var jwtResponse = new JwtResponse();
        jwtResponse.setToken(accessToken.toString());

        return ResponseEntity.ok(jwtResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        var userId = authService.getCurrentUserId();

        var user = userRepository.findById(userId).orElseThrow();
        var userDto = userMapper.toDto(user);
        return ResponseEntity.ok(userDto);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDto> handleBadCredentialsException(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorDto("Invalid email or password"));
    }
}
