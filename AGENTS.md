# Agent rules: Cheeky

Cheeky is a cute envelope-budgeting app for iOS and Android (Expo / React Native, in `app/`). Strategy lives in `docs/STRATEGY.md`. Decisions live in `docs/adr/`.

## 1. Research before doing anything
Before writing code, changing config, or giving advice:
- **Read the repo first:** the relevant files, `docs/STRATEGY.md`, and `docs/adr/` (don't contradict an accepted ADR without writing a superseding one).
- **Read current docs, not memory.** Expo, React Native and the store policies change every release. Check the versioned docs (`https://docs.expo.dev/versions/v<major>.0.0/`, `https://docs.expo.dev/llms.txt`), plus Apple/Google guidelines for anything store-facing.
- **For product, marketing or pricing work,** look up competitors and current data first and cite sources.
- State what you found and the plan, then act.

## 2. No code comments
- Do not write comments of any kind. The only exceptions are tool directives (`eslint-disable…`, `@ts-expect-error`, `/// <reference>`).
- Make the code self-explanatory with names, types and small functions.
- A non-obvious decision goes in an ADR (`docs/adr/`). A known hack or TODO goes in an issue (or `docs/BACKLOG.md`).
- Enforced by `local/no-comments` in `app/eslint.config.mjs`. Never add entries to `app/eslint-suppressions.json`. Use `/delete-comment` to audit.

## 3. Before you say "done"
```bash
cd app && npm run lint && npx tsc --noEmit && npm test
```

See `app/AGENTS.md` for Expo-specific rules (Expo Router in `app/src/app/`, `npx expo install`, EAS builds).
