import test from "node:test";
import assert from "node:assert/strict";
import { verifyReleaseAssets } from "./verify-release-assets.mjs";

const windows = ["amd64", "arm64"].flatMap(a => [`bb-windows-${a}-setup.exe`, `bb-windows-${a}-portable.zip`]);
const darwin = ["amd64", "arm64"].flatMap(a => [".pkg", ".dmg", "-portable.zip"].map(f => `bb-darwin-${a}${f}`));

test("all release cannot publish after cancelled Mac matrix jobs", () => {
  assert.throws(() => verifyReleaseAssets([...windows, "bb-android-arm64.apk", "bb-linux-amd64", "bb-linux-arm64"], "all"), /missing packages.*darwin/);
});
test("component release accepts only its complete requested platforms", () => {
  assert.doesNotThrow(() => verifyReleaseAssets(darwin, "darwin"));
  assert.doesNotThrow(() => verifyReleaseAssets([...windows, ...darwin], "desktop"));
  assert.throws(() => verifyReleaseAssets(darwin.slice(1), "darwin"), /missing packages/);
});
