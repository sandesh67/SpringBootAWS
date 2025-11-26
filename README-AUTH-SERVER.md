# Spring Boot OAuth2 Authorization Server

This project implements a complete OAuth2 Authorization Server with the following features:

- **Authorization Code + PKCE flow** for secure authentication
- **JWT tokens** with custom claims
- **OIDC support** (OpenID Connect with ID tokens)
- **MySQL database** storage for clients and authorizations
- **Form-based login** integrated with User entity
- **Admin REST API** for client management

## Prerequisites

- Java 8 or higher
- Maven 3.6+
- MySQL 5.7+ or 8.0

## Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE authserver;
```

2. Update `application.properties` with your MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/authserver?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Running the Application

```bash
mvn spring-boot:run
```

The server will start on `http://localhost:5000`

## Default Users

On startup, the following users are created:

| Username | Password | Roles |
|----------|----------|-------|
| admin | admin123 | ROLE_ADMIN, ROLE_USER |
| user | user123 | ROLE_USER |

## Default OAuth2 Clients

### Public Client (PKCE Required)
- **Client ID**: `demo-client`
- **Client Secret**: None (public client)
- **Grant Types**: authorization_code, refresh_token
- **Redirect URIs**: http://localhost:8080/callback, http://127.0.0.1:8080/callback
- **Scopes**: openid, profile, email, read, write
- **PKCE Required**: Yes

### Confidential Client
- **Client ID**: `confidential-client`
- **Client Secret**: `secret123`
- **Grant Types**: authorization_code, refresh_token, client_credentials
- **Redirect URIs**: http://localhost:8081/callback, http://127.0.0.1:8081/callback
- **Scopes**: openid, profile, email, read, write
- **PKCE Required**: No

## OAuth2 Endpoints

| Endpoint | Description |
|----------|-------------|
| `GET /oauth2/authorize` | Authorization endpoint |
| `POST /oauth2/token` | Token endpoint |
| `GET /oauth2/jwks` | JWK Set endpoint |
| `POST /oauth2/introspect` | Token introspection |
| `POST /oauth2/revoke` | Token revocation |
| `GET /userinfo` | OIDC UserInfo endpoint |
| `GET /.well-known/openid-configuration` | OIDC Discovery |

## Admin API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/clients` | POST | Register new OAuth2 client |
| `/api/clients` | GET | List all clients |
| `/api/clients/{clientId}` | GET | Get client details |
| `/api/clients/{clientId}` | DELETE | Delete client |

**Note**: Admin API requires authentication with ROLE_ADMIN.

## Testing the Authorization Flow

### 1. OIDC Discovery
```bash
curl http://localhost:5000/.well-known/openid-configuration
```

### 2. JWK Set (Public Keys)
```bash
curl http://localhost:5000/oauth2/jwks
```

### 3. Authorization Code Flow with PKCE

#### Step 1: Generate PKCE Parameters

Generate a code verifier (random string) and code challenge:

```bash
# Generate code_verifier (43-128 characters)
CODE_VERIFIER=$(openssl rand -base64 32 | tr -d '=' | tr '/+' '_-' | cut -c1-43)
echo "Code Verifier: $CODE_VERIFIER"

# Generate code_challenge (SHA256 hash of verifier, base64url encoded)
CODE_CHALLENGE=$(echo -n "$CODE_VERIFIER" | openssl dgst -sha256 -binary | base64 | tr -d '=' | tr '/+' '_-')
echo "Code Challenge: $CODE_CHALLENGE"
```

#### Step 2: Start Authorization Request

Open in browser:
```
http://localhost:5000/oauth2/authorize?response_type=code&client_id=demo-client&redirect_uri=http://localhost:8080/callback&scope=openid%20profile%20email&code_challenge=YOUR_CODE_CHALLENGE&code_challenge_method=S256&state=xyz123
```

Replace `YOUR_CODE_CHALLENGE` with the generated code challenge.

#### Step 3: Login

Enter credentials:
- Username: `user`
- Password: `user123`

#### Step 4: Get Authorization Code

After login, you'll be redirected to:
```
http://localhost:8080/callback?code=AUTHORIZATION_CODE&state=xyz123
```

Copy the `code` parameter.

#### Step 5: Exchange Code for Tokens

```bash
curl -X POST http://localhost:5000/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=authorization_code" \
  -d "code=AUTHORIZATION_CODE" \
  -d "redirect_uri=http://localhost:8080/callback" \
  -d "client_id=demo-client" \
  -d "code_verifier=YOUR_CODE_VERIFIER"
```

Response:
```json
{
  "access_token": "eyJraWQiOi...",
  "refresh_token": "eyJraWQiOi...",
  "scope": "openid profile email",
  "id_token": "eyJraWQiOi...",
  "token_type": "Bearer",
  "expires_in": 899
}
```

### 4. Client Credentials Flow (Confidential Client)

```bash
curl -X POST http://localhost:5000/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -u "confidential-client:secret123" \
  -d "grant_type=client_credentials" \
  -d "scope=read write"
```

### 5. Refresh Token

```bash
curl -X POST http://localhost:5000/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=refresh_token" \
  -d "refresh_token=YOUR_REFRESH_TOKEN" \
  -d "client_id=demo-client"
```

### 6. UserInfo Endpoint

```bash
curl http://localhost:5000/userinfo \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### 7. Token Introspection

```bash
curl -X POST http://localhost:5000/oauth2/introspect \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -u "confidential-client:secret123" \
  -d "token=YOUR_ACCESS_TOKEN"
```

## JWT Token Structure

### Access Token Claims

```json
{
  "sub": "user",
  "aud": "demo-client",
  "nbf": 1700000000,
  "scope": ["openid", "profile", "email"],
  "iss": "http://localhost:5000",
  "exp": 1700000900,
  "iat": 1700000000,
  "roles": ["ROLE_USER"],
  "user_id": 1,
  "email": "user@example.com",
  "name": "Regular User"
}
```

### ID Token Claims (OIDC)

```json
{
  "sub": "user",
  "aud": "demo-client",
  "auth_time": 1700000000,
  "iss": "http://localhost:5000",
  "exp": 1700000900,
  "iat": 1700000000,
  "email": "user@example.com",
  "name": "Regular User",
  "roles": ["ROLE_USER"]
}
```

## Registering a New Client via API

```bash
curl -X POST http://localhost:5000/api/clients \
  -H "Content-Type: application/json" \
  -u "admin:admin123" \
  -d '{
    "clientId": "my-new-client",
    "clientSecret": "my-secret",
    "clientName": "My New Application",
    "redirectUris": ["http://localhost:3000/callback"],
    "scopes": ["openid", "profile", "email", "read"],
    "grantTypes": ["authorization_code", "refresh_token"],
    "requireProofKey": true,
    "requireAuthorizationConsent": false,
    "accessTokenValiditySeconds": 900,
    "refreshTokenValiditySeconds": 86400
  }'
```

## Project Structure

```
src/main/java/com/amazon/ec2/demo/springbootec2/
├── Springbootec2Application.java
├── User.java                           # Enhanced with security fields
├── controller/
│   └── BasicController.java
├── service/
│   └── UserRespository.java            # Enhanced with security queries
└── authserver/
    ├── config/
    │   ├── AuthorizationServerConfig.java
    │   └── SecurityConfig.java
    ├── entity/
    │   ├── OAuth2ClientEntity.java
    │   ├── OAuth2AuthorizationEntity.java
    │   └── OAuth2AuthorizationConsentEntity.java
    ├── repository/
    │   ├── OAuth2ClientRepository.java
    │   ├── OAuth2AuthorizationRepository.java
    │   └── OAuth2AuthorizationConsentRepository.java
    ├── service/
    │   ├── CustomUserDetails.java
    │   ├── CustomUserDetailsService.java
    │   ├── JpaRegisteredClientRepository.java
    │   ├── JpaOAuth2AuthorizationService.java
    │   └── JpaOAuth2AuthorizationConsentService.java
    ├── controller/
    │   └── ClientController.java
    ├── dto/
    │   ├── RegisterClientRequest.java
    │   └── ClientResponse.java
    └── init/
        └── DataInitializer.java
```

## Security Considerations

1. **PKCE is mandatory** for public clients (SPAs, mobile apps)
2. **RSA keys** are generated at startup (for production, consider persistent key storage)
3. **Passwords** are encoded using BCrypt
4. **Token expiration**: Access tokens expire in 15-30 minutes, refresh tokens in 1-7 days
5. **HTTPS** should be used in production

## Troubleshooting

### Common Issues

1. **Database connection error**: Ensure MySQL is running and credentials are correct
2. **PKCE verification failed**: Ensure code_verifier matches the code_challenge
3. **Invalid redirect_uri**: The redirect URI must exactly match a registered URI
4. **Token expired**: Obtain a new token using the refresh token

### Debug Logging

Enable debug logging in `application.properties`:
```properties
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.security.oauth2=DEBUG
```

## References

- [Spring Authorization Server Documentation](https://docs.spring.io/spring-authorization-server/docs/current/reference/html/)
- [OAuth 2.0 RFC 6749](https://tools.ietf.org/html/rfc6749)
- [PKCE RFC 7636](https://tools.ietf.org/html/rfc7636)
- [OpenID Connect](https://openid.net/connect/)