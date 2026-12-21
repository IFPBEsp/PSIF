package br.edu.ifpb.psif.students.application;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.files.application.FileService;
import br.edu.ifpb.psif.files.application.FileView;
import br.edu.ifpb.psif.files.domain.FileOwner;
import br.edu.ifpb.psif.shared.error.ForbiddenException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.students.domain.StudentAge;
import br.edu.ifpb.psif.students.domain.StudentRecord;
import br.edu.ifpb.psif.students.infrastructure.StudentProfileRepository;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRole;

/**
 * Monta o perfil do aluno, lendo só os blocos que o perfil de quem abre recebe.
 */
@Service
public class StudentProfileService {

    private static final ZoneId SCHOOL_ZONE = ZoneId.of("America/Sao_Paulo");

    private static final String NOT_FOUND_DETAIL = "Aluno não encontrado.";

    private static final String STUDENT_ONLY_DETAIL = "Apenas o aluno pode abrir o próprio perfil.";

    private final StudentVisibilityService visibility;
    private final StudentProfileRepository repository;
    private final FileService files;
    private final Clock clock;

    /**
     * Cria o serviço do perfil do aluno.
     *
     * @param visibility política de visibilidade de alunos
     * @param repository leitura dos dados do perfil
     * @param files arquivos, para localizar a foto
     * @param clock relógio do sistema
     */
    public StudentProfileService(
            StudentVisibilityService visibility,
            StudentProfileRepository repository,
            FileService files,
            Clock clock) {
        this.visibility = visibility;
        this.repository = repository;
        this.files = files;
        this.clock = clock;
    }

    /**
     * Abre o perfil de um aluno do escopo do usuário.
     *
     * @param user conta da sessão
     * @param studentId aluno consultado
     * @return o perfil com os blocos permitidos a quem abre
     * @throws ResourceNotFoundException quando o aluno não existe ou está fora do escopo
     */
    @Transactional(readOnly = true)
    public StudentProfile open(User user, UUID studentId) {
        visibility.open(user, studentId);

        StudentRecord studentRecord = repository.findRecord(studentId);
        boolean seesGuardians = user.getRole() != UserRole.TEACHER;
        boolean seesHistory = user.getRole() == UserRole.PSYCHOPEDAGOGUE;

        return new StudentProfile(
                studentRecord,
                StudentAge.inYears(studentRecord.birthDate(), LocalDate.now(clock.withZone(SCHOOL_ZONE))),
                findPhoto(user, studentId),
                repository.findCurrentClass(studentId).orElse(null),
                repository.findDifficulties(studentId),
                seesGuardians ? repository.findGuardians(studentId) : List.of(),
                seesHistory ? repository.findClassHistory(studentId) : List.of(),
                seesHistory ? repository.findGuardianHistory(studentId) : List.of());
    }

    /**
     * Abre o perfil do próprio aluno.
     *
     * @param user conta da sessão
     * @return o perfil do aluno da sessão
     * @throws ForbiddenException quando a conta não é de aluno
     */
    @Transactional(readOnly = true)
    public StudentProfile openOwn(User user) {
        if (user.getRole() != UserRole.STUDENT) {
            throw new ForbiddenException(STUDENT_ONLY_DETAIL);
        }

        UUID studentId = repository.findStudentIdByUser(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_DETAIL));

        return open(user, studentId);
    }

    private UUID findPhoto(User user, UUID studentId) {
        return files.list(user, new FileOwner(StudentPhotoPolicy.TYPE, studentId)).stream()
                .findFirst()
                .map(FileView::id)
                .orElse(null);
    }
}
