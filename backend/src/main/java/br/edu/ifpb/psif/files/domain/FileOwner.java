package br.edu.ifpb.psif.files.domain;

import java.util.UUID;

/**
 * Registro dono de um arquivo, identificado pelo tipo de dono e pelo id do registro.
 *
 * @param type tipo do dono, como {@code STUDENT_PHOTO}
 * @param id id do registro dono
 */
public record FileOwner(String type, UUID id) {
}
