import { describe, expect, it } from "vitest";

import { isValidPhone, maskPhone, unmaskPhone } from "./phone";

describe("phone", () => {
  it("masks a mobile number", () => {
    expect(maskPhone("83999991111")).toBe("(83) 99999-1111");
  });

  it("masks a landline number", () => {
    expect(maskPhone("8332221111")).toBe("(83) 3222-1111");
  });

  it("drops the country code from a pasted number", () => {
    expect(maskPhone("+55 (83) 99999-8888")).toBe("(83) 99999-8888");
    expect(maskPhone("558332221111")).toBe("(83) 3222-1111");
  });

  it("keeps an area code 55 without country code", () => {
    expect(maskPhone("55999991111")).toBe("(55) 99999-1111");
  });

  it("ignores extra digits typed in a full number with area code 55", () => {
    expect(maskPhone("(55) 99999-11112")).toBe("(55) 99999-1111");
    expect(maskPhone("(55) 3222-11112")).toBe("(55) 32221-1112");
  });

  it("masks partial input as the user types", () => {
    expect(maskPhone("")).toBe("");
    expect(maskPhone("8")).toBe("(8");
    expect(maskPhone("839")).toBe("(83) 9");
    expect(maskPhone("8399999")).toBe("(83) 9999-9");
  });

  it("keeps only digits when unmasking", () => {
    expect(unmaskPhone("(83) 99999-1111")).toBe("83999991111");
  });

  it("accepts 10 or 11 digits", () => {
    expect(isValidPhone("(83) 99999-1111")).toBe(true);
    expect(isValidPhone("(83) 3222-1111")).toBe(true);
    expect(isValidPhone("(83) 9999")).toBe(false);
  });
});
