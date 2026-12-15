import com.thefacereport.processing.ClassificationResult;
import com.thefacereport.processing.DatasetStats;
import com.thefacereport.processing.EyewearFrame;
import com.thefacereport.processing.FaceProportions;
import com.thefacereport.processing.FaceShape;
import com.thefacereport.processing.PortraitGeometry;
import com.thefacereport.processing.ProportionMetrics;

import java.util.List;

/** Standalone zero-dependency unit test suite for FaceProportions v1.0.0. */
public class FaceProportionsTest {
    private static int passed = 0;

    private static void check(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError("FAILED: " + msg);
        }
        passed++;
    }

    private static void checkClose(float actual, float expected, float eps, String msg) {
        if (Math.abs(actual - expected) > eps) {
            throw new AssertionError(
                    "FAILED: " + msg + " (expected " + expected + ", got " + actual + ")"
            );
        }
        passed++;
    }

    public static void main(String[] args) {
        FaceProportions fp = new FaceProportions(null);

        // 1. Version & shape metadata
        check("1.0.0".equals(FaceProportions.version()), "version is 1.0.0");
        check(fp.shapes().size() == 6, "6 face shapes present");
        check(fp.shapeBySlug("OVAL") == FaceShape.OVAL, "case-insensitive lookup oval");
        check(fp.shapeBySlug("unknown") == null, "unknown slug returns null");

        // 2. Every shape's own centroid must classify back to itself cleanly (margin > 0.35)
        for (FaceShape shape : FaceShape.values()) {
            ProportionMetrics m = ProportionMetrics.fromRatios(
                    shape.idealHeightToWidth(),
                    shape.idealForeheadToCheekbone(),
                    shape.idealCheekboneToJaw(),
                    shape.idealJawAngleDegrees()
            );
            ClassificationResult res = fp.classify(m);
            check(res.shape() == shape, "centroid classifies to " + shape.label());
            checkClose(res.winningProximity(), 100.0f, 0.01f, "exact centroid proximity == 100");
            check(!res.isBorderline(), "exact centroid is not borderline for " + shape.label());
            check(res.margin() > 0.35f, "margin > 0.35 for centroid " + shape.label());
            check(res.distances().size() == 6, "6 distance entries returned");
        }

        // 3. Observation classifier matches canonical shapes
        check(
                fp.classifyObservations("slightly_longer", "about_same", "somewhat_narrower", "soft").shape()
                        == FaceShape.OVAL,
                "observations -> OVAL"
        );
        check(
                fp.classifyObservations("about_equal", "about_same", "nearly_as_wide", "rounded").shape()
                        == FaceShape.ROUND,
                "observations -> ROUND"
        );
        check(
                fp.classifyObservations("about_equal", "as_wide_or_wider", "nearly_as_wide", "angular").shape()
                        == FaceShape.SQUARE,
                "observations -> SQUARE"
        );
        check(
                fp.classifyObservations("slightly_longer", "as_wide_or_wider", "much_narrower", "soft").shape()
                        == FaceShape.HEART,
                "observations -> HEART"
        );
        check(
                fp.classifyObservations("slightly_longer", "narrower", "much_narrower", "angular").shape()
                        == FaceShape.DIAMOND,
                "observations -> DIAMOND"
        );
        check(
                fp.classifyObservations("much_longer", "about_same", "somewhat_narrower", "soft").shape()
                        == FaceShape.OBLONG,
                "observations -> OBLONG"
        );

        // 4. Linear measurement, thirds, fifths, and 2D landmark computation
        ProportionMetrics measured = fp.measure(248f, 176f, 200f, 158f, 135f)
                .withThirds(60f, 70f, 70f)
                .withFifths(38f, 41f, 42f, 41f, 38f);
        checkClose(measured.heightToWidth(), 1.24f, 0.001f, "L/W == 1.24");
        checkClose(measured.foreheadToCheekbone(), 0.88f, 0.001f, "F/C == 0.88");
        checkClose(measured.jawToCheekbone(), 0.79f, 0.001f, "J/C == 0.79");
        checkClose(
                measured.upperThirdPct() + measured.middleThirdPct() + measured.lowerThirdPct(),
                100.0f,
                0.01f,
                "thirds sum to 100%"
        );
        float fifthSum = 0f;
        for (float f : measured.facialFifths()) {
            fifthSum += f;
        }
        checkClose(fifthSum, 1.0f, 0.001f, "fifths sum to 1.0");

        ProportionMetrics fromPts = ProportionMetrics.fromLandmarks(
                new float[]{100f, 20f},   // foreheadTop
                new float[]{100f, 90f},   // browLine
                new float[]{100f, 160f},  // noseBase
                new float[]{100f, 230f},  // chin
                new float[]{26f, 55f},    // leftForehead
                new float[]{174f, 55f},   // rightForehead
                new float[]{16f, 120f},   // leftCheek
                new float[]{184f, 120f},  // rightCheek
                new float[]{34f, 190f},   // leftJaw
                new float[]{166f, 190f}   // rightJaw
        );
        checkClose(fromPts.faceLength(), 210f, 0.01f, "landmark faceLength == 210");
        checkClose(fromPts.cheekboneWidth(), 168f, 0.01f, "landmark cheekboneWidth == 168");
        checkClose(fromPts.upperThirdPct(), 33.33f, 0.1f, "equal landmark thirds == 33.33%");
        check(fromPts.jawAngleDegrees() > 110f && fromPts.jawAngleDegrees() < 160f, "landmark jaw angle realistic");

        // 5. Bundled 2.05M-analysis dataset statistics
        List<DatasetStats.ShapeStat> stats = fp.stats();
        check(stats.size() == 6, "6 dataset stat rows");
        int totalSum = 0;
        for (DatasetStats.ShapeStat row : stats) {
            totalSum += row.analyses();
            check(
                    row.augustAnalyses() + row.septemberAnalyses() + row.octoberAnalyses() == row.analyses(),
                    "monthly breakdown sums to total for " + row.shape().label()
            );
        }
        check(totalSum == DatasetStats.TOTAL_ANALYSES, "dataset sum == 2,048,842");
        check(DatasetStats.TOTAL_ANALYSES == 2_048_842, "TOTAL_ANALYSES == 2,048,842");
        check("10.5281/zenodo.24868025".equals(DatasetStats.DOI), "Zenodo DOI exact");
        check("CC-BY-4.0".equals(DatasetStats.LICENSE), "CC-BY-4.0 license exact");
        check(DatasetStats.mostCommon().shape() == FaceShape.OVAL, "most common is Oval");
        check(DatasetStats.rarest().shape() == FaceShape.DIAMOND, "rarest is Diamond");

        // 6. Eyewear silhouette geometry helpers
        for (FaceShape shape : FaceShape.values()) {
            List<EyewearFrame.FrameStyle> recs = fp.recommendedFrames(shape);
            check(!recs.isEmpty(), "non-empty recommended frames for " + shape.label());
            for (EyewearFrame.FrameStyle style : recs) {
                EyewearFrame frame = fp.eyewear(style, 320f, 220f, 200f);
                check(frame.leftLens().length == 48, "48 vertices on left lens");
                check(frame.rightLens().length == 48, "48 vertices on right lens");
                check(frame.bridge().length == 9, "9 vertices on bridge");
                check(frame.frameWidth() > 150f && frame.frameWidth() < 210f, "frame width scaled to faceWidth");
                for (float[] pt : frame.leftLens()) {
                    check(Float.isFinite(pt[0]) && Float.isFinite(pt[1]), "finite left lens coordinates");
                }
            }
        }
        check(fp.eyewear(EyewearFrame.FrameStyle.BROWLINE, 200f, 150f, 180f).browBar() != null, "browline has brow bar");
        check(fp.eyewear(EyewearFrame.FrameStyle.ROUND, 200f, 150f, 180f).browBar() == null, "round has no brow bar");

        // 7. Procedural portrait contours & proportion grid
        for (FaceShape shape : FaceShape.values()) {
            float[][] pts = fp.contour(shape, 400f, 300f, 200f, 72);
            check(pts.length == 72, "72 contour vertices for " + shape.label());
            float minX = Float.POSITIVE_INFINITY, maxX = Float.NEGATIVE_INFINITY;
            float minY = Float.POSITIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
            for (float[] p : pts) {
                check(Float.isFinite(p[0]) && Float.isFinite(p[1]), "finite contour vertex");
                minX = Math.min(minX, p[0]);
                maxX = Math.max(maxX, p[0]);
                minY = Math.min(minY, p[1]);
                maxY = Math.max(maxY, p[1]);
            }
            float spanW = maxX - minX;
            float spanH = maxY - minY;
            check(spanW > 180f && spanW < 235f, "contour width reasonable for " + shape.label());
            check(spanH > 200f && spanH < 290f, "contour height reasonable for " + shape.label());
        }

        PortraitGeometry.PortraitGrid grid = fp.grid(FaceShape.OVAL, 300f, 250f, 200f);
        check(grid.horizontalLines().length == 6, "6 horizontal portrait guides");
        check(grid.verticalLines().length == 6, "6 vertical facial-fifths guides");
        checkClose(grid.fifthsX()[5] - grid.fifthsX()[0], 200f, 0.01f, "fifths span full faceWidth");
        check(grid.hairlineY() < grid.browY() && grid.browY() < grid.eyeY()
                && grid.eyeY() < grid.noseBaseY() && grid.noseBaseY() < grid.mouthY()
                && grid.mouthY() < grid.chinY(), "vertical landmarks strictly ordered top to bottom");

        // 8. Input validation rejects bad values cleanly
        boolean threw = false;
        try {
            fp.measure(-10f, 100f, 120f, 90f, 135f);
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        check(threw, "negative faceLength throws IllegalArgumentException");

        System.out.println("FaceProportionsTest: ALL " + passed + " ASSERTIONS PASSED.");
    }
}
