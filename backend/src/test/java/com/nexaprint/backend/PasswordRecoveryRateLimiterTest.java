package com.nexaprint.backend;

import com.nexaprint.backend.service.PasswordRecoveryRateLimiter;
import com.nexaprint.backend.exception.PasswordRecoveryException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordRecoveryRateLimiterTest {
    @Test void blocksSixthRequestAndKeepsOtherAddressSeparate() {
        var limiter = new PasswordRecoveryRateLimiter();
        for (int i = 0; i < 5; i++) limiter.check("request", "127.0.0.1");
        var error = assertThrows(PasswordRecoveryException.class, () -> limiter.check("request", "127.0.0.1"));
        assertEquals(429, error.getStatus().value());
        assertDoesNotThrow(() -> limiter.check("request", "127.0.0.2"));
        assertDoesNotThrow(() -> limiter.check("reset", "127.0.0.1"));
    }
}
