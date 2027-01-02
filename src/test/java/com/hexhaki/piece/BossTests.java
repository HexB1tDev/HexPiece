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

import com.hexhaki.piece.beast.BeastRig;
import com.hexhaki.piece.boss.BossGrounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.boss.BossPose;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
import com.hexhaki.piece.boss.ThemeRules;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.ui.BossIntroView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 5.6.2: the legendary bosses: their models and clips as the game plays them (boss/BossPose over their GeckoLib packs: every clip each
 * boss plays there, each strike landing where its body is at that moment), their numbers (boss/BossRules: at least 1700 health each,
 * past Minecraft's cap), their sounds (their own roars, silent until they come), their intro's timing (ui/BossIntroView) and the wiring.
 */
public final class BossTests {
    private BossTests() {
    }

    /** The legends' grounds: open sea for the Kraken, dry land clear of the town for Pyrrhax, in reach before they go. */
    static void grounds() throws Exception {
        java.util.Random r = new java.util.Random(12);
        int seas = 0;
        int lands = 0;
        int n = 160;
        for (int i = 0; i < n; i++) {
            long seed = 900L + i % 5;
            double px = (r.nextDouble() - 0.5) * 30_000;
            double pz = (r.nextDouble() - 0.5) * 30_000;
            double[] at = BossGrounds.sea(px, pz, seed, r::nextInt);
            if (at != null) {
                seas++;
                double d = Math.hypot(at[0] - px, at[1] - pz);
                Check.that(d >= BossGrounds.SEA_NEAR - 1 && d <= BossGrounds.SEA_FAR + 1, "a sail away, not on top of them: " + d);
                for (int k = 0; k < 24; k++) {
                    double a = Math.PI * k / 12;
                    double f = com.hexhaki.piece.world.IslandField.field(at[0] + Math.cos(a) * BossGrounds.SEA_RADIUS * 0.9,
                        at[1] + Math.sin(a) * BossGrounds.SEA_RADIUS * 0.9, seed);
                    Check.that(f < com.hexhaki.piece.world.IslandField.SEA + 0.3, "open sea all round it: " + f);
                }
            }
            at = BossGrounds.land(px, pz, seed, r::nextInt);
            if (at != null) {
                lands++;
                double[] is = com.hexhaki.piece.world.VillageGround.island(at[0], at[1], seed);
                Check.that(is != null && com.hexhaki.piece.world.IslandField.field(at[0], at[1], seed) > com.hexhaki.piece.world.IslandField.COAST, "on an island");
                int[] town = com.hexhaki.piece.world.VillageGround.chosen(is[0], is[1], seed);
                Check.that(town == null || Math.hypot(town[0] * 16 - at[0], town[1] * 16 - at[1]) >= BossGrounds.TOWN_CLEAR, "clear of its town");
                Check.that(Math.hypot(at[0] - px, at[1] - pz) <= BossGrounds.LAND_FAR, "within reach");
            }
        }
        Check.that(seas > n * 0.9, "there is nearly always a stretch of open sea: " + seas + " of " + n);
        Check.that(lands > n * 0.15, "and an island often enough: " + lands + " of " + n);
        BossGrounds.Ground g = new BossGrounds.Ground(BossGrounds.KRAKEN, 100, 200, BossGrounds.SEA_RADIUS, 12_000);
        Check.that(g.holds(100, 200) && g.holds(100 + BossGrounds.SEA_RADIUS - 1, 200) && !g.holds(100 + BossGrounds.SEA_RADIUS + 1, 200), "inside is inside");
        Check.that(BossGrounds.LAST == 20 * 60 * 20 && BossGrounds.WAIT_MOST < 20 * 20, "twenty minutes; it comes up within seconds of someone sailing in");
        rare();
        Check.that(BossGrounds.way(640, 0).equals("640 blocks east") && BossGrounds.way(-300, 300).equals("420 blocks south-west")
            && BossGrounds.way(0, -95).equals("100 blocks north"), "how far and which way");
        // the legends come up nowhere else
        String src = "src/main/java/com/hexhaki/piece/server/";
        String ground = Files.readString(Path.of(src + "BossGroundServer.java"));
        String boss = Files.readString(Path.of(src + "BossServer.java"));
        Check.that(!boss.contains("PlayerTickEvent") && ground.contains("BossServer.come(level, ground.kind(), in)") && ground.contains("now >= ground.until()")
            && ground.contains("!OPEN.isEmpty() || !BossServer.free(level, BossGrounds.KRAKEN, now) || !BossServer.free(level, BossGrounds.DRAGON, now)"),
            "only in their grounds, one legend at a time");
        Check.that(ground.contains("BossGrounds.resting(now, saved.last, dread)") && ground.contains("saved.m_77762_()"),
            "when they were last seen is kept with the world");
        Check.that(ground.contains("PlayerLoggedInEvent") && ground.contains("WorldMemory.of("), "whoever logs in has them on the map; none is left over from another world");
        // what the map gets is what it draws
        com.hexhaki.piece.network.S2CGrounds m = new com.hexhaki.piece.network.S2CGrounds(java.util.List.of(
            new com.hexhaki.piece.network.S2CGrounds.Mark(false, -1200, 340, 170, 9000), new com.hexhaki.piece.network.S2CGrounds.Mark(true, 55, -6, 80, 1)));
        com.hexhaki.piece.island.Chart.grounds(m.marks(), 1_000L);
        Check.that(com.hexhaki.piece.island.Chart.grounds(1_020L).size() == 2 && com.hexhaki.piece.island.Chart.grounds(1_051L).size() == 1
            && com.hexhaki.piece.island.Chart.grounds(1_000L + 9000 * 50L).isEmpty(), "each off the map when its time is up");
    }

    public static void main(String[] args) throws Exception {
        grounds();
        clips();
        strikes();
        rules();
        intro();
        wiring();
        rework();
        guard();
        Check.done("BossTests");
    }

    static final String[][] PLAYED = {
        {"kraken", "dive", "surface", "exposed_idle", "beak_lunge", "all_arm_slam", "ripple_slam", "ink_beam", "bubble_volley", "defeat"},
        {"kraken_tentacle", "emerge", "idle", "slam", "sweep", "hurt", "repelled"},
        {"red_dragon", "ground_idle", "look_around", "walk", "takeoff", "fly", "fly_fast", "glide", "land", "bite", "claw_slap_l",
            "claw_slap_r", "fireball", "fire_breath", "roar", "tail_sweep", "air_fireball", "air_fire_breath", "spawn", "charged_fireball",
            "charge_interrupted"}};

    /** Every clip each boss plays is in its pack; every bone it strikes from is in its geo. */
    static void clips() {
        for (String[] row : PLAYED) {
            Map<String, ShipClips.Clip> clips = ShipClips.get(row[0]);
            BossPose pose = new BossPose(row[0]);
            for (int i = 1; i < row.length; i++) {
                Check.that(clips.containsKey(row[i]) && pose.length(row[i]) > 0.0, row[0] + ": its clip " + row[i]);
            }
            double[][] p = pose.compute(row[1], 0.3, null, 0.0);
            for (double[] bone : p) {
                for (double v : bone) {
                    Check.that(Double.isFinite(v), row[0] + ": a finite pose");
                }
            }
        }
        for (String bone : com.hexhaki.piece.boss.Limb.TENTACLE) {
            Check.that(BeastRig.get("kraken_tentacle").index(bone) >= 0, "a tentacle strikes with its " + bone);
        }
        for (int arm = 1; arm <= 8; arm++) {
            for (String bone : com.hexhaki.piece.boss.Limb.arm(arm)) {
                Check.that(BeastRig.get("kraken").index(bone) >= 0, "the Kraken strikes with its " + bone);
            }
        }
        Check.that(BeastRig.get("kraken").index("ink_socket") >= 0 && BeastRig.get("kraken").index("beak") >= 0
            && BeastRig.get("red_dragon").index("jaw") >= 0 && BeastRig.get("red_dragon").index("fire_socket") >= 0
            && BeastRig.get("red_dragon").index("head") >= 0 && BeastRig.get("red_dragon").index("wing_l") >= 0, "the bones it strikes from");
        // the strikes' moments within their clips; the flame's spit as long as the jaws are open
        BossPose t = new BossPose("kraken_tentacle");
        BossPose k = new BossPose("kraken");
        BossPose d = new BossPose("red_dragon");
        Check.that(com.hexhaki.piece.npc.KrakenTentacle.IMPACT < t.length("slam"), "the slam lands within its clip");
        Check.that(com.hexhaki.piece.npc.Kraken.BEAK_AT < k.length("beak_lunge") && com.hexhaki.piece.npc.Kraken.ARMS_AT < k.length("all_arm_slam"),
            "the beak and the arms within theirs");
        Check.that(com.hexhaki.piece.boss.BossMotion.SWEEP_TO < t.length("sweep") && com.hexhaki.piece.boss.BossMotion.INK_TO < k.length("ink_beam")
            && com.hexhaki.piece.boss.BossMotion.VOLLEY[2] < k.length("bubble_volley")
            && com.hexhaki.piece.boss.BossMotion.RIPPLE_AT[7] < k.length("ripple_slam"), "its sweep, its jet, its volley and its ripple within theirs");
        // 6.6.0: its rising clips start under the sea with no blend from the pose before (its pack: "no interpolation")
        double[][] risen = copy(t.compute("emerge", 0.0, "idle", 1.0));
        double[][] fresh = copy(t.compute("emerge", 0.0, null, 0.0));
        double[][] surfaced = copy(k.compute("surface", 0.0, "dive", 2.7));
        double[][] surfacing = copy(k.compute("surface", 0.0, null, 0.0));
        for (int b = 0; b < risen.length; b++) {
            Check.near(risen[b][0], fresh[b][0], 1e-9, "a tentacle's emerge, unblended");
        }
        for (int b = 0; b < surfaced.length; b++) {
            Check.near(surfaced[b][0], surfacing[b][0], 1e-9, "the Kraken's surface, unblended");
        }
        Check.that(com.hexhaki.piece.npc.RedDragon.BITE_AT < d.length("bite") && com.hexhaki.piece.npc.RedDragon.BREATH_TO < d.length("fire_breath"),
            "the bite and the breath within theirs");
        Check.that(com.hexhaki.piece.npc.RedDragon.BREATH_FROM < com.hexhaki.piece.npc.RedDragon.BREATH_TO, "its jaws open, then the fire pours");
        Check.that(com.hexhaki.piece.boss.BossMotion.CLAW_AT < d.length("claw_slap_l") && com.hexhaki.piece.boss.BossMotion.CLAW_AT
            < d.length("claw_slap_r") && com.hexhaki.piece.boss.BossMotion.TAIL_AT + 0.25 < d.length("tail_sweep")
            && com.hexhaki.piece.boss.BossMotion.FIREBALL_AT < d.length("fireball") && com.hexhaki.piece.boss.BossMotion.AIR_FIREBALL_AT
            < d.length("air_fireball"), "its claws, its tail and its fireballs within theirs");
        Check.that(com.hexhaki.piece.npc.RedDragon.AIR_BREATH_FROM + com.hexhaki.piece.npc.RedDragon.AIR_BREATH / 20.0 < d.length("air_fire_breath"),
            "its flame from the air pours within its clip");
        Check.that(com.hexhaki.piece.boss.BossMotion.SPAWN_TOUCH < com.hexhaki.piece.boss.BossMotion.SPAWN_SETTLED
            && com.hexhaki.piece.boss.BossMotion.SPAWN_SETTLED < com.hexhaki.piece.boss.BossMotion.SPAWN_ROAR
            && com.hexhaki.piece.boss.BossMotion.SPAWN_ROAR < d.length("spawn"), "its entrance: it touches down, settles, then roars");
        // a fade from the clip before: at its start the old pose, at its end the new
        double[][] before = copy(d.compute("ground_idle", 1.0, null, 0.0));
        double[][] now = copy(d.compute("bite", 0.0, "ground_idle", 1.0));
        Check.near(now[d.rig().index("jaw")][0], before[d.rig().index("jaw")][0], 1e-6, "a clip fades in from the one before");
        // the stun cuts in within about a tick (the pack: "use a short blend of about one tick")
        double[][] cut = copy(d.compute("charge_interrupted", 0.07, "charged_fireball", 6.0));
        double[][] own = copy(d.compute("charge_interrupted", 0.07, null, 0.0));
        Check.near(cut[d.rig().index("head")][0], own[d.rig().index("head")][0], 1e-9, "the stun in within a tick");
    }

    /** A limb's bones' places across the sea (x0, z0, x1, z1, ...) in its model frame. */
    static double[] limb(String model, String clip, double seconds, String[] bones) {
        double[] out = new double[bones.length * 2];
        for (int i = 0; i < bones.length; i++) {
            double[] b = at(model, clip, seconds, bones[i]);
            out[i * 2] = b[0];
            out[i * 2 + 1] = b[2];
        }
        return out;
    }

    /**
     * 6.6.0: its ink comes down slowly out of the sky over its foe's spot: time to get out from under it (a player, and a ship under
     * sail), hurting only under it and only once its front is down to them, gone in the end.
     */
    static void ink() {
        double deck = 6.0;
        int toDeck = com.hexhaki.piece.boss.KrakenInk.GATHER + (int) Math.ceil((com.hexhaki.piece.boss.KrakenInk.HIGH - deck)
            / com.hexhaki.piece.boss.KrakenInk.FALL);
        Check.that(toDeck >= 100, "its front takes five seconds and more to reach a deck: " + toDeck + " ticks");
        Check.that(com.hexhaki.piece.boss.KrakenInk.HIGH >= 32.0, "it starts far above its foe");
        Check.that(com.hexhaki.piece.boss.KrakenInk.down() < com.hexhaki.piece.boss.KrakenInk.life()
            && com.hexhaki.piece.boss.KrakenInk.life() < 260, "it comes down, pours a while, and is gone");
        double r = com.hexhaki.piece.boss.KrakenInk.RADIUS;
        // a foe standing on a deck under it (their middle 0.9 over it): unhurt until its front reaches their head, hurt after; a step
        // outside it, never
        double head = com.hexhaki.piece.boss.KrakenInk.GATHER + (com.hexhaki.piece.boss.KrakenInk.HIGH - (deck + 1.8))
            / com.hexhaki.piece.boss.KrakenInk.FALL;
        boolean early = false;
        boolean later = false;
        boolean outside = false;
        for (int age = 0; age < com.hexhaki.piece.boss.KrakenInk.life(); age++) {
            boolean in = com.hexhaki.piece.boss.KrakenInk.hits(age, deck + 0.9, 0.5, 0.3);
            if (age < head - 1.0) {
                early |= in;
            } else if (age > toDeck + 2 && age < com.hexhaki.piece.boss.KrakenInk.down() + com.hexhaki.piece.boss.KrakenInk.POUR) {
                later |= !in;
            }
            outside |= com.hexhaki.piece.boss.KrakenInk.hits(age, deck + 0.9, r + 0.4 + 0.3, 0.3);
        }
        Check.that(!early, "nothing before its front reaches their head");
        Check.that(!later, "under it once it is down: hurt");
        Check.that(!outside, "a step outside it: never");
        Check.that(!com.hexhaki.piece.boss.KrakenInk.alive(com.hexhaki.piece.boss.KrakenInk.life()), "gone at the end");
        Check.that(com.hexhaki.piece.boss.KrakenInk.cloud(0) < 0.05 && com.hexhaki.piece.boss.KrakenInk.cloud(com.hexhaki.piece.boss.KrakenInk.GATHER) > 0.95,
            "its cloud gathers as its jet arrives");
        Check.that(com.hexhaki.piece.boss.KrakenInk.JET < com.hexhaki.piece.boss.KrakenInk.GATHER
            && (com.hexhaki.piece.boss.BossMotion.INK_TO - com.hexhaki.piece.boss.BossMotion.INK_FROM) * 20.0 > com.hexhaki.piece.boss.KrakenInk.JET,
            "its jet reaches its cloud while its beak still expels it");
        double[] line = {0, 0, 10, 0, 10, 10};
        Check.near(com.hexhaki.piece.boss.Limb.across(line, 3, 5, 2), 2.0, 1e-9, "across from a limb's first stretch");
        Check.near(com.hexhaki.piece.boss.Limb.across(line, 3, 13, 5), 3.0, 1e-9, "across from its last");
        Check.near(com.hexhaki.piece.boss.Limb.across(line, 3, -3, -4), 5.0, 1e-9, "beyond its root");
    }

    static double[][] copy(double[][] a) {
        double[][] out = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i].clone();
        }
        return out;
    }

    /** Where each strike lands, in its model frame (blocks): the slam far out and down at the sea, the beak before the Kraken, the bite at the jaws. */
    static void strikes() {
        // 6.6.0: the v3 tentacle's slam: its tip crosses the water at IMPACT far out before it, its limb lying on the sea from about
        // ten blocks out to its tip; a foe risen for (RISE_NEAR to RISE_FAR) lies under it
        double[] tip = at("kraken_tentacle", "slam", com.hexhaki.piece.npc.KrakenTentacle.IMPACT, "tip");
        double[] up = at("kraken_tentacle", "idle", 0.5, "tip");
        Check.that(tip[1] < up[1] - 12.0, "the slam brings its tip down from on high: " + tip[1] + " from " + up[1]);
        Check.that(Math.abs(tip[1]) < 1.0, "the tip crosses the water at the slam's moment: " + tip[1]);
        Check.that(-tip[2] > 22.0 && -tip[2] < 30.0 && Math.abs(tip[0]) < 3.0, "it lands far out before it: " + tip[2]);
        double[] slam = limb("kraken_tentacle", "slam", com.hexhaki.piece.npc.KrakenTentacle.IMPACT, com.hexhaki.piece.boss.Limb.TENTACLE);
        for (double d = BossRules.RISE_NEAR; d <= BossRules.RISE_FAR; d += 0.5) {
            Check.that(com.hexhaki.piece.boss.Limb.across(slam, slam.length / 2, 0.0, -d) < BossRules.LIMB,
                "its slam comes down on a foe " + d + " blocks before it");
        }
        Check.that(BossRules.TENTACLE_SIGHT >= BossRules.RISE_FAR + 6.0 && BossRules.SWEEP_REACH > 26.0, "it reaches those it rises for");
        // its sweep: low across the sea from its right to its left, at deck height, leaving no gap (four looks a tick, as it strikes)
        double[] from = at("kraken_tentacle", "sweep", com.hexhaki.piece.boss.BossMotion.SWEEP_FROM, "tip");
        double[] to = at("kraken_tentacle", "sweep", com.hexhaki.piece.boss.BossMotion.SWEEP_TO, "tip");
        Check.that(from[0] > 15.0 && to[0] < -15.0, "the sweep swings across before it: " + from[0] + " to " + to[0]);
        java.util.List<double[]> looks = new java.util.ArrayList<>();
        for (double s = com.hexhaki.piece.boss.BossMotion.SWEEP_FROM; s <= com.hexhaki.piece.boss.BossMotion.SWEEP_TO + 1e-9; s += 0.05 / 4.0) {
            double[] tipNow = at("kraken_tentacle", "sweep", s, "tip");
            Check.that(tipNow[1] > -1.0 && tipNow[1] < BossRules.LIMB_HIGH - 3.0, "the sweep keeps low over the sea: " + tipNow[1]);
            looks.add(limb("kraken_tentacle", "sweep", s, com.hexhaki.piece.boss.Limb.TENTACLE));
        }
        for (double a = -55.0; a <= 55.0; a += 5.0) {
            for (double d = 6.0; d <= 24.0; d += 2.0) {
                double x = Math.sin(Math.toRadians(a)) * d;
                double z = -Math.cos(Math.toRadians(a)) * d;
                double best = Double.MAX_VALUE;
                for (double[] l : looks) {
                    best = Math.min(best, com.hexhaki.piece.boss.Limb.across(l, l.length / 2, x, z));
                }
                Check.that(best < BossRules.LIMB, "the sweep passes over " + d + " blocks out at " + a + " degrees");
            }
        }
        // the Kraken's own arms: all eight meet the sea at ARMS_AT, far out; the ripple slam's each at its own moment
        for (int arm = 1; arm <= 8; arm++) {
            double[] t8 = at("kraken", "all_arm_slam", com.hexhaki.piece.npc.Kraken.ARMS_AT, String.format("tip_%02d", arm));
            Check.that(Math.abs(t8[1]) < 1.5 && Math.hypot(t8[0], t8[2]) > 24.0, "arm " + arm + " meets the sea far out: " + t8[1]);
        }
        java.util.Set<Integer> order = new java.util.HashSet<>();
        for (int k = 0; k < 8; k++) {
            int arm = com.hexhaki.piece.boss.BossMotion.RIPPLE_ORDER[k];
            order.add(arm);
            double[] r = at("kraken", "ripple_slam", com.hexhaki.piece.boss.BossMotion.RIPPLE_AT[k], String.format("tip_%02d", arm));
            Check.that(Math.abs(r[1]) < 1.5 && Math.hypot(r[0], r[2]) > 24.0, "its ripple: arm " + arm + " meets the sea at its moment: " + r[1]);
            Check.that(k == 0 || com.hexhaki.piece.boss.BossMotion.RIPPLE_AT[k] > com.hexhaki.piece.boss.BossMotion.RIPPLE_AT[k - 1], "one after another");
        }
        Check.that(order.size() == 8, "the ripple strikes with all eight arms");
        Check.that(BossRules.ARMS_RADIUS > 30.0, "its arms' reach, as far as they land");
        double[] beak = at("kraken", "beak_lunge", com.hexhaki.piece.npc.Kraken.BEAK_AT, "beak");
        double[] beakRest = at("kraken", "exposed_idle", 0.5, "beak");
        Check.that(beak[2] < beakRest[2] - 3.0, "the beak lunges forward: " + beak[2] + " from " + beakRest[2]);
        double[] mouth = at("kraken", "ink_beam", 1.5, "ink_socket");
        double[] beakNow = at("kraken", "ink_beam", 1.5, "beak");
        Check.that(mouth[2] < beakNow[2], "its ink leaves its socket, before its beak");
        ink();
        double[] socket = at("red_dragon", "fire_breath", 2.0, "fire_socket");
        double[] head = at("red_dragon", "fire_breath", 2.0, "head");
        Check.that(socket[2] < head[2], "its flame pours forward from its head");
        lunge();
        charge();
    }

    /**
     * Pyrrhax's blows where its clips put them: its jaws close low before it and never in the ground, its feet planted through its bite;
     * each claw sweeps in across the front of its chest from its own side, down to a man's height; its tail sweeps across behind it,
     * far out.
     */
    static void lunge() {
        double rt = com.hexhaki.piece.npc.RedDragon.BITE_AT;
        double[] jaw = at("red_dragon", "bite", rt, "jaw");
        Check.that(jaw[1] < 5.0 && jaw[1] > 1.5 && jaw[2] < -8.0, "its jaws close low before it: " + jaw[1] + ", " + jaw[2]);
        Check.that(at("red_dragon", "bite", 0.5, "jaw")[1] > jaw[1] + 2.5, "it rears back first (its clip's own wind-up)");
        BossPose bp = new BossPose("red_dragon");
        BeastRig br = bp.rig();
        for (double t = 0.0; t <= bp.length("bite"); t += 0.02) {
            double[][] mats = new double[br.size()][12];
            br.solve(bp.compute("bite", t, null, 0.0), mats);
            for (String bone : new String[] {"jaw", "head"}) {
                int i = br.index(bone);
                for (int k = 0; k < 8; k++) {
                    double[] m = new double[3];
                    BeastRig.apply(mats[i], (k & 1) == 0 ? br.lo[i][0] : br.hi[i][0], (k & 2) == 0 ? br.lo[i][1] : br.hi[i][1],
                        (k & 4) == 0 ? br.lo[i][2] : br.hi[i][2], m);
                    Check.that(m[1] > 0.0, "its " + bone + " never goes into the ground at " + t + ": " + m[1]);
                }
            }
        }
        // its claws: the left paw from its left, the right from its right, each in across the front of its chest and down
        double claw = com.hexhaki.piece.boss.BossMotion.CLAW_AT;
        for (String side : new String[] {"l", "r"}) {
            double[] from = at("red_dragon", "claw_slap_" + side, claw - 0.15, "foot_front_" + side);
            double[] to = at("red_dragon", "claw_slap_" + side, claw + 0.05, "foot_front_" + side);
            double[] stood = at("red_dragon", "ground_idle", 0.0, "foot_front_" + side);
            Check.that(Math.abs(to[0]) < Math.abs(from[0]) - 3.0 && Math.signum(from[0]) == Math.signum(stood[0]),
                "its " + side + " claw sweeps in from its own side: " + from[0] + " to " + to[0]);
            Check.that(to[2] < stood[2] - 2.0 && to[1] < 2.5 && from[1] > to[1] + 2.0, "and before its chest, down to a man's height: " + to[2]
                + ", " + to[1]);
            Check.that(Math.abs(to[2] - from[2]) < 2.0, "across, not forward");
        }
        // its tail: across behind it, its tip far out, at a man's height and more
        double[] a = at("red_dragon", "tail_sweep", com.hexhaki.piece.boss.BossMotion.TAIL_AT - 0.15, "tail_07");
        double[] b = at("red_dragon", "tail_sweep", com.hexhaki.piece.boss.BossMotion.TAIL_AT + 0.25, "tail_07");
        Check.that(Math.signum(a[0]) != Math.signum(b[0]) && Math.abs(a[0] - b[0]) > 20.0, "its tail sweeps across: " + a[0] + " to " + b[0]);
        Check.that(a[2] > 5.0 && b[2] > 5.0 && Math.hypot(a[0], a[2]) > com.hexhaki.piece.boss.BossRules.TAIL_REACH,
            "behind it, out past its reach");
        Check.that(a[1] > 1.0 && a[1] < 5.0 && b[1] > 1.0 && b[1] < 5.0, "low enough to strike a man");
    }

    /**
     * Its charged fireball: gathered for ten seconds from its jaws' opening (its clip's steady stretch looped seamlessly), thrown at its
     * clip's release; struck enough, its stun held five seconds; the fireball always in front of its jaws, its fire never touching its
     * face; its strongest blow.
     */
    static void charge() {
        BossPose d = new BossPose("red_dragon");
        BeastRig rig = d.rig();
        double open = com.hexhaki.piece.boss.BossMotion.CHARGE_OPEN;
        double release = com.hexhaki.piece.boss.BossMotion.real("red_dragon", "charged_fireball", com.hexhaki.piece.boss.BossMotion.CHARGE_RELEASE);
        double commit = com.hexhaki.piece.boss.BossMotion.real("red_dragon", "charged_fireball", com.hexhaki.piece.boss.BossMotion.CHARGE_COMMIT);
        Check.near(release - open, 10.0, 0.06, "it gathers ten seconds (the request)");
        Check.that(commit < release && commit > release - 1.0, "struck before it commits to the throw");
        Check.near(com.hexhaki.piece.boss.BossMotion.real("red_dragon", "charge_interrupted", com.hexhaki.piece.boss.BossMotion.STUN_TO)
            - com.hexhaki.piece.boss.BossMotion.STUN_FROM, 5.0, 0.06, "stunned five seconds (the request)");
        Check.near(d.length("charged_fireball"), 6.4 + com.hexhaki.piece.boss.BossMotion.extra("red_dragon", "charged_fireball"), 1e-9,
            "its clip as long as the pack's and its held rounds");
        // its held stretches as smooth as the pack's own clips move (no jump where a round begins or ends)
        for (String clip : new String[] {"charged_fireball", "charge_interrupted"}) {
            double worst = 0.0;
            double[][] last = null;
            for (double t = 0.0; t <= d.length(clip); t += 0.02) {
                double[][] p = copy(d.compute(clip, t, null, 0.0));
                if (last != null && t > 0.3) {
                    for (int i = 0; i < p.length; i++) {
                        for (int j = 0; j < 3; j++) {
                            worst = Math.max(worst, Math.abs(p[i][j] - last[i][j]));
                        }
                    }
                }
                last = p;
            }
            Check.that(Math.toDegrees(worst) < 10.0, clip + " moves smoothly: " + Math.toDegrees(worst) + " degrees in a frame at most");
        }
        // the fireball in front of its jaws all through, its fire clear of its head, jaw and neck (their boxes, sampled)
        double closest = Double.MAX_VALUE;
        for (double t = open + 0.05; t < release; t += 0.25) {
            double[][] mats = new double[rig.size()][12];
            rig.solve(d.compute("charged_fireball", t, null, 0.0), mats);
            double[] socket = middle(rig, mats, "fire_socket");
            double[] head = middle(rig, mats, "head");
            double r = BossRules.chargeRadius(t - open);
            double[] c = new double[3];
            BossRules.chargeCentre(socket, head, r, c);
            double[] way = {socket[0] - head[0], socket[1] - head[1], socket[2] - head[2]};
            double[] to = {c[0] - socket[0], c[1] - socket[1], c[2] - socket[2]};
            Check.that(way[0] * to[0] + way[1] * to[1] + way[2] * to[2] > 0.0, "the fireball before its jaws at " + t);
            for (String bone : new String[] {"head", "jaw", "neck_03"}) {
                int i = rig.index(bone);
                for (int k = 0; k < 27; k++) {
                    double[] m = new double[3];
                    BeastRig.apply(mats[i], lerp(rig.lo[i][0], rig.hi[i][0], k % 3 / 2.0), lerp(rig.lo[i][1], rig.hi[i][1], k / 3 % 3 / 2.0),
                        lerp(rig.lo[i][2], rig.hi[i][2], k / 9 / 2.0), m);
                    double gap = Math.sqrt((m[0] - c[0]) * (m[0] - c[0]) + (m[1] - c[1]) * (m[1] - c[1]) + (m[2] - c[2]) * (m[2] - c[2]))
                        - r * BossRules.CHARGE_FLAMES;
                    closest = Math.min(closest, gap);
                }
            }
        }
        Check.that(closest > 0.0, "its fire never touches its face: " + closest);
        // it grows from nothing to its full size, never shrinking
        double last = 0.0;
        for (double t = 0.0; t <= 10.0; t += 0.05) {
            double r = BossRules.chargeRadius(t);
            Check.that(r >= last - 1e-9, "the fireball grows");
            last = r;
        }
        Check.near(BossRules.chargeRadius(10.0), BossRules.CHARGE_BIG, 1e-9, "its full size at its throw");
        // its strongest blow; harder to break with more fighters, never past its most
        for (float blow : new float[] {BossRules.BITE_DAMAGE, BossRules.QUAKE_DAMAGE, BossRules.CLAW_DAMAGE, BossRules.TAIL_DAMAGE,
            BossRules.FIREBALL_DAMAGE, BossRules.FIREBALL_SPLASH, BossRules.BREATH_DAMAGE}) {
            Check.that(BossRules.CHARGE_DAMAGE > 2.0F * blow, "its strongest blow, past " + blow);
        }
        Check.that(BossRules.CHARGE_BLAST > BossRules.QUAKE_REACH * 0.8, "a massive blast");
        Check.that(BossRules.chargeHits(1) == BossRules.CHARGE_HITS && BossRules.chargeHits(2) > BossRules.chargeHits(1)
            && BossRules.chargeHits(40) == BossRules.CHARGE_HITS_MOST, "its hits to break it, by fighters");
    }

    static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    static double[] middle(BeastRig rig, double[][] mats, String bone) {
        int i = rig.index(bone);
        double[] c = rig.centre(i);
        double[] m = new double[3];
        BeastRig.apply(mats[i], c[0], c[1], c[2], m);
        return m;
    }

    static double[] at(String model, String clip, double seconds, String bone) {
        BossPose pose = new BossPose(model);
        BeastRig rig = pose.rig();
        double[][] mats = new double[rig.size()][12];
        rig.solve(pose.compute(clip, seconds, null, 0.0), mats);
        int i = rig.index(bone);
        double[] c = rig.centre(i);
        double[] m = new double[3];
        BeastRig.apply(mats[i], c[0], c[1], c[2], m);
        return m;
    }

    /** The numbers: health past what Minecraft holds (FightTests weighs the fights), toughness, the breath's cone, cannon fire on a tentacle, the chest. */
    static void rules() {
        Check.that(BossRules.TENTACLE_HEALTH * BossRules.TENTACLES + BossRules.KRAKEN_HEALTH >= 7_500 && BossRules.DRAGON_HEALTH >= 4000,
            "legends: far more health than anyone else of their sea");
        Check.that(BossRules.REAL_MOST <= 1024.0, "what Minecraft keeps, within its cap");
        Check.near(BossRules.scale(1700) * BossRules.REAL_MOST, 1700, 1e-9, "a tentacle's whole health fought through");
        Check.near(BossRules.scale(500), 1.0, 1e-9, "under the cap: no divisor");
        Check.that(BossRules.toughness(1) == 1.0 && BossRules.toughness(3) == 2.0 && BossRules.toughness(50) == 4.0, "toughness by hands");
        // 5.7.0: three balls fell a tentacle, two never; the body loses a share of its health to each, less, still felt
        for (double most : new double[] {BossRules.TENTACLE_HEALTH, BossRules.TENTACLE_HEALTH * BossRules.toughness(4)}) {
            float ball = BossRules.cannonDamage(most, true);
            Check.that(3 * ball >= most && 2 * ball < most, "three cannonballs fell a tentacle of " + most + ", two do not");
        }
        float body = BossRules.cannonDamage(BossRules.KRAKEN_HEALTH, false);
        Check.that(body < BossRules.cannonDamage(BossRules.KRAKEN_HEALTH, true) && body >= BossRules.KRAKEN_HEALTH / 40.0
            && body <= BossRules.KRAKEN_HEALTH / 10.0, "a ball on the Kraken's body: less than on a tentacle, still felt (" + body + ")");
        Check.that(BossRules.inCone(0, 10, 0, 15, 32) && !BossRules.inCone(10, 0, 0, 15, 32) && !BossRules.inCone(0, -10, 0, 15, 32)
            && !BossRules.inCone(0, 20, 0, 15, 32), "the breath's cone: ahead, near");
        // its chest: its riches, and always a blade, the captain's table's dishes and a legend's clothes, all of it in 27 slots
        java.util.Random random = new java.util.Random(100);
        java.util.Set<com.hexhaki.piece.sword.Katana> guarded = java.util.EnumSet.noneOf(com.hexhaki.piece.sword.Katana.class);
        int[] ranks = new int[5]; // how many of the blades drawn are of each rank
        int most = 0;
        for (int i = 0; i < 4000; i++) {
            java.util.List<String[]> beside = com.hexhaki.piece.fleet.CrateLoot.beast(true, random::nextInt);
            int n = beside.size();
            most = Math.max(most, n);
            Check.that(n >= 5 && beside.get(0)[0].startsWith("hexhaki:katana_") && beside.get(n - 1)[0].startsWith("hexhaki:sl_"), "a beast's chest: a blade first, a legend's clothes last");
            for (int k = 1; k < n - 1; k++) {
                String item = beside.get(k)[0];
                boolean snail = item.equals("hexhaki:golden_den_den_mushi");
                boolean ancient = item.startsWith("hexhaki:ancient_");
                boolean find = java.util.List.of("hexhaki:seastone_cuffs", "hexhaki:impact_dial", "hexhaki:vivre_card", "hexhaki:eternal_pose").contains(item);
                Check.that(!find || !beside.get(k + 1)[0].startsWith("hexhaki:jewel_"), "a small find lies after the jewels: " + item);
                boolean last = k == n - 4 || k == n - 5 && beside.get(n - 4)[0].equals("hexhaki:golden_den_den_mushi");
                boolean bullets = item.equals("hexhaki:bullet");
                Check.that(bullets == beside.get(k - 1)[0].startsWith("hexhaki:gun_"), "a gun's bullets lie beside it, and nobody else's do: " + item);
                boolean gun = bullets || item.startsWith("hexhaki:gun_"); // (gun/GunLoot: a named one, seldom)
                Check.that((snail || ancient || find || gun || item.startsWith("hexhaki:jewel_")) == (k < n - 3) && (!snail || k == n - 4) && (!ancient || last) && !item.startsWith("hexhaki:katana_"),
                    "jewels between them, seldom an ancient cannon and a golden snail after, then two dishes: " + item);
            }
            for (com.hexhaki.piece.sword.Katana blade : com.hexhaki.piece.sword.Katana.values()) {
                if (com.hexhaki.piece.treasure.TreasureBlades.item(blade).equals(beside.get(0)[0])) {
                    guarded.add(blade);
                    int rank = com.hexhaki.piece.treasure.TreasureBlades.rank(blade);
                    ranks[rank]++;
                    Check.that(rank >= 2 && blade != com.hexhaki.piece.sword.Katana.NAPOLEON, "a beast guards a rare blade at the least, not " + blade);
                }
            }
        }
        Check.that(guarded.size() == com.hexhaki.piece.treasure.TreasureBlades.of(2).size() + com.hexhaki.piece.treasure.TreasureBlades.of(3).size()
            + com.hexhaki.piece.treasure.TreasureBlades.of(4).size(), "every rare, legendary and mythical blade is guarded by a beast at times (" + guarded + ")");
        double drawn = ranks[2] + ranks[3] + ranks[4];
        Check.near(ranks[4] / drawn, com.hexhaki.piece.treasure.TreasureBlades.BEAST[4] / 1000.0, 0.008, "a mythical blade is the rarest thing a beast guards");
        Check.near(ranks[3] / drawn, com.hexhaki.piece.treasure.TreasureBlades.BEAST[3] / 1000.0, 0.02, "a legendary one is seldomer than a rare one");
        Check.that(BossRules.CHEST.size() + most + 2 <= 27, "the chest's riches, its blade, jewels, dishes, clothes, scroll and root fit it (" + most + ")");
        Check.that(BossRules.SLAM_HULL * 20 < 1.0 && BossRules.ARMS_HULL * 10 < 1.0, "a ship takes many slaps to sink");
        Check.that(!BossRules.DRAGON.equals(BossRules.KRAKEN) && BossRules.LEGENDARY.equals("LEGENDARY"), "their names");
    }

    /** The intro: the bars slide in, the words after, both out before it ends; nothing outside it. */
    static void intro() {
        double len = BossRules.INTRO / 20.0;
        Check.that(BossIntroView.bars(-0.1, len) == 0.0 && BossIntroView.bars(len + 0.1, len) == 0.0, "nothing outside it");
        Check.that(BossIntroView.bars(BossIntroView.SLIDE, len) == 1.0 && BossIntroView.bars(len / 2, len) == 1.0, "the bars in");
        Check.that(BossIntroView.words(0.1, len) == 0.0 && BossIntroView.words(len / 2, len) == 1.0 && BossIntroView.words(len - 0.2, len) == 0.0,
            "the words after the bars, gone before them");
        double last = 0.0;
        for (double a = 0.0; a <= BossIntroView.SLIDE; a += 0.01) {
            double b = BossIntroView.bars(a, len);
            Check.that(b >= last - 1e-9, "the bars slide in smoothly");
            last = b;
        }
    }

    static void wiring() throws Exception {
        String src = "src/main/java/com/hexhaki/piece/";
        Check.that(Files.readString(Path.of(src + "server/ProgressServer.java")).contains("\"boss:\" + boss.bossId()"), "a boss beaten counts");
        Check.that(com.hexhaki.piece.quest.QuestBook.get("lt_kraken") != null && com.hexhaki.piece.quest.QuestBook.get("lt_dragon") != null,
            "their one-time quests");
        String cmd = Files.readString(Path.of(src + "server/PieceCommands.java"));
        Check.that(cmd.contains("Commands.m_82127_(\"kraken\")") && cmd.contains("Commands.m_82127_(\"dragon\")"), "/hp kraken, /hp dragon");
        String entities = Files.readString(Path.of(src + "PieceEntities.java"));
        Check.that(entities.contains("KRAKEN.get(), com.hexhaki.piece.npc.Kraken.attributes()") && entities.contains("RED_DRAGON.get()")
            && entities.contains("KRAKEN_TENTACLE.get()"), "registered, with their attributes");
        // 6.6.2: a Logia body never lets a boss's blow pass through: the original's Logia dodge asks server/Powers.hakiInfused, which
        // counts every boss, its body parts and its shots as coated in Haki
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("{\"com/hexhaki/fruit/FruitServer\", \"attacked\", \"com/hexhaki/fruit/FruitServer\", \"hakiInfused\",\n"
            + "            \"(Lnet/minecraft/world/damagesource/DamageSource;)Z\", POWERS, \"hakiInfused\", 1}"), "the Logia dodge asks Powers.hakiInfused");
        String powers = Files.readString(Path.of(src + "server/Powers.java"));
        Check.that(powers.contains("return boss(source.m_7639_()) || boss(source.m_7640_()) || FruitServer.hakiInfused(source);"),
            "a boss's blow (its own or its shot's) is coated, and a player's as the original decides");
        Check.that(powers.contains("BossGuard.immovable(who)") && powers.contains("npc.ChargedFireball") && powers.contains("npc.KrakenBubble")
            && powers.contains("npc.Warlord"), "every boss: the Kraken, its tentacles, Pyrrhax, the Sea Kings, their shots, the warlords");
        Check.that(com.hexhaki.piece.boss.BossGuard.immovable(null) == false, "nothing is no boss");
        String net = Files.readString(Path.of(src + "network/PieceNetwork.java"));
        Check.that(net.contains("registerMessage(69, S2CBossIntro.class") && net.contains("registerMessage(70, S2CBossShake.class"), "their packets");
        String build = Files.readString(Path.of("build.py"));
        Check.that(!build.contains("\"red_dragon_flame\": [") && Files.readString(Path.of(src + "client/dragon/UoFx.java")).contains(
            "WyrmArt.breath(SINK, BOSS_AIM"), "Pyrrhax breathes the dragon fruit's own fire (the pack's flame a placeholder, left out)");
        Check.that(build.contains("(BOSSES_REWORK, \"HexPiece-Kraken-v3.zip\")") && build.contains("(BOSSES_REWORK, \"Pyrax-HexPiece-v5.zip\")")
            && !build.contains("HexPiece_-_Kraken_-_GeckoLib_Rotation_Fix.zip")
            && build.contains("EXPECTED_BOSSES_REWORK_SHA256") && !build.contains("\"HexPiece_-_Pyrrhax_Rework.zip\"")
            && !build.contains("HexPiece_-_Red_Dragon_-_GeckoLib_Rotation_Fix.zip") && build.contains("boss_assets()"),
            "the boss packs packed: Pyrrhax and the Kraken from the Bosses Rework");
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String[] e : BossSounds.EVENTS) {
            Check.that(sounds.contains("\"" + e[0] + "\""), "its sound listed: " + e[0]);
        }
        // the roars are the mod's own recorded files, levelled, never made up; the themes loop while their boss lives
        // (client/boss/BossTheme), streamed, or whole for a sound engine with no stream to spare
        for (String[] roar : new String[][] {{"piece.kraken.roar", "boss/kraken_roar"}, {"piece.dragon.roar", "boss/pyrrhax_roar_1"},
            {"piece.dragon.roar", "boss/pyrrhax_roar_2"}}) {
            Check.that(sounds.contains("\"" + roar[0] + "\"") && sounds.contains("\"hexhaki:piece/" + roar[1] + "\""), "its roar: " + roar[1]);
            Check.that(Files.size(Path.of("src/main/resources/assets/hexhaki/sounds/piece/" + roar[1] + ".ogg")) > 10_000, "its file: " + roar[1]);
        }
        for (String theme : new String[] {"pyrrhax", "kraken"}) {
            Check.that(sounds.matches("(?s).*\"piece\\.boss\\.theme_" + theme + "\": \\{.*?\"name\": \"hexhaki:piece/theme/" + theme
                + "\",\\s*\"stream\": true.*"), "its theme streamed: " + theme);
            int at = sounds.indexOf("\"piece.boss.theme_" + theme + BossSounds.WHOLE + "\": {");
            String entry = at < 0 ? "" : sounds.substring(at, sounds.indexOf("\n  }", at));
            Check.that(entry.contains("\"hexhaki:piece/theme/" + theme + "\"") && !entry.contains("stream"), "its theme whole: " + theme);
            Check.that(Files.size(Path.of("src/main/resources/assets/hexhaki/sounds/piece/theme/" + theme + ".ogg")) > 200_000, "its theme: " + theme);
        }
        Check.that(BossSounds.THEME_PYRRHAX.equals("piece.boss.theme_pyrrhax") && BossSounds.THEME_KRAKEN.equals("piece.boss.theme_kraken"),
            "the themes' events");
        String theme = Files.readString(Path.of(src + "client/boss/BossTheme.java"));
        Check.that(!theme.contains("SoundSource.MUSIC") && theme.contains("SoundSource.HOSTILE"), "never under the Music volume, which many keep silent");
        Check.that(theme.contains("this.f_119578_ = true") && theme.contains("Attenuation.NONE") && theme.contains("this.f_119582_ = true"),
            "each boss's theme looped, at the ear");
        Check.that(theme.contains("minecraft.m_91397_().m_120186_()"), "the game's own music held off under a theme");
        // it rises from silence, which the engine allows only a sound that says so; one the engine drops is asked for again
        Check.that(theme.contains("public boolean m_7784_() {\n        return true;"), "a theme may start silent (canStartSilent)");
        themes(src, theme);
        Check.that(theme.contains("!minecraft.m_91106_().m_120403_(playing)"), "a dropped theme asked for again");
        String pieceSounds = Files.readString(Path.of(src + "PieceSounds.java"));
        Check.that(pieceSounds.contains("com.hexhaki.piece.boss.BossSounds.EVENTS"), "their sounds registered");
    }

    /**
     * Pyrrhax's own motion: its look turns its neck and head toward its mark no further than its look_around turns them; its paw slam
     * is made of its own clips (its forepaws on the ground as they strike); its roar and its breath from the air open its jaws; its
     * entrance, flight, claws, tail, fireballs and charged fireball are wired.
     */
    static void rework() throws Exception {
        BossPose d = new BossPose("red_dragon");
        BeastRig rig = d.rig();
        for (String clip : com.hexhaki.piece.boss.BossMotion.PYRRHAX_CLIPS) {
            Check.that(d.has(clip) && d.length(clip) > 0.0, "Pyrrhax: its clip " + clip);
        }
        int head = rig.index("head");
        int mouth = rig.index("fire_socket");
        // its look: with its mark to one side, its snout turns toward it (above or below it, never further off), never past its
        // look_around's own turn
        double[] rest = snout(d, "ground_idle", 1.0, 0.0, 0.0, 0.0, 0.0);
        for (double[] mark : new double[][] {{-9.0, 4.0, -14.0}, {9.0, 4.0, -14.0}, {-15.0, 6.0, -3.0}, {0.0, 22.0, -14.0}, {0.0, -1.0, -12.0}}) {
            double[] looked = snout(d, "ground_idle", 1.0, mark[0], mark[1], mark[2], 1.0);
            double[] want = {mark[0] - looked[0], mark[1] - looked[1], mark[2] - looked[2]};
            double[] was = {mark[0] - rest[0], mark[1] - rest[1], mark[2] - rest[2]};
            boolean aside = Math.abs(mark[0]) > 1.0;
            Check.that(angle(looked, 3, want) < angle(rest, 3, was) - (aside ? 0.05 : -0.02), "it looks toward its mark "
                + java.util.Arrays.toString(mark));
            // and no bone turned further than the look clips turn it (one across and one up or down at most)
            BossPose.Look look = d.looks();
            d.life.markX = mark[0];
            d.life.markY = mark[1];
            d.life.markZ = mark[2];
            d.life.look = 1.0;
            double[][] p = copy(d.compute("ground_idle", 1.0, null, 0.0));
            d.life.look = 0.0;
            double[][] q = d.compute("ground_idle", 1.0, null, 0.0);
            for (int i = 0; i < rig.size(); i++) {
                for (int j = 0; j < 3; j++) {
                    double most = Math.max(Math.abs(look.turn()[0][i][j]), Math.abs(look.turn()[1][i][j]))
                        + Math.max(Math.abs(look.turn()[2][i][j]), Math.abs(look.turn()[3][i][j]));
                    Check.that(Math.abs(p[i][j] - q[i][j]) <= most + 1e-9, rig.names[i] + " turned within its look clips");
                }
            }
        }
        d.life.look = 0.0;
        // its paw slam: its forepaws come down to the ground as they strike, from a spring off it
        double[] paw = at("red_dragon", "paw_slam", com.hexhaki.piece.boss.BossMotion.SLAM_HIT, "foot_front_l");
        double[] stood = at("red_dragon", "ground_idle", 1.0, "foot_front_l");
        Check.near(paw[1], stood[1], 0.35, "its forepaws on the ground as they strike");
        double raised = 0.0;
        for (double t = com.hexhaki.piece.boss.BossMotion.SLAM_SPRING - 0.2; t < com.hexhaki.piece.boss.BossMotion.SLAM_HIT; t += 0.02) {
            raised = Math.max(raised, at("red_dragon", "paw_slam", t, "foot_front_l")[1]);
        }
        Check.that(raised > stood[1] + 0.2 && BossRules.SLAM_HOP >= 2.0, "its forepaws up before they come down (its spring "
            + BossRules.SLAM_HOP + " blocks high besides): " + raised);
        Check.near(d.length("paw_slam"), com.hexhaki.piece.boss.BossMotion.SLAM_SPRING + com.hexhaki.piece.boss.BossMotion.LANDED
            - com.hexhaki.piece.boss.BossMotion.SLAM_FALL, 1e-9, "its slam's length");
        // its roar, its entrance's roar and its breath from the air: its jaws wide while it roars or its flame pours
        int jaw = rig.index("jaw");
        double shut = d.compute("ground_idle", 1.0, null, 0.0)[jaw][0];
        Check.that(Math.abs(d.compute("roar", 1.5, null, 0.0)[jaw][0] - shut) > Math.toRadians(25.0), "its jaws wide as it roars");
        Check.that(Math.abs(d.compute("spawn", com.hexhaki.piece.boss.BossMotion.SPAWN_ROAR + 0.8, null, 0.0)[jaw][0] - shut)
            > Math.toRadians(25.0), "its jaws wide as it roars on landing");
        for (double t = com.hexhaki.piece.npc.RedDragon.AIR_BREATH_FROM + 0.2; t < com.hexhaki.piece.npc.RedDragon.AIR_BREATH_FROM
            + com.hexhaki.piece.npc.RedDragon.AIR_BREATH / 20.0; t += 0.1) {
            Check.that(Math.abs(d.compute("air_fire_breath", t, null, 0.0)[jaw][0] - shut) > Math.toRadians(15.0),
                "its jaws open as its flame pours from the air at " + t);
        }
        Check.that(head >= 0 && mouth >= 0, "its head and mouth");
        // wired: its entrance however it comes, its fireballs drawn, its flight
        String src = "src/main/java/com/hexhaki/piece/";
        String server = Files.readString(Path.of(src + "server/BossServer.java"));
        Check.that(server.contains("dragon.enter();") && server.contains("clearBehind(level, x + 0.5, y, z + 0.5, a)"),
            "it comes in from the sky, found or called, over clear ground");
        String fx = Files.readString(Path.of(src + "client/dragon/UoFx.java"));
        Check.that(fx.contains("case S2CUoFx.PYRE -> UoFire.fireball("), "its fireballs drawn");
        String dragon = Files.readString(Path.of(src + "npc/RedDragon.java"));
        for (String step : new String[] {"this.play(\"spawn\")", "this.play(\"takeoff\")", "this.play(\"fly\")", "this.play(\"fly_fast\")",
            "this.play(\"air_fireball\")", "this.play(\"air_fire_breath\")", "this.play(\"fireball\")", "this.play(\"tail_sweep\")",
            "this.play(useLeft ? \"claw_slap_l\" : \"claw_slap_r\")", "this.play(\"charged_fireball\")", "this.play(\"charge_interrupted\")",
            "this.playFrom(\"land\"", "this.play(\"look_around\")", "this.shoot(level", "this.quake(level)", "this.roarShow()",
            "this.clawLands(level, clip)", "this.tailLands(level)", "this.throwFireball(level", "this.chargeBroken(level)"}) {
            Check.that(dragon.contains(step), "Pyrrhax: " + step);
        }
        for (String gone : new String[] {"\"hover\"", "\"hover_breath\"", "\"fast_flight\"", "\"dive\"", "\"landing\"", "look_left"}) {
            Check.that(!dragon.contains(gone), "its old pack's clip gone: " + gone);
        }
        // its charged fireball: a body every blow finds, counted by it (a cannonball twice), drawn as the Mera fruit's Sun
        Check.that(dragon.contains("direct instanceof com.hexhaki.piece.fleet.FleetShot") && dragon.contains("BossRules.CHARGE_CANNON_HITS")
            && dragon.contains("MeraMoves.SUN") && dragon.contains("MeraMoves.NOVA"), "its fireball struck by cannon fire, thrown as fire");
        String ball = Files.readString(Path.of(src + "npc/ChargedFireball.java"));
        Check.that(ball.contains("extends PathfinderMob") && ball.contains("return this.dragon.fireballStruck(this, source);"),
            "a living body, its blows its dragon's to count");
        String entities = Files.readString(Path.of(src + "PieceEntities.java"));
        Check.that(entities.contains("CHARGED_FIREBALL.get(), com.hexhaki.piece.npc.ChargedFireball.attributes()"), "registered");
        Check.that(Files.readString(Path.of(src + "client/boss/BossRenderer.java")).contains("PieceEntities.CHARGED_FIREBALL.get(), Unseen::new")
            && Files.readString(Path.of(src + "client/mera/MeraFx.java")).contains("static void dragonSun("), "drawn from its dragon's pose");
        Check.that(com.hexhaki.piece.boss.BossRules.FIREBALL_SPEED <= 0.7 && com.hexhaki.piece.boss.BossRules.QUAKE_SHAKE >= 5.0,
            "its fireballs slow enough to dodge, its quake shaking hard");
    }

    /** Its snout's tip and way (x, y, z, then the way) in its frame, {@code clip} at {@code t}, its mark at (mx, my, mz), its look {@code look}. */
    static double[] snout(BossPose d, String clip, double t, double mx, double my, double mz, double look) {
        d.life.markX = mx;
        d.life.markY = my;
        d.life.markZ = mz;
        d.life.look = look;
        BeastRig rig = d.rig();
        double[][] mats = new double[rig.size()][12];
        rig.solve(d.compute(clip, t, null, 0.0), mats);
        int m = rig.index("fire_socket");
        int h = rig.index("head");
        double[] tip = new double[3];
        double[] back = new double[3];
        BeastRig.apply(mats[m], rig.pivot[m][0], rig.pivot[m][1], rig.pivot[m][2], tip);
        BeastRig.apply(mats[h], rig.pivot[h][0], rig.pivot[h][1], rig.pivot[h][2], back);
        d.life.look = 0.0;
        return new double[] {tip[0], tip[1], tip[2], tip[0] - back[0], tip[1] - back[1], tip[2] - back[2]};
    }

    /** The angle between the way held at {@code a[from..from+2]} and {@code b} (radians). */
    static double angle(double[] a, int from, double[] b) {
        double la = Math.sqrt(a[from] * a[from] + a[from + 1] * a[from + 1] + a[from + 2] * a[from + 2]);
        double lb = Math.sqrt(b[0] * b[0] + b[1] * b[1] + b[2] * b[2]);
        return Math.acos(Math.max(-1.0, Math.min(1.0, (a[from] * b[0] + a[from + 1] * b[1] + a[from + 2] * b[2]) / (la * lb))));
    }

    // ------------------------------------------------------------------------------------------------------ the bosses' guard

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    /**
     * 6.1.2: no move moves, holds, freezes, grabs, slows to a standstill or stuns a boss (boss/BossGuard); every move still hurts it.
     * Checked four ways: who may move a boss (its own code, decided from the stack); the bodies' own overrides of every method a body
     * is moved through; the effects a boss refuses (every effect any code gives a body is sorted); and every source file that holds,
     * locks, freezes, grabs, carries or stuns a body asks the guard, through a guarded hold, or is listed here with why it needs not.
     */
    static void guard() throws Exception {
        guardStacks();
        guardOverrides();
        guardEffects();
        guardHolds();
        guardCallSites();
    }

    /**
     * Who hears a theme: everyone of the boss's level within a wide reach, in any game mode, told by the server, never by what their own
     * client has loaded; softer with distance; one boss's at a time.
     */
    static void themes(String src, String theme) throws Exception {
        Check.that(ThemeRules.REACH >= 300.0 && ThemeRules.FULL > 128.0, "a theme carries far past where its boss is seen");
        Check.that(ThemeRules.of("dragon") == ThemeRules.PYRRHAX && ThemeRules.of("kraken") == ThemeRules.KRAKEN
            && ThemeRules.of("tentacle") == ThemeRules.NONE, "whose theme");
        Check.that(BossSounds.THEME_PYRRHAX.equals(ThemeRules.event(ThemeRules.PYRRHAX)) && BossSounds.THEME_KRAKEN.equals(ThemeRules.event(ThemeRules.KRAKEN))
            && ThemeRules.event(ThemeRules.NONE) == null && ThemeRules.event(9) == null, "each one's own event");
        float last = 1.0F;
        for (double d = 0.0; d <= ThemeRules.REACH; d += 4.0) {
            float now = ThemeRules.loud(d);
            Check.that(now <= last && now >= ThemeRules.EDGE - 1.0E-6 && (d > ThemeRules.FULL || now == 1.0F), "softer with distance, never lost: " + d);
            last = now;
        }
        Check.that(ThemeRules.loud(ThemeRules.REACH + 1.0) == 0.0F && ThemeRules.loud(Double.NaN) == 0.0F
            && ThemeRules.loud(Double.POSITIVE_INFINITY) == 0.0F, "nothing past its reach");
        Check.that(ThemeRules.told(ThemeRules.REACH + 50.0) && !ThemeRules.told(ThemeRules.REACH + 200.0), "told a little past it: it fades as they leave");
        Check.that(ThemeRules.takes(100.0, Double.POSITIVE_INFINITY) && ThemeRules.takes(50.0, 100.0) && !ThemeRules.takes(95.0, 100.0)
            && !ThemeRules.takes(500.0, Double.POSITIVE_INFINITY) && ThemeRules.takes(300.0, 390.0), "the nearest boss's, by a clear way");
        Check.that(ThemeRules.STALE > ThemeRules.EVERY * 5, "a server far behind its clock never cuts a theme short");
        String server = Files.readString(Path.of(src + "server/BossMusic.java"));
        Check.that(server.contains("for (ServerPlayer player : level.m_6907_())") && !server.contains("m_7500_") && !server.contains("m_5833_"),
            "every player of the level, creative and spectators too");
        Check.that(!theme.contains("BossWatch") && theme.contains("public static void accept(S2CBossTheme m)"), "the server's word, not what is loaded");
        Check.that(Files.readString(Path.of(src + "npc/LegendBoss.java")).contains("com.hexhaki.piece.server.BossMusic.here(this)"), "the boss signs in");
        Check.that(Files.readString(Path.of(src + "npc/RedDragon.java")).contains("foe == null && !this.company(level)"),
            "Pyrrhax does not leave a creative player as if no one were there");
    }

    static List<String[]> stack(String... pairs) {
        List<String[]> frames = new ArrayList<>();
        for (int i = 0; i < pairs.length; i += 2) {
            frames.add(new String[] {pairs[i], pairs[i + 1]});
        }
        return frames;
    }

    /** Who may move a boss: the nearest of the mod's frames decides; the guarded overrides and the guard itself pass. */
    static void guardStacks() throws Exception {
        String boss = "com.hexhaki.piece.npc.LegendBoss";
        String mc = "net.minecraft.world.entity.LivingEntity";
        Check.that(!BossGuard.refusedBy(stack(boss, "m_20256_", mc, "m_7023_", mc, "m_8107_", "com.hexhaki.piece.npc.Kraken", "m_8119_")),
            "a boss's own tick (the game's physics under it) moves it");
        Check.that(!BossGuard.refusedBy(stack(boss, "m_20256_", "com.hexhaki.piece.npc.RedDragon", "lambda$fly$3")),
            "its own lambdas move it");
        Check.that(!BossGuard.refusedBy(stack("com.hexhaki.piece.npc.SeaBeastPart", "m_6034_", "com.hexhaki.piece.npc.SeaBeast", "placeParts")),
            "a sea beast lays its own parts");
        Check.that(!BossGuard.refusedBy(stack("com.hexhaki.piece.npc.KrakenTentacle", "m_7678_", "com.hexhaki.piece.npc.Kraken$Rise", "run")),
            "the Kraken places its tentacles (its nested classes are its own)");
        Check.that(!BossGuard.refusedBy(stack(boss, "m_7678_", "com.hexhaki.piece.server.BossServer", "spawn")), "its server spawns it");
        Check.that(!BossGuard.refusedBy(stack(boss, "m_20256_", "com.hexhaki.piece.fleet.Decks", "slide")), "the deck physics keep it out of a hull");
        Check.that(!BossGuard.refusedBy(stack(boss, "m_7678_", "net.minecraft.world.entity.Entity", "m_6021_",
            "net.minecraft.server.commands.TeleportCommand", "m_139014_")), "the game's own (a command, loading) moves it");
        Check.that(BossGuard.refusedBy(stack(boss, "m_20256_", "net.minecraft.world.entity.Entity", "m_20334_",
            "com.hexhaki.piece.server.GuraMoves", "quake")), "a fruit's move never moves it, whatever method it goes through");
        Check.that(BossGuard.refusedBy(stack(boss, "m_7678_", "net.minecraft.world.entity.Entity", "m_6021_",
            "com.hexhaki.piece.server.MochiMoves$Stuck", "tick")), "a hold never teleports it");
        Check.that(BossGuard.refusedBy(stack(boss, "m_20256_", "com.hexhaki.patch.GiantGrab", "tick")), "the original's powers never move it");
        Check.that(BossGuard.refusedBy(stack(boss, "m_20256_", "com.hexhaki.piece.boss.BossGuard", "refused",
            "com.hexhaki.piece.npc.KrakenBubble", "m_8119_")), "the guard's own frames pass; a bubble is not its Kraken");
        Check.that(BossGuard.refusedBy(stack(boss, "m_20256_", "com.hexhaki.piece.fleet.FleetShot", "hit")), "a cannonball never throws it");
        Check.that(!BossGuard.refusedBy(stack(boss, "m_20256_", "com.hexhaki.piece.npc.RedDragon", "m_6469_",
            "com.hexhaki.piece.server.PikaMoves", "beam")), "its own hurt, reacting to a blow, moves it");
        Check.that(BossGuard.refusedBy(stack(boss, "m_21557_", "com.hexhaki.piece.server.Finishers", "start"))
            && BossGuard.refusedBy(stack(boss, "m_21557_", "com.hexhaki.piece.server.Borrowed", "mind", "com.hexhaki.piece.server.Finishers", "start")),
            "a finisher never stills its AI");
        Check.that(BossGuard.own("com.hexhaki.piece.boss.BossMotion") && !BossGuard.own("com.hexhaki.piece.boss.sub.Other")
            && !BossGuard.own("com.hexhaki.piece.npc.KrakenBubble") && BossGuard.own("com.hexhaki.piece.npc.Kraken$Arm")
            && !BossGuard.own("com.hexhaki.piece.npc.SeaFighter"), "the bosses' own code, exactly");
        for (String own : BossGuard.OWN) {
            Path file = Path.of(SRC + own.replace("com.hexhaki.piece.", "").replace('.', '/') + (own.endsWith(".") ? "" : ".java"));
            Check.that(Files.exists(file), "the guard names code that exists: " + own);
        }
    }

    /** Every method a body is moved through, overridden by each boss's body and guarded there; no boss class overrides one unguarded. */
    static void guardOverrides() throws Exception {
        Map<String, String> sig = new TreeMap<>(Map.of("m_20256_", "public void m_20256_(Vec3 motion)", "m_6034_",
            "public void m_6034_(double x, double y, double z)", "m_7678_", "public void m_7678_(double x, double y, double z, float yaw, float pitch)",
            "m_7998_", "public boolean m_7998_(Entity vehicle, boolean force)", "m_20242_", "public void m_20242_(boolean noGravity)",
            "m_21557_", "public void m_21557_(boolean noAi)"));
        Check.that(sig.keySet().equals(Set.copyOf(BossGuard.MOTION)), "every guarded method checked");
        for (String body : new String[] {"npc/LegendBoss.java", "npc/SeaBeast.java", "npc/SeaBeastPart.java"}) {
            String src = Files.readString(Path.of(SRC + body));
            boolean part = body.endsWith("Part.java");
            for (Map.Entry<String, String> m : sig.entrySet()) {
                if (part && m.getKey().equals("m_21557_")) {
                    continue; // a part has no AI
                }
                String b = method(src, m.getValue());
                Check.that(b != null && b.contains("BossGuard.refused(this)") && b.contains("super." + m.getKey() + "("),
                    body + ": " + m.getKey() + " guarded, else the game's own");
            }
            if (!part) {
                String knock = method(src, "public void m_147240_(double strength, double x, double z)");
                Check.that(knock != null && !knock.contains("super."), body + ": never knocked back");
                String effects = method(src, "public boolean m_7301_(MobEffectInstance effect)");
                Check.that(effects != null && effects.contains("BossGuard.stuns(effect.m_19544_())"), body + ": refuses what stuns");
            }
        }
        // the subclasses inherit them and never undo them
        try (var files = Files.walk(Path.of(SRC + "npc"))) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                String src = Files.readString(f);
                String name = f.getFileName().toString();
                if (!Set.of("LegendBoss.java", "SeaBeast.java", "SeaBeastPart.java").contains(name)
                    && (src.contains("extends LegendBoss") || src.contains("extends SeaBeast ") || src.contains("extends SeaBeast{"))) {
                    for (String m : BossGuard.MOTION) {
                        Check.that(!src.contains(" " + m + "("), f.getFileName() + " never overrides " + m + " past the guard");
                    }
                    Check.that(!src.contains(" m_147240_(") && !src.contains(" m_7301_("), f.getFileName() + " keeps the guard's knockback and effects");
                }
            }
        }
        // the bosses' bodies are the guard's: every class a boss is made of answers immovable
        String guard = Files.readString(Path.of(SRC + "boss/BossGuard.java"));
        for (String b : new String[] {"LegendBoss", "SeaBeast", "SeaBeastPart"}) {
            Check.that(Pattern.compile("body instanceof com\\.hexhaki\\.piece\\.npc\\." + b + "\\b").matcher(guard).find(), "immovable: every " + b);
        }
        Check.that(Files.readString(Path.of(SRC + "npc/Kraken.java")).contains("extends LegendBoss")
            && Files.readString(Path.of(SRC + "npc/KrakenTentacle.java")).contains("extends LegendBoss")
            && Files.readString(Path.of(SRC + "npc/RedDragon.java")).contains("extends LegendBoss"), "the Kraken, its tentacles and Pyrrhax are legends");
    }

    /** A method's body in a source, from its exact signature to its closing brace at the same indent (null: not there). */
    static String method(String src, String signature) {
        int at = src.indexOf("    " + signature + " {\n");
        if (at < 0) {
            return null;
        }
        int end = src.indexOf("\n    }\n", at);
        return end < 0 ? null : src.substring(at, end);
    }

    /** The effects a boss refuses (slows, blinds, stuns), and every effect any code gives a body sorted into stunning or not. */
    static void guardEffects() throws Exception {
        String guard = Files.readString(Path.of(SRC + "boss/BossGuard.java"));
        Set<String> stuns = Set.of("f_19597_", "f_19613_", "f_19610_", "f_19604_", "f_19591_", "f_19609_", "f_19603_");
        // speed, resistance, regeneration, poison, wither, glowing, hunger, night vision, strength, health boost, absorption, luck, haste, water breathing: a boost or plain damage
        Set<String> harmless = Set.of("f_19596_", "f_19606_", "f_19605_", "f_19614_", "f_19615_", "f_19619_", "f_19612_", "f_19611_",
            "f_19600_", "f_19616_", "f_19617_", "f_19621_", "f_19598_", "f_19608_");
        for (String s : stuns) {
            Check.that(guard.contains("MobEffects." + s), "a boss refuses " + s);
        }
        Check.that(guard.contains("PieceEffects.GLOOM") && guard.contains("PieceEffects.BROKEN_BONES") && guard.contains("PieceEffects.SEASTONE"), "a boss refuses the mod's slows");
        Pattern given = Pattern.compile("MobEffects\\.(f_\\d+_)");
        try (var files = Files.walk(Path.of(SRC))) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                Matcher m = given.matcher(Files.readString(f));
                while (m.find()) {
                    Check.that(stuns.contains(m.group(1)) || harmless.contains(m.group(1)),
                        f.getFileName() + ": the effect " + m.group(1) + " sorted (BossGuard.stuns refuses it, or it neither slows nor stuns)");
                }
            }
        }
        String effects = Files.readString(Path.of(SRC + "PieceEffects.java"));
        Matcher m = Pattern.compile("EFFECTS\\.register\\(\"(\\w+)\"").matcher(effects);
        while (m.find()) {
            Check.that(Set.of("transformed", "gloom", "broken_bones", "rage", "seastone", "darkness_held").contains(m.group(1)), "the mod's effect " + m.group(1) + " sorted");
        }
    }

    /** The holds every move goes through: each refuses a boss at its door. */
    static final String[][] HOLDS = {
        {"server/HieFreeze.java", "public static boolean freeze(", "frozen in ice"},
        {"server/HieFreeze.java", "public static boolean frost(", "chilled"},
        {"server/HakiFalls.java", "public static void knockDown(", "knocked down (the Conqueror's Haki, a slam)"},
        {"server/ConquerorRelease.java", "static void hold(ServerLevel level, LivingEntity body", "stunned by a release"},
        {"server/ConquerorRelease.java", "static boolean felled(", "taken by any Conqueror's Haki"},
        {"server/ConquerorGust.java", "static void push(", "blown back by the Haki's gust"},
        {"server/ConquerorClash.java", "private static Blast blow(", "sent flying by a clash, a throw or a clash's wind"},
        {"server/ConquerorClash.java", "static void hurl(", "hurled (Thunder Bagua)"},
        {"server/ConquerorClash.java", "static void wind(", "blasted out of a clash's bubble"},
        {"server/Knockdowns.java", "public static void knocked(LivingEntity body, Vec3 launch, int delay)", "rag-dolled off its feet"},
        {"server/Clashes.java", "static void stagger(", "staggered"},
        {"server/Clashes.java", "static void apply(", "pushed or launched by a clash's outcome"},
        {"server/Finishers.java", "static boolean eligible(", "held under a finisher"},
        {"server/GiantHold.java", "public static void grabbed(", "held in the Giant's fist"},
        {"server/NoroSlow.java", "public static boolean slow(", "slowed by the Noro beam"},
        {"server/PikaMoves.java", "public boolean tick(long now) {\n            if (!this.body.m_6084_() || this.body.m_9236_() != this.level ||",
            "launched (Dawn Pistol, the Giant's throw, Dawn Whip, the Light fruit, Gura)"},
        {"server/NikaPistol.java", "LIVE.add(new Pin(", "pinned by Dawn Pistol"},
        {"server/MochiMoves.java", "static void stick(", "stuck in mochi"},
        {"server/LucciMoves.java", "static boolean seize(", "seized by the leopard (Predatory Pounce, Apex Hunt, Apex Rokuogan)"},
        {"server/AlloMoves.java", "static boolean seize(", "seized in the allosaurus's jaws (Predator's Grasp, the Ancient Beast's Crushing Jaws)"},
        {"server/MochiMoves.java", "static void launch(", "juggled by the Lotus"},
        {"server/MochiMoves.java", "LIVE.add(new Yank(", "lassoed in"},
        {"server/PhoenixMoves.java", "static boolean carry(", "dragged by Blue Flames"},
        {"server/PhoenixMoves.java", "static boolean spin(", "spiralled up by the phoenix's tornado"},
        {"server/PhoenixMoves.java", "static boolean lock(", "locked into Majestic Kick"},
        {"server/PhoenixMoves.java", "static void place(LivingEntity body", "carried by a phoenix's hold"},
        {"server/ItoMoves.java", "static void parasite(", "puppeted by Parasite"},
        {"server/ItoMoves.java", "static void bind(", "wrapped in the thrown web"},
        {"server/WillGates.java", "void swallow()", "taken through a gate"},
        {"server/IronFist.java", "static void uppercut(", "flown up by Blue Hole"},
        {"server/RubberChaos.java", "static void throwBody(", "flung by the rubber"},
        {"server/HoroMoves.java", "static void despair(", "felled in despair"},
        {"client/fx/BlowFx.java", "public static void felt(", "drawn reeling from a blow"},
        {"client/gear/NikaBendClient.java", "public static boolean apply(", "drawn bent like rubber"},
    };

    static void guardHolds() throws Exception {
        for (String[] h : HOLDS) {
            String src = Files.readString(Path.of(SRC + h[0]));
            int at = src.indexOf(h[1]);
            Check.that(at >= 0, h[0] + ": its hold is where the test looks: " + h[1]);
            // the guard within the hold's first lines (its door), or for a hold named by its taking, just before it
            String door = src.substring(Math.max(0, at - 700), Math.min(src.length(), at + 1500));
            Check.that(door.contains("BossGuard.immovable"), "a boss is never " + h[2] + " (" + h[0] + ")");
        }
    }

    /**
     * Every source file that stops a body's path or aim, locks a player's keys, freezes it, makes it ride, takes away its gravity or AI,
     * or places it (a hold carries a body by placing it each tick) asks the guard, goes through a guarded hold, or is the bosses' own
     * code or one of the files below, each with why.
     */
    static final Map<String, String> UNHELD = Map.ofEntries(
        Map.entry("network/S2CLock.java", "the lock's own message"),
        Map.entry("town/QuestBoard.java", "the board of planks itself, turned the way it looks"),
        Map.entry("server/TownJob.java", "whoever stood where a house stands now is set on the street before it, a boss as well"),
        Map.entry("fleet/FleetShip.java", "a ship's crew, pets and those aboard (the deck physics: BossGuard.OWN)"),
        Map.entry("fleet/BoardingHook.java", "its own hook"),
        Map.entry("fleet/ShipShots.java", "an arrow or a trident in her planks, nobody's body"),
        Map.entry("server/Crashes.java", "a body already in the air of a throw whose door asked (ConquerorClash.blow)"),
        Map.entry("fleet/DeckHome.java", "those who live aboard the player's ship, in her beds"),
        Map.entry("server/SunServer.java", "townsfolk and partners on their own towels"),
        Map.entry("server/Bedtime.java", "a spouse sitting up in bed"),
        Map.entry("server/HoldupServer.java", "townsfolk, a player's own and a pirate of the sea at gunpoint (never a warlord: HoldupServer.begin)"),
        Map.entry("server/LandingServer.java", "its own landing party of Marines, over the gangway and in their column"),
        Map.entry("server/Fear.java", "a townsperson or a child, stopped by their own fright"),
        Map.entry("server/Shields.java", "a man of the town, stopped where he himself stands before somebody weaker"),
        Map.entry("npc/Wits.java", "a fighter of the sea, by its own judgement"),
        Map.entry("server/ChildBeds.java", "a player's children in their own beds"),
        Map.entry("npc/Heels.java", "a child or a partner told to follow, brought back to the side of the player they keep by"),
        Map.entry("server/Ashore.java", "a partner or a child walking with their player, each asking for itself (AshoreTests: nobody else does)"),
        Map.entry("server/CarryServer.java", "a partner in the player's own arms"),
        Map.entry("server/DialogueServer.java", "a partner, child, shipmate or friend who stands still to talk"),
        Map.entry("server/DanceServer.java", "the player's own partner, in a dance with them"),
        Map.entry("server/StareServer.java", "the player's own partner, face to face with them"),
        Map.entry("server/StarServer.java", "the player's own partner, beside them on a quilt"),
        Map.entry("fleet/CrateHook.java", "its own hook"),
        Map.entry("siege/IslandFlag.java", "its own flag, set on its pole"),
        Map.entry("fleet/FloatingCrate.java", "its own crate"),
        Map.entry("fleet/Whirlpool.java", "its own whirlpool"),
        Map.entry("npc/Kraken.java", "a boss (its tentacles)"),
        Map.entry("npc/SeaBeast.java", "a boss (its parts, its drops)"),
        Map.entry("server/BossServer.java", "spawns the bosses"),
        Map.entry("server/SeaBeastServer.java", "spawns the sea beasts"),
        Map.entry("server/BlockHomieServer.java", "the user's own homies"),
        Map.entry("server/BountyPosters.java", "its posters"),
        Map.entry("server/CivilianSpawner.java", "spawns villagers"),
        Map.entry("server/Towns.java", "a townsperson who strayed, home again"),
        Map.entry("server/Borrowed.java", "whatever borrows from a body asks first: every file that calls it is held to that here"),
        Map.entry("server/FamilyServer.java", "a child born"),
        Map.entry("server/ShipFamily.java", "those who live aboard the player's ship"),
        Map.entry("server/SeaShipsServer.java", "spawns a ship's crew"),
        Map.entry("server/SeaSpawner.java", "spawns sea fighters"),
        Map.entry("server/WildServer.java", "brings a wild animal"),
        Map.entry("server/SeaStorms.java", "its lightning bolt"),
        Map.entry("server/StormBolt.java", "its lightning bolts (bodies thrown down through HakiFalls.knockDown)"),
        Map.entry("server/ShipyardServer.java", "those aboard a ship refitted"),
        Map.entry("server/PieceCommands.java", "an operator's command"),
        Map.entry("server/RomanceActs.java", "a partner"),
        Map.entry("server/CosyServer.java", "a spouse in bed"),
        Map.entry("server/NoroMoves.java", "its own shots (bodies through NoroSlow.slow)"),
        Map.entry("server/HieMoves.java", "freezes through HieFreeze.freeze"),
        Map.entry("server/NikaAwakening.java", "whoever felled its user only loses its aim at a body nothing can harm"),
        Map.entry("server/Homefront.java", "a player's own family, by the player's side and on the way home: never a boss"),
        Map.entry("server/FamilyRoll.java", "one of a player's own family brought back where they were: never a boss"),
        Map.entry("server/Rage.java", "whoever aims at its user only loses that aim at a body nothing can harm"),
        Map.entry("treasure/BuriedChest.java", "its chest"));

    static void guardCallSites() throws Exception {
        Pattern[] holds = {
            Pattern.compile("(\\w+)\\.m_21573_\\(\\)\\.m_26573_\\(\\)"), // a mob's path stopped
            Pattern.compile("(\\w+)\\.m_6710_\\(null\\)"), // its aim dropped
            Pattern.compile("(\\w+)\\.m_21557_\\(true\\)"), // its AI stilled
            Pattern.compile("(\\w+)\\.m_20242_\\(true\\)"), // its gravity taken
            Pattern.compile("Borrowed\\.(?:weight|mind)\\(()"), // either, until it is given back
            Pattern.compile("(\\w+)\\.(?:m_6021_|m_6034_|m_7678_|m_146884_)\\("), // placed
            Pattern.compile("(\\w+)\\.m_7998_\\("), // made to ride
            Pattern.compile("new (?:com\\.hexhaki\\.piece\\.network\\.)?S2C(?:Lock|Hold)\\(()"), // a player's keys held
            Pattern.compile("HieFreeze\\.(?:freeze|frost)\\(()")}; // frozen
        Set<String> self = Set.of("this", "super", "player", "self", "user", "owner", "caster", "p", "shooter", "attacker", "source",
            "rider", "eater", "mount", "npc", "");
        Set<String> guarded = new java.util.TreeSet<>();
        try (var files = Files.walk(Path.of(SRC))) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                String rel = Path.of(SRC).relativize(f).toString().replace('\\', '/');
                if (rel.startsWith("client/")) {
                    continue; // a client draws what its server says (the two client holds are in HOLDS)
                }
                String src = Files.readString(f);
                List<String> found = new ArrayList<>();
                for (Pattern p : holds) {
                    Matcher m = p.matcher(src);
                    while (m.find()) {
                        if (!self.contains(m.group(1))) {
                            found.add(m.group());
                        }
                    }
                }
                if (found.isEmpty()) {
                    continue;
                }
                String cls = "com.hexhaki.piece." + rel.replace(".java", "").replace('/', '.');
                boolean asks = src.contains("BossGuard.immovable") || src.contains("BossGuard.refused") || src.contains("BossGuard::immovable");
                Check.that(asks || BossGuard.own(cls) || UNHELD.containsKey(rel),
                    rel + " holds a body (" + found.get(0) + ") and never asks the bosses' guard: guard its door or list it in UNHELD with why");
                if (asks) {
                    guarded.add(rel);
                }
            }
        }
        for (String rel : UNHELD.keySet()) {
            Check.that(Files.exists(Path.of(SRC + rel)), "UNHELD names a file that exists: " + rel);
        }
        // 6.2.3: fourteen since the yokai fruits went (their swallow, stun, gates, talons and grasp)
        Check.that(guarded.size() >= 13, "the holds that ask the guard: " + guarded);
    }

    /** A legend is a sight of many hours of play: none in a young world, never one hard on another, and sooner for who sails the Dread. */
    static void rare() {
        Check.that(BossGrounds.resting(0L, -1L, 0) && BossGrounds.resting(BossGrounds.YOUNG - 1L, -1L, 5) && !BossGrounds.resting(BossGrounds.YOUNG, -1L, 0),
            "none in a world's first five hours");
        long at = 2_000_000L;
        Check.that(BossGrounds.resting(at + BossGrounds.QUIET - 1L, at, 0) && !BossGrounds.resting(at + BossGrounds.QUIET, at, 0)
            && !BossGrounds.resting(at + BossGrounds.QUIET / 3L, at, 1), "none for three hours after one; one hour for the Dread");
        Check.that(!BossGrounds.resting(BossGrounds.YOUNG, at, 0), "a time ahead of the world's own is no rest");
        java.util.Random random = new java.util.Random(7);
        double[] hours = new double[3];
        int first = 0;
        for (int way = 0; way < 3; way++) {
            int dread = way == 2 ? 1 : 0;
            double beasts = way == 0 ? 1.0 : 1.6;
            int seen = 0;
            int worlds = 400;
            for (int w = 0; w < worlds; w++) {
                long last = -1L;
                for (long now = 0L; now < 100L * 72_000L; now += BossGrounds.LOOK_EVERY) {
                    if (!BossGrounds.resting(now, last, dread) && random.nextDouble() < BossGrounds.chance(beasts, dread)) {
                        first += last < 0L && now < 6L * 72_000L && way == 0 ? 1 : 0;
                        last = now;
                        seen++;
                    }
                }
            }
            hours[way] = 100.0 * worlds / seen;
        }
        Check.that(hours[0] > 11.0 && hours[0] < 16.0, "in the East Blue one legend in " + hours[0] + " hours");
        Check.that(hours[1] > 8.0 && hours[1] < hours[0], "in the farthest sea one in " + hours[1]);
        Check.that(hours[2] > 2.0 && hours[2] < 5.0, "sailing the Dread one in " + hours[2]);
        Check.that(first < 400 * 0.15, "few worlds see one in their first six hours: " + first + " of 400");
        System.out.printf(java.util.Locale.ROOT, "legends: one in %.1f h, %.1f h far out, %.1f h in the Dread%n", hours[0], hours[1], hours[2]);
    }
}
