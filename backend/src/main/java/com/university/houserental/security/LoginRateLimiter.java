package com.university.houserental.security;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Fixed-window login attempt limiter for a single application instance. */
public final class LoginRateLimiter {
    private record Window(long startedAt, int attempts) {}

    private final Map<String, Window> windows = new HashMap<>();
    private final Clock clock;
    private final int maxAttempts;
    private final long windowMillis;
    private final int maxSources;

    public LoginRateLimiter(Clock clock, int maxAttempts, Duration window, int maxSources) {
        if (maxAttempts < 1 || window.toMillis() < 1 || maxSources < 1) {
            throw new IllegalArgumentException("Invalid login rate limit configuration");
        }
        this.clock = clock;
        this.maxAttempts = maxAttempts;
        this.windowMillis = window.toMillis();
        this.maxSources = maxSources;
    }

    /** Returns zero when allowed, otherwise seconds to wait before retrying. */
    public synchronized long retryAfterSeconds(String source) {
        long now = clock.millis();
        Window current = windows.get(source);
        if (current != null && now - current.startedAt() >= windowMillis) {
            windows.remove(source);
            current = null;
        }
        if (current == null) {
            // Keep memory bounded without evicting a still-limited source.
            if (windows.size() >= maxSources) {
                Iterator<Window> iterator = windows.values().iterator();
                while (iterator.hasNext()) {
                    if (now - iterator.next().startedAt() >= windowMillis) iterator.remove();
                }
                if (windows.size() >= maxSources) return Math.max(1, (windowMillis + 999) / 1000);
            }
            windows.put(source, new Window(now, 1));
            return 0;
        }
        if (current.attempts() >= maxAttempts) {
            return Math.max(1, (windowMillis - (now - current.startedAt()) + 999) / 1000);
        }
        windows.put(source, new Window(current.startedAt(), current.attempts() + 1));
        return 0;
    }
}
