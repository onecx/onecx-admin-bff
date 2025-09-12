package org.tkit.onecx.admin.bff.rs.filters;

import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class TokenHolder {

    private String idToken;

    public void setIdToken(String token) {
        this.idToken = token;
    }

    public String getIdToken() {
        return idToken;
    }
}
