package com.mckee.logging.correlation;

import java.util.UUID;

/**
 * {@link CorrelationIdGenerator} implementation that produces RFC 4122 version 4 (random)
 * {@link UUID} strings, for example {@code "550e8400-e29b-41d4-a716-446655440000"}.
 *
 * <p><strong>Design notes</strong></p>
 * <ul>
 *     <li><em>Single Responsibility</em>: this class has exactly one job - producing a
 *     correlation identifier string.</li>
 *     <li><em>Secure randomness</em>: identifiers are produced via {@link UUID#randomUUID()},
 *     which the JDK documents as being generated using a cryptographically strong pseudo random
 *     number generator ({@link java.security.SecureRandom}). Delegating to this well-tested JDK
 *     facility avoids re-implementing UUID version/variant bit handling, keeping this class as
 *     simple as possible.</li>
 *     <li><em>Open/Closed</em>: additional correlation id strategies can be introduced as new
 *     {@link CorrelationIdGenerator} implementations without modifying this class or its
 *     callers.</li>
 * </ul>
 *
 * <p>Instances are stateless and therefore trivially thread-safe.</p>
 */
public final class SecureRandomUuidCorrelationIdGenerator implements CorrelationIdGenerator {

    /**
     * Creates a new, stateless correlation id generator.
     */
    public SecureRandomUuidCorrelationIdGenerator() {
    }

    /**
     * Generates a new correlation identifier as a version 4 (random) UUID string.
     *
     * @return a randomly generated, RFC 4122 version 4 UUID string
     */
    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
