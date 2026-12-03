# 0003: Local-first storage, no bank sync at launch

**Status:** Accepted. Amended by [0005](0005-on-device-upi-autolog.md) (on-device UPI auto-log on Android).

## Context
Envelope budgeting works *because* logging is manual and intentional. Bank aggregation (Plaid etc.) costs per user, adds compliance and security scope, and is the #1 support burden for budget apps. Privacy ("never asks for your bank password") is also a selling point for our audience.

## Decision
State lives on-device in AsyncStorage under `cheeky/v1`. No accounts and no server at MVP.

## Consequences
- Zero backend cost and an instant cold start, which allows a generous free tier.
- Cross-device sync and partner sharing (a Plus perk) need a backend later. Planned: Supabase or a sync service behind an `account` opt-in.
- Data loss on uninstall. Mitigation: iCloud/Drive export before v1.0.
