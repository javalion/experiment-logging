package com.mckee.logging.request;

/**
 * Generates unique request identifiers used to identify a single inbound request (for example,
 * one HTTP request) throughout its processing, distinguishing its log statements from those of
 * concurrent requests.
 *
 * <p>This interface exists so that callers depend only on the abstraction of "produce me a
 * request id" rather than any particular generation strategy (Dependency Inversion Principle).
 * This keeps the contract open for new implementations - for example, ULID-based or sequential
 * test identifiers - without requiring changes to existing consumers (Open/Closed Principle),
 * and keeps the surface area intentionally minimal so implementers only need to satisfy a single
 * responsibility (Interface Segregation Principle).</p>
 *
 * <p>Implementations must be safe to call concurrently from multiple threads, since request
 * identifiers are typically generated per-request in multi-threaded server environments.</p>
 */
public interface RequestIdGenerator {

    /**
     * Generates a new, unique request identifier.
     *
     * @return a non-null, non-blank request identifier
     */
    String generate();
}
