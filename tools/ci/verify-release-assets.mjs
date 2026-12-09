import fs from "node:fs";
import path from "node:path";
import { pathToFileURL } from "node:url";

export function verifyReleaseAssets(names, component) {
  const suffixes = {
    windows: ["amd64", "arm64"].flatMap(a => [`-windows-${a}-setup.exe`, `-windows-${a}-portable.zip`]),
    darwin: ["amd64", "arm64"].flatMap(a => [`.pkg`, `.dmg`, `-portable.zip`].map(f => `-darwin-${a}${f}`)),
    android: ["-android-arm64.apk"],
    relay: ["-linux-amd64", "-linux-arm64"],
  };
  const components = component === "all" ? Object.keys(suffixes)
    : component === "desktop" ? ["windows", "darwin"] : [component];
  if (components.some(c => !suffixes[c])) throw new Error(`Unknown release component: ${component}`);
  const missing = components.flatMap(c => suffixes[c]).filter(suffix =>
    !names.some(name => name.endsWith(suffix)
      || (suffix === "-android-arm64.apk" && name.endsWith("-android-arm64-debug.apk"))));
  if (missing.length) throw new Error(`Incomplete release; missing packages: ${missing.join(", ")}`);
}

if (process.argv[1] && import.meta.url === pathToFileURL(path.resolve(process.argv[1])).href) {
  const [directory = "release-assets", component = "all"] = process.argv.slice(2);
  verifyReleaseAssets(fs.readdirSync(directory).filter(name => fs.statSync(path.join(directory, name)).isFile()), component);
  console.log(`Verified complete ${component} release packages`);
}
