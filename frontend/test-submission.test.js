import test from "node:test";
import assert from "node:assert/strict";
import { createSubmissionGate } from "./src/submission.js";

test("ignores concurrent submissions and accepts another after completion", async () => {
  const run = createSubmissionGate();
  let finish;
  let calls = 0;
  const first = run(() => {
    calls++;
    return new Promise((resolve) => {
      finish = resolve;
    });
  });
  assert.equal(
    await run(() => {
      calls++;
    }),
    false,
  );
  assert.equal(calls, 1);
  finish();
  assert.equal(await first, true);
  assert.equal(
    await run(() => {
      calls++;
    }),
    true,
  );
  assert.equal(calls, 2);
});

test("releases the guard when a submission fails", async () => {
  const run = createSubmissionGate();
  await assert.rejects(
    run(async () => {
      throw new Error("network");
    }),
    /network/,
  );
  assert.equal(await run(() => {}), true);
});
