package com.thefacereport.processing;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The six face-shape geometric profiles used by The Face Report's classifier,
 * paired with factual proportion descriptions, eyewear frame recommendations,
 * and canonical reference guide URLs.
 */
public enum FaceShape {
    OVAL(
            "oval",
            "Oval",
            "Balanced proportions with a slightly narrower forehead and jaw compared to cheekbones.",
            1.24f, 0.88f, 1.26f, 135f,
            "Balanced proportions accommodate almost any frame silhouette; match frame width to cheekbone width.",
            "Preserve natural balance without elongating excessively or widening the sides.",
            Arrays.asList(
                    EyewearFrame.FrameStyle.RECTANGULAR,
                    EyewearFrame.FrameStyle.AVIATOR,
                    EyewearFrame.FrameStyle.CAT_EYE,
                    EyewearFrame.FrameStyle.ROUND
            ),
            Collections.singletonList("Oversized frames that overwhelm balanced proportions")
    ),
    ROUND(
            "round",
            "Round",
            "Face width and length are nearly equal, with full cheeks and a softly curved jawline.",
            1.13f, 0.88f, 1.20f, 139f,
            "Angular silhouettes introduce geometric definition against curved cheek and jaw contours.",
            "Add vertical height and diagonal lines while keeping volume off the cheeks.",
            Arrays.asList(
                    EyewearFrame.FrameStyle.RECTANGULAR,
                    EyewearFrame.FrameStyle.WAYFARER,
                    EyewearFrame.FrameStyle.CAT_EYE
            ),
            Arrays.asList("Round frames", "Small circular lenses")
    ),
    SQUARE(
            "square",
            "Square",
            "Defined, angular jawline with forehead, cheekbones, and jaw of similar horizontal width.",
            1.16f, 0.90f, 1.20f, 128f,
            "Curved frame contours soften a defined angular jaw and squared hairline.",
            "Soften the angular jaw and broad forehead with curves and diagonals rather than horizontal jaw-level lines.",
            Arrays.asList(
                    EyewearFrame.FrameStyle.ROUND,
                    EyewearFrame.FrameStyle.OVAL_FRAME,
                    EyewearFrame.FrameStyle.RIMLESS,
                    EyewearFrame.FrameStyle.AVIATOR
            ),
            Arrays.asList("Boxy rectangular frames", "Sharp angular corners")
    ),
    HEART(
            "heart",
            "Heart",
            "Broader forehead and upper cheekbones tapering cleanly toward a narrower chin.",
            1.24f, 0.92f, 1.37f, 132f,
            "Lighter brow lines and balanced lower lens geometry counter a wider forehead and tapered chin.",
            "Add visual fullness around the jaw and chin while keeping excess volume off the crown.",
            Arrays.asList(
                    EyewearFrame.FrameStyle.ROUND,
                    EyewearFrame.FrameStyle.RIMLESS,
                    EyewearFrame.FrameStyle.OVAL_FRAME
            ),
            Arrays.asList("Top-heavy frames", "Decorated brow bars", "Oversized cat-eye")
    ),
    DIAMOND(
            "diamond",
            "Diamond",
            "Narrower forehead and jawline with the widest horizontal span across the cheekbones.",
            1.24f, 0.84f, 1.31f, 132f,
            "Distinct browline or lifted outer corners balance prominent cheekbones and a narrower forehead.",
            "Add visual breadth across the forehead and jaw while keeping bulk away from the cheekbones.",
            Arrays.asList(
                    EyewearFrame.FrameStyle.CAT_EYE,
                    EyewearFrame.FrameStyle.OVAL_FRAME,
                    EyewearFrame.FrameStyle.BROWLINE
            ),
            Collections.singletonList("Narrow frames that pinch across the cheekbones")
    ),
    OBLONG(
            "oblong",
            "Oblong",
            "Noticeably longer than wide with straighter cheek lines and similar forehead, cheekbone, and jaw widths.",
            1.34f, 0.88f, 1.24f, 135f,
            "Taller, deeper lenses and temple detail visually break vertical length.",
            "Shorten apparent vertical length with forehead coverage and lateral fullness rather than crown height.",
            Arrays.asList(
                    EyewearFrame.FrameStyle.OVERSIZED_ROUND,
                    EyewearFrame.FrameStyle.AVIATOR,
                    EyewearFrame.FrameStyle.WAYFARER
            ),
            Arrays.asList("Narrow shallow lenses", "Small rectangular frames")
    );

    private final String slug;
    private final String label;
    private final String description;
    private final float idealHeightToWidth;
    private final float idealForeheadToCheekbone;
    private final float idealCheekboneToJaw;
    private final float idealJawAngleDegrees;
    private final String eyewearRationale;
    private final String hairstylePrinciple;
    private final List<EyewearFrame.FrameStyle> recommendedFrames;
    private final List<String> avoidedFrames;

    FaceShape(
            String slug,
            String label,
            String description,
            float idealHeightToWidth,
            float idealForeheadToCheekbone,
            float idealCheekboneToJaw,
            float idealJawAngleDegrees,
            String eyewearRationale,
            String hairstylePrinciple,
            List<EyewearFrame.FrameStyle> recommendedFrames,
            List<String> avoidedFrames
    ) {
        this.slug = slug;
        this.label = label;
        this.description = description;
        this.idealHeightToWidth = idealHeightToWidth;
        this.idealForeheadToCheekbone = idealForeheadToCheekbone;
        this.idealCheekboneToJaw = idealCheekboneToJaw;
        this.idealJawAngleDegrees = idealJawAngleDegrees;
        this.eyewearRationale = eyewearRationale;
        this.hairstylePrinciple = hairstylePrinciple;
        this.recommendedFrames = Collections.unmodifiableList(recommendedFrames);
        this.avoidedFrames = Collections.unmodifiableList(avoidedFrames);
    }

    /** Lowercase canonical slug (e.g. {@code "oval"}). */
    public String slug() {
        return slug;
    }

    /** Display label (e.g. {@code "Oval"}). */
    public String label() {
        return label;
    }

    /** Concise factual geometric description of this face shape. */
    public String description() {
        return description;
    }

    /** Profile centroid for face length / cheekbone width ratio. */
    public float idealHeightToWidth() {
        return idealHeightToWidth;
    }

    /** Profile centroid for forehead width / cheekbone width ratio. */
    public float idealForeheadToCheekbone() {
        return idealForeheadToCheekbone;
    }

    /** Profile centroid for cheekbone width / jaw width ratio. */
    public float idealCheekboneToJaw() {
        return idealCheekboneToJaw;
    }

    /** Profile centroid for jaw-to-cheekbone ratio ({@code 1 / idealCheekboneToJaw}). */
    public float idealJawToCheekbone() {
        return 1.0f / idealCheekboneToJaw;
    }

    /** Profile centroid for jaw corner angle in degrees. */
    public float idealJawAngleDegrees() {
        return idealJawAngleDegrees;
    }

    /** Geometric rationale for recommended eyewear silhouettes. */
    public String eyewearRationale() {
        return eyewearRationale;
    }

    /** Geometric styling principle for haircuts and framing. */
    public String hairstylePrinciple() {
        return hairstylePrinciple;
    }

    /** Recommended eyewear frame styles for this shape. */
    public List<EyewearFrame.FrameStyle> recommendedFrames() {
        return recommendedFrames;
    }

    /** Frame characteristics that generally work against this shape's proportions. */
    public List<String> avoidedFrames() {
        return avoidedFrames;
    }

    /** Canonical eyewear guide URL on thefacereport.com. */
    public String eyewearGuideUrl() {
        return "https://thefacereport.com/guides/glasses-for-" + slug + "-face";
    }

    /** Canonical hairstyle guide URL on thefacereport.com. */
    public String hairstyleGuideUrl() {
        return "https://thefacereport.com/guides/" + slug + "-face-hairstyles";
    }

    /** Canonical beard styling guide URL on thefacereport.com. */
    public String beardGuideUrl() {
        return "https://thefacereport.com/guides/beard-styles-face-shape";
    }

    /** Looks up a {@link FaceShape} by case-insensitive slug or name; returns {@code null} if unknown. */
    public static FaceShape fromSlug(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String norm = query.trim().toLowerCase(Locale.ROOT);
        for (FaceShape shape : values()) {
            if (shape.slug.equals(norm) || shape.label.toLowerCase(Locale.ROOT).equals(norm)) {
                return shape;
            }
        }
        return null;
    }
}
