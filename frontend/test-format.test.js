import test from "node:test";
import assert from "node:assert/strict";
import { money, listingSize } from "./src/format.js";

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

// commit 13
test("listingSize shows area and bedroom count", () => {
  assert.equal(listingSize(47, 1), "47 m² · 1 phòng ngủ");
  assert.equal(listingSize(80, 3), "80 m² · 3 phòng ngủ");
});

test("listingSize describes studios without a bedroom count", () => {
  assert.equal(listingSize(25, 0), "25 m² · không có phòng ngủ riêng");
});