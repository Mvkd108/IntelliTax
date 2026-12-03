import { router } from 'expo-router';
import { Pressable, StyleSheet, View } from 'react-native';
import { autologSupported } from '../autolog/useAutolog';
import { Screen } from '../components/Screen';
import { Card, Chip, T } from '../components/ui';
import { useStore } from '../store';
import { colors } from '../theme';

function Row({ icon, title, detail, onPress }: { icon: string; title: string; detail: string; onPress: () => void }) {
  return (
    <Pressable accessibilityRole="button" onPress={onPress} style={styles.row}>
      <T size={22}>{icon}</T>
      <View style={{ flex: 1 }}>
        <T weight="bold">{title}</T>
        <T size={13} color={colors.inkSoft}>{detail}</T>
      </View>
      <T weight="black" color={colors.inkSoft}>›</T>
    </Pressable>
  );
}

export default function Settings() {
  const { currency, setCurrencyPref, autolog, plus } = useStore();
  const autologDetail = !autologSupported ? 'android only for now' : autolog ? 'on: penny is watching for payments' : 'off';
  return (
    <Screen close title="settings">
      <Card style={{ gap: 12 }}>
        <T weight="bold">currency</T>
        <View style={{ flexDirection: 'row', gap: 8 }}>
          <Chip label="₹ rupees" active={currency === 'INR'} onPress={() => setCurrencyPref('INR')} />
          <Chip label="$ dollars" active={currency === 'USD'} onPress={() => setCurrencyPref('USD')} />
        </View>
      </Card>
      <Card style={{ gap: 4, paddingVertical: 6 }}>
        <Row icon="⚡️" title="auto-log UPI payments" detail={autologDetail} onPress={() => router.push('/autolog')} />
        <Row icon="✨" title="cheeky+" detail={plus ? 'active' : 'unlock auto-log & more'} onPress={() => router.push('/plus')} />
      </Card>
    </Screen>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 12 },
});
