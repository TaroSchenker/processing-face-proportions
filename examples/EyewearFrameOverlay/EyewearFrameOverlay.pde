import com.thefacereport.processing.*;
import java.util.List;

FaceProportions fp;
FaceShape[] allShapes;
int shapeIdx = 0;
int frameIdx = 0;

void setup() {
  size(760, 540);
  fp = new FaceProportions(this);
  allShapes = FaceShape.values();
}

void draw() {
  background(20, 20, 23);
  FaceShape shape = allShapes[shapeIdx];
  List<EyewearFrame.FrameStyle> recs = fp.recommendedFrames(shape);
  EyewearFrame.FrameStyle style = recs.get(frameIdx % recs.size());

  float cx = width * 0.38;
  float cy = height * 0.52;
  float faceW = 240;

  PortraitGeometry.PortraitGrid grid = fp.grid(shape, cx, cy, faceW);
  float[][] facePts = fp.contour(shape, cx, cy, faceW, 96);
  EyewearFrame frame = fp.eyewear(style, cx, grid.eyeY(), faceW);

  // Draw face contour
  fill(29, 29, 33);
  stroke(110, 110, 122);
  strokeWeight(1.8);
  beginShape();
  for (float[] pt : facePts) {
    vertex(pt[0], pt[1]);
  }
  endShape(CLOSE);

  // Draw eyewear silhouette
  stroke(251, 113, 133);
  strokeWeight(style == EyewearFrame.FrameStyle.RIMLESS ? 1.2 : 3.0);
  fill(159, 18, 57, 48);
  drawClosedPoly(frame.leftLens());
  drawClosedPoly(frame.rightLens());

  noFill();
  drawOpenPoly(frame.bridge());
  drawOpenPoly(frame.leftTemple());
  drawOpenPoly(frame.rightTemple());
  if (frame.browBar() != null) {
    strokeWeight(4.0);
    drawOpenPoly(frame.browBar());
  }

  // Information panel
  float panelX = width * 0.62;
  fill(255, 241, 242);
  textSize(24);
  text(shape.label() + " + " + style.label(), panelX, 110);

  fill(210, 208, 220);
  textSize(13);
  text(shape.eyewearRationale(), panelX, 144, 240, 130);

  fill(170, 168, 180);
  textSize(12);
  text("Click: next recommended frame", panelX, height - 66);
  text("Press any key: next face shape", panelX, height - 44);
}

void drawClosedPoly(float[][] pts) {
  beginShape();
  for (float[] p : pts) {
    vertex(p[0], p[1]);
  }
  endShape(CLOSE);
}

void drawOpenPoly(float[][] pts) {
  beginShape();
  for (float[] p : pts) {
    vertex(p[0], p[1]);
  }
  endShape();
}

void mousePressed() {
  frameIdx++;
}

void keyPressed() {
  shapeIdx = (shapeIdx + 1) % allShapes.length;
  frameIdx = 0;
}
