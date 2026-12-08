import Link from "next/link";

import { getGuardianStudentsContext } from "@/features/guardian-students/api/guardian-students";
import { HiddenOnStudentChoice } from "@/features/guardian-students/components/hidden-on-student-choice";
import { canChangeStudent } from "@/features/guardian-students/lib/resolve-selected-student";
import { STUDENT_CHOICE_PATH } from "@/features/guardian-students/constants/guardian-student.constants";
import { Button } from "@/shared/components/ui/button";

const CHANGE_STUDENT_LABEL = "Trocar aluno";

export async function SelectedStudentHeader() {
  const context = await getGuardianStudentsContext().catch(() => null);
  if (!context) {
    return null;
  }

  const { selected, students } = context;
  const changeable = canChangeStudent(students);

  if (!selected) {
    return changeable ? (
      <HiddenOnStudentChoice>
        <Button asChild variant="outline" size="sm" className="rounded-full">
          <Link href={STUDENT_CHOICE_PATH}>Escolher aluno</Link>
        </Button>
      </HiddenOnStudentChoice>
    ) : null;
  }

  return (
    <section aria-label="Aluno escolhido" className="flex min-w-0 items-center gap-1">
      <div className="flex min-w-0 flex-col md:hidden">
        <p className="text-small text-primary truncate font-semibold">{selected.name}</p>
        <p className="text-caption text-ink-700 flex min-w-0 items-center gap-1">
          {selected.className ? <span className="truncate">{selected.className}</span> : null}
          {changeable ? (
            <HiddenOnStudentChoice>
              {selected.className ? <span aria-hidden="true">·</span> : null}
              <Button
                asChild
                variant="link"
                size="sm"
                className="text-caption mouse:min-h-0 mouse:after:h-(--target-fine) relative min-h-0 shrink-0 px-0 after:absolute after:inset-x-0 after:top-1/2 after:h-(--target-min) after:-translate-y-1/2"
              >
                <Link href={STUDENT_CHOICE_PATH}>{CHANGE_STUDENT_LABEL}</Link>
              </Button>
            </HiddenOnStudentChoice>
          ) : null}
        </p>
      </div>
      <p className="hidden min-w-0 flex-col md:flex">
        <span className="text-small text-primary truncate font-semibold">{selected.name}</span>
        {selected.className ? (
          <span className="text-caption text-ink-700 truncate">{selected.className}</span>
        ) : null}
      </p>
      {changeable ? (
        <HiddenOnStudentChoice>
          <Button asChild variant="link" size="sm" className="hidden shrink-0 px-2 md:inline-flex">
            <Link href={STUDENT_CHOICE_PATH}>{CHANGE_STUDENT_LABEL}</Link>
          </Button>
        </HiddenOnStudentChoice>
      ) : null}
    </section>
  );
}
