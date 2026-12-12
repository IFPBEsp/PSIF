package br.edu.ifpb.psif.courses.infrastructure;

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

import br.edu.ifpb.psif.courses.domain.Course;

/**
 * Acesso aos dados de cursos.
 * <p>
 * Filtros combináveis e verificações de unicidade usam {@link CourseSpecifications}, em vez de um método por
 * combinação.
 */
public interface CourseRepository extends JpaRepository<Course, UUID>, JpaSpecificationExecutor<Course> {

    /**
     * Lista cursos carregando quem criou e quem editou na mesma consulta, sem N+1.
     *
     * @param spec filtros, ou nulo para listar todos
     * @param pageable paginação e ordenação
     * @return página de cursos
     */
    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Page<Course> findAll(@Nullable Specification<Course> spec, Pageable pageable);

    /**
     * Busca um curso carregando quem criou e quem editou.
     *
     * @param id identificador do curso
     * @return o curso, se existir
     */
    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Optional<Course> findById(UUID id);

    /**
     * Busca um curso bloqueando a linha até o fim da transação.
     *
     * @param id identificador do curso
     * @return o curso, se existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Course c WHERE c.id = :id")
    Optional<Course> findByIdForUpdate(@Param("id") UUID id);
}
