package com.carrental.rental.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.carrental.rental.exception.BusinessException;
import com.carrental.rental.exception.ResourceNotFoundException;
import feign.RequestInterceptor;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.InputStream;
import java.time.Clock;

@Configuration
public class FeignConfig {

    /**
     * Propagation du JWT : le token reçu par rental-service est transmis tel quel
     * aux micro-services appelés, qui le valident à leur tour.
     */
    @Bean
    public RequestInterceptor jwtRelayInterceptor() {
        return template -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwtAuth) {
                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtAuth.getToken().getTokenValue());
            }
        };
    }

    /** Traduit les erreurs HTTP des services distants en exceptions métier locales. */
    @Bean
    public ErrorDecoder errorDecoder(ObjectMapper objectMapper) {
        ErrorDecoder defaultDecoder = new ErrorDecoder.Default();
        return (methodKey, response) -> {
            String message = readMessage(objectMapper, response);
            return switch (response.status()) {
                case 404 -> new ResourceNotFoundException(message != null ? message : "Ressource distante introuvable");
                case 409 -> new BusinessException(message != null ? message : "Conflit sur le service distant");
                default -> defaultDecoder.decode(methodKey, response);
            };
        };
    }

    /** Horloge injectable (permet de tester les retours en retard). */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    private static String readMessage(ObjectMapper mapper, Response response) {
        if (response.body() == null) return null;
        try (InputStream in = response.body().asInputStream()) {
            JsonNode node = mapper.readTree(in);
            return node.hasNonNull("message") ? node.get("message").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
