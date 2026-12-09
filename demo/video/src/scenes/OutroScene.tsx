import { REPO_URL } from "../data";
import { C, useProgress } from "../theme";
import { Scene } from "./Scene";

export const OutroScene: React.FC = () => {
  const a = useProgress(0, 30);
  const b = useProgress(18, 30);
  const c = useProgress(36, 30);
  return (
    <Scene>
      <div style={{ flex: 1, display: "flex", flexDirection: "column", justifyContent: "center" }}>
        <div style={{ fontSize: 34, letterSpacing: "0.08em", textTransform: "uppercase", color: C.muted, opacity: a }}>Назарларыңызға рақмет</div>
        <div style={{ fontSize: 200, fontWeight: 700, letterSpacing: "-0.03em", lineHeight: 1.05, marginTop: 20, opacity: a, translate: `0px ${(1 - a) * 30}px` }}>AeroMind</div>
        <div style={{ fontSize: 64, fontWeight: 700, letterSpacing: "-0.01em", marginTop: 44, opacity: b, translate: `0px ${(1 - b) * 24}px` }}>{REPO_URL}</div>
        <div style={{ fontSize: 38, color: C.muted, marginTop: 22, opacity: c }}>Код ашық (MIT). Android үшін APK — Releases бөлімінде.</div>
      </div>
    </Scene>
  );
};
