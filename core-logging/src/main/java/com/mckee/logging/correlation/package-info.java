/**
 * Servlet-agnostic APIs and utilities for producing correlation identifiers used to tie
 * together log statements that belong to the same logical unit of work (for example, a single
 * inbound request), regardless of the thread, component, or service that emits them.
 *
 * <p>Consumers should depend on the {@link com.mckee.logging.correlation.CorrelationIdGenerator}
 * interface rather than any specific implementation, so that alternative generation strategies
 * can be substituted without changes to calling code.</p>
 */
package com.mckee.logging.correlation;
