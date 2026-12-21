type PrintTarget = Pick<EventTarget, "addEventListener" | "removeEventListener"> & {
  print: () => void;
};

type PrintDialogEvents = {
  onOpened: () => void;
  onError: (error: unknown) => void;
  onDismiss: () => void;
};

const INTERACTIONS = ["pointerdown", "keydown"] as const;

export function openPrintDialog(target: PrintTarget, events: PrintDialogEvents): () => void {
  function stopListening() {
    for (const type of INTERACTIONS) {
      target.removeEventListener(type, dismiss);
    }
  }

  function dismiss() {
    stopListening();
    events.onDismiss();
  }

  try {
    target.print();
  } catch (error) {
    events.onError(error);

    return stopListening;
  }

  for (const type of INTERACTIONS) {
    target.addEventListener(type, dismiss);
  }

  events.onOpened();

  return stopListening;
}
