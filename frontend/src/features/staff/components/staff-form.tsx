"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useMemo, useState } from "react";
import { useForm, type Control, type FieldPath } from "react-hook-form";

import {
  createStaffMemberAction,
  updateStaffMemberAction,
} from "@/features/staff/api/staff.actions";
import {
  BACK_LABEL,
  CANCEL_LABEL,
  EDIT_STAFF_MEMBER_TITLE,
  NEW_STAFF_MEMBER_TITLE,
  SAVE_LABEL,
  STAFF_FIELD_LABELS,
  STAFF_MEMBER_CREATED_MESSAGE,
  STAFF_MEMBER_UPDATED_MESSAGE,
} from "@/features/staff/constants/staff-messages";
import {
  createStaffMemberSchema,
  editStaffMemberFormSchema,
  emptyStaffMemberValues,
  type CreateStaffMemberOutput,
  type CreateStaffMemberValues,
} from "@/features/staff/schemas/staff-form.schema";
import { describeStaffMemberAudit } from "@/features/staff/lib/staff-audit";
import { STAFF_PATH } from "@/features/staff/lib/staff-routes";
import type { CreatedStaffMember, StaffMember } from "@/features/staff/types/staff.types";
import { ActionErrorAlert } from "@/shared/components/form/action-error-alert";
import { Combobox } from "@/shared/components/form/combobox";
import { FormSubmitButton } from "@/shared/components/form/form-submit-button";
import { TemporaryPasswordField } from "@/shared/components/form/temporary-password-field";
import { TemporaryPasswordReveal } from "@/shared/components/form/temporary-password-reveal";
import { Icon } from "@/shared/components/icon";
import { PageHeader } from "@/shared/components/layout/page-header";
import { Button } from "@/shared/components/ui/button";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/components/ui/form";
import { Input } from "@/shared/components/ui/input";
import { useApiFormSubmit } from "@/shared/hooks/use-api-form-submit";
import { useUnsavedChangesGuard } from "@/shared/hooks/use-unsaved-changes-guard";
import { notify } from "@/shared/lib/notify";
import type { ActionResult } from "@/shared/lib/api/action-result";

type StaffFormProps = Readonly<{
  /** Pessoa editada; nulo no cadastro, que também pede a senha provisória. */
  member: StaffMember | null;
  jobTitleSuggestions: readonly string[];
  returnHref: string;
}>;

function toFormValues(member: StaffMember | null): CreateStaffMemberValues {
  if (!member) {
    return emptyStaffMemberValues;
  }

  return { name: member.name, jobTitle: member.jobTitle, email: member.email, password: "" };
}

type TextFieldProps = Readonly<{
  control: Control<CreateStaffMemberValues, unknown, CreateStaffMemberOutput>;
  name: FieldPath<CreateStaffMemberValues>;
  label: string;
  type?: "text" | "email";
  className?: string;
}>;

function TextField({ control, name, label, type = "text", className }: TextFieldProps) {
  return (
    <FormField
      control={control}
      name={name}
      render={({ field }) => (
        <FormItem>
          <FormLabel>{label}</FormLabel>
          <FormControl>
            <Input
              {...field}
              type={type}
              aria-required="true"
              autoComplete="off"
              spellCheck={false}
              className={className}
            />
          </FormControl>
          <FormMessage />
        </FormItem>
      )}
    />
  );
}

export function StaffForm({ member, jobTitleSuggestions, returnHref }: StaffFormProps) {
  const isCreate = member === null;
  const [created, setCreated] = useState<CreatedStaffMember | null>(null);
  const jobTitleOptions = useMemo(
    () => jobTitleSuggestions.map((jobTitle) => ({ value: jobTitle, label: jobTitle })),
    [jobTitleSuggestions],
  );
  const form = useForm<CreateStaffMemberValues, unknown, CreateStaffMemberOutput>({
    resolver: zodResolver(isCreate ? createStaffMemberSchema : editStaffMemberFormSchema),
    defaultValues: toFormValues(member),
    mode: "onBlur",
  });
  const { guardDialog, requestNavigation, allowNavigation } = useUnsavedChangesGuard(
    form.formState.isDirty,
  );
  const { onSubmit, formError, retry, succeeded } = useApiFormSubmit(form, {
    action: async (values): Promise<ActionResult<CreatedStaffMember | StaffMember>> => {
      if (!member) {
        return createStaffMemberAction(values);
      }

      // O schema da edição descarta a senha, que não muda por aqui.
      return updateStaffMemberAction(member.id, values);
    },
    onSuccess: (data) => {
      if (isCreate && "provisionalPassword" in data) {
        notify.success(STAFF_MEMBER_CREATED_MESSAGE);
        setCreated(data);
        return;
      }

      notify.success(STAFF_MEMBER_UPDATED_MESSAGE);
      allowNavigation(returnHref);
    },
  });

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
        <PageHeader title={isCreate ? NEW_STAFF_MEMBER_TITLE : EDIT_STAFF_MEMBER_TITLE} />
        {member ? (
          <ul className="text-small text-ink-700 flex flex-col gap-1">
            {describeStaffMemberAudit(member).map((line) => (
              <li key={line}>{line}</li>
            ))}
          </ul>
        ) : null}
      </div>
      <Form {...form}>
        <form
          noValidate
          onSubmit={onSubmit}
          className="bg-card flex flex-col gap-6 rounded-xl p-4 md:rounded-2xl md:p-6"
        >
          <ActionErrorAlert message={formError} onRetry={retry} />
          <TextField control={form.control} name="name" label={STAFF_FIELD_LABELS.name} />
          <FormField
            control={form.control}
            name="jobTitle"
            render={({ field }) => (
              <FormItem>
                <FormLabel>{STAFF_FIELD_LABELS.jobTitle}</FormLabel>
                <FormControl>
                  <Combobox
                    ref={field.ref}
                    label={STAFF_FIELD_LABELS.jobTitle}
                    options={jobTitleOptions}
                    value={field.value || null}
                    onChange={(value) =>
                      // Escolher na lista é uma ação completa: valida na hora, sem esperar o campo
                      // perder o foco, para o erro de campo vazio sumir.
                      form.setValue("jobTitle", value ?? "", {
                        shouldValidate: true,
                        shouldDirty: true,
                        shouldTouch: true,
                      })
                    }
                    onBlur={field.onBlur}
                    allowCustomValue
                    placeholder="Escolha ou digite o cargo"
                    searchPlaceholder="Pesquisar ou digitar cargo"
                    className="md:max-w-(--w-aside)"
                  />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
          <TextField
            control={form.control}
            name="email"
            label={STAFF_FIELD_LABELS.email}
            type="email"
          />
          {isCreate ? (
            <FormField
              control={form.control}
              name="password"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>{STAFF_FIELD_LABELS.password}</FormLabel>
                  <FormControl>
                    <TemporaryPasswordField
                      ref={field.ref}
                      name={field.name}
                      value={field.value}
                      onChange={(value) =>
                        // "Gerar senha" e a digitação passam por aqui. Só revalida quando o campo já
                        // mostra erro, para o erro sumir assim que a senha fica válida, sem acusar
                        // erro enquanto a pessoa ainda digita.
                        form.setValue("password", value, {
                          shouldValidate: form.getFieldState("password").invalid,
                          shouldDirty: true,
                        })
                      }
                      onBlur={field.onBlur}
                      aria-required="true"
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
          ) : null}
          <div className="flex flex-col gap-2 md:flex-row-reverse md:justify-start">
            <FormSubmitButton control={form.control} label={SAVE_LABEL} succeeded={succeeded} />
            <Button
              type="button"
              variant="outline"
              size="screen"
              onClick={() => requestNavigation(returnHref)}
            >
              {CANCEL_LABEL}
            </Button>
          </div>
        </form>
      </Form>
      {guardDialog}
      <TemporaryPasswordReveal
        password={created?.provisionalPassword ?? null}
        recipientName={created?.member.name ?? ""}
        onClose={() => {
          setCreated(null);
          // O cadastro volta para a lista padrão, onde a pessoa nova aparece, mesmo que os filtros de
          // antes a escondessem; a edição volta com os filtros.
          allowNavigation(STAFF_PATH);
        }}
      />
    </div>
  );
}
