package br.edu.ifpb.psif.files.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import br.edu.ifpb.psif.files.application.FileOwnerLock;
import br.edu.ifpb.psif.files.domain.FileOwner;

/**
 * Trava por dono com advisory lock do PostgreSQL, liberado no fim da transação.
 */
@Component
public class PostgresFileOwnerLock implements FileOwnerLock {

    private static final String LOCK_SQL = "SELECT pg_advisory_xact_lock(hashtextextended(?, 0))";

    private final JdbcTemplate jdbcTemplate;

    /**
     * Cria a trava por dono.
     *
     * @param jdbcTemplate acesso ao banco
     */
    public PostgresFileOwnerLock(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void lock(FileOwner owner) {
        jdbcTemplate.query(LOCK_SQL, resultSet -> null, "files:" + owner.type() + ":" + owner.id());
    }
}
