package br.edu.ifpb.psif.difficulties.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifpb.psif.difficulties.domain.Difficulty;
import br.edu.ifpb.psif.shared.status.RecordStatus;

/**
 * Acesso aos dados do catálogo de dificuldades.
 * <p>
 * Filtros combináveis e verificações de unicidade usam {@link DifficultySpecifications}.
 */
public interface DifficultyRepository
        extends JpaRepository<Difficulty, UUID>, JpaSpecificationExecutor<Difficulty> {

    /**
     * Lista dificuldades carregando quem criou e quem editou na mesma consulta, sem N+1.
     *
     * @param spec filtros, ou nulo para listar todas
     * @param pageable paginação e ordenação
     * @return página de dificuldades
     */
    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Page<Difficulty> findAll(@Nullable Specification<Difficulty> spec, Pageable pageable);

    /**
     * Busca uma dificuldade carregando quem criou e quem editou.
     *
     * @param id identificador da dificuldade
     * @return a dificuldade, se existir
     */
    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Optional<Difficulty> findById(UUID id);

    /**
     * Lista dificuldades pela situação, ordenadas por nome crescente com desempate por identificador.
     *
     * @param status situação desejada
     * @return lista ordenada de dificuldades
     */
    List<Difficulty> findByStatusOrderByNameAscIdAsc(RecordStatus status);

    /**
     * Busca uma dificuldade bloqueando a linha até o fim da transação.
     *
     * @param id identificador da dificuldade
     * @return a dificuldade, se existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Difficulty d WHERE d.id = :id")
    Optional<Difficulty> findByIdForUpdate(@Param("id") UUID id);
}
