package com.university.houserental.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs the outcome without recording passwords or raw user input. */
public final class LoginAudit {
    private static final Logger log = LoggerFactory.getLogger(LoginAudit.class);
    private LoginAudit() {}

    public static void record(String username, boolean success) {
        String normalized = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
        try {
            String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(normalized.getBytes(StandardCharsets.UTF_8)));
            if (success) log.info("Login result=SUCCESS user_sha256={}", digest);
            else log.warn("Login result=FAILURE user_sha256={}", digest);
        } catch (NoSuchAlgorithmException ex) {
            // SHA-256 is provided by the Java runtime; do not log raw credentials if unavailable.
            log.error("Login result={} user_sha256=unavailable", success ? "SUCCESS" : "FAILURE");
        }
    }
}
