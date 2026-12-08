package com.fm.onlinestore.auth.services;

import java.util.Objects;

import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
    public @NonNull Long getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return Objects.requireNonNull((Long) authentication.getPrincipal());
    }
}
