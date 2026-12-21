package br.edu.ifpb.psif.students.web;

import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Perfil do aluno no formato de quem abre. Cada formato só tem os campos que aquele perfil pode ver.
 */
@Schema(
        description = "Perfil do aluno no formato de quem abre, indicado por view",
        oneOf = {
            PsychopedagogueProfileResponse.class,
            TeacherProfileResponse.class,
            StudentOwnProfileResponse.class,
            GuardianProfileResponse.class
        },
        discriminatorProperty = "view",
        discriminatorMapping = {
            @DiscriminatorMapping(
                    value = PsychopedagogueProfileResponse.VIEW, schema = PsychopedagogueProfileResponse.class),
            @DiscriminatorMapping(value = TeacherProfileResponse.VIEW, schema = TeacherProfileResponse.class),
            @DiscriminatorMapping(value = StudentOwnProfileResponse.VIEW, schema = StudentOwnProfileResponse.class),
            @DiscriminatorMapping(value = GuardianProfileResponse.VIEW, schema = GuardianProfileResponse.class)
        })
public sealed interface StudentProfileResponse
        permits PsychopedagogueProfileResponse, TeacherProfileResponse, StudentOwnProfileResponse,
        GuardianProfileResponse {

    /**
     * Informa o formato da resposta.
     *
     * @return o perfil de quem abre
     */
    String view();
}
