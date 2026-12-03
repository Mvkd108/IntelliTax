# Architecture Decision Records

Code comments are banned (`local/no-comments`). Non-obvious decisions go here instead.

Format: `NNNN-short-title.md` with **Status / Context / Decision / Consequences**. Never edit an accepted ADR's decision. Supersede it with a new one.

| # | Decision | Status |
|---|---|---|
| [0001](0001-money-is-signed-integer-cents.md) | Money is a signed integer-cents ledger | Accepted |
| [0002](0002-mascot-is-pure-svg.md) | Penny the mascot is drawn in code as SVG | Accepted |
| [0003](0003-local-first-no-bank-sync.md) | Local-first storage, no bank sync at launch | Accepted, amended by 0005 |
| [0004](0004-no-code-comments.md) | No code comments; lint-enforced with a ratchet | Accepted |
| [0005](0005-on-device-upi-autolog.md) | Auto-log UPI payments from notifications, on-device only | Accepted |
