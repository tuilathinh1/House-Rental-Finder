import test from "node:test";
import assert from "node:assert/strict";
import { money } from "./src/format.js";

test("money formats whole numbers with Vietnamese thousand separators", () => {
  assert.equal(money(1500000), "1.500.000");
});

test("money treats missing values as zero", () => {
  assert.equal(money(null), "0");
  assert.equal(money(undefined), "0");
});

test("money uses a comma for the decimal part", () => {
  assert.equal(money(2500.5), "2.500,5");
});