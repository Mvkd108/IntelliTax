# Cheeky 🐹💰

**Cash stuffing, minus the cash.** A cute envelope-budgeting app for iOS and Android, starring Penny the hamster.

<p>
<img src="docs/screenshots/1-welcome.png" width="200" />
<img src="docs/screenshots/2-home.png" width="200" />
<img src="docs/screenshots/4-envelope.png" width="200" />
<img src="docs/screenshots/5-plus.png" width="200" />
</p>

## What's here
| Path | |
|---|---|
| `app/` | Expo (SDK 58) + Expo Router + TypeScript app |
| `docs/STRATEGY.md` | Market research, positioning, pricing, ASO/SEO, marketing playbook, roadmap |
| `docs/PERFORMANCE.md` | Performance metrics and hillclimb log |
| `docs/adr/` | Architecture decision records (we don't write code comments) |
| `docs/BACKLOG.md` | Fallback for issues that could not be filed |

## Run it
```bash
cd app
npm install
npx expo start          # press i (iOS sim), a (Android), or scan with Expo Go
npm run lint            # includes the no-comments ratchet
npx tsc --noEmit
npm test                # parser, dedupe, learning, insights, formatting
npm run perf:size       # bundle-size metrics
```
Store builds: `npx eas-cli@latest build -p all` (see `app/AGENTS.md`).

## Features (v0.2)
- Onboarding with Penny
- Everyday, bills and savings envelopes with emoji icons
- **Payday "stuff time"**: fill every envelope at once, and leftovers roll over
- Log spends and refunds in two taps, with per-envelope history
- Penny's mood reacts to your budget, and she spots spending patterns (weekend splurges, fastest-emptying envelope, your #1 spot)
- **UPI auto-log (Android, Cheeky+)**: GPay, PhonePe, Paytm and bank payment notifications are captured on-device, de-duplicated and filed into envelopes. Penny learns your merchants (ADR 0005). Native side not yet device-tested (issue #3)
- ₹ / $ currency
- Cheeky+ paywall UI (purchases not wired yet, see issue #1)
- Local-first: no account, no bank login
