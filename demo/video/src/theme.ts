import { Easing, interpolate, useCurrentFrame } from "remotion";

export const C = {
  bg: "#F5F6F1",
  ink: "#0F1B15",
  muted: "#5C6B63",
  line: "#DCE0D7",
  accent: "#1E7A57",
  warn: "#C9573C",
  card: "#FFFFFF",
};

export const FONT = '"Helvetica Neue", "SF Pro Display", Arial, sans-serif';
export const ease = Easing.bezier(0.16, 1, 0.3, 1);

/** Плавное появление: 0 → 1 начиная с кадра `delay`. */
export const useProgress = (delay: number, duration = 24) => {
  const frame = useCurrentFrame();
  return interpolate(frame, [delay, delay + duration], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: ease,
  });
};

/** Формат числа по-русски: запятая вместо точки. */
export const ru = (v: number, digits = 1) => v.toFixed(digits).replace(".", ",");
