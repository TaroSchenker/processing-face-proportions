package com.thefacereport.processing;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Deterministic 6-shape classification result computed via weighted standardized
 * Euclidean distance to each {@link FaceShape}'s calibrated proportion profile.
 */
public final class ClassificationResult {
    /** Margin threshold below which a face sits near the boundary of two shapes. */
    public static final float BORDERLINE_MARGIN = 0.25f;

    private final FaceShape shape;
    private final FaceShape runnerUp;
    private final float margin;
    private final Map<FaceShape, Float> distances;
    private final Map<FaceShape, Float> profileProximity;

    ClassificationResult(
            FaceShape shape,
            FaceShape runnerUp,
            float margin,
            Map<FaceShape, Float> distances,
            Map<FaceShape, Float> profileProximity
    ) {
        this.shape = shape;
        this.runnerUp = runnerUp;
        this.margin = margin;
        this.distances = Collections.unmodifiableMap(new EnumMap<>(distances));
        this.profileProximity = Collections.unmodifiableMap(new EnumMap<>(profileProximity));
    }

    /** Primary classified {@link FaceShape}. */
    public FaceShape shape() {
        return shape;
    }

    /** Second-closest {@link FaceShape}. */
    public FaceShape runnerUp() {
        return runnerUp;
    }

    /** Standardized distance advantage of the winning shape over the runner-up (0 = exact tie). */
    public float margin() {
        return margin;
    }

    /** Returns {@code true} when {@link #margin()} is below {@link #BORDERLINE_MARGIN}. */
    public boolean isBorderline() {
        return margin < BORDERLINE_MARGIN;
    }

    /** Standardized Euclidean distance to each of the 6 face-shape centroids (lower = closer). */
    public Map<FaceShape, Float> distances() {
        return distances;
    }

    /**
     * Geometric profile proximity ({@code 100 / (1 + distance)}) for each shape.
     * Indicates how close the geometry is to each profile centroid, not a quality or beauty score.
     */
    public Map<FaceShape, Float> profileProximity() {
        return profileProximity;
    }

    /** Geometric profile proximity (0..100) for the winning shape. */
    public float winningProximity() {
        return profileProximity.get(shape);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "ClassificationResult[shape=%s, runnerUp=%s, margin=%.2f%s]",
                shape.label(),
                runnerUp.label(),
                margin,
                isBorderline() ? " (borderline)" : ""
        );
    }
}
