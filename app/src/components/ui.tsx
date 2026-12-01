import * as Haptics from 'expo-haptics';
import { ReactNode } from 'react';
import { Platform, Pressable, StyleProp, StyleSheet, Text, TextInput, TextInputProps, TextStyle, View, ViewStyle } from 'react-native';
import { colors, font, radius } from '../theme';

export function tap() {
  if (Platform.OS !== 'web') Haptics.selectionAsync().catch(() => {});
}

export function T({
  children,
  style,
  weight = 'regular',
  size = 15,
  color = colors.ink,
  numberOfLines,
}: {
  children: ReactNode;
  style?: StyleProp<TextStyle>;
  weight?: keyof typeof font;
  size?: number;
  color?: string;
  numberOfLines?: number;
}) {
  return (
    <Text numberOfLines={numberOfLines} style={[{ fontFamily: font[weight], fontSize: size, color }, style]}>
      {children}
    </Text>
  );
}

export function Card({ children, style }: { children: ReactNode; style?: StyleProp<ViewStyle> }) {
  return <View style={[styles.card, style]}>{children}</View>;
}

export function Button({
  label,
  onPress,
  variant = 'primary',
  disabled,
  style,
}: {
  label: string;
  onPress: () => void;
  variant?: 'primary' | 'soft' | 'ghost';
  disabled?: boolean;
  style?: StyleProp<ViewStyle>;
}) {
  const bg = variant === 'primary' ? colors.pink : variant === 'soft' ? colors.pinkSoft : 'transparent';
  const fg = variant === 'primary' ? '#fff' : colors.pinkDeep;
  return (
    <Pressable
      accessibilityRole="button"
      disabled={disabled}
      onPress={() => {
        tap();
        onPress();
      }}
      style={({ pressed }) => [
        styles.button,
        { backgroundColor: bg, opacity: disabled ? 0.45 : pressed ? 0.85 : 1, transform: [{ scale: pressed ? 0.98 : 1 }] },
        variant === 'primary' && styles.buttonShadow,
        style,
      ]}
    >
      <T weight="black" size={16} color={fg}>
        {label}
      </T>
    </Pressable>
  );
}

export function Progress({ value, color = colors.pink, track = colors.pinkSoft, height = 10 }: { value: number; color?: string; track?: string; height?: number }) {
  const pct = Math.max(0, Math.min(1, value));
  return (
    <View style={{ height, borderRadius: height, backgroundColor: track, overflow: 'hidden' }}>
      <View style={{ width: `${pct * 100}%`, height: '100%', borderRadius: height, backgroundColor: color }} />
    </View>
  );
}

export function Field(props: TextInputProps & { label: string }) {
  const { label, style, ...rest } = props;
  return (
    <View style={{ gap: 6 }}>
      <T weight="bold" size={13} color={colors.inkSoft}>
        {label}
      </T>
      <TextInput placeholderTextColor="#C7AEB8" style={[styles.input, style]} {...rest} />
    </View>
  );
}

export function Chip({ label, active, onPress, color = colors.pink, soft = colors.pinkSoft }: { label: string; active: boolean; onPress: () => void; color?: string; soft?: string }) {
  return (
    <Pressable
      onPress={() => {
        tap();
        onPress();
      }}
      style={[styles.chip, { backgroundColor: active ? color : soft }]}
    >
      <T weight="bold" size={14} color={active ? '#fff' : colors.ink}>
        {label}
      </T>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    backgroundColor: colors.card,
    borderRadius: radius.lg,
    padding: 18,
    shadowColor: '#C9708E',
    shadowOpacity: 0.12,
    shadowRadius: 16,
    shadowOffset: { width: 0, height: 6 },
    elevation: 3,
  },
  button: {
    height: 54,
    borderRadius: radius.pill,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 22,
  },
  buttonShadow: {
    shadowColor: colors.pinkDeep,
    shadowOpacity: 0.3,
    shadowRadius: 12,
    shadowOffset: { width: 0, height: 6 },
    elevation: 4,
  },
  input: {
    backgroundColor: '#fff',
    borderRadius: radius.md,
    borderWidth: 2,
    borderColor: colors.line,
    paddingHorizontal: 16,
    height: 52,
    fontFamily: font.bold,
    fontSize: 17,
    color: colors.ink,
  },
  chip: {
    paddingHorizontal: 14,
    paddingVertical: 9,
    borderRadius: radius.pill,
  },
});
