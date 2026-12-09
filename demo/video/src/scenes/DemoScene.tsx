import { Video } from "@remotion/media";
import { AbsoluteFill, Sequence, interpolate, staticFile, useCurrentFrame, useVideoConfig } from "remotion";
import { C, ease } from "../theme";
import { Scene } from "./Scene";

/** Длина записи экрана приложения (public/app-demo.mp4) и записи виджета (public/widget-demo.mp4), секунды. */
export const APP_SECONDS = 68;
export const WIDGET_SECONDS = 12;
export const DEMO_SECONDS = APP_SECONDS + WIDGET_SECONDS;

type Caption = { from: number; to: number; title: string; text: string };

// Время в секундах от начала записи; совпадает с тем, что происходит на экране телефона.
const CAPTIONS: Caption[] = [
  { from: 0, to: 7, title: "Басты экран", text: "Ауа индексі және қарапайым тілмен қорытынды" },
  { from: 7, to: 12.5, title: "Жақын датчик", text: "Қолданба оны қала есебімен салыстырып, айырмашылықты түсіндіреді" },
  { from: 12.5, to: 18, title: "ЖИ-агент кеңесі", text: "Қысқа, ғылыми терминсіз" },
  { from: 18, to: 29, title: "Көрсеткіштер және болжам", text: "Төрт зат және 6 сағаттық болжам" },
  { from: 29, to: 35.5, title: "Ашық түсті карта", text: "Алматыдағы 136 датчик, түсі шаң деңгейін көрсетеді" },
  { from: 35.5, to: 50, title: "Датчикті басыңыз", text: "Нөмірді басқанда, дәл сол жерге арналған қысқа ЖИ кеңесі шығады" },
  { from: 50, to: 53.5, title: "ЖИ-агентке сұрақ", text: "«Баламен серуендеуге бола ма?»" },
  { from: 53.5, to: 68, title: "Жаңа деректер бойынша жауап", text: "Көрсетпес бұрын жауап ережелер бойынша тексеріледі" },
  { from: 68, to: 80, title: "Виджет", text: "Экранда ЖИ кеңесі, көрсеткіштер және «Қайта тексеру» түймесі" },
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
  const frame = useCurrentFrame();
  const appFrames = Math.round(APP_SECONDS * fps);
  const widget = frame >= appFrames;
  return (
    <Scene eyebrow="Демо · телефоннан нақты жазба">
      <AbsoluteFill>
        <div style={{ position: "absolute", left: 0, top: 150, width: 1000, height: 520 }}>
          {CAPTIONS.map((c) => (
            <CaptionView key={c.from} c={c} />
          ))}
        </div>
        <div style={{ position: "absolute", left: 0, bottom: 0, width: 1000, fontSize: 28, color: C.muted, lineHeight: 1.4 }}>
          Жазба сәтіндегі Алматының нақты деректері, 2026 жылғы 9 желтоқсан. Экран жазбасы өзгертілмеген: тек жоғарғы жол мен виджеттің айналасы қиылған. Қолданба интерфейсі қазір орыс тілінде.
        </div>
        <div
          style={{
            position: "absolute",
            right: widget ? 20 : 60,
            top: 0,
            width: widget ? 520 : 405,
            height: widget ? 839 : 860,
            borderRadius: widget ? 40 : 52,
            border: `3px solid ${C.ink}`,
            overflow: "hidden",
            background: "#0D1713",
          }}
        >
          {widget ? (
            <Sequence from={appFrames} durationInFrames={Math.round(WIDGET_SECONDS * fps)}>
              <Video src={staticFile("widget-demo.mp4")} style={{ width: "100%", height: "100%", objectFit: "cover" }} muted />
            </Sequence>
          ) : (
            <Video src={staticFile("app-demo.mp4")} style={{ width: "100%", height: "100%", objectFit: "cover" }} durationInFrames={appFrames} muted />
          )}
        </div>
      </AbsoluteFill>
    </Scene>
  );
};
