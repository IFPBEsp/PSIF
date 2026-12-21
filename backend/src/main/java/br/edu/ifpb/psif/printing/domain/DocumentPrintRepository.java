package br.edu.ifpb.psif.printing.domain;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às impressões registradas.
 */
public interface DocumentPrintRepository extends JpaRepository<DocumentPrint, UUID> {
}
