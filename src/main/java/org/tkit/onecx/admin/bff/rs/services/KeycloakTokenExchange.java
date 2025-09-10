package org.tkit.onecx.admin.bff.rs.services;

import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.rest.client.inject.RestClient;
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
    String clientId;

    @ConfigProperty(name = "quarkus.oidc-client.credentials.secret")
    String secret;

    public void exchangeToken(String orgId) {
        Log.info("Gewünschte ORGID: " + orgId);
        if (orgId != null) {
            TokenExchangeApi.ExchangeIdTokenMultipartForm form = new TokenExchangeApi.ExchangeIdTokenMultipartForm();
            form.clientId = clientId;
            form.clientSecret = secret;
            form.audience = clientId;
            form.grantType = "urn:ietf:params:oauth:grant-type:token-exchange";
            form.requestedTokenType = "urn:ietf:params:oauth:token-type:id_token";
            form.subjectTokenType = "urn:ietf:params:oauth:token-type:access_token";
            List<String> scopes = new ArrayList<>();
            scopes.add("audience");
            scopes.add("tenant" + orgId);
            form.scope = String.join(" ", scopes);
            form.subjectToken = jwt.getRawToken();
            try (Response res = tokenExchangeApi.exchangeIdToken(form)) {
                var exchangeRes = res.readEntity(ExchangedToken.class);
                tokenHolder.setIdToken(exchangeRes.getAccessToken());
            }
        }
    }
}
