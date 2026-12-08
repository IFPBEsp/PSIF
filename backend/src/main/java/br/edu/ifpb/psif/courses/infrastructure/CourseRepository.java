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
 * Repositório JPA de cursos com carregamento dos autores de auditoria em lote,
 * bloqueio pessimista para regras dependentes de turma e consultas de unicidade.
 */
public interface CourseRepository extends JpaRepository<Course, UUID>, JpaSpecificationExecutor<Course> {

    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Page<Course> findAll(@Nullable Specification<Course> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Optional<Course> findById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Course c WHERE c.id = :id")
    Optional<Course> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            SELECT COUNT(c) > 0 FROM Course c
            WHERE LOWER(c.code) = LOWER(:code)
              AND (:excludeId IS NULL OR c.id <> :excludeId)
            """)
    boolean existsDuplicateCode(@Param("code") String code, @Param("excludeId") @Nullable UUID excludeId);

    @Query("""
            SELECT COUNT(c) > 0 FROM Course c
            WHERE LOWER(FUNCTION('immutable_unaccent', c.name)) = LOWER(FUNCTION('immutable_unaccent', :name))
              AND (:excludeId IS NULL OR c.id <> :excludeId)
            """)
    boolean existsDuplicateName(@Param("name") String name, @Param("excludeId") @Nullable UUID excludeId);
}
