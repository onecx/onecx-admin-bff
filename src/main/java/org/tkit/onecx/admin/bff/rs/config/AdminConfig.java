package org.tkit.onecx.admin.bff.rs.config;

import io.quarkus.runtime.annotations.ConfigDocFilename;
import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

/**
 * Admin bff configuration
 */
@ConfigDocFilename("onecx-admin-bff.adoc")
@ConfigRoot(phase = ConfigPhase.RUN_TIME)
@ConfigMapping(prefix = "onecx.admin")
public interface AdminConfig {

    /**
     * token exchange configurations
     */
    @WithName("token-exchange")
    TokenExchangeConfig tokenExchange();

    interface TokenExchangeConfig {
        /**
         * Enable or disable caching
         */
        @WithDefault("true")
        @WithName("enabled")
        boolean exchangeEnabled();
    }
}
