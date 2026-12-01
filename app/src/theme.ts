export const colors = {
  bg: '#FFF7F0',
  card: '#FFFFFF',
  ink: '#4A2C3A',
  inkSoft: '#8C6A78',
  line: '#F3E3E6',
  pink: '#F27BA0',
  pinkDeep: '#D9577F',
  pinkSoft: '#FDE3EC',
  butter: '#FFD66E',
  butterSoft: '#FFF3CF',
  lilac: '#B9A3F5',
  lilacSoft: '#EEE8FF',
  mint: '#7FD6B3',
  mintSoft: '#DDF6EB',
  danger: '#E5566B',
};

export type EnvelopeKind = 'variable' | 'fixed' | 'savings';

export const kindMeta: Record<
  EnvelopeKind,
  { label: string; blurb: string; color: string; soft: string; ink: string }
> = {
  variable: { label: 'everyday envelopes', blurb: 'groceries, coffee, fun', color: colors.pink, soft: colors.pinkSoft, ink: colors.pinkDeep },
  fixed: { label: 'bills envelopes', blurb: 'rent, phone, subscriptions', color: colors.lilac, soft: colors.lilacSoft, ink: '#7A5BD6' },
  savings: { label: 'savings stash', blurb: 'trips, treats, emergency', color: colors.mint, soft: colors.mintSoft, ink: '#3FA37E' },
};

export const font = {
  regular: 'Nunito_500Medium',
  bold: 'Nunito_700Bold',
  black: 'Nunito_900Black',
};

export const radius = { sm: 12, md: 18, lg: 26, pill: 999 };
