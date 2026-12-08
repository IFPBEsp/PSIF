import { onlyDigits } from "./digits";

const TIME_ZONE = "America/Sao_Paulo";
const LOCALE = "pt-BR";
const DATE_DIGITS = 8;
const TIME_DIGITS = 4;
const ISO_DATE_PATTERN = /^(\d{4})-(\d{2})-(\d{2})$/;
const BR_DATE_PATTERN = /^(\d{2})\/(\d{2})\/(\d{4})$/;
const TIME_PATTERN = /^([01]\d|2[0-3]):([0-5]\d)$/;

const dateFormatter = new Intl.DateTimeFormat(LOCALE, {
  timeZone: TIME_ZONE,
  day: "2-digit",
  month: "2-digit",
  year: "numeric",
});

const timeFormatter = new Intl.DateTimeFormat(LOCALE, {
  timeZone: TIME_ZONE,
  hour: "2-digit",
  minute: "2-digit",
  hourCycle: "h23",
});

type DateInput = Date | string;

export function formatDate(value: DateInput): string {
  if (typeof value === "string" && ISO_DATE_PATTERN.test(value)) {
    return isoDateToBr(value);
  }

  return dateFormatter.format(toDate(value));
}

export function formatTime(value: DateInput): string {
  return timeFormatter.format(toDate(value));
}

export function formatDateTime(value: DateInput): string {
  return `${formatDate(value)} às ${formatTime(value)}`;
}

export function maskDate(raw: string): string {
  const digits = onlyDigits(raw).slice(0, DATE_DIGITS);

  return [digits.slice(0, 2), digits.slice(2, 4), digits.slice(4, 8)]
    .filter((part) => part.length > 0)
    .join("/");
}

export function maskTime(raw: string): string {
  const digits = onlyDigits(raw).slice(0, TIME_DIGITS);

  return digits.length > 2 ? `${digits.slice(0, 2)}:${digits.slice(2)}` : digits;
}

export function hasBrDateFormat(value: string): boolean {
  return BR_DATE_PATTERN.test(value);
}

export function brDateToIso(value: string): string | null {
  const match = BR_DATE_PATTERN.exec(value);

  if (!match) {
    return null;
  }

  const [, day, month, year] = match;
  const iso = `${year}-${month}-${day}`;

  return isValidIsoDate(iso) ? iso : null;
}

export function isoDateToBr(value: string): string {
  const match = ISO_DATE_PATTERN.exec(value);

  if (!match) {
    return value;
  }

  const [, year, month, day] = match;

  return `${day}/${month}/${year}`;
}

export function isValidTime(value: string): boolean {
  return TIME_PATTERN.test(value);
}

function isValidIsoDate(iso: string): boolean {
  const date = new Date(`${iso}T00:00:00Z`);

  return !Number.isNaN(date.getTime()) && date.toISOString().startsWith(iso);
}

function toDate(value: DateInput): Date {
  return value instanceof Date ? value : new Date(value);
}
