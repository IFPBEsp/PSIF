import { z } from "zod";

import { brDateToIso, hasBrDateFormat, isoDateToBr, isValidTime } from "@/shared/utils/date";
import { isValidPhone, unmaskPhone } from "@/shared/utils/phone";
import { isValidTemporaryPassword } from "@/shared/utils/temporary-password";

const DATE_FORMAT_MESSAGE = "Informe a data no formato dd/mm/aaaa.";
const NONEXISTENT_DATE_MESSAGE = "Esta data não existe. Confira o dia e o mês.";
const PHONE_FORMAT_MESSAGE =
  "Informe o telefone com DDD, no formato (00) 00000-0000 ou (00) 0000-0000.";

export const brDateSchema = z
  .string()
  .trim()
  .overwrite(isoDateToBr)
  .refine(hasBrDateFormat, { message: DATE_FORMAT_MESSAGE, abort: true })
  .refine((value) => brDateToIso(value) !== null, NONEXISTENT_DATE_MESSAGE)
  .transform((value) => brDateToIso(value) as string);

export const timeSchema = z
  .string()
  .trim()
  .refine(isValidTime, "Informe o horário no formato hh:mm, de 00:00 a 23:59.");

export const phoneSchema = z
  .string()
  .trim()
  .refine(isValidPhone, PHONE_FORMAT_MESSAGE)
  .transform(unmaskPhone);

export const optionalPhoneSchema = z
  .string()
  .trim()
  .refine((value) => value === "" || isValidPhone(value), PHONE_FORMAT_MESSAGE)
  .transform((value) => (value === "" ? null : unmaskPhone(value)));

export const temporaryPasswordSchema = z
  .string()
  .refine(
    isValidTemporaryPassword,
    "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo.",
  );
