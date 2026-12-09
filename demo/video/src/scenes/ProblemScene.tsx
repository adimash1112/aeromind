import { interpolate, useCurrentFrame } from "remotion";
import { C, ease, ru, useProgress } from "../theme";
import { Scene } from "./Scene";

const Stat: React.FC<{ value: string; label: string; delay: number }> = ({ value, label, delay }) => {
  const p = useProgress(delay, 26);
  return (
    <div style={{ opacity: p, translate: `0px ${(1 - p) * 28}px` }}>
      <div style={{ fontSize: 120, fontWeight: 700, letterSpacing: "-0.04em", lineHeight: 1 }}>{value}</div>
      <div style={{ fontSize: 38, color: C.muted, marginTop: 12 }}>{label}</div>
    </div>
  );
};

export const ProblemScene: React.FC = () => {
  const frame = useCurrentFrame();
  const value = interpolate(frame, [8, 70], [0, 31.2], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
  const text = useProgress(50, 26);
  const src = useProgress(150, 26);
  return (
    <Scene eyebrow="Мәселе">
      <div style={{ display: "flex", alignItems: "flex-end", gap: 90 }}>
        <div style={{ fontSize: 400, fontWeight: 700, letterSpacing: "-0.04em", lineHeight: 0.9, color: C.warn, fontVariantNumeric: "tabular-nums", minWidth: 760 }}>
          {ru(value)}
        </div>
        <div style={{ paddingBottom: 40, opacity: text, translate: `0px ${(1 - text) * 24}px` }}>
          <div style={{ fontSize: 48, lineHeight: 1.3, maxWidth: 780 }}>мкг/м³ — 2025 жылы Алматыдағы ұсақ шаңның (PM2.5) орташа деңгейі</div>
          <div style={{ fontSize: 40, color: C.muted, marginTop: 20 }}>ДДҰ нормасынан 6 есе жоғары: 5 мкг/м³</div>
        </div>
      </div>
      <div style={{ display: "flex", gap: 140, marginTop: 70 }}>
        <Stat value="62,4" label="желтоқсандағы орташа" delay={90} />
        <Stat value="145" label="ең нашар күн, 7 желтоқсан" delay={108} />
        <Stat value="518" label="жылына «шеккен» темекі" delay={126} />
      </div>
      <div style={{ position: "absolute", bottom: 0, left: 0, fontSize: 26, color: C.muted, opacity: src }}>
        Дереккөз: Almaty Air Initiative-тің 2025 жылғы Алматы есебі, air.org.kz
      </div>
    </Scene>
  );
};
