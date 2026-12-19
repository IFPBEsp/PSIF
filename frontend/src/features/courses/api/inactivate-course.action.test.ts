import { beforeEach, describe, expect, it, vi } from "vitest";

import type { ApiError } from "@/shared/lib/api/api-error";

import { sendCourseCommand } from "./course-command";
import { inactivateCourseAction } from "./inactivate-course.action";

vi.mock("./course-command", async (importOriginal) => ({
  ...(await importOriginal<typeof import("./course-command")>()),
  sendCourseCommand: vi.fn(),
}));

const id = "10000000-0000-0000-0000-000000000001";

beforeEach(() => vi.resetAllMocks());

describe("inactivateCourseAction", () => {
  it("posts to the inactivate route", async () => {
    vi.mocked(sendCourseCommand).mockResolvedValue({ id, status: "INACTIVE" });

    await expect(inactivateCourseAction(id)).resolves.toMatchObject({ ok: true });
    expect(sendCourseCommand).toHaveBeenCalledWith(`/courses/${id}/inactivate`, { method: "POST" });
  });

  it("returns the reason when the backend refuses", async () => {
    const refusal: ApiError = {
      type: "about:blank",
      title: "Regra de negócio",
      status: 422,
      detail: "Este curso tem turmas ativas. Inative as turmas antes de inativar o curso.",
    };
    vi.mocked(sendCourseCommand).mockRejectedValue(refusal);

    await expect(inactivateCourseAction(id)).resolves.toEqual({ ok: false, error: refusal });
  });

  it("answers not found for an invalid id", async () => {
    const result = await inactivateCourseAction("x");

    expect(!result.ok && result.error.status).toBe(404);
  });
});
