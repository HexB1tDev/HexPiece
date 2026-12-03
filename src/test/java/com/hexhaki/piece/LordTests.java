package com.hexhaki.piece;

import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import com.hexhaki.piece.lord.LordTrail;
import java.io.FileInputStream;

/**
 * 4.2.4 (the owner: "Add this new mob into our oceans, only 1 spawns at a time name is hexhaki:lordofthecoast ... they have 750 HP and
 * each bite deals 15 hearts ... they never get stunned but can be spooked by strong conquerors haki ... they are big and thick at least
 * 15 blocks of length, size van vary and colors too"): the Lord of the Coast's model and animations as baked from the owner's file, its
 * pose (skinning that keeps the rest, every frame finite, the swim at least 15 blocks long), its rules.
 * 4.2.5 (the owner: "The Lords of The Coast are stiff, they barely swim ... they're way too small"): 6 to 9 times the owner's model,
 * its head at the box, its swim wave at the pace it swims, its turns no tighter than its body, its body laid along the way it swam
 * (lord/LordTrail).
 */
public final class LordTests {
    private LordTests() {
    }

    /**
     * 4.9.2 (the owner: "the sea beasts hitbox have to be the size of the entire body"): its body's boxes are laid along the way its head
     * swam (LordTrail.back): along a way swum, each the distance back along it; past the way's end, straight on from its last stretch;
     * with no way yet, straight behind the head; and the Lord is one of Forge's multipart entities passing every blow to itself.
     */
    static void partsAlong() throws Exception {
        com.hexhaki.piece.lord.LordTrail t = new com.hexhaki.piece.lord.LordTrail();
        double[] at = new double[3];
        Check.that(!t.back(5.0, 0.0, 1.0, at), "no way swum: no place yet");
        // swum along +x then turned to +z: newest last added
        for (int x = 0; x <= 20; x++) {
            t.add(x, 60.0, 0.0, 200.0);
        }
        for (int z = 1; z <= 10; z++) {
            t.add(20.0, 60.0, z, 200.0);
        }
        Check.that(t.back(0.0, 0.0, 1.0, at) && Math.abs(at[0] - 20.0) < 1e-9 && Math.abs(at[2] - 10.0) < 1e-9, "at 0 the head's own place");
        t.back(4.0, 0.0, 1.0, at);
        Check.that(Math.abs(at[0] - 20.0) < 1e-6 && Math.abs(at[2] - 6.0) < 1e-6, "4 back along the last stretch (" + at[0] + ", " + at[2] + ")");
        t.back(15.0, 0.0, 1.0, at);
        Check.that(Math.abs(at[0] - 15.0) < 1e-6 && Math.abs(at[2]) < 1e-6, "15 back round the turn, on the first stretch (" + at[0] + ", " + at[2] + ")");
        t.back(40.0, 0.0, 1.0, at);
        Check.that(Math.abs(at[0] + 10.0) < 1e-6 && Math.abs(at[2]) < 1e-6, "past the way's end straight on from its last stretch");
        String lord = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/npc/LordOfTheCoast.java"));
        String part = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/npc/LordPart.java"));
        Check.that(lord.contains("public boolean isMultipartEntity() {\n        return true;") && lord.contains("public net.minecraftforge.entity.PartEntity<?>[] getParts()")
            && lord.contains("this.parts[i].m_20234_(id + i + 1);"), "the Lord is a multipart entity, its parts numbered after it");
        Check.that(part.contains("return this.getParent().m_6469_(source, amount);") && part.contains("public boolean m_6087_() {\n        return true;"),
            "a blow on any part is a blow on the Lord (and a part can be picked)");
        String renderer = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/npc/LordRenderer.java"));
        Check.that(renderer.contains("FormHurt.of(lord)") && !renderer.contains("f_118083_"), "it flashes red when hurt (never the plain overlay)");
    }

    public static void main(String[] args) throws Exception {
        LordModel model = LordModel.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord.bin"));
        LordAnims anims = LordAnims.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord_anims.bin"));
        model(model);
        anims(model, anims);
        partsAlong();
        pose(model, anims);
        rules();
        trail();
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
            Check.that(mouthZ > hi - 0.8 * LordRules.SIZE_LEAST, "swimming its jaws lead");
            Check.that(Math.abs(mouthZ) < LordRules.WIDTH, "swimming its jaws by its box (the head at the box: 4.2.5)");
        }
        // 4.3.2: a strike moves the head alone (the owner's clips: the skull and the jaw), the body swimming on as it was
        double[] swimOnly = new double[m.bones() * 6];
        pose.mix(a, 1.0, 0, 0.7, -1, 0, 0);
        System.arraycopy(pose.added, 0, swimOnly, 0, swimOnly.length);
        int skull = m.bone("skull");
        int mandible = m.bone("mandible");
        for (int shot : new int[] {LordAnims.BITE, LordAnims.LUNGE, LordAnims.JUMP}) {
            pose.mix(a, 1.0, 0, 0.7, shot, 0.5, 1.0);
            Check.that(pose.coil == 0.0, "striking it is not coiled (" + shot + ")");
            for (int b = 0; b < m.bones(); b++) {
                boolean head = b == skull || b == mandible || m.parent[b] == skull || m.parent[b] == mandible;
                for (int k = 0; k < 6; k++) {
                    if (!head) {
                        Check.near(pose.added[b * 6 + k], swimOnly[b * 6 + k], 1e-9, "a strike leaves the body swimming (" + m.names[b] + ")");
                    }
                }
            }
        }
        pose.mix(a, 1.0, 0, 0.7, LordAnims.BITE, LordRules.BITE_AT / 20.0 * 0.5, 1.0);
        double open = pose.added[mandible * 6];
        pose.mix(a, 1.0, 0, 0.7, -1, 0, 0);
        Check.that(Math.abs(open - pose.added[mandible * 6]) > 5.0, "the jaws open to bite (" + open + ")");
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
        Check.that(least >= LordRules.SIZE_LEAST && most <= LordRules.SIZE_MOST && most - least > 1.2, "sizes vary between 3.5 and 5");
        Check.that(LordRules.length(LordRules.SIZE_LEAST) >= 60.0 && LordRules.length(LordRules.SIZE_MOST) <= 95.0, "4.4.7: 60 to 95 blocks long "
            + "(the owner: \"seriously it needs to be super big\", then \"far too big rn\" at 109 to 163)");
        Check.that(LordRules.under(LordRules.SIZE_LEAST) > 8.0, "4.2.5: roaming its head keeps deep (the owner: \"it does not usually come to "
            + "the surface unless its attacking something\")");
        Check.that(colours.size() == LordRules.VARIANTS, "every colour comes");
        Check.that(LordRules.length(LordRules.SIZE_LEAST) >= 15.0, "the least of them at least 15 blocks");
        // 4.2.5: the swim wave at the pace it swims (a little faster than the body moves: it never slides), never stopping while it moves
        for (double size : new double[] {LordRules.SIZE_LEAST, LordRules.SIZE_MOST}) {
            for (double speed : new double[] {LordRules.ROAM, LordRules.HUNT}) {
                double rate = LordRules.swimRate(speed, size);
                double wave = rate * LordRules.WAVE * size / 20.0; // blocks a tick the wave runs back
                Check.that(rate >= 0.25 && rate <= 1.3 && wave >= speed - 1e-9, "the wave outruns the body (" + speed + " at " + size + ")");
                double radius = speed / Math.toRadians(LordRules.turn(speed, size));
                Check.that(radius >= LordRules.TURN_RADIUS * size * 0.99, "it turns no tighter than its body allows (" + radius + ")");
            }
        }
        Check.that(LordRules.swimRate(0.0, 3.0) == 0.45 && LordRules.swimRate(5.0, 3.0) == 1.5, "the swim rate held between 0.45 and 1.5");
        // 4.3.2 (the owner: "its too slow ... hardly turns"): faster, turning within a little over its own size
        Check.that(LordRules.ROAM >= 0.4 && LordRules.HUNT >= 0.9 && LordRules.TURN_RADIUS <= 1.5, "faster, turning readily");
        Check.that(LordRules.turn(LordRules.HUNT, LordRules.SIZE_MOST) >= 4.0, "hunting it turns 4 degrees a tick or more");
        // the strike's rear: up before it, down past level as the jaws close, none after; a breach rears nothing (it leaps)
        for (int shot : new int[] {LordAnims.BITE, LordAnims.LUNGE}) {
            int at = shot == LordAnims.BITE ? LordRules.BITE_AT : LordRules.LUNGE_AT;
            int length = shot == LordAnims.BITE ? LordRules.BITE_TICKS : LordRules.LUNGE_TICKS;
            Check.that(LordRules.rear(shot, 0) == 0.0 && LordRules.rear(shot, at * 0.6) > 0.9, "it rears back (" + shot + ")");
            Check.that(LordRules.rear(shot, at) < 0.0, "it snaps down as the jaws close (" + shot + ")");
            Check.that(Math.abs(LordRules.rear(shot, length - 0.01)) < 0.01 && LordRules.rear(shot, length + 5) == 0.0, "and is level again");
            double last = 0;
            for (double t = 0; t <= length; t += 0.25) {
                double r = LordRules.rear(shot, t);
                Check.that(Math.abs(r - last) < 0.25, "the rear moves smoothly (" + shot + " at " + t + ")");
                last = r;
            }
        }
        Check.that(LordRules.rear(LordAnims.JUMP, 20) == 0.0, "a breach leaps, it does not rear");
        Check.that(!LordRules.spooks(LordRules.SPOOK_MASTERY - 1) && LordRules.spooks(LordRules.SPOOK_MASTERY) && LordRules.spooks(1000),
            "only a strong Conqueror's Haki spooks it");
    }

    /** 4.2.5: the body laid along the way the head swam. */
    static void trail() {
        float[] pos = new float[3];
        float[] nrm = new float[3];
        // no way yet, or held straight: the model as it is (turned to its facing, here +Z), the head at the anchor
        LordTrail t = new LordTrail();
        t.frame(0, 0, 0, 1.0, 2.0, 3.0, 0, 0, 1, 1.0, 40, 3);
        t.bend(0.5, 0.25, -10.0, 0, 1, 0, pos, nrm, 0);
        Check.near(pos[0], 1.5, 1e-4, "no way yet: straight (x)");
        Check.near(pos[1], 2.25, 1e-4, "no way yet: straight (y)");
        Check.near(pos[2], -7.0, 1e-4, "no way yet: straight (z)");
        Check.near(nrm[1], 1.0, 1e-4, "no way yet: its up is up");
        // a straight way behind it: the same as held straight
        for (double z = -60; z <= 0; z += 0.25) {
            t.add(0, 0, z, 80);
        }
        t.frame(0, 0, 0, 0, 0, 0.1, 0, 0, 1, 1.0, 50, 3);
        t.bend(0.3, 0.2, -20.0, 1, 0, 0, pos, nrm, 0);
        Check.near(pos[0], 0.3, 1e-3, "a straight way: straight (x)");
        Check.near(pos[2], -19.9, 1e-3, "a straight way: straight (z)");
        Check.near(nrm[0], 1.0, 1e-3, "a straight way: its side is its side");
        // round a circle: every part of the body where the head was on it, turned along it
        LordTrail c = new LordTrail();
        double r = 12.0;
        for (double a = 0; a <= 4.0; a += 0.01) {
            c.add(r * Math.cos(a), 5.0, r * Math.sin(a), 80);
        }
        double end = 4.0;
        double hx = r * Math.cos(end);
        double hz = r * Math.sin(end);
        // swimming counter-clockwise seen from above: heading the circle's tangent
        double fx = -Math.sin(end);
        double fz = Math.cos(end);
        c.frame(0, 0, 0, hx, 5.0, hz, fx, 0, fz, 1.0, 40, 1.0);
        for (double u = 2; u <= 30; u += 2) {
            c.bend(0, 0, -u, 0, 0, 1, pos, nrm, 0);
            double d = Math.hypot(pos[0], pos[2]);
            Check.that(Math.abs(d - r) < 0.25 && Math.abs(pos[1] - 5.0) < 1e-3, "round a circle: " + u + " back on it (" + d + ")");
            double back = end - u / r; // where the head was u back
            Check.that(Math.hypot(pos[0] - r * Math.cos(back), pos[2] - r * Math.sin(back)) < 0.3, "round a circle: where the head was");
            // turned along the way there: its ahead the circle's tangent there
            Check.that(nrm[0] * -Math.sin(back) + nrm[2] * Math.cos(back) > 0.98, "round a circle: turned along it");
        }
        // its side kept: a point to its side stays off the line, the body's breadth kept
        c.bend(1.5, 0, -10, 0, 0, 1, pos, nrm, 0);
        double d = Math.hypot(pos[0], pos[2]);
        Check.that(Math.abs(Math.abs(d - r) - 1.5) < 0.2, "its breadth kept round the turn (" + d + ")");
        // half following: between the two
        c.frame(0, 0, 0, hx, 5.0, hz, fx, 0, fz, 0.5, 40, 1.0);
        c.bend(0, 0, -10, 0, 0, 1, pos, nrm, 0);
        double sx = hx - 10 * fx;
        double sz = hz - 10 * fz;
        double back = end - 10 / r;
        Check.near(pos[0], (sx + r * Math.cos(back)) / 2, 0.3, "half following: halfway (x)");
        Check.near(pos[2], (sz + r * Math.sin(back)) / 2, 0.3, "half following: halfway (z)");
        // a jump clears the way
        c.add(500, 5, 500, 80);
        Check.that(c.count() == 1, "a jump clears the way");
        // 4.3.2 (the owner's screenshot: the body standing up out of the sea): out of the water the way is not kept, so the body goes
        // from the head down to where it last swam; past the way's end it goes on level, never climbing
        com.hexhaki.piece.lord.LordLook look = new com.hexhaki.piece.lord.LordLook();
        for (int tk = 0; tk < 40; tk++) {
            look.tick(tk, 0, -3, tk * 0.5, 0, -3, tk * 0.5 - 0.5, 0, 1.0, true);
        }
        int kept = look.trail.count();
        for (int tk = 40; tk < 70; tk++) {
            double y = -3 + (tk - 40) * 0.8; // a leap: up out of the water
            look.tick(tk, 0, y, 20, 0, y - 0.8, 20, 0, 1.0, false);
        }
        Check.that(look.trail.count() == kept, "a leap through the air is not kept");
        look.trail.frame(0, 0, 0, 0, 20, 20, 0, 0, 1, 1.0, 40, 1.0, 0.0, 3.0, 3.0);
        for (double u = 2; u <= 40; u += 2) {
            look.trail.bend(0, 0, -u, 0, 1, 0, pos, nrm, 0);
            Check.that(pos[1] <= 20.0 + 1e-3 && (u < 24 || pos[1] <= -3.0 + 0.5), "the body never above the head, back down where it swam ("
                + u + ": " + pos[1] + ")");
        }
        LordTrail rising = new LordTrail();
        for (double z = 0; z >= -20; z -= 0.5) {
            rising.add(0, -z * 0.3, z, 80); // older points higher (a dive)
        }
        rising.frame(0, 0, 0, 0, 0, 0.5, 0, 0, 1, 1.0, 60, 1.0, 0.0, 3.0, 3.0);
        rising.bend(0, 0, -50, 0, 1, 0, pos, nrm, 0);
        Check.that(pos[1] <= 6.0 + 0.2, "past the way's end it goes on level (" + pos[1] + ")");
        // the strike's rear lifts the head, less and less down the neck
        LordTrail straight = new LordTrail();
        for (double z = 0; z >= -60; z -= 0.25) {
            straight.add(0, 0, z, 80);
        }
        straight.frame(0, 0, 0, 0, 0, 0.1, 0, 0, 1, 1.0, 50, 1.0, 4.0, 10.0, 3.0);
        straight.bend(0, 0, 0, 0, 1, 0, pos, nrm, 0);
        double h0 = pos[1];
        straight.bend(0, 0, -5, 0, 1, 0, pos, nrm, 0);
        double h5 = pos[1];
        straight.bend(0, 0, -20, 0, 1, 0, pos, nrm, 0);
        Check.that(Math.abs(h0 - 4.0) < 0.05 && h5 > 0.5 && h5 < h0 && Math.abs(pos[1]) < 0.05, "reared: the head up, the neck bending, the body level");
    }
}
