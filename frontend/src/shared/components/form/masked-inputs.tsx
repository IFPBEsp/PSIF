"use client";

import type { ComponentProps } from "react";

import { Input } from "@/shared/components/ui/input";
import { isoDateToBr, maskDate, maskTime } from "@/shared/utils/date";
import { maskPhone } from "@/shared/utils/phone";

type MaskedInputProps = Omit<ComponentProps<typeof Input>, "value" | "onChange" | "type"> & {
  value: string | null | undefined;
  onChange: (value: string) => void;
};

type MaskConfig = Readonly<{
  mask: (raw: string) => string;
  placeholder: string;
  maxLength?: number;
  autoComplete?: string;
  inputMode: "numeric" | "tel";
}>;

function createMaskedInput(config: MaskConfig) {
  return function MaskedInput({ value, onChange, ...props }: MaskedInputProps) {
    return (
      <Input
        type="text"
        inputMode={config.inputMode}
        autoComplete={config.autoComplete ?? "off"}
        placeholder={config.placeholder}
        maxLength={config.maxLength}
        {...props}
        value={config.mask(value ?? "")}
        onChange={(event) => onChange(config.mask(event.target.value))}
      />
    );
  };
}

export const DateInput = createMaskedInput({
  mask: (raw) => maskDate(isoDateToBr(raw)),
  placeholder: "dd/mm/aaaa",
  maxLength: 10,
  inputMode: "numeric",
});

export const TimeInput = createMaskedInput({
  mask: maskTime,
  placeholder: "hh:mm",
  maxLength: 5,
  inputMode: "numeric",
});

export const PhoneInput = createMaskedInput({
  mask: maskPhone,
  placeholder: "(00) 00000-0000",
  autoComplete: "tel-national",
  inputMode: "tel",
});
