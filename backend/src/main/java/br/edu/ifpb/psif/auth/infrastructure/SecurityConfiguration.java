package br.edu.ifpb.psif.auth.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import br.edu.ifpb.psif.shared.error.AccessDeniedProblem;
import br.edu.ifpb.psif.shared.error.ProblemResponseWriter;

/**
 * Configura a API sem estado, autenticada por token de acesso em {@code Authorization: Bearer}.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    /**
     * Define a cadeia de segurança HTTP.
     * <p>
     * Rotas de autenticação, saúde e documentação são públicas; as demais exigem sessão válida.
     * Cookies ficam restritos ao BFF, por isso a API não usa CSRF nem sessão HTTP.
     *
     * @param http construtor da cadeia de segurança
     * @param filter filtro de validação da sessão
     * @param problems escritor de respostas de erro
     * @return a cadeia de segurança configurada
     * @throws Exception quando a configuração falha
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, SessionAuthenticationFilter filter, ProblemResponseWriter problems)
            throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/dev-login")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/dev-users")
                        .permitAll()
                        .requestMatchers(
                                "/actuator/health",
                                "/error",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                problems.writeUnauthorized(request, response))
                        .accessDeniedHandler((request, response, exception) -> problems.write(
                                request,
                                response,
                                HttpStatus.FORBIDDEN,
                                AccessDeniedProblem.TYPE,
                                AccessDeniedProblem.TITLE,
                                AccessDeniedProblem.DETAIL)))
                .addFilterBefore(filter, AuthorizationFilter.class);

        return http.build();
    }
}
