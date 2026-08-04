package com.mckee.logging.filter;

import com.mckee.logging.correlation.TestCorrelationIdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.slf4j.MDC;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CorrelationFilter}.
 */
@ExtendWith(MockitoExtension.class)
class CorrelationFilterTest {

    private static final String GENERATED_ID = "generated-correlation-id";
    private static final String QUERY_PARAM_ID = "ccid-from-query-param";

    @Mock
    private ServletRequest request;

    @Mock
    private FilterChain chain;

    private TestCorrelationIdGenerator correlationIdGenerator;
    private CorrelationFilter filter;

    @BeforeEach
    void createFilter() {
        correlationIdGenerator = new TestCorrelationIdGenerator(GENERATED_ID);
        filter = new CorrelationFilter(correlationIdGenerator);
    }

    @AfterEach
    void clearMdc() {
        // Guards against test pollution if a test fails before the filter's own cleanup runs.
        MDC.clear();
    }

    @Test
    void usesQueryParamValueWhenPresentAndDoesNotGenerateOne() throws IOException, ServletException {
        when(request.getParameter(CorrelationFilter.CORRELATION_ID_QUERY_PARAM)).thenReturn(QUERY_PARAM_ID);
        ServletResponse response = mock(ServletResponse.class);

        filter.doFilter(request, response, chain);

        verify(request).setAttribute(CorrelationFilter.CORRELATION_ID_REQUEST_ATTRIBUTE, QUERY_PARAM_ID);
        assertEquals(0, correlationIdGenerator.invocationCount(),
                "Generator must not be invoked when the query param already supplies an id");
    }

    @Test
    void generatesIdWhenQueryParamIsAbsent() throws IOException, ServletException {
        when(request.getParameter(CorrelationFilter.CORRELATION_ID_QUERY_PARAM)).thenReturn(null);
        ServletResponse response = mock(ServletResponse.class);

        filter.doFilter(request, response, chain);

        verify(request).setAttribute(CorrelationFilter.CORRELATION_ID_REQUEST_ATTRIBUTE, GENERATED_ID);
        assertEquals(1, correlationIdGenerator.invocationCount());
    }

    @Test
    void setsResponseHeaderWhenResponseIsHttpServletResponse() throws IOException, ServletException {
        when(request.getParameter(CorrelationFilter.CORRELATION_ID_QUERY_PARAM)).thenReturn(QUERY_PARAM_ID);
        HttpServletResponse response = mock(HttpServletResponse.class);

        filter.doFilter(request, response, chain);

        verify(response).setHeader(CorrelationFilter.CORRELATION_ID_RESPONSE_HEADER, QUERY_PARAM_ID);
    }

    @Test
    void delegatesToChainEvenWhenResponseIsNotHttpServletResponse() throws IOException, ServletException {
        when(request.getParameter(CorrelationFilter.CORRELATION_ID_QUERY_PARAM)).thenReturn(QUERY_PARAM_ID);
        ServletResponse response = mock(ServletResponse.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void putsCorrelationIdInMdcWhileChainExecutesAndRemovesItAfterward() throws IOException, ServletException {
        when(request.getParameter(CorrelationFilter.CORRELATION_ID_QUERY_PARAM)).thenReturn(QUERY_PARAM_ID);
        ServletResponse response = mock(ServletResponse.class);
        Answer<Void> assertMdcPopulatedDuringChain = invocation -> {
            assertEquals(QUERY_PARAM_ID, MDC.get(CorrelationFilter.CORRELATION_ID_MDC_KEY));
            return null;
        };
        doAnswer(assertMdcPopulatedDuringChain).when(chain).doFilter(any(), any());

        filter.doFilter(request, response, chain);

        assertNull(MDC.get(CorrelationFilter.CORRELATION_ID_MDC_KEY),
                "MDC entry must be removed once the chain completes");
    }

    @Test
    void removesCorrelationIdFromMdcEvenWhenChainThrows() throws IOException, ServletException {
        when(request.getParameter(CorrelationFilter.CORRELATION_ID_QUERY_PARAM)).thenReturn(QUERY_PARAM_ID);
        ServletResponse response = mock(ServletResponse.class);
        doThrow(new ServletException("downstream failure")).when(chain).doFilter(any(), any());

        assertThrows(ServletException.class, () -> filter.doFilter(request, response, chain));

        assertNull(MDC.get(CorrelationFilter.CORRELATION_ID_MDC_KEY),
                "MDC entry must be removed even when the chain throws");
    }

    @Test
    void constructorRejectsNullGenerator() {
        assertThrows(NullPointerException.class, () -> new CorrelationFilter(null));
    }
}
