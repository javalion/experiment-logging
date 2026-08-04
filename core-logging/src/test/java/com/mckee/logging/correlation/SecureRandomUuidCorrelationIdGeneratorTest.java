package com.mckee.logging.correlation;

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
 * Unit tests for {@link SecureRandomUuidCorrelationIdGenerator}.
 */
class SecureRandomUuidCorrelationIdGeneratorTest {

    private static final Pattern UUID_V4_PATTERN =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");

    private final CorrelationIdGenerator generator = new SecureRandomUuidCorrelationIdGenerator();

    @Test
    void generateReturnsNonNullNonBlankValue() {
        String correlationId = generator.generate();

        assertNotNull(correlationId);
        assertFalse(correlationId.isBlank());
    }

    @Test
    void generateProducesRfc4122Version4Uuid() {
        String correlationId = generator.generate();

        assertTrue(UUID_V4_PATTERN.matcher(correlationId).matches(),
                () -> "Expected a version 4 UUID string but got: " + correlationId);

        UUID parsed = UUID.fromString(correlationId);
        assertEquals(4, parsed.version());
        assertEquals(2, parsed.variant());
    }

    @Test
    void generateReturnsValueThatRoundTripsThroughUuid() {
        String correlationId = generator.generate();

        // Confirms the returned string is the canonical UUID representation, i.e. parsing it
        // and converting it back to a string yields the exact same value.
        assertEquals(correlationId, UUID.fromString(correlationId).toString());
    }

    @Test
    void generateProducesUniqueValuesAcrossManyInvocations() {
        int iterations = 10_000;

        Set<String> correlationIds = new HashSet<>();
        for (int i = 0; i < iterations; i++) {
            correlationIds.add(generator.generate());
        }

        assertEquals(iterations, correlationIds.size(), "Expected all generated correlation ids to be unique");
    }
}
