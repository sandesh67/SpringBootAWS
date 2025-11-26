package com.amazon.ec2.demo.springbootec2.authserver.controller;

import com.amazon.ec2.demo.springbootec2.authserver.dto.ClientResponse;
import com.amazon.ec2.demo.springbootec2.authserver.dto.RegisterClientRequest;
import com.amazon.ec2.demo.springbootec2.authserver.repository.OAuth2ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final RegisteredClientRepository registeredClientRepository;
    private final OAuth2ClientRepository oauth2ClientRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientController(RegisteredClientRepository registeredClientRepository,
                            OAuth2ClientRepository oauth2ClientRepository,
                            PasswordEncoder passwordEncoder) {
        this.registeredClientRepository = registeredClientRepository;
        this.oauth2ClientRepository = oauth2ClientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public ResponseEntity<?> registerClient(@Valid @RequestBody RegisterClientRequest request) {
        // Check if client already exists
        if (registeredClientRepository.findByClientId(request.getClientId()) != null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Client with ID '" + request.getClientId() + "' already exists"));
        }

        // Build the RegisteredClient
        RegisteredClient.Builder builder = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(request.getClientId())
                .clientIdIssuedAt(Instant.now())
                .clientName(request.getClientName());

        // Set client secret if provided (confidential client)
        if (request.getClientSecret() != null && !request.getClientSecret().isEmpty()) {
            builder.clientSecret(passwordEncoder.encode(request.getClientSecret()))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST);
        } else {
            // Public client - no secret
            builder.clientAuthenticationMethod(ClientAuthenticationMethod.NONE);
        }

        // Set grant types
        Set<String> grantTypes = request.getGrantTypes();
        if (grantTypes == null || grantTypes.isEmpty()) {
            // Default grant types
            builder.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
        } else {
            for (String grantType : grantTypes) {
                builder.authorizationGrantType(new AuthorizationGrantType(grantType));
            }
        }

        // Set redirect URIs
        for (String redirectUri : request.getRedirectUris()) {
            builder.redirectUri(redirectUri);
        }

        // Set scopes
        for (String scope : request.getScopes()) {
            builder.scope(scope);
        }

        // Client settings
        builder.clientSettings(ClientSettings.builder()
                .requireProofKey(request.isRequireProofKey())
                .requireAuthorizationConsent(request.isRequireAuthorizationConsent())
                .build());

        // Token settings
        builder.tokenSettings(TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofSeconds(request.getAccessTokenValiditySeconds()))
                .refreshTokenTimeToLive(Duration.ofSeconds(request.getRefreshTokenValiditySeconds()))
                .reuseRefreshTokens(false)
                .build());

        RegisteredClient registeredClient = builder.build();
        registeredClientRepository.save(registeredClient);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toClientResponse(registeredClient));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> listClients() {
        List<ClientResponse> clients = oauth2ClientRepository.findAll().stream()
                .map(entity -> {
                    RegisteredClient client = registeredClientRepository.findById(entity.getId());
                    return client != null ? toClientResponse(client) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return ResponseEntity.ok(clients);
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<?> getClient(@PathVariable String clientId) {
        RegisteredClient client = registeredClientRepository.findByClientId(clientId);
        if (client == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toClientResponse(client));
    }

    @DeleteMapping("/{clientId}")
    @Transactional
    public ResponseEntity<?> deleteClient(@PathVariable String clientId) {
        RegisteredClient client = registeredClientRepository.findByClientId(clientId);
        if (client == null) {
            return ResponseEntity.notFound().build();
        }
        
        oauth2ClientRepository.deleteByClientId(clientId);
        return ResponseEntity.noContent().build();
    }

    private ClientResponse toClientResponse(RegisteredClient client) {
        return ClientResponse.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .clientName(client.getClientName())
                .clientIdIssuedAt(client.getClientIdIssuedAt())
                .clientAuthenticationMethods(
                        client.getClientAuthenticationMethods().stream()
                                .map(ClientAuthenticationMethod::getValue)
                                .collect(Collectors.toSet()))
                .authorizationGrantTypes(
                        client.getAuthorizationGrantTypes().stream()
                                .map(AuthorizationGrantType::getValue)
                                .collect(Collectors.toSet()))
                .redirectUris(client.getRedirectUris())
                .scopes(client.getScopes())
                .requireProofKey(client.getClientSettings().isRequireProofKey())
                .requireAuthorizationConsent(client.getClientSettings().isRequireAuthorizationConsent())
                .accessTokenValiditySeconds(client.getTokenSettings().getAccessTokenTimeToLive().getSeconds())
                .refreshTokenValiditySeconds(client.getTokenSettings().getRefreshTokenTimeToLive().getSeconds())
                .build();
    }
}