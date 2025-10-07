package org.tkit.onecx.admin.bff.rs.services;

import java.util.HashMap;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwx.JsonWebStructure;
import org.tkit.onecx.admin.bff.rs.config.AdminConfig;
import org.tkit.onecx.admin.bff.rs.filters.TokenHolder;

import io.quarkus.logging.Log;
import io.quarkus.oidc.client.NamedOidcClient;
import io.quarkus.oidc.client.OidcClient;
import io.smallrye.jwt.build.Jwt;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class TokenExchange {

    @Inject
    JsonWebToken jwt;

    @Inject
    TokenHolder tokenHolder;

    @Inject
    HttpHeaders headers;

    @Inject
    AdminConfig adminConfig;

    @Inject
    @NamedOidcClient("exchange")
    OidcClient oidcClient;

    //    final static String grantType = "urn:ietf:params:oauth:grant-type:token-exchange";
    final static String requestedTokenType = "urn:ietf:params:oauth:token-type:id_token";
    final static String subjectTokenType = "urn:ietf:params:oauth:token-type:access_token";

    public void exchangeToken(String orgId) {
        if (adminConfig.tokenExchange().exchangeEnabled()) {
            exchangeTokenByOIDCClient(orgId);
        } else {
            var token = overwriteToken(headers.getHeaderString("APM-PRINCIPAL-TOKEN"), orgId);
            tokenHolder.setIdToken(token);
        }
    }

    public void exchangeTokenByOIDCClient(String orgId) {
        Map<String, String> params = new HashMap<>();
        params.put("subject_token", jwt.getRawToken());
        params.put("subject_token_type", subjectTokenType);
        params.put("requested_token_type", requestedTokenType);
        params.put("scope", "audience tenant" + orgId);
        oidcClient.getTokens(params)
                .onItem().invoke(tokens -> {
                    tokenHolder.setIdToken(tokens.getAccessToken());
                    Log.info("Token exchanged successfully via OidcClient");
                })
                .onFailure().transform(ex -> {
                    Log.error("Token exchange failed", ex);
                    return new WebApplicationException("Token exchange failed", ex, Response.Status.BAD_REQUEST);
                })
                .await().indefinitely();
    }

    public String overwriteToken(String token, String newOrgId) {
        JwtClaims jwtClaims;
        try {
            var jws = (JsonWebSignature) JsonWebStructure.fromCompactSerialization(token);
            jwtClaims = JwtClaims.parse(jws.getUnverifiedPayload());
        } catch (Exception ex) {
            throw new TokenException("Error while parsing token", ex);
        }

        jwtClaims.setClaim("orgId", newOrgId);

        return Jwt.claims(jwtClaims.getClaimsMap()).sign(KeyFactory.PRIVATE_KEY);
    }
}
