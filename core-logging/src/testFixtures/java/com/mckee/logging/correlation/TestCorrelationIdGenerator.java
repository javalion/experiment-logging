package com.mckee.logging.correlation;

import java.util.Objects;

/**
 * Deterministic {@link CorrelationIdGenerator} test double that always returns a fixed
 * correlation id and records how many times it was invoked.
 *
 * <p>Intended for use in unit tests only, in place of a mocking framework, wherever a test needs
 * to control or observe correlation id generation:</p>
 * <ul>
 *     <li><em>Control</em>: the id returned by {@link #generate()} is fixed at construction time,
 *     so tests can assert against a known value instead of an unpredictable one.</li>
 *     <li><em>Observation</em>: {@link #invocationCount()} lets a test assert whether (and how
 *     many times) generation actually happened - for example, to confirm that a fallback
 *     generator is <em>not</em> invoked when a value was already supplied by some other
 *     means.</li>
 * </ul>
 *
 * <p>This class is not thread-safe; it is intended for single-threaded use within a single test.</p>
 */
public final class TestCorrelationIdGenerator implements CorrelationIdGenerator {

    private final String correlationId;
    private int invocationCount = 0;

    /**
     * Creates a test double that always returns {@code correlationId} from {@link #generate()}.
     *
     * @param correlationId the fixed value to return; must not be {@code null}
     * @throws NullPointerException if {@code correlationId} is {@code null}
     */
    public TestCorrelationIdGenerator(String correlationId) {
        this.correlationId = Objects.requireNonNull(correlationId, "correlationId must not be null");
    }

    /**
     * Returns the fixed correlation id configured at construction time, incrementing the
     * invocation count.
     *
     * @return the fixed correlation id
     */
    @Override
    public String generate() {
        invocationCount++;
        return correlationId;
    }

    /**
     * Returns the number of times {@link #generate()} has been called so far.
     *
     * @return the invocation count, starting at zero
     */
    public int invocationCount() {
        return invocationCount;
    }
}
