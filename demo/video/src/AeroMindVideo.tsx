import { Series } from "remotion";
import { ChartScene } from "./scenes/ChartScene";
import { ChecksScene } from "./scenes/ChecksScene";
import { HowScene } from "./scenes/HowScene";
import { OutroScene } from "./scenes/OutroScene";
import { ProblemScene } from "./scenes/ProblemScene";
import { SolutionScene } from "./scenes/SolutionScene";
import { TitleScene } from "./scenes/TitleScene";

export const FPS = 30;

// Длительности сцен в кадрах (30 кадров = 1 секунда).
export const SCENES = {
  title: 150,
  problem: 330,
  chart: 450,
  solution: 270,
  how: 480,
  checks: 540,
  outro: 240,
};
export const TOTAL = Object.values(SCENES).reduce((a, b) => a + b, 0);

export const AeroMindVideo: React.FC = () => (
  <Series>
    <Series.Sequence name="Титул" durationInFrames={SCENES.title}><TitleScene /></Series.Sequence>
    <Series.Sequence name="Проблема" durationInFrames={SCENES.problem}><ProblemScene /></Series.Sequence>
    <Series.Sequence name="График" durationInFrames={SCENES.chart}><ChartScene /></Series.Sequence>
    <Series.Sequence name="Решение" durationInFrames={SCENES.solution}><SolutionScene /></Series.Sequence>
    <Series.Sequence name="Как работает" durationInFrames={SCENES.how}><HowScene /></Series.Sequence>
    <Series.Sequence name="Проверка ответов" durationInFrames={SCENES.checks}><ChecksScene /></Series.Sequence>
    <Series.Sequence name="Финал" durationInFrames={SCENES.outro}><OutroScene /></Series.Sequence>
  </Series>
);
