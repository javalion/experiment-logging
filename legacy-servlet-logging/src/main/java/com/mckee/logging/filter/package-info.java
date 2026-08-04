/**
 * {@code javax.servlet}-based {@link javax.servlet.Filter} implementations that wire the
 * servlet-agnostic identifier APIs from {@code com.mckee.logging.correlation} into an actual
 * request/response lifecycle.
 *
 * <p>Filters in this package are the only place in this module that should depend on both the
 * Servlet API and the core logging abstractions, keeping the integration concern isolated from
 * the reusable, servlet-agnostic logic it composes.</p>
 */
package com.mckee.logging.filter;
