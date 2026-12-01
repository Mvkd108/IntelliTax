# Performance log

Hillclimb rule: every change records before and after numbers here. Measure with `cd app && npm run perf:size` (bundle and assets). Load time comes from a Playwright run against the web export (390×844, local server, no gzip).

## Current metrics

| Metric | Baseline (scaffold) | Now | Target |
|---|---|---|---|
| Export total | ~3,600 KB | **1,665 KB** | < 1,500 KB |
| Font files shipped | 18 (~2,400 KB) | **3 (387 KB)** | 3, subset to Latin (~120 KB) |
| JS gzip (all chunks) | n/a | **335 KB** | < 300 KB |
| Entry chunk gzip | 297 KB | **291 KB** | < 250 KB |
| Web first content (welcome visible) | n/a | **1,566 ms** | < 1,000 ms |
| Requests on first load | n/a | **10** | ≤ 8 |
| Network round-trips per user action | 0 | **0** | 0 (local-first, ADR 0003) |

## Wins so far
1. **Per-weight font imports.** `@expo-google-fonts/nunito` imported from the package root bundled all 18 weights. Importing `/500Medium`, `/700Bold` and `/900Black` cut **~2 MB from the native binary and the web export (−54%)**.
2. **Mascot as SVG** (ADR 0002): no raster mascot assets at all.
3. **Route-level code splitting** (Expo Router): each screen chunk is 1–5 KB gzip and loads on demand.
4. **Zero network on the hot path:** logging a spend is a state update plus one async local write.

## Next hillclimb candidates (ranked by expected gain)
1. **Embed fonts at build time** via the `expo-font` config plugin. This removes the runtime font load and the blank first frame on native. Research first: font-family naming differs between iOS and Android.
2. **Subset Nunito to Latin plus the symbols we use** (−65% font bytes).
3. **Measure native cold start** on a low-end Android device with an EAS preview build (`adb shell am start -W`). Hermes and the new architecture are on by default. Verify.
4. **Persistence scaling:** the whole state is serialised on every change. Fine below ~5K transactions. After that, switch to `expo-sqlite` with an append-only txn table and cached balances.
5. **Web only:** serve with brotli and immutable caching (entry 291 KB gzip → ~240 KB brotli).
