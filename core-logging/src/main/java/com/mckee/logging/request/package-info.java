/**
 * Servlet-agnostic APIs and utilities for producing request identifiers used to uniquely
 * identify a single inbound request as it is processed and logged, regardless of the thread,
 * component, or service that emits log statements for it.
 *
 * <p>Consumers should depend on the {@link com.mckee.logging.request.RequestIdGenerator}
 * interface rather than any specific implementation, so that alternative generation strategies
 * can be substituted without changes to calling code.</p>
 */
package com.mckee.logging.request;
