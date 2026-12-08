package br.edu.ifpb.psif.auth.infrastructure;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração da autenticação, lida das variáveis de ambiente da implantação.
 *
 * @param jwtSecret segredo HS256 usado para assinar o token de acesso
 * @param accessTokenTtl validade do token de acesso
 * @param inactivityTimeout janela máxima sem uso antes de encerrar a sessão
 * @param activityUpdateInterval intervalo mínimo entre gravações da última atividade
 * @param refreshGracePeriod janela em que o refresh token anterior ainda é aceito depois da
 *     rotação, para renovações concorrentes não derrubarem a sessão
 * @param bootstrap dados da primeira conta Psicopedagoga
 */
@ConfigurationProperties(prefix = "psif.auth")
public record AuthProperties(
        String jwtSecret,
        Duration accessTokenTtl,
        Duration inactivityTimeout,
        Duration activityUpdateInterval,
        Duration refreshGracePeriod,
        Bootstrap bootstrap) {

    /**
     * Dados de implantação da primeira conta Psicopedagoga.
     *
     * @param name nome da conta inicial
     * @param email e-mail da conta inicial
     * @param password senha provisória da conta inicial
     * @param jobTitle cargo da conta inicial
     */
    public record Bootstrap(String name, String email, String password, String jobTitle) {
    }

    /**
     * Retorna o segredo em bytes UTF-8.
     *
     * @return bytes do segredo HS256
     */
    public byte[] secretBytes() {
        return jwtSecret == null ? new byte[0] : jwtSecret.getBytes(StandardCharsets.UTF_8);
    }
}
