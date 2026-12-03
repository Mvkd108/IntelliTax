import { router } from 'expo-router';
import { useState } from 'react';
import { View } from 'react-native';
import { Screen } from '../components/Screen';
import { Button, Chip, Field, T } from '../components/ui';
import { currencySymbol, parseMoney } from '../format';
import { useStore } from '../store';
import { colors, EnvelopeKind, kindMeta } from '../theme';

const EMOJIS = ['🧺', '🍜', '☕️', '🎀', '🚗', '⛽️', '🐶', '💅', '🎮', '👶', '🏠', '📱', '💡', '📺', '🏋️', '✈️', '🎁', '☔️', '🌷', '🎓'];

export default function NewEnvelope() {
  const { addEnvelope } = useStore();
  const [name, setName] = useState('');
  const [budget, setBudget] = useState('');
  const [emoji, setEmoji] = useState(EMOJIS[0]);
  const [kind, setKind] = useState<EnvelopeKind>('variable');
  const cents = parseMoney(budget);
  const ok = name.trim().length > 0 && cents !== null;

  return (
    <Screen
      close
      title="new envelope"
      footer={
        <Button
          label="make it!"
          disabled={!ok}
          onPress={() => {
            if (!ok) return;
            router.replace(addEnvelope({ name: name.trim().toLowerCase(), emoji, kind, budget: cents! }) ? '/' : '/plus');
          }}
        />
      }
    >
      <Field label="name" value={name} onChangeText={setName} placeholder="boba fund" autoFocus maxLength={24} />
      <Field label="stuff this much each payday" value={budget} onChangeText={setBudget} placeholder={`${currencySymbol()}500`} keyboardType="decimal-pad" />
      <T weight="bold" size={13} color={colors.inkSoft}>type</T>
      <View style={{ flexDirection: 'row', gap: 8, flexWrap: 'wrap' }}>
        {(Object.keys(kindMeta) as EnvelopeKind[]).map((k) => (
          <Chip key={k} label={k} active={kind === k} onPress={() => setKind(k)} color={kindMeta[k].ink} soft={kindMeta[k].soft} />
        ))}
      </View>
      <T size={13} color={colors.inkSoft}>{kindMeta[kind].blurb}</T>
      <T weight="bold" size={13} color={colors.inkSoft}>icon</T>
      <View style={{ flexDirection: 'row', gap: 8, flexWrap: 'wrap' }}>
        {EMOJIS.map((e) => (
          <Chip key={e} label={e} active={emoji === e} onPress={() => setEmoji(e)} />
        ))}
      </View>
    </Screen>
  );
}
