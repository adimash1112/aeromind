import { C, useProgress } from "../theme";
import { Scene } from "./Scene";

const Row: React.FC<{ n: string; q: string; a: string; delay: number }> = ({ n, q, a, delay }) => {
  const p = useProgress(delay, 26);
  return (
    <div style={{ display: "flex", alignItems: "baseline", gap: 56, padding: "38px 0", borderTop: `2px solid ${C.line}`, opacity: p, translate: `0px ${(1 - p) * 28}px` }}>
      <div style={{ fontSize: 36, color: C.muted, width: 60 }}>{n}</div>
      <div>
        <div style={{ fontSize: 76, letterSpacing: "-0.01em", lineHeight: 1.1 }}>{q}</div>
        <div style={{ fontSize: 38, color: C.muted, marginTop: 10 }}>{a}</div>
      </div>
    </div>
  );
};

export const SolutionScene: React.FC = () => {
  const t = useProgress(0, 26);
  return (
    <Scene eyebrow="Решение">
      <div style={{ fontSize: 92, fontWeight: 700, letterSpacing: "-0.02em", opacity: t, translate: `0px ${(1 - t) * 28}px` }}>AeroMind отвечает на три вопроса</div>
      <div style={{ marginTop: 50 }}>
        <Row n="1" q="Что у меня за окном?" a="датчик рядом и расчёт по городу, с пояснением, кто что показывает" delay={30} />
        <Row n="2" q="Что мне делать?" a="короткий совет ИИ-агента обычными словами" delay={62} />
        <Row n="3" q="Когда станет хуже?" a="прогноз на 6 часов, карта, уведомления и виджеты" delay={94} />
      </div>
    </Scene>
  );
};
