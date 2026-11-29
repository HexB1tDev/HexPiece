package com.hexhaki.piece;

import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import java.io.FileInputStream;

/**
 * 4.2.4 (the owner: "Add this new mob into our oceans, only 1 spawns at a time name is hexhaki:lordofthecoast ... they have 750 HP and
 * each bite deals 15 hearts ... they never get stunned but can be spooked by strong conquerors haki ... they are big and thick at least
 * 15 blocks of length, size van vary and colors too"): the Lord of the Coast's model and animations as baked from the owner's file, its
 * pose (skinning that keeps the rest, every frame finite, the swim at least 15 blocks long), its rules.
 */
public final class LordTests {
    private LordTests() {
    }

    public static void main(String[] args) throws Exception {
        LordModel model = LordModel.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord.bin"));
        LordAnims anims = LordAnims.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord_anims.bin"));
        model(model);
        anims(model, anims);
        pose(model, anims);
        rules();
        Check.done("LordTests");
    }

    static void model(LordModel m) {
        Check.that(m.bones() == 48 && m.bone("skull") >= 0 && m.bone("mandible") >= 0 && m.bone("master") == 0, "the owner's 48 bones");
        Check.that(m.vertices() > 20000 && m.triangleCount() == 44800, "the owner's whole mesh");
        for (int v = 0; v < m.vertices(); v++) {
            int c = m.count[v];
            Check.that(c >= 1 && c <= 4, "every vertex weighted (1 to 4 bones)");
            double sum = 0;
            for (int k = 0; k < c; k++) {
                Check.that(m.bone[v * 4 + k] >= 0 && m.bone[v * 4 + k] < m.bones(), "a weight's bone is a bone");
                sum += m.weight[v * 4 + k];
            }
            Check.near(sum, 1.0, 1e-4, "a vertex's weights make one");
            Check.that(m.uv[v * 2] >= -1e-6 && m.uv[v * 2] <= 1 + 1e-6 && m.uv[v * 2 + 1] >= -1e-6 && m.uv[v * 2 + 1] <= 1 + 1e-6, "uv on the texture");
        }
        for (int t = 0; t < m.triangleCount() * 3; t++) {
            Check.that(m.triangles[t] >= 0 && m.triangles[t] < m.vertices(), "a triangle's corners are vertices");
        }
        for (int i = 1; i < m.bones(); i++) {
            Check.that(m.parent[i] >= 0 && m.parent[i] < i, "a bone's parent comes before it");
        }
    }

    static void anims(LordModel m, LordAnims a) {
        String[] names = {"idle_ambient", "swim", "bite", "lunge", "jump"};
        for (int i = 0; i < names.length; i++) {
            Check.that(a.names[i].equals(names[i]), "the owner's " + names[i]);
        }
        Check.that(a.loop[LordAnims.IDLE] && a.loop[LordAnims.SWIM] && !a.loop[LordAnims.BITE], "the idle and the swim loop, the rest once");
        Check.near(a.seconds(LordAnims.BITE) * 20, LordRules.BITE_TICKS, 0.01, "the bite's ticks");
        Check.near(a.seconds(LordAnims.LUNGE) * 20, LordRules.LUNGE_TICKS, 0.01, "the lunge's ticks");
        Check.near(a.seconds(LordAnims.JUMP) * 20, LordRules.JUMP_TICKS, 0.01, "the jump's ticks");
        double[] out = new double[m.bones() * 6];
        for (int anim = 0; anim < 5; anim++) {
            for (double t = 0; t <= a.seconds(anim) + 0.5; t += 0.037) {
                java.util.Arrays.fill(out, 0);
                a.sample(anim, t, 1.0, out);
                for (double x : out) {
                    Check.that(Double.isFinite(x) && Math.abs(x) < 400, names[anim] + ": every channel finite");
                }
            }
        }
        // a loop's end meets its start
        double[] a0 = new double[m.bones() * 6];
        double[] a1 = new double[m.bones() * 6];
        a.sample(LordAnims.SWIM, 0.0, 1.0, a0);
        a.sample(LordAnims.SWIM, a.seconds(LordAnims.SWIM) - 1e-6, 1.0, a1);
        for (int k = 0; k < a0.length; k++) {
            Check.that(Math.abs(a0[k] - a1[k]) < 2.0, "the swim's loop closes");
        }
    }

    static void pose(LordModel m, LordAnims a) {
        LordPose pose = new LordPose(m);
        java.util.Arrays.fill(pose.added, 0);
        pose.solve();
        float[] pos = new float[m.vertices() * 3];
        float[] nrm = new float[m.vertices() * 3];
        pose.skin(pos, nrm);
        for (int k = 0; k < pos.length; k++) {
            Check.that(Math.abs(pos[k] - m.position[k]) < 1e-3, "at rest every vertex where the owner put it");
        }
        // every pose the game mixes: finite, the body whole (no vertex flung far off)
        double[][] mixes = {{1, 0, 0.8, -1, 0, 0}, {0, 1.0, 0, -1, 0, 0}, {0.5, 1.0, 1.0, -1, 0, 0}, {0, 0, 0, LordAnims.BITE, 0.5, 1},
            {0, 0, 0, LordAnims.LUNGE, 0.9, 1}, {0, 0, 0, LordAnims.JUMP, 1.05, 1}, {1, 0, 2.0, LordAnims.BITE, 0.3, 0.5}};
        for (double[] x : mixes) {
            pose.mix(a, x[0], x[1], x[2], (int) x[3], x[4], x[5]);
            pose.skin(pos, nrm);
            for (int k = 0; k < pos.length; k++) {
                Check.that(Float.isFinite(pos[k]) && Math.abs(pos[k]) < 400, "posed: every vertex finite and near");
                Check.that(Float.isFinite(nrm[k]), "posed: every normal finite");
            }
        }
        // the swim: at least 15 blocks long at the smallest size (the owner: "at least 15 blocks of length"), its head ahead (+Z)
        for (double t = 0; t < a.seconds(LordAnims.SWIM); t += 0.4) {
            pose.mix(a, 1.0, 0, t, -1, 0, 0);
            pose.skin(pos, null);
            double lo = Double.MAX_VALUE;
            double hi = -Double.MAX_VALUE;
            double[] p = new double[3];
            for (int v = 0; v < m.vertices(); v += 7) {
                p[0] = pos[v * 3];
                p[1] = pos[v * 3 + 1];
                p[2] = pos[v * 3 + 2];
                double z = pose.place(p, LordRules.SIZE_LEAST, 0, 0)[2];
                lo = Math.min(lo, z);
                hi = Math.max(hi, z);
            }
            Check.that(hi - lo >= 15.0, "swimming it is at least 15 blocks long (" + (hi - lo) + ")");
            double mouthZ = pose.place(pose.mouth(), LordRules.SIZE_LEAST, 0, 0)[2];
            Check.that(mouthZ > hi - 2.0, "swimming its jaws lead");
        }
        // the strikes reach ahead of it
        pose.mix(a, 0, 0, 0, LordAnims.LUNGE, LordRules.LUNGE_AT / 20.0, 1);
        double lunge = pose.place(pose.mouth(), 1.0, 0, 0)[2];
        pose.mix(a, 0, 1.0, 0, -1, 0, 0);
        double idle = pose.place(pose.mouth(), 1.0, 0, 0)[2];
        Check.that(lunge > idle + 1.5, "the lunge strikes ahead (" + idle + " -> " + lunge + ")");
    }

    static void rules() {
        Check.that(LordRules.HEALTH == 750.0, "750 HP");
        Check.that(LordRules.BITE == 30.0F, "a bite 15 hearts");
        double least = 9;
        double most = 0;
        java.util.Set<Integer> colours = new java.util.HashSet<>();
        for (long seed = -5000; seed < 5000; seed += 7) {
            double s = LordRules.size(seed);
            least = Math.min(least, s);
            most = Math.max(most, s);
            int v = LordRules.variant(seed);
            Check.that(v >= 0 && v < LordRules.VARIANTS, "a colour of the four");
            colours.add(v);
        }
        Check.that(least >= LordRules.SIZE_LEAST && most <= LordRules.SIZE_MOST && most - least > 0.4, "sizes vary between 1 and 1.5");
        Check.that(colours.size() == LordRules.VARIANTS, "every colour comes");
        Check.that(LordRules.length(LordRules.SIZE_LEAST) >= 15.0, "the least of them at least 15 blocks");
        Check.that(!LordRules.spooks(LordRules.SPOOK_MASTERY - 1) && LordRules.spooks(LordRules.SPOOK_MASTERY) && LordRules.spooks(1000),
            "only a strong Conqueror's Haki spooks it");
    }
}
