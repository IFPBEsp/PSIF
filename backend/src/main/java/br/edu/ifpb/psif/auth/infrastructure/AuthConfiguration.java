package br.edu.ifpb.psif.auth.infrastructure;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Habilita a configuração de autenticação e os componentes de senha e JWT.
 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
public class AuthConfiguration {

    /**
     * Define o codificador de senha com prefixo do algoritmo, compatível com o seed `{bcrypt}`.
     *
     * @return o codificador de senha
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /**
     * Define o emissor do token de acesso assinado com HS256.
     *
     * @param properties configuração de autenticação
     * @return o codificador JWT
     */
    @Bean
    public JwtEncoder jwtEncoder(AuthProperties properties) {
        return new NimbusJwtEncoder(new ImmutableSecret<SecurityContext>(properties.secretBytes()));
    }

    /**
     * Define o validador do token de acesso assinado com HS256.
     *
     * @param properties configuração de autenticação
     * @return o decodificador JWT
     */
    @Bean
    public JwtDecoder jwtDecoder(AuthProperties properties) {
        SecretKey key = new SecretKeySpec(properties.secretBytes(), "HmacSHA256");

        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
