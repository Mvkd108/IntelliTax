# 0002: Penny the mascot is drawn in code as SVG

**Status:** Accepted (recovered from comments in `app/src/components/Penny.tsx`)

## Context
The mascot shows up at every size, from the app icon and onboarding to 74px chat bubbles. It also needs moods (`happy`, `stuffed`, `worried`) that react to budget state.

## Decision
Penny is a `react-native-svg` component built from primitive shapes with a `mood` prop. There are no raster mascot assets in the app bundle.

## Consequences
- Crisp at any density, a few KB of JS instead of PNG sets, and new moods or outfits are a code change.
- App icon and store art get rendered *from* this component, so brand art can't drift from the in-app character.
- Complex illustration (seasonal outfits, Lottie animations) may later need a designer pipeline. Add it as a new ADR.
