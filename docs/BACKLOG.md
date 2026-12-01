# Backlog

Issues waiting to be filed on GitHub. The session's GitHub integration couldn't create issues (HTTP 403). Move these into GitHub Issues and delete them from this file.

## Replace fake Cheeky+ purchase with real in-app subscriptions
*Source: "Excuse" comment removed from `app/src/app/plus.tsx` during the comment audit.*

`plus.tsx` fakes the purchase: tapping "start free trial" just flips a local `plus` flag in AsyncStorage. The flag isn't backed by a receipt, so it never expires and can't be restored on a new device.

- Integrate RevenueCat (`react-native-purchases`) with an `entitlements.plus` check.
- Products: `cheeky_plus_yearly` ($29.99, 7-day trial), `cheeky_plus_monthly` ($4.99), `cheeky_plus_lifetime` ($59.99).
- Wire "restore purchases", terms and privacy links (App Review requires these).
- Derive `plus` from RevenueCat's customer-info listener instead of persisting it.
- Requires an EAS development build (no Expo Go).
