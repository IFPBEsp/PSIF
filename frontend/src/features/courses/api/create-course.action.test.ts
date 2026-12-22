import { beforeEach, describe, expect, it, vi } from "vitest";

import type { ApiError } from "@/shared/lib/api/api-error";

import { sendCourseCommand } from "./course-command";
import { createCourseAction } from "./create-course.action";

vi.mock("./course-command", () => ({ sendCourseCommand: vi.fn() }));

const course = { id: "10000000-0000-0000-0000-000000000001", code: "TIN" };

beforeEach(() => vi.resetAllMocks());

describe("createCourseAction", () => {
  it("posts the trimmed course and returns it", async () => {
    vi.mocked(sendCourseCommand).mockResolvedValue(course);

    await expect(
      createCourseAction({ code: " TIN ", name: "Informática", seriesCount: 4 }),
    ).resolves.toEqual({ ok: true, data: course });
    expect(sendCourseCommand).toHaveBeenCalledWith("/courses", {
      method: "POST",
      body: JSON.stringify({ code: "TIN", name: "Informática", seriesCount: 4 }),
    });
  });

  it("refuses invalid input without calling the backend", async () => {
    const result = await createCourseAction({ code: "", name: "Informática", seriesCount: 9 });

    expect(result.ok).toBe(false);
    expect(!result.ok && result.error).toMatchObject({
      status: 400,
      fields: {
        code: "Preencha o campo Sigla para salvar o curso.",
        seriesCount: "O número de séries deve ser de 1 a 4. Corrija e salve de novo.",
      },
    });
    expect(sendCourseCommand).not.toHaveBeenCalled();
  });

  it("returns the backend error with its field", async () => {
    const conflict: ApiError = {
      type: "about:blank",
      title: "Conflito",
      status: 409,
      detail: "Já existe um curso com esta sigla. Use outra sigla e salve de novo.",
      fields: { code: "Já existe um curso com esta sigla. Use outra sigla e salve de novo." },
    };
    vi.mocked(sendCourseCommand).mockRejectedValue(conflict);

    await expect(
      createCourseAction({ code: "tin", name: "Informática", seriesCount: 4 }),
    ).resolves.toEqual({ ok: false, error: conflict });
  });
});
