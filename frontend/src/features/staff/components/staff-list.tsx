"use client";

import { useCallback, useMemo, useState } from "react";

import { CreateStaffMemberButton } from "@/features/staff/components/create-staff-member-button";
import {
  StaffActionConfirm,
  type StaffActionTarget,
} from "@/features/staff/components/staff-action-confirm";
import { StaffCard, buildStaffColumns } from "@/features/staff/components/staff-columns";
import { StaffRowActions, type StaffAction } from "@/features/staff/components/staff-row-actions";
import {
  STAFF_EMPTY_MESSAGE,
  STAFF_FILTERED_EMPTY_MESSAGE,
  STAFF_LIST_CAPTION,
  STAFF_SEARCH_LABEL,
  STAFF_STATUS_FILTER_LABEL,
} from "@/features/staff/constants/staff-messages";
import {
  DEFAULT_STAFF_STATUS_FILTER,
  staffFilterParsers,
  staffStatusFilterLabel,
  staffStatusOptions,
} from "@/features/staff/lib/staff-filters";
import { editStaffMemberPath } from "@/features/staff/lib/staff-routes";
import { isStaffMemberInactive, type StaffMember } from "@/features/staff/types/staff.types";
import { ActiveFilters, type ActiveFilter } from "@/shared/components/list/active-filters";
import { DataTable } from "@/shared/components/list/data-table";
import { FilterPills } from "@/shared/components/list/filter-pills";
import { ListEmptyState } from "@/shared/components/list/list-empty-state";
import { SearchInput } from "@/shared/components/list/search-input";
import { TemporaryPasswordReveal } from "@/shared/components/form/temporary-password-reveal";
import { useListHref } from "@/shared/hooks/use-list-href";
import { useListParams } from "@/shared/hooks/use-list-params";
import { withListReturn } from "@/shared/lib/list/list-return";
import type { PageResponse } from "@/shared/types/page-response";

export type StaffPermissions = Readonly<{
  canCreate: boolean;
  canUpdate: boolean;
  canChangeStatus: boolean;
  canResetPassword: boolean;
}>;

type StaffListProps = Readonly<{
  page: PageResponse<StaffMember>;
  permissions: StaffPermissions;
  currentUserId: string;
}>;

export function StaffList({ page, permissions, currentUserId }: StaffListProps) {
  const list = useListParams(staffFilterParsers);
  const listHref = useListHref();
  const [target, setTarget] = useState<StaffActionTarget | null>(null);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [revealed, setRevealed] = useState<{ name: string; password: string } | null>(null);
  const { canUpdate, canChangeStatus, canResetPassword } = permissions;

  const openAction = useCallback((member: StaffMember, action: StaffAction) => {
    setTarget({ member, action });
    setConfirmOpen(true);
  }, []);

  const openResetPassword = useCallback(
    (member: StaffMember) => openAction(member, "resetPassword"),
    [openAction],
  );

  const editHref = useMemo(
    () =>
      canUpdate
        ? (member: StaffMember) => withListReturn(editStaffMemberPath(member.id), listHref)
        : null,
    [canUpdate, listHref],
  );

  const renderActions = useCallback(
    (member: StaffMember) => (
      <StaffRowActions
        member={member}
        isSelf={member.id === currentUserId}
        editHref={editHref ? editHref(member) : null}
        onResetPassword={canResetPassword ? openResetPassword : null}
        onChangeStatus={canChangeStatus ? openAction : null}
      />
    ),
    [editHref, canChangeStatus, canResetPassword, currentUserId, openAction, openResetPassword],
  );

  const hasActions = canUpdate || canChangeStatus || canResetPassword;
  const columns = useMemo(
    () => buildStaffColumns(hasActions ? renderActions : null, editHref),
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

  if (list.filters.status !== DEFAULT_STAFF_STATUS_FILTER) {
    activeFilters.push({
      id: "status",
      label: `${STAFF_STATUS_FILTER_LABEL}: ${staffStatusFilterLabel(list.filters.status)}`,
      onRemove: () => list.setFilter("status", null),
    });
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <SearchInput
          value={list.search}
          onSearch={list.setSearch}
          label={STAFF_SEARCH_LABEL}
          className="md:w-(--w-aside)"
        />
        <FilterPills
          label={STAFF_STATUS_FILTER_LABEL}
          options={staffStatusOptions}
          value={list.filters.status}
          onChange={(status) => list.setFilter("status", status)}
        />
      </div>
      <ActiveFilters filters={activeFilters} onClearAll={list.clearFilters} />
      <DataTable
        caption={STAFF_LIST_CAPTION}
        columns={columns}
        page={page}
        getRowId={(member) => member.id}
        onPageChange={list.setPage}
        isRowMuted={isStaffMemberInactive}
        renderCard={(member) => (
          <StaffCard
            member={member}
            editHref={editHref}
            actions={hasActions ? renderActions(member) : null}
          />
        )}
        isPending={list.isPending}
        empty={
          <ListEmptyState
            filtered={list.hasActiveFilters}
            emptyTitle={STAFF_EMPTY_MESSAGE}
            filteredTitle={STAFF_FILTERED_EMPTY_MESSAGE}
            action={permissions.canCreate ? <CreateStaffMemberButton /> : undefined}
            onClearFilters={list.clearFilters}
          />
        }
      />
      <StaffActionConfirm
        target={target}
        open={confirmOpen}
        onOpenChange={setConfirmOpen}
        onPasswordReset={(member, password) => setRevealed({ name: member.name, password })}
      />
      <TemporaryPasswordReveal
        password={revealed?.password ?? null}
        recipientName={revealed?.name ?? ""}
        onClose={() => setRevealed(null)}
      />
    </div>
  );
}
