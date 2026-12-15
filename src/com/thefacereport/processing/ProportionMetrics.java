package com.thefacereport.processing;

import java.util.Arrays;

/**
 * Immutable facial geometry measurements and normalized proportion ratios for
 * portrait drawing, procedural illustration, and geometric shape classification.
 *
 * <p>All outputs are descriptive geometric ratios (length/width, forehead/cheekbone,
 * jaw/cheekbone, facial thirds, facial fifths). No clinical, medical, or beauty-score
 * metrics are computed.</p>
 */
public final class ProportionMetrics {
    /** Classical hairline-to-chin golden ratio reference (phi). */
    public static final float CLASSICAL_PHI = 1.618f;

    /** Visible-window (upper forehead to chin) height/width equivalent of phi. */
    public static final float VISIBLE_WINDOW_PHI = 1.38f;

    /** Classical equal facial third target (33.33%). */
    public static final float CLASSICAL_THIRD_PCT = 100.0f / 3.0f;

    /** Classical equal facial fifth fraction (0.20 of ear-to-ear face width). */
    public static final float CLASSICAL_FIFTH_FRACTION = 0.20f;

    private final float faceLength;
    private final float foreheadWidth;
    private final float cheekboneWidth;
    private final float jawWidth;
    private final float jawAngleDegrees;

    private final float heightToWidth;
    private final float foreheadToCheekbone;
    private final float jawToCheekbone;
    private final float cheekboneToJaw;

    private final float upperThirdPct;
    private final float middleThirdPct;
    private final float lowerThirdPct;
    private final float[] facialFifths;

    private ProportionMetrics(
            float faceLength,
            float foreheadWidth,
            float cheekboneWidth,
            float jawWidth,
            float jawAngleDegrees,
            float upperThirdPct,
            float middleThirdPct,
            float lowerThirdPct,
            float[] facialFifths
    ) {
        this.faceLength = faceLength;
        this.foreheadWidth = foreheadWidth;
        this.cheekboneWidth = cheekboneWidth;
        this.jawWidth = jawWidth;
        this.jawAngleDegrees = jawAngleDegrees;
        this.heightToWidth = faceLength / cheekboneWidth;
        this.foreheadToCheekbone = foreheadWidth / cheekboneWidth;
        this.jawToCheekbone = jawWidth / cheekboneWidth;
        this.cheekboneToJaw = cheekboneWidth / jawWidth;
        this.upperThirdPct = upperThirdPct;
        this.middleThirdPct = middleThirdPct;
        this.lowerThirdPct = lowerThirdPct;
        this.facialFifths = Arrays.copyOf(facialFifths, 5);
    }

    /**
     * Constructs proportion metrics from linear measurements (pixels, millimeters, or normalized units).
     *
     * @param faceLength      vertical span from forehead anchor to chin bottom (&gt; 0)
     * @param foreheadWidth   horizontal width across forehead temples (&gt; 0)
     * @param cheekboneWidth  bizygomatic width across cheekbones (&gt; 0)
     * @param jawWidth        bigonial width across jaw corners (&gt; 0)
     * @param jawAngleDegrees angle at the jaw corner between chin and cheekbone in degrees (60..175)
     * @return immutable {@link ProportionMetrics} instance
     */
    public static ProportionMetrics fromMeasurements(
            float faceLength,
            float foreheadWidth,
            float cheekboneWidth,
            float jawWidth,
            float jawAngleDegrees
    ) {
        requirePositive("faceLength", faceLength);
        requirePositive("foreheadWidth", foreheadWidth);
        requirePositive("cheekboneWidth", cheekboneWidth);
        requirePositive("jawWidth", jawWidth);
        if (!Float.isFinite(jawAngleDegrees) || jawAngleDegrees < 60f || jawAngleDegrees > 175f) {
            throw new IllegalArgumentException("jawAngleDegrees must be between 60 and 175");
        }
        return new ProportionMetrics(
                faceLength,
                foreheadWidth,
                cheekboneWidth,
                jawWidth,
                jawAngleDegrees,
                CLASSICAL_THIRD_PCT,
                CLASSICAL_THIRD_PCT,
                CLASSICAL_THIRD_PCT,
                new float[]{0.2f, 0.2f, 0.2f, 0.2f, 0.2f}
        );
    }

    /**
     * Constructs proportion metrics directly from ratios (cheekbone width normalized to {@code 1.0}).
     */
    public static ProportionMetrics fromRatios(
            float heightToWidth,
            float foreheadToCheekbone,
            float cheekboneToJaw,
            float jawAngleDegrees
    ) {
        requirePositive("heightToWidth", heightToWidth);
        requirePositive("foreheadToCheekbone", foreheadToCheekbone);
        requirePositive("cheekboneToJaw", cheekboneToJaw);
        return fromMeasurements(
                heightToWidth,
                foreheadToCheekbone,
                1.0f,
                1.0f / cheekboneToJaw,
                jawAngleDegrees
        );
    }

    /**
     * Computes facial widths, height, jaw angle, and facial thirds directly from 2D {@code [x, y]}
     * landmark coordinates.
     */
    public static ProportionMetrics fromLandmarks(
            float[] foreheadTop,
            float[] browLine,
            float[] noseBase,
            float[] chin,
            float[] leftForehead,
            float[] rightForehead,
            float[] leftCheek,
            float[] rightCheek,
            float[] leftJaw,
            float[] rightJaw
    ) {
        float foreheadW = dist(leftForehead, rightForehead);
        float cheekW = dist(leftCheek, rightCheek);
        float jawW = dist(leftJaw, rightJaw);
        float length = dist(foreheadTop, chin);
        float leftAngle = angleAtVertexDegrees(leftJaw, chin, leftCheek);
        float rightAngle = angleAtVertexDegrees(rightJaw, chin, rightCheek);
        float avgJawAngle = (leftAngle + rightAngle) * 0.5f;

        float upper = dist(foreheadTop, browLine);
        float middle = dist(browLine, noseBase);
        float lower = dist(noseBase, chin);
        float[] thirds = facialThirds(upper, middle, lower);

        return fromMeasurements(length, foreheadW, cheekW, jawW, avgJawAngle)
                .withThirds(thirds[0], thirds[1], thirds[2]);
    }

    /**
     * Normalizes three vertical facial segment heights (upper, middle, lower) into percentages
     * summing to {@code 100.0}.
     */
    public static float[] facialThirds(float upperHeight, float middleHeight, float lowerHeight) {
        requirePositive("upperHeight", upperHeight);
        requirePositive("middleHeight", middleHeight);
        requirePositive("lowerHeight", lowerHeight);
        float sum = upperHeight + middleHeight + lowerHeight;
        return new float[]{
                (upperHeight / sum) * 100.0f,
                (middleHeight / sum) * 100.0f,
                (lowerHeight / sum) * 100.0f
        };
    }

    /**
     * Normalizes five ear-to-ear horizontal width segments into fractions summing to {@code 1.0}.
     */
    public static float[] facialFifths(
            float leftTemple,
            float leftEye,
            float intercanthal,
            float rightEye,
            float rightTemple
    ) {
        requirePositive("leftTemple", leftTemple);
        requirePositive("leftEye", leftEye);
        requirePositive("intercanthal", intercanthal);
        requirePositive("rightEye", rightEye);
        requirePositive("rightTemple", rightTemple);
        float sum = leftTemple + leftEye + intercanthal + rightEye + rightTemple;
        return new float[]{
                leftTemple / sum,
                leftEye / sum,
                intercanthal / sum,
                rightEye / sum,
                rightTemple / sum
        };
    }

    /** Returns a copy of these metrics with normalized facial thirds computed from segment heights. */
    public ProportionMetrics withThirds(float upperHeight, float middleHeight, float lowerHeight) {
        float[] t = facialThirds(upperHeight, middleHeight, lowerHeight);
        return new ProportionMetrics(
                faceLength, foreheadWidth, cheekboneWidth, jawWidth, jawAngleDegrees,
                t[0], t[1], t[2], facialFifths
        );
    }

    /** Returns a copy of these metrics with normalized facial fifths computed from horizontal spans. */
    public ProportionMetrics withFifths(
            float leftTemple,
            float leftEye,
            float intercanthal,
            float rightEye,
            float rightTemple
    ) {
        float[] f = facialFifths(leftTemple, leftEye, intercanthal, rightEye, rightTemple);
        return new ProportionMetrics(
                faceLength, foreheadWidth, cheekboneWidth, jawWidth, jawAngleDegrees,
                upperThirdPct, middleThirdPct, lowerThirdPct, f
        );
    }

    public float faceLength() {
        return faceLength;
    }

    public float foreheadWidth() {
        return foreheadWidth;
    }

    public float cheekboneWidth() {
        return cheekboneWidth;
    }

    public float jawWidth() {
        return jawWidth;
    }

    public float jawAngleDegrees() {
        return jawAngleDegrees;
    }

    /** Face length divided by cheekbone width. */
    public float heightToWidth() {
        return heightToWidth;
    }

    /** Forehead width divided by cheekbone width. */
    public float foreheadToCheekbone() {
        return foreheadToCheekbone;
    }

    /** Jaw width divided by cheekbone width. */
    public float jawToCheekbone() {
        return jawToCheekbone;
    }

    /** Cheekbone width divided by jaw width (taper index; higher = more tapered chin). */
    public float cheekboneToJaw() {
        return cheekboneToJaw;
    }

    /** Upper facial third share in percent (0..100). */
    public float upperThirdPct() {
        return upperThirdPct;
    }

    /** Middle facial third share in percent (0..100). */
    public float middleThirdPct() {
        return middleThirdPct;
    }

    /** Lower facial third share in percent (0..100). */
    public float lowerThirdPct() {
        return lowerThirdPct;
    }

    /** Defensive copy of the 5 ear-to-ear horizontal width fractions summing to {@code 1.0}. */
    public float[] facialFifths() {
        return Arrays.copyOf(facialFifths, facialFifths.length);
    }

    /** Signed difference from classical golden ratio {@code 1.618}. */
    public float deltaFromClassicalPhi() {
        return heightToWidth - CLASSICAL_PHI;
    }

    /** Signed difference from visible-window phi reference {@code 1.38}. */
    public float deltaFromVisiblePhi() {
        return heightToWidth - VISIBLE_WINDOW_PHI;
    }

    /** Computes 2D Euclidean distance between two {@code [x, y]} points. */
    public static float dist(float[] a, float[] b) {
        if (a == null || b == null || a.length < 2 || b.length < 2) {
            throw new IllegalArgumentException("Points must be non-null [x, y] arrays");
        }
        float dx = a[0] - b[0];
        float dy = a[1] - b[1];
        return (float) Math.hypot(dx, dy);
    }

    /** Computes interior angle at {@code vertex} between rays {@code vertex->a} and {@code vertex->b} in degrees. */
    public static float angleAtVertexDegrees(float[] vertex, float[] a, float[] b) {
        float ux = a[0] - vertex[0];
        float uy = a[1] - vertex[1];
        float vx = b[0] - vertex[0];
        float vy = b[1] - vertex[1];
        double mag = Math.hypot(ux, uy) * Math.hypot(vx, vy);
        if (mag <= 1e-9) {
            throw new IllegalArgumentException("Degenerate zero-length ray for angle calculation");
        }
        double cos = Math.max(-1.0, Math.min(1.0, (ux * vx + uy * vy) / mag));
        return (float) Math.toDegrees(Math.acos(cos));
    }

    private static void requirePositive(String name, float value) {
        if (!Float.isFinite(value) || value <= 0f) {
            throw new IllegalArgumentException(name + " must be a finite positive number");
        }
    }

    @Override
    public String toString() {
        return String.format(
                java.util.Locale.ROOT,
                "ProportionMetrics[L/W=%.2f, F/C=%.2f, J/C=%.2f, jawAngle=%.1f deg, thirds=%.1f/%.1f/%.1f]",
                heightToWidth, foreheadToCheekbone, jawToCheekbone, jawAngleDegrees,
                upperThirdPct, middleThirdPct, lowerThirdPct
        );
    }
}
