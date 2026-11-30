import { createHash } from "node:crypto";
import { readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { componentAudit } from "./component-audit.mjs";

const check = componentAudit("rentz-menu-dedication");
const projectPages = dirname(fileURLToPath(import.meta.url));
const sourceImage = join(projectPages, "web", "menu-footer.png");
const sourceBytes = readFileSync(sourceImage);
const sourceHash = createHash("sha256").update(sourceBytes).digest("hex");
const whistImageHash = "5110132e0100179ff7b43ef6017e46ac3be52d3ad86b567714045a7f998d810b";

check("Rentz uses the exact Whist dedication photo bytes", whistImageHash, sourceHash);

if (process.argv[2]) {
  const site = process.argv[2];
  const publishedImage = readFileSync(join(site, "menu-footer.png"));
  const publishedHash = createHash("sha256").update(publishedImage).digest("hex");
  const shell = readFileSync(join(site, "table.mjs"), "utf8");
  check("published page contains the same dedication photo", sourceHash, publishedHash);
  check("shared home screen reads the localized dedication", true, shell.includes('copy("homeDedication", "")'));
  check("shared home screen reads the accessible photo name", true, shell.includes('copy("homeDedicationPhoto", "")'));
  check("shared home screen loads the packaged photo", true, shell.includes('photo.src = "./menu-footer.png"'));
}

console.log("PASS Rentz WEB menu photo bytes and shared shell contract");
