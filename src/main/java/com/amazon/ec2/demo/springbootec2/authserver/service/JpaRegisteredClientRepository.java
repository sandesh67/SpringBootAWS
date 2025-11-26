package com.amazon.ec2.demo.springbootec2.authserver.service;

import com.amazon.ec2.demo.springbootec2.authserver.entity.OAuth2ClientEntity;
import com.amazon.ec2.demo.springbootec2.authserver.repository.OAuth2ClientRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JpaRegisteredClientRepository implements RegisteredClientRepository {

    private final OAuth2ClientRepository clientRepository;
    private final ObjectMapper objectMapper;

    public JpaRegisteredClientRepository(OAuth2ClientRepository clientRepository, ObjectMapper objectMapper) {
        this.clientRepository = clientRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void save(RegisteredClient registeredClient) {
        OAuth2ClientEntity entity = toEntity(registeredClient);
        clientRepository.save(entity);
    }

    @Override
    public RegisteredClient findById(String id) {
        return clientRepository.findById(id)
                .map(this::toRegisteredClient)
                .orElse(null);
    }

    @Override
    public RegisteredClient findByClientId(String clientId) {
        return clientRepository.findByClientId(clientId)
                .map(this::toRegisteredClient)
                .orElse(null);
    }

    private OAuth2ClientEntity toEntity(RegisteredClient registeredClient) {
        OAuth2ClientEntity entity = new OAuth2ClientEntity();
        entity.setId(registeredClient.getId());
        entity.setClientId(registeredClient.getClientId());
        entity.setClientIdIssuedAt(registeredClient.getClientIdIssuedAt());
        entity.setClientSecret(registeredClient.getClientSecret());
        entity.setClientSecretExpiresAt(registeredClient.getClientSecretExpiresAt());
        entity.setClientName(registeredClient.getClientName());
        
        entity.setClientAuthenticationMethods(
                StringUtils.collectionToCommaDelimitedString(
                        registeredClient.getClientAuthenticationMethods().stream()
                                .map(ClientAuthenticationMethod::getValue)
                                .collect(Collectors.toSet())
                )
        );
        
        entity.setAuthorizationGrantTypes(
                StringUtils.collectionToCommaDelimitedString(
                        registeredClient.getAuthorizationGrantTypes().stream()
                                .map(AuthorizationGrantType::getValue)
                                .collect(Collectors.toSet())
                )
        );
        
        entity.setRedirectUris(
                StringUtils.collectionToCommaDelimitedString(registeredClient.getRedirectUris())
        );
        
        entity.setScopes(
                StringUtils.collectionToCommaDelimitedString(registeredClient.getScopes())
        );
        
        entity.setClientSettings(writeMap(clientSettingsToMap(registeredClient.getClientSettings())));
        entity.setTokenSettings(writeMap(tokenSettingsToMap(registeredClient.getTokenSettings())));
        
        return entity;
    }

    private RegisteredClient toRegisteredClient(OAuth2ClientEntity entity) {
        Set<String> clientAuthenticationMethods = StringUtils.commaDelimitedListToSet(
                entity.getClientAuthenticationMethods());
        Set<String> authorizationGrantTypes = StringUtils.commaDelimitedListToSet(
                entity.getAuthorizationGrantTypes());
        Set<String> redirectUris = StringUtils.commaDelimitedListToSet(entity.getRedirectUris());
        Set<String> scopes = StringUtils.commaDelimitedListToSet(entity.getScopes());

        RegisteredClient.Builder builder = RegisteredClient.withId(entity.getId())
                .clientId(entity.getClientId())
                .clientIdIssuedAt(entity.getClientIdIssuedAt())
                .clientSecret(entity.getClientSecret())
                .clientSecretExpiresAt(entity.getClientSecretExpiresAt())
                .clientName(entity.getClientName());

        clientAuthenticationMethods.forEach(method ->
                builder.clientAuthenticationMethod(new ClientAuthenticationMethod(method)));
        
        authorizationGrantTypes.forEach(grantType ->
                builder.authorizationGrantType(new AuthorizationGrantType(grantType)));
        
        redirectUris.forEach(builder::redirectUri);
        scopes.forEach(builder::scope);

        Map<String, Object> clientSettingsMap = parseMap(entity.getClientSettings());
        builder.clientSettings(mapToClientSettings(clientSettingsMap));

        Map<String, Object> tokenSettingsMap = parseMap(entity.getTokenSettings());
        builder.tokenSettings(mapToTokenSettings(tokenSettingsMap));

        return builder.build();
    }

    private Map<String, Object> clientSettingsToMap(ClientSettings clientSettings) {
        Map<String, Object> map = new HashMap<>();
        map.put("requireProofKey", clientSettings.isRequireProofKey());
        map.put("requireAuthorizationConsent", clientSettings.isRequireAuthorizationConsent());
        return map;
    }

    private ClientSettings mapToClientSettings(Map<String, Object> map) {
        ClientSettings.Builder builder = ClientSettings.builder();
        if (map.containsKey("requireProofKey")) {
            builder.requireProofKey((Boolean) map.get("requireProofKey"));
        }
        if (map.containsKey("requireAuthorizationConsent")) {
            builder.requireAuthorizationConsent((Boolean) map.get("requireAuthorizationConsent"));
        }
        return builder.build();
    }

    private Map<String, Object> tokenSettingsToMap(TokenSettings tokenSettings) {
        Map<String, Object> map = new HashMap<>();
        map.put("accessTokenTimeToLive", tokenSettings.getAccessTokenTimeToLive().getSeconds());
        map.put("refreshTokenTimeToLive", tokenSettings.getRefreshTokenTimeToLive().getSeconds());
        map.put("reuseRefreshTokens", tokenSettings.isReuseRefreshTokens());
        return map;
    }

    private TokenSettings mapToTokenSettings(Map<String, Object> map) {
        TokenSettings.Builder builder = TokenSettings.builder();
        if (map.containsKey("accessTokenTimeToLive")) {
            builder.accessTokenTimeToLive(Duration.ofSeconds(((Number) map.get("accessTokenTimeToLive")).longValue()));
        }
        if (map.containsKey("refreshTokenTimeToLive")) {
            builder.refreshTokenTimeToLive(Duration.ofSeconds(((Number) map.get("refreshTokenTimeToLive")).longValue()));
        }
        if (map.containsKey("reuseRefreshTokens")) {
            builder.reuseRefreshTokens((Boolean) map.get("reuseRefreshTokens"));
        }
        return builder.build();
    }

    private String writeMap(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error writing map to JSON", e);
        }
    }

    private Map<String, Object> parseMap(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException("Error parsing JSON to map", e);
        }
    }
}