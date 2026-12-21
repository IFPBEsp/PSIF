import type { ActionResult } from "@/shared/lib/api/action-result";
import type { ApiError } from "@/shared/lib/api/api-error";

type RecordPrintEvents = {
  onRegistered: (printedAt: string) => void;
  onRejected: (error: ApiError) => void;
  onException: (error: unknown) => void;
};

export async function requestRecordPrint(
  register: () => Promise<ActionResult<{ printedAt: string }>>,
  events: RecordPrintEvents,
): Promise<void> {
  try {
    const result = await register();

    if (result.ok) {
      events.onRegistered(result.data.printedAt);
    } else {
      events.onRejected(result.error);
    }
  } catch (error) {
    events.onException(error);
  }
}
