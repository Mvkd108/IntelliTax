import Svg, { Circle, Ellipse, G, Path } from 'react-native-svg';

export type PennyMood = 'happy' | 'stuffed' | 'worried';

export function Penny({ size = 120, mood = 'happy', coin = true }: { size?: number; mood?: PennyMood; coin?: boolean }) {
  const cheek = mood === 'stuffed' ? 30 : 24;
  return (
    <Svg width={size} height={size} viewBox="0 0 200 200">
      <Circle cx={52} cy={58} r={22} fill="#E9A86F" />
      <Circle cx={148} cy={58} r={22} fill="#E9A86F" />
      <Circle cx={52} cy={60} r={12} fill="#F8A5BE" />
      <Circle cx={148} cy={60} r={12} fill="#F8A5BE" />
      <Ellipse cx={100} cy={118} rx={78} ry={70} fill="#F2B880" />
      <Ellipse cx={100} cy={132} rx={56} ry={50} fill="#FFF1E0" />
      <Circle cx={100 - 46} cy={124} r={cheek} fill="#FFF1E0" />
      <Circle cx={100 + 46} cy={124} r={cheek} fill="#FFF1E0" />
      <Ellipse cx={58} cy={128} rx={13} ry={8} fill="#F9A3BD" opacity={0.75} />
      <Ellipse cx={142} cy={128} rx={13} ry={8} fill="#F9A3BD" opacity={0.75} />
      {mood === 'stuffed' ? (
        <G stroke="#3B2430" strokeWidth={5} strokeLinecap="round" fill="none">
          <Path d="M64 100 q10 -10 20 0" />
          <Path d="M116 100 q10 -10 20 0" />
        </G>
      ) : (
        <G>
          <Circle cx={74} cy={100} r={9} fill="#3B2430" />
          <Circle cx={126} cy={100} r={9} fill="#3B2430" />
          <Circle cx={77} cy={96} r={3.2} fill="#FFFFFF" />
          <Circle cx={129} cy={96} r={3.2} fill="#FFFFFF" />
        </G>
      )}
      {mood === 'worried' && (
        <G stroke="#3B2430" strokeWidth={3.5} strokeLinecap="round">
          <Path d="M64 84 l16 -5" />
          <Path d="M136 84 l-16 -5" />
        </G>
      )}
      <Ellipse cx={100} cy={114} rx={6} ry={4.5} fill="#E77F9C" />
      <Path
        d={mood === 'worried' ? 'M90 128 q10 -7 20 0' : 'M90 122 q5 7 10 0 q5 7 10 0'}
        stroke="#3B2430"
        strokeWidth={3.5}
        strokeLinecap="round"
        fill="none"
      />
      {coin && (
        <G>
          <Circle cx={100} cy={160} r={17} fill="#FFD66E" stroke="#E8B53E" strokeWidth={3} />
          <Path d="M105 153 h-7 a3.5 3.5 0 0 0 0 7 h4 a3.5 3.5 0 0 1 0 7 h-7 M100 149 v22" stroke="#C99422" strokeWidth={2.5} fill="none" strokeLinecap="round" />
        </G>
      )}
      <Ellipse cx={80} cy={158} rx={10} ry={8} fill="#E9A86F" />
      <Ellipse cx={120} cy={158} rx={10} ry={8} fill="#E9A86F" />
    </Svg>
  );
}
