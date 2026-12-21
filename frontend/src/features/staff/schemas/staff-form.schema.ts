import { z } from "zod";

import {
  EMAIL_OUTSIDE_DOMAIN_MESSAGE,
  EMAIL_TOO_LONG_MESSAGE,
  JOB_TITLE_TOO_LONG_MESSAGE,
  NAME_TOO_LONG_MESSAGE,
  STAFF_FIELD_LABELS,
  requiredFieldMessage,
} from "@/features/staff/constants/staff-messages";
import { temporaryPasswordSchema } from "@/shared/schemas/field-schemas";

export const NAME_MAX_LENGTH = 150;
const JOB_TITLE_MAX_LENGTH = 100;
export const EMAIL_MAX_LENGTH = 254;

const INSTITUTIONAL_DOMAIN = "@ifpb.edu.br";

function requiredText(label: string, maxLength: number, tooLongMessage: string) {
  return z
    .string(requiredFieldMessage(label))
    .trim()
    .min(1, { message: requiredFieldMessage(label), abort: true })
    .max(maxLength, tooLongMessage);
}

/** Mesma forma da `EmailDomainPolicy` do backend: um @, domínio com ponto e final @ifpb.edu.br. */
function isInstitutionalEmail(email: string): boolean {
  const normalized = email.toLowerCase();
  const at = normalized.indexOf("@");

  return (
    at > 0 &&
    at === normalized.lastIndexOf("@") &&
    normalized.endsWith(INSTITUTIONAL_DOMAIN) &&
    normalized.length > INSTITUTIONAL_DOMAIN.length
  );
}

const nameSchema = requiredText(STAFF_FIELD_LABELS.name, NAME_MAX_LENGTH, NAME_TOO_LONG_MESSAGE);

const jobTitleSchema = requiredText(
  STAFF_FIELD_LABELS.jobTitle,
  JOB_TITLE_MAX_LENGTH,
  JOB_TITLE_TOO_LONG_MESSAGE,
);

const emailSchema = requiredText(STAFF_FIELD_LABELS.email, EMAIL_MAX_LENGTH, EMAIL_TOO_LONG_MESSAGE)
  .toLowerCase()
  .refine(isInstitutionalEmail, EMAIL_OUTSIDE_DOMAIN_MESSAGE);

/** RG-03 pela regra do kit; o backend continua sendo a palavra final e devolve o erro no campo. */
const passwordSchema = z
  .string(requiredFieldMessage(STAFF_FIELD_LABELS.password))
  .min(1, { message: requiredFieldMessage(STAFF_FIELD_LABELS.password), abort: true })
  .pipe(temporaryPasswordSchema);

export const createStaffMemberSchema = z.object({
  name: nameSchema,
  jobTitle: jobTitleSchema,
  email: emailSchema,
  password: passwordSchema,
});

export const updateStaffMemberSchema = z.object({
  name: nameSchema,
  jobTitle: jobTitleSchema,
  email: emailSchema,
});

/**
 * Schema do formulário na edição: mesmos campos do cadastro, mas a senha não é validada e não é
 * enviada (a edição não muda a senha).
 */
export const editStaffMemberFormSchema = updateStaffMemberSchema.extend({ password: z.string() });

export type CreateStaffMemberValues = z.input<typeof createStaffMemberSchema>;

export type CreateStaffMemberOutput = z.output<typeof createStaffMemberSchema>;

export const emptyStaffMemberValues: CreateStaffMemberValues = {
  name: "",
  jobTitle: "",
  email: "",
  password: "",
};
