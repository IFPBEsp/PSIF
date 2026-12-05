package br.edu.ifpb.psif.users.domain;

/**
 * Permissões de acesso do catálogo de autorização.
 * <p>
 * Os identificadores derivam da matriz de permissões da seção 10 do índice de PRDs e formam
 * um contrato estável entre backend e frontend. A inclusão de uma permissão exige atualização
 * explícita de {@link RolePermissions} e do teste da matriz.
 */
public enum Permission {
    STUDENTS_VIEW,
    STUDENTS_MANAGE,
    STUDENTS_PROFILE_VIEW,
    STUDENTS_HEALTH_VIEW,
    STUDENTS_FOLLOW_UPS_VIEW,
    STUDENTS_CHARACTERISTICS_VIEW,
    STUDENTS_WEEKLY_PLAN_VIEW,
    SCHEDULE_VIEW,
    EVENTS_MANAGE,
    EVENTS_PARTICIPATE,
    APPOINTMENT_REQUESTS_REVIEW,
    APPOINTMENT_REQUESTS_CREATE,
    ADAPTED_ACTIVITIES_VIEW,
    ADAPTED_ACTIVITIES_MANAGE,
    TEACHER_NOTES_VIEW,
    TEACHER_NOTES_CREATE,
    INFORMATION_RECEIVE,
    INFORMATION_SEND,
    CLASSES_VIEW,
    CLASSES_MANAGE,
    COURSES_MANAGE,
    TEACHERS_MANAGE,
    DIFFICULTIES_MANAGE,
    TEAM_MANAGE,
    FORMS_MANAGE,
    LIBRARY_SEARCH,
    CREDENTIALS_RESET
}
