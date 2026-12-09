import { interpolate, useCurrentFrame } from "remotion";
import { C, ease, useProgress } from "../theme";
import { Scene } from "./Scene";

export const TitleScene: React.FC = () => {
  const frame = useCurrentFrame();
  const p1 = useProgress(0, 30);
  const p2 = useProgress(14, 30);
  const p3 = useProgress(26, 30);
  const arc = interpolate(frame, [0, 70], [722, 722 - 410], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
  const dot = interpolate(frame, [0, 70], [0, 1], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
  // положение точки на дуге: угол от 180° (слева) к ~ -50° (справа вверху)
  const angle = Math.PI - dot * 0.57 * Math.PI;
  const cx = 260 + 230 * Math.cos(angle);
  const cy = 270 - 230 * Math.sin(angle);
  return (
    <Scene>
      <svg width="520" height="300" viewBox="0 0 520 300" fill="none" style={{ position: "absolute", right: 0, top: 120 }}>
        <path d="M30 270 A230 230 0 0 1 490 270" stroke={C.line} strokeWidth="14" strokeLinecap="round" />
        <path d="M30 270 A230 230 0 0 1 490 270" stroke={C.accent} strokeWidth="14" strokeLinecap="round" strokeDasharray="722" strokeDashoffset={arc} />
        <circle cx={cx} cy={cy} r="20" fill={C.bg} stroke={C.ink} strokeWidth="6" />
      </svg>
      <div style={{ flex: 1, display: "flex", flexDirection: "column", justifyContent: "center" }}>
        <div style={{ fontSize: 34, letterSpacing: "0.08em", textTransform: "uppercase", color: C.muted, opacity: p1, translate: `0px ${(1 - p1) * 24}px` }}>
          Zertte Championship 2026 · Жасанды интеллект
        </div>
        <div style={{ fontSize: 220, fontWeight: 700, letterSpacing: "-0.03em", lineHeight: 1.05, marginTop: 24, opacity: p2, translate: `0px ${(1 - p2) * 36}px` }}>
          AeroMind
        </div>
        <div style={{ fontSize: 60, lineHeight: 1.25, maxWidth: 1300, marginTop: 30, opacity: p3, translate: `0px ${(1 - p3) * 24}px` }}>
          Алматы ауасы қарапайым тілмен және бүгін не істеу керектігі туралы ЖИ&#8209;агент кеңесі
        </div>
      </div>
    </Scene>
  );
};
