import { C, useProgress } from "../theme";
import { Scene } from "./Scene";

type NodeProps = { no: string; title: string; text: string; ours?: boolean; delay: number };

const Node: React.FC<NodeProps> = ({ no, title, text, ours, delay }) => {
  const p = useProgress(delay, 26);
  return (
    <div
      style={{
        flex: "1 1 0",
        minWidth: 0,
        background: C.card,
        border: `${ours ? 5 : 2}px solid ${ours ? C.accent : C.line}`,
        borderRadius: 32,
        padding: "30px 22px",
        minHeight: 360,
        opacity: p,
        translate: `0px ${(1 - p) * 36}px`,
      }}
    >
      <div style={{ fontSize: 26, color: C.muted, marginBottom: 16 }}>{no}</div>
      <div style={{ fontSize: 36, fontWeight: 700, lineHeight: 1.1, letterSpacing: "-0.01em" }}>{title}</div>
      <div style={{ fontSize: 27, color: C.muted, marginTop: 18, lineHeight: 1.3 }}>{text}</div>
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
    <Scene eyebrow="Бұл қалай жұмыс істейді">
      <div style={{ fontSize: 80, fontWeight: 700, letterSpacing: "-0.02em", whiteSpace: "nowrap", opacity: t, translate: `0px ${(1 - t) * 28}px` }}>ЖИ-ге тек тексерілген фактілер беріледі</div>
      <div style={{ display: "flex", alignItems: "stretch", marginTop: 56 }}>
        <Node no="1" title="Дереккөздер" text="жақын AirGradient датчиктері және қала бойынша CAMS моделі" delay={30} />
        <Arrow delay={62} />
        <Node no="2 · біздікі" title="Телефондағы тексеру" text="жаңалығы, өлшем бірліктері, датчик пен модельді салыстыру" ours delay={70} />
        <Arrow delay={102} />
        <Node no="3 · дайын модель" title="ЖИ&#8209;агент" text="фактілер мен рұқсат етілген шаралар бойынша кеңес жазады" delay={110} />
        <Arrow delay={142} />
        <Node no="4 · біздікі" title="Жауапты тексеру" text="ойдан шығарылғанды, диагнозды және жалған сендіруді қабылдамайды" ours delay={150} />
        <Arrow delay={182} />
        <Node no="5" title="Кеңес" text="экранда, хабарландыруда және виджетте" delay={190} />
      </div>
      <div style={{ display: "flex", alignItems: "center", gap: 18, marginTop: 40, fontSize: 32, color: C.muted, opacity: legend }}>
        <div style={{ width: 44, height: 26, borderRadius: 10, border: `5px solid ${C.accent}` }} />
        жасыл жиек — өзіміз жасаған бөлік
      </div>
    </Scene>
  );
};
