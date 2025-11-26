package com.amazon.ec2.demo.springbootec2.authserver.init;

import com.amazon.ec2.demo.springbootec2.User;
import com.amazon.ec2.demo.springbootec2.service.UserRespository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRespository userRepository;
    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRespository userRepository,
                           RegisteredClientRepository registeredClientRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.registeredClientRepository = registeredClientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        initializeUsers();
        initializeClients();
    }

    private void initializeUsers() {
        // Create admin user if not exists
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setName("Administrator");
            admin.setEmail("admin@example.com");
            admin.setEnabled(true);
            admin.setAccountNonExpired(true);
            admin.setCredentialsNonExpired(true);
            admin.setAccountNonLocked(true);
            
            Set<String> adminRoles = new HashSet<>();
            adminRoles.add("ROLE_ADMIN");
            adminRoles.add("ROLE_USER");
            admin.setRoles(adminRoles);
            
            userRepository.save(admin);
            logger.info("Created admin user: admin / admin123");
        }

        // Create regular user if not exists
        if (!userRepository.existsByUsername("user")) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setName("Regular User");
            user.setEmail("user@example.com");
            user.setEnabled(true);
            user.setAccountNonExpired(true);
            user.setCredentialsNonExpired(true);
            user.setAccountNonLocked(true);
            
            Set<String> userRoles = new HashSet<>();
            userRoles.add("ROLE_USER");
            user.setRoles(userRoles);
            
            userRepository.save(user);
            logger.info("Created regular user: user / user123");
        }
    }

    private void initializeClients() {
        // Create demo public client (for PKCE flow) if not exists
        if (registeredClientRepository.findByClientId("demo-client") == null) {
            RegisteredClient demoClient = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("demo-client")
                    .clientIdIssuedAt(Instant.now())
                    .clientName("Demo Public Client")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .redirectUri("http://localhost:8080/callback")
                    .redirectUri("http://127.0.0.1:8080/callback")
                    .redirectUri("http://localhost:8080/login/oauth2/code/demo")
                    .scope(OidcScopes.OPENID)
                    .scope(OidcScopes.PROFILE)
                    .scope(OidcScopes.EMAIL)
                    .scope("read")
                    .scope("write")
                    .clientSettings(ClientSettings.builder()
                            .requireProofKey(true)  // PKCE required
                            .requireAuthorizationConsent(false)  // Auto-approve consent
                            .build())
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenTimeToLive(Duration.ofMinutes(15))
                            .refreshTokenTimeToLive(Duration.ofDays(1))
                            .reuseRefreshTokens(false)
                            .build())
                    .build();

            registeredClientRepository.save(demoClient);
            logger.info("Created demo public client: demo-client (PKCE required, no secret)");
        }

        // Create confidential client (with secret) if not exists
        if (registeredClientRepository.findByClientId("confidential-client") == null) {
            RegisteredClient confidentialClient = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("confidential-client")
                    .clientIdIssuedAt(Instant.now())
                    .clientSecret(passwordEncoder.encode("secret123"))
                    .clientName("Confidential Client")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .redirectUri("http://localhost:8081/callback")
                    .redirectUri("http://127.0.0.1:8081/callback")
                    .scope(OidcScopes.OPENID)
                    .scope(OidcScopes.PROFILE)
                    .scope(OidcScopes.EMAIL)
                    .scope("read")
                    .scope("write")
                    .clientSettings(ClientSettings.builder()
                            .requireProofKey(false)
                            .requireAuthorizationConsent(false)
                            .build())
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenTimeToLive(Duration.ofMinutes(30))
                            .refreshTokenTimeToLive(Duration.ofDays(7))
                            .reuseRefreshTokens(false)
                            .build())
                    .build();

            registeredClientRepository.save(confidentialClient);
            logger.info("Created confidential client: confidential-client / secret123");
        }
    }
}