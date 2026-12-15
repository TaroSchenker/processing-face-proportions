import com.thefacereport.processing.*;

FaceProportions fp;
FaceShape[] allShapes;
int shapeIndex = 0;

void setup() {
  size(760, 560);
  fp = new FaceProportions(this);
  allShapes = FaceShape.values();
}

void draw() {
  background(20, 20, 23);
  FaceShape active = allShapes[shapeIndex];
  float cx = width * 0.42;
  float cy = height * 0.52;
  float faceW = 240;

  PortraitGeometry.PortraitGrid grid = fp.grid(active, cx, cy, faceW);
  float[][] contour = fp.contour(active, cx, cy, faceW, 96);
  DatasetStats.ShapeStat stat = fp.statFor(active);

  // Vertical facial fifths guides
  stroke(255, 255, 255, 40);
  strokeWeight(1);
  for (float[] seg : grid.verticalLines()) {
    line(seg[0], seg[1], seg[2], seg[3]);
  }

  // Horizontal facial thirds + eye/mouth guides
  float[][] hLines = grid.horizontalLines();
  String[] hLabels = grid.horizontalLabels();
  for (int i = 0; i < hLines.length; i++) {
    stroke(i == 2 ? color(251, 113, 133, 180) : color(255, 255, 255, 70));
    line(hLines[i][0], hLines[i][1], hLines[i][2], hLines[i][3]);
    fill(180, 178, 190);
    textSize(11);
    text(hLabels[i], hLines[i][2] + 8, hLines[i][1] + 4);
  }

  // Symmetry midline
  float[] mid = grid.midline();
  stroke(159, 18, 57, 160);
  line(mid[0], mid[1], mid[2], mid[3]);

  // Procedural face contour
  noFill();
  stroke(255, 241, 242);
  strokeWeight(2.2);
  beginShape();
  for (float[] pt : contour) {
    vertex(pt[0], pt[1]);
  }
  endShape(CLOSE);

  // Eye center anchors
  float[] leftEye = grid.leftEyeCenter();
  float[] rightEye = grid.rightEyeCenter();
  fill(251, 113, 133);
  noStroke();
  circle(leftEye[0], leftEye[1], 7);
  circle(rightEye[0], rightEye[1], 7);

  // Side readout panel
  fill(255, 241, 242);
  textSize(24);
  text(active.label() + " Grid", width - 230, 88);
  fill(200, 198, 210);
  textSize(13);
  text("L/W Ratio: " + nf(active.idealHeightToWidth(), 1, 2), width - 230, 126);
  text("Forehead/Cheek: " + nf(active.idealForeheadToCheekbone(), 1, 2), width - 230, 150);
  text("Jaw/Cheek: " + nf(active.idealJawToCheekbone(), 1, 2), width - 230, 174);
  text("Jaw Angle: " + nf(active.idealJawAngleDegrees(), 3, 0) + " deg", width - 230, 198);
  text("Dataset Share: " + nf(stat.percent(), 1, 1) + "%", width - 230, 232);
  textSize(11);
  fill(150, 148, 160);
  text("Click anywhere to cycle shapes", width - 230, height - 36);
}

void mousePressed() {
  shapeIndex = (shapeIndex + 1) % allShapes.length;
}
