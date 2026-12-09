import { afterEach, describe, expect, it, vi } from "vitest";

import { deleteStoredFile, fetchOwnerFiles, uploadOwnerFile } from "./files-client";

const OWNER = { ownerType: "STUDENT_PHOTO", ownerId: "4c7b0b1e-6f0e-4b8f-9a3e-2d1f0c9b8a7d" };

describe("files client", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("lists the files of an owner through the BFF", async () => {
    const fetchMock = vi.fn().mockResolvedValue(Response.json([{ id: "1", name: "foto.png" }]));
    vi.stubGlobal("fetch", fetchMock);

    const files = await fetchOwnerFiles(OWNER);

    expect(files).toEqual([{ id: "1", name: "foto.png" }]);
    expect(fetchMock.mock.calls[0]?.[0]).toBe(
      `/api/files?ownerType=STUDENT_PHOTO&ownerId=${OWNER.ownerId}`,
    );
  });

  it("throws the backend problem when the upload is rejected", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        Response.json(
          {
            type: "about:blank",
            title: "Regra de negócio violada",
            status: 422,
            detail: "Cada registro aceita até 5 anexos. Remova um anexo para enviar outro.",
          },
          { status: 422 },
        ),
      ),
    );

    await expect(
      uploadOwnerFile(OWNER, new File(["%PDF-"], "laudo.pdf", { type: "application/pdf" })),
    ).rejects.toMatchObject({
      status: 422,
      detail: "Cada registro aceita até 5 anexos. Remova um anexo para enviar outro.",
    });
  });

  it("deletes a file and maps a missing file to not found", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(new Response(null, { status: 404 })));

    await expect(deleteStoredFile("1")).rejects.toMatchObject({ status: 404 });
  });
});
