import { z } from "zod";

import { brDateToIso, isValidTime } from "@/shared/utils/date";
import { isValidPhone, unmaskPhone } from "@/shared/utils/phone";
import { isValidTemporaryPassword } from "@/shared/utils/temporary-password";

export const brDateSchema = z
  .string()
  .trim()
  .refine((value) => brDateToIso(value) !== null, "Informe a data no formato dd/mm/aaaa.")
  .transform((value) => brDateToIso(value) as string);

export const timeSchema = z
  .string()
  .trim()
  .refine(isValidTime, "Informe o horário no formato hh:mm, de 00:00 a 23:59.");

export const phoneSchema = z
  .string()
  .trim()
  .refine(isValidPhone, "Informe o telefone no formato (00) 00000-0000.")
  .transform(unmaskPhone);

export const optionalPhoneSchema = z
  .string()
  .trim()
  .refine(
    (value) => value === "" || isValidPhone(value),
    "Informe o telefone no formato (00) 00000-0000.",
  )
  .transform((value) => (value === "" ? null : unmaskPhone(value)));

export const temporaryPasswordSchema = z
  .string()
  .refine(
    isValidTemporaryPassword,
    "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo.",
  );
