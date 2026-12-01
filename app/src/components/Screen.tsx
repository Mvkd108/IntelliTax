import { router } from 'expo-router';
import { ReactNode } from 'react';
import { Pressable, ScrollView, StyleSheet, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors } from '../theme';
import { T } from './ui';

export function Screen({
  title,
  close,
  back,
  right,
  children,
  footer,
}: {
  title?: string;
  close?: boolean;
  back?: boolean;
  right?: ReactNode;
  children: ReactNode;
  footer?: ReactNode;
}) {
  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: colors.bg }} edges={['top', 'bottom']}>
      {(title || close || back || right) && (
        <View style={styles.header}>
          {(back || close) && (
            <Pressable accessibilityRole="button" accessibilityLabel={close ? 'close' : 'back'} onPress={() => router.back()} style={styles.circle} hitSlop={10}>
              <T weight="black" size={18}>{close ? '✕' : '‹'}</T>
            </Pressable>
          )}
          <T weight="black" size={20} style={{ flex: 1 }} numberOfLines={1}>
            {title ?? ''}
          </T>
          {right}
        </View>
      )}
      <ScrollView contentContainerStyle={styles.body} keyboardShouldPersistTaps="handled">
        {children}
      </ScrollView>
      {footer && <View style={styles.footer}>{footer}</View>}
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  header: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingHorizontal: 20, paddingTop: 8, paddingBottom: 4 },
  circle: { width: 40, height: 40, borderRadius: 20, backgroundColor: colors.pinkSoft, alignItems: 'center', justifyContent: 'center' },
  body: { padding: 20, gap: 18, paddingBottom: 120 },
  footer: { paddingHorizontal: 20, paddingBottom: 12, paddingTop: 8 },
});
