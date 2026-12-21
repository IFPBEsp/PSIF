const DEFAULT_TIMEOUT_MS = 3000;

type PrintableImage = EventTarget & { readonly complete: boolean };

export async function waitForImages(
  images: Iterable<PrintableImage>,
  timeoutMs: number = DEFAULT_TIMEOUT_MS,
): Promise<boolean> {
  const pending = Array.from(images).filter((image) => !image.complete);

  if (pending.length === 0) {
    return true;
  }

  let timer: ReturnType<typeof setTimeout> | undefined;
  const timeLimit = new Promise<boolean>((resolve) => {
    timer = setTimeout(() => resolve(false), timeoutMs);
  });

  const everyImage = Promise.all(pending.map(settled)).then(() => true);
  const finished = await Promise.race([everyImage, timeLimit]);
  clearTimeout(timer);

  return finished;
}

function settled(image: PrintableImage): Promise<void> {
  return new Promise((resolve) => {
    image.addEventListener("load", () => resolve(), { once: true });
    image.addEventListener("error", () => resolve(), { once: true });
  });
}
