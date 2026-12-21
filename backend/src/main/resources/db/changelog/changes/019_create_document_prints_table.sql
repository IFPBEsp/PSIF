--liquibase formatted sql

--changeset allan:019-create-document-prints-table
CREATE TABLE document_prints (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    document_type varchar(40) NOT NULL,
    student_id uuid NOT NULL,
    printed_by uuid NOT NULL,
    printed_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_document_prints PRIMARY KEY (id),
    CONSTRAINT fk_document_prints_student_id FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_document_prints_printed_by FOREIGN KEY (printed_by) REFERENCES users (id),
    CONSTRAINT ck_document_prints_document_type CHECK (document_type ~ '^[A-Z][A-Z_]*$')
);
CREATE INDEX idx_document_prints_student_id ON document_prints (student_id);
COMMENT ON TABLE document_prints IS 'Impressoes de documentos preenchidos com os dados do sistema (RG-30)';
COMMENT ON COLUMN document_prints.document_type IS 'Documento impresso, por exemplo STUDENT_RECORD';
COMMENT ON COLUMN document_prints.printed_by IS 'Conta que escolheu imprimir';
COMMENT ON COLUMN document_prints.printed_at IS 'Instante em que a impressao foi pedida';
--rollback DROP TABLE document_prints;
