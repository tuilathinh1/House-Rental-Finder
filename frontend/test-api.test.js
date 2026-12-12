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

// commit 3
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

//commit 4
test("field errors are joined into one message", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response(
      JSON.stringify({
        message: "Dữ liệu không hợp lệ.",
        fieldErrors: {
          title: "Vui lòng nhập tiêu đề",
          monthlyRent: "Giá thuê phải lớn hơn 0",
        },
      }),
      { status: 400, headers: { "Content-Type": "application/json" } },
    ),
  );
  await assert.rejects(api("/api/v1/listings"), {
    message: "Vui lòng nhập tiêu đề. Giá thuê phải lớn hơn 0",
  });
});

test("empty field errors fall back to the general message", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response(
      JSON.stringify({ message: "Dữ liệu không hợp lệ.", fieldErrors: {} }),
      { status: 400, headers: { "Content-Type": "application/json" } },
    ),
  );
  await assert.rejects(api("/api/v1/listings"), {
    message: "Dữ liệu không hợp lệ.",
  });
});

// commit 5
test("write requests fetch a CSRF token and send it as a header", async (t) => {
  const calls = [];
  t.mock.method(globalThis, "fetch", async (path, options) => {
    calls.push({ path, options });
    return path === "/api/v1/csrf"
      ? new Response(
          JSON.stringify({ headerName: "X-CSRF-TOKEN", token: "abc123" }),
          { headers: { "Content-Type": "application/json" } },
        )
      : new Response(null, { status: 204 });
  });

  const result = await api("/api/v1/favorites/5", {
    method: "POST",
    body: { note: "x" },
  });

  assert.equal(result, null);
  assert.equal(calls.length, 2);
  assert.equal(calls[0].path, "/api/v1/csrf");
  assert.equal(calls[1].path, "/api/v1/favorites/5");
  const sent = calls[1].options;
  assert.equal(sent.method, "POST");
  assert.equal(sent.headers["X-CSRF-TOKEN"], "abc123");
  assert.equal(sent.headers["Content-Type"], "application/json");
  assert.equal(sent.body, JSON.stringify({ note: "x" }));
});

test("read requests do not fetch a CSRF token", async (t) => {
  const paths = [];
  t.mock.method(globalThis, "fetch", async (path) => {
    paths.push(path);
    return new Response(JSON.stringify([]), {
      headers: { "Content-Type": "application/json" },
    });
  });

  await api("/api/v1/listings");

  assert.deepEqual(paths, ["/api/v1/listings"]);
});

// commit 6
test("JSON responses are parsed into objects", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response(JSON.stringify({ id: 7, title: "Phòng trọ Quận 1" }), {
      headers: { "Content-Type": "application/json;charset=UTF-8" },
    }),
  );
  assert.deepEqual(await api("/api/v1/listings/7"), {
    id: 7,
    title: "Phòng trọ Quận 1",
  });
});

test("created responses without a body return null", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response(null, { status: 201 }),
  );
  assert.equal(await api("/api/v1/listings/7"), null);
});

test("non-JSON responses return null instead of failing", async (t) => {
  t.mock.method(globalThis, "fetch", async () =>
    new Response("<html></html>", {
      headers: { "Content-Type": "text/html" },
    }),
  );
  assert.equal(await api("/api/v1/listings/7"), null);
});