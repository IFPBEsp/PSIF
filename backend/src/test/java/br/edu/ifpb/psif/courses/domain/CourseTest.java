package br.edu.ifpb.psif.courses.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.psif.shared.status.RecordStatus;

class CourseTest {

    private static final UUID CREATOR_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID EDITOR_ID = UUID.fromString("10000000-0000-0000-0000-000000000002");

    @Test
    void shouldCreateActiveCourseTrimmingFieldsAndRecordingCreationAudit() {
        Instant createdAt = Instant.parse("2026-12-01T10:00:00Z");

        Course course = Course.create("  TIN  ", "  Técnico em Informática  ", 4, CREATOR_ID, createdAt);

        assertThat(course.getCode()).isEqualTo("TIN");
        assertThat(course.getName()).isEqualTo("Técnico em Informática");
        assertThat(course.getSeriesCount()).isEqualTo(4);
        assertThat(course.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(course.getCreatedAt()).isEqualTo(createdAt);
        assertThat(course.getCreatedById()).isEqualTo(CREATOR_ID);
        assertThat(course.getUpdatedAt()).isNull();
        assertThat(course.getUpdatedById()).isNull();
    }

    @Test
    void shouldUpdateCoursePreservingCreationAuditAndStatus() {
        Instant createdAt = Instant.parse("2026-12-01T10:00:00Z");
        Instant updatedAt = Instant.parse("2026-12-05T14:30:00Z");
        Course course = Course.create("TIN", "Técnico em Informática", 4, CREATOR_ID, createdAt);

        course.update(" TAD ", " Técnico em Administração ", 3, EDITOR_ID, updatedAt);

        assertThat(course.getCode()).isEqualTo("TAD");
        assertThat(course.getName()).isEqualTo("Técnico em Administração");
        assertThat(course.getSeriesCount()).isEqualTo(3);
        assertThat(course.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(course.getCreatedAt()).isEqualTo(createdAt);
        assertThat(course.getCreatedById()).isEqualTo(CREATOR_ID);
        assertThat(course.getUpdatedAt()).isEqualTo(updatedAt);
        assertThat(course.getUpdatedById()).isEqualTo(EDITOR_ID);
    }

    @Test
    void shouldRejectSeriesCountOutsideOneToFour() {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");

        assertThatThrownBy(() -> Course.create("TIN", "Informática", 0, CREATOR_ID, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Course.create("TIN", "Informática", 5, CREATOR_ID, now))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
