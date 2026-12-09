import { C, useProgress } from "../theme";
import { Scene } from "./Scene";

type NodeProps = { no: string; title: string; text: string; ours?: boolean; delay: number };

const Node: React.FC<NodeProps> = ({ no, title, text, ours, delay }) => {
  const p = useProgress(delay, 26);
  return (
    <div
      style={{
        flex: 1,
        background: C.card,
        border: `${ours ? 5 : 2}px solid ${ours ? C.accent : C.line}`,
        borderRadius: 32,
        padding: "34px 30px",
        minHeight: 360,
        opacity: p,
        translate: `0px ${(1 - p) * 36}px`,
      }}
    >
      <div style={{ fontSize: 28, color: C.muted, marginBottom: 16 }}>{no}</div>
      <div style={{ fontSize: 44, fontWeight: 700, lineHeight: 1.1, letterSpacing: "-0.01em" }}>{title}</div>
      <div style={{ fontSize: 31, color: C.muted, marginTop: 18, lineHeight: 1.3 }}>{text}</div>
    </div>
  );
};

const Arrow: React.FC<{ delay: number }> = ({ delay }) => {
  const p = useProgress(delay, 20);
  return (
    <div style={{ width: 64, display: "flex", alignItems: "center", justifyContent: "center", opacity: p }}>
      <svg width="38" height="26" viewBox="0 0 34 24" fill="none">
        <path d="M2 12H30M20 3l10 9-10 9" stroke={C.muted} strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    </div>
  );
};

export const HowScene: React.FC = () => {
  const t = useProgress(0, 26);
  const legend = useProgress(250, 26);
  return (
    <Scene eyebrow="Как это работает">
      <div style={{ fontSize: 80, fontWeight: 700, letterSpacing: "-0.02em", whiteSpace: "nowrap", opacity: t, translate: `0px ${(1 - t) * 28}px` }}>ИИ получает только проверенные факты</div>
      <div style={{ display: "flex", alignItems: "stretch", marginTop: 56 }}>
        <Node no="1" title="Источники" text="Датчики AirGradient рядом и модель CAMS по городу" delay={30} />
        <Arrow delay={62} />
        <Node no="2 · наше" title="Проверка на телефоне" text="свежесть, единицы, сравнение датчика и модели" ours delay={70} />
        <Arrow delay={102} />
        <Node no="3 · готовая модель" title="ИИ&#8209;агент" text="пишет совет по фактам и списку допустимых мер" delay={110} />
        <Arrow delay={142} />
        <Node no="4 · наше" title="Проверка ответа" text="отклоняет выдумки, диагнозы и ложное успокоение" ours delay={150} />
        <Arrow delay={182} />
        <Node no="5" title="Совет" text="на экране, в уведомлении и на виджете" delay={190} />
      </div>
      <div style={{ display: "flex", alignItems: "center", gap: 18, marginTop: 40, fontSize: 32, color: C.muted, opacity: legend }}>
        <div style={{ width: 44, height: 26, borderRadius: 10, border: `5px solid ${C.accent}` }} />
        зелёная рамка — то, что мы сделали сами
      </div>
    </Scene>
  );
};
