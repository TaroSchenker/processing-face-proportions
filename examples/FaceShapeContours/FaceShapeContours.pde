import com.thefacereport.processing.*;

FaceProportions fp;

void setup() {
  size(920, 560);
  fp = new FaceProportions(this);
  noLoop();
}

void draw() {
  background(20, 20, 23);

  fill(255, 241, 242);
  textSize(22);
  text("Six Canonical Face Shape Contours — The Face Report", 42, 48);

  fill(170, 168, 180);
  textSize(12);
  text("Bundled dataset: 2,048,842 analyses (Aug-Oct 2026, CC-BY 4.0, DOI 10.5281/zenodo.24868025)", 42, 70);

  FaceShape[] shapes = FaceShape.values();
  int cols = 3;
  float cellW = (width - 84) / float(cols);
  float cellH = 220;

  for (int i = 0; i < shapes.length; i++) {
    FaceShape shape = shapes[i];
    int col = i % cols;
    int row = i / cols;
    float cx = 42 + col * cellW + cellW * 0.5;
    float cy = 110 + row * cellH + 92;

    float[][] pts = fp.contour(shape, cx, cy, 110, 84);
    DatasetStats.ShapeStat stat = fp.statFor(shape);

    fill(29, 29, 33);
    stroke(62, 62, 70);
    strokeWeight(1);
    rect(42 + col * cellW + 10, 102 + row * cellH, cellW - 20, cellH - 18, 12);

    fill(159, 18, 57, 42);
    stroke(251, 113, 133);
    strokeWeight(2);
    beginShape();
    for (float[] pt : pts) {
      vertex(pt[0], pt[1]);
    }
    endShape(CLOSE);

    fill(255, 241, 242);
    textAlign(CENTER);
    textSize(14);
    text(shape.label() + "  (" + nf(stat.percent(), 1, 1) + "%)", cx, 102 + row * cellH + cellH - 34);
    textAlign(LEFT);
  }
}
