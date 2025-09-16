package org.tkit.onecx.admin.bff.rs.filters;

import jakarta.enterprise.context.RequestScoped;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@RequestScoped
public class TokenHolder {

    private String idToken;

}
