# Cheeky: product, SEO and marketing plan

> **Cheeky** is a cute, cash-stuffing-style envelope budget for iOS and Android. Mascot: **Penny**, a hamster who stuffs her cheeks the way you stuff your envelopes.
> Researched 1 Dec 2026. Sources are at the bottom. Third-party revenue figures are estimates.

---

## 1. The opportunity

| Signal | What we found |
|---|---|
| **The trend is huge and evergreen** | #cashstuffing passed **3.5B TikTok views by early 2026**, heavily Gen Z (SoFi). It's a revival of the decades-old envelope method, so it isn't a fad that dies. |
| **Reference app proves willingness to pay** | *Budget Bestie* (4.7★, 3.2K ratings) is a paid-subscription envelope app. Listed at **$3.99–$8.99/mo and $39.99–$69.99/yr**. Adapty estimates **~$30K/mo revenue on under 1K downloads/mo**. Cute plus envelopes monetises. |
| **Incumbents are expensive and "serious"** | YNAB ≈ **$109/yr**, Goodbudget Premium **$80/yr** (free tier capped at 20 envelopes). Both look like spreadsheets. Nobody owns *"cute"* except a handful of indies. |
| **Our wedge** | Physical cash stuffers want the *ritual* (stuffing on payday, watching envelopes fill) without carrying cash. Cheeky turns that ritual into the core loop: **payday → "stuff time" → Penny's cheeks puff up**. |

**Target user:** women aged 18–34 who follow #cashstuffing, #budgetwithme and #sinkingfunds. Many are paid weekly or biweekly and have been burned by "serious" finance apps. Secondary target: couples and roommates splitting bills, served by the Plus "budget with your bestie" feature.

## 2. Positioning and brand

- **One-liner:** *"Cash stuffing, minus the cash. Cute envelope budgeting with your tiny money bestie."*
- **Differentiators:** (1) the most delightful payday ritual in the category; (2) **no bank login, ever**, with a privacy label of "Data Not Collected"; (3) a fair free tier (8 envelopes) against a capped or pricey competition.
- **Voice:** lowercase, warm, a little cheeky, never shaming. Penny says "eep!" when you overspend, not "WARNING".
- **Visual system** (in `app/src/theme.ts`): cream `#FFF7F0`, bubblegum `#F27BA0`, butter `#FFD66E`, lilac for bills, mint for savings. Font is Nunito (rounded). Penny is pure SVG (ADR 0002).
- **Stay original.** We take inspiration from the *category*, not from Budget Bestie's cow, name, screenshots or layout. Before spending on brand, **run a trademark/App Store name search for "Cheeky"** (common word; fallbacks: *Penny Pouch*, *Cheeky Pouch*, *Stuffy*).

## 3. Product roadmap

| Phase | Ship | Why it makes money |
|---|---|---|
| **0: done (this repo)** | Expo app with onboarding, envelopes (everyday / bills / savings), payday "stuff" flow, spend/refund log, per-envelope history, rollover, paywall UI, local storage | A demoable core loop |
| **0.2: done** | **UPI auto-log (Android, Cheeky+)**: reads GPay/PhonePe/Paytm/bank payment notifications on-device, de-duplicates them, learns merchant→envelope and auto-files, plus an inbox for unsure ones, Penny spending insights, and ₹/$ currency (ADR 0005) | The headline Plus feature for India. "Pay with GPay, Penny files it" is the hook for ads and the store listing. |
| **1: store-ready (2–3 wks)** | RevenueCat subscriptions (issue #1), payday reminders (local notifications), home-screen **widget** showing an envelope balance, move money between envelopes, CSV/iCloud export, App Store and Play screenshots | Revenue and retention basics. Widgets are the #1 "cute app" retention lever. |
| **2: growth loops (4–6 wks)** | **Monthly Wrapped** share cards, savings-goal jars, **shared budgets** (needs backend), themes and Penny outfits, streaks for logging | Every share is a free ad, and shared budgets double installs per signup |
| **3: retention and expansion** | Paycheck-based budgeting (weekly/biweekly), debt snowball envelopes, Apple Watch quick-log, localisation (UK/CA/AU first), optional Penny sticker pack | International ASO and reduced churn |

## 4. Monetisation

**Model:** freemium plus subscription, with RevenueCat for paywalls and A/B tests.

| Plan | Price | Notes |
|---|---|---|
| Free | $0 | 8 envelopes, full core loop. The free tier is generous on purpose so it drives reviews and word of mouth. |
| **Plus yearly** | **$29.99/yr** with a 7-day trial | Hero plan. Undercuts Goodbudget ($80) and YNAB ($109), and sits under Budget Bestie's $39.99. |
| Plus monthly | $4.99/mo | Anchor that makes yearly look like a deal |
| Lifetime | $59.99 | Captures subscription-haters. Also a good Black Friday and New Year promo. |

- **Paywall moments:** the 9th envelope, a shared budget, themes, Wrapped history, and a soft paywall at the end of onboarding (test with and without).
- **Experiments, in order:** yearly at $29.99 vs $39.99 → trial on or off → onboarding paywall on or off → lifetime visible or hidden.
- Enrol in the **Apple and Google small-business programmes** (15% fee).

**Unit-economics sketch** (assumptions, to be validated in month 1):

| | Conservative | Good |
|---|---|---|
| Install → trial | 8% | 14% |
| Trial → paid | 35% | 50% |
| Net yearly ARPU after 15% fee | $25 | $25 |
| **Revenue per 10K installs** | **$7.0K/yr** | **$17.5K/yr** |

To hit Budget Bestie-level **~$30K/mo** we need ≈ 14K active annual subs. That's roughly **0.5–1.2M cumulative installs** at these rates, or fewer with higher pricing that wins its test. Hitting it requires organic social, not paid ads alone.

## 5. ASO (App Store Optimisation): the main "SEO" for apps

**iOS fields** (lengths checked):

| Field | Value | Chars |
|---|---|---|
| Title (30) | `Cheeky: Cute Budget Planner` | 27 |
| Subtitle (30) | `Cash stuffing envelope budget` | 29 |
| Keywords (100) | `money,tracker,expense,savings,spending,bills,paycheck,sinking,funds,kawaii,girly,piggy,challenge` | 96 |

Rules: don't repeat words already in the title or subtitle; **no competitor brand names** (guideline risk); no "#1/best". Rotate the keyword field monthly based on rankings.

**Google Play:** the title has the same intent. The **short description** (80 chars) is *"Cute cash stuffing envelope budget. Stuff, spend & save with Penny the hamster!"*. Google indexes the full description, so repeat "envelope budget", "cash stuffing", "sinking funds" and "budget planner" naturally 3–5 times each.

**Screenshots** (the real conversion lever): 6 frames, each with one benefit headline in lowercase cute style.
1. "meet penny, your money bestie" 2. "stuff your envelopes on payday" 3. "know exactly what's left" 4. "no bank login. ever." 5. "budget with your bestie" 6. "watch your savings grow". Add an app preview video of the stuff animation.

**Ratings:** use `expo-store-review`, prompted *after* a successful stuff or the 3rd logged spend. Never prompt after an overspend.

**Localisation later:** UK, CA and AU (English variants get separate keyword fields, so more surface area for free).

## 6. Web SEO (feeds ASO and builds an email list)

Landing site at `cheeky.app` (or similar) built with Expo Router web or Astro. Content clusters with high intent and low competition:

| Cluster | Page ideas | Capture |
|---|---|---|
| **Cash stuffing how-to** | "cash stuffing for beginners", "cash stuffing categories list", "biweekly cash stuffing" | free **printable envelope PDFs** in exchange for an email |
| **Sinking funds** | "sinking funds list", "sinking fund calculator" (interactive tool) | calculator → app CTA |
| **Templates** | "envelope budget template", "zero-based budget template" | Google Sheet copy → app CTA |
| **Comparisons** | "Goodbudget alternative", "cute budget apps", "YNAB alternative free" | direct installs |
| **Programmatic** | "how much to budget for groceries for 2 in {city}" | long tail |

Also publish on **Pinterest**, a top traffic source for budgeting printables. Each pin links to a printable, and the printable links to the app.

## 7. Marketing playbook

**Organic social first, because the audience lives there.**
- **Faceless Penny account** (TikTok, IG Reels, YT Shorts, Pinterest): 1–2 posts a day. Formats: "stuff with me ✨ payday edition" screen recordings with ASMR coin sounds; "Penny reacts to your spending"; "no-spend week challenge" series; Wrapped reveals.
- **Founder account:** "I built a cute budgeting app" build-in-public. This format consistently goes viral for indie apps.
- **Creator seeding:** 30–50 **micro creators** in #cashstuffing and #budgetwithme (5K–100K followers). Give them free lifetime Plus, a custom referral code and $50–$300 per video. Spark Ads to boost the winners.
- **Community:** r/budget, r/personalfinance and cash-stuffing Facebook groups, with value-first posts and the free printables. No spam.

**Launch calendar:**
- **January is the budget-app Super Bowl** (New Year's resolutions). Aim for a soft launch mid-December and full push from 26 Dec to 31 Jan. Run a "New Year, full cheeks" challenge.
- Recurring: payday Fridays (1st and 15th), tax-refund season (Feb–Apr), back-to-school (Aug), no-spend November, holiday sinking funds (Sep–Nov).
- **Product Hunt** launch plus Apple "App Store Today" pitch (fill the Apple featuring nomination form; cute mascot apps get featured).

**Paid (only after organic hooks are proven):** Apple Search Ads exact-match on `envelope budget`, `cash stuffing`, `budget planner`, `sinking funds`, then TikTok Spark Ads on proven creator videos. Kill anything with CAC above 0.5× first-year revenue per user.

**Built-in virality:** Wrapped cards and goal-reached cards with a Penny watermark, a "budget with your bestie" invite link, a referral that gives both people a free Plus month, and cute widgets that friends see on lock screens.

## 8. Metrics to track from day 1

| Funnel | Metric | Target (month 3) |
|---|---|---|
| Acquisition | store page → install CVR | 35%+ |
| Activation | finished onboarding **and** first stuff on day 0 | 60% |
| Engagement | logs ≥ 3 spends in week 1 | 40% |
| Retention | D1 / D7 / D30 | 45% / 25% / 12% |
| Revenue | install → trial, trial → paid | 10% / 45% |
| Product health | cold start (p50, mid-range Android) | < 1.5 s (see `docs/PERFORMANCE.md`) |

Tools: PostHog (privacy-friendly, self-host option), RevenueCat charts, App Store Connect / Play Console, and AppFigures or AppTweak for keyword ranks.

## 9. Launch checklist

- [ ] Trademark and name search, then buy the domain and social handles (`@cheekybudget`)
- [ ] RevenueCat plus products in App Store Connect and Play Console
- [ ] Privacy policy and terms (required for subscriptions). Privacy label: Data Not Collected.
- [ ] EAS build and submit (`npx eas-cli@latest build -p all`)
- [ ] 6 screenshots, preview video, keywords per §5
- [ ] Landing page, 5 SEO articles and 3 printables
- [ ] 20 creator DMs sent, 30 days of Penny content scheduled
- [ ] Apple featuring nomination submitted

---

### Sources
- [Budget Bestie, App Store listing](https://apps.apple.com/us/app/budget-bestie/id6460258044)
- [Adapty paywall library: Budget Bestie revenue/download estimate](https://adapty.io/paywall-library/budget-bestie/)
- [SoFi: Cash stuffing (3.5B views, early 2026)](https://www.sofi.com/learn/content/cash-stuffing/)
- [Canstar: TikTok money trends](https://www.canstar.com.au/budgeting/tiktok-money-trends/) · [Tom's Guide: cash stuffing explained](https://www.tomsguide.com/news/what-is-cash-stuffing-tiktoks-budgeting-trend-explained)
- [Goodbudget pricing 2026](https://getfinny.app/blog/goodbudget-pricing-2026) · [YNAB vs Goodbudget pricing](https://www.costbench.com/compare/goodbudget-vs-ynab/) · [YNAB alternatives 2026](https://www.fincomparelab.com/best-tools/best-ynab-alternatives/)
- [AppTweak ASO guide 2026](https://www.apptweak.com/en/aso-blog/beginners-guide-to-app-store-optimization) · [Appradar product page basics](https://appradar.com/app-store-product-page) · [ASO for indie developers](https://studio.adalo.com/blog/aso-for-indie-developers)

---

## Addendum (Dec 2026): India and UPI auto-log

**Why it matters:** UPI is how India pays for almost everything, so manual logging is the biggest drop-off risk there. "Pay with GPay, Penny files it" removes it.

**How we do it legally without a licence** (details in `docs/adr/0005-on-device-upi-autolog.md`):

| Route | Licence? | Status |
|---|---|---|
| Read UPI/bank app **notifications** on-device (Android) | No. Needs Play prominent disclosure, consent, a permissions declaration and DPDP-compliant privacy policy | **Built** (Cheeky+) |
| Read bank **SMS** | Play allows only default SMS apps | Not doing |
| UPI app APIs (GPay/PhonePe) | Not offered to third parties (NPCI) | Not possible |
| **RBI Account Aggregator** | Must be a regulated FIU, plus Sahamati certification and per-fetch fees | Later, once revenue justifies it. Also unlocks iOS. |

**India pricing to test:** ₹99/mo, ₹699/yr (7-day trial), ₹1,499 lifetime. Check local competitor prices before launch.

**India ASO additions:** "UPI expense tracker", "GPay expense tracker", "PhonePe spend tracker", "kharcha", "hisaab". Use them in the Play title and short description, and in localized en-IN / hi-IN listings.

### Sources
- [NPCI UPI API guideline OC-95](https://www.npci.org.in/PDF/npci/upi/circular/2020/OC95-GuidelineonUsageofUPIAPIs.pdf) · [Google Pay UPI Callback API](https://developers.google.com/pay/india/api/psp/callback/overview)
- [Setu: AA licences](https://docs.setu.co/data/account-aggregator/licenses-and-go-live/licenses) · [Setu: FIU go-live](https://docs.setu.co/data/account-aggregator/licenses-and-go-live/go-live)
- [Play SMS & Call Log policy](https://support.google.com/googleplay/android-developer/answer/10208820?hl=en) · [Play prominent disclosure guidance](https://support.google.com/googleplay/android-developer/answer/11150561?hl=en)
- [Android NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService) · [Android 15 sensitive notifications](https://www.androidauthority.com/android-15-sensitive-notifications-3416414)
