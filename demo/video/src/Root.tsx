import { Composition } from "remotion";
import { AeroMindVideo, FPS, TOTAL } from "./AeroMindVideo";

export const RemotionRoot: React.FC = () => (
  <Composition id="AeroMindExplainer" component={AeroMindVideo} durationInFrames={TOTAL} fps={FPS} width={1920} height={1080} />
);
