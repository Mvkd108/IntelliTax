import { router, useLocalSearchParams } from 'expo-router';
import { useState } from 'react';
import { TextInput, View } from 'react-native';
import { Screen } from '../components/Screen';
import { Button, Chip, Field, T } from '../components/ui';
import { currencySymbol, money, parseMoney } from '../format';
import { useStore } from '../store';
import { colors, font, kindMeta } from '../theme';

export default function Add() {
  const params = useLocalSearchParams<{ envelope?: string }>();
  const { envelopes, spend, refund, balanceOf } = useStore();
  const [amount, setAmount] = useState('');
  const [note, setNote] = useState('');
  const [mode, setMode] = useState<'spend' | 'refund'>('spend');
  const [envId, setEnvId] = useState(params.envelope ?? envelopes[0]?.id);
  const cents = parseMoney(amount);
  const env = envelopes.find((e) => e.id === envId);

  const save = () => {
    if (!cents || !env) return;
    (mode === 'spend' ? spend : refund)(env.id, cents, note.trim());
    router.back();
  };

  return (
    <Screen close title={mode === 'spend' ? 'log a spend' : 'money back'} footer={<Button label="save" onPress={save} disabled={!cents || !env} />}>
      <View style={{ flexDirection: 'row', gap: 8 }}>
        <Chip label="💸 spent" active={mode === 'spend'} onPress={() => setMode('spend')} />
        <Chip label="↩️ refund" active={mode === 'refund'} onPress={() => setMode('refund')} color={colors.mint} soft={colors.mintSoft} />
      </View>
      <View style={{ alignItems: 'center', paddingVertical: 10 }}>
        <TextInput
          autoFocus
          value={amount}
          onChangeText={setAmount}
          placeholder={`${currencySymbol()}0`}
          placeholderTextColor="#E7C9D3"
          keyboardType="decimal-pad"
          accessibilityLabel="amount"
          style={{ fontFamily: font.black, fontSize: 52, color: colors.pinkDeep, textAlign: 'center', minWidth: 200 }}
        />
        {env && cents ? (
          <T size={13} color={colors.inkSoft}>
            {env.name} will have {money(balanceOf(env.id) + (mode === 'spend' ? -cents : cents))} left
          </T>
        ) : null}
      </View>
      <Field label="what was it?" value={note} onChangeText={setNote} placeholder="trader bob's, matcha, etc." returnKeyType="done" onSubmitEditing={save} />
      <T weight="bold" size={13} color={colors.inkSoft}>from which envelope?</T>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 8 }}>
        {envelopes.map((e) => (
          <Chip
            key={e.id}
            label={`${e.emoji} ${e.name}`}
            active={e.id === envId}
            onPress={() => setEnvId(e.id)}
            color={kindMeta[e.kind].ink}
            soft={kindMeta[e.kind].soft}
          />
        ))}
      </View>
    </Screen>
  );
}
