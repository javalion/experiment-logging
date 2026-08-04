package com.mckee.logging.correlation;

/**
 * Generates unique correlation identifiers used to associate log statements that belong to the
 * same logical unit of work (for example, a single inbound HTTP request) as they flow across
 * threads, components, and services.
 *
 * <p>This interface exists so that callers depend only on the abstraction of "produce me a
 * correlation id" rather than any particular generation strategy (Dependency Inversion
 * Principle). This keeps the contract open for new implementations - for example, ULID-based or
 * sequential test identifiers - without requiring changes to existing consumers (Open/Closed
 * Principle), and keeps the surface area intentionally minimal so implementers only need to
 * satisfy a single responsibility (Interface Segregation Principle).</p>
 *
 * <p>Implementations must be safe to call concurrently from multiple threads, since correlation
 * identifiers are typically generated per-request in multi-threaded server environments.</p>
 */
public interface CorrelationIdGenerator {

    /**
     * Generates a new, unique correlation identifier.
     *
     * @return a non-null, non-blank correlation identifier
     */
    String generate();
}
