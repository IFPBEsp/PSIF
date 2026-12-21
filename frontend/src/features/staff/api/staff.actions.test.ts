import { cookies } from "next/headers";
import { beforeEach, describe, expect, it, vi } from "vitest";

import type { ApiError } from "@/shared/lib/api/api-error";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import {
  createStaffMemberAction,
  inactivateStaffMemberAction,
  reactivateStaffMemberAction,
  resetStaffPasswordAction,
  updateStaffMemberAction,
} from "./staff.actions";

vi.mock("next/headers", () => ({ cookies: vi.fn() }));
vi.mock("@/shared/lib/api/authenticated-fetch", () => ({ authenticatedFetch: vi.fn() }));

const setCookie = vi.fn();
const id = "10000000-0000-0000-0000-000000000002";
const sessionTokens = { accessToken: "access", refreshToken: "refresh" };

function respondWith(data: unknown) {
  vi.mocked(authenticatedFetch).mockResolvedValue({ data });
}

function refuseWith(error: ApiError) {
  vi.mocked(authenticatedFetch).mockRejectedValue(error);
}

beforeEach(() => {
  vi.resetAllMocks();
  vi.mocked(cookies).mockResolvedValue({
    get: (name: string) =>
      ({ psif_access_token: { value: "access" }, psif_refresh_token: { value: "refresh" } })[name],
    set: setCookie,
  } as never);
});

describe("createStaffMemberAction", () => {
  const values = {
    name: " Carla Mendes ",
    jobTitle: "Assistente estudantil",
    email: "Carla@IFPB.edu.br",
    password: "provisoria1",
  };

  it("posts the normalized person with both tokens, without cache, and returns the password only in the result", async () => {
    const created = { member: { id, name: "Carla Mendes" }, provisionalPassword: "provisoria1" };
    respondWith(created);

    await expect(createStaffMemberAction(values)).resolves.toEqual({ ok: true, data: created });
    expect(authenticatedFetch).toHaveBeenCalledWith("/staff", {
      ...sessionTokens,
      method: "POST",
      body: JSON.stringify({
        name: "Carla Mendes",
        jobTitle: "Assistente estudantil",
        email: "carla@ifpb.edu.br",
        password: "provisoria1",
      }),
      cache: "no-store",
    });
  });

  it("saves renewed tokens in the session cookies", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({
      data: {},
      tokens: { accessToken: "new-access", refreshToken: "new-refresh" },
    });

    await createStaffMemberAction(values);

    expect(setCookie).toHaveBeenCalledWith("psif_access_token", "new-access", expect.any(Object));
    expect(setCookie).toHaveBeenCalledWith("psif_refresh_token", "new-refresh", expect.any(Object));
  });

  it("refuses invalid input without calling the backend", async () => {
    const result = await createStaffMemberAction({
      ...values,
      email: "carla@gmail.com",
      password: "abc",
    });

    expect(!result.ok && result.error).toMatchObject({
      status: 400,
      fields: {
        email: "Use um e-mail institucional com o domínio @ifpb.edu.br.",
        password:
          "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo.",
      },
    });
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("returns the backend conflict on the e-mail field", async () => {
    const conflict: ApiError = {
      type: "about:blank",
      title: "Conflito",
      status: 409,
      detail: "Já existe uma conta com este e-mail. Use outro e-mail e salve de novo.",
      fields: { email: "Já existe uma conta com este e-mail. Use outro e-mail e salve de novo." },
    };
    refuseWith(conflict);

    await expect(createStaffMemberAction(values)).resolves.toEqual({ ok: false, error: conflict });
  });
});

describe("updateStaffMemberAction", () => {
  const values = { name: "Carla Mendes", jobTitle: "Psicopedagoga", email: "carla@ifpb.edu.br" };

  it("puts the person by id without password", async () => {
    respondWith({ id });

    await expect(updateStaffMemberAction(id, { ...values, password: "nao-vai1" })).resolves.toEqual(
      { ok: true, data: { id } },
    );
    expect(authenticatedFetch).toHaveBeenCalledWith(`/staff/${id}`, {
      ...sessionTokens,
      method: "PUT",
      body: JSON.stringify(values),
      cache: "no-store",
    });
  });

  it("answers not found for an invalid id", async () => {
    const result = await updateStaffMemberAction("../courses", values);

    expect(!result.ok && result.error.status).toBe(404);
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });
});

describe("inactivate and reactivate", () => {
  it("post to the status routes", async () => {
    respondWith({ id });

    await expect(inactivateStaffMemberAction(id)).resolves.toMatchObject({ ok: true });
    await expect(reactivateStaffMemberAction(id)).resolves.toMatchObject({ ok: true });
    expect(authenticatedFetch).toHaveBeenCalledWith(`/staff/${id}/inactivate`, {
      ...sessionTokens,
      method: "POST",
      cache: "no-store",
    });
    expect(authenticatedFetch).toHaveBeenCalledWith(`/staff/${id}/reactivate`, {
      ...sessionTokens,
      method: "POST",
      cache: "no-store",
    });
  });

  it("returns the reason when the backend refuses", async () => {
    const refusal: ApiError = {
      type: "about:blank",
      title: "Regra de negócio violada",
      status: 422,
      detail: "Você não pode inativar a própria conta. Peça a outra pessoa da equipe.",
    };
    refuseWith(refusal);

    await expect(inactivateStaffMemberAction(id)).resolves.toEqual({ ok: false, error: refusal });
  });

  it("answer not found for an invalid id", async () => {
    expect((await inactivateStaffMemberAction("x")).ok).toBe(false);
    expect((await reactivateStaffMemberAction(undefined)).ok).toBe(false);
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });
});

describe("resetStaffPasswordAction", () => {
  it("posts without body so the backend generates the password, and returns it", async () => {
    respondWith({ provisionalPassword: "gerada123" });

    await expect(resetStaffPasswordAction(id)).resolves.toEqual({
      ok: true,
      data: { provisionalPassword: "gerada123" },
    });
    expect(authenticatedFetch).toHaveBeenCalledWith(`/users/${id}/password-reset`, {
      ...sessionTokens,
      method: "POST",
      cache: "no-store",
    });
  });

  it("returns the backend refusal for the own account", async () => {
    const refusal: ApiError = {
      type: "about:blank",
      title: "Regra de negócio violada",
      status: 422,
      detail: "A troca da própria senha deve ser feita em Minha conta, informando a senha atual.",
    };
    refuseWith(refusal);

    await expect(resetStaffPasswordAction(id)).resolves.toEqual({ ok: false, error: refusal });
  });

  it("fails instead of showing an empty password", async () => {
    respondWith({});

    expect((await resetStaffPasswordAction(id)).ok).toBe(false);
  });

  it("answers not found for an invalid id", async () => {
    const result = await resetStaffPasswordAction(null);

    expect(!result.ok && result.error.status).toBe(404);
  });
});
