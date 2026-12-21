package br.edu.ifpb.psif.students.domain;

import java.util.UUID;

/**
 * Responsável do aluno com os contatos.
 *
 * @param id identificador do responsável
 * @param name nome do responsável
 * @param relationship parentesco
 * @param phone telefone
 * @param email e-mail da conta, quando o responsável tem acesso ao sistema
 */
public record StudentGuardian(UUID id, String name, String relationship, String phone, String email) {
}
