package br.edu.ifpb.psif.courses.web;

import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.shared.audit.ActorReference;
import br.edu.ifpb.psif.shared.audit.AuditActorResponse;

/**
 * Converte o curso do domínio na resposta da API.
 */
public final class CourseResponseMapper {

    private CourseResponseMapper() {
    }

    /**
     * Monta a resposta de um curso, com quem criou e quem editou por último.
     *
     * @param course curso com os autores já carregados
     * @return resposta da API
     */
    public static CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCode(),
                course.getName(),
                course.getSeriesCount(),
                course.getStatus().name(),
                course.getCreatedAt(),
                toActor(course.getCreatedBy()),
                course.getUpdatedAt(),
                toActor(course.getUpdatedBy()));
    }

    private static AuditActorResponse toActor(ActorReference actor) {
        if (actor == null) {
            return null;
        }
        return new AuditActorResponse(actor.getId(), actor.getName());
    }
}
