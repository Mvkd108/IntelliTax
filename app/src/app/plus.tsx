import { router } from 'expo-router';
import { useState } from 'react';
import { Pressable, StyleSheet, View } from 'react-native';
import { Penny } from '../components/Penny';
import { Screen } from '../components/Screen';
import { Button, T } from '../components/ui';
import { FREE_ENVELOPE_LIMIT, useStore } from '../store';
import { colors } from '../theme';

const PERKS = [
  ['⚡️', 'auto-log UPI payments', 'penny files GPay & PhonePe spends for you (android)'],
  ['♾️', 'unlimited envelopes', `free plan includes ${FREE_ENVELOPE_LIMIT}`],
  ['👯', 'budget with your bestie', 'share envelopes with a partner or roomie'],
  ['🎯', 'savings goals', 'watch penny fill a jar for your trip'],
  ['🎨', 'cute themes + icons', 'strawberry milk, matcha, midnight'],
  ['📊', 'monthly wrapped', 'shareable spending recap'],
];

const PLANS = [
  { id: 'yearly', label: 'yearly', price: '$29.99/yr', sub: '7 days free, then $2.50/mo', badge: 'best value' },
  { id: 'monthly', label: 'monthly', price: '$4.99/mo', sub: 'cancel anytime' },
  { id: 'lifetime', label: 'lifetime', price: '$59.99', sub: 'pay once, yours forever' },
];

export default function Plus() {
  const { plus, setPlus } = useStore();
  const [plan, setPlan] = useState('yearly');
  return (
    <Screen
      close
      footer={
        <View style={{ gap: 6 }}>
          <Button
            label={plus ? 'you have plus ✨' : plan === 'yearly' ? 'start free trial' : 'continue'}
            disabled={plus}
            onPress={() => {
              setPlus(true);
              router.back();
            }}
          />
          <T size={11} color={colors.inkSoft} style={{ textAlign: 'center' }}>restore purchases · terms · privacy</T>
        </View>
      }
    >
      <View style={{ alignItems: 'center', gap: 6 }}>
        <Penny size={120} mood="stuffed" />
        <T weight="black" size={28}>cheeky<T weight="black" size={28} color={colors.pink}>+</T></T>
        <T color={colors.inkSoft}>fuller cheeks, fuller savings</T>
      </View>
      <View style={{ gap: 12 }}>
        {PERKS.map(([icon, title, sub]) => (
          <View key={title} style={{ flexDirection: 'row', gap: 12, alignItems: 'center' }}>
            <T size={22}>{icon}</T>
            <View style={{ flex: 1 }}>
              <T weight="bold">{title}</T>
              <T size={13} color={colors.inkSoft}>{sub}</T>
            </View>
          </View>
        ))}
      </View>
      <View style={{ gap: 10 }}>
        {PLANS.map((p) => (
          <Pressable key={p.id} onPress={() => setPlan(p.id)} style={[styles.plan, plan === p.id && styles.planOn]}>
            <View style={{ flex: 1 }}>
              <T weight="black">{p.label}</T>
              <T size={12} color={colors.inkSoft}>{p.sub}</T>
            </View>
            {p.badge && (
              <View style={styles.badge}>
                <T weight="black" size={11}>{p.badge}</T>
              </View>
            )}
            <T weight="black">{p.price}</T>
          </Pressable>
        ))}
      </View>
    </Screen>
  );
}

const styles = StyleSheet.create({
  plan: { flexDirection: 'row', alignItems: 'center', gap: 10, padding: 14, borderRadius: 18, borderWidth: 2, borderColor: colors.line, backgroundColor: '#fff' },
  planOn: { borderColor: colors.pink, backgroundColor: colors.pinkSoft },
  badge: { backgroundColor: colors.butter, paddingHorizontal: 8, paddingVertical: 3, borderRadius: 999 },
});
