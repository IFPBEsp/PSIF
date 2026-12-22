package br.edu.ifpb.psif.difficulties.application;

import br.edu.ifpb.psif.difficulties.domain.DifficultyType;

/**
 * Dados validados para cadastrar ou editar uma dificuldade.
 *
 * @param name nome da dificuldade sem espaços nas pontas
 * @param type tipo da dificuldade
 * @param description descrição curta ("O que é") sem espaços nas pontas
 * @param characteristics características opcionais
 * @param moreInfo informações complementares opcionais
 */
public record SaveDifficultyCommand(
        String name,
        DifficultyType type,
        String description,
        String characteristics,
        String moreInfo) {
}
