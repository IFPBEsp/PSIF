import type { ReactNode } from "react";

type ProfileSectionProps = Readonly<{
  title: string;
  children: ReactNode;
}>;

export function ProfileSection({ title, children }: ProfileSectionProps) {
  return (
    <section
      aria-label={title}
      className="bg-card flex flex-col gap-4 rounded-xl p-4 md:rounded-2xl print:break-inside-avoid print:rounded-none print:bg-transparent print:px-0"
    >
      <h2 className="text-h2 text-primary font-semibold">{title}</h2>
      {children}
    </section>
  );
}
