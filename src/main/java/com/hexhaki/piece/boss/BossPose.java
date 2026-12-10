package com.hexhaki.piece.boss;

import com.hexhaki.piece.beast.BeastRig;
import com.hexhaki.piece.fleet.ShipClips;
import java.util.Map;

/**
 * The owner's legendary bosses (the Kraken, its tentacles, the Red Dragon and its flame): a model's clips (the owner's GeckoLib packs,
 * assets/hexpiece/animations/&lt;model&gt;.animation.json) laid on its bones (assets/hexpiece/geo/&lt;model&gt;.geo.json) by hand, as the sea
 * beasts' are (beast/BeastPose): the clip playing now at its own time, faded in over {@link #FADE} seconds from the one before, and a
 * wing slap of the dragon's own (its pack has no clip for it: its wings swept down and forward, then back). Rotations in GeckoLib's signs
 * (x and y mirrored), positions in model pixels, scales as keyed. The same on the server (where its bite and its breath land) and on
 * every client. Pure.
 */
public final class BossPose {
    /** Seconds a clip fades in from the one before. */
    public static final double FADE = 0.25;
    /** The dragon's wing slap, seconds. */
    public static final double SLAP = 0.9;

    private final String model;
    private final BeastRig rig;
    private final Map<String, ShipClips.Clip> clips;
    /** 5.6.7: its life beyond its clip (boss/BossMotion): set before each pose. */
    public final BossMotion.Life life = new BossMotion.Life();
    private final double[][] pose;
    private final double[][] other;
    private final double[] v = new double[3];

    public BossPose(String model) {
        this(model, BeastRig.get(model), ShipClips.get(model));
    }

    public BossPose(String model, BeastRig rig, Map<String, ShipClips.Clip> clips) {
        this.model = model;
        this.rig = rig;
        this.clips = clips;
        this.pose = new double[rig.size()][9];
        this.other = new double[rig.size()][9];
    }

    public BeastRig rig() {
        return this.rig;
    }

    /** A clip's length (seconds; 0 if the model has no such clip). */
    public double length(String clip) {
        double made = BossMotion.length(this.model, clip);
        if (made > 0.0) {
            return made;
        }
        ShipClips.Clip c = this.clips.get(clip);
        return c == null ? 0.0 : c.length();
    }

    public boolean has(String clip) {
        return this.clips.containsKey(clip) || BossMotion.length(this.model, clip) > 0.0;
    }

    /**
     * The bones' pose with {@code clip} played {@code seconds}, faded in from {@code before} (played {@code beforeSeconds} when this one
     * began; null none); {@code slap} seconds into the dragon's wing slap (negative: none). One 9-array a bone, in the rig's order.
     */
    public double[][] compute(String clip, double seconds, String before, double beforeSeconds, double slap) {
        clear(this.pose);
        full(clip, seconds, this.pose);
        double fade = seconds / FADE;
        if (before != null && fade < 1.0 && this.has(before)) {
            clear(this.other);
            full(before, beforeSeconds + seconds, this.other);
            double w = smooth(Math.max(0.0, fade));
            for (int i = 0; i < this.pose.length; i++) {
                for (int k = 0; k < 9; k++) {
                    this.pose[i][k] = this.other[i][k] + (this.pose[i][k] - this.other[i][k]) * w;
                }
            }
        }
        if (slap >= 0.0 && slap < SLAP) {
            wingSlap(slap / SLAP);
        }
        BossMotion.life(this.model, clip, this.life, this.rig, this.pose);
        return this.pose;
    }

    /** {@code clip} at {@code seconds}: the pack's own, or one made here over its base (boss/BossMotion). */
    void full(String clip, double seconds, double[][] out) {
        String base = BossMotion.base(this.model, clip);
        sample(base == null ? clip : base, seconds, out);
        BossMotion.clip(this.model, clip, seconds, this.rig, out);
    }

    /** {@code clip} at {@code seconds} into {@code out} (its own time: wrapped if it loops, held at its end if not). */
    void sample(String clip, double seconds, double[][] out) {
        ShipClips.Clip c = this.clips.get(clip);
        if (c == null) {
            return;
        }
        double t = c.time(seconds);
        for (ShipClips.Track track : c.tracks()) {
            int b = this.rig.index(track.bone());
            if (b < 0) {
                continue;
            }
            double[] p = out[b];
            if (track.rotation() != null) {
                track.rotation().sample(t, this.v);
                p[0] = Math.toRadians(-this.v[0]);
                p[1] = Math.toRadians(-this.v[1]);
                p[2] = Math.toRadians(this.v[2]);
            }
            if (track.position() != null) {
                track.position().sample(t, this.v);
                p[3] = this.v[0];
                p[4] = this.v[1];
                p[5] = this.v[2];
            }
            if (track.scale() != null) {
                track.scale().sample(t, this.v);
                p[6] = this.v[0];
                p[7] = this.v[1];
                p[8] = this.v[2];
            }
        }
    }

    /** The wing slap at {@code u} (0 to 1): both wings swept down and forward hard, then back. */
    void wingSlap(double u) {
        double swing = u < 0.35 ? -smooth(u / 0.35) * 0.4 : u < 0.55 ? -0.4 + smooth((u - 0.35) / 0.2) * 1.5 : 1.1 * (1.0 - smooth((u - 0.55) / 0.45));
        String[][] wings = {{"wing_l", "1"}, {"wing_r", "-1"}, {"wing_l_mid", "1"}, {"wing_r_mid", "-1"}};
        for (String[] w : wings) {
            int b = this.rig.index(w[0]);
            if (b >= 0) {
                double side = Double.parseDouble(w[1]);
                double share = w[0].endsWith("mid") ? 0.6 : 1.0;
                this.pose[b][2] += side * swing * share;
                this.pose[b][1] += side * swing * 0.5 * share;
            }
        }
    }

    static void clear(double[][] pose) {
        for (double[] p : pose) {
            java.util.Arrays.fill(p, 0.0);
            p[6] = 1.0;
            p[7] = 1.0;
            p[8] = 1.0;
        }
    }

    static double smooth(double t) {
        double c = Math.max(0.0, Math.min(1.0, t));
        return c * c * (3.0 - 2.0 * c);
    }
}
