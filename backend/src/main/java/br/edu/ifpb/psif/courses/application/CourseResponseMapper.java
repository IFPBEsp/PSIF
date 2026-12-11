package br.edu.ifpb.psif.courses.application;

import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.shared.audit.AuditActorResponse;
import br.edu.ifpb.psif.courses.web.CourseResponse;
import br.edu.ifpb.psif.shared.audit.ActorReference;

/**
 * Converte {@link Course} para o contrato de resposta da API.
 */
public final class CourseResponseMapper {

    private CourseResponseMapper() {
    }

    /**
     * Mapeia a entidade e seus autores carregados para {@link CourseResponse}.
     *
     * @param course curso persistido
     * @return resposta formatada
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
