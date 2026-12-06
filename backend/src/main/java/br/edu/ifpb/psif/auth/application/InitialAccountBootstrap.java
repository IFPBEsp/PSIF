package br.edu.ifpb.psif.auth.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.users.domain.EmailDomainPolicy;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

/**
 * Cria a primeira conta Psicopedagoga na implantação, uma única vez, a partir das variáveis de
 * ambiente.
 */
@Component
public class InitialAccountBootstrap implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties properties;
    private final boolean enabled;

    /**
     * Cria o inicializador da conta Psicopedagoga.
     *
     * @param users acesso às contas
     * @param passwordEncoder codificador de senha
     * @param properties configuração de autenticação
     * @param enabled indica se o bootstrap roda na inicialização
     */
    public InitialAccountBootstrap(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            AuthProperties properties,
            @Value("${psif.auth.bootstrap.enabled:true}") boolean enabled) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.enabled = enabled;
    }

    /**
     * Executa o bootstrap na inicialização da aplicação.
     *
     * @param args argumentos da aplicação
     */
    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }

        bootstrap(properties.bootstrap());
    }

    /**
     * Cria a primeira conta Psicopedagoga quando ainda não existe nenhuma.
     *
     * @param data dados de implantação da conta inicial
     * @throws IllegalStateException quando os dados estão ausentes ou a senha ou o e-mail não
     *     atendem à regra
     */
    @Transactional
    public void bootstrap(AuthProperties.Bootstrap data) {
        if (users.existsByRole(UserRole.PSYCHOPEDAGOGUE)) {
            return;
        }

        requireFilled(data);

        try {
            PasswordPolicy.validate(data.password());
        } catch (BusinessRuleException exception) {
            throw new IllegalStateException(
                    "AUTH_INITIAL_ADMIN_PASSWORD não atende à regra de senha.", exception);
        }

        String email = EmailDomainPolicy.normalize(data.email());
        try {
            EmailDomainPolicy.validate(UserRole.PSYCHOPEDAGOGUE, email);
        } catch (BusinessRuleException exception) {
            throw new IllegalStateException(
                    "AUTH_INITIAL_ADMIN_EMAIL não atende à regra de e-mail: " + exception.getMessage(),
                    exception);
        }

        User account = User.createAwaitingFirstAccess(
                data.name().trim(),
                email,
                passwordEncoder.encode(data.password()),
                UserRole.PSYCHOPEDAGOGUE,
                data.jobTitle().trim());
        users.save(account);
    }

    private void requireFilled(AuthProperties.Bootstrap data) {
        if (data == null
                || isBlank(data.name())
                || isBlank(data.email())
                || isBlank(data.password())
                || isBlank(data.jobTitle())) {
            throw new IllegalStateException(
                    "AUTH_INITIAL_ADMIN_NAME, AUTH_INITIAL_ADMIN_EMAIL, AUTH_INITIAL_ADMIN_PASSWORD e "
                            + "AUTH_INITIAL_ADMIN_JOB_TITLE são obrigatórios para criar a primeira conta.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
