package com.mckee.logging.filter;

import com.mckee.logging.correlation.CorrelationIdGenerator;
import com.mckee.logging.correlation.SecureRandomUuidCorrelationIdGenerator;
import com.mckee.logging.util.Strings;
import org.slf4j.MDC;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
 * {@link Filter} that ensures every request is associated with a correlation identifier, so that
 * log statements emitted while processing it - across threads, components, and services - can be
 * tied back together.
 *
 * <p>For each request, the correlation id is resolved as follows:</p>
 * <ol>
 *     <li>If the request carries a {@value #CORRELATION_ID_QUERY_PARAM} query parameter, its
 *     value is used as-is.</li>
 *     <li>Otherwise, a new correlation id is generated via the configured
 *     {@link CorrelationIdGenerator}.</li>
 * </ol>
 *
 * <p>Once resolved, the correlation id is:</p>
 * <ul>
 *     <li>stored as a request attribute under {@value #CORRELATION_ID_REQUEST_ATTRIBUTE}, so
 *     downstream servlets/filters/JSPs can read it directly from the request;</li>
 *     <li>placed into the SLF4J {@link MDC} under {@value #CORRELATION_ID_MDC_KEY} for the
 *     duration of the request, so it is automatically included by MDC-aware log layouts, and
 *     removed again once the rest of the chain completes (including when it throws), so it never
 *     leaks onto an unrelated request handled by the same thread; and</li>
 *     <li>if the response is an {@link HttpServletResponse}, echoed back to the caller as the
 *     {@value #CORRELATION_ID_RESPONSE_HEADER} response header, so clients (and tools such as
 *     browser dev tools or API gateways) can correlate a response with its server-side logs.</li>
 * </ul>
 *
 * <p><strong>Design notes</strong></p>
 * <ul>
 *     <li><em>Single Responsibility</em>: this class's only job is resolving a correlation id for
 *     the current request and making it available for the rest of the chain; it does not decide
 *     <em>how</em> ids are generated, or how they are formatted for logging.</li>
 *     <li><em>Dependency Inversion / Open-Closed</em>: id generation is delegated to a
 *     {@link CorrelationIdGenerator} supplied at construction time, so alternative generation
 *     strategies can be substituted - including in tests - without modifying this class.</li>
 *     <li><em>Reuse over reinvention</em>: the null-vs-fallback decision uses
 *     {@link Strings#firstNonNull(String, java.util.function.Supplier)} rather than duplicating
 *     that logic here, and id generation is only ever invoked when actually needed since the
 *     fallback is passed as a method reference (lazy evaluation).</li>
 * </ul>
 */
public final class CorrelationFilter implements Filter {

    /**
     * Name of the request query parameter that, when present, supplies the correlation id for
     * the request instead of generating a new one.
     */
    public static final String CORRELATION_ID_QUERY_PARAM = "ccid";

    /**
     * Name of the request attribute under which the resolved correlation id is stored.
     */
    public static final String CORRELATION_ID_REQUEST_ATTRIBUTE = "correlationId";

    /**
     * Key under which the resolved correlation id is placed in the SLF4J {@link MDC} for the
     * duration of the request.
     */
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";

    /**
     * Name of the response header used to echo the resolved correlation id back to the caller.
     */
    public static final String CORRELATION_ID_RESPONSE_HEADER = "X-Correlation-Id";

    private final CorrelationIdGenerator correlationIdGenerator;

    /**
     * Creates a filter that generates correlation ids using a
     * {@link SecureRandomUuidCorrelationIdGenerator}.
     *
     * <p>This no-argument constructor exists so that servlet containers can instantiate this
     * filter via reflection from {@code web.xml} or {@code @WebFilter} declarations.</p>
     */
    public CorrelationFilter() {
        this(new SecureRandomUuidCorrelationIdGenerator());
    }

    /**
     * Creates a filter that generates correlation ids using the given generator.
     *
     * @param correlationIdGenerator the strategy used to generate a correlation id when the
     *                                request does not already carry one; must not be
     *                                {@code null}
     * @throws NullPointerException if {@code correlationIdGenerator} is {@code null}
     */
    public CorrelationFilter(CorrelationIdGenerator correlationIdGenerator) {
        this.correlationIdGenerator =
                Objects.requireNonNull(correlationIdGenerator, "correlationIdGenerator must not be null");
    }

    /**
     * {@inheritDoc}
     *
     * <p>No initialization is required by this filter.</p>
     */
    @Override
    public void init(FilterConfig filterConfig) {
        // No initialization required.
    }

    /**
     * Resolves the correlation id for the current request, makes it available as described in
     * the class-level documentation, and delegates to the rest of the chain.
     *
     * @param request  the current request
     * @param response the current response
     * @param chain    the remaining filter chain
     * @throws IOException      if an I/O error occurs while processing the request
     * @throws ServletException if the rest of the chain throws a servlet exception
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String correlationId = resolveCorrelationId(request);

        request.setAttribute(CORRELATION_ID_REQUEST_ATTRIBUTE, correlationId);
        if (response instanceof HttpServletResponse) {
            ((HttpServletResponse) response).setHeader(CORRELATION_ID_RESPONSE_HEADER, correlationId);
        }

        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>No resources are held by this filter.</p>
     */
    @Override
    public void destroy() {
        // No resources to release.
    }

    /**
     * Determines the correlation id to use for the given request: the {@value
     * #CORRELATION_ID_QUERY_PARAM} query parameter if present, otherwise a newly generated id.
     *
     * @param request the current request
     * @return the resolved correlation id
     */
    private String resolveCorrelationId(ServletRequest request) {
        String queryParameterValue = request.getParameter(CORRELATION_ID_QUERY_PARAM);
        return Strings.firstNonNull(queryParameterValue, correlationIdGenerator::generate);
    }
}
