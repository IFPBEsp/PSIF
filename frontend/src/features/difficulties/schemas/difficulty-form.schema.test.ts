import { describe, expect, it } from "vitest";

import {
  DIFFICULTY_MAX_LENGTH_MESSAGES,
  DIFFICULTY_REQUIRED_MESSAGES,
} from "@/features/difficulties/constants/difficulty-messages";

import {
  difficultyFormSchema,
  difficultyRequestSchema,
  toDifficultyRequestPayload,
} from "./difficulty-form.schema";

describe("difficultyFormSchema", () => {
  it("accepts valid values and leaves optional fields empty", () => {
    const parsed = difficultyFormSchema.parse({
      name: "  Dislexia  ",
      type: "LEARNING_DIFFICULTY",
      description: "  Dificuldade persistente na leitura e escrita.  ",
      characteristics: "   ",
      moreInfo: "",
    });

    expect(toDifficultyRequestPayload(parsed)).toEqual({
      name: "Dislexia",
      type: "LEARNING_DIFFICULTY",
      description: "Dificuldade persistente na leitura e escrita.",
      characteristics: null,
      moreInfo: null,
    });
  });

  it("rejects blank required fields with PRD messages", () => {
    const result = difficultyFormSchema.safeParse({
      name: "   ",
      type: "",
      description: "   ",
      characteristics: "",
      moreInfo: "",
    });

    expect(result.success).toBe(false);
    if (result.success) {
      return;
    }

    const byField = Object.fromEntries(result.error.issues.map((issue) => [issue.path[0], issue.message]));
    expect(byField).toEqual({
      name: DIFFICULTY_REQUIRED_MESSAGES.name,
      type: DIFFICULTY_REQUIRED_MESSAGES.type,
      description: DIFFICULTY_REQUIRED_MESSAGES.description,
    });
  });

  it("rejects name over 150 chars and description over 300 chars", () => {
    const result = difficultyFormSchema.safeParse({
      name: "A".repeat(151),
      type: "DISORDER",
      description: "B".repeat(301),
      characteristics: "",
      moreInfo: "",
    });

    expect(result.success).toBe(false);
    if (result.success) {
      return;
    }

    const byField = Object.fromEntries(result.error.issues.map((issue) => [issue.path[0], issue.message]));
    expect(byField).toEqual({
      name: DIFFICULTY_MAX_LENGTH_MESSAGES.name,
      description: DIFFICULTY_MAX_LENGTH_MESSAGES.description,
    });
  });
});

describe("difficultyRequestSchema", () => {
  it("transforms blank optional strings to null and rejects invalid type", () => {
    const valid = difficultyRequestSchema.parse({
      name: "TDAH",
      type: "DISORDER",
      description: "Transtorno do neurodesenvolvimento.",
      characteristics: "   ",
      moreInfo: null,
    });

    expect(valid).toEqual({
      name: "TDAH",
      type: "DISORDER",
      description: "Transtorno do neurodesenvolvimento.",
      characteristics: null,
      moreInfo: null,
    });

    const invalid = difficultyRequestSchema.safeParse({
      name: "TDAH",
      type: "INVALID",
      description: "Descrição válida.",
    });

    expect(invalid.success).toBe(false);
  });
});
