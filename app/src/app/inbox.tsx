import { View } from 'react-native';
import { suggestEnvelope } from '../autolog/learn';
import { appLabel } from '../autolog/sources';
import { Penny } from '../components/Penny';
import { Screen } from '../components/Screen';
import { Button, Card, Chip, T } from '../components/ui';
import { dayLabel, money } from '../format';
import { useStore } from '../store';
import { colors, kindMeta } from '../theme';

export default function Inbox() {
  const { inbox, envelopes, memory, fileInbox, dismissInbox } = useStore();

  if (!inbox.length) {
    return (
      <Screen close title="payment inbox">
        <View style={{ alignItems: 'center', gap: 10, marginTop: 30 }}>
          <Penny size={120} mood="stuffed" />
          <T weight="black" size={20}>all sorted!</T>
          <T color={colors.inkSoft} style={{ textAlign: 'center' }}>new UPI payments will land here until penny learns where they go.</T>
        </View>
      </Screen>
    );
  }

  return (
    <Screen close title={`${inbox.length} to sort`}>
      <T size={13} color={colors.inkSoft}>{"tap an envelope. penny remembers, so next time she'll file it for you ✨"}</T>
      {inbox.map((p) => {
        const suggestion = suggestEnvelope(memory, p.merchantKey, envelopes);
        const ordered = suggestion ? [...envelopes].sort((a, b) => Number(b.id === suggestion.envelopeId) - Number(a.id === suggestion.envelopeId)) : envelopes;
        return (
          <Card key={p.id} style={{ gap: 12 }}>
            <View style={{ flexDirection: 'row', alignItems: 'baseline', gap: 8 }}>
              <T weight="black" size={18} style={{ flex: 1 }} numberOfLines={1}>{p.merchant}</T>
              <T weight="black" size={18} color={p.direction === 'refund' ? '#3FA37E' : colors.pinkDeep}>
                {money(p.direction === 'refund' ? p.amount : -p.amount, { sign: true })}
              </T>
            </View>
            <T size={12} color={colors.inkSoft}>
              {appLabel(p.packageName)} · {dayLabel(new Date(p.postedAt).toISOString())}
              {suggestion ? ' · penny suggests the first one' : ''}
            </T>
            <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 8 }}>
              {ordered.map((e) => (
                <Chip
                  key={e.id}
                  label={`${e.emoji} ${e.name}`}
                  active={e.id === suggestion?.envelopeId}
                  onPress={() => fileInbox(p.id, e.id)}
                  color={kindMeta[e.kind].ink}
                  soft={kindMeta[e.kind].soft}
                />
              ))}
            </View>
            <Button variant="ghost" label="not a spend, skip it" onPress={() => dismissInbox(p.id)} style={{ height: 36 }} />
          </Card>
        );
      })}
    </Screen>
  );
}
