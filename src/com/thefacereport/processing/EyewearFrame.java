package com.thefacereport.processing;

/**
 * Procedural eyewear frame silhouette geometry generator for Processing portrait sketches.
 *
 * <p>Generates ready-to-draw 2D coordinate arrays ({@code float[N][2]}) for left lens,
 * right lens, nose bridge, outer temple arms, and optional brow bar scaled to any
 * portrait's eye line and cheekbone width.</p>
 */
public final class EyewearFrame {

    /** Supported eyewear frame silhouettes mapped to face-shape styling guides. */
    public enum FrameStyle {
        RECTANGULAR("Rectangular", 0.37f, 0.20f, 3.8f, 0.00f, 0.00f, false),
        ROUND("Round", 0.33f, 0.32f, 2.0f, 0.00f, 0.00f, false),
        OVAL_FRAME("Oval", 0.36f, 0.25f, 2.0f, 0.00f, 0.00f, false),
        AVIATOR("Aviator", 0.38f, 0.30f, 2.6f, 0.00f, 0.18f, true),
        CAT_EYE("Cat-eye", 0.37f, 0.24f, 2.8f, 0.24f, 0.00f, false),
        WAYFARER("Wayfarer", 0.38f, 0.25f, 3.3f, 0.09f, 0.04f, false),
        BROWLINE("Browline", 0.37f, 0.25f, 3.0f, 0.05f, 0.00f, true),
        RIMLESS("Rimless", 0.35f, 0.22f, 3.2f, 0.00f, 0.00f, false),
        OVERSIZED_ROUND("Oversized Round", 0.39f, 0.37f, 2.0f, 0.00f, 0.00f, false);

        private final String label;
        private final float lensWidthRatio;
        private final float lensHeightRatio;
        private final float superellipseN;
        private final float outerCornerLift;
        private final float lowerOuterDrop;
        private final boolean hasBrowBar;

        FrameStyle(
                String label,
                float lensWidthRatio,
                float lensHeightRatio,
                float superellipseN,
                float outerCornerLift,
                float lowerOuterDrop,
                boolean hasBrowBar
        ) {
            this.label = label;
            this.lensWidthRatio = lensWidthRatio;
            this.lensHeightRatio = lensHeightRatio;
            this.superellipseN = superellipseN;
            this.outerCornerLift = outerCornerLift;
            this.lowerOuterDrop = lowerOuterDrop;
            this.hasBrowBar = hasBrowBar;
        }

        public String label() {
            return label;
        }

        public float lensWidthRatio() {
            return lensWidthRatio;
        }

        public float lensHeightRatio() {
            return lensHeightRatio;
        }

        public boolean hasBrowBar() {
            return hasBrowBar;
        }
    }

    private final FrameStyle style;
    private final float frameWidth;
    private final float lensWidth;
    private final float lensHeight;
    private final float bridgeWidth;
    private final float[][] leftLens;
    private final float[][] rightLens;
    private final float[][] bridge;
    private final float[][] leftTemple;
    private final float[][] rightTemple;
    private final float[][] browBar;

    private EyewearFrame(
            FrameStyle style,
            float frameWidth,
            float lensWidth,
            float lensHeight,
            float bridgeWidth,
            float[][] leftLens,
            float[][] rightLens,
            float[][] bridge,
            float[][] leftTemple,
            float[][] rightTemple,
            float[][] browBar
    ) {
        this.style = style;
        this.frameWidth = frameWidth;
        this.lensWidth = lensWidth;
        this.lensHeight = lensHeight;
        this.bridgeWidth = bridgeWidth;
        this.leftLens = leftLens;
        this.rightLens = rightLens;
        this.bridge = bridge;
        this.leftTemple = leftTemple;
        this.rightTemple = rightTemple;
        this.browBar = browBar;
    }

    /**
     * Generates a complete eyewear silhouette centered at {@code (centerX, eyeY)} scaled to
     * {@code faceWidth} with {@code 48} contour segments per lens.
     */
    public static EyewearFrame generate(FrameStyle style, float centerX, float eyeY, float faceWidth) {
        return generate(style, centerX, eyeY, faceWidth, 48);
    }

    /**
     * Generates a complete eyewear silhouette centered at {@code (centerX, eyeY)} scaled to
     * {@code faceWidth}.
     *
     * @param style        eyewear silhouette style
     * @param centerX      horizontal center of the face (nose bridge midpoint)
     * @param eyeY         vertical coordinate of the eye line
     * @param faceWidth    bizygomatic face width at the cheekbones (&gt; 0)
     * @param lensSegments number of vertices per lens contour (&gt;= 12)
     * @return immutable {@link EyewearFrame} geometry ready for Processing {@code beginShape()}/{@code vertex()}
     */
    public static EyewearFrame generate(
            FrameStyle style,
            float centerX,
            float eyeY,
            float faceWidth,
            int lensSegments
    ) {
        if (style == null) {
            throw new IllegalArgumentException("style must not be null");
        }
        if (!Float.isFinite(faceWidth) || faceWidth <= 0f) {
            throw new IllegalArgumentException("faceWidth must be positive");
        }
        int segs = Math.max(12, lensSegments);

        float lensW = faceWidth * style.lensWidthRatio;
        float lensH = faceWidth * style.lensHeightRatio;
        float bridgeW = faceWidth * 0.14f;
        float halfSpan = (bridgeW * 0.5f) + (lensW * 0.5f);
        float totalW = bridgeW + 2.0f * lensW;

        float leftCx = centerX - halfSpan;
        float rightCx = centerX + halfSpan;

        float[][] left = buildLens(leftCx, eyeY, lensW * 0.5f, lensH * 0.5f, -1.0f, style, segs);
        float[][] right = buildLens(rightCx, eyeY, lensW * 0.5f, lensH * 0.5f, 1.0f, style, segs);

        // Gently arched nose bridge connecting inner lens rims
        int bridgeSteps = 9;
        float[][] bridgePts = new float[bridgeSteps][2];
        float bLeftX = centerX - bridgeW * 0.52f;
        float bRightX = centerX + bridgeW * 0.52f;
        float bBaseY = eyeY - lensH * 0.14f;
        float archH = lensH * 0.16f;
        for (int i = 0; i < bridgeSteps; i++) {
            float t = (float) i / (bridgeSteps - 1);
            float x = bLeftX + (bRightX - bLeftX) * t;
            float y = bBaseY - (float) Math.sin(Math.PI * t) * archH;
            bridgePts[i][0] = x;
            bridgePts[i][1] = y;
        }

        // Outer temple hinge stubs extending slightly toward the temples
        float templeY = eyeY - lensH * (0.24f + style.outerCornerLift * 0.35f);
        float outerOffset = halfSpan + lensW * 0.5f;
        float templeExtend = faceWidth * 0.08f;
        float[][] leftT = new float[][]{
                {centerX - outerOffset, templeY},
                {centerX - outerOffset - templeExtend, templeY + lensH * 0.04f}
        };
        float[][] rightT = new float[][]{
                {centerX + outerOffset, templeY},
                {centerX + outerOffset + templeExtend, templeY + lensH * 0.04f}
        };

        float[][] brow = null;
        if (style.hasBrowBar) {
            float browY = eyeY - lensH * 0.52f;
            brow = new float[][]{
                    {centerX - halfSpan - lensW * 0.42f, browY},
                    {centerX, browY - lensH * 0.05f},
                    {centerX + halfSpan + lensW * 0.42f, browY}
            };
        }

        return new EyewearFrame(
                style, totalW, lensW, lensH, bridgeW,
                left, right, bridgePts, leftT, rightT, brow
        );
    }

    private static float[][] buildLens(
            float cx,
            float cy,
            float rx,
            float ry,
            float sideSign,
            FrameStyle style,
            int segments
    ) {
        float[][] pts = new float[segments][2];
        double exp = 2.0 / style.superellipseN;
        for (int i = 0; i < segments; i++) {
            double theta = (2.0 * Math.PI * i) / segments;
            double cosT = Math.cos(theta);
            double sinT = Math.sin(theta);

            // Superellipse base shape (n=2 is ellipse/round, n=3.8 is crisp rounded rectangle)
            float u = (float) (Math.signum(cosT) * Math.pow(Math.abs(cosT), exp));
            float v = (float) (Math.signum(sinT) * Math.pow(Math.abs(sinT), exp));

            // outerFactor > 0 on the temple side of the lens, < 0 on the nose bridge side
            float outerFactor = u * sideSign;

            // Cat-eye / wayfarer upper-outer corner flare and lift
            float lift = 0f;
            float flare = 0f;
            if (v < 0f && outerFactor > 0f) {
                lift = -style.outerCornerLift * outerFactor * (-v) * ry;
                flare = style.outerCornerLift * 0.45f * outerFactor * (-v) * rx * sideSign;
            }

            // Aviator teardrop lower-outer drop and gentle inner taper
            float drop = 0f;
            if (v > 0f && outerFactor > 0f) {
                drop = style.lowerOuterDrop * outerFactor * v * ry;
            }
            if (v > 0f && outerFactor < 0f) {
                flare += 0.08f * (-outerFactor) * v * rx * sideSign;
            }

            pts[i][0] = cx + u * rx + flare;
            pts[i][1] = cy + v * ry + lift + drop;
        }
        return pts;
    }

    public FrameStyle style() {
        return style;
    }

    public float frameWidth() {
        return frameWidth;
    }

    public float lensWidth() {
        return lensWidth;
    }

    public float lensHeight() {
        return lensHeight;
    }

    public float bridgeWidth() {
        return bridgeWidth;
    }

    /** Closed left lens contour points {@code [N][2]}. */
    public float[][] leftLens() {
        return copy2D(leftLens);
    }

    /** Closed right lens contour points {@code [N][2]}. */
    public float[][] rightLens() {
        return copy2D(rightLens);
    }

    /** Open nose bridge polyline {@code [M][2]}. */
    public float[][] bridge() {
        return copy2D(bridge);
    }

    /** Left temple hinge segment {@code [2][2]}. */
    public float[][] leftTemple() {
        return copy2D(leftTemple);
    }

    /** Right temple hinge segment {@code [2][2]}. */
    public float[][] rightTemple() {
        return copy2D(rightTemple);
    }

    /** Optional upper brow bar polyline {@code [3][2]}, or {@code null} if this style has none. */
    public float[][] browBar() {
        return browBar == null ? null : copy2D(browBar);
    }

    private static float[][] copy2D(float[][] src) {
        float[][] copy = new float[src.length][2];
        for (int i = 0; i < src.length; i++) {
            copy[i][0] = src[i][0];
            copy[i][1] = src[i][1];
        }
        return copy;
    }
}
