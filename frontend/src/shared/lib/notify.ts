import { toast } from "sonner";

/**
 * Avisos temporários no padrão do design system (§10.2). O sucesso some depois da duração do
 * `Toaster`; o erro fica até ser fechado, porque diz o que houve e o que fazer.
 */
export const notify = {
  success(message: string) {
    toast.success(message);
  },
  error(message: string) {
    toast.error(message, { duration: Infinity, closeButton: true });
  },
};
