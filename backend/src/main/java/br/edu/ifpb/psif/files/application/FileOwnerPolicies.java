package br.edu.ifpb.psif.files.application;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * Registro das políticas publicadas pelos módulos donos de arquivos.
 */
@Component
public class FileOwnerPolicies {

    private static final Pattern TYPE_PATTERN = Pattern.compile("^[A-Z][A-Z_]{0,39}$");

    private final Map<String, FileOwnerPolicy> policies;

    /**
     * Cria o registro a partir das políticas publicadas.
     *
     * @param policies políticas dos tipos de dono
     * @throws IllegalStateException quando um tipo é inválido ou aparece mais de uma vez
     */
    public FileOwnerPolicies(List<FileOwnerPolicy> policies) {
        Map<String, FileOwnerPolicy> byType = new HashMap<>();

        for (FileOwnerPolicy policy : policies) {
            String type = policy.type();
            if (type == null || !TYPE_PATTERN.matcher(type).matches()) {
                throw new IllegalStateException("Tipo de dono de arquivo inválido: " + type);
            }
            if (byType.putIfAbsent(type, policy) != null) {
                throw new IllegalStateException("Tipo de dono de arquivo duplicado: " + type);
            }
        }

        this.policies = Map.copyOf(byType);
    }

    /**
     * Busca a política de um tipo de dono.
     *
     * @param type tipo de dono informado
     * @return a política, ou vazio quando o tipo não é registrado
     */
    public Optional<FileOwnerPolicy> find(String type) {
        if (type == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(policies.get(type));
    }
}
