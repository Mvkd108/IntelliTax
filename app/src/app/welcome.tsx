import { router } from 'expo-router';
import { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Penny, PennyMood } from '../components/Penny';
import { Button, Chip, T } from '../components/ui';
import { useStore } from '../store';
import { colors } from '../theme';

const SLIDES: { title: string; body: string; mood: PennyMood }[] = [
  { title: 'meet penny 🐹', body: 'your tiny money bestie. she stuffs her cheeks, you stuff your envelopes.', mood: 'happy' },
  { title: 'give every dollar a home', body: 'on payday, stuff money into envelopes: groceries, rent, fun money, savings.', mood: 'stuffed' },
  { title: 'spend from the envelope', body: "log a purchase in two taps. when an envelope's empty, that's your sign to pause.", mood: 'worried' },
  { title: 'no bank login needed', body: 'cheeky never asks for your bank password. your budget lives on your phone.', mood: 'happy' },
];

export default function Welcome() {
  const [i, setI] = useState(0);
  const { finishOnboarding, currency, setCurrencyPref } = useStore();
  const slide = SLIDES[i];
  const last = i === SLIDES.length - 1;
  return (
    <SafeAreaView style={styles.wrap}>
      <View style={styles.center}>
        <View style={styles.halo}>
          <Penny size={190} mood={slide.mood} />
        </View>
        <T weight="black" size={30} style={{ textAlign: 'center' }}>{slide.title}</T>
        <T size={17} color={colors.inkSoft} style={{ textAlign: 'center', lineHeight: 24 }}>{slide.body}</T>
        {last && (
          <View style={styles.currency}>
            <Chip label="₹ rupees" active={currency === 'INR'} onPress={() => setCurrencyPref('INR')} />
            <Chip label="$ dollars" active={currency === 'USD'} onPress={() => setCurrencyPref('USD')} />
          </View>
        )}
      </View>
      <View style={styles.dots}>
        {SLIDES.map((_, k) => (
          <View key={k} style={[styles.dot, k === i && styles.dotOn]} />
        ))}
      </View>
      <Button
        label={last ? "let's go!" : 'next'}
        onPress={() => {
          if (!last) return setI(i + 1);
          finishOnboarding();
          router.replace('/');
        }}
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  wrap: { flex: 1, backgroundColor: colors.bg, padding: 24, gap: 20 },
  center: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 14, paddingHorizontal: 8 },
  halo: { width: 250, height: 250, borderRadius: 125, backgroundColor: colors.pinkSoft, alignItems: 'center', justifyContent: 'center', marginBottom: 12 },
  currency: { flexDirection: 'row', gap: 10, marginTop: 8 },
  dots: { flexDirection: 'row', justifyContent: 'center', gap: 8 },
  dot: { width: 8, height: 8, borderRadius: 4, backgroundColor: colors.line },
  dotOn: { width: 24, backgroundColor: colors.pink },
});
