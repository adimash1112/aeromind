import { AbsoluteFill, interpolate, useCurrentFrame, useVideoConfig } from "remotion";
import { C, FONT } from "../theme";

/** Общая рамка сцены: фон, отступы и мягкое появление и исчезновение. */
export const Scene: React.FC<{ children: React.ReactNode; eyebrow?: string }> = ({ children, eyebrow }) => {
  const frame = useCurrentFrame();
  const { durationInFrames } = useVideoConfig();
  const opacity = interpolate(frame, [0, 10, durationInFrames - 10, durationInFrames], [0, 1, 1, 0], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });
  return (
    <AbsoluteFill style={{ backgroundColor: C.bg, fontFamily: FONT, color: C.ink, opacity }}>
      <div style={{ position: "absolute", left: 140, right: 140, top: 110, bottom: 110, display: "flex", flexDirection: "column" }}>
        {eyebrow ? (
          <div style={{ fontSize: 34, letterSpacing: "0.08em", textTransform: "uppercase", color: C.muted, marginBottom: 30 }}>{eyebrow}</div>
        ) : null}
        {children}
      </div>
    </AbsoluteFill>
  );
};
