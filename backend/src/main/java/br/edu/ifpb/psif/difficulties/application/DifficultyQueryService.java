package br.edu.ifpb.psif.difficulties.application;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.difficulties.domain.ActiveStudentCountQuery;
import br.edu.ifpb.psif.difficulties.domain.Difficulty;
import br.edu.ifpb.psif.difficulties.domain.DifficultyType;
import br.edu.ifpb.psif.difficulties.infrastructure.DifficultyRepository;
import br.edu.ifpb.psif.difficulties.infrastructure.DifficultySpecifications;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.pagination.PageRequestParams;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.status.RecordStatus;
import br.edu.ifpb.psif.shared.status.StatusFilter;

/**
 * Casos de uso de leitura de dificuldades: listar, listar ativas e consultar.
 */
@Service
@Transactional(readOnly = true)
public class DifficultyQueryService {

    private static final String DIFFICULTY_NOT_FOUND = "Dificuldade não encontrada.";
    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of("name", "name");
    private static final Set<Sort.Direction> ALLOWED_SORT_DIRECTIONS = EnumSet.of(Sort.Direction.ASC);
    private static final Sort.Order DEFAULT_ORDER = Sort.Order.asc("name");

    private final DifficultyRepository difficultyRepository;
    private final ActiveStudentCountQuery activeStudentCountQuery;

    public DifficultyQueryService(
            DifficultyRepository difficultyRepository,
            ActiveStudentCountQuery activeStudentCountQuery) {
        this.difficultyRepository = difficultyRepository;
        this.activeStudentCountQuery = activeStudentCountQuery;
    }

    /**
     * Lista dificuldades com paginação, busca por nome e filtros de tipo e situação.
     * A ordenação padrão é por nome de A a Z.
     *
     * @param q busca por nome, a partir de 2 caracteres
     * @param type filtro opcional de tipo
     * @param status filtro de situação; nulo usa {@code ATIVOS}
     * @param page número da página, a partir de 0
     * @param size itens por página
     * @param sort ordenação; só {@code name,asc} é aceito
     * @return página de dificuldades com contagem de alunos ativos vinculados
     */
    public Page<DifficultyView> list(
            String q, String type, String status, Integer page, Integer size, String sort) {
        StatusFilter statusFilter = StatusFilter.from(status);
        DifficultyType difficultyType = DifficultyType.fromOptional(type);
        Pageable pageable = PageRequestParams.of(
                page, size, sort, ALLOWED_SORT_FIELDS, ALLOWED_SORT_DIRECTIONS, DEFAULT_ORDER);

        Specification<Difficulty> spec = buildSpecification(q, difficultyType, statusFilter);
        Page<Difficulty> result = difficultyRepository.findAll(spec, pageable);

        List<UUID> ids = result.getContent().stream().map(Difficulty::getId).toList();
        Map<UUID, Long> counts = activeStudentCountQuery.countActiveStudentsByDifficultyIds(ids);

        return result.map(difficulty -> new DifficultyView(difficulty, counts.getOrDefault(difficulty.getId(), 0L)));
    }

    /**
     * Lista dificuldades ativas ordenadas por nome para escolha em novos vínculos (RN-03).
     *
     * @return lista de dificuldades ativas
     */
    public List<Difficulty> listActive() {
        return difficultyRepository.findByStatusOrderByNameAscIdAsc(RecordStatus.ACTIVE);
    }

    /**
     * Consulta uma dificuldade pelo identificador.
     *
     * @param id identificador da dificuldade
     * @return dificuldade com contagem de alunos ativos vinculados
     * @throws ResourceNotFoundException quando a dificuldade não existe
     */
    public DifficultyView getById(UUID id) {
        Difficulty difficulty = difficultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(DIFFICULTY_NOT_FOUND));
        long activeStudentCount = activeStudentCountQuery.countActiveStudentsByDifficultyId(id);
        return new DifficultyView(difficulty, activeStudentCount);
    }

    private static Specification<Difficulty> buildSpecification(
            String q, DifficultyType difficultyType, StatusFilter statusFilter) {
        Specification<Difficulty> spec = DifficultySpecifications.hasStatus(statusFilter);
        spec = combine(spec, DifficultySpecifications.hasType(difficultyType));
        Specification<Difficulty> termSpec = SearchTerm.from(q)
                .map(DifficultySpecifications::matchesTerm)
                .orElse(null);
        return combine(spec, termSpec);
    }

    private static Specification<Difficulty> combine(
            Specification<Difficulty> current, Specification<Difficulty> next) {
        if (next == null) {
            return current;
        }
        return current == null ? next : current.and(next);
    }
}
