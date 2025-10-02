package com.dobee.server.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    @NotNull
    @Valid
    private FeatureFlags featureFlags = new FeatureFlags();

    @NotNull
    @Valid
    private Api api = new Api();

    @NotNull
    @Valid
    private Security security = new Security();

    public FeatureFlags getFeatureFlags() {
        return featureFlags;
    }

    public void setFeatureFlags(FeatureFlags featureFlags) {
        this.featureFlags = featureFlags;
    }

    public Api getApi() {
        return api;
    }

    public void setApi(Api api) {
        this.api = api;
    }

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }

    public static class FeatureFlags {
        private boolean newAwesomeFeature = false;

        public boolean isNewAwesomeFeature() {
            return newAwesomeFeature;
        }

        public void setNewAwesomeFeature(boolean newAwesomeFeature) {
            this.newAwesomeFeature = newAwesomeFeature;
        }
    }

    public static class Api {
        @NotBlank
        private String baseUrl;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Security {
        @NotNull
        @Valid
        private Jwt jwt = new Jwt();

        @NotNull
        @Valid
        private Encryption encryption = new Encryption();

        public Jwt getJwt() {
            return jwt;
        }

        public void setJwt(Jwt jwt) {
            this.jwt = jwt;
        }

        public Encryption getEncryption() {
            return encryption;
        }

        public void setEncryption(Encryption encryption) {
            this.encryption = encryption;
        }

        public static class Jwt {
            @NotBlank
            private String issuer;

            @NotBlank
            private String audience;

            @NotBlank
            private String secret;

            public String getIssuer() {
                return issuer;
            }

            public void setIssuer(String issuer) {
                this.issuer = issuer;
            }

            public String getAudience() {
                return audience;
            }

            public void setAudience(String audience) {
                this.audience = audience;
            }

            public String getSecret() {
                return secret;
            }

            public void setSecret(String secret) {
                this.secret = secret;
            }
        }

        public static class Encryption {
            @NotBlank
            private String keyId;

            @NotBlank
            private String key; // base64-encoded

            public String getKeyId() {
                return keyId;
            }

            public void setKeyId(String keyId) {
                this.keyId = keyId;
            }

            public String getKey() {
                return key;
            }

            public void setKey(String key) {
                this.key = key;
            }
        }
    }
}


