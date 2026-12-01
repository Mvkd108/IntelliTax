import { readdirSync, readFileSync, statSync } from 'node:fs';
import { join } from 'node:path';
import { gzipSync } from 'node:zlib';

const root = 'dist';
const walk = (dir) => readdirSync(dir).flatMap((name) => {
  const path = join(dir, name);
  return statSync(path).isDirectory() ? walk(path) : [path];
});

const files = walk(root);
const sum = (list, fn) => list.reduce((total, file) => total + fn(file), 0);
const raw = (file) => statSync(file).size;
const gz = (file) => gzipSync(readFileSync(file)).length;
const js = files.filter((file) => file.endsWith('.js'));
const fonts = files.filter((file) => file.endsWith('.ttf'));
const entry = js.find((file) => file.includes('/entry-'));
const kb = (bytes) => Math.round(bytes / 1024);

const metrics = {
  totalKB: kb(sum(files, raw)),
  jsKB: kb(sum(js, raw)),
  jsGzipKB: kb(sum(js, gz)),
  entryGzipKB: entry ? kb(gz(entry)) : null,
  fontFiles: fonts.length,
  fontKB: kb(sum(fonts, raw)),
};
console.log(JSON.stringify(metrics, null, 2));
