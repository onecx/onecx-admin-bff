package org.tkit.onecx.admin.bff.rs.services;

import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwx.JsonWebStructure;
import org.tkit.onecx.admin.bff.rs.config.AdminConfig;
import org.tkit.onecx.admin.bff.rs.filters.TokenHolder;
import org.tkit.onecx.admin.bff.rs.mappers.ExceptionMapper;

import gen.org.tkit.onecx.keycloak.client.api.TokenExchangeApi;
import gen.org.tkit.onecx.keycloak.client.model.ExchangedToken;
import io.quarkus.logging.Log;
import io.smallrye.jwt.build.Jwt;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class TokenExchange {

    @Inject
    @RestClient
    TokenExchangeApi tokenExchangeApi;

    @Inject
    JsonWebToken jwt;

    @Inject
    TokenHolder tokenHolder;

    @Inject
    HttpHeaders headers;

    @Inject
    AdminConfig adminConfig;

    @Inject
    ExceptionMapper exceptionMapper;

    @ConfigProperty(name = "quarkus.oidc-client.client-id")
    private String clientId;

    @ConfigProperty(name = "quarkus.oidc-client.credentials.secret")
    private String secret;

    final static String grantType = "urn:ietf:params:oauth:grant-type:token-exchange";
    final static String requestedTokenType = "urn:ietf:params:oauth:token-type:id_token";
    final static String subjectTokenType = "urn:ietf:params:oauth:token-type:access_token";

    List<String> scopes = new ArrayList<>(List.of("audience"));

    public void exchangeToken(String orgId) {
        if (adminConfig.tokenExchange().exchangeEnabled()) {
            exchangeTokenByKeycloak(orgId);
        } else {
            var token = overwriteToken(headers.getHeaderString("APM-PRINCIPAL-TOKEN"), orgId);
            tokenHolder.setIdToken(token);
        }
    }

    public void exchangeTokenByKeycloak(String orgId) {
        Log.info("Starting token-exchange for orgId: " + orgId);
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
            throw ex;
        }
    }

    public String overwriteToken(String token, String newOrgId) {
        JwtClaims jwtClaims;

        try {
            var jws = (JsonWebSignature) JsonWebStructure.fromCompactSerialization(token);
            jwtClaims = JwtClaims.parse(jws.getUnverifiedPayload());
        } catch (Exception ex) {
            throw new TokenException("Error while parsing token");
        }

        jwtClaims.setClaim("orgId", newOrgId);

        return Jwt.claims(jwtClaims.getClaimsMap()).sign(KeyFactory.PRIVATE_KEY);
    }
}
