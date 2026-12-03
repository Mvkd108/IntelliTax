import { Redirect, router } from 'expo-router';
import { Pressable, StyleSheet, View } from 'react-native';
import { EnvelopeTile } from '../components/EnvelopeTile';
import { Penny } from '../components/Penny';
import { Screen } from '../components/Screen';
import { Button, Card, Progress, T, tap } from '../components/ui';
import { spendingInsights } from '../autolog/insights';
import { dayLabel, money } from '../format';
import { useStore } from '../store';
import { colors, EnvelopeKind, kindMeta } from '../theme';

const KINDS: EnvelopeKind[] = ['variable', 'fixed', 'savings'];

export default function Home() {
  const store = useStore();
  if (!store.onboarded) return <Redirect href="/welcome" />;

  const { envelopes, txns, lastStuffedAt, balanceOf } = store;
  const since = lastStuffedAt ? new Date(lastStuffedAt).getTime() : 0;
  const recent = txns.filter((t) => new Date(t.date).getTime() >= since);
  const spent = -recent.filter((t) => t.kind === 'spend').reduce((s, t) => s + t.amount, 0);
  const stuffed = recent.filter((t) => t.kind === 'stuff').reduce((s, t) => s + t.amount, 0);
  const overspent = envelopes.filter((e) => balanceOf(e.id) < 0);
  const mood = overspent.length ? 'worried' : stuffed > 0 && spent < stuffed * 0.5 ? 'stuffed' : 'happy';

  const insights = spendingInsights(txns, envelopes);
  const insight = insights.length ? insights[new Date().getDate() % insights.length] : null;
  const greeting = !lastStuffedAt
    ? "hi! i'm penny. let's stuff your envelopes 💰"
    : overspent.length
      ? `eep! ${overspent[0].name} went over. move some money?`
      : (insight ?? 'cheeks full, budget happy ✨');

  return (
    <View style={{ flex: 1 }}>
      <Screen
        title="cheeky"
        right={
          <View style={{ flexDirection: 'row', gap: 8, alignItems: 'center' }}>
            <Pressable accessibilityRole="button" accessibilityLabel="Cheeky Plus" onPress={() => router.push('/plus')} style={styles.plusPill}>
              <T weight="black" size={13} color={colors.ink}>{store.plus ? '★ plus' : '✨ get plus'}</T>
            </Pressable>
            <Pressable accessibilityRole="button" accessibilityLabel="settings" onPress={() => router.push('/settings')} style={styles.gear}>
              <T size={18}>⚙️</T>
            </Pressable>
          </View>
        }
      >
        <View style={styles.penny}>
          <Penny size={74} mood={mood} />
          <View style={styles.bubble}>
            <T weight="bold" size={14}>{greeting}</T>
          </View>
        </View>

        {store.inbox.length > 0 && (
          <Pressable accessibilityRole="button" onPress={() => router.push('/inbox')} style={styles.inboxBanner}>
            <T size={20}>⚡️</T>
            <T weight="bold" style={{ flex: 1 }}>
              penny caught {store.inbox.length} payment{store.inbox.length === 1 ? '' : 's'}. sort them?
            </T>
            <T weight="black" color={colors.pinkDeep}>›</T>
          </Pressable>
        )}

        <Card style={{ gap: 10 }}>
          <T weight="black" size={26} color={colors.pinkDeep}>
            {money(spent)} <T weight="bold" size={16} color={colors.pinkDeep}>spent</T>
          </T>
          <T size={13} color={colors.inkSoft}>
            {lastStuffedAt ? `since you last stuffed, ${dayLabel(lastStuffedAt)}` : 'stuff your envelopes to start the month'}
          </T>
          <Progress value={stuffed ? spent / stuffed : 0} />
          {!lastStuffedAt && <Button label="stuff my envelopes" onPress={() => router.push('/stuff')} style={{ marginTop: 6 }} />}
        </Card>

        {KINDS.map((kind) => {
          const list = envelopes.filter((e) => e.kind === kind);
          if (!list.length) return null;
          const total = list.reduce((s, e) => s + balanceOf(e.id), 0);
          return (
            <View key={kind} style={{ gap: 10 }}>
              <View style={styles.sectionHead}>
                <T weight="black" size={16} color={kindMeta[kind].ink}>
                  {kindMeta[kind].label}
                </T>
                <T weight="bold" size={14} color={colors.inkSoft}>{money(total)}</T>
              </View>
              <View style={styles.grid}>
                {list.map((e) => (
                  <EnvelopeTile key={e.id} envelope={e} balance={balanceOf(e.id)} onPress={() => router.push(`/envelope/${e.id}`)} />
                ))}
              </View>
            </View>
          );
        })}

        <View style={{ flexDirection: 'row', gap: 10 }}>
          <Button variant="soft" label="+ envelope" onPress={() => router.push(store.canAddEnvelope ? '/new-envelope' : '/plus')} style={{ flex: 1 }} />
          {lastStuffedAt && <Button variant="soft" label="💰 stuff" onPress={() => router.push('/stuff')} style={{ flex: 1 }} />}
        </View>
      </Screen>

      <Pressable
        accessibilityRole="button"
        accessibilityLabel="add expense"
        onPress={() => {
          tap();
          router.push('/add');
        }}
        style={({ pressed }) => [styles.fab, { transform: [{ scale: pressed ? 0.92 : 1 }] }]}
      >
        <T weight="black" size={32} color="#fff" style={{ marginTop: -3 }}>+</T>
      </Pressable>
    </View>
  );
}

const styles = StyleSheet.create({
  penny: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  bubble: {
    flex: 1,
    backgroundColor: colors.butterSoft,
    borderRadius: 18,
    borderBottomLeftRadius: 4,
    padding: 12,
  },
  gear: { width: 36, height: 36, borderRadius: 18, backgroundColor: colors.pinkSoft, alignItems: 'center', justifyContent: 'center' },
  inboxBanner: { flexDirection: 'row', alignItems: 'center', gap: 10, backgroundColor: colors.lilacSoft, borderRadius: 18, padding: 14 },
  plusPill: { backgroundColor: colors.butter, paddingHorizontal: 12, paddingVertical: 7, borderRadius: 999 },
  sectionHead: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'baseline' },
  grid: { flexDirection: 'row', flexWrap: 'wrap', gap: 10 },
  fab: {
    position: 'absolute',
    right: 22,
    bottom: 34,
    width: 64,
    height: 64,
    borderRadius: 32,
    backgroundColor: colors.pink,
    alignItems: 'center',
    justifyContent: 'center',
    shadowColor: colors.pinkDeep,
    shadowOpacity: 0.4,
    shadowRadius: 14,
    shadowOffset: { width: 0, height: 8 },
    elevation: 6,
  },
});
