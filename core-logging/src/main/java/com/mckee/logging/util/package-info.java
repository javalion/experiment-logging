/**
 * Small, servlet-agnostic utility helpers shared across the logging modules.
 *
 * <p>Classes in this package are stateless, dependency-free helpers - they exist to remove
 * repetitive null-handling boilerplate from calling code, not to model any particular logging
 * concept. Anything with domain behavior (correlation ids, request ids, etc.) belongs in its own
 * dedicated package rather than here.</p>
 */
package com.mckee.logging.util;
