package org.tkit.onecx.admin.bff.rs.interceptors;

import java.lang.annotation.*;

import jakarta.interceptor.InterceptorBinding;

@Inherited
@InterceptorBinding
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ExchangeToken {
}
