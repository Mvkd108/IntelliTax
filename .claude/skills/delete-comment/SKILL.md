---
name: delete-comment
description: Audit code comments and remove them. Each comment is categorised as Tautology, Stale, Excuse or Decision Record, then deleted, turned into an issue, or moved into an ADR, and the lint ratchet is tightened. Use when asked to clean up comments, run the comment audit, or shrink eslint-suppressions.json.
---

# /delete-comment

Arguments: an optional path (default `app/src`). The scope is every `.ts/.tsx/.js/.mjs` file under it.

## 1. Inventory
```bash
cd app && npx eslint <path> --rule 'local/no-comments: error' --pass-on-unpruned-suppressions -f unix 2>/dev/null | grep no-comments
```
Also read `app/eslint-suppressions.json`. Every file listed there still has grandfathered comments.

## 2. Categorise every comment (show the user a table: location, text, category, action)
| Category | Meaning | Action |
|---|---|---|
| **Tautology** | Repeats what the code already shows | Delete |
| **Stale** | Describes code or behaviour that no longer matches | Delete |
| **Excuse** | Justifies a hack, TODO, workaround or "temporary" code | Delete **and** file an issue describing the real fix |
| **Decision Record** | Explains a non-obvious *why* that a future reader needs | Move to a new ADR in `docs/adr/` (`NNNN-title.md`: Status/Context/Decision/Consequences) and add it to `docs/adr/README.md` |

If a comment explains *what* confusing code does, it is a Tautology waiting to happen. Rename or extract a function so the code says it, then delete the comment.

## 3. File issues for Excuses
`gh api repos/{owner}/{repo}/issues -f title=... -F body=@file`. If that is refused (403), append to `docs/BACKLOG.md` and tell the user.

## 4. Tighten the ratchet
```bash
cd app && npm run lint        # --prune-suppressions drops counts for fixed comments
npx tsc --noEmit
```
Never run `npm run lint:baseline` to *add* suppressions for new comments. The baseline only shrinks.

## 5. Report
Lines removed (`git diff --stat`), ADRs added, issues filed, and the remaining suppression count.
