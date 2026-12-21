import { fileContentPath } from "@/features/files/lib/file-owner";
import { FieldList } from "@/features/student-profile/components/field-list";
import { headerFields } from "@/features/student-profile/lib/profile-fields";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";
import { Avatar } from "@/shared/components/avatar";
import { StatusBadge } from "@/shared/components/status-badge";

type ProfileSummaryProps = Readonly<{
  profile: StudentProfile;
  nameLevel: 1 | 2;
  showPhoto?: boolean;
}>;

export function ProfileSummary({ profile, nameLevel, showPhoto = true }: ProfileSummaryProps) {
  const { name, photoFileId, status } = profile.header;
  const active = status === "ACTIVE";
  const Name = nameLevel === 1 ? "h1" : "h2";

  return (
    <div className="flex min-w-0 flex-1 flex-col gap-4 sm:flex-row sm:items-start print:flex-row">
      <Avatar
        name={name}
        photoUrl={showPhoto && photoFileId ? fileContentPath(photoFileId) : null}
        size="lg"
        decorative
        eager
      />
      <div className="flex min-w-0 flex-1 flex-col gap-3">
        <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
          <Name className="text-h1 text-primary min-w-0 font-semibold wrap-break-word">{name}</Name>
          <StatusBadge tone={active ? "success" : "neutral"} label={active ? "Ativo" : "Inativo"} />
        </div>
        <FieldList fields={headerFields(profile)} />
      </div>
    </div>
  );
}
