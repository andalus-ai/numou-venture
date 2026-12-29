/**
 * Application boundary for Venture use cases and port contracts.
 *
 * <p>This package currently contains application services and outbound ports together.
 * The approved target split is {@code application.port.in},
 * {@code application.port.out}, and {@code application.service}; see
 * {@code docs/architecture/HEXAGONAL-ARCHITECTURE.md}. Application code may depend
 * on the domain and its own ports, never on infrastructure adapters.
 */
package tech.kayys.numou.venture.application;
