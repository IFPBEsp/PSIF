package br.edu.ifpb.psif.students.web;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Impressão da ficha registrada.
 *
 * @param printedAt instante registrado, em UTC
 */
@Schema(description = "Impressão da ficha registrada")
public record StudentRecordPrintResponse(
        @Schema(description = "Instante registrado, em UTC", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant printedAt) {
}
