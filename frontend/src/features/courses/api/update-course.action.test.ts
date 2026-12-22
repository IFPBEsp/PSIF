import { beforeEach, describe, expect, it, vi } from "vitest";

import type { ApiError } from "@/shared/lib/api/api-error";

import { sendCourseCommand } from "./course-command";
import { updateCourseAction } from "./update-course.action";

vi.mock("./course-command", async (importOriginal) => ({
  ...(await importOriginal<typeof import("./course-command")>()),
  sendCourseCommand: vi.fn(),
}));

const id = "10000000-0000-0000-0000-000000000001";
const values = { code: "TIN", name: "Informática", seriesCount: 2 };

beforeEach(() => vi.resetAllMocks());

describe("updateCourseAction", () => {
  it("puts the course by id", async () => {
    vi.mocked(sendCourseCommand).mockResolvedValue({ id });

    await expect(updateCourseAction(id, values)).resolves.toEqual({ ok: true, data: { id } });
    expect(sendCourseCommand).toHaveBeenCalledWith(`/courses/${id}`, {
      method: "PUT",
      body: JSON.stringify(values),
    });
  });

  it("answers not found for an invalid id", async () => {
    const result = await updateCourseAction("../users", values);

    expect(!result.ok && result.error.status).toBe(404);
    expect(sendCourseCommand).not.toHaveBeenCalled();
  });

  it("returns the series rule error on its field", async () => {
    const rule: ApiError = {
      type: "about:blank",
      title: "Regra de negócio",
      status: 422,
      detail:
        "Este curso tem turma ativa na 3ª série. Informe pelo menos 3 séries ou inative a turma antes.",
      fields: {
        seriesCount:
          "Este curso tem turma ativa na 3ª série. Informe pelo menos 3 séries ou inative a turma antes.",
      },
    };
    vi.mocked(sendCourseCommand).mockRejectedValue(rule);

    await expect(updateCourseAction(id, values)).resolves.toEqual({ ok: false, error: rule });
  });
});
