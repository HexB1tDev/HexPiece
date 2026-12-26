/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece;

import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.server.SupaKit;
import com.hexhaki.piece.server.SupaMoves;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.supa.SupaArt;
import com.hexhaki.piece.supa.SupaPace;
import com.hexhaki.piece.supa.SupaRig;
import com.hexhaki.piece.supa.SupaSteel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Supa Supa no Mi: every blade closed, solid, lit and drawn out to a point; its cuts finite and within a phone's budget at their
 * busiest; its dashes smooth from their first tick to their last and its skating never faster than its top speed; every clip of its moves
 * known to the clients, long enough for the cut its edges make in it, and with a first-person hand of its own.
 */
public final class SupaTests {
    private static final Path MOVES = Path.of("src/main/java/com/hexhaki/piece/server/SupaMoves.java");
    private static final Path CLIENT = Path.of("src/main/java/com/hexhaki/piece/client/supa");

    private SupaTests() {
    }

    public static void main(String[] args) throws Exception {
        steel();
        cuts();
        pace();
        clips();
        hands();
        rules();
        Check.done("SupaTests");
    }

    /** What a plate sink has seen. */
    static final class Seen implements SupaSteel.Plates {
        int plates;
        boolean finite = true;
        boolean lit = true;
        boolean solid = true;
        final double[] low = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        final double[] high = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};

        @Override
        public void plate(double[] xyz, double[] normals, int[] argb) {
            this.plates++;
            for (int i = 0; i < 12; i++) {
                this.finite &= Double.isFinite(xyz[i]) && Double.isFinite(normals[i]);
                this.low[i % 3] = Math.min(this.low[i % 3], xyz[i]);
                this.high[i % 3] = Math.max(this.high[i % 3], xyz[i]);
            }
            for (int k = 0; k < 4; k++) {
                double l = Math.sqrt(normals[k * 3] * normals[k * 3] + normals[k * 3 + 1] * normals[k * 3 + 1] + normals[k * 3 + 2] * normals[k * 3 + 2]);
                this.lit &= Math.abs(l - 1.0) < 1.0E-3;
                this.solid &= argb[k] >>> 24 == 255;
            }
        }
    }

    static SupaSteel.Frame frame() {
        SupaSteel.Frame f = new SupaSteel.Frame();
        java.util.Arrays.fill(f.m, 0.0);
        java.util.Arrays.fill(f.view, 0.0);
        f.m[0] = f.m[5] = f.m[10] = 1.0;
        f.view[0] = f.view[4] = f.view[8] = 1.0;
        return f;
    }

    static void steel() {
        SupaSteel.Frame f = frame();
        SupaSteel.Blade[] blades = {SupaSteel.ARM, SupaSteel.CLAW, SupaSteel.SKATE, SupaSteel.FIN};
        String[] names = {"arm", "finger", "skate", "fin"};
        for (int b = 0; b < blades.length; b++) {
            double[][] rows = blades[b].rows();
            double[] last = rows[rows.length - 1];
            Check.that(Math.abs(last[0] - last[2]) < 1.0E-9 && Math.abs(last[1] - last[3]) < 1.0E-9 && last[4] < 1.0E-9,
                "the " + names[b] + " blade ends in a point");
            Seen seen = new Seen();
            SupaSteel.blade(seen, f, blades[b], SupaSteel.ARM_MOUNT, 1.0, 1.0);
            Check.that(seen.plates > 0 && seen.finite && seen.lit && seen.solid, "the " + names[b] + " blade: whole, solid, lit (" + seen.plates + " plates)");
            Seen none = new Seen();
            SupaSteel.blade(none, f, blades[b], SupaSteel.ARM_MOUNT, 0.0, 1.0);
            Check.that(none.plates == 0, "the " + names[b] + " blade put away draws nothing");
        }
        Seen small = new Seen();
        Seen large = new Seen();
        SupaSteel.blade(small, f, SupaSteel.ARM, SupaSteel.ARM_MOUNT, 1.0, 1.0);
        SupaSteel.blade(large, f, SupaSteel.ARM, SupaSteel.ARM_MOUNT, 1.0, 1.66);
        Check.that(large.high[1] > small.high[1] * 1.3, "a held slash's blade grows: " + small.high[1] + " to " + large.high[1]);
        Seen whole = new Seen();
        for (double grown = 0.1; grown < 1.05; grown += 0.1) {
            for (boolean slim : new boolean[] {false, true}) {
                Seen seen = new Seen();
                SupaSteel.arm(seen, f, 7, grown, grown, grown, grown * 9, slim);
                Check.that(seen.finite && seen.lit && seen.solid && seen.plates < 1600, "an arm of blades at " + grown + ": " + seen.plates);
            }
        }
        Seen head = new Seen();
        SupaSteel.skin(head, f, SupaSteel.BOXES[0], SupaSteel.climbed(0, 1.0), 0.45);
        Check.that(!head.solid, "a steel head's own face still shows through");
        for (int i = 1; i < SupaSteel.BOXES.length; i++) {
            SupaSteel.skin(whole, f, SupaSteel.BOXES[i], SupaSteel.climbed(i, 1.0), 0.0);
            if (SupaSteel.fin(i) != null) {
                SupaSteel.blade(whole, f, SupaSteel.FIN, SupaSteel.fin(i), SupaSteel.finned(i, 1.0), 1.0);
            }
        }
        Check.that(whole.finite && whole.lit && whole.solid && whole.plates > 60 && whole.plates < 4000, "the whole body in steel: " + whole.plates + " plates, finite " + whole.finite + ", lit " + whole.lit + ", solid " + whole.solid);
    }

    static void cuts() {
        int[] count = {0};
        boolean[] finite = {true};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        StyleShow.Place place = new StyleShow.Place(0, -1.6, 3, 0.6);
        for (int age = 0; age <= 36; age += 2) {
            for (double coat : new double[] {0.0, 1.0}) {
                count[0] = 0;
                // three users at their busiest: slashes and Xs in the air, bodies cut, marked and in flower, a dash, a whirl's end
                for (int k = 0; k < 3; k++) {
                    double x = -3 + 3 * k;
                    for (int n = 0; n < 3; n++) {
                        SupaArt.crescent(sink, x, 0, 4 + age * 0.5 + n, 0, 0, 1, 0.24, 1.0 + 0.8 * n, age, 1.0, coat);
                    }
                    SupaArt.crossed(sink, x, 0, 6 + age * 0.4, 0, 0, 1, 0.08 * age, 1.7, age, 1.0, coat);
                    SupaArt.saw(sink, x, 0, 8, 0, 0, 1, SupaMoves.SAW_REACH, age, 1.0, coat, k);
                    for (int n = 0; n < 4; n++) {
                        SupaArt.gash(sink, x + n, 0, 5, 0.4 * n, 1.4, 0.09, age, SupaArt.GASH_LIFE, coat);
                        SupaArt.sparks(sink, x + n, 0, 5, 0, 0.2, 1, 1.0, age, n);
                    }
                    SupaArt.glance(sink, x, 0, 3, 0, 1, age, k);
                    SupaArt.brand(sink, x, 0, 6, 0.9, SupaMoves.BRAND_WAIT, age, coat, k);
                    SupaArt.bloom(sink, x, 0, 7, 1.2, SupaArt.BREATH, age, coat, k);
                    SupaArt.burst(sink, x, 0, 4, 6.5, 20, age, coat, k);
                    SupaArt.bore(sink, x, 0, 4, 0, 0, 1, age, 1.0, coat, k);
                    SupaArt.thrust(sink, x, 0, 4, 0, 0, 1, 1.15, age, coat, k);
                    SupaArt.pass(sink, x, 0, -12, x, 0, 1, 1.0, coat, k);
                    SupaArt.whirl(sink, x, 0, 6, SupaMoves.BREAK_REACH, age * SupaArt.WHIRLS, 1.0, age, coat, k, 1.0);
                    SupaArt.spray(sink, x, -1.5, 4, 0, 1, 0.5, age, k);
                    int from = age;
                    for (int side = 0; side < 2; side++) {
                        SupaArt.trail(sink, t -> StylePoser.sample("supa_spin", (float) t), SupaArt.cut("supa_spin"), from, side == 0, place, coat, 1.0);
                    }
                }
                Check.that(finite[0], "the cuts are finite at " + age);
                Check.that(count[0] < 26000, "three users' cuts at once fit a phone's budget at " + age + " (" + count[0] + " quads)");
            }
        }
        // each ends: nothing of a cut is left once its life is over
        count[0] = 0;
        SupaArt.gash(sink, 0, 0, 5, 0.4, 1.4, 0.09, SupaArt.GASH_LIFE + 0.1, SupaArt.GASH_LIFE, 0);
        SupaArt.sparks(sink, 0, 0, 5, 0, 0.2, 1, 1.0, SupaArt.SPARK_LIFE + 0.1, 1);
        SupaArt.bloom(sink, 0, 0, 7, 1.2, SupaMoves.DAISY_BREATH, SupaMoves.DAISY_BREATH + SupaArt.BLOOM_LIFE - SupaArt.BREATH + 0.1, 0, 1);
        SupaArt.brand(sink, 0, 0, 7, 0.9, SupaMoves.BRAND_WAIT, SupaMoves.BRAND_WAIT + SupaArt.SPARK_LIFE + 0.1, 0, 1);
        SupaArt.thrust(sink, 0, 0, 7, 0, 0, 1, 1.15, SupaArt.SPARK_LIFE + 0.1, 0, 1);
        SupaArt.bore(sink, 0, 0, 7, 0, 0, 1, 9, 0.0, 0, 1);
        SupaArt.whirl(sink, 0, 0, 7, 3.8, 9, SupaArt.whirling(33.0), 9, 0, 1, 1.0);
        SupaArt.spray(sink, 0, 0, 7, 0, 1, 0.6, SupaArt.SPRAY_LIFE + 0.1, 1);
        SupaArt.burst(sink, 0, 0, 4, 4.6, 12, SupaArt.BURST_LIFE + 0.1, 0, 1);
        Check.that(count[0] == 0, "a cut's light is gone when its life is over (" + count[0] + " quads left)");
        // a sweep, never a hoop: what a blade leaves behind it in a whirl of the whole body stays short of half a round
        for (String clip : new String[] {"supa_claw_4", "supa_spin", "supa_daisy_back"}) {
            double[] long0 = {0.0};
            FireMesh.Sink rim = (xyz, argb) -> long0[0] += argb[0] >>> 24 > 30 ? Math.hypot(xyz[3] - xyz[0], xyz[5] - xyz[2]) : 0.0;
            for (double t = SupaArt.cut(clip).from() + 0.5; t < SupaArt.cut(clip).to(); t += 0.5) {
                long0[0] = 0.0;
                double at = t;
                SupaArt.trail(rim, k -> StylePoser.sample(clip, (float) k), SupaArt.cut(clip), at, true, place, 0.0, 1.0);
                Check.that(long0[0] < (SupaArt.cut(clip).claws() ? 4 : 1) * 3 * 3.6, clip + ": its trail is a sweep, not a hoop, at " + t + " (" + long0[0] + ")");
            }
        }
        Check.that(SupaArt.spring(0.0) == 0.0 && Math.abs(SupaArt.spring(1.0) - 1.0) < 1.0E-9, "a blade springs from nothing to its length");
    }

    static void pace() {
        int[][] dashes = {{SupaPace.DRILL_WIND, SupaPace.ticks(13.0, SupaPace.DRILL_SPEED, SupaPace.DRILL_WIND)},
            {SupaPace.DAISY_WIND, SupaPace.ticks(19.0, SupaPace.DAISY_SPEED, SupaPace.DAISY_WIND)}};
        double[] length = {13.0, 19.0};
        for (int d = 0; d < dashes.length; d++) {
            int wind = dashes[d][0];
            int ticks = dashes[d][1];
            double was = 0.0;
            double most = 0.0;
            boolean on = true;
            for (int k = 0; k <= ticks; k++) {
                double at = SupaPace.at(k, wind, ticks);
                on &= at >= was;
                most = Math.max(most, (at - was) * length[d]);
                was = at;
            }
            Check.that(on && SupaPace.at(wind, wind, ticks) == 0.0 && Math.abs(was - 1.0) < 1.0E-9, "a dash gathers, then runs its whole way");
            Check.that(most < 2.95, "no tick of a dash is longer than the client's own limit (3 blocks): " + most);
            Check.that(SupaPace.at(ticks, wind, ticks) - SupaPace.at(ticks - 1, wind, ticks) < most / length[d], "a dash settles at its end");
        }
        double[] v = {0.0, 0.0};
        double most = 0.0;
        double jump = 0.0;
        for (int k = 0; k < 200; k++) {
            double way = k < 60 ? 0.0 : Math.PI * 0.75;
            double[] was = v.clone();
            SupaPace.skate(v[0], v[1], Math.sin(way), Math.cos(way), true, v);
            most = Math.max(most, Math.hypot(v[0], v[1]));
            jump = Math.max(jump, Math.hypot(v[0] - was[0], v[1] - was[1]));
        }
        Check.that(most <= SupaPace.SKATE_SPEED + 1.0E-9 && Math.hypot(v[0], v[1]) > SupaPace.SKATE_SPEED * 0.98, "skating reaches its top speed, never more: " + most);
        Check.that(jump < 0.25, "a skater turns, never snaps round: " + jump);
        double before = Math.hypot(v[0], v[1]);
        for (int k = 0; k < 10; k++) {
            SupaPace.skate(v[0], v[1], 0, 0, true, v);
        }
        Check.that(Math.hypot(v[0], v[1]) > before * 0.6, "let go of the keys, the skates glide on");
    }

    static void clips() throws Exception {
        String moves = Files.readString(MOVES);
        TreeSet<String> played = new TreeSet<>();
        Matcher m = Pattern.compile("(?:animate|hold)\\(player, \"(supa_[a-z_0-9]+)\"").matcher(moves);
        while (m.find()) {
            played.add(m.group(1));
        }
        Check.that(played.equals(new TreeSet<>(SupaArt.CLIPS)), "every clip the moves play has its number: " + played);
        for (String clip : SupaArt.CLIPS) {
            int[] length = ClipTests.clip(clip);
            Check.that(length != null && length[1] == 0, clip + " is a clip, and ends");
            if (length == null) {
                continue;
            }
            SupaArt.Cut cut = SupaArt.cut(clip);
            Check.that(cut == null || cut.from() >= 0 && cut.to() > cut.from() && cut.to() <= length[0], clip + ": its cut lies within it");
            String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json"), StandardCharsets.UTF_8);
            boolean skating = clip.equals("supa_skate") || clip.equals("supa_stride") || clip.equals("supa_spin");
            Check.that(!json.contains("\"head\"") && (skating || !json.contains("\"rightLeg\"") && !json.contains("\"leftLeg\"")),
                clip + " keys no head, and no leg unless it skates");
            // the forearm never jumps between two ticks: the drawn blade is a long lever on it
            double most = 0.0;
            double[] was = null;
            for (int k = 0; k <= length[0] * 4; k++) {
                float[][] pose = StylePoser.sample(clip, k * 0.25F);
                double[] at = SupaRig.arm(pose, true, -1.0, 12.0, 0.0);
                if (was != null) {
                    most = Math.max(most, Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1]) + (at[2] - was[2]) * (at[2] - was[2])));
                }
                was = at.clone();
            }
            Check.that(most < 0.62, clip + ": the hand swings, never jumps (" + most + " blocks in a quarter of a tick)");
        }
        Check.that(SupaArt.cut("supa_skate") == null && SupaArt.cut("supa_draw") == null && SupaArt.cut("supa_spin") != null, "only what cuts leaves a trail");
        // the strides that follow begin and end in one stance: played after one another they never hitch
        float[][] first = StylePoser.sample("supa_stride", 0.0F);
        float[][] last = StylePoser.sample("supa_stride", 36.0F);
        float[][] end = StylePoser.sample("supa_skate", 40.0F);
        boolean same = true;
        for (int p = 0; p < first.length; p++) {
            for (int c = 0; c < 6; c++) {
                same &= Math.abs(first[p][c] - last[p][c]) < 1.0E-3 && Math.abs(first[p][c] - end[p][c]) < 1.0E-3;
            }
        }
        Check.that(same, "Atomic Spurt's strides run on without a seam");
    }

    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String clip : SupaArt.CLIPS) {
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            boolean smooth = true;
            boolean seen = true;
            for (int i = 0; i <= 180; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                seen &= at[2] < -0.3;
                if (i > 0) {
                    smooth &= Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1]) + (at[2] - was[2]) * (at[2] - was[2])) < 0.26;
                }
                System.arraycopy(at, 0, was, 0, 3);
            }
            Check.that(seen, "hands: " + clip + " keeps the hand in front of the eyes");
            Check.that(smooth, "hands: " + clip + " never jumps the hand");
        }
    }

    static void rules() throws Exception {
        for (FruitMove move : SupaKit.MOVES) {
            Check.that(!Pattern.compile("(?i)\\byou(r)?\\b").matcher(move.description()).find(), move.name() + " is told of the body, not of a reader");
        }
        String moves = Files.readString(MOVES);
        Check.that(moves.contains("s.clawKept |= Math.max(s.clawNext, s.busyUntil) - now <= CLAW_EARLY;") && moves.contains("if (s.clawKept && now >= s.clawNext"),
            "an early press of the claws is kept for the next blow");
        Check.that(moves.contains("spiderBurst(player, s);") && moves.contains("s.stored++;"), "Spider stores blows and lets them go");
        Check.that(moves.contains("later(player, BRAND_WAIT,") && moves.contains("s.daisyOpens = now(player) + DAISY_BREATH;"), "the great cuts land twice");
        Check.that(moves.contains("s.cross.stop(player);") && moves.contains("s.dash.home |=") && moves.contains("skaterSpin(player, s);")
            && moves.contains("s.daisyAgain = true;") && moves.contains("s.breakUntil = now;"), "a second press answers: the saw, the thrust, the skater's whirl, the way back, the end of the whirl");
        Check.that(moves.contains("keep(s, now, slot);") && moves.contains("keep(s, now, USE);") && moves.contains("if (s.kept != -1 && !busy(s, now)) {"), "a press just before the body is free is kept");
        Check.that(moves.contains("blades(player, middle, reach, 6.0F + stored, 12 + stored, grounded(player));"), "the ground breaks only where there is some");
        Check.that(moves.contains("ConquerorAura.exploded(") && moves.contains("lightning(player, at"), "the Conqueror's lightning goes with every blow");
        String fx = Files.readString(CLIENT.resolve("SupaFx.java"));
        Check.that(fx.contains("SupaPace.at(m.at, m.wind, m.ticks)") && moves.contains("SupaPace.at(k, wind, ticks)"),
            "the body and the blades' path run on one curve");
        Check.that(fx.contains("Glow.take(this.matrix, xyz, argb)"), "the cuts go through the one sorted effect pass");
        String steel = Files.readString(CLIENT.resolve("SupaClient.java"));
        Check.that(steel.contains("SwordLayer.bendAbout(") && !steel.contains("Katana"), "the blades stand on the bent forearm and shin, in the fruit's own steel");
    }
}
