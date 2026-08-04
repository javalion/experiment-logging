package com.mckee.logging.util;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link Strings}.
 */
class StringsTest {

    @Test
    void firstNonNullReturnsValueWhenValueIsNonNull() {
        String result = Strings.firstNonNull("primary", () -> "fallback");

        assertEquals("primary", result);
    }

    @Test
    void firstNonNullDoesNotInvokeFallbackWhenValueIsNonNull() {
        AtomicInteger invocationCount = new AtomicInteger(0);
        Supplier<String> fallback = () -> {
            invocationCount.incrementAndGet();
            return "fallback";
        };

        Strings.firstNonNull("primary", fallback);

        assertEquals(0, invocationCount.get(), "Fallback must not be invoked when value is non-null");
    }

    @Test
    void firstNonNullReturnsFallbackResultWhenValueIsNull() {
        String result = Strings.firstNonNull(null, () -> "fallback");

        assertEquals("fallback", result);
    }

    @Test
    void firstNonNullInvokesFallbackExactlyOnceWhenValueIsNull() {
        AtomicInteger invocationCount = new AtomicInteger(0);
        Supplier<String> fallback = () -> {
            invocationCount.incrementAndGet();
            return "fallback";
        };

        Strings.firstNonNull(null, fallback);

        assertEquals(1, invocationCount.get());
    }

    @Test
    void firstNonNullReturnsNullWhenValueIsNullAndFallbackReturnsNull() {
        String result = Strings.firstNonNull(null, () -> null);

        assertNull(result);
    }

    @Test
    void firstNonNullDoesNotRequireFallbackWhenValueIsNonNull() {
        // A null fallback is safe as long as it is never invoked, i.e. value is non-null.
        String result = Strings.firstNonNull("primary", null);

        assertEquals("primary", result);
    }

    @Test
    void firstNonNullThrowsNullPointerExceptionWhenValueAndFallbackAreBothNull() {
        assertThrows(NullPointerException.class, () -> Strings.firstNonNull(null, null));
    }
}
