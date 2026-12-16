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
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lucci.LucciArt;
import com.hexhaki.piece.lucci.LucciBodies;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.server.LucciKit;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.style.HandMoves;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * The Neko Neko no Mi, Model: Leopard (Rob Lucci's): the move list's numbers, its kit and names, the forms' changes and bodies, the
 * baked models and their clips' moments (read from the jar just built, as the game reads them), the human's player clips and
 * first-person hands, the blades' and the shockwave's geometry, Six Fangs' cap, the black flame round the awakened head never touching
 * the body, and its effects finite and within the draw budget.
 */
public final class LucciTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path ANIMATIONS = Path.of("src/main/resources/assets/hexhaki/player_animation");

    private LucciTests() {
    }

    public static void main(String[] args) throws Exception {
        spec();
        kit();
        forms();
        models();
        playerClips();
        hands();
        geometry();
        halo();
        effects();
        wiring();
        Check.done("LucciTests");
    }

    /** The move list's numbers (Moves.txt): ranges, windows and cooldowns. */
    static void spec() {
        int[][] cools = {{LucciRules.SHIGAN_COOL, 4}, {LucciRules.RANKYAKU_COOL, 7}, {LucciRules.SORU_COOL, 8}, {LucciRules.TEKKAI_COOL, 11},
            {LucciRules.KAMIE_COOL, 13}, {LucciRules.CROSS_COOL, 42}, {LucciRules.BARRAGE_COOL, 8}, {LucciRules.RAKE_COOL, 9},
            {LucciRules.POUNCE_COOL, 14}, {LucciRules.WHEEL_COOL, 11}, {LucciRules.GUARD_COOL, 14}, {LucciRules.ROKUOGAN_COOL, 48},
            {LucciRules.RUSH_COOL, 7}, {LucciRules.FANGS_COOL, 11}, {LucciRules.HUNT_COOL, 15}, {LucciRules.BREAKER_COOL, 15},
            {LucciRules.REVERSAL_COOL, 16}, {LucciRules.APEX_COOL, 60}};
        for (int[] c : cools) {
            Check.that(c[0] == c[1] * 20, "a cooldown of " + c[1] + " s");
        }
        Check.that(LucciRules.SHIGAN_REACH == 3.0 && LucciRules.RANKYAKU_RANGE == 18.0 && LucciRules.SORU_DASH == 8.0
            && LucciRules.SORU_CANCEL == 8 && LucciRules.TEKKAI_RADIUS == 3.0 && LucciRules.CROSS_RANGE == 22.0, "the human's ranges");
        Check.that(LucciRules.BARRAGE_REACH == 4.0 && LucciRules.RAKE_RANGE == 16.0 && LucciRules.POUNCE_RANGE == 9.0
            && LucciRules.WHEEL_REACH == 5.0 && LucciRules.GUARD_HOLD == 20 && LucciRules.ROKU_REACH == 6.0, "the hybrid's ranges");
        Check.that(LucciRules.FANGS_RANGE == 20.0 && LucciRules.HUNT_RANGE == 12.0 && LucciRules.BREAKER_RADIUS == 7.0
            && LucciRules.APEX_RANGE == 10.0, "the awakened form's ranges");
        Check.that(LucciRules.FANGS_FAN.length == 6 && LucciRules.FANGS_FAN[0] == -LucciRules.FANGS_FAN[1]
            && LucciRules.FANGS_FAN[2] == -LucciRules.FANGS_FAN[3] && LucciRules.FANGS_FAN[4] == -LucciRules.FANGS_FAN[5]
            && Math.abs(LucciRules.FANGS_FAN[5]) <= 20.0, "Six Fangs: three pairs in a shallow fan");
        // the leopard's blades far bigger and faster than the Six Powers' Storm Leg
        Check.that(LucciRules.RANKYAKU_WIDTH >= Rankyaku.WIDTH_LEAST * 1.6 && LucciRules.CROSS_WIDTH >= Rankyaku.WIDTH_LEAST * 2.5
            && LucciRules.RAKE_WIDTH >= Rankyaku.WIDTH_MOST && LucciRules.FANGS_WIDTH > Rankyaku.WIDTH_LEAST
            && LucciRules.BLADE_SPEED > Rankyaku.SPEED, "the leopard's blades bigger and faster than Storm Leg's");
        Check.that(LucciRules.APEX_COOL > LucciRules.ROKUOGAN_COOL && LucciRules.ROKU_DAMAGE >= LucciRules.BREAKER_DAMAGE * 2,
            "the ultimates the strongest and slowest to come back; Black Mane Breaker a get-off-me, not the hardest blow");
        Check.that(LucciRules.BARRAGE_PULSE * 3 + LucciRules.BARRAGE_FINAL <= 16.0F && LucciRules.RUSH_PULSE * 3 + LucciRules.RUSH_FINAL <= 18.0F,
            "the barrages' budget is their pulses and final together");
    }

    static void kit() throws Exception {
        Check.that(LucciKit.HUMAN.size() == 8 && LucciKit.HYBRID.size() == 8 && LucciKit.AWAKENED.size() == 7 && LucciKit.MOVES.size() == 20,
            "the kit: Z and six keys in each of the three forms, the Awakening (Z held) listed where it can be held from");
        // the Awakening is the last thing the fruit's leveling unlocks: it needs more Fruit points than every other move
        com.hexhaki.piece.progress.ProgressConfig config = new com.hexhaki.piece.progress.ProgressConfig();
        int awaken = config.fruitPoints("NEKO", LucciKit.AWAKEN.name(), LucciKit.AWAKEN.key());
        for (FruitMove move : LucciKit.MOVES) {
            int needs = config.fruitPoints("NEKO", move.name(), move.key());
            if (LucciKit.AWAKENED.contains(move) && move != LucciKit.FORM) {
                Check.that(needs == awaken, "the awakened form's " + move.name() + " comes with the Awakening, never before it");
            } else if (move != LucciKit.AWAKEN) {
                Check.that(needs < awaken, "the Awakening unlocks after " + move.name());
            }
        }
        config.awakening = 10;
        Check.that(config.fruitPoints("NEKO", LucciKit.AWAKEN.name(), LucciKit.AWAKEN.key()) > config.keys.get("M"),
            "a lower Awakening setting never brings it before any other move");
        String[] keys = {"[Z]", "[X]", "[C]", "[V]", "[B]", "[N]", "[M]"};
        for (List<FruitMove> form : List.of(LucciKit.HUMAN, LucciKit.HYBRID, LucciKit.AWAKENED)) {
            for (int i = 0; i < keys.length; i++) {
                Check.that(form.get(i).key().equals(keys[i]), "each form's keys in order: " + form.get(i).name() + " on " + keys[i]);
            }
        }
        Check.that(LucciKit.key(com.hexhaki.piece.server.SoruKit.N_SLOT) == 4 && LucciKit.key(com.hexhaki.piece.server.SoruKit.M_SLOT) == 5
            && LucciKit.key(LucciKit.SHIGAN.slot()) == 0 && LucciKit.key(LucciKit.TEKKAI.slot()) == 3, "the six keys read off their abilities");
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (FruitMove move : LucciKit.MOVES) {
            if (move.cooldown() != null) {
                Check.that(com.hexhaki.piece.server.FruitEnergy.listed(move), "energy: " + move.name() + " has its cost listed");
                Check.that(ids.add(move.cooldown()), "each move its own cooldown: " + move.name());
            }
            Check.that(!move.description().matches("(?i).*\\byou(r)?\\b.*"), "in-game text never addresses the player: " + move.name());
        }
        Check.that(FruitRanks.of(com.hexhaki.fruit.Fruit.NEKO) == FruitRanks.Rank.LEGENDARY, "the Neko Neko no Mi is Legendary");
        FruitLore.Lore lore = FruitLore.of("NEKO");
        Check.that(lore != null && lore.kind().equals("Zoan") && lore.english().contains("Leopard")
            && !lore.description().matches("(?i).*\\byou(r)?\\b.*"), "its lore: a Zoan, Model: Leopard, never addressing the player");
        Check.that(com.hexhaki.fruit.Fruit.NEKO.id.equals("neko") && com.hexhaki.fruit.Fruit.NEKO.display.contains("Leopard")
            && com.hexhaki.fruit.Fruit.NEKO.ordinal() == com.hexhaki.fruit.Fruit.USHI.ordinal() + 1, "the enum's own, after every saved fruit");
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        Check.that(lang.contains("\"item.hexhaki.neko_neko_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        Check.that(Files.readString(Path.of("src/main/resources/assets/hexhaki/models/item/neko_neko_no_mi.json"))
            .contains("hexhaki:item/neko_neko_no_mi"), "its item model");
    }

    /** Z: a tap the hybrid and back, held the Awakening (once unlocked); the bodies and the phases' times. */
    static void forms() {
        Check.that(LucciRules.form(LucciForm.HUMAN, false, true) == LucciRules.TO_HYBRID
            && LucciRules.form(LucciForm.HYBRID, false, true) == LucciRules.TO_HUMAN
            && LucciRules.form(LucciForm.AWAKENED, false, true) == LucciRules.TO_HUMAN, "a tap of Z: the hybrid, and back to the human");
        Check.that(LucciRules.form(LucciForm.HUMAN, true, true) == LucciRules.TO_AWAKENED
            && LucciRules.form(LucciForm.HYBRID, true, true) == LucciRules.TO_AWAKENED
            && LucciRules.form(LucciForm.AWAKENED, true, true) == LucciRules.STAY, "Z held: the Awakening, from the human or the hybrid");
        Check.that(LucciRules.form(LucciForm.HUMAN, true, false) == LucciRules.STAY && LucciRules.form(LucciForm.HYBRID, true, false)
            == LucciRules.STAY, "never held into the Awakening before it is unlocked");
        Check.that(LucciRules.AWAKEN_HOLD >= 8 && LucciRules.AWAKEN_HOLD <= 20, "a hold is plainly a hold, never a tap");
        for (int phase : new int[] {LucciForm.SHIFT, LucciForm.AWAKENING, LucciForm.REVERT_HYBRID, LucciForm.REVERT_AWAKENED}) {
            Check.that(LucciRules.form(phase, false, true) == LucciRules.STAY, "no change in the middle of a change: " + phase);
            Check.that(LucciForm.length(phase) > 0 && LucciForm.next(phase) != phase, "each change ends: " + phase);
        }
        Check.that(LucciBodies.size(LucciForm.HUMAN)[0] == 0.0F && LucciBodies.size(LucciForm.HYBRID)[1] == LucciRules.HYBRID_HEIGHT
            && LucciBodies.size(LucciForm.AWAKENED)[1] == LucciRules.AWAKENED_HEIGHT
            && LucciBodies.size(LucciForm.REVERT_AWAKENED)[1] == LucciRules.AWAKENED_HEIGHT, "each phase's body");
        LucciBodies.client(7, LucciForm.HYBRID);
        Check.that(LucciBodies.client(7) == LucciForm.HYBRID, "a client's list keeps the form");
        LucciBodies.client(7, LucciForm.HUMAN);
        Check.that(LucciBodies.client(7) == LucciForm.HUMAN, "and lets it go");
    }

    static DragonModel read(String name) throws Exception {
        try (InputStream in = LucciTests.class.getResourceAsStream("/assets/hexhaki/lucci/" + name + ".sry")) {
            Check.that(in != null, "the " + name + " model is in the jar (tools/lucci_bake.py)");
            return DragonModel.read(in);
        }
    }

    /** The baked forms: every clip the moves play, as long as LucciForm says, standing as tall as the bodies. */
    static void models() throws Exception {
        DragonModel hybrid = read("hybrid");
        DragonModel awakened = read("awakened");
        DragonModel awaken = read("awaken");
        Check.that(awaken.clips.containsKey("awaken") && Math.abs(awaken.clips.get("awaken").seconds() * 20.0 - LucciForm.AWAKEN_TICKS) <= 1.0,
            "the transformation's clip as long as the awakening");
        for (int c = 0; c < LucciForm.CLIPS.length; c++) {
            String name = LucciForm.CLIPS[c];
            int h = LucciForm.ticks(c, false);
            int a = LucciForm.ticks(c, true);
            if (h > 0) {
                Check.that(hybrid.clips.containsKey(name) && Math.abs(hybrid.clips.get(name).seconds() * 20.0 - h) <= 1.0,
                    "the hybrid's " + name + " as long as LucciForm says");
            }
            if (a > 0) {
                Check.that(awakened.clips.containsKey(name) && Math.abs(awakened.clips.get(name).seconds() * 20.0 - a) <= 1.0,
                    "the awakened form's " + name + " as long as LucciForm says");
            }
        }
        int[] pulses = LucciForm.pulses(LucciForm.HYBRID_PUNCHES, LucciRules.PUNCHES_A_PULSE);
        Check.that(pulses.length == 4 && pulses[3] > pulses[2] && pulses[3] < LucciForm.ticks(LucciForm.PUNCH_BARRAGE, false),
            "twelve punches land as three pulses and a final hit, within the clip");
        Check.that(LucciForm.kingAt(false) < LucciForm.ticks(LucciForm.ROKUOGAN, false) && LucciForm.SLAM_AT < LucciForm.ticks(
            LucciForm.POUNCE_GRAB_SLAM, false) && LucciForm.THROW_AT < LucciForm.ticks(LucciForm.HUNT_GRAB_THROW, true),
            "every blow within its clip");
        // the skid authored for both forms keeps both soles on the ground every tick (a Blockbench 5 form keyed in the same sense)
        for (DragonModel m : new DragonModel[] {hybrid, awakened}) {
            float[] rest = feet(m, -1, 0.0F);
            for (int t = 0; t <= LucciForm.ticks(LucciForm.SKID, false); t++) {
                float[] at = feet(m, LucciForm.SKID, t);
                Check.that(Math.abs(at[0] - rest[0]) < 0.09F && Math.abs(at[1] - rest[1]) < 0.09F, "the skid's feet stay on the ground at tick "
                    + t + ": " + at[0] + ", " + at[1]);
            }
            float[] peak = feet(m, LucciForm.SKID, 4.0F);
            Check.that(peak[2] > 0.3F && peak[3] < -0.3F, "the skid's front foot braced ahead, the back one behind: " + peak[2] + ", " + peak[3]);
        }
        float tall = height(hybrid) * LucciForm.SCALE;
        Check.that(Math.abs(tall - LucciRules.HYBRID_HEIGHT) < 0.45, "the hybrid's hitbox as tall as it stands: " + tall);
        Check.that(LucciRules.HYBRID_EYE < LucciRules.HYBRID_HEIGHT && LucciRules.AWAKENED_EYE < LucciRules.AWAKENED_HEIGHT, "eyes inside");
    }

    /** Both feet's heights and how far ahead each is (model units turned to blocks, the form facing -z in its model) at {@code ticks}. */
    static float[] feet(DragonModel m, int clip, float ticks) {
        DragonPose pose = new DragonPose(m);
        LucciForm.Motion mo = new LucciForm.Motion();
        if (clip >= 0) {
            mo.action = clip;
            mo.actionTicks = ticks;
            mo.actionWeight = 1.0F;
        }
        LucciForm.pose(m, pose, mo, 0.0F);
        float[] r = new float[3];
        float[] l = new float[3];
        pose.origin(m.bone("foot_r"), r);
        pose.origin(m.bone("foot_l"), l);
        float s = LucciForm.SCALE;
        return new float[] {r[1] * s, l[1] * s, -r[2] * s, -l[2] * s};
    }

    static float height(DragonModel m) {
        DragonPose pose = new DragonPose(m);
        LucciForm.pose(m, pose, new LucciForm.Motion(), 0.0F);
        float top = 0.0F;
        for (DragonModel.Part part : m.parts) {
            float[] pos = new float[part.vertices() * 3];
            pose.skin(part, pos, new float[part.vertices() * 3]);
            for (int v = 1; v < pos.length; v += 3) {
                top = Math.max(top, pos[v]);
            }
        }
        return top;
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
            if (((Number) m.get("tick")).intValue() == tick && m.containsKey(part)) {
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

    /** The human's clips: each blow on the tick the server lands it, no head keyed, only the kicks and the stomp key the legs. */
    static void playerClips() throws Exception {
        Check.that(keyed(emote("lucci_shigan"), LucciRules.SHIGAN_AT, "rightArm"), "Shigan's finger in on its tick");
        Check.that(keyed(emote("lucci_rankyaku"), LucciRules.RANKYAKU_AT, "rightLeg"), "Rankyaku's leg across as the blade leaves");
        Check.that(keyed(emote("lucci_soru"), LucciRules.SORU_FROM, "body"), "Soru bent low as it launches");
        Check.that(keyed(emote("lucci_tekkai"), LucciRules.TEKKAI_AT, "rightLeg"), "Tekkai Breaker's foot down on the stomp");
        Check.that(keyed(emote("lucci_kamie"), LucciRules.KAMIE_ANSWER, "rightArm"), "Kami-e's finger in on its answer");
        Map<String, Object> cross = emote("lucci_cross_cut");
        Check.that(keyed(cross, LucciRules.CROSS_FIRST, "rightLeg") && keyed(cross, LucciRules.CROSS_SECOND, "leftLeg"),
            "Cross Cut: the right kick's blade and the left's on their ticks");
        Check.that(((Number) cross.get("endTick")).intValue() == LucciRules.CROSS_LENGTH, "Cross Cut ends with its braced landing");
        for (String name : new String[] {"lucci_shigan", "lucci_rankyaku", "lucci_soru", "lucci_tekkai", "lucci_kamie", "lucci_cross_cut"}) {
            Check.that(!anyKey(emote(name), "head"), "no clip of the fruit keys the head: " + name);
        }
        Check.that(!anyKey(emote("lucci_soru"), "rightLeg") && !anyKey(emote("lucci_kamie"), "leftLeg")
            && !anyKey(emote("lucci_shigan"), "rightLeg"), "the dash, the slip and the finger leave the legs to the game");
    }

    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String clip : new String[] {"lucci_shigan", "lucci_rankyaku", "lucci_soru", "lucci_tekkai", "lucci_kamie", "lucci_cross_cut"}) {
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

    static void geometry() {
        double w = LucciRules.CROSS_WIDTH;
        double t = LucciRules.CROSS_TILT;
        Check.that(LucciRules.underBlade(0.0, 0.0, w, t, 0.9) && LucciRules.underBlade(0.0, 0.0, w, -t, 0.9),
            "Cross Cut: the lane's middle is under both blades (the overlap)");
        Check.that(LucciRules.underBlade(2.5, 1.9, w, t, 0.9) && !LucciRules.underBlade(2.5, 1.9, w, -t, 0.9),
            "an edge of the X is under one blade only");
        Check.that(!LucciRules.underBlade(0.0, 3.0, w, t, 0.5), "nothing far above the blade is cut");
        Check.that(LucciRules.falloff(0.0, 6.0) == 1.0 && Math.abs(LucciRules.falloff(6.0, 6.0) - LucciRules.ROKU_FAR) < 1.0E-9
            && LucciRules.falloff(3.0, 6.0) < 1.0, "Rokuogan: all of it point-blank, less further out");
        Check.that(LucciRules.inCone(3.0, 1.0, 6.0, 30.0, 0.3) && !LucciRules.inCone(3.0, 4.0, 6.0, 30.0, 0.3)
            && !LucciRules.inCone(7.5, 0.0, 6.0, 30.0, 0.3) && !LucciRules.inCone(-1.0, 0.0, 6.0, 30.0, 0.3), "the cone, and nothing behind it");
        float dealt = 0.0F;
        for (int i = 0; i < 6; i++) {
            dealt += LucciRules.capped(dealt, LucciRules.FANG_DAMAGE);
        }
        Check.that(dealt <= LucciRules.FANGS_CAP + 1.0E-4F && dealt > LucciRules.FANG_DAMAGE * 2.0F,
            "Six Fangs: point-blank, six blades never deal more than the cap: " + dealt);
        Check.that(LucciRules.front(0, 1, 0, 0, 0.2, 3.0) && !LucciRules.front(0, 1, 0, 0, 0.0, -3.0), "Iron Guard: the front, not behind");
        Check.that(LucciRules.inArc(LucciRules.bearing(1.0, 3.0, 0.0, 1.0), 3.0, 5.0, 65.0)
            && !LucciRules.inArc(LucciRules.bearing(0.0, -3.0, 0.0, 1.0), 3.0, 5.0, 65.0), "Fang Wheel: in front, never behind");
        Check.that(LucciRules.rush(LucciRules.POUNCE_RANGE, LucciRules.POUNCE_SPEED) * LucciRules.POUNCE_SPEED >= LucciRules.POUNCE_RANGE
            && LucciRules.flight(LucciRules.CROSS_RANGE) * LucciRules.BLADE_SPEED >= LucciRules.CROSS_RANGE, "the rushes and blades go the whole way");
    }

    /** The black flame round the awakened head never touches the body: every vertex in its plane's band inside it, by a margin. */
    static void halo() throws Exception {
        DragonModel m = read("awakened");
        float[] centre = new float[3];
        float[] up = new float[3];
        int[] clips = {LucciForm.IDLE, LucciForm.RUN, LucciForm.PUNCH_BARRAGE, LucciForm.ROKUOGAN, LucciForm.SNARL, LucciForm.KICK_BARRAGE,
            LucciForm.HUNT_GRAB_THROW, LucciForm.RAISE_GUARD};
        for (int clip : clips) {
            for (float at : new float[] {2.0F, 8.0F, 14.0F}) {
                DragonPose pose = new DragonPose(m);
                LucciForm.Motion mo = new LucciForm.Motion();
                if (clip == LucciForm.RUN) {
                    mo.gaits[0] = 0.0F;
                    mo.gaits[2] = 1.0F;
                    mo.cycle = at / 20.0F;
                } else if (clip != LucciForm.IDLE) {
                    mo.action = clip;
                    mo.actionTicks = at;
                    mo.actionWeight = 1.0F;
                }
                LucciForm.pose(m, pose, mo, at / 20.0F);
                float[][] pos = new float[m.parts.length][];
                for (int i = 0; i < m.parts.length; i++) {
                    pos[i] = new float[m.parts[i].vertices() * 3];
                    pose.skin(m.parts[i], pos[i], new float[m.parts[i].vertices() * 3]);
                }
                LucciForm.haloPlace(m, pose, centre, up);
                float r = LucciForm.haloRadius(m, pos, centre, up);
                double closest = Double.MAX_VALUE;
                for (int i = 0; i < m.parts.length; i++) {
                    if (m.parts[i].name.startsWith("ribbon:")) {
                        continue;
                    }
                    for (int v = 0; v + 2 < pos[i].length; v += 3) {
                        float dx = pos[i][v] - centre[0];
                        float dy = pos[i][v + 1] - centre[1];
                        float dz = pos[i][v + 2] - centre[2];
                        float h = dx * up[0] + dy * up[1] + dz * up[2];
                        if (Math.abs(h) > LucciForm.HALO_BAND) {
                            continue;
                        }
                        double rr = Math.sqrt(Math.max(0.0, dx * dx + dy * dy + dz * dz - h * h));
                        closest = Math.min(closest, r - rr);
                    }
                }
                Check.that(closest >= LucciForm.HALO_CLEAR - 1.0E-4, "the head's black flame clears the body (" + LucciForm.CLIPS[clip] + " at "
                    + at + "): " + closest);
                Check.that(r <= LucciForm.HALO_MOST || LucciForm.haloAlpha(r) < 1.0F, "a ribbon round the head, never a hoop round the body: "
                    + LucciForm.CLIPS[clip] + " " + r);
                Check.that(LucciForm.haloAlpha(r) == 0.0F || r < LucciForm.HALO_GONE, "past its widest it is not drawn at all");
                if (clip == LucciForm.IDLE || clip == LucciForm.SNARL) {
                    Check.that(LucciForm.haloAlpha(r) == 1.0F, "standing, the ribbon is whole round the head: " + r);
                }
            }
        }
    }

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
        for (double age = 0.0; age <= 20.0; age += 0.5) {
            count[0] = 0;
            LucciArt.fang(sink, 0, 1.5, 4 + age, 0, 0, 1, -1, 0, 0, LucciRules.RAKE_WIDTH, age, 0.0, false, true, 3);
            LucciArt.fang(sink, 0, 1.5, 4 + age, 0, 0, 1, -0.8, 0.6, 0, LucciRules.CROSS_WIDTH, age, 0.0, true, false, 4);
            LucciArt.cone(sink, 0, 2, 1, 0, 0, 1, LucciRules.ROKU_REACH, LucciRules.ROKU_HALF, age, true, 5);
            LucciArt.burst(sink, 0, 0, 0, LucciRules.BREAKER_RADIUS, age, 6);
            LucciArt.afterimage(sink, 1, 0, 0, LucciRules.AWAKENED_HEIGHT, 1, 0, age, 7);
            LucciArt.halo(sink, 0, 3, 0, 0, 1, 0, 0.6, age / 20.0, 1.0, 8);
            peak = Math.max(peak, count[0]);
        }
        FireMesh.palette(FireMesh.BAND);
        Check.that(finite[0], "every effect's geometry finite");
        Check.that(peak > 100 && peak < 12000, "the leopard's effects at once within the budget: " + peak + " quads");
        count[0] = 0;
        LucciArt.cone(sink, 0, 0, 0, 0, 0, 1, 6, 30, LucciArt.CONE_LIFE + 1, false, 1);
        LucciArt.burst(sink, 0, 0, 0, 7, LucciArt.BURST_LIFE + 1, 1);
        LucciArt.fang(sink, 0, 0, 0, 0, 0, 1, -1, 0, 0, 4, 3, 1.0, false, true, 1);
        Check.that(count[0] == 0, "nothing drawn past an effect's life");
    }

    /** Where it plugs in: its messages, the bosses' guard, the crowd control, the Conqueror's lightning, server safety. */
    static void wiring() throws Exception {
        String moves = Files.readString(SRC.resolve("server/LucciMoves.java"));
        Check.that(moves.contains("BossGuard.immovable(body)") && moves.contains("CrowdControl.allow(") && moves.contains("CrowdControl.hard("),
            "every hold asks the bosses' guard and the shared crowd control");
        Check.that(moves.contains("ConquerorAura.exploded(") && moves.contains("ItoMoves.lightning("),
            "the Conqueror's lightning with every move, out of every burst");
        Check.that(!moves.contains("MobEffects."), "no effect laid on a body but through the guarded helpers");
        String server = Files.readString(SRC.resolve("server/LucciServer.java"));
        Check.that(!server.contains("piece.client.") && !moves.contains("piece.client."), "the server names no client class");
        Check.that(Files.readString(SRC.resolve("server/Transformed.java")).contains("LucciServer.out(player)"), "the forms keep fruit mode");
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.contains("m.kind() >= 780 && m.kind() < 800") && uo.indexOf("LucciFx.accept") < uo.indexOf("ConquerorSparksClient.accept"),
            "the fruit's messages reach its client before the Conqueror's catch-all");
        Check.that(com.hexhaki.piece.server.LucciServer.FORM == 780 && com.hexhaki.piece.server.LucciMoves.LAUNCH < 800, "its messages within 780 to 799");
        String fx = Files.readString(SRC.resolve("client/lucci/LucciFx.java"));
        Check.that(fx.contains("LucciArt.fang(") && !fx.contains("SixArt.blade("), "its blades are its own, never the old crescent");
        String build = Files.readString(Path.of("build.py"));
        Check.that(build.contains("EXPECTED_NEKO_SHA256") && build.contains("LucciForm") == false && build.contains("NekoKit|NekoMoves")
            == false && build.contains("Neko(Kit|Moves|Server|Fx|Client)"), "the build bans only the old Leopard's remains");
    }
}
