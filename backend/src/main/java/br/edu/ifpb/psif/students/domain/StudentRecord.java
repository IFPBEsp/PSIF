package br.edu.ifpb.psif.students.domain;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Dados pessoais do cadastro do aluno.
 *
 * @param id identificador do aluno
 * @param name nome do aluno
 * @param academicEmail e-mail da conta do aluno
 * @param birthDate data de nascimento
 * @param phone telefone, quando informado
 * @param address endereço, quando informado
 * @param city cidade
 * @param personalEmail e-mail pessoal, quando informado
 * @param status situação do aluno
 */
public record StudentRecord(
        UUID id,
        String name,
        String academicEmail,
        LocalDate birthDate,
        String phone,
        String address,
        String city,
        String personalEmail,
        String status) {
}
