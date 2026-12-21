package br.edu.ifpb.psif.printing.application;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.printing.domain.DocumentPrint;
import br.edu.ifpb.psif.printing.domain.DocumentPrintRepository;
import br.edu.ifpb.psif.printing.domain.PrintedDocumentType;

/**
 * Registra as impressões de documentos preenchidos. Quem chama confere a permissão e a visibilidade.
 */
@Service
public class DocumentPrintService {

    private final DocumentPrintRepository prints;
    private final Clock clock;

    /**
     * Cria o serviço de registro de impressões.
     *
     * @param prints impressões registradas
     * @param clock relógio do sistema
     */
    public DocumentPrintService(DocumentPrintRepository prints, Clock clock) {
        this.prints = prints;
        this.clock = clock;
    }

    /**
     * Registra a impressão de um documento.
     *
     * @param type documento impresso
     * @param studentId aluno do documento
     * @param userId conta que imprimiu
     * @return o instante registrado
     */
    @Transactional
    public Instant register(PrintedDocumentType type, UUID studentId, UUID userId) {
        Instant printedAt = clock.instant();
        prints.save(new DocumentPrint(type, studentId, userId, printedAt));

        return printedAt;
    }
}
