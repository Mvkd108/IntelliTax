# 0001: Money is a signed integer-cents ledger

**Status:** Accepted (recovered from comments in `app/src/store.tsx`)

## Context
Floating-point dollars drift (`0.1 + 0.2`). Balances also need to be auditable and undoable.

## Decision
- Every amount is an integer number of **cents**: `Envelope.budget` and `Txn.amount`.
- `Envelope.budget` is the amount added to the envelope on each "stuff" (payday). It is not a cap.
- `Txn.amount` is **signed**. Spending is negative. Stuffing and refunds are positive.
- An envelope's balance is never stored. It is always `sum(txn.amount)` for that envelope.

## Consequences
- Deleting a transaction automatically corrects the balance, and leftovers roll over with no extra code.
- Formatting happens only at the edge (`format.ts#money`). Parsing goes through `parseMoney`.
- Multi-currency later needs a currency code per budget, but no schema change to amounts.
