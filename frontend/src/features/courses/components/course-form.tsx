"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";

import { createCourseAction } from "@/features/courses/api/create-course.action";
import { updateCourseAction } from "@/features/courses/api/update-course.action";
import { CourseAuditInfo } from "@/features/courses/components/course-audit-info";
import {
  BACK_LABEL,
  CANCEL_LABEL,
  COURSE_CREATED_MESSAGE,
  COURSE_FIELD_LABELS,
  COURSE_UPDATED_MESSAGE,
  EDIT_COURSE_TITLE,
  NEW_COURSE_TITLE,
  SAVE_LABEL,
} from "@/features/courses/constants/course-messages";
import {
  courseFormSchema,
  emptyCourseFormValues,
  type CourseFormOutput,
  type CourseFormValues,
} from "@/features/courses/schemas/course-form.schema";
import { COURSES_PATH } from "@/features/courses/lib/course-routes";
import type { Course } from "@/features/courses/types/course.types";
import { ActionErrorAlert } from "@/shared/components/form/action-error-alert";
import { FormSubmitButton } from "@/shared/components/form/form-submit-button";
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

type CourseFormProps = Readonly<{
  course: Course | null;
  returnHref: string;
}>;

function toFormValues(course: Course | null): CourseFormValues {
  if (!course) {
    return emptyCourseFormValues;
  }

  return { code: course.code, name: course.name, seriesCount: String(course.seriesCount) };
}

export function CourseForm({ course, returnHref }: CourseFormProps) {
  const form = useForm<CourseFormValues, unknown, CourseFormOutput>({
    resolver: zodResolver(courseFormSchema),
    defaultValues: toFormValues(course),
    mode: "onBlur",
  });
  const { guardDialog, requestNavigation, allowNavigation } = useUnsavedChangesGuard(
    form.formState.isDirty,
  );
  const { onSubmit, formError, retry, succeeded } = useApiFormSubmit(form, {
    action: (values) =>
      course ? updateCourseAction(course.id, values) : createCourseAction(values),
    onSuccess: () => {
      notify.success(course ? COURSE_UPDATED_MESSAGE : COURSE_CREATED_MESSAGE);
      // O cadastro volta para a lista padrão, onde o curso novo (Ativo) aparece; a edição volta com
      // os filtros que estavam aplicados.
      allowNavigation(course ? returnHref : COURSES_PATH);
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
        <PageHeader title={course ? EDIT_COURSE_TITLE : NEW_COURSE_TITLE} />
        {course ? <CourseAuditInfo course={course} /> : null}
      </div>
      <Form {...form}>
        <form
          noValidate
          onSubmit={onSubmit}
          className="bg-card flex flex-col gap-6 rounded-xl p-4 md:rounded-2xl md:p-6"
        >
          <ActionErrorAlert message={formError} onRetry={retry} />
          <FormField
            control={form.control}
            name="code"
            render={({ field }) => (
              <FormItem>
                <FormLabel>{COURSE_FIELD_LABELS.code}</FormLabel>
                <FormControl>
                  <Input
                    {...field}
                    aria-required="true"
                    autoComplete="off"
                    className="md:max-w-(--w-aside)"
                  />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="name"
            render={({ field }) => (
              <FormItem>
                <FormLabel>{COURSE_FIELD_LABELS.name}</FormLabel>
                <FormControl>
                  <Input {...field} aria-required="true" autoComplete="off" />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
          <FormField
            control={form.control}
            name="seriesCount"
            render={({ field }) => (
              <FormItem>
                <FormLabel>{COURSE_FIELD_LABELS.seriesCount}</FormLabel>
                <FormControl>
                  <Input
                    {...field}
                    aria-required="true"
                    inputMode="numeric"
                    autoComplete="off"
                    className="md:max-w-(--w-aside)"
                  />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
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
    </div>
  );
}
