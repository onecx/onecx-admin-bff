package org.tkit.onecx.admin.bff.rs.services;

public class TokenException extends RuntimeException {

    public TokenException(String message, Throwable ex) {
        super(message);
    }
}