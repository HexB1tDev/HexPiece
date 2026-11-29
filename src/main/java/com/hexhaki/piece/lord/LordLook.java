package com.hexhaki.piece.lord;

/**
 * 4.2.5: how a Lord of the Coast looks as it moves, kept per Lord on each client (client/npc/LordRenderer; tools/preview/LordSwimDump
 * runs the very same): how much it swims (its speed through the water, eased: the coiled idle only as it slows to a stop), how far
 * into the owner's swim clip (run at the pace it swims, LordRules.swimRate), and the way its head swam (LordTrail); and the posed model
 * laid along that way ({@link #lay}). Pure.
 */
public final class LordLook {
    /** Its speed (blocks a tick) from which it swims at all, and over how much more it is fully swimming. */
    public static final double SWIM_FROM = 0.02;
    public static final double SWIM_OVER = 0.08;
    /** How fast what it does eases (a tick). */
    public static final double EASE = 0.15;

    public final LordTrail trail = new LordTrail();
    private int tick = Integer.MIN_VALUE;
    private double swim;
    private double swimO;
    private double phase;
    private double phaseO;

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Its tick {@code tick} (once a tick: a tick seen again is let be): where it is (x, y, z) and was a tick ago (xo, yo, zo), the
     * box's middle {@code lift} over its feet, its {@code size}.
     */
    public void tick(int tick, double x, double y, double z, double xo, double yo, double zo, double lift, double size) {
        tick(tick, x, y, z, xo, yo, zo, lift, size, true);
    }

    /**
     * As above; 4.3.2: the way is kept only while {@code inWater} (its head in the water, not breaching): the body is never laid along a
     * leap or a fall through the air (the owner's "what the fuck is this": the body standing up out of the sea).
     */
    public void tick(int tick, double x, double y, double z, double xo, double yo, double zo, double lift, double size, boolean inWater) {
        if (tick == this.tick) {
            return;
        }
        double dx = x - xo;
        double dy = y - yo;
        double dz = z - zo;
        double speed = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double want = smooth((speed - SWIM_FROM) / SWIM_OVER);
        boolean first = this.tick == Integer.MIN_VALUE;
        this.swimO = first ? want : this.swim;
        this.swim = first ? want : this.swim + (want - this.swim) * EASE;
        this.phaseO = this.phase;
        this.phase += LordRules.swimRate(speed, size) / 20.0;
        // where its head was a tick ago: the head drawn now is never behind the newest of the way
        if (inWater) {
            this.trail.add(xo, yo + lift, zo, LordRules.LENGTH * size + 8.0);
        }
        this.tick = tick;
    }

    /** How much it swims (0 coiled, 1 swimming), {@code partial} into the tick. */
    public double swim(double partial) {
        return this.swimO + (this.swim - this.swimO) * partial;
    }

    /** How far into the swim clip (seconds), {@code partial} into the tick. */
    public double swimSeconds(double partial) {
        return this.phaseO + (this.phase - this.phaseO) * partial;
    }

    /**
     * The posed model ({@code pos}, {@code nrm}: model px, as lord/LordPose.skin gives it) in the Lord's own frame (LordPose.place
     * without the tilt: blocks, the head at 0, +Z ahead) laid on {@code trail}'s frame (LordTrail.frame) into {@code out} and {@code
     * outN}.
     */
    public static void lay(LordModel model, LordPose pose, double size, float[] pos, float[] nrm, LordTrail trail, float[] out, float[] outN) {
        double[] mid = pose.middle();
        double turn = pose.yaw();
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        double k = size / 16.0;
        for (int v = 0, n = model.vertices(); v < n; v++) {
            double x = (pos[v * 3] - mid[0]) * k;
            double y = (pos[v * 3 + 1] - mid[1]) * k;
            double z = (pos[v * 3 + 2] - mid[2]) * k;
            double nx = nrm == null ? 0.0 : nrm[v * 3];
            double ny = nrm == null ? 1.0 : nrm[v * 3 + 1];
            double nz = nrm == null ? 0.0 : nrm[v * 3 + 2];
            trail.bend(x * c + z * s, y, -x * s + z * c, nx * c + nz * s, ny, -nx * s + nz * c, out, outN, v);
        }
    }
}
