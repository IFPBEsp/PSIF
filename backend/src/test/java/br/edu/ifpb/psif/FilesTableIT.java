package br.edu.ifpb.psif;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao das restricoes da tabela de arquivos.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class FilesTableIT {

    private static final String INSERT_FILE = """
            INSERT INTO files (owner_type, owner_id, original_name, content_type, size_bytes, storage_key, uploaded_by)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateFileWithUploadInstant() {
        UUID uploader = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "arquivos@ifpb.edu.br");

        insert("STUDENT_PHOTO", "foto.png", "image/png", 10L, "student_photo/1", uploader);

        Boolean hasInstant = jdbcTemplate.queryForObject(
                "SELECT uploaded_at IS NOT NULL FROM files WHERE storage_key = 'student_photo/1'", Boolean.class);
        assertThat(hasInstant).isTrue();
    }

    @Test
    void shouldRejectDuplicateStorageKey() {
        UUID uploader = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "arquivos@ifpb.edu.br");
        insert("STUDENT_PHOTO", "foto.png", "image/png", 10L, "student_photo/1", uploader);

        assertThatThrownBy(() -> insert("STUDENT_PHOTO", "foto.png", "image/png", 10L, "student_photo/1", uploader))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnsupportedContentType() {
        UUID uploader = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "arquivos@ifpb.edu.br");

        assertThatThrownBy(() -> insert("STUDENT_PHOTO", "foto.gif", "image/gif", 10L, "student_photo/1", uploader))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectEmptyFile() {
        UUID uploader = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "arquivos@ifpb.edu.br");

        assertThatThrownBy(() -> insert("STUDENT_PHOTO", "foto.png", "image/png", 0L, "student_photo/1", uploader))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectBlankName() {
        UUID uploader = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "arquivos@ifpb.edu.br");

        assertThatThrownBy(() -> insert("STUDENT_PHOTO", "  ", "image/png", 10L, "student_photo/1", uploader))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectMalformedOwnerType() {
        UUID uploader = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "arquivos@ifpb.edu.br");

        assertThatThrownBy(() -> insert("student-photo", "foto.png", "image/png", 10L, "student_photo/1", uploader))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownUploader() {
        assertThatThrownBy(() -> insert(
                "STUDENT_PHOTO", "foto.png", "image/png", 10L, "student_photo/1", UUID.randomUUID()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insert(
            String ownerType, String name, String contentType, long size, String storageKey, UUID uploader) {
        jdbcTemplate.update(INSERT_FILE, ownerType, UUID.randomUUID(), name, contentType, size, storageKey, uploader);
    }
}
