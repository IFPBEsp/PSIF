package br.edu.ifpb.psif.users.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import br.edu.ifpb.psif.shared.error.BusinessRuleException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios da politica de dominio de e-mail por perfil.
 */
class EmailDomainPolicyTest {

    @Test
    void shouldAcceptStudentInAcademicDomain() {
        assertThatCode(() -> EmailDomainPolicy.validate(UserRole.STUDENT, "aluno@academico.ifpb.edu.br"))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectStudentOutsideAcademicDomainWithExpectedDomainMessage() {
        assertThatThrownBy(() -> EmailDomainPolicy.validate(UserRole.STUDENT, "aluno@ifpb.edu.br"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining(EmailDomainPolicy.STUDENT_DOMAIN);
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"TEACHER", "PSYCHOPEDAGOGUE"})
    void shouldAcceptInstitutionalDomainForProfessorAndPsychopedagogue(UserRole role) {
        assertThatCode(() -> EmailDomainPolicy.validate(role, "pessoa@ifpb.edu.br"))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"TEACHER", "PSYCHOPEDAGOGUE"})
    void shouldRejectInstitutionalProfilesOutsideInstitutionalDomainWithExpectedDomainMessage(UserRole role) {
        assertThatThrownBy(() -> EmailDomainPolicy.validate(role, "pessoa@academico.ifpb.edu.br"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining(EmailDomainPolicy.INSTITUTIONAL_DOMAIN);
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"TEACHER", "PSYCHOPEDAGOGUE"})
    void shouldRejectPersonalDomainForInstitutionalProfiles(UserRole role) {
        assertThatThrownBy(() -> EmailDomainPolicy.validate(role, "pessoa@gmail.com"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining(EmailDomainPolicy.INSTITUTIONAL_DOMAIN);
    }

    @Test
    void shouldAcceptGuardianInAnyValidDomain() {
        assertThatCode(() -> EmailDomainPolicy.validate(UserRole.GUARDIAN, "responsavel@gmail.com"))
                .doesNotThrowAnyException();
        assertThatCode(() -> EmailDomainPolicy.validate(UserRole.GUARDIAN, "responsavel@ifpb.edu.br"))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldNormalizeUppercaseDomainAndSurroundingSpaces() {
        assertThatCode(() -> EmailDomainPolicy.validate(UserRole.STUDENT, "  ALUNO@ACADEMICO.IFPB.EDU.BR  "))
                .doesNotThrowAnyException();
        assertThatCode(() -> EmailDomainPolicy.validate(UserRole.TEACHER, "  PROFESSOR@IFPB.EDU.BR  "))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectEmailWithoutValidShape() {
        assertThatThrownBy(() -> EmailDomainPolicy.validate(UserRole.GUARDIAN, "sem-arroba"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Informe um e-mail válido.");

        assertThatThrownBy(() -> EmailDomainPolicy.validate(UserRole.STUDENT, "aluno@academico"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Informe um e-mail válido.");

        assertThatThrownBy(() -> EmailDomainPolicy.validate(UserRole.TEACHER, null))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Informe um e-mail válido.");
    }
}
