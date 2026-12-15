import { FILE_RULES, type FileKind } from "@/features/files/constants/file-rules";

export type CandidateFile = Pick<File, "name" | "type" | "size">;

export function validateFile(file: CandidateFile, kind: FileKind): string | null {
  const rule = FILE_RULES[kind];

  if (file.size <= 0 || file.size > rule.maxBytes || !hasAcceptedFormat(file, kind)) {
    return rule.rejectionMessage;
  }

  return null;
}

export function acceptAttribute(kind: FileKind): string {
  const rule = FILE_RULES[kind];

  return [...rule.contentTypes, ...rule.extensions].join(",");
}

function hasAcceptedFormat(file: CandidateFile, kind: FileKind): boolean {
  const rule = FILE_RULES[kind];
  const extension = extensionOf(file.name);
  const extensionAccepted = rule.extensions.some((accepted) => accepted === extension);

  if (file.type === "") {
    return extensionAccepted;
  }

  return extensionAccepted && rule.contentTypes.some((accepted) => accepted === file.type);
}

function extensionOf(name: string): string {
  const dot = name.lastIndexOf(".");

  return dot < 0 ? "" : name.slice(dot).toLowerCase();
}
