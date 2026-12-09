import { Composition } from "remotion";
import { AeroMindVideo, FPS, TOTAL, TOTAL_WITH_DEMO } from "./AeroMindVideo";

export const RemotionRoot: React.FC = () => (
  <>
    <Composition id="AeroMindFull" component={AeroMindVideo} defaultProps={{ withDemo: true }} durationInFrames={TOTAL_WITH_DEMO} fps={FPS} width={1920} height={1080} />
    <Composition id="AeroMindExplainer" component={AeroMindVideo} defaultProps={{ withDemo: false }} durationInFrames={TOTAL} fps={FPS} width={1920} height={1080} />
  </>
);
