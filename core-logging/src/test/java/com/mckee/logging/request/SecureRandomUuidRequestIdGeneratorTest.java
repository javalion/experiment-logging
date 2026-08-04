package com.mckee.logging.request;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link SecureRandomUuidRequestIdGenerator}.
 */
class SecureRandomUuidRequestIdGeneratorTest {

    private static final Pattern UUID_V4_PATTERN =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");

    private final RequestIdGenerator generator = new SecureRandomUuidRequestIdGenerator();

    @Test
    void generateReturnsNonNullNonBlankValue() {
        String requestId = generator.generate();

        assertNotNull(requestId);
        assertFalse(requestId.isBlank());
    }

    @Test
    void generateProducesRfc4122Version4Uuid() {
        String requestId = generator.generate();

        assertTrue(UUID_V4_PATTERN.matcher(requestId).matches(),
                () -> "Expected a version 4 UUID string but got: " + requestId);

        UUID parsed = UUID.fromString(requestId);
        assertEquals(4, parsed.version());
        assertEquals(2, parsed.variant());
    }

    @Test
    void generateReturnsValueThatRoundTripsThroughUuid() {
        String requestId = generator.generate();

        // Confirms the returned string is the canonical UUID representation, i.e. parsing it
        // and converting it back to a string yields the exact same value.
        assertEquals(requestId, UUID.fromString(requestId).toString());
    }

    @Test
    void generateProducesUniqueValuesAcrossManyInvocations() {
        int iterations = 10_000;

        Set<String> requestIds = new HashSet<>();
        for (int i = 0; i < iterations; i++) {
            requestIds.add(generator.generate());
        }

        assertEquals(iterations, requestIds.size(), "Expected all generated request ids to be unique");
    }
}
