package br.edu.ifpb.psif.students.web;

import br.edu.ifpb.psif.students.application.StudentProfile;
import br.edu.ifpb.psif.students.domain.StudentClass;
import br.edu.ifpb.psif.students.domain.StudentGuardian;
import br.edu.ifpb.psif.students.domain.StudentRecord;
import br.edu.ifpb.psif.users.domain.UserRole;

/**
 * Converte o perfil do aluno no formato de quem abre.
 */
final class StudentProfileResponseMapper {

    private StudentProfileResponseMapper() {
    }

    static StudentProfileResponse toResponse(StudentProfile profile, UserRole role) {
        return switch (role) {
            case PSYCHOPEDAGOGUE -> toPsychopedagogue(profile);
            case TEACHER -> new TeacherProfileResponse(TeacherProfileResponse.VIEW, toHeader(profile));
            case STUDENT -> toStudent(profile);
            case GUARDIAN -> toGuardian(profile);
        };
    }

    private static PsychopedagogueProfileResponse toPsychopedagogue(StudentProfile profile) {
        return new PsychopedagogueProfileResponse(
                PsychopedagogueProfileResponse.VIEW,
                toHeader(profile),
                profile.age(),
                toPersonalData(profile.studentRecord()),
                profile.guardians().stream().map(StudentProfileResponseMapper::toContact).toList(),
                profile.classHistory().stream()
                        .map(period -> new ClassPeriodResponse(
                                toClass(period.schoolClass()), period.startedAt(), period.endedAt()))
                        .toList(),
                profile.guardianHistory().stream()
                        .map(period -> new GuardianPeriodResponse(
                                toContact(period.guardian()), period.linkedAt(), period.unlinkedAt()))
                        .toList());
    }

    private static StudentOwnProfileResponse toStudent(StudentProfile profile) {
        return new StudentOwnProfileResponse(
                StudentOwnProfileResponse.VIEW,
                toHeader(profile),
                profile.age(),
                toPersonalData(profile.studentRecord()),
                profile.guardians().stream()
                        .map(guardian -> new GuardianPhoneResponse(
                                guardian.name(), guardian.relationship(), guardian.phone()))
                        .toList());
    }

    private static GuardianProfileResponse toGuardian(StudentProfile profile) {
        StudentRecord studentRecord = profile.studentRecord();

        return new GuardianProfileResponse(
                GuardianProfileResponse.VIEW,
                toHeader(profile),
                profile.age(),
                new GuardianPersonalDataResponse(
                        studentRecord.birthDate(),
                        studentRecord.phone(),
                        studentRecord.address(),
                        studentRecord.city(),
                        studentRecord.personalEmail()),
                profile.guardians().stream()
                        .map(guardian -> new GuardianNameResponse(guardian.name(), guardian.relationship()))
                        .toList());
    }

    private static StudentHeaderResponse toHeader(StudentProfile profile) {
        return new StudentHeaderResponse(
                profile.studentRecord().id(),
                profile.studentRecord().name(),
                profile.photoFileId(),
                profile.schoolClass() == null ? null : toClass(profile.schoolClass()),
                profile.difficulties().stream()
                        .map(difficulty -> new StudentDifficultyResponse(
                                difficulty.id(), difficulty.name(), difficulty.description()))
                        .toList(),
                profile.studentRecord().status());
    }

    private static StudentPersonalDataResponse toPersonalData(StudentRecord studentRecord) {
        return new StudentPersonalDataResponse(
                studentRecord.birthDate(),
                studentRecord.phone(),
                studentRecord.address(),
                studentRecord.city(),
                studentRecord.personalEmail(),
                studentRecord.academicEmail());
    }

    private static StudentClassResponse toClass(StudentClass schoolClass) {
        return new StudentClassResponse(
                schoolClass.courseCode(), schoolClass.courseName(), schoolClass.grade(), schoolClass.schoolYear());
    }

    private static GuardianContactResponse toContact(StudentGuardian guardian) {
        return new GuardianContactResponse(
                guardian.id(), guardian.name(), guardian.relationship(), guardian.phone(), guardian.email());
    }
}
