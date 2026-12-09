import { Video } from "@remotion/media";
import { AbsoluteFill, interpolate, staticFile, useCurrentFrame, useVideoConfig } from "remotion";
import { C, ease } from "../theme";
import { Scene } from "./Scene";

/** Длина записи экрана в секундах (файл public/app-demo.mp4). */
export const DEMO_SECONDS = 76.2;

type Caption = { from: number; to: number; title: string; text: string };

// Время в секундах от начала записи; совпадает с тем, что происходит на экране телефона.
const CAPTIONS: Caption[] = [
  { from: 0, to: 8.5, title: "Басты экран", text: "Ауа индексі және қарапайым тілмен қорытынды" },
  { from: 8.5, to: 15.5, title: "Жақын датчик", text: "Қолданба оны қала есебімен салыстырып, айырмашылықты түсіндіреді" },
  { from: 15.5, to: 22.5, title: "ЖИ-агент кеңесі", text: "Қысқа, ғылыми терминсіз" },
  { from: 22.5, to: 29, title: "Көрсеткіштер және болжам", text: "Төрт зат және 6 сағаттық болжам" },
  { from: 29, to: 33.5, title: "Карта", text: "Алматыдағы 137 датчик, түсі шаң деңгейін көрсетеді" },
  { from: 33.5, to: 48.2, title: "Деректер қайдан", text: "Әр датчикте автор, лицензия және сілтеме көрінеді" },
  { from: 48.2, to: 55.3, title: "ЖИ-агентке сұрақ", text: "«Баламен серуендеуге бола ма?»" },
  { from: 55.3, to: 76.2, title: "Жаңа деректер бойынша жауап", text: "Көрсетпес бұрын жауап ережелер бойынша тексеріледі" },
];

const CaptionView: React.FC<{ c: Caption }> = ({ c }) => {
  const frame = useCurrentFrame();
  const { fps } = useVideoConfig();
  const a = c.from * fps;
  const b = c.to * fps;
  const opacity = interpolate(frame, [a, a + 14, b - 10, b], [0, 1, 1, 0], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
  const shift = interpolate(frame, [a, a + 20], [24, 0], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: ease });
  if (frame < a - 1 || frame > b + 1) return null;
  return (
    <div style={{ position: "absolute", left: 0, right: 0, top: 0, opacity, translate: `0px ${shift}px` }}>
      <div style={{ fontSize: 100, fontWeight: 700, letterSpacing: "-0.02em", lineHeight: 1.05 }}>{c.title}</div>
      <div style={{ fontSize: 48, color: C.muted, marginTop: 24, lineHeight: 1.3 }}>{c.text}</div>
    </div>
  );
};

export const DemoScene: React.FC = () => {
  const { fps } = useVideoConfig();
  return (
    <Scene eyebrow="Демо · телефоннан нақты жазба">
      <AbsoluteFill>
        <div style={{ position: "absolute", left: 0, top: 150, width: 1000, height: 520 }}>
          {CAPTIONS.map((c) => (
            <CaptionView key={c.from} c={c} />
          ))}
        </div>
        <div style={{ position: "absolute", left: 0, bottom: 0, width: 1000, fontSize: 28, color: C.muted, lineHeight: 1.4 }}>
          Жазба сәтіндегі Алматының нақты деректері, 2026 жылғы 9 желтоқсан. Ештеңе монтаждалмаған және ауыстырылмаған. Қолданба интерфейсі қазір орыс тілінде.
        </div>
        <div
          style={{
            position: "absolute",
            right: 60,
            top: 0,
            width: 405,
            height: 860,
            borderRadius: 52,
            border: `3px solid ${C.ink}`,
            overflow: "hidden",
            background: "#0D1713",
          }}
        >
          <Video src={staticFile("app-demo.mp4")} style={{ width: "100%", height: "100%", objectFit: "cover" }} durationInFrames={Math.round(DEMO_SECONDS * fps)} muted />
        </div>
      </AbsoluteFill>
    </Scene>
  );
};
