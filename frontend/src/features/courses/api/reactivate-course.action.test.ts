import { beforeEach, describe, expect, it, vi } from "vitest";

import { sendCourseCommand } from "./course-command";
import { reactivateCourseAction } from "./reactivate-course.action";

vi.mock("./course-command", async (importOriginal) => ({
  ...(await importOriginal<typeof import("./course-command")>()),
  sendCourseCommand: vi.fn(),
}));

const id = "10000000-0000-0000-0000-000000000001";

beforeEach(() => vi.resetAllMocks());

describe("reactivateCourseAction", () => {
  it("posts to the reactivate route", async () => {
    vi.mocked(sendCourseCommand).mockResolvedValue({ id, status: "ACTIVE" });

    await expect(reactivateCourseAction(id)).resolves.toMatchObject({ ok: true });
    expect(sendCourseCommand).toHaveBeenCalledWith(`/courses/${id}/reactivate`, { method: "POST" });
  });

  it("answers not found for an invalid id", async () => {
    const result = await reactivateCourseAction(undefined);

    expect(!result.ok && result.error.status).toBe(404);
    expect(sendCourseCommand).not.toHaveBeenCalled();
  });
});
