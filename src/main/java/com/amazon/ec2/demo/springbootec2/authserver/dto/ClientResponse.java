package com.amazon.ec2.demo.springbootec2.authserver.dto;

import java.time.Instant;
import java.util.Set;

public class ClientResponse {

    private String id;
    private String clientId;
    private String clientName;
    private Instant clientIdIssuedAt;
    private Set<String> clientAuthenticationMethods;
    private Set<String> authorizationGrantTypes;
    private Set<String> redirectUris;
    private Set<String> scopes;
    private boolean requireProofKey;
    private boolean requireAuthorizationConsent;
    private Long accessTokenValiditySeconds;
    private Long refreshTokenValiditySeconds;

    public ClientResponse() {
    }

    // Builder pattern for easy construction
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ClientResponse response = new ClientResponse();

        public Builder id(String id) {
            response.id = id;
            return this;
        }

        public Builder clientId(String clientId) {
            response.clientId = clientId;
            return this;
        }

        public Builder clientName(String clientName) {
            response.clientName = clientName;
            return this;
        }

        public Builder clientIdIssuedAt(Instant clientIdIssuedAt) {
            response.clientIdIssuedAt = clientIdIssuedAt;
            return this;
        }

        public Builder clientAuthenticationMethods(Set<String> methods) {
            response.clientAuthenticationMethods = methods;
            return this;
        }

        public Builder authorizationGrantTypes(Set<String> grantTypes) {
            response.authorizationGrantTypes = grantTypes;
            return this;
        }

        public Builder redirectUris(Set<String> redirectUris) {
            response.redirectUris = redirectUris;
            return this;
        }

        public Builder scopes(Set<String> scopes) {
            response.scopes = scopes;
            return this;
        }

        public Builder requireProofKey(boolean requireProofKey) {
            response.requireProofKey = requireProofKey;
            return this;
        }

        public Builder requireAuthorizationConsent(boolean requireAuthorizationConsent) {
            response.requireAuthorizationConsent = requireAuthorizationConsent;
            return this;
        }

        public Builder accessTokenValiditySeconds(Long seconds) {
            response.accessTokenValiditySeconds = seconds;
            return this;
        }

        public Builder refreshTokenValiditySeconds(Long seconds) {
            response.refreshTokenValiditySeconds = seconds;
            return this;
        }

        public ClientResponse build() {
            return response;
        }
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Instant getClientIdIssuedAt() {
        return clientIdIssuedAt;
    }

    public void setClientIdIssuedAt(Instant clientIdIssuedAt) {
        this.clientIdIssuedAt = clientIdIssuedAt;
    }

    public Set<String> getClientAuthenticationMethods() {
        return clientAuthenticationMethods;
    }

    public void setClientAuthenticationMethods(Set<String> clientAuthenticationMethods) {
        this.clientAuthenticationMethods = clientAuthenticationMethods;
    }

    public Set<String> getAuthorizationGrantTypes() {
        return authorizationGrantTypes;
    }

    public void setAuthorizationGrantTypes(Set<String> authorizationGrantTypes) {
        this.authorizationGrantTypes = authorizationGrantTypes;
    }

    public Set<String> getRedirectUris() {
        return redirectUris;
    }

    public void setRedirectUris(Set<String> redirectUris) {
        this.redirectUris = redirectUris;
    }

    public Set<String> getScopes() {
        return scopes;
    }

    public void setScopes(Set<String> scopes) {
        this.scopes = scopes;
    }

    public boolean isRequireProofKey() {
        return requireProofKey;
    }

    public void setRequireProofKey(boolean requireProofKey) {
        this.requireProofKey = requireProofKey;
    }

    public boolean isRequireAuthorizationConsent() {
        return requireAuthorizationConsent;
    }

    public void setRequireAuthorizationConsent(boolean requireAuthorizationConsent) {
        this.requireAuthorizationConsent = requireAuthorizationConsent;
    }

    public Long getAccessTokenValiditySeconds() {
        return accessTokenValiditySeconds;
    }

    public void setAccessTokenValiditySeconds(Long accessTokenValiditySeconds) {
        this.accessTokenValiditySeconds = accessTokenValiditySeconds;
    }

    public Long getRefreshTokenValiditySeconds() {
        return refreshTokenValiditySeconds;
    }

    public void setRefreshTokenValiditySeconds(Long refreshTokenValiditySeconds) {
        this.refreshTokenValiditySeconds = refreshTokenValiditySeconds;
    }
}