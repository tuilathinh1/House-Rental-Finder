package com.university.houserental.security;

import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimiterTest {
    static class AdjustableClock extends Clock {
        private Instant time = Instant.parse("2026-01-01T00:00:00Z");
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { throw new UnsupportedOperationException(); }
        @Override public Instant instant() { return time; }
        void advance(Duration duration) { time = time.plus(duration); }
    }

    @Test
    void enforcesWindowAndKeepsSourcesSeparate() {
        AdjustableClock clock = new AdjustableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock, 2, Duration.ofSeconds(60), 10);
        assertEquals(0, limiter.retryAfterSeconds("one"));
        assertEquals(0, limiter.retryAfterSeconds("one"));
        assertEquals(60, limiter.retryAfterSeconds("one"));
        assertEquals(0, limiter.retryAfterSeconds("two"));
        clock.advance(Duration.ofSeconds(59));
        assertEquals(1, limiter.retryAfterSeconds("one"));
        clock.advance(Duration.ofSeconds(1));
        assertEquals(0, limiter.retryAfterSeconds("one"));
    }

    @Test
    void capacityDoesNotEvictActiveLimitsAndExpiredEntriesAreReclaimed() {
        AdjustableClock clock = new AdjustableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock, 1, Duration.ofSeconds(5), 1);
        assertEquals(0, limiter.retryAfterSeconds("one"));
        assertTrue(limiter.retryAfterSeconds("two") > 0);
        assertTrue(limiter.retryAfterSeconds("one") > 0);
        clock.advance(Duration.ofSeconds(5));
        assertEquals(0, limiter.retryAfterSeconds("two"));
    }

    @Test
    void simultaneousAttemptsCannotExceedLimit() throws Exception {
        LoginRateLimiter limiter = new LoginRateLimiter(Clock.systemUTC(), 10, Duration.ofMinutes(1), 100);
        AtomicInteger allowed = new AtomicInteger();
        var executor = Executors.newFixedThreadPool(12);
        try {
            for (int i = 0; i < 100; i++) {
                executor.submit(() -> { if (limiter.retryAfterSeconds("same") == 0) allowed.incrementAndGet(); });
            }
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
        assertEquals(10, allowed.get());
    }
}
