package com.thefacereport.processing;

import java.util.Arrays;

/**
 * Procedural portrait proportion grid and closed face-contour coordinate generators.
 *
 * <p>All point arrays use standard 2D screen coordinates ({@code +x} right, {@code +y} down)
 * so sketches can draw directly with Processing {@code beginShape()}/{@code vertex()} and
 * {@code line()}.</p>
 */
public final class PortraitGeometry {

    /**
     * Classical portrait construction guide lines (horizontal thirds, eye/mouth lines,
     * vertical fifths, and midline) plus key landmark anchor coordinates.
     */
    public static final class PortraitGrid {
        private final float centerX;
        private final float centerY;
        private final float faceWidth;
        private final float faceHeight;
        private final float hairlineY;
        private final float browY;
        private final float eyeY;
        private final float noseBaseY;
        private final float mouthY;
        private final float chinY;
        private final float[] fifthsX;

        PortraitGrid(
                float centerX,
                float centerY,
                float faceWidth,
                float faceHeight,
                float hairlineY,
                float browY,
                float eyeY,
                float noseBaseY,
                float mouthY,
                float chinY,
                float[] fifthsX
        ) {
            this.centerX = centerX;
            this.centerY = centerY;
            this.faceWidth = faceWidth;
            this.faceHeight = faceHeight;
            this.hairlineY = hairlineY;
            this.browY = browY;
            this.eyeY = eyeY;
            this.noseBaseY = noseBaseY;
            this.mouthY = mouthY;
            this.chinY = chinY;
            this.fifthsX = Arrays.copyOf(fifthsX, fifthsX.length);
        }

        public float centerX() {
            return centerX;
        }

        public float centerY() {
            return centerY;
        }

        public float faceWidth() {
            return faceWidth;
        }

        public float faceHeight() {
            return faceHeight;
        }

        public float hairlineY() {
            return hairlineY;
        }

        public float browY() {
            return browY;
        }

        public float eyeY() {
            return eyeY;
        }

        public float noseBaseY() {
            return noseBaseY;
        }

        public float mouthY() {
            return mouthY;
        }

        public float chinY() {
            return chinY;
        }

        /** Six vertical division X coordinates splitting faceWidth into 5 equal eye-width columns. */
        public float[] fifthsX() {
            return Arrays.copyOf(fifthsX, fifthsX.length);
        }

        /**
         * Horizontal construction guide segments {@code [x1, y1, x2, y2]} for:
         * hairline, brow line, eye line, nose base, mouth line, and chin.
         */
        public float[][] horizontalLines() {
            float pad = faceWidth * 0.14f;
            float x1 = centerX - faceWidth * 0.5f - pad;
            float x2 = centerX + faceWidth * 0.5f + pad;
            return new float[][]{
                    {x1, hairlineY, x2, hairlineY},
                    {x1, browY, x2, browY},
                    {x1, eyeY, x2, eyeY},
                    {x1, noseBaseY, x2, noseBaseY},
                    {x1, mouthY, x2, mouthY},
                    {x1, chinY, x2, chinY}
            };
        }

        /** Labels matching {@link #horizontalLines()} in top-to-bottom order. */
        public String[] horizontalLabels() {
            return new String[]{"Hairline", "Brow", "Eyes", "Nose Base", "Mouth", "Chin"};
        }

        /** Six vertical facial-fifths lines {@code [x1, y1, x2, y2]} spanning top to chin. */
        public float[][] verticalLines() {
            float pad = faceHeight * 0.06f;
            float y1 = hairlineY - pad;
            float y2 = chinY + pad;
            float[][] lines = new float[fifthsX.length][4];
            for (int i = 0; i < fifthsX.length; i++) {
                lines[i][0] = fifthsX[i];
                lines[i][1] = y1;
                lines[i][2] = fifthsX[i];
                lines[i][3] = y2;
            }
            return lines;
        }

        /** Vertical symmetry axis {@code [x1, y1, x2, y2]}. */
        public float[] midline() {
            float pad = faceHeight * 0.10f;
            return new float[]{centerX, hairlineY - pad, centerX, chinY + pad};
        }

        /** Left eye center anchor {@code [x, y]} (center of 2nd facial fifth). */
        public float[] leftEyeCenter() {
            return new float[]{(fifthsX[1] + fifthsX[2]) * 0.5f, eyeY};
        }

        /** Right eye center anchor {@code [x, y]} (center of 4th facial fifth). */
        public float[] rightEyeCenter() {
            return new float[]{(fifthsX[3] + fifthsX[4]) * 0.5f, eyeY};
        }

        /** Nose base anchor {@code [x, y]}. */
        public float[] noseBasePoint() {
            return new float[]{centerX, noseBaseY};
        }

        /** Chin bottom anchor {@code [x, y]}. */
        public float[] chinPoint() {
            return new float[]{centerX, chinY};
        }
    }

    private PortraitGeometry() {
    }

    /**
     * Generates a smooth, closed face contour ({@code float[segments][2]}) reflecting a
     * canonical {@link FaceShape}'s proportions (length/width, forehead width, cheekbone peak,
     * jaw taper, and jawline corner angularity).
     *
     * @param shape     one of the six {@link FaceShape} values
     * @param centerX   horizontal center of the face
     * @param centerY   vertical center of the face
     * @param faceWidth horizontal span across the cheekbones (&gt; 0)
     * @param segments  vertex count around the closed perimeter (&gt;= 24)
     * @return {@code float[segments][2]} coordinates ordered clockwise starting from top forehead
     */
    public static float[][] faceContour(
            FaceShape shape,
            float centerX,
            float centerY,
            float faceWidth,
            int segments
    ) {
        if (shape == null) {
            throw new IllegalArgumentException("shape must not be null");
        }
        ProportionMetrics m = ProportionMetrics.fromRatios(
                shape.idealHeightToWidth(),
                shape.idealForeheadToCheekbone(),
                shape.idealCheekboneToJaw(),
                shape.idealJawAngleDegrees()
        );
        return faceContour(m, centerX, centerY, faceWidth, segments);
    }

    /**
     * Generates a parametric closed face contour ({@code float[segments][2]}) driven directly
     * by custom {@link ProportionMetrics}.
     */
    public static float[][] faceContour(
            ProportionMetrics metrics,
            float centerX,
            float centerY,
            float faceWidth,
            int segments
    ) {
        if (metrics == null) {
            throw new IllegalArgumentException("metrics must not be null");
        }
        if (!Float.isFinite(faceWidth) || faceWidth <= 0f) {
            throw new IllegalArgumentException("faceWidth must be positive");
        }
        int segs = Math.max(24, segments);

        float halfW = faceWidth * 0.5f;
        float halfH = (faceWidth * metrics.heightToWidth()) * 0.5f;

        // Normalize forehead/jaw visual contrast cleanly around cheekbone = 1.0
        float fFactor = clamp(metrics.foreheadToCheekbone(), 0.72f, 1.08f);
        float jFactor = clamp(metrics.jawToCheekbone(), 0.62f, 1.02f);
        // Lower jaw angle (~126 deg) -> crisper mandibular corner; higher (~140 deg) -> rounder
        float angularity = clamp((141.0f - metrics.jawAngleDegrees()) / 15.0f, 0.0f, 1.0f);

        float[][] pts = new float[segs][2];
        for (int i = 0; i < segs; i++) {
            // theta = -PI/2 at top center (forehead top), moving clockwise
            double theta = -Math.PI * 0.5 + (2.0 * Math.PI * i) / segs;
            double cosT = Math.cos(theta);
            double sinT = Math.sin(theta);

            // Normalized vertical position yNorm in [-1 (top), +1 (chin)]
            float yNorm = (float) sinT;

            // Horizontal envelope width modifier as a function of vertical level yNorm
            float widthScale;
            if (yNorm < -0.15f) {
                // Upper face: forehead width smoothly transitions to temples/cheekbones
                float t = (-yNorm - 0.15f) / 0.85f; // 0 at cheek, 1 at crown
                float foreheadBoost = 1.0f + (fFactor - 0.88f) * 2.2f * (float) Math.sin(t * Math.PI * 0.82);
                widthScale = clamp(foreheadBoost, 0.74f, 1.18f);
            } else if (yNorm <= 0.15f) {
                // Mid-face / cheekbones: full bizygomatic width
                widthScale = 1.0f;
            } else {
                // Lower face: cheekbone -> jaw corner (~yNorm 0.58) -> chin (+1.0)
                float t = (yNorm - 0.15f) / 0.85f; // 0 at cheek, 1 at chin
                float jawRatio = clamp(0.78f + (jFactor - 0.79f) * 2.4f, 0.58f, 1.08f);
                // Smooth envelope peaking near jaw level t ~ 0.5
                float jawBell = (float) Math.exp(-Math.pow((t - 0.48) / 0.30, 2.0));
                float cornerKick = angularity * 0.11f * (float) Math.exp(-Math.pow((t - 0.56) / 0.17, 2.0));
                float chinTaper = 1.0f - (1.0f - jawRatio) * (float) Math.pow(t, 1.15);
                widthScale = clamp(chinTaper * (1.0f + (jawRatio - 0.82f) * 0.35f * jawBell) + cornerKick, 0.48f, 1.14f);
            }

            // Slight chin point adjustment for tapered shapes (heart/diamond) vs broad square chin
            float xRaw = (float) cosT * halfW * widthScale;
            float yRaw = yNorm * halfH;

            if (yNorm > 0.75f && angularity > 0.55f && jFactor > 0.81f) {
                // Square jawline slightly flattens bottom chin arc
                float flat = (yNorm - 0.75f) / 0.25f;
                yRaw -= flat * halfH * 0.035f * angularity;
            } else if (yNorm > 0.75f && jFactor < 0.76f) {
                // Tapered heart/diamond chin subtly refines downward
                float tip = (yNorm - 0.75f) / 0.25f;
                yRaw += tip * halfH * 0.025f;
            }

            pts[i][0] = centerX + xRaw;
            pts[i][1] = centerY + yRaw;
        }
        return pts;
    }

    /**
     * Generates a classical portrait proportion construction grid (facial thirds, eye line,
     * mouth line, facial fifths, and vertical midline) sized to {@code faceWidth} and
     * {@code heightToWidth}.
     */
    public static PortraitGrid proportionGrid(
            float centerX,
            float centerY,
            float faceWidth,
            float heightToWidth
    ) {
        if (!Float.isFinite(faceWidth) || faceWidth <= 0f) {
            throw new IllegalArgumentException("faceWidth must be positive");
        }
        if (!Float.isFinite(heightToWidth) || heightToWidth <= 0f) {
            throw new IllegalArgumentException("heightToWidth must be positive");
        }
        float faceHeight = faceWidth * heightToWidth;
        float topY = centerY - faceHeight * 0.5f;
        float chinY = centerY + faceHeight * 0.5f;

        // Classical equal facial thirds (hairline -> brow -> nose base -> chin)
        float third = faceHeight / 3.0f;
        float hairlineY = topY;
        float browY = topY + third;
        float noseBaseY = topY + third * 2.0f;
        // Eye line sits slightly below brow (~46% of face height from hairline)
        float eyeY = topY + faceHeight * 0.45f;
        // Mouth centerline sits ~1/3 down the lower third (between nose base and chin)
        float mouthY = noseBaseY + third * 0.36f;

        float leftX = centerX - faceWidth * 0.5f;
        float fifth = faceWidth / 5.0f;
        float[] fifthsX = new float[6];
        for (int i = 0; i < 6; i++) {
            fifthsX[i] = leftX + fifth * i;
        }

        return new PortraitGrid(
                centerX, centerY, faceWidth, faceHeight,
                hairlineY, browY, eyeY, noseBaseY, mouthY, chinY,
                fifthsX
        );
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
