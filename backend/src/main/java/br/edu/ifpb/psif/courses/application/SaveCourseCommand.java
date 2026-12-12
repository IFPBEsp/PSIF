package br.edu.ifpb.psif.courses.application;

/**
 * Dados para cadastrar ou editar um curso, já sem espaços nas pontas da sigla e do nome.
 *
 * @param code sigla do curso
 * @param name nome do curso
 * @param seriesCount número de séries do curso
 */
public record SaveCourseCommand(String code, String name, int seriesCount) {

    /**
     * Remove os espaços nas pontas da sigla e do nome.
     */
    public SaveCourseCommand {
        code = code == null ? null : code.trim();
        name = name == null ? null : name.trim();
    }
}
