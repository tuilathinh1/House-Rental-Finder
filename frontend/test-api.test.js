import test from "node:test";
import assert from "node:assert/strict";
import { login } from "./src/api.js";

test("login reports rate limiting separately from invalid credentials", async (t) => {
  t.mock.method(globalThis, "fetch", async (path) => path === "/api/v1/csrf"
    ? new Response(JSON.stringify({ headerName: "X-CSRF-TOKEN", token: "test" }), { headers: { "Content-Type": "application/json" } })
    : new Response(null, { status: 429 }));
  await assert.rejects(login("a@example.com", "password"), /nhiều lần/);
});
