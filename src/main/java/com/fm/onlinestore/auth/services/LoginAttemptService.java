package com.fm.onlinestore.auth.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Blocks logins for an email after repeated failures. Keyed by email rather than
 * IP, because the client can forge the forwarded address. Counts are held in
 * memory, so they are per instance and reset on restart.
 */
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEANUP_THRESHOLD = 10_000;

    private record Attempts(int failures, Instant windowStart) {
    }

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired
    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public boolean isBlocked(String email) {
        var current = attempts.get(email);
        return current != null && !isExpired(current) && current.failures() >= MAX_FAILURES;
    }

    public void recordFailure(String email) {
        if (attempts.size() >= CLEANUP_THRESHOLD) {
            attempts.values().removeIf(this::isExpired);
        }

        attempts.compute(email, (key, current) -> current == null || isExpired(current)
                ? new Attempts(1, clock.instant())
                : new Attempts(current.failures() + 1, current.windowStart()));
    }

    public void reset(String email) {
        attempts.remove(email);
    }

    private boolean isExpired(Attempts value) {
        return value.windowStart().plus(WINDOW).isBefore(clock.instant());
    }
}
