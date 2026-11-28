package cl.brarriodigital.bff.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import com.sun.net.httpserver.HttpServer;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class CognitoJwtDecoderTest {

    private static final String ISSUER = "https://issuer.example.test/pool";
    private static final String CLIENT_ID = "test-client-id";
    private static final String SUBJECT = "opaque-cognito-subject";
    private static final String KEY_ID = "test-key";

    private static HttpServer jwksServer;
    private static com.nimbusds.jose.jwk.RSAKey signingKey;
    private static String jwksUri;

    private JwtDecoder decoder;

    @BeforeAll
    static void startJwksServer() throws Exception {
        signingKey = new RSAKeyGenerator(2048).keyID(KEY_ID).generate();
        byte[] jwks = new JWKSet(signingKey.toPublicJWK())
                .toString()
                .getBytes(StandardCharsets.UTF_8);

        jwksServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        jwksServer.createContext("/jwks", exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, jwks.length);
            try (OutputStream response = exchange.getResponseBody()) {
                response.write(jwks);
            }
        });
        jwksServer.start();
        jwksUri = "http://127.0.0.1:" + jwksServer.getAddress().getPort() + "/jwks";
    }

    @AfterAll
    static void stopJwksServer() {
        jwksServer.stop(0);
    }

    @BeforeEach
    void setUp() {
        decoder = new CognitoJwtDecoderConfig().jwtDecoder(jwksUri, ISSUER, CLIENT_ID);
    }

    @Test
    void acceptsSignedAccessTokenAndUsesOpaqueSubject() throws Exception {
        var decoded = decoder.decode(token(ISSUER, CLIENT_ID, "access", Instant.now().plusSeconds(60), signingKey));

        assertThat(decoded.getSubject()).isEqualTo(SUBJECT);
    }

    @Test
    void rejectsWrongIssuer() throws Exception {
        assertInvalid(token("https://issuer.example.test/other-pool", CLIENT_ID, "access",
                Instant.now().plusSeconds(60), signingKey));
    }

    @Test
    void rejectsWrongClientId() throws Exception {
        assertInvalid(token(ISSUER, "another-client", "access", Instant.now().plusSeconds(60), signingKey));
    }

    @Test
    void rejectsIdToken() throws Exception {
        assertInvalid(token(ISSUER, CLIENT_ID, "id", Instant.now().plusSeconds(60), signingKey));
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        assertInvalid(token(ISSUER, CLIENT_ID, "access", Instant.now().minusSeconds(60), signingKey));
    }

    @Test
    void rejectsInvalidSignature() throws Exception {
        var otherKey = new RSAKeyGenerator(2048).keyID(KEY_ID).generate();
        assertInvalid(token(ISSUER, CLIENT_ID, "access", Instant.now().plusSeconds(60), otherKey));
    }

    private void assertInvalid(String token) {
        assertThatThrownBy(() -> decoder.decode(token))
                .isInstanceOf(JwtException.class);
    }

    private static String token(
            String issuer,
            String clientId,
            String tokenUse,
            Instant expiresAt,
            com.nimbusds.jose.jwk.RSAKey key) throws JOSEException {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject(SUBJECT)
                .issueTime(Date.from(now.minusSeconds(1)))
                .expirationTime(Date.from(expiresAt))
                .claim("token_use", tokenUse)
                .claim("client_id", clientId)
                .claim("cognito:groups", List.of("CITIZEN"))
                .build();
        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(KEY_ID).build(),
                claims);
        jwt.sign(new RSASSASigner(key));
        return jwt.serialize();
    }
}
