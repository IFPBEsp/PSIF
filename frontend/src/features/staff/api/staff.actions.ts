"use server";

import { cookies } from "next/headers";

import { isStaffMemberId } from "@/features/staff/lib/staff-routes";
import {
  createStaffMemberSchema,
  updateStaffMemberSchema,
} from "@/features/staff/schemas/staff-form.schema";
import type { CreatedStaffMember, StaffMember } from "@/features/staff/types/staff.types";
import {
  getCreateStaffMemberUrl,
  getInactivateStaffMemberUrl,
  getReactivateStaffMemberUrl,
  getUpdateStaffMemberUrl,
} from "@/generated/api/equipe/equipe";
import type { PasswordResetResponse } from "@/generated/api/schemas";
import { getResetPasswordUrl } from "@/generated/api/usuarios/usuarios";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";
import type { ApiError } from "@/shared/lib/api/api-error";
import {
  authenticatedFetch,
  type AuthenticatedFetchOptions,
} from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens, sessionCookies } from "@/shared/lib/api/session-cookies";
import { invalidInputError } from "@/shared/lib/forms/invalid-input-error";

const STAFF_MEMBER_NOT_FOUND_ERROR: ApiError = {
  type: "about:blank",
  title: "Pessoa não encontrada",
  status: 404,
  detail: "Pessoa não encontrada.",
};

/** Chama o backend com os dois tokens da sessão, sem cache, e grava os tokens renovados. */
async function sendStaffCommand<T>(path: string, options: AuthenticatedFetchOptions): Promise<T> {
  const cookieStore = await cookies();
  const result = await authenticatedFetch<T>(path, {
    ...readSessionTokens(cookieStore),
    ...options,
    cache: "no-store",
  });

  if (result.tokens) {
    for (const cookie of sessionCookies(result.tokens)) {
      cookieStore.set(cookie.name, cookie.value, cookie.options);
    }
  }

  return result.data;
}

function requireStaffMemberId(id: unknown): string {
  if (!isStaffMemberId(id)) {
    throw STAFF_MEMBER_NOT_FOUND_ERROR;
  }

  return id;
}

/**
 * Cadastra a pessoa e devolve a senha provisória só no resultado desta ação, para a tela mostrar uma
 * única vez. Nada é guardado em cache nem revalidado com a senha.
 */
export async function createStaffMemberAction(
  input: unknown,
): Promise<ActionResult<CreatedStaffMember>> {
  return runAction(async () => {
    const parsed = createStaffMemberSchema.safeParse(input);

    if (!parsed.success) {
      throw invalidInputError(parsed.error);
    }

    return sendStaffCommand<CreatedStaffMember>(getCreateStaffMemberUrl(), {
      method: "POST",
      body: JSON.stringify(parsed.data),
    });
  });
}

/** Edita nome, cargo e e-mail. O schema descarta a senha, que não muda por aqui. */
export async function updateStaffMemberAction(
  id: unknown,
  input: unknown,
): Promise<ActionResult<StaffMember>> {
  return runAction(async () => {
    const memberId = requireStaffMemberId(id);
    const parsed = updateStaffMemberSchema.safeParse(input);

    if (!parsed.success) {
      throw invalidInputError(parsed.error);
    }

    return sendStaffCommand<StaffMember>(getUpdateStaffMemberUrl(memberId), {
      method: "PUT",
      body: JSON.stringify(parsed.data),
    });
  });
}

export async function inactivateStaffMemberAction(id: unknown): Promise<ActionResult<StaffMember>> {
  return runAction(async () =>
    sendStaffCommand<StaffMember>(getInactivateStaffMemberUrl(requireStaffMemberId(id)), {
      method: "POST",
    }),
  );
}

export async function reactivateStaffMemberAction(id: unknown): Promise<ActionResult<StaffMember>> {
  return runAction(async () =>
    sendStaffCommand<StaffMember>(getReactivateStaffMemberUrl(requireStaffMemberId(id)), {
      method: "POST",
    }),
  );
}

/**
 * Redefine a senha de outra pessoa pela rota da #44, sem corpo: o backend gera a senha provisória
 * (RG-03) e a recusa para a própria conta e para conta Inativa. A senha só sai no resultado.
 */
export async function resetStaffPasswordAction(
  id: unknown,
): Promise<ActionResult<{ provisionalPassword: string }>> {
  return runAction(async () => {
    const response = await sendStaffCommand<PasswordResetResponse>(
      getResetPasswordUrl(requireStaffMemberId(id)),
      { method: "POST" },
    );

    if (!response.provisionalPassword) {
      throw new Error("A redefinição não devolveu a senha provisória.");
    }

    return { provisionalPassword: response.provisionalPassword };
  });
}
