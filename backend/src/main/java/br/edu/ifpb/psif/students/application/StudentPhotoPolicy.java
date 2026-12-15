package br.edu.ifpb.psif.students.application;

import java.util.UUID;

import org.springframework.stereotype.Component;

import br.edu.ifpb.psif.files.application.FileOwnerPolicy;
import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.users.domain.Permission;
import br.edu.ifpb.psif.users.domain.RolePermissions;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Política da foto do aluno: vê a foto quem vê o aluno, e troca a foto quem altera o cadastro.
 */
@Component
public class StudentPhotoPolicy implements FileOwnerPolicy {

    /**
     * Tipo de dono da foto do aluno; o id do dono é o id do aluno.
     */
    public static final String TYPE = "STUDENT_PHOTO";

    private final StudentVisibilityService visibility;

    /**
     * Cria a política da foto do aluno.
     *
     * @param visibility política de visibilidade de alunos
     */
    public StudentPhotoPolicy(StudentVisibilityService visibility) {
        this.visibility = visibility;
    }

    @Override
    public String type() {
        return TYPE;
    }

    @Override
    public FileKind kind() {
        return FileKind.PHOTO;
    }

    @Override
    public boolean canView(User user, UUID studentId) {
        return visibility.canView(user, studentId);
    }

    @Override
    public boolean canManage(User user, UUID studentId) {
        return RolePermissions.forRole(user.getRole()).contains(Permission.STUDENTS_UPDATE)
                && visibility.canView(user, studentId);
    }
}
