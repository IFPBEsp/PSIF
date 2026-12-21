package br.edu.ifpb.psif.printing.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Impressão de um documento preenchido com os dados de um aluno.
 */
@Entity
@Table(name = "document_prints")
public class DocumentPrint {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 40)
    private PrintedDocumentType documentType;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "printed_by", nullable = false)
    private UUID printedBy;

    @Column(name = "printed_at", nullable = false)
    private Instant printedAt;

    /**
     * Construtor exigido pelo JPA.
     */
    protected DocumentPrint() {
    }

    /**
     * Cria o registro de uma impressão.
     *
     * @param documentType documento impresso
     * @param studentId aluno do documento
     * @param printedBy conta que imprimiu
     * @param printedAt instante da impressão
     */
    public DocumentPrint(PrintedDocumentType documentType, UUID studentId, UUID printedBy, Instant printedAt) {
        this.documentType = documentType;
        this.studentId = studentId;
        this.printedBy = printedBy;
        this.printedAt = printedAt;
    }
}
