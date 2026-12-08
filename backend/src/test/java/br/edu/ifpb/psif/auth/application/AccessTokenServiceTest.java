package br.edu.ifpb.psif.auth.application;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes da emissão e validação do token de acesso.
 */
class AccessTokenServiceTest {

    private static final String SECRET = "segredo-de-teste-com-no-minimo-32-bytes";

    private static final UUID USER_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

    private static final UUID SESSION_ID = UUID.fromString("90000000-0000-0000-0000-000000000001");

    @Test
    void shouldIssueTokenWithUserAndSession() {
        AccessTokenService service = service(Duration.ofMinutes(10));

        TokenClaims claims = service.decode(service.issue(USER_ID, SESSION_ID));

        assertThat(claims.userId()).isEqualTo(USER_ID);
        assertThat(claims.sessionId()).isEqualTo(SESSION_ID);
    }

    @Test
    void shouldRejectExpiredToken() {
        AccessTokenService service = service(Duration.ofMinutes(10));
        String token = expiredToken();

        assertThatThrownBy(() -> service.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void shouldRejectTokenSignedWithAnotherSecret() {
        AccessTokenService issuer = service(Duration.ofMinutes(10));
        AccessTokenService validator = new AccessTokenService(
                encoder("outro-segredo-de-teste-com-32-bytes"), decoder("outro-segredo-de-teste-com-32-bytes"),
                properties(Duration.ofMinutes(10)));

        String token = issuer.issue(USER_ID, SESSION_ID);

        assertThatThrownBy(() -> validator.decode(token)).isInstanceOf(JwtException.class);
    }

    private AccessTokenService service(Duration ttl) {
        return new AccessTokenService(encoder(SECRET), decoder(SECRET), properties(ttl));
    }

    private AuthProperties properties(Duration ttl) {
        return new AuthProperties(
                SECRET,
                ttl,
                Duration.ofHours(2),
                Duration.ofMinutes(1),
                Duration.ofSeconds(30),
                new AuthProperties.Bootstrap("Ana", "ana@ifpb.edu.br", "Senha@123", "Psicopedagoga"));
    }

    private JwtEncoder encoder(String secret) {
        return new NimbusJwtEncoder(new ImmutableSecret<SecurityContext>(secret.getBytes()));
    }

    private JwtDecoder decoder(String secret) {
        SecretKey key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");

        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private String expiredToken() {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(USER_ID.toString())
                .claim("sid", SESSION_ID.toString())
                .issuedAt(now.minus(Duration.ofHours(2)))
                .expiresAt(now.minus(Duration.ofHours(1)))
                .build();

        return encoder(SECRET)
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
