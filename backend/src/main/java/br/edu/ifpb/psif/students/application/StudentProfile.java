package br.edu.ifpb.psif.students.application;

import java.util.List;
import java.util.UUID;

import br.edu.ifpb.psif.students.domain.ClassPeriod;
import br.edu.ifpb.psif.students.domain.GuardianPeriod;
import br.edu.ifpb.psif.students.domain.StudentClass;
import br.edu.ifpb.psif.students.domain.StudentDifficulty;
import br.edu.ifpb.psif.students.domain.StudentGuardian;
import br.edu.ifpb.psif.students.domain.StudentRecord;

/**
 * Dados do perfil do aluno. Os blocos que o perfil de quem abre não recebe vêm vazios.
 *
 * @param studentRecord dados pessoais do cadastro
 * @param age idade em anos completos, no horário de Brasília
 * @param photoFileId arquivo da foto, ou nulo sem foto
 * @param schoolClass turma atual, ou nulo sem matrícula aberta
 * @param difficulties dificuldades em ordem de nome
 * @param guardians responsáveis vinculados
 * @param classHistory turmas anteriores
 * @param guardianHistory responsáveis desvinculados
 */
public record StudentProfile(
        StudentRecord studentRecord,
        int age,
        UUID photoFileId,
        StudentClass schoolClass,
        List<StudentDifficulty> difficulties,
        List<StudentGuardian> guardians,
        List<ClassPeriod> classHistory,
        List<GuardianPeriod> guardianHistory) {
}
