package Ilya_Dima.ex4.configs;

import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.server.ErrorPageRegistrar;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Configuration;

/**
 * Centralized web‐error configuration for the application.
 *
 * <p>This configuration registers custom error pages for specific HTTP status codes.
 * Instead of the container’s default error response, users will be forwarded to
 * dedicated controller endpoints (e.g. “/not-found” or “/no-access”).</p>
 */
@Configuration
public class ErrorConfig {

    /**
     * Exposes an {@link ErrorPageRegistrar} bean that Spring Boot Web will
     * use to register application‐specific error pages.
     *
     * @return an ErrorPageRegistrar lambda that adds 404 and 403 pages
     */
    @Bean
    public ErrorPageRegistrar errorPageRegistrar() {
        return registry -> {
            registry.addErrorPages(new ErrorPage(HttpStatus.NOT_FOUND, "/not-found"));
            registry.addErrorPages(new ErrorPage(HttpStatus.FORBIDDEN, "/no-access"));
        };
    }
}
