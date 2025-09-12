package org.tkit.onecx.admin.bff.rs.services;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.tkit.onecx.admin.bff.rs.filters.TokenHolder;

import gen.org.tkit.onecx.keycloak.client.api.TokenExchangeApi;
import gen.org.tkit.onecx.keycloak.client.model.ExchangedToken;
import io.quarkus.logging.Log;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class KeycloakTokenExchange {

    @Inject
    @RestClient
    TokenExchangeApi tokenExchangeApi;

    @Inject
    JsonWebToken jwt;

    @Inject
    TokenHolder tokenHolder;

    @ConfigProperty(name = "quarkus.oidc-client.client-id")
    private String clientId;

    @ConfigProperty(name = "quarkus.oidc-client.credentials.secret")
    private String secret;

    final static String grantType = "urn:ietf:params:oauth:grant-type:token-exchange";
    final static String requestedTokenType = "urn:ietf:params:oauth:token-type:id_token";
    final static String subjectTokenType = "urn:ietf:params:oauth:token-type:access_token";

    List<String> scopes = List.of("audience");

    public void exchangeToken(String orgId) {
        Log.info("Starting token-exchange for orgId: " + orgId);
        if (orgId != null) {
            TokenExchangeApi.ExchangeIdTokenMultipartForm form = new TokenExchangeApi.ExchangeIdTokenMultipartForm();
            form.clientId = this.clientId;
            form.clientSecret = this.secret;
            form.audience = this.clientId;
            form.grantType = grantType;
            form.requestedTokenType = requestedTokenType;
            form.subjectTokenType = subjectTokenType;
            this.scopes.add("tenant" + orgId);
            form.scope = String.join(" ", this.scopes);
            form.subjectToken = jwt.getRawToken();
            try (Response res = tokenExchangeApi.exchangeIdToken(form)) {
                var exchangeRes = res.readEntity(ExchangedToken.class);
                tokenHolder.setIdToken(exchangeRes.getAccessToken());
                Log.info("Token exchanged successfully");
            } catch (ClientWebApplicationException ex) {
                Log.error("Failed to exchange token for orgId: " + orgId);
            }
        }
    }
}
