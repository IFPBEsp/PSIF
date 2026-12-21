"use client";

import { useCallback, useMemo, useState } from "react";

import {
  CourseRowActions,
  type CourseStatusChange,
} from "@/features/courses/components/course-row-actions";
import {
  CourseStatusConfirm,
  type CourseStatusTarget,
} from "@/features/courses/components/course-status-confirm";
import { CourseCard, buildCourseColumns } from "@/features/courses/components/courses-columns";
import { CreateCourseButton } from "@/features/courses/components/create-course-button";
import {
  COURSES_EMPTY_MESSAGE,
  COURSES_FILTERED_EMPTY_MESSAGE,
  COURSES_LIST_CAPTION,
  COURSES_SEARCH_LABEL,
  COURSES_STATUS_FILTER_LABEL,
} from "@/features/courses/constants/course-messages";
import {
  DEFAULT_COURSE_STATUS_FILTER,
  courseFilterParsers,
  courseStatusFilterLabel,
  courseStatusOptions,
} from "@/features/courses/lib/course-filters";
import { editCoursePath } from "@/features/courses/lib/course-routes";
import { isCourseActive, type Course } from "@/features/courses/types/course.types";
import { ActiveFilters, type ActiveFilter } from "@/shared/components/list/active-filters";
import { DataTable } from "@/shared/components/list/data-table";
import { FilterPills } from "@/shared/components/list/filter-pills";
import { ListEmptyState } from "@/shared/components/list/list-empty-state";
import { SearchInput } from "@/shared/components/list/search-input";
import { useListHref } from "@/shared/hooks/use-list-href";
import { useListParams } from "@/shared/hooks/use-list-params";
import { withListReturn } from "@/shared/lib/list/list-return";
import type { PageResponse } from "@/shared/types/page-response";

export type CoursePermissions = Readonly<{
  canCreate: boolean;
  canUpdate: boolean;
  canChangeStatus: boolean;
}>;

type CoursesListProps = Readonly<{
  page: PageResponse<Course>;
  permissions: CoursePermissions;
}>;

export function CoursesList({ page, permissions }: CoursesListProps) {
  const list = useListParams(courseFilterParsers);
  const listHref = useListHref();
  const [target, setTarget] = useState<CourseStatusTarget | null>(null);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const { canUpdate, canChangeStatus } = permissions;

  const openStatusChange = useCallback((course: Course, change: CourseStatusChange) => {
    setTarget({ course, change });
    setConfirmOpen(true);
  }, []);

  const editHref = useMemo(
    () =>
      canUpdate ? (course: Course) => withListReturn(editCoursePath(course.id), listHref) : null,
    [canUpdate, listHref],
  );

  const renderActions = useCallback(
    (course: Course) => (
      <CourseRowActions
        course={course}
        editHref={editHref ? editHref(course) : null}
        onChangeStatus={canChangeStatus ? openStatusChange : null}
      />
    ),
    [editHref, canChangeStatus, openStatusChange],
  );

  const hasActions = canUpdate || canChangeStatus;
  const columns = useMemo(
    () => buildCourseColumns(hasActions ? renderActions : null, editHref),
    [hasActions, renderActions, editHref],
  );

  const activeFilters: ActiveFilter[] = [];

  if (list.search !== null) {
    activeFilters.push({
      id: "search",
      label: `Busca: ${list.search}`,
      onRemove: () => list.setSearch(null),
    });
  }

  if (list.filters.status !== DEFAULT_COURSE_STATUS_FILTER) {
    activeFilters.push({
      id: "status",
      label: `${COURSES_STATUS_FILTER_LABEL}: ${courseStatusFilterLabel(list.filters.status)}`,
      onRemove: () => list.setFilter("status", null),
    });
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <SearchInput
          value={list.search}
          onSearch={list.setSearch}
          label={COURSES_SEARCH_LABEL}
          className="md:w-(--w-aside)"
        />
        <FilterPills
          label={COURSES_STATUS_FILTER_LABEL}
          options={courseStatusOptions}
          value={list.filters.status}
          onChange={(status) => list.setFilter("status", status)}
        />
      </div>
      <ActiveFilters filters={activeFilters} onClearAll={list.clearFilters} />
      <DataTable
        caption={COURSES_LIST_CAPTION}
        columns={columns}
        page={page}
        getRowId={(course) => course.id}
        onPageChange={list.setPage}
        isRowMuted={(course) => !isCourseActive(course)}
        renderCard={(course) => (
          <CourseCard
            course={course}
            editHref={editHref}
            actions={hasActions ? renderActions(course) : null}
          />
        )}
        isPending={list.isPending}
        empty={
          <ListEmptyState
            filtered={list.hasActiveFilters}
            emptyTitle={COURSES_EMPTY_MESSAGE}
            filteredTitle={COURSES_FILTERED_EMPTY_MESSAGE}
            action={permissions.canCreate ? <CreateCourseButton /> : undefined}
            onClearFilters={list.clearFilters}
          />
        }
      />
      <CourseStatusConfirm target={target} open={confirmOpen} onOpenChange={setConfirmOpen} />
    </div>
  );
}
