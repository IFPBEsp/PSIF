import { Skeleton } from "@/shared/components/ui/skeleton";

export function DifficultyFormSkeleton() {
  return (
    <div
      role="status"
      aria-busy="true"
      className="mx-auto flex w-full max-w-(--w-form) flex-col gap-6"
    >
      <span className="sr-only">Carregando formulário…</span>
      <div className="flex flex-col gap-2">
        <Skeleton className="h-8 w-44" />
        <Skeleton className="h-9 w-64" />
      </div>
      <div className="bg-card flex flex-col gap-6 rounded-xl p-4 md:rounded-2xl md:p-6">
        <div className="flex flex-col gap-2">
          <Skeleton className="h-5 w-20" />
          <Skeleton className="h-(--control-min) w-full" />
        </div>
        <div className="flex flex-col gap-2">
          <Skeleton className="h-5 w-16" />
          <Skeleton className="h-(--control-min) w-full md:max-w-(--w-aside)" />
        </div>
        <div className="flex flex-col gap-2">
          <Skeleton className="h-5 w-24" />
          <Skeleton className="h-24 w-full" />
        </div>
        <div className="flex flex-col gap-2">
          <Skeleton className="h-5 w-32" />
          <Skeleton className="h-24 w-full" />
        </div>
        <div className="flex flex-col gap-2">
          <Skeleton className="h-5 w-36" />
          <Skeleton className="h-24 w-full" />
        </div>
        <div className="flex flex-col gap-2 md:flex-row-reverse md:justify-start">
          <Skeleton className="h-(--control-min) w-full md:w-32" />
          <Skeleton className="h-(--control-min) w-full md:w-32" />
        </div>
      </div>
    </div>
  );
}
