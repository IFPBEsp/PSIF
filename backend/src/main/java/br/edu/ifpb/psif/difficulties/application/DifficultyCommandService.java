package br.edu.ifpb.psif.difficulties.application;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.difficulties.domain.ActiveStudentCountQuery;
import br.edu.ifpb.psif.difficulties.domain.Difficulty;
import br.edu.ifpb.psif.difficulties.infrastructure.DifficultyRepository;
import br.edu.ifpb.psif.difficulties.infrastructure.DifficultySpecifications;
import br.edu.ifpb.psif.shared.error.ConflictException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.error.UniqueViolationTranslator;

/**
 * Casos de uso de escrita de dificuldades: cadastrar, editar, inativar e reativar.
 */
@Service
@Transactional
public class DifficultyCommandService {

    private static final String DIFFICULTY_NOT_FOUND = "Dificuldade não encontrada.";
    private static final String DUPLICATE_NAME_MESSAGE =
            "Já existe uma dificuldade com este nome. Use outro nome e salve de novo.";

    private static final UniqueViolationTranslator UNIQUE_VIOLATIONS = UniqueViolationTranslator.of(Map.of(
            "uk_difficulties_name", new UniqueViolationTranslator.FieldConflict("name", DUPLICATE_NAME_MESSAGE)));

    private final DifficultyRepository difficultyRepository;
    private final ActiveStudentCountQuery activeStudentCountQuery;
    private final EntityManager entityManager;
    private final Clock clock;

    public DifficultyCommandService(
            DifficultyRepository difficultyRepository,
            ActiveStudentCountQuery activeStudentCountQuery,
            EntityManager entityManager,
            Clock clock) {
        this.difficultyRepository = difficultyRepository;
        this.activeStudentCountQuery = activeStudentCountQuery;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    /**
     * Cadastra uma dificuldade como Ativo.
     *
     * @param command dados da dificuldade
     * @param actorId usuário que cadastra
     * @return dificuldade criada
     * @throws ConflictException quando o nome já existe ignorando caixa e acento
     */
    public DifficultyView create(SaveDifficultyCommand command, UUID actorId) {
        ensureUniqueName(command.name(), null);

        Difficulty difficulty = Difficulty.create(
                command.name(),
                command.type(),
                command.description(),
                command.characteristics(),
                command.moreInfo(),
                actorId,
                Instant.now(clock));
        Difficulty saved = saveAndFlushTranslatingConflict(difficulty);
        entityManager.detach(saved);

        return new DifficultyView(reloadWithActors(saved.getId()), 0L);
    }

    /**
     * Edita os dados de uma dificuldade sem mudar a situação.
     *
     * @param id identificador da dificuldade
     * @param command novos dados da dificuldade
     * @param actorId usuário que edita
     * @return dificuldade atualizada com contagem de alunos ativos vinculados
     * @throws ResourceNotFoundException quando a dificuldade não existe
     * @throws ConflictException quando o nome já pertence a outra dificuldade
     */
    public DifficultyView update(UUID id, SaveDifficultyCommand command, UUID actorId) {
        Difficulty difficulty = lockDifficulty(id);

        ensureUniqueName(command.name(), id);

        difficulty.update(
                command.name(),
                command.type(),
                command.description(),
                command.characteristics(),
                command.moreInfo(),
                actorId,
                Instant.now(clock));
        saveAndFlushTranslatingConflict(difficulty);
        entityManager.detach(difficulty);

        return reloadView(id);
    }

    /**
     * Inativa uma dificuldade. Repetir a operação não muda nada.
     *
     * @param id identificador da dificuldade
     * @param actorId usuário que inativa
     * @return dificuldade inativa com contagem de alunos ativos vinculados
     * @throws ResourceNotFoundException quando a dificuldade não existe
     */
    public DifficultyView inactivate(UUID id, UUID actorId) {
        Difficulty difficulty = lockDifficulty(id);

        if (difficulty.inactivate(actorId, Instant.now(clock))) {
            difficultyRepository.saveAndFlush(difficulty);
        }
        entityManager.detach(difficulty);

        return reloadView(id);
    }

    /**
     * Reativa uma dificuldade. Repetir a operação não muda nada.
     *
     * @param id identificador da dificuldade
     * @param actorId usuário que reativa
     * @return dificuldade ativa com contagem de alunos ativos vinculados
     * @throws ResourceNotFoundException quando a dificuldade não existe
     */
    public DifficultyView reactivate(UUID id, UUID actorId) {
        Difficulty difficulty = lockDifficulty(id);

        if (difficulty.reactivate(actorId, Instant.now(clock))) {
            difficultyRepository.saveAndFlush(difficulty);
        }
        entityManager.detach(difficulty);

        return reloadView(id);
    }

    private Difficulty lockDifficulty(UUID id) {
        return difficultyRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(DIFFICULTY_NOT_FOUND));
    }

    private void ensureUniqueName(String name, UUID excludeId) {
        if (difficultyRepository.exists(DifficultySpecifications.nameEqualsIgnoringCaseAndAccent(name, excludeId))) {
            throw new ConflictException("name", DUPLICATE_NAME_MESSAGE);
        }
    }

    private Difficulty saveAndFlushTranslatingConflict(Difficulty difficulty) {
        try {
            return difficultyRepository.saveAndFlush(difficulty);
        } catch (DataIntegrityViolationException ex) {
            throw UNIQUE_VIOLATIONS.translate(ex);
        }
    }

    private Difficulty reloadWithActors(UUID id) {
        return difficultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DIFFICULTY_NOT_FOUND));
    }

    private DifficultyView reloadView(UUID id) {
        return new DifficultyView(
                reloadWithActors(id),
                activeStudentCountQuery.countActiveStudentsByDifficultyId(id));
    }
}
