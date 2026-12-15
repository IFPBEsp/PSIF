const MEGABYTE = 1024 * 1024;

export type FileKind = "PHOTO" | "ATTACHMENT";

export type FileRule = {
  contentTypes: readonly string[];
  extensions: readonly string[];
  maxBytes: number;
  maxCount: number;
  rejectionMessage: string;
  hint: string;
};

export const FILE_RULES = {
  PHOTO: {
    contentTypes: ["image/jpeg", "image/png"],
    extensions: [".jpg", ".jpeg", ".png"],
    maxBytes: 5 * MEGABYTE,
    maxCount: 1,
    rejectionMessage: "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.",
    hint: "JPG ou PNG, até 5 MB.",
  },
  ATTACHMENT: {
    contentTypes: ["application/pdf", "image/jpeg", "image/png"],
    extensions: [".pdf", ".jpg", ".jpeg", ".png"],
    maxBytes: 10 * MEGABYTE,
    maxCount: 5,
    rejectionMessage: "O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB.",
    hint: "PDF, JPG ou PNG, até 10 MB cada. Até 5 anexos.",
  },
} as const satisfies Record<FileKind, FileRule>;

export const DEFAULT_LIMIT_MESSAGE =
  "Cada registro aceita até 5 anexos. Remova um anexo para enviar outro.";

export const MAX_UPLOAD_BYTES = 11 * MEGABYTE;

export const UPLOAD_TOO_LARGE_MESSAGE =
  "O arquivo passa do tamanho máximo aceito. Escolha um arquivo menor.";
