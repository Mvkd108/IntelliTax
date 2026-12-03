import { router } from 'expo-router';
import { View } from 'react-native';
import { PAYMENT_APPS } from '../autolog/sources';
import { autologSupported, useAutologAccess } from '../autolog/useAutolog';
import { Penny } from '../components/Penny';
import { Screen } from '../components/Screen';
import { Button, Card, T } from '../components/ui';
import { useStore } from '../store';
import { colors } from '../theme';

const POINTS = [
  ['👀', 'what penny reads', 'only payment notifications from the UPI and bank apps listed below: amount, who you paid, and when.'],
  ['🙈', 'what she ignores', 'everything else: chats, SMS, OTPs, emails, and notifications from any other app.'],
  ['📱', 'where it goes', 'nowhere. it stays on this phone. no bank login, no servers, never sold or shared.'],
  ['🧠', 'how she learns', "when you put a payment in an envelope, she remembers the shop and files it herself next time."],
  ['✋', 'turning it off', 'switch it off here or in android settings → notification access, any time.'],
] as const;

function Unsupported() {
  return (
    <Screen close title="auto-log">
      <View style={{ alignItems: 'center', gap: 10 }}>
        <Penny size={110} mood="worried" />
        <T weight="black" size={20}>android only (for now)</T>
        <T color={colors.inkSoft} style={{ textAlign: 'center' }}>
          {"iPhones don't let apps read other apps' notifications. keep logging with the + button. it takes two taps!"}
        </T>
      </View>
    </Screen>
  );
}

export default function Autolog() {
  const { autolog, setAutolog, plus } = useStore();
  const { granted, requestAccess } = useAutologAccess();
  if (!autologSupported) return <Unsupported />;

  const turnOn = () => {
    if (!plus) return router.push('/plus');
    setAutolog(true);
    if (!granted) requestAccess();
  };

  const footer = autolog ? (
    <View style={{ gap: 8 }}>
      {!granted && <Button label="give notification access" onPress={requestAccess} />}
      <Button variant="ghost" label="turn auto-log off" onPress={() => setAutolog(false)} />
    </View>
  ) : (
    <View style={{ gap: 8 }}>
      <Button label={plus ? 'i agree, turn it on' : 'unlock with cheeky+'} onPress={turnOn} />
      <Button variant="ghost" label="not now" onPress={() => router.back()} />
    </View>
  );

  return (
    <Screen close title="auto-log UPI payments" footer={footer}>
      <View style={{ alignItems: 'center', gap: 6 }}>
        <Penny size={100} mood="stuffed" />
        <T color={colors.inkSoft} style={{ textAlign: 'center' }}>
          {autolog
            ? granted
              ? 'penny is on duty ✨ new payments will show up in your inbox.'
              : 'almost there! android needs you to allow notification access for cheeky.'
            : 'pay with GPay or PhonePe, and penny drops it in the right envelope.'}
        </T>
      </View>
      <Card style={{ gap: 14 }}>
        {POINTS.map(([icon, title, body]) => (
          <View key={title} style={{ flexDirection: 'row', gap: 12 }}>
            <T size={20}>{icon}</T>
            <View style={{ flex: 1 }}>
              <T weight="bold">{title}</T>
              <T size={13} color={colors.inkSoft}>{body}</T>
            </View>
          </View>
        ))}
      </Card>
      <T size={12} color={colors.inkSoft}>apps penny listens to: {Object.values(PAYMENT_APPS).join(', ')}.</T>
    </Screen>
  );
}
