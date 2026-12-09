import { interpolate, useCurrentFrame } from "remotion";
import { DAYS_OVER, DAYS_TOTAL, MONTHS, VALUES, WHO_DAILY } from "../data";
import { C, ease, useProgress } from "../theme";
import { Scene } from "./Scene";

const W = 1640, H = 420, L = 120, R = 260, T = 40, B = 70;
const PW = W - L - R, PH = H - T - B, YMAX = 40;
const SLOT = PW / 12, BW = 70;
const y = (v: number) => T + PH - (v / YMAX) * PH;

export const ChartScene: React.FC = () => {
  const frame = useCurrentFrame();
  const who = useProgress(110, 30);
  const calls = useProgress(150, 26);
  const count = interpolate(frame, [150, 210], [0, DAYS_OVER], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
  const src = useProgress(200, 26);
  const imax = VALUES.indexOf(Math.max(...VALUES));
  const imin = VALUES.indexOf(Math.min(...VALUES));
  return (
    <Scene eyebrow="Бұл бір күн ғана емес">
      <div style={{ fontSize: 84, fontWeight: 700, letterSpacing: "-0.02em", lineHeight: 1.05 }}>Қыста түтін айлап тұрып алады</div>
      <svg width={W} height={H} viewBox={`0 0 ${W} ${H}`} style={{ marginTop: 10 }}>
        {[0, 10, 20, 30, 40].map((g) => (
          <g key={g}>
            <line x1={L} x2={L + PW} y1={y(g)} y2={y(g)} stroke="#E1E4DC" strokeWidth={2} />
            <text x={L - 18} y={y(g) + 9} fontSize={26} fill={C.muted} textAnchor="end">{g}</text>
          </g>
        ))}
        <text x={L - 18} y={T - 16} fontSize={26} fill={C.muted} textAnchor="end">мкг/м³</text>
        {VALUES.map((v, i) => {
          const p = interpolate(frame, [14 + i * 6, 44 + i * 6], [0, 1], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
          const x = L + i * SLOT + (SLOT - BW) / 2;
          const h = ((v / YMAX) * PH) * p;
          const top = T + PH - h;
          return (
            <g key={i}>
              <path
                d={`M${x} ${T + PH} V${top + 4} Q${x} ${top} ${x + 4} ${top} H${x + BW - 4} Q${x + BW} ${top} ${x + BW} ${top + 4} V${T + PH} Z`}
                fill={C.warn}
              />
              <text x={x + BW / 2} y={T + PH + 40} fontSize={28} fill={C.muted} textAnchor="middle">{MONTHS[i]}</text>
              {i === 0 || i === 1 ? (
                <text x={x + BW / 2} y={T + PH + 68} fontSize={22} fill={C.muted} textAnchor="middle">{i === 0 ? 2025 : 2026}</text>
              ) : null}
              {(i === imax || i === imin) && p > 0.98 ? (
                <text x={x + BW / 2} y={y(v) - 14} fontSize={32} fontWeight={700} fill={C.ink} textAnchor="middle">
                  {v.toFixed(1).replace(".", ",")}
                </text>
              ) : null}
            </g>
          );
        })}
        <line x1={L} x2={L + (PW + 28) * who} y1={y(WHO_DAILY)} y2={y(WHO_DAILY)} stroke={C.ink} strokeWidth={3} strokeDasharray="10 8" />
        <g opacity={who}>
          <text x={L + PW + 42} y={y(WHO_DAILY) - 6} fontSize={30} fontWeight={700} fill={C.ink}>ДДҰ нормасы</text>
          <text x={L + PW + 42} y={y(WHO_DAILY) + 30} fontSize={24} fill={C.muted}>тәулігіне 15 мкг/м³</text>
        </g>
      </svg>
      <div style={{ display: "flex", gap: 110, marginTop: 10, opacity: calls }}>
        <div>
          <div style={{ fontSize: 64, fontWeight: 700, letterSpacing: "-0.03em", fontVariantNumeric: "tabular-nums" }}>
            {DAYS_TOTAL} күннің {Math.round(count)}-сі
          </div>
          <div style={{ fontSize: 30, color: C.muted }}>ДДҰ-ның тәуліктік нормасынан жоғары күндер</div>
        </div>
        <div>
          <div style={{ fontSize: 64, fontWeight: 700, letterSpacing: "-0.03em" }}>90 күннің 90-ы</div>
          <div style={{ fontSize: 30, color: C.muted }}>қыстағы күндердің барлығы нормадан жоғары</div>
        </div>
      </div>
      <div style={{ position: "absolute", bottom: 0, left: 0, right: 0, fontSize: 24, color: C.muted, lineHeight: 1.35, opacity: src }}>
        Open-Meteo арқылы алынған CAMS моделінің есебі, Алматы, тәуліктік орташа, 2025 жылғы 1 желтоқсаннан 2026 жылғы 30 қарашаға дейін. Бұл өлшем емес, модель.
      </div>
    </Scene>
  );
};
