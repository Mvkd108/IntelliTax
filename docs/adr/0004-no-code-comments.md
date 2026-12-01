# 0004: No code comments; lint-enforced with a ratchet

**Status:** Accepted

## Context
Comments rot (stale), restate the code (tautology), or excuse a hack that then spreads (excuse). Decisions worth keeping deserve a durable, reviewable home.

## Decision
- ESLint rule `local/no-comments` (`app/eslint-rules/no-comments.mjs`) errors on every comment except tool directives (`eslint-disable`, `@ts-expect-error`, `/// <reference>`).
- Ratchet: pre-existing violations are recorded in `app/eslint-suppressions.json` (ESLint bulk suppressions). `npm run lint` prunes fixed entries first, so the count can only fall. New comments always fail.
- Hacks become issues (`docs/BACKLOG.md` until GitHub issues are enabled for the bot). Decisions become ADRs here.
- Re-run the audit with the `/delete-comment` skill.

## Consequences
Names, types and small functions must carry the meaning. Reviewers should reject "explain it in a comment" and ask for a rename or an ADR.
