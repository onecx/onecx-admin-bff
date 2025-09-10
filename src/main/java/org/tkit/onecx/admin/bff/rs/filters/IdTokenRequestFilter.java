package org.tkit.onecx.admin.bff.rs.filters;

import java.util.List;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.interceptor.Interceptor;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.ext.Provider;

import io.quarkus.logging.Log;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Provider
@Priority(Interceptor.Priority.APPLICATION)
@Slf4j
public class IdTokenRequestFilter implements ClientRequestFilter {

    @Inject
    TokenHolder tokenHolder;

    @Override
    public void filter(ClientRequestContext requestContext) {
        String token = tokenHolder.getIdToken();
        if (token != null && !token.isBlank()) {
            requestContext.getHeaders().replace("apm-principal-token", List.of(token));
            Log.info("HEADERS REPLACED: " + requestContext.getHeaders().get("apm-principal-token"));
        }
    }
}
