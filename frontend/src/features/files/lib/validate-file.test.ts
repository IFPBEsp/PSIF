import { describe, expect, it } from "vitest";

import { DEFAULT_LIMIT_MESSAGE, FILE_RULES } from "@/features/files/constants/file-rules";

import { acceptAttribute, validateFile } from "./validate-file";

const MEGABYTE = 1024 * 1024;
const PHOTO_MESSAGE = "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.";
const ATTACHMENT_MESSAGE = "O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB.";

function file(name: string, type: string, size: number) {
  return { name, type, size };
}

describe("validateFile", () => {
  it("uses the PRD messages", () => {
    expect(FILE_RULES.PHOTO.rejectionMessage).toBe(PHOTO_MESSAGE);
    expect(FILE_RULES.ATTACHMENT.rejectionMessage).toBe(ATTACHMENT_MESSAGE);
    expect(DEFAULT_LIMIT_MESSAGE).toBe(
      "Cada registro aceita até 5 anexos. Remova um anexo para enviar outro.",
    );
  });

  it("accepts JPG and PNG photos up to 5 MB", () => {
    expect(validateFile(file("foto.jpg", "image/jpeg", 5 * MEGABYTE), "PHOTO")).toBeNull();
    expect(validateFile(file("foto.PNG", "image/png", 1024), "PHOTO")).toBeNull();
  });

  it("rejects a PDF or a photo above 5 MB", () => {
    expect(validateFile(file("laudo.pdf", "application/pdf", 1024), "PHOTO")).toBe(PHOTO_MESSAGE);
    expect(validateFile(file("foto.png", "image/png", 5 * MEGABYTE + 1), "PHOTO")).toBe(
      PHOTO_MESSAGE,
    );
  });

  it("accepts PDF, JPG and PNG attachments up to 10 MB", () => {
    expect(
      validateFile(file("laudo.pdf", "application/pdf", 10 * MEGABYTE), "ATTACHMENT"),
    ).toBeNull();
    expect(validateFile(file("foto.jpeg", "image/jpeg", 1024), "ATTACHMENT")).toBeNull();
  });

  it("rejects other formats and attachments above 10 MB", () => {
    expect(
      validateFile(file("planilha.xlsx", "application/vnd.ms-excel", 1024), "ATTACHMENT"),
    ).toBe(ATTACHMENT_MESSAGE);
    expect(
      validateFile(file("laudo.pdf", "application/pdf", 10 * MEGABYTE + 1), "ATTACHMENT"),
    ).toBe(ATTACHMENT_MESSAGE);
  });

  it("rejects an empty file", () => {
    expect(validateFile(file("laudo.pdf", "application/pdf", 0), "ATTACHMENT")).toBe(
      ATTACHMENT_MESSAGE,
    );
  });

  it("rejects a declared type that does not match the extension", () => {
    expect(validateFile(file("foto.png", "image/gif", 1024), "PHOTO")).toBe(PHOTO_MESSAGE);
    expect(validateFile(file("foto.gif", "image/png", 1024), "PHOTO")).toBe(PHOTO_MESSAGE);
  });

  it("falls back to the extension when the browser gives no type", () => {
    expect(validateFile(file("laudo.pdf", "", 1024), "ATTACHMENT")).toBeNull();
    expect(validateFile(file("laudo", "", 1024), "ATTACHMENT")).toBe(ATTACHMENT_MESSAGE);
  });
});

describe("acceptAttribute", () => {
  it("lists the accepted types and extensions", () => {
    expect(acceptAttribute("PHOTO")).toBe("image/jpeg,image/png,.jpg,.jpeg,.png");
  });
});
