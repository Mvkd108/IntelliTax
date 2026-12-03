# 0005: Auto-log UPI payments from notifications, on-device only

**Status:** Accepted. Amends [0003](0003-local-first-no-bank-sync.md): still no bank login or server, but Android can now capture payments automatically.

## Context
Users want spends logged automatically from GPay, PhonePe and other apps. We researched the options (December 2026):
- **UPI apps have no third-party API.** NPCI restricts UPI APIs to licensed participants, and Google Pay's UPI API is only for partner PSP banks.
- **RBI Account Aggregator** is the legal bank-data route. It requires us to be a regulated FIU (RBI, SEBI or IRDAI) plus Sahamati certification, a backend and per-fetch fees. That's months of compliance, so it's deferred until there's revenue.
- **Reading SMS** is restricted on Play to default SMS handlers, and deriving SMS data "by alternative methods" is forbidden.
- **Notification listener** (`NotificationListenerService`) is user-granted special access. Play's User Data policy requires an in-app prominent disclosure and explicit consent *before* the request. Android 15+ redacts OTP notifications for apps like ours, which we don't want anyway.

## Decision
- A local Expo module (`app/modules/payment-listener`) declares a notification listener. It keeps **only** notifications from an allow-list of UPI and bank apps (`src/autolog/sources.ts`) that contain an amount, and queues them in SharedPreferences (max 200).
- **Messaging and SMS apps are never on the allow-list**, so bank SMS shown as notifications are not read (Play SMS policy).
- JS drains the queue on launch, on resume and on live events, then parses (`parse.ts`), de-duplicates UPI-app and bank twins within 3 minutes (`dedupe.ts`), and suggests or auto-files an envelope (`learn.ts`). Auto-filing needs ≥2 consistent past choices with ≥80% share. Otherwise the payment waits in the inbox.
- Amounts are integer minor units (paise or cents), per ADR 0001.
- Nothing leaves the device. It's a Cheeky+ feature on Android. iOS has no equivalent API, so iOS keeps manual logging.
- `/autolog` is the prominent-disclosure screen: what we read, what we ignore, where it goes, how to turn it off, an explicit "i agree" button and a "not now" path.

## Consequences
- **Play Console:** declare notification-listener use under the User Data / permissions declaration with a demo video of the disclosure → consent → settings flow, including the decline path. The Data safety form gets "financial info: purchase history, collected, processed on-device only, not shared".
- **Privacy policy** must describe this. India's DPDP Act applies: consent, purpose limitation, and deletion (uninstalling or turning off auto-log drops the queue).
- **Parser drift:** apps change their notification wording. Real-device samples should be added to `src/autolog/__tests__/parse.test.ts` whenever a format is missed.
- **Fragile setup:** some OEMs (Xiaomi, Oppo, Vivo) kill background listeners. We may need battery-optimisation guidance in the disclosure screen.
- **Account Aggregator** stays the upgrade path for iOS and full bank coverage, via a superseding ADR once Cheeky is a registered entity.
