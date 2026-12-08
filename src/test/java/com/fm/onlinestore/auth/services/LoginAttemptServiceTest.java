package com.fm.onlinestore.auth.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;

import org.junit.jupiter.api.Test;

class LoginAttemptServiceTest {

    @Test
    void blocksAfterTooManyFailuresUntilTheWindowEnds() {
        var clock = mock(Clock.class);
        var start = Instant.parse("2026-01-01T00:00:00Z");
        when(clock.instant()).thenReturn(start);
        var service = new LoginAttemptService(clock);

        for (var i = 0; i < LoginAttemptService.MAX_FAILURES; i++) {
            assertFalse(service.isBlocked("a@example.com"));
            service.recordFailure("a@example.com");
        }
        assertTrue(service.isBlocked("a@example.com"));
        assertFalse(service.isBlocked("b@example.com"));

        when(clock.instant()).thenReturn(start.plus(LoginAttemptService.WINDOW).plusSeconds(1));
        assertFalse(service.isBlocked("a@example.com"));
    }
}
