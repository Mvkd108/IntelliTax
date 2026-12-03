import { router, useLocalSearchParams } from 'expo-router';
import { Alert, Platform, Pressable, StyleSheet, View } from 'react-native';
import { Screen } from '../../components/Screen';
import { Button, Card, Progress, T } from '../../components/ui';
import { dayLabel, money } from '../../format';
import { Txn, useStore } from '../../store';
import { colors, kindMeta } from '../../theme';

function confirm(msg: string, onYes: () => void) {
  if (Platform.OS === 'web') {
    if (globalThis.confirm?.(msg)) onYes();
    return;
  }
  Alert.alert(msg, undefined, [{ text: 'cancel', style: 'cancel' }, { text: 'delete', style: 'destructive', onPress: onYes }]);
}

export default function EnvelopeDetail() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const { envelopes, txns, balanceOf, deleteEnvelope, deleteTxn } = useStore();
  const env = envelopes.find((e) => e.id === id);
  if (!env) {
    return (
      <Screen back title="not found">
        <T>this envelope has gone missing 🥲</T>
      </Screen>
    );
  }
  const meta = kindMeta[env.kind];
  const balance = balanceOf(env.id);
  const mine = txns.filter((t) => t.envelopeId === env.id);
  const groups = new Map<string, Txn[]>();
  for (const t of mine) {
    const k = dayLabel(t.date);
    groups.set(k, [...(groups.get(k) ?? []), t]);
  }

  return (
    <Screen
      back
      title={`${env.emoji}  ${env.name}`}
      footer={<Button label={`+ spend from ${env.name}`} onPress={() => router.push({ pathname: '/add', params: { envelope: env.id } })} />}
    >
      <Card style={{ gap: 10 }}>
        <T size={13} weight="bold" color={meta.ink}>{env.kind} envelope</T>
        <T weight="black" size={32} color={balance < 0 ? colors.danger : colors.ink}>
          {money(balance)} <T weight="bold" size={16} color={colors.inkSoft}>left</T>
        </T>
        <Progress value={env.budget ? balance / env.budget : 0} color={balance < 0 ? colors.danger : meta.color} track={meta.soft} />
        <T size={13} color={colors.inkSoft}>{money(env.budget)} gets stuffed each payday</T>
      </Card>

      {mine.length === 0 && (
        <T color={colors.inkSoft} style={{ textAlign: 'center', marginTop: 12 }}>no activity yet. stuff it or spend from it!</T>
      )}
      {[...groups.entries()].map(([day, list]) => (
        <View key={day} style={{ gap: 8 }}>
          <T weight="bold" size={12} color={colors.inkSoft}>{day}</T>
          {list.map((t) => (
            <Pressable key={t.id} onLongPress={() => confirm('delete this entry?', () => deleteTxn(t.id))} style={styles.row}>
              <View style={[styles.icon, { backgroundColor: t.amount > 0 ? colors.mintSoft : meta.soft }]}>
                <T size={16}>{t.kind === 'stuff' ? '💰' : t.kind === 'refund' ? '↩️' : env.emoji}</T>
              </View>
              <T weight="bold" style={{ flex: 1 }} numberOfLines={1}>
                {t.note || env.name}
                {t.source === 'auto' ? <T size={12} color={colors.inkSoft}>  ⚡️ auto</T> : null}
              </T>
              <T weight="black" color={t.amount > 0 ? '#3FA37E' : colors.ink}>{money(t.amount, { sign: true })}</T>
            </Pressable>
          ))}
        </View>
      ))}
      {mine.length > 0 && <T size={12} color={colors.inkSoft} style={{ textAlign: 'center' }}>long-press an entry to delete it</T>}

      <Button
        variant="ghost"
        label="delete envelope"
        onPress={() =>
          confirm(`delete "${env.name}" and its history?`, () => {
            deleteEnvelope(env.id);
            router.back();
          })
        }
      />
    </Screen>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, backgroundColor: '#fff', borderRadius: 16, padding: 10 },
  icon: { width: 36, height: 36, borderRadius: 11, alignItems: 'center', justifyContent: 'center' },
});
