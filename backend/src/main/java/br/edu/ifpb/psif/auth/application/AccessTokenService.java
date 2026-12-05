package br.edu.ifpb.psif.auth.application;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;

/**
 * Emite e valida o token de acesso HS256 com o usuário e a sessão.
 */
@Service
public class AccessTokenService {

    private static final String SESSION_CLAIM = "sid";

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final AuthProperties properties;

    /**
     * Cria o serviço de token de acesso.
     *
     * @param encoder codificador JWT
     * @param decoder decodificador JWT
     * @param properties configuração de autenticação
     */
    public AccessTokenService(JwtEncoder encoder, JwtDecoder decoder, AuthProperties properties) {
        this.encoder = encoder;
        this.decoder = decoder;
        this.properties = properties;
    }

    /**
     * Emite o token de acesso da sessão.
     *
     * @param userId conta autenticada
     * @param sessionId sessão persistida
     * @return o token assinado
     */
    public String issue(UUID userId, UUID sessionId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(userId.toString())
                .claim(SESSION_CLAIM, sessionId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(properties.accessTokenTtl()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /**
     * Valida a assinatura e a validade do token de acesso.
     *
     * @param token token recebido
     * @return os identificadores do usuário e da sessão
     * @throws JwtException quando o token é inválido ou expirou
     */
    public TokenClaims decode(String token) {
        Jwt jwt = decoder.decode(token);

        return new TokenClaims(
                UUID.fromString(jwt.getSubject()),
                UUID.fromString(jwt.getClaimAsString(SESSION_CLAIM)));
    }
}
