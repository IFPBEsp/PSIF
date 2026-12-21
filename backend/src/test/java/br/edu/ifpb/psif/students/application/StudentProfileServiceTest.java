package br.edu.ifpb.psif.students.application;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import br.edu.ifpb.psif.files.application.FileService;
import br.edu.ifpb.psif.files.application.FileView;
import br.edu.ifpb.psif.files.domain.FileOwner;
import br.edu.ifpb.psif.shared.error.ForbiddenException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.students.domain.ClassPeriod;
import br.edu.ifpb.psif.students.domain.GuardianPeriod;
import br.edu.ifpb.psif.students.domain.StudentClass;
import br.edu.ifpb.psif.students.domain.StudentGuardian;
import br.edu.ifpb.psif.students.domain.StudentRecord;
import br.edu.ifpb.psif.students.infrastructure.StudentProfileRepository;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes unitários da montagem do perfil do aluno conforme quem abre.
 */
class StudentProfileServiceTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(2010, 3, 10);
    private static final Instant EVE_OF_BIRTHDAY_IN_SAO_PAULO = Instant.parse("2026-03-10T02:30:00Z");

    private final UUID studentId = UUID.randomUUID();

    private StudentVisibilityService visibility;
    private StudentProfileRepository repository;
    private FileService files;
    private StudentProfileService service;

    @BeforeEach
    void setUp() {
        visibility = mock(StudentVisibilityService.class);
        repository = mock(StudentProfileRepository.class);
        files = mock(FileService.class);
        service = new StudentProfileService(
                visibility, repository, files, Clock.fixed(EVE_OF_BIRTHDAY_IN_SAO_PAULO, ZoneOffset.UTC));

        StudentGuardian guardian =
                new StudentGuardian(UUID.randomUUID(), "Maria Silva", "MOTHER", "(83) 99111-0001", "maria@email.com");
        StudentClass schoolClass = new StudentClass("TIN", "Técnico em Informática", 2, 2026);
        when(repository.findRecord(studentId)).thenReturn(new StudentRecord(
                studentId, "João", "joao@academico.ifpb.edu.br", BIRTH_DATE, null, null, "Esperança", null, "ACTIVE"));
        when(repository.findCurrentClass(studentId)).thenReturn(Optional.of(schoolClass));
        when(repository.findDifficulties(studentId)).thenReturn(List.of());
        when(repository.findGuardians(studentId)).thenReturn(List.of(guardian));
        when(repository.findClassHistory(studentId)).thenReturn(List.of(
                new ClassPeriod(schoolClass, Instant.EPOCH, Instant.EPOCH)));
        when(repository.findGuardianHistory(studentId)).thenReturn(List.of(
                new GuardianPeriod(guardian, Instant.EPOCH, Instant.EPOCH)));
        when(files.list(any(), any())).thenReturn(List.of());
    }

    @Test
    void shouldGivePsychopedagogueEveryBlock() {
        StudentProfile profile = service.open(user(UserRole.PSYCHOPEDAGOGUE), studentId);

        assertThat(profile.guardians()).hasSize(1);
        assertThat(profile.classHistory()).hasSize(1);
        assertThat(profile.guardianHistory()).hasSize(1);
    }

    @Test
    void shouldNotReadGuardiansNorHistoryForTeacher() {
        StudentProfile profile = service.open(user(UserRole.TEACHER), studentId);

        assertThat(profile.guardians()).isEmpty();
        verify(repository, never()).findGuardians(any());
        verify(repository, never()).findClassHistory(any());
        verify(repository, never()).findGuardianHistory(any());
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"STUDENT", "GUARDIAN"})
    void shouldNotReadHistoryForFamily(UserRole role) {
        StudentProfile profile = service.open(user(role), studentId);

        assertThat(profile.guardians()).hasSize(1);
        verify(repository, never()).findClassHistory(any());
        verify(repository, never()).findGuardianHistory(any());
    }

    @Test
    void shouldReadNothingWhenStudentIsNotVisible() {
        User teacher = user(UserRole.TEACHER);
        when(visibility.open(teacher, studentId)).thenThrow(new ResourceNotFoundException("Aluno não encontrado."));

        assertThatThrownBy(() -> service.open(teacher, studentId)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(repository, files);
    }

    @Test
    void shouldCountAgeInSaoPauloTime() {
        assertThat(service.open(user(UserRole.STUDENT), studentId).age()).isEqualTo(15);
    }

    @Test
    void shouldPointToThePhoto() {
        User psychopedagogue = user(UserRole.PSYCHOPEDAGOGUE);
        UUID photoId = UUID.randomUUID();
        when(files.list(psychopedagogue, new FileOwner("STUDENT_PHOTO", studentId))).thenReturn(List.of(
                new FileView(photoId, "foto.png", "image/png", 10, Instant.EPOCH, "Ana")));

        assertThat(service.open(psychopedagogue, studentId).photoFileId()).isEqualTo(photoId);
        assertThat(service.open(user(UserRole.TEACHER), studentId).photoFileId()).isNull();
    }

    @Test
    void shouldOpenOwnProfileOnlyForStudent() {
        User student = user(UserRole.STUDENT);
        when(repository.findStudentIdByUser(student.getId())).thenReturn(Optional.of(studentId));

        assertThat(service.openOwn(student).studentRecord().id()).isEqualTo(studentId);
        verify(visibility).open(student, studentId);
        assertThatThrownBy(() -> service.openOwn(user(UserRole.GUARDIAN))).isInstanceOf(ForbiddenException.class);
    }

    private User user(UserRole role) {
        User user = mock(User.class);
        UUID userId = UUID.randomUUID();
        when(user.getId()).thenReturn(userId);
        when(user.getRole()).thenReturn(role);
        return user;
    }
}
