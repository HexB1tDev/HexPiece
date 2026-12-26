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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.server.UshiKit;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.sixpowers.SixArt;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiArt;
import com.hexhaki.piece.ushi.UshiRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * The Ushi Ushi no Mi, Model: Giraffe: the spec's numbers, its kit and its names, the hybrid's model and the moments of its
 * clips (read from the jar just built, as the game reads them), the human's player clips and first-person hands, the M1 chain, the
 * hitboxes, and its effects finite and within the draw budget.
 */
public final class UshiTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");

    private UshiTests() {
    }

    public static void main(String[] args) throws Exception {
        spec();
        kit();
        model();
        clips();
        playerClips();
        hands();
        chain();
        hitboxes();
        again();
        drawnNeck();
        effects();
        gait();
        wiring();
        Check.done("UshiTests");
    }

    /** HexB1tDev's numbers, word for word: ranges, timings at the clips' contact times, cooldowns. */
    static void spec() {
        Check.that(UshiRules.SHIGAN_REACH == 3.0 && UshiRules.SHIGAN_COOL == 80, "Shigan: 3 blocks, 4 s");
        Check.that(UshiRules.RANKYAKU_RANGE == 10.0 && UshiRules.RANKYAKU_COOL == 140, "Rankyaku: 10 blocks, 7 s");
        Check.that(UshiRules.SORU_DASH == 8.0 && UshiRules.SORU_COOL == 120 && UshiRules.SORU_SPEED * UshiRules.SORU_TICKS == 8.0,
            "Soru: 8 blocks, 6 s");
        Check.that(UshiRules.ONE_TWO_REACH == 3.0 && UshiRules.CROSS_GAP == 5 && UshiRules.CROSS_THROW == 2.0 && UshiRules.ONE_TWO_COOL == 160,
            "Heavy One-Two: 3 blocks, the cross 5 ticks after the jab throwing 2 blocks, 8 s");
        Check.that(UshiRules.PUNCH_REACH == 4.5 && UshiRules.JAB_END == 0.55 && UshiRules.JAB_HIT == 0.51 && UshiRules.CROSS_HIT == 0.90,
            "M1: 4.5 blocks, the jab through 0.55 s landing at 0.51, the cross at 0.90");
        Check.that(UshiRules.BIGAN_AT == 0.70 && UshiRules.BIGAN_RANGE == 7.0 && UshiRules.BIGAN_THROW == 2.0 && UshiRules.BIGAN_COOL == 120,
            "Bigan: 0.70 s, 7 blocks, 2 blocks thrown, 6 s");
        Check.that(UshiRules.SWEEP_ARC == 150.0 && UshiRules.SWEEP_REACH == 6.0 && UshiRules.SWEEP_FROM == 0.72 && UshiRules.SWEEP_TO == 1.10
            && UshiRules.SWEEP_COOL == 180, "the neck sweep: 150 degrees, 6 blocks, 0.72 to 1.10 s, 9 s");
        Check.that(UshiRules.SKY_AT == 0.72 && UshiRules.SKY_WIDTH == 3.0 && UshiRules.SKY_RANGE == 16.0 && UshiRules.SKY_COOL == 200,
            "Sky Slicer: 0.72 s, 3 blocks wide, 16 blocks, 10 s");
        Check.that(UshiRules.AXE_AT == 0.99 && UshiRules.AXE_RADIUS == 3.0 && UshiRules.AXE_AHEAD == 2.0 && UshiRules.AXE_COOL == 260,
            "the axe kick: 0.99 s, 3 blocks round a point 2 ahead, 13 s");
        Check.that(UshiRules.ticks(UshiRules.JAB_HIT) == 10 && UshiRules.jabHit() == 10 && UshiRules.crossHit() == 7
            && UshiRules.ticks(UshiRules.BIGAN_AT) == 14 && UshiRules.ticks(UshiRules.AXE_AT) == 20, "the blows land on the clips' ticks");
        for (double blocks : new double[] {UshiRules.CROSS_THROW, UshiRules.BIGAN_THROW, UshiRules.SWEEP_THROW}) {
            double[] t = UshiRules.throwing(blocks);
            Check.near(UshiRules.thrown(t[0], t[1]), blocks, 0.35, "a throw of " + blocks + " blocks carries the body that far");
        }
        // the budgets: an M1 2-3% of an equal foe, quick 5-8%, signature 9-13%, heavy 15-22% (a 20-health body at the scale's start, the
        // Six Powers' own blows as the measure: 4.5 for a finger pistol, 10 for a blade)
        Check.that(UshiRules.PUNCH_DAMAGE <= 5.0F && UshiRules.CROSS_M1_DAMAGE <= 5.5F && UshiRules.SHIGAN_DAMAGE <= 7.0F
            && UshiRules.JAB_DAMAGE + UshiRules.CROSS_DAMAGE <= 12.0F && UshiRules.AXE_DAMAGE > UshiRules.BIGAN_DAMAGE
            && UshiRules.BIGAN_DAMAGE >= UshiRules.SKY_DAMAGE, "the damage in line with the budgets, the heavy blow the axe kick");
    }

    static void kit() throws Exception {
        Check.that(UshiKit.HUMAN.size() == 5 && UshiKit.HYBRID.size() == 6, "the kit: five human keys, the hybrid's five and M1");
        String[] human = {"[Z]", "[X]", "[C]", "[V]", "[B]"};
        for (int i = 0; i < human.length; i++) {
            Check.that(UshiKit.HUMAN.get(i).key().equals(human[i]), "the human's keys in order: " + human[i]);
        }
        Check.that(UshiKit.PUNCHES.key().equals("[LMB]") && UshiKit.BIGAN.slot() == UshiKit.SHIGAN.slot() && UshiKit.SWEEP.slot()
            == UshiKit.RANKYAKU.slot() && UshiKit.SKY.slot() == UshiKit.SORU.slot() && UshiKit.AXE.slot() == UshiKit.ONE_TWO.slot(),
            "the hybrid's moves on the human's keys");
        java.util.Set<String> keys = new java.util.HashSet<>();
        for (FruitMove move : UshiKit.MOVES) {
            if (move.cooldown() != null) {
                Check.that(com.hexhaki.piece.progress.MoveBook.knows(move.cooldown()), "the book of moves has " + move.name());
                Check.that(keys.add(move.cooldown()), "each move its own cooldown (kept through the change of form): " + move.name());
            }
            Check.that(!move.description().matches("(?i).*\\byou(r)?\\b.*"), "in-game text never addresses the player: " + move.name());
        }
        Check.that(FruitRanks.of(com.hexhaki.fruit.Fruit.USHI) == FruitRanks.Rank.UNCOMMON, "the Ushi Ushi no Mi is Uncommon");
        FruitLore.Lore lore = FruitLore.of("USHI");
        Check.that(lore != null && lore.kind().equals("Zoan") && lore.english().contains("Giraffe"), "its lore: a Zoan, Model: Giraffe");
        Check.that(com.hexhaki.fruit.Fruit.USHI.id.equals("ushi") && com.hexhaki.fruit.Fruit.USHI.display.contains("Giraffe"),
            "the enum's own: id ushi, named with its model");
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        Check.that(lang.contains("\"item.hexhaki.ushi_ushi_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/item/ushi_ushi_no_mi.png"))
            && Files.readString(Path.of("src/main/resources/assets/hexhaki/models/item/ushi_ushi_no_mi.json")).contains("hexhaki:item/ushi_ushi_no_mi"),
            "its icon (HexB1tDev's logo) and item model");
    }

    static KakuRig rig() {
        KakuRig rig = KakuRig.get();
        Check.that(rig != null, "the hybrid's model and clips are in the jar (tools/animals_bake.py kaku_assets)");
        return rig;
    }

    /** The baked model: two eyes (the side eye corners left out), its height the hitbox's, its clips all there. */
    static void model() throws Exception {
        KakuRig rig = rig();
        String geo;
        try (var in = UshiTests.class.getResourceAsStream(KakuRig.GEO)) {
            geo = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        int cubes = geo.split("\"origin\"", -1).length - 1;
        Check.that(cubes == 84, "the model's 86 cubes less its two side eye corners: " + cubes);
        for (String clip : new String[] {"idle", "walk", "run", UshiRules.PUNCH, UshiRules.BIGAN, UshiRules.SWEEP, UshiRules.SKY, UshiRules.AXE}) {
            Check.that(rig.length(clip) > 0.3, "the clip " + clip + " is baked");
        }
        double[] crown = rig.point(UshiRules.IDLE, 0.0, "head", new double[] {0.0, 108.0, -12.0});
        double[] eye = rig.point(UshiRules.IDLE, 0.0, "head", new double[] {4.9, 101.2, -19.0});
        Check.that(Math.abs(crown[1] - UshiRules.HEIGHT) < 0.4, "the hitbox as tall as the model stands: " + crown[1]);
        Check.that(Math.abs(eye[1] - UshiRules.EYE) < 0.15, "the eyes where the model's are: " + eye[1]);
        Check.that(UshiRules.WIDTH >= 1.5F && UshiRules.WIDTH <= 1.9F, "the hitbox as wide as its hips and chest");
        double[] foot = rig.point(UshiRules.IDLE, 0.0, "foot_r", new double[] {-8.75, 0.0, 0.0});
        Check.that(Math.abs(foot[1]) < 0.05, "standing on its hooves");
        // the points the moves strike from lie in their own bone's cubes as GeckoLib draws them (the geo's X turned back on reading it)
        double[][] rest = rig.matrices(new java.util.HashMap<>());
        Object[][] points = {{"hand_l", KakuRig.FIST_L}, {"hand_r", KakuRig.FIST_R}, {"foot_r", KakuRig.HOOF_R}, {"foot_l", KakuRig.HOOF_L},
            {"foot_r", KakuRig.HEEL_R}, {"foot_l", KakuRig.HEEL_L}, {"head", KakuRig.NOSE}};
        for (Object[] row : points) {
            double[] p = rig.point(rest, (String) row[0], (double[]) row[1]);
            double near = nearestCube(geo, (String) row[0], p);
            Check.that(near < 0.45, "the point on " + row[0] + " lies in its own cubes, on its own side: " + near);
        }
    }

    /** How far {@code p} (model space, blocks) is from the nearest cube of {@code bone}, read from the geo as GeckoLib reads it. */
    @SuppressWarnings("unchecked")
    static double nearestCube(String geoText, String bone, double[] p) {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(geoText);
        List<Object> bones = (List<Object>) ((Map<String, Object>) ((List<Object>) root.get("minecraft:geometry")).get(0)).get("bones");
        double best = Double.MAX_VALUE;
        for (Object o : bones) {
            Map<String, Object> b = (Map<String, Object>) o;
            if (!bone.equals(b.get("name")) || b.get("cubes") == null) {
                continue;
            }
            for (Object c : (List<Object>) b.get("cubes")) {
                List<Object> origin = (List<Object>) ((Map<String, Object>) c).get("origin");
                List<Object> size = (List<Object>) ((Map<String, Object>) c).get("size");
                double[] lo = new double[3];
                double[] hi = new double[3];
                for (int k = 0; k < 3; k++) {
                    double o0 = ((Number) origin.get(k)).doubleValue();
                    double s0 = ((Number) size.get(k)).doubleValue();
                    lo[k] = (k == 0 ? -(o0 + s0) : o0) / 16.0;
                    hi[k] = lo[k] + s0 / 16.0;
                }
                double d = 0.0;
                for (int k = 0; k < 3; k++) {
                    double out = Math.max(0.0, Math.max(lo[k] - p[k], p[k] - hi[k]));
                    d += out * out;
                }
                best = Math.min(best, Math.sqrt(d));
            }
        }
        return best;
    }

    /** The moments of the hybrid's clips the server strikes on. */
    static void clips() {
        KakuRig rig = rig();
        Check.near(rig.length(UshiRules.PUNCH), UshiRules.PUNCH_END, 0.01, "one_two_punch lasts to the cross's end");
        double[] jab = rig.point(UshiRules.PUNCH, UshiRules.JAB_HIT, "hand_l", KakuRig.FIST_L);
        double[] cross = rig.point(UshiRules.PUNCH, UshiRules.CROSS_HIT, "hand_r", KakuRig.FIST_R);
        Check.that(jab[2] < -1.9 && jab[1] > 3.0, "the jab's fist out ahead at 0.51 s");
        Check.that(cross[2] < -1.9 && cross[1] > 3.0, "the cross's fist out ahead at 0.90 s");
        double best = 0.0;
        double bestT = 0.0;
        for (double t = 0.0; t <= rig.length(UshiRules.BIGAN); t += 0.02) {
            double ahead = -rig.point(UshiRules.BIGAN, t, "head", KakuRig.NOSE)[2];
            if (ahead > best) {
                best = ahead;
                bestT = t;
            }
        }
        Check.that(Math.abs(bestT - UshiRules.BIGAN_AT) <= 0.06 && best > 3.3, "Bigan: the nose furthest out at 0.70 s (" + bestT + ")");
        double from = bearing(rig, UshiRules.SWEEP_FROM);
        double to = bearing(rig, UshiRules.SWEEP_TO);
        Check.that(from < -60.0 && to > 60.0 && to - from >= UshiRules.SWEEP_ARC, "the neck sweep: across the front from one side to the other ("
            + Math.round(from) + " to " + Math.round(to) + ")");
        double[] hoof = rig.point(UshiRules.SKY, UshiRules.SKY_AT, "foot_r", KakuRig.HOOF_R);
        Check.that(hoof[1] > 2.4, "Sky Slicer: the hoof at full extension at 0.72 s: " + hoof[1]);
        double[] high = rig.point(UshiRules.AXE, 0.8, "foot_l", KakuRig.HEEL_L);
        double[] down = rig.point(UshiRules.AXE, UshiRules.AXE_AT, "foot_l", KakuRig.HEEL_L);
        Check.that(high[1] > 2.4 && down[1] < 1.0 && down[2] < -1.0, "the axe kick: the hoof high, then brought down ahead by 0.99 s");
    }

    static double bearing(KakuRig rig, double t) {
        double[] p = rig.point(UshiRules.SWEEP, t, "head", KakuRig.NOSE);
        return Math.toDegrees(Math.atan2(-p[0], -p[2]));
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> emote(String name) throws Exception {
        Map<String, Object> root = (Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(Files.readString(ANIMATIONS.resolve(name + ".json")));
        return (Map<String, Object>) root.get("emote");
    }

    @SuppressWarnings("unchecked")
    static boolean keyed(Map<String, Object> emote, int tick, String part) {
        for (Object o : (List<Object>) emote.get("moves")) {
            Map<String, Object> m = (Map<String, Object>) o;
            if (((Number) m.get("tick")).intValue() == tick && (part == null || m.containsKey(part))) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    static boolean anyKey(Map<String, Object> emote, String part) {
        for (Object o : (List<Object>) emote.get("moves")) {
            if (((Map<String, Object>) o).containsKey(part)) {
                return true;
            }
        }
        return false;
    }

    /** The human's clips: each blow on its tick, no head keyed, only the kick's legs. */
    static void playerClips() throws Exception {
        Map<String, Object> shigan = emote("ushi_shigan");
        Map<String, Object> kick = emote("ushi_rankyaku");
        Map<String, Object> soru = emote("ushi_soru");
        Map<String, Object> oneTwo = emote("ushi_one_two");
        Check.that(keyed(shigan, UshiRules.SHIGAN_AT, "rightArm"), "Shigan's finger in on its tick");
        Check.that(keyed(kick, UshiRules.RANKYAKU_AT, "rightLeg"), "Rankyaku's leg extended as the crescent leaves");
        Check.that(keyed(oneTwo, UshiRules.JAB_AT, "leftArm") && keyed(oneTwo, UshiRules.JAB_AT + UshiRules.CROSS_GAP, "rightArm"),
            "the jab and the cross on their ticks");
        Check.that(keyed(soru, UshiRules.SORU_FROM, "body"), "Soru's arms thrown back as the dash starts");
        Map<String, Object> other = emote("ushi_shigan_l");
        Map<String, Object> leg = emote("ushi_rankyaku_l");
        Check.that(keyed(other, UshiRules.SHIGAN_AT, "leftArm"), "the next finger, the other hand's, in on its tick");
        Check.that(keyed(leg, UshiRules.RANKYAKU_AT, "leftLeg"), "the second kick's leg, the other, extended as its crescent leaves");
        for (Map<String, Object> e : List.of(shigan, kick, soru, oneTwo, other, leg)) {
            Check.that(!anyKey(e, "head"), "no clip of the fruit keys the head");
        }
        Check.that(!anyKey(shigan, "rightLeg") && !anyKey(soru, "rightLeg") && !anyKey(oneTwo, "leftLeg") && anyKey(kick, "leftLeg"),
            "only the kick keys the legs");
    }

    /** The first-person hand moves with each human move, on screen and never jumping (as StyleTests.hands checks the styles'). */
    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String clip : new String[] {"ushi_shigan", "ushi_shigan_l", "ushi_rankyaku", "ushi_rankyaku_l", "ushi_soru", "ushi_one_two"}) {
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            boolean seen = true;
            boolean smooth = true;
            for (int i = 0; i <= 160; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                seen &= at[2] < -0.3 && Math.abs(at[0] / -at[2]) < 1.15 && Math.abs(at[1] / -at[2]) < 0.66;
                if (i > 0) {
                    double step = Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1])
                        + (at[2] - was[2]) * (at[2] - was[2]));
                    smooth &= step < 0.2;
                }
                System.arraycopy(at, 0, was, 0, 3);
            }
            Check.that(seen, "hands: " + clip + " keeps the fist on screen");
            Check.that(smooth, "hands: " + clip + " never jumps the fist");
        }
    }

    /** M1: one click one blow, the jab then the cross, queued behind the punch under way, a pause back to the jab. */
    static void chain() {
        Check.that(UshiRules.click(UshiRules.NONE, 0) == UshiRules.START_JAB, "a first click: the jab");
        Check.that(UshiRules.click(UshiRules.JAB, 3) == UshiRules.QUEUE, "a click during the jab: the cross queued");
        Check.that(UshiRules.click(UshiRules.JAB, 12) == UshiRules.START_CROSS, "a click just after the jab: the cross");
        Check.that(UshiRules.click(UshiRules.JAB, 40) == UshiRules.START_JAB, "after a pause: a jab again (blended back to idle)");
        Check.that(UshiRules.click(UshiRules.CROSS, 4) == UshiRules.QUEUE && UshiRules.click(UshiRules.CROSS, UshiRules.CROSS_RECOVERED)
            == UshiRules.START_JAB, "after the cross's blow: the next jab");
    }

    static void hitboxes() {
        double[] o = {0, 0, 0};
        double[] d = {0, 0, 1};
        Check.that(UshiRules.along(o, d, 7.0, 0.6, new double[] {0.2, 0.1, 5.0}, 0.3) >= 0.0, "a line strikes a body on it");
        Check.that(UshiRules.along(o, d, 7.0, 0.6, new double[] {1.5, 0.0, 5.0}, 0.3) < 0.0, "a narrow line misses a body beside it");
        Check.that(UshiRules.along(o, d, 7.0, 0.6, new double[] {0.0, 0.0, 8.0}, 0.3) < 0.0, "nor one past its end");
        Check.that(UshiRules.swept(0.0, 4.0, -40.0, 40.0) && !UshiRules.swept(0.0, 6.5, -40.0, 40.0) && !UshiRules.swept(80.0, 2.0, -40.0, 40.0)
            && !UshiRules.swept(-80.0, 2.0, -100.0, -70.0), "the sweep: what the head passes, within its reach and its 150 degrees");
        Check.near(UshiRules.bearing(1.0, 0.0, 0.0, 1.0), 90.0, 1.0E-6, "facing south, east is to the left");
        Check.that(UshiRules.blasted(new double[] {0, 0, 0}, new double[] {2.5, 0.9, 0}, 0.3)
            && !UshiRules.blasted(new double[] {0, 0, 0}, new double[] {3.6, 0.9, 0}, 0.3), "the axe kick: 3 blocks round its landing");
        Check.that(UshiRules.flight(UshiRules.SKY_RANGE) * UshiRules.BLADE_SPEED >= UshiRules.SKY_RANGE, "the blade flies its whole range");
        Check.near(UshiRules.scale(UshiRules.GROW, true), 1.0, 1.0E-9, "grown to its full size");
        Check.near(UshiRules.scale(UshiRules.GROW, false), UshiRules.HUMAN_SHARE, 1.0E-9, "and back to the human's");
    }

    /** Every effect finite and within budget at every age (the phone budget: 16000 quads with every effect at once). */
    static void effects() {
        long[] count = {0};
        boolean[] finite = {true};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        FireMesh.quality = 1.0;
        long peak = 0;
        double[] level = new double[com.hexhaki.piece.gura.QuakeArt.BLOW_SLABS];
        int[] grass = new int[com.hexhaki.piece.gura.QuakeArt.BLOW_SLABS * 2];
        java.util.Arrays.fill(grass, 0x6E8F3A);
        double[] f = Rankyaku.frame(0, 0, 1);
        for (double age = 0.0; age <= 48.0; age += 0.5) {
            count[0] = 0;
            UshiArt.shift(sink, 3, 0, 4, UshiRules.HEIGHT, true, age, 3);
            UshiArt.blow(sink, 4, 2, 5, 0, 0, 1, 1.25, true, age, 4);
            FangArt.burst(sink, 2, 0, 3, 0, 1, age, UshiArt.AIR, 5);
            UshiArt.bullet(sink, 5, 3, 6, 0.0, -0.3, 0.95, UshiRules.CANNON_RANGE, UshiRules.CANNON_HALF, age, 6);
            UshiArt.burst(sink, 5, 1, 20, 0.0, -0.3, 0.95, UshiRules.CANNON_BURST, age, 6);
            UshiArt.charge(sink, 1, 4, 3, 0.0, -0.1, 0.99, Math.min(1.0, age / 26.0), age, 6);
            UshiArt.gale(sink, 0, 3.4, 0, 0, 1, 1, UshiRules.SWEEP_REACH, age, 8);
            UshiArt.heel(sink, 3, 0, 7, UshiRules.DIVE_WIDEST, age, 7, level, grass);
            UshiArt.slicer(sink, 0, 2, 6 + age, 0, 0, 1, f[0], f[1], f[2], UshiRules.skyWidth(age), age, 0.0, false, 8);
            SixArt.yoru(sink, 1, 1, 6 + age, 0, 0, 1, f[0], f[1], f[2], UshiRules.RANKYAKU_WIDTH, age, 0.0, false, 9);
            double[][] wake = rig().wake(UshiRules.SWEEP_FROM + age / 20.0, 30.0, false);
            if (wake != null) {
                UshiArt.swing(sink, wake[0], wake[1], KakuRig.WAKE, wake[2][0]);
            }
            peak = Math.max(peak, count[0]);
        }
        Check.that(finite[0], "every effect's geometry finite");
        Check.that(peak > 50 && peak < 16000, "every Ushi effect at once within the budget: " + peak + " quads");
        count[0] = 0;
        UshiArt.shift(sink, 0, 0, 0, UshiRules.HEIGHT, false, UshiArt.SHIFT_LIFE + 1, 1);
        UshiArt.blow(sink, 0, 0, 0, 0, 0, 1, 1.0, true, UshiArt.BLOW_LIFE + 1, 1);
        UshiArt.bullet(sink, 0, 0, 0, 0, 0, 1, UshiRules.CANNON_RANGE, UshiRules.CANNON_HALF, UshiArt.BULLET_LIFE + 1, 1);
        UshiArt.burst(sink, 0, 0, 0, 0, 0, 1, 3.0, UshiArt.EXPLOSION_LIFE + 1, 1);
        UshiArt.gale(sink, 0, 0, 0, 0, 1, 1, 6.0, UshiArt.GALE_LIFE + 1, 1);
        UshiArt.heel(sink, 0, 0, 0, 3.0, UshiArt.HEEL_LIFE + 1, 1, level, grass);
        UshiArt.puff(sink, 0, 0, 0, 1.0, UshiArt.PUFF_LIFE + 1, 1);
        Check.that(count[0] == 0, "nothing drawn past an effect's life: " + count[0]);
        UshiArt.heel(sink, 0, 0, 0, 3.0, 3.0, 1, null, null);
        Check.that(count[0] > 0 && finite[0], "a heel in the air strikes the air and no ground");
    }

    /** What the second presses, the hold and the fall give: the cannon, the opened blade, the dive, the soft aim. */
    static void again() {
        Check.that(UshiRules.cannon(0) == 0.0 && UshiRules.cannon(UshiRules.CANNON_FULL) == 1.0 && UshiRules.cannon(500) == 1.0,
            "a tap is the plain nose pistol, a full draw the whole cannon and no more");
        double was = -1.0;
        for (int held = UshiRules.CANNON_LEAST; held <= UshiRules.CANNON_FULL; held++) {
            Check.that(UshiRules.cannon(held) >= was, "the longer drawn the greater");
            was = UshiRules.cannon(held);
        }
        Check.that(UshiRules.CANNON_HOLD < UshiRules.CANNON_FROM && UshiRules.CANNON_FROM < UshiRules.BIGAN_AT, "held in the draw, shot from just before the shot");
        Check.that(UshiRules.skyWidth(0) == UshiRules.SKY_WIDTH && UshiRules.skyWidth(UshiRules.SKY_OPENS) == UshiRules.SKY_OPEN && UshiRules.skyWidth(90)
            == UshiRules.SKY_OPEN, "the Sky Slicer opens from 3 to 9 blocks");
        Check.that(UshiRules.diveRadius(0) == UshiRules.AXE_RADIUS && UshiRules.diveDamage(0) == UshiRules.AXE_DAMAGE, "no fall: the axe kick as it is");
        Check.that(UshiRules.diveRadius(200) == UshiRules.DIVE_WIDEST && UshiRules.diveDamage(200) == (float) (UshiRules.AXE_DAMAGE + UshiRules.DIVE_HARDEST)
            && UshiRules.diveRadius(6) > UshiRules.AXE_RADIUS, "the further the fall the greater, up to a limit");
        Check.that(UshiRules.diveRadius(-3) == UshiRules.AXE_RADIUS && UshiRules.diveDamage(-3) == UshiRules.AXE_DAMAGE, "landing higher than it began: no less");
        double[] o = {0, 0, 0};
        double[] d = {0, 0, 1};
        Check.that(UshiRules.aimed(o, d, new double[] {0.5, 0, 5}, 0.3, 7.0) >= 0.0 && UshiRules.aimed(o, d, new double[] {4, 0, 5}, 0.3, 7.0) < 0.0
            && UshiRules.aimed(o, d, new double[] {0, 0, -3}, 0.3, 7.0) < 0.0 && UshiRules.aimed(o, d, new double[] {0, 0, 12}, 0.3, 7.0) < 0.0,
            "the soft aim takes whom the look nearly meets, within reach, never behind");
        Check.that(UshiRules.SHIGAN_WINDOW + UshiRules.SHIGAN_AT > UshiRules.SHIGAN_BUSY && UshiRules.RANKYAKU_AT + UshiRules.RANKYAKU_WINDOW
            > UshiRules.RANKYAKU_BUSY && UshiRules.BACK_WINDOW > UshiRules.RECOVER, "each second press has time after the body is free");
    }

    /** The neck drawn into the body and the clip played as in a mirror: the head comes in, no bone breaks, the poses run into each other. */
    static void drawnNeck() {
        KakuRig rig = rig();
        KakuRig.State s = new KakuRig.State();
        s.action = UshiRules.BIGAN;
        s.actionTime = UshiRules.CANNON_HOLD;
        s.actionWeight = 1.0;
        double[] out = rig.point(rig.matrices(rig.pose(s)), "head", KakuRig.NOSE);
        s.drawn = 1.0;
        double[] in = rig.point(rig.matrices(rig.pose(s)), "head", KakuRig.NOSE);
        double[] chest = rig.point(rig.matrices(rig.pose(s)), "neck_1", new double[] {0.0, 56.0, 0.0});
        double was = Math.sqrt(Math.pow(out[0] - chest[0], 2) + Math.pow(out[1] - chest[1], 2) + Math.pow(out[2] - chest[2], 2));
        double now = Math.sqrt(Math.pow(in[0] - chest[0], 2) + Math.pow(in[1] - chest[1], 2) + Math.pow(in[2] - chest[2], 2));
        Check.that(now < was - 1.0 && now > 0.6, "the neck drawn into the body: the nose from " + was + " to " + now + " blocks off its root");
        for (double t = UshiRules.SWEEP_FROM; t <= UshiRules.SWEEP_TO; t += 0.05) {
            double[] a = rig.point(UshiRules.SWEEP, t, "head", KakuRig.NOSE);
            double[] b = rig.mirrored(UshiRules.SWEEP, t, "head", KakuRig.NOSE);
            Check.that(Math.abs(a[0] + b[0]) < 1.0E-6 && Math.abs(a[1] - b[1]) < 1.0E-6 && Math.abs(a[2] - b[2]) < 1.0E-6, "the swing back mirrors the swing");
        }
        Map<String, double[]> idle = rig.pose(new KakuRig.State());
        s.drawn = 0.0;
        Map<String, double[]> held = rig.pose(s);
        double[] whole = rig.point(rig.matrices(held), "head", KakuRig.NOSE);
        KakuRig.blend(idle, held, 0.0);
        double[] same = rig.point(rig.matrices(held), "head", KakuRig.NOSE);
        Check.that(Math.abs(whole[0] - same[0]) + Math.abs(whole[1] - same[1]) + Math.abs(whole[2] - same[2]) < 1.0E-6, "blended by nothing a pose is itself");
    }

    /**
     * The walk never glitches: with the body's speed wobbling from tick to tick as a moving body's does, the walking clip's time only
     * ever moves on, by about a tick's worth (a clip played at its lifetime times its pace jumped seconds at every wobble), and the
     * smoothed speed keeps the walk's weight steady.
     */
    static void gait() {
        com.hexhaki.piece.anim.Gait g = new com.hexhaki.piece.anim.Gait();
        java.util.Random random = new java.util.Random(7);
        double was = 0.0;
        double worst = 0.0;
        double low = Double.MAX_VALUE;
        double high = 0.0;
        for (int tick = 0; tick < 400; tick++) {
            double raw = KakuRig.WALK_SPEED * (0.75 + 0.5 * random.nextDouble()) * (tick % 7 == 0 ? 0.3 : 1.0);
            g.advance(10_000 + tick, raw, KakuRig.WALK_SPEED, 0.6, 1.5, KakuRig.RUN_SPEED, 0.8, 1.4);
            for (float partial = 0.0F; partial < 1.0F; partial += 0.25F) {
                double t = g.walk(partial);
                worst = Math.max(worst, Math.abs(t - was));
                Check.that(t >= was - 1.0E-9, "the walk's time never goes back");
                was = t;
            }
            if (tick > 40) {
                low = Math.min(low, g.speed(0.0F));
                high = Math.max(high, g.speed(0.0F));
            }
        }
        Check.that(worst <= 0.05 * 1.5 / 4 + 1.0E-9, "the walk's time moves on by at most a frame's worth: " + worst);
        Check.that(low > 0.12 && high < 0.3, "the smoothed speed stays a walk's (" + low + " to " + high + "): the pose never flickers to idle");
        g.advance(10_400, 0.0, KakuRig.WALK_SPEED, 0.6, 1.5, KakuRig.RUN_SPEED, 0.8, 1.4);
        g.advance(10_400, 5.0, KakuRig.WALK_SPEED, 0.6, 1.5, KakuRig.RUN_SPEED, 0.8, 1.4);
        Check.that(g.speed(1.0F) < 0.3, "drawn twice in one tick, it moves on once");
    }

    /** Where it plugs in: the moves' messages, the bosses' guard, the crowd control, server safety, the form's lock. */
    static void wiring() throws Exception {
        String moves = Files.readString(SRC.resolve("server/UshiMoves.java"));
        Check.that(!moves.contains("FightSounds") && moves.contains("Carry.along(") && !moves.contains("Math.min(v."), "its own sounds, and dashes that fall"
            + " where the ground ends");
        Check.that(moves.contains("CrowdControl.hard(") && moves.contains("Clashes.stagger("), "the axe kick's stagger through the shared crowd"
            + " control and the guarded stagger (a boss is never staggered)");
        Check.that(!moves.contains("MobEffects."), "no effect laid on a body but through the guarded helpers");
        Check.that(moves.contains("ItoMoves.lightning(") && moves.contains("ConquerorAura.exploded("),
            "the Conqueror's lightning with every move, out of the axe kick's landing");
        String fx = Files.readString(SRC.resolve("client/ushi/UshiFx.java"));
        Check.that(fx.contains("SixArt.yoru(") && !fx.contains("SixArt.blade("), "its blades are the Six Powers' current Yoru blade, never the old crescent");
        Check.that(fx.contains("e.gait.advance(") && fx.contains("s.walkTime = e.gait.walk(partial)"), "the hybrid's walk carried on by its gait");
        Check.that(Files.readString(SRC.resolve("client/wild/WildRenderer.java")).contains("gait.advance("),
            "the wildlife's walk carried on by its gait too");
        String server = Files.readString(SRC.resolve("server/UshiServer.java"));
        Check.that(!server.contains("client."), "the server's size event names no client class (ushi/UshiBodies holds the client's list)");
        Check.that(Files.readString(SRC.resolve("server/Transformed.java")).contains("UshiServer.hybrid(player)"),
            "the hybrid keeps fruit mode, as every Zoan form");
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.contains("m.kind() >= 760 && m.kind() < 780") && uo.indexOf("UshiFx.accept") < uo.indexOf("ConquerorSparksClient.accept"),
            "the fruit's messages reach its client before the Conqueror's catch-all");
        Check.that(com.hexhaki.piece.server.UshiServer.FORM == 760 && com.hexhaki.piece.server.UshiMoves.OPEN < 780,
            "its messages within 760 to 779");
    }
}
