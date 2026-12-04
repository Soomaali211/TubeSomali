#!/usr/bin/env node
// Single-flow guard: only the YouTube mode is shipped; legacy authorized-mode modules must not
// be bundled into this app. This fails closed if the expected YouTube chunk is absent.
import { existsSync, readdirSync, readFileSync } from 'node:fs';
import { join, resolve } from 'node:path';

const args = process.argv.slice(2);
const dist = resolve(args.includes('--dist') ? args[args.indexOf('--dist') + 1] : 'dist');
const assets = join(dist, 'assets');
const MARK = 'tubesomali:authorized:';
const fail = (message) => {
  console.log('FAIL:', message);
  console.log('bundle guard: FAIL');
  process.exit(1);
};

if (!existsSync(assets)) fail(`no build output at ${assets} (run the build first)`);
const js = readdirSync(assets).filter((file) => file.endsWith('.js'));
const youtube = js.filter((file) => file.startsWith('mode-youtube'));
const legacyAuthorized = js.filter((file) => file.startsWith('mode-authorized'));
if (youtube.length !== 1) fail(`expected exactly 1 mode-youtube chunk, found ${youtube.length}`);
if (legacyAuthorized.length !== 0) fail('legacy authorized-mode chunk must not be shipped');
for (const file of js) {
  if (readFileSync(join(assets, file), 'utf8').includes(MARK)) {
    fail(`legacy authorized module marker found in ${file}`);
  }
}
console.log('bundle guard: PASS');
