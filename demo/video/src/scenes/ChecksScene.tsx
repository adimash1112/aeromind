import { C, useProgress } from "../theme";
import { Scene } from "./Scene";

const Mark: React.FC<{ ok: boolean }> = ({ ok }) => (
  <svg width="44" height="44" viewBox="0 0 44 44" fill="none">
    {ok ? (
      <path d="M8 23l9 9 19-21" stroke={C.accent} strokeWidth="6" strokeLinecap="round" strokeLinejoin="round" />
    ) : (
      <path d="M10 10l24 24M34 10L10 34" stroke={C.warn} strokeWidth="6" strokeLinecap="round" />
    )}
  </svg>
);

const Example: React.FC<{ phrase: string; verdict: string; ok: boolean; delay: number }> = ({ phrase, verdict, ok, delay }) => {
  const p = useProgress(delay, 26);
  const v = useProgress(delay + 26, 20);
  return (
    <div style={{ display: "flex", alignItems: "center", gap: 36, padding: "22px 0", borderTop: `2px solid ${C.line}`, opacity: p, translate: `0px ${(1 - p) * 24}px` }}>
      <div style={{ flex: 1, fontSize: 50, letterSpacing: "-0.01em", textDecoration: ok ? "none" : "line-through", textDecorationColor: C.warn, textDecorationThickness: 4 }}>
        {phrase}
      </div>
      <div style={{ display: "flex", alignItems: "center", gap: 18, width: 700, opacity: v }}>
        <Mark ok={ok} />
        <div style={{ fontSize: 34, color: ok ? C.accent : C.warn, fontWeight: 600 }}>{verdict}</div>
      </div>
    </div>
  );
};

export const ChecksScene: React.FC = () => {
  const t = useProgress(0, 26);
  const note = useProgress(250, 26);
  const label = useProgress(14, 26);
  return (
    <Scene eyebrow="Где здесь ИИ и как мы его проверяем">
      <div style={{ fontSize: 92, fontWeight: 700, letterSpacing: "-0.02em", opacity: t, translate: `0px ${(1 - t) * 28}px` }}>
        Ответ ИИ проходит проверку
      </div>
      <div style={{ fontSize: 30, color: C.muted, marginTop: 20, opacity: label }}>Примеры: так работают правила проверки в приложении</div>
      <div style={{ marginTop: 20 }}>
        <Example phrase="«Воздух полностью безопасен»" verdict="Отклонено: обещание безопасности" ok={false} delay={50} />
        <Example phrase="«У вас бронхит»" verdict="Отклонено: диагноз" ok={false} delay={104} />
        <Example phrase="«Маска защитит и от газов»" verdict="Отклонено: ложная защита" ok={false} delay={158} />
        <Example phrase="«Сегодня лучше меньше гулять»" verdict="Принято" ok delay={212} />
      </div>
      <div style={{ position: "absolute", bottom: 0, left: 0, fontSize: 40, opacity: note }}>
        После отказа один повтор, затем «совет недоступен». <span style={{ color: C.accent, fontWeight: 700 }}>Измерения остаются на экране.</span>
      </div>
    </Scene>
  );
};
