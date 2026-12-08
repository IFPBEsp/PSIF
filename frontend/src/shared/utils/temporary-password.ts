export const TEMPORARY_PASSWORD_MIN_LENGTH = 8;

const GENERATED_LENGTH = 10;
const LETTERS = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ";
const DIGITS = "23456789";
const ALPHABET = LETTERS + DIGITS;
const UINT32_RANGE = 2 ** 32;

export function isValidTemporaryPassword(value: string): boolean {
  return value.length >= TEMPORARY_PASSWORD_MIN_LENGTH && /\p{L}/u.test(value) && /\d/.test(value);
}

export function generateTemporaryPassword(length = GENERATED_LENGTH): string {
  const size = Math.max(length, TEMPORARY_PASSWORD_MIN_LENGTH);
  const characters = [pick(LETTERS), pick(DIGITS)];

  while (characters.length < size) {
    characters.push(pick(ALPHABET));
  }

  return shuffle(characters).join("");
}

function pick(source: string): string {
  return source[randomIndex(source.length)];
}

function shuffle(items: string[]): string[] {
  const result = [...items];

  for (let index = result.length - 1; index > 0; index -= 1) {
    const swap = randomIndex(index + 1);
    [result[index], result[swap]] = [result[swap], result[index]];
  }

  return result;
}

function randomIndex(max: number): number {
  const limit = Math.floor(UINT32_RANGE / max) * max;
  const buffer = new Uint32Array(1);

  do {
    crypto.getRandomValues(buffer);
  } while (buffer[0] >= limit);

  return buffer[0] % max;
}
