import { Pressable, StyleSheet, View } from 'react-native';
import { money } from '../format';
import type { Envelope } from '../store';
import { colors, kindMeta, radius } from '../theme';
import { Progress, T, tap } from './ui';

export function EnvelopeTile({ envelope, balance, onPress }: { envelope: Envelope; balance: number; onPress: () => void }) {
  const meta = kindMeta[envelope.kind];
  const over = balance < 0;
  const fill = envelope.budget > 0 ? balance / envelope.budget : 0;
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={`${envelope.name}, ${money(balance)} left`}
      onPress={() => {
        tap();
        onPress();
      }}
      style={({ pressed }) => [styles.tile, { backgroundColor: meta.soft, transform: [{ scale: pressed ? 0.97 : 1 }] }]}
    >
      <View style={styles.row}>
        <View style={styles.emoji}>
          <T size={20}>{envelope.emoji}</T>
        </View>
        <View style={{ flex: 1 }}>
          <T weight="bold" size={14} numberOfLines={1}>
            {envelope.name}
          </T>
          <T weight="black" size={16} color={over ? colors.danger : colors.ink}>
            {money(balance)}
          </T>
        </View>
      </View>
      <Progress value={fill} color={over ? colors.danger : meta.color} track="#ffffffaa" height={6} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  tile: {
    flexBasis: '47%',
    flexGrow: 1,
    borderRadius: radius.md,
    padding: 12,
    gap: 10,
  },
  row: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  emoji: {
    width: 38,
    height: 38,
    borderRadius: 12,
    backgroundColor: '#fff',
    alignItems: 'center',
    justifyContent: 'center',
  },
});
