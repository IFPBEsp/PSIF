package br.edu.ifpb.psif.staff.web;

import br.edu.ifpb.psif.shared.audit.ActorReference;
import br.edu.ifpb.psif.shared.audit.AuditActorResponse;
import br.edu.ifpb.psif.staff.application.StaffCommandService.CreatedStaffMember;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Converte a conta da equipe para as respostas da API.
 */
final class StaffMemberResponseMapper {

    private StaffMemberResponseMapper() {
    }

    static StaffMemberResponse toResponse(User member) {
        return new StaffMemberResponse(
                member.getId(),
                member.getName(),
                member.getJobTitle(),
                member.getEmail(),
                member.getStatus().name(),
                member.getCreatedAt(),
                toActor(member.getCreatedBy()),
                member.getUpdatedAt(),
                toActor(member.getUpdatedBy()));
    }

    static CreatedStaffMemberResponse toResponse(CreatedStaffMember created) {
        return new CreatedStaffMemberResponse(toResponse(created.member()), created.provisionalPassword());
    }

    private static AuditActorResponse toActor(ActorReference actor) {
        if (actor == null) {
            return null;
        }
        return new AuditActorResponse(actor.getId(), actor.getName());
    }
}
