package br.edu.ifpb.psif.difficulties.web;

import br.edu.ifpb.psif.difficulties.application.DifficultyView;
import br.edu.ifpb.psif.difficulties.domain.Difficulty;
import br.edu.ifpb.psif.shared.audit.ActorReference;
import br.edu.ifpb.psif.shared.audit.AuditActorResponse;

/**
 * Converte a dificuldade do domínio nas respostas da API.
 */
public final class DifficultyResponseMapper {

    private DifficultyResponseMapper() {
    }

    /**
     * Monta a resposta completa de uma dificuldade.
     *
     * @param view dificuldade com contagem de alunos ativos e autores carregados
     * @return resposta da API
     */
    public static DifficultyResponse toResponse(DifficultyView view) {
        Difficulty difficulty = view.difficulty();
        return new DifficultyResponse(
                difficulty.getId(),
                difficulty.getName(),
                difficulty.getType().name(),
                difficulty.getDescription(),
                difficulty.getCharacteristics(),
                difficulty.getMoreInfo(),
                view.activeStudentCount(),
                difficulty.getStatus().name(),
                difficulty.getCreatedAt(),
                toActor(difficulty.getCreatedBy()),
                difficulty.getUpdatedAt(),
                toActor(difficulty.getUpdatedBy()));
    }

    /**
     * Monta a opção resumida de uma dificuldade ativa.
     *
     * @param difficulty dificuldade ativa
     * @return opção para escolha em novos vínculos
     */
    public static DifficultyOptionResponse toOptionResponse(Difficulty difficulty) {
        return new DifficultyOptionResponse(
                difficulty.getId(),
                difficulty.getName(),
                difficulty.getType().name(),
                difficulty.getDescription());
    }

    private static AuditActorResponse toActor(ActorReference actor) {
        if (actor == null) {
            return null;
        }
        return new AuditActorResponse(actor.getId(), actor.getName());
    }
}
