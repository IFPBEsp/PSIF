"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import { useForm, useWatch } from "react-hook-form";

import { createDifficultyAction } from "@/features/difficulties/api/create-difficulty.action";
import { updateDifficultyAction } from "@/features/difficulties/api/update-difficulty.action";
import { DifficultyAuditInfo } from "@/features/difficulties/components/difficulty-audit-info";
import {
  BACK_LABEL,
  CANCEL_LABEL,
  DIFFICULTY_CREATED_MESSAGE,
  DIFFICULTY_FIELD_LABELS,
  DIFFICULTY_TYPE_LABELS,
  DIFFICULTY_UNSAVED_CHANGES_MESSAGE,
  DIFFICULTY_UPDATED_MESSAGE,
  EDIT_DIFFICULTY_TITLE,
  NEW_DIFFICULTY_TITLE,
  SAVE_LABEL,
} from "@/features/difficulties/constants/difficulty-messages";
import { DIFFICULTIES_PATH } from "@/features/difficulties/lib/difficulty-routes";
import {
  DIFFICULTY_DESCRIPTION_MAX_LENGTH,
  difficultyFormSchema,
  toDifficultyRequestPayload,
  type DifficultyFormParsedValues,
  type DifficultyFormValues,
} from "@/features/difficulties/schemas/difficulty-form.schema";
import { difficultyTypes, type Difficulty } from "@/features/difficulties/types/difficulty.types";
import { ActionErrorAlert } from "@/shared/components/form/action-error-alert";
import { FormSubmitButton } from "@/shared/components/form/form-submit-button";
import { Icon } from "@/shared/components/icon";
import { PageHeader } from "@/shared/components/layout/page-header";
import { Button } from "@/shared/components/ui/button";
import {
  fieldDisabledClassName,
  fieldInvalidClassName,
  fieldSurfaceClassName,
  fieldTextClassName,
} from "@/shared/components/ui/field-styles";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/components/ui/form";
import { Input } from "@/shared/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/components/ui/select";
import { useApiFormSubmit } from "@/shared/hooks/use-api-form-submit";
import { useUnsavedChangesGuard } from "@/shared/hooks/use-unsaved-changes-guard";
import { notify } from "@/shared/lib/notify";
import { cn } from "@/shared/lib/cn";

export type DifficultyFormProps = Readonly<{
  difficulty?: Difficulty;
  returnHref?: string;
  embedded?: boolean;
  onSuccess?: (difficulty: Difficulty) => void;
  onCancel?: () => void;
  onDirtyChange?: (dirty: boolean) => void;
}>;

const textareaClassName = cn(
  fieldSurfaceClassName,
  fieldTextClassName,
  fieldInvalidClassName,
  fieldDisabledClassName,
  "min-h-24 w-full resize-y placeholder:text-small placeholder:font-normal placeholder:text-ink-700",
);

export function DifficultyForm({
  difficulty,
  returnHref = DIFFICULTIES_PATH,
  embedded = false,
  onSuccess,
  onCancel,
  onDirtyChange,
}: DifficultyFormProps) {
  const form = useForm<DifficultyFormValues, unknown, DifficultyFormParsedValues>({
    resolver: zodResolver(difficultyFormSchema),
    mode: "onBlur",
    defaultValues: {
      name: difficulty?.name ?? "",
      type: difficulty?.type ?? "",
      description: difficulty?.description ?? "",
      characteristics: difficulty?.characteristics ?? "",
      moreInfo: difficulty?.moreInfo ?? "",
    },
  });

  const { isDirty } = form.formState;

  useEffect(() => {
    onDirtyChange?.(isDirty);
  }, [isDirty, onDirtyChange]);

  const { guardDialog, requestNavigation, allowNavigation } = useUnsavedChangesGuard(
    !embedded && isDirty,
    { message: DIFFICULTY_UNSAVED_CHANGES_MESSAGE },
  );

  const descriptionLength = useWatch({ control: form.control, name: "description" }).length;

  const { onSubmit, formError, retry, succeeded } = useApiFormSubmit(form, {
    action: (values) => {
      const payload = toDifficultyRequestPayload(values);
      return difficulty
        ? updateDifficultyAction(difficulty.id, payload)
        : createDifficultyAction(payload);
    },
    onSuccess: (saved) => {
      onDirtyChange?.(false);

      notify.success(difficulty ? DIFFICULTY_UPDATED_MESSAGE : DIFFICULTY_CREATED_MESSAGE);

      if (onSuccess) {
        onSuccess(saved);
        return;
      }

      // O cadastro volta para a lista padrão, onde a dificuldade nova (Ativa) aparece; a edição
      // volta com os filtros que estavam aplicados.
      allowNavigation(difficulty ? returnHref : DIFFICULTIES_PATH);
    },
  });

  function handleCancel() {
    if (onCancel) {
      onCancel();
      return;
    }

    requestNavigation(returnHref);
  }

  const formFields = (
    <Form {...form}>
      <form
        noValidate
        onSubmit={onSubmit}
        className={cn(
          "flex flex-col gap-6",
          !embedded && "bg-card rounded-xl p-4 md:rounded-2xl md:p-6",
        )}
      >
        <ActionErrorAlert message={formError} onRetry={retry} />
        <FormField
          control={form.control}
          name="name"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{DIFFICULTY_FIELD_LABELS.name}</FormLabel>
              <FormControl>
                <Input {...field} aria-required="true" autoComplete="off" />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="type"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{DIFFICULTY_FIELD_LABELS.type}</FormLabel>
              <Select
                value={field.value || undefined}
                onValueChange={(value) =>
                  form.setValue("type", value, { shouldDirty: true, shouldValidate: true })
                }
                onOpenChange={(open) => {
                  if (!open) {
                    field.onBlur();
                  }
                }}
              >
                <FormControl>
                  <SelectTrigger aria-required="true" className="md:max-w-(--w-aside)">
                    <SelectValue placeholder="Selecione o tipo" />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  {difficultyTypes.map((type) => (
                    <SelectItem key={type} value={type}>
                      {DIFFICULTY_TYPE_LABELS[type]}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="description"
          render={({ field }) => (
            <FormItem>
              <div className="flex items-baseline justify-between gap-2">
                <FormLabel>{DIFFICULTY_FIELD_LABELS.description}</FormLabel>
                <span
                  className={cn(
                    "text-caption tabular-nums",
                    descriptionLength > DIFFICULTY_DESCRIPTION_MAX_LENGTH
                      ? "text-danger-700 font-semibold"
                      : "text-ink-700",
                  )}
                >
                  {descriptionLength}/{DIFFICULTY_DESCRIPTION_MAX_LENGTH}
                </span>
              </div>
              <FormControl>
                <textarea {...field} aria-required="true" rows={3} className={textareaClassName} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="characteristics"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{DIFFICULTY_FIELD_LABELS.characteristics}</FormLabel>
              <FormControl>
                <textarea {...field} rows={3} className={textareaClassName} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="moreInfo"
          render={({ field }) => (
            <FormItem>
              <FormLabel>{DIFFICULTY_FIELD_LABELS.moreInfo}</FormLabel>
              <FormControl>
                <textarea {...field} rows={3} className={textareaClassName} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <div className="flex flex-col gap-2 md:flex-row-reverse md:justify-start">
          <FormSubmitButton control={form.control} label={SAVE_LABEL} succeeded={succeeded} />
          <Button type="button" variant="outline" size="screen" onClick={handleCancel}>
            {CANCEL_LABEL}
          </Button>
        </div>
      </form>
    </Form>
  );

  if (embedded) {
    return formFields;
  }

  return (
    <div className="mx-auto flex w-full max-w-(--w-form) flex-col gap-6">
      <div className="flex flex-col gap-2">
        <Button
          type="button"
          variant="ghost"
          size="sm"
          className="self-start"
          onClick={() => requestNavigation(returnHref)}
        >
          <Icon name="psif-voltar" size="sm" />
          {BACK_LABEL}
        </Button>
        <PageHeader title={difficulty ? EDIT_DIFFICULTY_TITLE : NEW_DIFFICULTY_TITLE} />
        {difficulty ? <DifficultyAuditInfo difficulty={difficulty} /> : null}
      </div>
      {formFields}
      {guardDialog}
    </div>
  );
}
