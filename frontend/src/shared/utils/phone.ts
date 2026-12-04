import { onlyDigits } from "./digits";

const MOBILE_DIGITS = 11;
const LANDLINE_DIGITS = 10;
const COUNTRY_CODE = "55";

function stripCountryCode(digits: string): string {
  return digits.length > MOBILE_DIGITS && digits.startsWith(COUNTRY_CODE)
    ? digits.slice(COUNTRY_CODE.length)
    : digits;
}

export function maskPhone(raw: string): string {
  const digits = stripCountryCode(onlyDigits(raw)).slice(0, MOBILE_DIGITS);

  if (digits.length === 0) {
    return "";
  }

  if (digits.length <= 2) {
    return `(${digits}`;
  }

  const area = digits.slice(0, 2);
  const number = digits.slice(2);
  const splitAt = digits.length === MOBILE_DIGITS ? 5 : 4;

  if (number.length <= splitAt) {
    return `(${area}) ${number}`;
  }

  return `(${area}) ${number.slice(0, splitAt)}-${number.slice(splitAt)}`;
}

export function unmaskPhone(value: string): string {
  return onlyDigits(value);
}

export function isValidPhone(value: string): boolean {
  const length = onlyDigits(value).length;

  return length === MOBILE_DIGITS || length === LANDLINE_DIGITS;
}
