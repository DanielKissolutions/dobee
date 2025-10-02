package com.dobee.server.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class StartupConfigValidator implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(StartupConfigValidator.class);

    private final AppProperties properties;

    public StartupConfigValidator(AppProperties properties) {
        this.properties = properties;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        // Mask secrets in logs; only log presence/length
        int secretLength = properties.getSecurity().getJwt().getSecret() == null ? 0 : properties.getSecurity().getJwt().getSecret().length();
        if (secretLength < 16) {
            throw new IllegalStateException("APP_JWT_SECRET is too short or missing; set a strong secret via environment");
        }
        log.info("Configuration validated: api.baseUrl={}, jwt.issuer={}, jwt.audience={}, jwt.secret.length={}",
            properties.getApi().getBaseUrl(),
            properties.getSecurity().getJwt().getIssuer(),
            properties.getSecurity().getJwt().getAudience(),
            secretLength);
    }
}


