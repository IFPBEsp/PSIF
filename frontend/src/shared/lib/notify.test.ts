import { toast } from "sonner";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { notify } from "./notify";

vi.mock("sonner", () => ({ toast: { success: vi.fn(), error: vi.fn() } }));

beforeEach(() => vi.resetAllMocks());

describe("notify", () => {
  it("shows success with the default duration", () => {
    notify.success("Curso cadastrado.");

    expect(toast.success).toHaveBeenCalledWith("Curso cadastrado.");
  });

  it("keeps errors until closed", () => {
    notify.error("Não foi possível salvar. Tente de novo.");

    expect(toast.error).toHaveBeenCalledWith("Não foi possível salvar. Tente de novo.", {
      duration: Infinity,
      closeButton: true,
    });
  });
});
