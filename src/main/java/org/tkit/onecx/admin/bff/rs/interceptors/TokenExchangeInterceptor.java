package org.tkit.onecx.admin.bff.rs.interceptors;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.ws.rs.core.HttpHeaders;

import org.tkit.onecx.admin.bff.rs.services.KeycloakTokenExchange;

@ExchangeToken
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class TokenExchangeInterceptor {

    @Inject
    HttpHeaders headers;

    @Inject
    KeycloakTokenExchange exchangeService;

    @AroundInvoke
    public Object intercept(InvocationContext ctx) throws Exception {
        String orgId = headers.getHeaderString("orgId");
        if (orgId != null) {
            exchangeService.exchangeToken(orgId);
        }
        return ctx.proceed();
    }
}
