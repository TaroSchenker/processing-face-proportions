package com.thefacereport.processing;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Zero-dependency Processing 4 library for facial proportion math, deterministic 6-shape
 * classification, procedural portrait proportion grids &amp; face contours, eyewear silhouette
 * geometry, and bundled 2.05M-analysis reference statistics from The Face Report.
 *
 * <p>Documentation, REST API, and MCP server: https://thefacereport.com/developers</p>
 */
public class FaceProportions {
    public static final String VERSION = "1.0.0";

    // Calibrated shared feature scales and weights matching The Face Report Engine v4
    private static final float TOL_HEIGHT_TO_WIDTH = 0.10f;
    private static final float TOL_FOREHEAD_TO_CHEEK = 0.07f;
    private static final float TOL_CHEEK_TO_JAW = 0.10f;
    private static final float TOL_JAW_ANGLE = 10.0f;

    private static final float WEIGHT_HEIGHT_TO_WIDTH = 5.0f / 17.0f;
    private static final float WEIGHT_FOREHEAD_TO_CHEEK = 4.0f / 17.0f;
    private static final float WEIGHT_CHEEK_TO_JAW = 5.0f / 17.0f;
    private static final float WEIGHT_JAW_ANGLE = 3.0f / 17.0f;

    /** Creates a standalone FaceProportions helper instance. */
    public FaceProportions() {
    }

    /**
     * Processing-idiomatic constructor accepting {@code this} (the sketch {@code PApplet}).
     *
     * @param parent optional Processing sketch {@code PApplet} instance
     */
    public FaceProportions(Object parent) {
    }

    /** Returns the semantic library version ({@code "1.0.0"}). */
    public static String version() {
        return VERSION;
    }

    /** Returns all 6 supported {@link FaceShape} enum values. */
    public List<FaceShape> shapes() {
        return Collections.unmodifiableList(Arrays.asList(FaceShape.values()));
    }

    /** Looks up a {@link FaceShape} by case-insensitive slug or label (e.g. {@code "oval"}). */
    public FaceShape shapeBySlug(String slug) {
        return FaceShape.fromSlug(slug);
    }

    /** Computes immutable {@link ProportionMetrics} from linear measurements. */
    public ProportionMetrics measure(
            float faceLength,
            float foreheadWidth,
            float cheekboneWidth,
            float jawWidth,
            float jawAngleDegrees
    ) {
        return ProportionMetrics.fromMeasurements(
                faceLength, foreheadWidth, cheekboneWidth, jawWidth, jawAngleDegrees
        );
    }

    /** Classifies a {@link ProportionMetrics} measurement set into one of the 6 face shapes. */
    public ClassificationResult classify(ProportionMetrics metrics) {
        if (metrics == null) {
            throw new IllegalArgumentException("metrics must not be null");
        }
        return classify(
                metrics.heightToWidth(),
                metrics.foreheadToCheekbone(),
                metrics.cheekboneToJaw(),
                metrics.jawAngleDegrees()
        );
    }

    /**
     * Deterministically classifies four facial proportion ratios into one of the 6 face shapes
     * using weighted standardized Euclidean distance without clipping.
     *
     * @param heightToWidth       face length divided by cheekbone width
     * @param foreheadToCheekbone forehead width divided by cheekbone width
     * @param cheekboneToJaw      cheekbone width divided by jaw width
     * @param jawAngleDegrees     jaw corner angle in degrees
     * @return {@link ClassificationResult} with winner, runner-up, margin, and profile proximities
     */
    public ClassificationResult classify(
            float heightToWidth,
            float foreheadToCheekbone,
            float cheekboneToJaw,
            float jawAngleDegrees
    ) {
        Map<FaceShape, Float> distances = new EnumMap<>(FaceShape.class);
        Map<FaceShape, Float> proximity = new EnumMap<>(FaceShape.class);

        FaceShape best = null;
        FaceShape secondBest = null;
        float bestDist = Float.POSITIVE_INFINITY;
        float secondDist = Float.POSITIVE_INFINITY;

        for (FaceShape candidate : FaceShape.values()) {
            float dH = (heightToWidth - candidate.idealHeightToWidth()) / TOL_HEIGHT_TO_WIDTH;
            float dF = (foreheadToCheekbone - candidate.idealForeheadToCheekbone()) / TOL_FOREHEAD_TO_CHEEK;
            float dJ = (cheekboneToJaw - candidate.idealCheekboneToJaw()) / TOL_CHEEK_TO_JAW;
            float dA = (jawAngleDegrees - candidate.idealJawAngleDegrees()) / TOL_JAW_ANGLE;

            float dist = (float) Math.sqrt(
                    dH * dH * WEIGHT_HEIGHT_TO_WIDTH
                            + dF * dF * WEIGHT_FOREHEAD_TO_CHEEK
                            + dJ * dJ * WEIGHT_CHEEK_TO_JAW
                            + dA * dA * WEIGHT_JAW_ANGLE
            );
            float prox = 100.0f / (1.0f + dist);
            distances.put(candidate, dist);
            proximity.put(candidate, prox);

            if (dist < bestDist) {
                secondBest = best;
                secondDist = bestDist;
                best = candidate;
                bestDist = dist;
            } else if (dist < secondDist) {
                secondBest = candidate;
                secondDist = dist;
            }
        }

        float margin = secondDist - bestDist;
        return new ClassificationResult(best, secondBest, margin, distances, proximity);
    }

    /**
     * Classifies a face shape from four qualitative observation tokens matching The Face Report's
     * MCP classifier:
     * <ul>
     *   <li>{@code faceLength}: {@code "about_equal"}, {@code "slightly_longer"}, or {@code "much_longer"}</li>
     *   <li>{@code forehead}: {@code "narrower"}, {@code "about_same"}, or {@code "as_wide_or_wider"}</li>
     *   <li>{@code jawWidth}: {@code "nearly_as_wide"}, {@code "somewhat_narrower"}, or {@code "much_narrower"}</li>
     *   <li>{@code jawline}: {@code "rounded"}, {@code "soft"}, or {@code "angular"}</li>
     * </ul>
     */
    public ClassificationResult classifyObservations(
            String faceLength,
            String forehead,
            String jawWidth,
            String jawline
    ) {
        float hw = mapFaceLength(faceLength);
        float fh = mapForehead(forehead);
        float cj = mapJawWidth(jawWidth);
        float ja = mapJawline(jawline);
        return classify(hw, fh, cj, ja);
    }

    /** Generates a closed {@code float[segments][2]} face contour for a canonical {@link FaceShape}. */
    public float[][] contour(FaceShape shape, float centerX, float centerY, float faceWidth, int segments) {
        return PortraitGeometry.faceContour(shape, centerX, centerY, faceWidth, segments);
    }

    /** Generates a closed {@code float[segments][2]} face contour from custom {@link ProportionMetrics}. */
    public float[][] contour(ProportionMetrics metrics, float centerX, float centerY, float faceWidth, int segments) {
        return PortraitGeometry.faceContour(metrics, centerX, centerY, faceWidth, segments);
    }

    /** Generates a classical portrait proportion grid sized for a {@link FaceShape}. */
    public PortraitGeometry.PortraitGrid grid(FaceShape shape, float centerX, float centerY, float faceWidth) {
        if (shape == null) {
            throw new IllegalArgumentException("shape must not be null");
        }
        return PortraitGeometry.proportionGrid(centerX, centerY, faceWidth, shape.idealHeightToWidth());
    }

    /** Generates a classical portrait proportion grid for an arbitrary {@code heightToWidth} ratio. */
    public PortraitGeometry.PortraitGrid grid(float centerX, float centerY, float faceWidth, float heightToWidth) {
        return PortraitGeometry.proportionGrid(centerX, centerY, faceWidth, heightToWidth);
    }

    /** Generates ready-to-draw eyewear silhouette polylines positioned on a portrait's eye line. */
    public EyewearFrame eyewear(EyewearFrame.FrameStyle style, float centerX, float eyeY, float faceWidth) {
        return EyewearFrame.generate(style, centerX, eyeY, faceWidth);
    }

    /** Returns recommended eyewear frame styles for a given {@link FaceShape}. */
    public List<EyewearFrame.FrameStyle> recommendedFrames(FaceShape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("shape must not be null");
        }
        return shape.recommendedFrames();
    }

    /** Returns all 6 bundled 2.05M-analysis dataset statistics rows (most to least common). */
    public List<DatasetStats.ShapeStat> stats() {
        return DatasetStats.all();
    }

    /** Returns the bundled 2.05M-analysis statistics row for a specific {@link FaceShape}. */
    public DatasetStats.ShapeStat statFor(FaceShape shape) {
        return DatasetStats.forShape(shape);
    }

    private static float mapFaceLength(String token) {
        String norm = cleanToken(token);
        switch (norm) {
            case "about_equal": return 1.12f;
            case "slightly_longer": return 1.24f;
            case "much_longer": return 1.36f;
            default:
                throw new IllegalArgumentException("Invalid faceLength token: " + token);
        }
    }

    private static float mapForehead(String token) {
        String norm = cleanToken(token);
        switch (norm) {
            case "narrower": return 0.83f;
            case "about_same": return 0.88f;
            case "as_wide_or_wider": return 0.93f;
            default:
                throw new IllegalArgumentException("Invalid forehead token: " + token);
        }
    }

    private static float mapJawWidth(String token) {
        String norm = cleanToken(token);
        switch (norm) {
            case "nearly_as_wide": return 1.19f;
            case "somewhat_narrower": return 1.27f;
            case "much_narrower": return 1.37f;
            default:
                throw new IllegalArgumentException("Invalid jawWidth token: " + token);
        }
    }

    private static float mapJawline(String token) {
        String norm = cleanToken(token);
        switch (norm) {
            case "rounded": return 140.0f;
            case "soft": return 134.0f;
            case "angular": return 127.0f;
            default:
                throw new IllegalArgumentException("Invalid jawline token: " + token);
        }
    }

    private static String cleanToken(String token) {
        if (token == null) {
            throw new IllegalArgumentException("Observation token must not be null");
        }
        return token.trim().toLowerCase(Locale.ROOT);
    }
}
