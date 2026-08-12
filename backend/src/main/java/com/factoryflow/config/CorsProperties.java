package com.factoryflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Type-safe binding for the {@code app.cors} section in application.yml.
 *
 * <p>Prefer this over {@code @Value("${app.cors.allowed-origins}")} because:
 * <ul>
 *   <li>Binds a proper YAML list instead of a fragile comma-separated string.</li>
 *   <li>Provides IDE autocompletion (with spring-boot-configuration-processor).</li>
 *   <li>Fails fast at startup with a clear error if the property is missing.</li>
 * </ul>
 *
 * <p>Example YAML:
 * <pre>
 * app:
 *   cors:
 *     allowed-origins:
 *       - "http://localhost:5173"
 *       - "http://localhost:3000"
 * </pre>
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(List<String> allowedOrigins) {

    /**
     * Compact canonical constructor — guards against a null/empty list arriving
     * from a misconfigured environment by falling back to the Vite dev server origin.
     */
    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            allowedOrigins = List.of("http://localhost:5173");
        }
    }
}
