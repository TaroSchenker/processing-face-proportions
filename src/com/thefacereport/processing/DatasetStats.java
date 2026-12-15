package com.thefacereport.processing;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bundled 2,048,842-analysis face-shape distribution statistics published by
 * The Face Report (1 August to 31 October 2026, CC-BY 4.0, DOI {@code 10.5281/zenodo.24868025}).
 *
 * <p>Methodological note: shares are of face shape analyses run on The Face Report,
 * not of people. Someone who ran the tool twice is counted twice, and visitors who
 * choose to use the site are not a random sample of any population.</p>
 */
public final class DatasetStats {
    public static final int TOTAL_ANALYSES = 2_048_842;
    public static final String DATE_FROM = "2026-08-01";
    public static final String DATE_TO = "2026-10-31";
    public static final String DATE_RANGE = "1 August to 31 October 2026";
    public static final String DOI = "10.5281/zenodo.24868025";
    public static final String LICENSE = "CC-BY-4.0";
    public static final String SOURCE_URL = "https://thefacereport.com/guides/face-shape-statistics";
    public static final String METHODOLOGY_NOTE =
            "Shares are of face shape analyses run on The Face Report, not of people: "
            + "someone who ran the tool twice is counted twice, and the people who use the site "
            + "are not a sample of any population.";

    /** Immutable per-shape frequency row from the 92-day dataset window. */
    public static final class ShapeStat {
        private final FaceShape shape;
        private final int analyses;
        private final float percent;
        private final int augustAnalyses;
        private final int septemberAnalyses;
        private final int octoberAnalyses;

        ShapeStat(
                FaceShape shape,
                int analyses,
                float percent,
                int augustAnalyses,
                int septemberAnalyses,
                int octoberAnalyses
        ) {
            this.shape = shape;
            this.analyses = analyses;
            this.percent = percent;
            this.augustAnalyses = augustAnalyses;
            this.septemberAnalyses = septemberAnalyses;
            this.octoberAnalyses = octoberAnalyses;
        }

        public FaceShape shape() {
            return shape;
        }

        public int analyses() {
            return analyses;
        }

        public float percent() {
            return percent;
        }

        public int augustAnalyses() {
            return augustAnalyses;
        }

        public int septemberAnalyses() {
            return septemberAnalyses;
        }

        public int octoberAnalyses() {
            return octoberAnalyses;
        }

        @Override
        public String toString() {
            return String.format(
                    Locale.ROOT,
                    "%s: %.1f%% (%,d analyses)",
                    shape.label(),
                    percent,
                    analyses
            );
        }
    }

    private static final List<ShapeStat> ROWS = Collections.unmodifiableList(Arrays.asList(
            new ShapeStat(FaceShape.OVAL, 1_003_805, 49.0f, 233_629, 351_258, 418_918),
            new ShapeStat(FaceShape.OBLONG, 296_546, 14.5f, 70_060, 102_285, 124_201),
            new ShapeStat(FaceShape.SQUARE, 291_996, 14.3f, 70_787, 106_004, 115_205),
            new ShapeStat(FaceShape.ROUND, 203_369, 9.9f, 49_573, 71_790, 82_006),
            new ShapeStat(FaceShape.HEART, 142_197, 6.9f, 34_207, 48_794, 59_196),
            new ShapeStat(FaceShape.DIAMOND, 110_929, 5.4f, 27_039, 39_920, 43_970)
    ));

    private static final Map<FaceShape, ShapeStat> BY_SHAPE;

    static {
        Map<FaceShape, ShapeStat> map = new EnumMap<>(FaceShape.class);
        for (ShapeStat row : ROWS) {
            map.put(row.shape(), row);
        }
        BY_SHAPE = Collections.unmodifiableMap(map);
    }

    private DatasetStats() {
    }

    /** Returns all 6 shape rows ordered from most common (Oval) to rarest (Diamond). */
    public static List<ShapeStat> all() {
        return ROWS;
    }

    /** Returns the statistics row for a given {@link FaceShape}. */
    public static ShapeStat forShape(FaceShape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("shape must not be null");
        }
        return BY_SHAPE.get(shape);
    }

    /** Returns the most frequently observed face shape in the dataset (Oval, 49.0%). */
    public static ShapeStat mostCommon() {
        return ROWS.get(0);
    }

    /** Returns the least frequently observed face shape in the dataset (Diamond, 5.4%). */
    public static ShapeStat rarest() {
        return ROWS.get(ROWS.size() - 1);
    }
}
