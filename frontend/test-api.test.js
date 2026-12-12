import test from "node:test";
import assert from "node:assert/strict";
import { api, login } from "./src/api.js";

test("login reports rate limiting separately from invalid credentials", async (t) => {
  t.mock.method(globalThis, "fetch", async (path) =>
    path === "/api/v1/csrf"
      ? new Response(
          JSON.stringify({ headerName: "X-CSRF-TOKEN", token: "test" }),
          { headers: { "Content-Type": "application/json" } },
        )
      : new Response(null, { status: 429 }),
  );
  await assert.rejects(login("a@example.com", "password"), /nhiều lần/);
});

test("network failures produce a useful error", async (t) => {
  t.mock.method(globalThis, "fetch", async () => {
    throw new TypeError("Failed to fetch");
  });
  await assert.rejects(api("/api/v1/listings"), /Không thể kết nối máy chủ/);
});

test("unauthorized responses ask the user to log in", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response(null, { status: 401 }),
  );
  await assert.rejects(api("/api/v1/session"), /Vui lòng đăng nhập/);
});

test("unauthorized responses prefer the server message", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response(JSON.stringify({ message: "Phiên đã hết hạn." }), {
      status: 401,
      headers: { "Content-Type": "application/json" },
    }),
  );
  await assert.rejects(api("/api/v1/session"), /Phiên đã hết hạn/);
});