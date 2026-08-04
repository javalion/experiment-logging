package com.mckee.logging.util;

import java.util.function.Supplier;

/**
 * Static helpers for working with possibly-null {@link String} values without repeating
 * null-check boilerplate at call sites.
 *
 * <p><strong>Design notes</strong></p>
 * <ul>
 *     <li><em>Single Responsibility</em>: this class has exactly one job - choosing between a
 *     candidate string and a fallback when the candidate is {@code null}. It knows nothing
 *     about correlation ids, request ids, or any other logging concept, so changes to those
 *     concerns never require changes here.</li>
 *     <li><em>Dependency Inversion / Open-Closed</em>: the fallback is accepted as a
 *     {@link Supplier}&lt;{@link String}&gt; rather than a concrete value or a specific
 *     computation. Callers can supply any fallback strategy - a constant, a method reference,
 *     a lambda that calls a remote service, etc. - without this class ever needing to change.</li>
 *     <li><em>Laziness</em>: because the fallback is a {@code Supplier}, it is only invoked when
 *     actually needed (i.e. when {@code value} is {@code null}), avoiding unnecessary work such
 *     as expensive computations or I/O when the primary value is already present.</li>
 * </ul>
 *
 * <p>This class is not instantiable; it exposes only static members.</p>
 */
public final class Strings {

    private Strings() {
        // Utility class; not intended to be instantiated.
    }

    /**
     * Returns {@code value} if it is non-null, otherwise returns the result of invoking
     * {@code fallback}.
     *
     * <p>{@code fallback} is evaluated lazily: it is only invoked when {@code value} is
     * {@code null}. If {@code value} is non-null, {@code fallback} is never called and may
     * safely be {@code null} in that case. If {@code value} is {@code null} and {@code fallback}
     * is also {@code null}, a {@link NullPointerException} is thrown at that point since there is
     * no way to produce a result.</p>
     *
     * <p>The value returned by {@code fallback} is not itself validated and may be {@code null};
     * callers that require a guaranteed non-null result should validate the returned value
     * themselves.</p>
     *
     * @param value    the candidate string, may be {@code null}
     * @param fallback supplies the value to return when {@code value} is {@code null}; only
     *                 evaluated in that case
     * @return {@code value} if non-null, otherwise the result of {@code fallback.get()}
     * @throws NullPointerException if {@code value} is {@code null} and {@code fallback} is
     *                               {@code null}
     */
    public static String firstNonNull(String value, Supplier<String> fallback) {
        return value != null ? value : fallback.get();
    }
}
