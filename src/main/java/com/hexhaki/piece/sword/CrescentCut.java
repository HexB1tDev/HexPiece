package com.hexhaki.piece.sword;

/**
 * 5.3.3: Napoleon's slash (the owner, of his right click: "it should cause like a slash"), as a 3D crescent of light, the way every
 * other effect of the mod is built (POINT ONE: meshes, not sprites). 5.3.2 drew it as 34 camera-facing streak sprites along the arc:
 * rendered (tools/preview/CrescentDump, tools/crescent_preview.py), from the striker's eye that was a soft white bar straight across
 * the body, a smear, never a crescent. Its geometry is pure, so the game ({@code client/sword/SwordFx}) and the preview draw the same
 * quads.
 *
 * <p>The cut: a sickle of light across the one struck, from high on the striker's right down through their middle to low on their left,
 * its arc sagging the way a swung blade's point travels, wrapped round them (its middle in front of them, its tips back by their sides),
 * thickest in its middle and running to points at both ends. Its outer (leading) edge is the bright one, a thin hot line with a soft
 * fringe outside it; inward it fades into nothing. It is drawn in {@link #SWEEP} ticks from its high tip to its low one, holds, then
 * thins and fades by {@link #LIFE}. White steel without Haki; with Armament (a {@code colour}) its edge burns in the Haki's colour over a
 * black body.</p>
 */
public final class CrescentCut {
    /** Ticks to draw the arc from tip to tip, ticks it holds whole, ticks it lives. */
    public static final double SWEEP = 2.0;
    public static final double HOLD = 3.0;
    public static final double LIFE = 9.0;
    /** The arc's half angle (degrees), its radius and greatest thickness (blocks, for a body 1.8 tall), its lean off level (degrees). */
    static final double HALF = 40.0;
    static final double RADIUS = 2.3;
    static final double THICK = 0.42;
    static final double LEAN = 34.0;
    /** How far in front of the middle its own middle is, and how far back its tips wrap (blocks, for a body 1.8 tall). */
    static final double FRONT = 0.5;
    static final double WRAP = 0.42;
    static final int SEGMENTS = 40;

    private CrescentCut() {
    }

    static double smooth(double x) {
        x = Math.max(0.0, Math.min(1.0, x));
        return x * x * (3.0 - 2.0 * x);
    }

    /**
     * The cut {@code ticks} after it was made, into {@code out}: round {@code mid} (relative to the eye), the striker facing
     * ({@code dx}, {@code dz}), for a body {@code height} tall; {@code colour} 0 for steel, else the Haki's RGB. False once it is gone.
     */
    public static boolean build(SlashMesh.Quads out, double[] mid, double dx, double dz, double height, int colour, double ticks) {
        if (ticks < 0.0 || ticks >= LIFE) {
            return false;
        }
        double flat = Math.sqrt(dx * dx + dz * dz);
        double[] d = flat < 1.0E-6 ? new double[] {0, 0, 1} : new double[] {dx / flat, 0, dz / flat};
        double[] side = {-d[2], 0.0, d[0]}; // the striker's right
        double scale = Math.max(0.7, Math.min(3.0, height / 1.8));
        double lean = Math.toRadians(LEAN);
        // along the cut: from high on the striker's right to low on their left; across it, its sag (down and to their right)
        double[] t = {-side[0] * Math.cos(lean), -Math.sin(lean), -side[2] * Math.cos(lean)};
        double[] n = {side[0] * Math.sin(lean), -Math.cos(lean), side[2] * Math.sin(lean)};
        double reveal = smooth(ticks / SWEEP);
        double fade = 1.0 - smooth((ticks - HOLD) / (LIFE - HOLD));
        double grow = 1.0 + 0.06 * ticks / LIFE;
        double drift = 0.12 * ticks / LIFE * scale;
        double half = Math.toRadians(HALF);
        double r = RADIUS * scale * grow;
        double settle = 1.0 - 0.35 * (1.0 - Math.cos(half)); // its middle a third of its sag off the body's middle
        double head = -half + 2.0 * half * reveal;
        int edge = colour == 0 ? 0xFFFFFFFF : 0xFF000000 | brighter(colour);
        int core = colour == 0 ? 0xFFF2F8FF : 0xFF000000 | colour;
        int body = colour == 0 ? 0xFFD8ECFF : 0xFF000000;
        int fringe = colour == 0 ? 0xFFCFE6FF : 0xFF000000 | colour;
        double[][] rows = new double[SEGMENTS + 1][];
        double[] widths = new double[SEGMENTS + 1];
        double[] alphas = new double[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = -half + 2.0 * half * i / SEGMENTS;
            double along = Math.sin(a) * r;
            double across = (Math.cos(a) - settle) * r;
            double back = (-FRONT + WRAP * (1.0 - Math.cos(a)) / (1.0 - Math.cos(half))) * scale + drift;
            rows[i] = new double[] {mid[0] + t[0] * along + n[0] * across + d[0] * back, mid[1] + t[1] * along + n[1] * across,
                mid[2] + t[2] * along + n[2] * across + d[2] * back, Math.sin(a), Math.cos(a)};
            double taper = Math.pow(Math.max(0.0, Math.cos(a / half * Math.PI / 2.0)), 0.85);
            double lead = reveal < 1.0 ? smooth((head - a) / (0.35 * half)) : 1.0;
            widths[i] = THICK * scale * taper * lead * (0.5 + 0.5 * fade);
            alphas[i] = a <= head ? fade * (0.35 + 0.65 * lead) : 0.0;
        }
        for (int i = 0; i < SEGMENTS; i++) {
            if (alphas[i] <= 0.0 && alphas[i + 1] <= 0.0) {
                continue;
            }
            double[][] p = {rows[i], rows[i + 1]};
            double[] w = {widths[i], widths[i + 1]};
            double[] al = {alphas[i], alphas[i + 1]};
            // across the blade, from outside in: the fringe (0 to the edge), the hot edge, the core, the body fading to nothing
            double[][] bands = {{0.10, 0.0}, {0.0, 0.0}, {-0.10, 0.0}, {-0.35, 0.0}, {-1.0, 0.0}};
            double[][] strength = {{0.0, 0.0}, {1.0, 0.0}, {0.95, 0.0}, {0.75, 0.0}, {0.0, 0.0}};
            int[] colours = {fringe, edge, core, body, body};
            for (int b = 0; b < bands.length - 1; b++) {
                double[][] in = new double[2][];
                double[][] outRow = new double[2][];
                int[] cIn = new int[2];
                int[] cOut = new int[2];
                for (int k = 0; k < 2; k++) {
                    double[] row = p[k];
                    // radial, outward from the arc's middle of turning: sin a along it, cos a across it
                    double[] radial = {t[0] * row[3] + n[0] * row[4], t[1] * row[3] + n[1] * row[4], t[2] * row[3] + n[2] * row[4]};
                    double o0 = bands[b][0] * (b == 0 ? THICK * scale * (0.5 + 0.5 * fade) : w[k]);
                    double o1 = bands[b + 1][0] * w[k];
                    outRow[k] = new double[] {row[0] + radial[0] * o0, row[1] + radial[1] * o0, row[2] + radial[2] * o0};
                    in[k] = new double[] {row[0] + radial[0] * o1, row[1] + radial[1] * o1, row[2] + radial[2] * o1};
                    cOut[k] = argb(colours[b], strength[b][0] * al[k] * (b == 0 ? 0.4 : 1.0));
                    cIn[k] = argb(colours[b + 1], strength[b + 1][0] * al[k]);
                }
                out.add(outRow[0], outRow[1], in[1], in[0], cOut[0], cOut[1], cIn[1], cIn[0]);
            }
        }
        return true;
    }

    /** {@code rgb} lifted halfway to white: the burning edge of a Haki-coloured cut. */
    static int brighter(int rgb) {
        int red = (rgb >> 16) & 255;
        int green = (rgb >> 8) & 255;
        int blue = rgb & 255;
        return ((red + 255) / 2) << 16 | ((green + 255) / 2) << 8 | (blue + 255) / 2;
    }

    static int argb(int colour, double alpha) {
        int a = (int) Math.round(Math.max(0.0, Math.min(1.0, alpha)) * 255.0);
        return a << 24 | colour & 0xFFFFFF;
    }
}
