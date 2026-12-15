# FaceProportions for Processing 4

A zero-dependency Java 11+ library for [Processing](https://processing.org/) built for portrait artists, generative illustrators, and computational art sketches.

## Features

- **Facial Proportion Ratios (`ProportionMetrics`)** — Computes length-to-width, forehead-to-cheekbone, jaw-to-cheekbone, jaw corner angle, normalized facial thirds (upper/middle/lower), and ear-to-ear facial fifths from linear measurements or 2D landmark coordinates.
- **Deterministic 6-Shape Classifier (`FaceProportions.classify`)** — Classifies ratios or four qualitative observations into `Oval`, `Round`, `Square`, `Heart`, `Diamond`, or `Oblong` via weighted standardized Euclidean distance, reporting winner, runner-up, and boundary margin.
- **Procedural Portrait Contours & Grids (`PortraitGeometry`)** — Generates closed `float[N][2]` face silhouettes for each shape (or custom metrics) and classical thirds/fifths construction grids usable directly with Processing `beginShape()`/`vertex()` and `line()`.
- **Eyewear Frame Silhouettes (`EyewearFrame`)** — Generates ready-to-draw 2D lens, bridge, temple, and brow-bar polylines (`Rectangular`, `Round`, `Oval`, `Aviator`, `Cat-eye`, `Wayfarer`, `Browline`, `Rimless`, `Oversized Round`) mapped to each face shape.
- **Bundled 2.05M-Analysis Dataset (`DatasetStats`)** — Includes The Face Report's published 2,048,842-analysis face-shape distribution (1 August to 31 October 2026, CC-BY 4.0, DOI `10.5281/zenodo.24868025`) with full methodological disclosure.
- **Zero Dependencies & Offline** — Pure Java 11+ standard library; no external JARs, network calls, clinical claims, or beauty scores.

## Quick Start

```java
import com.thefacereport.processing.*;

FaceProportions fp;

void setup() {
  size(640, 480);
  fp = new FaceProportions(this);

  ProportionMetrics m = fp.measure(248, 176, 200, 158, 135);
  ClassificationResult res = fp.classify(m);
  println(res); // ClassificationResult[shape=Oval, runnerUp=Oblong, margin=...]
}

void draw() {
  background(20, 20, 23);
  float[][] pts = fp.contour(FaceShape.OVAL, width * 0.5, height * 0.5, 220, 96);
  noFill();
  stroke(255, 241, 242);
  beginShape();
  for (float[] p : pts) {
    vertex(p[0], p[1]);
  }
  endShape(CLOSE);
}
```

## Examples Included

1. **`ProportionGrid`** — Interactive facial thirds/fifths construction grid and contour inspector across all 6 face shapes.
2. **`FaceShapeContours`** — Side-by-side contact sheet of all 6 canonical face shapes annotated with bundled 2.05M-analysis dataset shares.
3. **`EyewearFrameOverlay`** — Cycles through recommended eyewear silhouettes fitted over each face shape's procedural contour.

## Installation

1. Download `FaceProportions.zip` from [Releases](https://github.com/TaroSchenker/processing-face-proportions/releases/latest).
2. Unzip into your Processing `libraries/` folder (or install via Processing Contribution Manager once indexed).
3. Restart Processing and open **File -> Examples -> Contributed Libraries -> FaceProportions**.

## Links & Licensing

- Developer Documentation, REST API & MCP Server: https://thefacereport.com/developers
- Interactive Face Shape Tool: https://thefacereport.com/tools/face-shape
- Published Statistics (CC-BY 4.0, DOI `10.5281/zenodo.24868025`): https://thefacereport.com/guides/face-shape-statistics
- Library Code License: MIT
