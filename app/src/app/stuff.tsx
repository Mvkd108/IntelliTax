import { router } from 'expo-router';
import { useState } from 'react';
import { StyleSheet, TextInput, View } from 'react-native';
import { Penny } from '../components/Penny';
import { Screen } from '../components/Screen';
import { Button, Card, T } from '../components/ui';
import { currencySymbol, money, parseMoney } from '../format';
import { useStore } from '../store';
import { colors, font, kindMeta } from '../theme';

export default function Stuff() {
  const { envelopes, stuffAll } = useStore();
  const [amounts, setAmounts] = useState<Record<string, string>>(() =>
    Object.fromEntries(envelopes.map((e) => [e.id, (e.budget / 100).toFixed(2)])),
  );
  const cents = Object.fromEntries(Object.entries(amounts).map(([k, v]) => [k, parseMoney(v) ?? 0]));
  const total = Object.values(cents).reduce((s, n) => s + n, 0);

  return (
    <Screen
      close
      title="payday! stuff time"
      footer={
        <Button
          label={`stuff ${money(total)} 💰`}
          disabled={total <= 0}
          onPress={() => {
            stuffAll(cents);
            router.back();
          }}
        />
      }
    >
      <View style={{ alignItems: 'center' }}>
        <Penny size={110} mood="stuffed" />
        <T size={14} color={colors.inkSoft} style={{ textAlign: 'center', marginTop: 6 }}>
          decide how much goes in each envelope. leftovers roll over automatically.
        </T>
      </View>
      <Card style={{ gap: 4, paddingVertical: 8 }}>
        {envelopes.map((e) => (
          <View key={e.id} style={styles.row}>
            <View style={[styles.icon, { backgroundColor: kindMeta[e.kind].soft }]}>
              <T size={16}>{e.emoji}</T>
            </View>
            <T weight="bold" style={{ flex: 1 }} numberOfLines={1}>{e.name}</T>
            <T weight="black" color={colors.inkSoft}>{currencySymbol()}</T>
            <TextInput
              value={amounts[e.id]}
              onChangeText={(v) => setAmounts((a) => ({ ...a, [e.id]: v }))}
              keyboardType="decimal-pad"
              accessibilityLabel={`${e.name} amount`}
              selectTextOnFocus
              style={styles.input}
            />
          </View>
        ))}
      </Card>
    </Screen>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: 10, paddingVertical: 8, borderBottomWidth: 1, borderBottomColor: colors.line },
  icon: { width: 34, height: 34, borderRadius: 10, alignItems: 'center', justifyContent: 'center' },
  input: { fontFamily: font.black, fontSize: 17, color: colors.ink, minWidth: 80, textAlign: 'right', backgroundColor: colors.bg, borderRadius: 10, paddingHorizontal: 10, paddingVertical: 6 },
});
