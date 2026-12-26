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
import com.hexhaki.piece.lucci.AwakenedArt;
import com.hexhaki.piece.lucci.AwakenedRules;
import com.hexhaki.piece.lucci.DemiseArt;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.lucci.LucciBodies;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.lucci.LucciScene;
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
 * first-person hands, the blades' and the shockwave's geometry, HexB1tDev's ribbon always on the awakened form, its gallop's transitions
 * and the idle's one-shots, the awakened form's own kit (its chain, holds, cutscene beats and the ultimate's path), and its effects
 * finite and within the draw budget.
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
        facing();
        playerClips();
        hands();
        geometry();
        ribbon();
        gallop();
        awakened();
        effects();
        holds();
        wiring();
        cutsceneCameras();
        Check.done("LucciTests");
    }

    /** The move list's numbers (Moves.txt): ranges, windows and cooldowns. */
    static void spec() {
        int[][] cools = {{LucciRules.SHIGAN_COOL, 4}, {LucciRules.RANKYAKU_COOL, 7}, {LucciRules.SORU_COOL, 8}, {LucciRules.TEKKAI_COOL, 11},
            {LucciRules.KAMIE_COOL, 13}, {LucciRules.CROSS_COOL, 42}, {LucciRules.BARRAGE_COOL, 8}, {LucciRules.RAKE_COOL, 9},
            {LucciRules.POUNCE_COOL, 14}, {LucciRules.WHEEL_COOL, 11}, {LucciRules.GUARD_COOL, 14}, {LucciRules.ROKUOGAN_COOL, 48},
            {AwakenedRules.PISTOL_COOL, 12}, {AwakenedRules.SONIC_COOL, 9}, {AwakenedRules.DRIVE_COOL, 30}, {AwakenedRules.DEMISE_COOL, 120}};
        for (int[] c : cools) {
            Check.that(c[0] == c[1] * 20, "a cooldown of " + c[1] + " s");
        }
        Check.that(LucciRules.SHIGAN_REACH == 3.0 && LucciRules.RANKYAKU_RANGE == 18.0 && LucciRules.SORU_DASH == 8.0
            && LucciRules.SORU_CANCEL == 8 && LucciRules.TEKKAI_RADIUS == 3.0 && LucciRules.CROSS_RANGE == 22.0, "the human's ranges");
        Check.that(LucciRules.BARRAGE_REACH == 4.0 && LucciRules.RAKE_RANGE == 16.0 && LucciRules.POUNCE_RANGE == 9.0
            && LucciRules.WHEEL_REACH == 5.0 && LucciRules.GUARD_HOLD == 20 && LucciRules.ROKU_REACH == 6.0, "the hybrid's ranges");
        Check.that(AwakenedRules.SONIC_RANGE >= 30.0 && AwakenedRules.DRIVE_RANGE >= 20.0 && AwakenedRules.DEMISE_RANGE >= 20.0
            && AwakenedRules.SIX_REACH > LucciRules.MELEE * 0.8, "the awakened form's ranges");
        // the leopard's blades far bigger and faster than the Six Powers' Storm Leg
        Check.that(LucciRules.RANKYAKU_WIDTH >= Rankyaku.WIDTH_LEAST * 1.6 && LucciRules.CROSS_WIDTH >= Rankyaku.WIDTH_LEAST * 2.5
            && LucciRules.RAKE_WIDTH >= Rankyaku.WIDTH_MOST
            && LucciRules.BLADE_SPEED > Rankyaku.SPEED, "the leopard's blades bigger and faster than Storm Leg's");
        Check.that(AwakenedRules.DEMISE_COOL > LucciRules.ROKUOGAN_COOL && AwakenedRules.DEMISE_COOL > AwakenedRules.DRIVE_COOL * 3
            && AwakenedRules.demiseTotal() > AwakenedRules.driveTotal() && AwakenedRules.demiseTotal() > LucciRules.ROKU_DAMAGE * 2,
            "Heaven's Demise the ultimate: the strongest of all and the slowest to come back by far");
        Check.that(LucciRules.BARRAGE_PULSE * 3 + LucciRules.BARRAGE_FINAL <= 16.0F, "the barrage's budget is its pulses and final together");
        Check.that(AwakenedRules.HYBRID_SPEED >= 0.5 && AwakenedRules.AWAKENED_SPEED > AwakenedRules.HYBRID_SPEED,
            "both forms run far faster than the human, the awakened form fastest");
    }

    static void kit() throws Exception {
        Check.that(LucciKit.HUMAN.size() == 8 && LucciKit.HYBRID.size() == 8 && LucciKit.AWAKENED.size() == 6 && LucciKit.MOVES.size() == 19,
            "the kit: Z and six keys in the human and the hybrid, the Awakening (Z held) listed where it can be held from; the awakened"
                + " form's own five");
        // the Awakening costs the most of all; the awakened form's own moves are bought after it
        for (FruitMove move : LucciKit.MOVES) {
            Check.that(move == LucciKit.AWAKEN || com.hexhaki.piece.progress.MoveBook.weight(move).price
                < com.hexhaki.piece.progress.MoveBook.weight(LucciKit.AWAKEN).price, move.name() + " costs less than the Awakening");
        }
        String[] keys = {"[Z]", "[X]", "[C]", "[V]", "[B]", "[N]", "[M]"};
        for (List<FruitMove> form : List.of(LucciKit.HUMAN, LucciKit.HYBRID)) {
            for (int i = 0; i < keys.length; i++) {
                Check.that(form.get(i).key().equals(keys[i]), "each form's keys in order: " + form.get(i).name() + " on " + keys[i]);
            }
        }
        String[] awake = {"[Z]", "[LMB]", "[X] hold", "[C]", "[V]", "[B]"};
        for (int i = 0; i < awake.length; i++) {
            Check.that(LucciKit.AWAKENED.get(i).key().equals(awake[i]), "the awakened form's keys (HexB1tDev's): " + LucciKit.AWAKENED.get(i)
                .name() + " on " + awake[i]);
        }
        Check.that(LucciKit.PISTOL.hold() && LucciKit.key(LucciKit.PISTOL.slot()) == 0 && LucciKit.key(LucciKit.DEMISE.slot()) == 3,
            "Finger Pistol held on X, Heaven's Demise on B");
        Check.that(LucciKit.key(com.hexhaki.piece.server.SoruKit.N_SLOT) == 4 && LucciKit.key(com.hexhaki.piece.server.SoruKit.M_SLOT) == 5
            && LucciKit.key(LucciKit.SHIGAN.slot()) == 0 && LucciKit.key(LucciKit.TEKKAI.slot()) == 3, "the six keys read off their abilities");
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (FruitMove move : LucciKit.MOVES) {
            if (move.cooldown() != null) {
                Check.that(com.hexhaki.piece.progress.MoveBook.knows(move.cooldown()), "the book of moves has " + move.name());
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
        DragonPose still = new DragonPose(awakened);
        LucciForm.pose(awakened, still, new LucciForm.Motion(), 0.0F);
        float[] head = new float[3];
        still.origin(awakened.bone("head"), head);
        Check.that(Math.abs(head[1] * LucciForm.SCALE + 0.15F - LucciRules.AWAKENED_EYE) < 0.3F && LucciRules.AWAKENED_EYE + 0.3F
            < LucciRules.AWAKENED_HEIGHT, "the awakened form's eyes by its head, its hitbox over them: " + head[1] * LucciForm.SCALE);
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
        Check.that(LucciRules.front(0, 1, 0, 0, 0.2, 3.0) && !LucciRules.front(0, 1, 0, 0, 0.0, -3.0), "Iron Guard: the front, not behind");
        Check.that(LucciRules.inArc(LucciRules.bearing(1.0, 3.0, 0.0, 1.0), 3.0, 5.0, 65.0)
            && !LucciRules.inArc(LucciRules.bearing(0.0, -3.0, 0.0, 1.0), 3.0, 5.0, 65.0), "Fang Wheel: in front, never behind");
        Check.that(LucciRules.rush(LucciRules.POUNCE_RANGE, LucciRules.POUNCE_SPEED) * LucciRules.POUNCE_SPEED >= LucciRules.POUNCE_RANGE
            && LucciRules.flight(LucciRules.CROSS_RANGE) * LucciRules.BLADE_SPEED >= LucciRules.CROSS_RANGE, "the rushes and blades go the whole way");
    }

    /**
     * HexB1tDev's black flame ribbon, part of the awakened rig (two chains of links under RIBBON_FIT_ROOT): always there, posed by every
     * one of the awakened form's clips (Heaven's Demise's included: its hiding of the ribbon dropped, the idle's sway laid over it), drawn
     * with the body in one pass and one texture, black fire burning along its whole length, and no ring of flame round the head.
     */
    static void ribbon() throws Exception {
        DragonModel m = read("awakened");
        int parts = 0;
        for (DragonModel.Part part : m.parts) {
            parts += part.name.startsWith("ribbon:") ? 1 : 0;
        }
        Check.that(parts >= 40, "the awakened form carries its ribbon's links: " + parts + " parts");
        Check.that(LucciTests.class.getResourceAsStream("/assets/hexhaki/textures/piece/lucci/ribbon.png") == null,
            "no texture of its own: the ribbon wears the form's atlas");
        // in every clip, at every quarter of it, the ribbon is there at its full size (never scaled away)
        float rest = ribbonSpan(m, -1, 0.0F);
        Check.that(rest > 3.0F, "the ribbon's span at rest: " + rest);
        for (String name : m.clips.keySet()) {
            int clip = java.util.Arrays.asList(LucciForm.CLIPS).indexOf(name);
            float seconds = m.clips.get(name).seconds();
            for (int q = 0; q <= 4; q++) {
                float span = ribbonSpan(m, clip, seconds * 20.0F * q / 4.0F);
                Check.that(span > rest * 0.6F, "the ribbon is there in " + name + " at " + q + "/4: " + span + " of " + rest);
            }
        }
        String form = Files.readString(SRC.resolve("lucci/LucciForm.java"));
        String fx = Files.readString(SRC.resolve("client/lucci/LucciFx.java"));
        Check.that(!form.contains("ribbonDue") && !form.contains("RIBBON_STILL") && !fx.contains("ribbonDue") && !fx.contains("emitUpTo")
            && !fx.contains("lucci/ribbon.png"), "never hidden, never grown in, never drawn as a copy of its own");
        Check.that(fx.contains("pose.skin(part, e.pos[which][i], e.nrm[which][i]); // the ribbon's links with the rest")
            && !fx.contains("if (part.name.startsWith(\"ribbon:\")) {\n                continue;"), "drawn with the body, every frame");
        Check.that(fx.contains("if (awakened) {\n            // black fire burning along the whole ribbon"), "its fire burns whenever the form is out");
        // its fire burns along the whole ribbon: points spread over every link, not gathered on the first ones
        int[] fire = LucciForm.ribbonFire(m);
        java.util.Set<Integer> burning = new java.util.HashSet<>();
        for (int s = 0; s + 1 < fire.length; s += 2) {
            Check.that(m.parts[fire[s]].name.startsWith("ribbon:") && fire[s + 1] >= 0 && fire[s + 1] < m.parts[fire[s]].quads.length / 4,
                "the fire burns on the ribbon itself");
            burning.add(fire[s]);
        }
        Check.that(fire.length / 2 == LucciForm.RIBBON_FIRE_POINTS && burning.size() >= Math.min(parts, LucciForm.RIBBON_FIRE_POINTS) * 3 / 4,
            "the ribbon burns along its whole length: " + burning.size() + " of " + parts + " links alight");
        for (int phase : new int[] {LucciForm.SHIFT, LucciForm.REVERT_HYBRID, LucciForm.REVERT_AWAKENED}) {
            for (float t = 0.0F; t <= 12.0F; t += 0.25F) {
                float g = LucciForm.grow(phase, t);
                Check.that(g == 0.0F || g == 1.0F, "a form never swells or shrinks: it is swapped at once inside the smoke");
            }
        }
        String art = Files.readString(SRC.resolve("lucci/FangArt.java"));
        Check.that(!art.contains("static void halo(") && !form.contains("HALO_") && !fx.contains("halo"), "no ring of flame round the head");
        DragonPose pose = new DragonPose(m);
        LucciForm.pose(m, pose, new LucciForm.Motion(), 0.5F);
        float top = -1.0E9F;
        float[] o = new float[3];
        pose.origin(m.bone("head"), o);
        float head = o[1];
        for (DragonModel.Part part : m.parts) {
            if (part.name.startsWith("ribbon:")) {
                float[] pos = new float[part.vertices() * 3];
                pose.skin(part, pos, new float[part.vertices() * 3]);
                for (int v = 1; v < pos.length; v += 3) {
                    top = Math.max(top, pos[v]);
                }
            }
        }
        Check.that(top > head, "the ribbon loops up over the head: " + top + " over " + head);
        // the transformation carries the awakened body's ribbon too, and its mane's bones by the names the fire looks for
        DragonModel awaken = read("awaken");
        int links = 0;
        for (DragonModel.Part part : awaken.parts) {
            links += part.name.startsWith("ribbon:") ? 1 : 0;
        }
        Check.that(links >= 40 && awaken.bone("a_swept_mane") >= 0 && awaken.bone("a_nape_flame") >= 0 && fx.contains("? \"a_\" : \"\""),
            "the awakening reveals the ribbon with the body, the mane's fire on its own bones: " + links);
    }

    /** How far the awakened form's ribbon spans (model units, the largest side of its box) {@code ticks} into {@code clip} (-1 at rest). */
    static float ribbonSpan(DragonModel m, int clip, float ticks) {
        DragonPose pose = new DragonPose(m);
        LucciForm.Motion mo = new LucciForm.Motion();
        if (clip >= 0) {
            mo.action = clip;
            mo.actionTicks = Math.max(0.0F, ticks - 0.01F);
            mo.actionWeight = 1.0F;
        }
        LucciForm.pose(m, pose, mo, 0.0F);
        float[] lo = {1.0E9F, 1.0E9F, 1.0E9F};
        float[] hi = {-1.0E9F, -1.0E9F, -1.0E9F};
        for (DragonModel.Part part : m.parts) {
            if (part.name.startsWith("ribbon:")) {
                float[] pos = new float[part.vertices() * 3];
                pose.skin(part, pos, new float[part.vertices() * 3]);
                for (int v = 0; v < pos.length; v++) {
                    lo[v % 3] = Math.min(lo[v % 3], pos[v]);
                    hi[v % 3] = Math.max(hi[v % 3], pos[v]);
                }
            }
        }
        return Math.max(hi[0] - lo[0], Math.max(hi[1] - lo[1], hi[2] - lo[2]));
    }

    /**
     * The awakened form's gallop: never under the upright gaits, begun and ended through its own transitions, each meeting the run's
     * cycle where it joins it (the clips' ends match), its guard lowered by its own clip; the idle's one-shots, each in both forms' kits.
     */
    static void gallop() throws Exception {
        DragonModel m = read("awakened");
        float[] g = new float[3];
        LucciForm.awakenedGait(0.3F, false, g);
        Check.that(g[2] == 0.0F && g[1] == 1.0F, "not galloping: the upright walk, never the run under it");
        LucciForm.awakenedGait(0.0F, true, g);
        Check.that(g[2] == 1.0F && g[0] == 0.0F && g[1] == 0.0F, "galloping: the run whole, even slowing to its stop");
        Check.that(LucciForm.GALLOP_OFF < LucciForm.GALLOP_ON, "a gap between starting and stopping, so it never flickers");
        Check.that(LucciForm.actionWeight(LucciForm.M1_1 + 3, 0.0F, true) == 1.0F && LucciForm.actionWeight(LucciForm.M1_1 + 3, 0.0F, false) < 1.0F,
            "the awakened form's clips cut to their first pose");
        String[] joints = {"hips", "torso", "head", "hand_r", "hand_l", "foot_r", "foot_l", "tail_3"};
        Check.that(close(m, LucciForm.RUN_START, LucciForm.ticks(LucciForm.RUN_START, true), LucciForm.RUN, 0.0F, joints),
            "run_start ends where the gallop's cycle begins");
        Check.that(close(m, LucciForm.RUN, LucciForm.ticks(LucciForm.RUN, true), LucciForm.RUN_STOP, 0.0F, joints),
            "the gallop's cycle ends where run_stop begins");
        Check.that(close(m, LucciForm.RUN_STOP, LucciForm.ticks(LucciForm.RUN_STOP, true), LucciForm.IDLE, 0.0F, joints),
            "run_stop ends in the idle's stance");
        Check.that(close(m, LucciForm.GUARD_IDLE, 0.0F, LucciForm.LOWER_GUARD, 0.0F, joints), "the guard is lowered from where it is held");
        String fx = Files.readString(SRC.resolve("client/lucci/LucciFx.java"));
        Check.that(fx.contains("e.transition = LucciForm.RUN_STOP;") && fx.contains("e.transition = LucciForm.RUN_START;")
            && fx.contains("e.action = LucciForm.LOWER_GUARD;"), "the client plays them");
        DragonModel hybrid = read("hybrid");
        for (int c : LucciForm.HYBRID_EXTRAS) {
            Check.that(hybrid.clips.containsKey(LucciForm.CLIPS[c]) && LucciForm.extra(c), "the hybrid's idle one-shot " + LucciForm.CLIPS[c]);
        }
        for (int c : LucciForm.AWAKENED_EXTRAS) {
            Check.that(m.clips.containsKey(LucciForm.CLIPS[c]) && LucciForm.extra(c), "the awakened idle one-shot " + LucciForm.CLIPS[c]);
        }
        Check.that(!LucciForm.extra(LucciForm.HIT_RECOIL) && !LucciForm.extra(LucciForm.M1_1), "a move or a flinch is never an idle one-shot");
    }

    /** Whether {@code joints} stand within a tenth of a block of each other at the end of one clip and the start of the next. */
    static boolean close(DragonModel m, int a, float at, int b, float bt, String[] joints) {
        float s = LucciForm.SCALE;
        for (String joint : joints) {
            float[] p = clipAt(m, a, at, joint);
            float[] q = clipAt(m, b, bt, joint);
            double d = Math.sqrt((p[0] - q[0]) * (p[0] - q[0]) + (p[1] - q[1]) * (p[1] - q[1]) + (p[2] - q[2]) * (p[2] - q[2])) * s;
            if (d > 0.1) {
                System.out.println("  " + LucciForm.CLIPS[a] + " to " + LucciForm.CLIPS[b] + ": " + joint + " " + d);
                return false;
            }
        }
        return true;
    }

    /** A bone's place (model units) {@code ticks} into {@code clip} as the game poses it (the gait clips on their cycle). */
    static float[] clipAt(DragonModel m, int clip, float ticks, String bone) {
        DragonPose pose = new DragonPose(m);
        LucciForm.Motion mo = new LucciForm.Motion();
        float seconds = Math.max(0.0F, ticks / 20.0F - 0.001F);
        if (clip == LucciForm.RUN || clip == LucciForm.WALK) {
            mo.gaits[0] = 0.0F;
            mo.gaits[clip] = 1.0F;
            mo.cycle = Math.min(0.9999F, seconds / m.clips.get(LucciForm.CLIPS[clip]).seconds());
            LucciForm.pose(m, pose, mo, 0.0F);
        } else if (clip == LucciForm.IDLE) {
            LucciForm.pose(m, pose, mo, seconds);
        } else {
            mo.action = clip;
            mo.actionTicks = Math.max(0.0F, ticks - 0.02F);
            mo.actionWeight = 1.0F;
            LucciForm.pose(m, pose, mo, 0.0F);
        }
        float[] o = new float[3];
        pose.origin(m.bone(bone), o);
        return o;
    }

    /** A bone's place (model units) {@code ticks} into {@code clip} of the awakened form. */
    static float[] at(DragonModel m, int clip, float ticks, String bone) {
        DragonPose pose = new DragonPose(m);
        LucciForm.Motion mo = new LucciForm.Motion();
        mo.action = clip;
        mo.actionTicks = ticks;
        mo.actionWeight = 1.0F;
        LucciForm.pose(m, pose, mo, 0.0F);
        float[] o = new float[3];
        pose.origin(m.bone(bone), o);
        return o;
    }

    /** The way a form faces in its model's frame along z (+1 or -1): where its jaw is from its head's pivot, standing at rest. */
    static float forward(DragonModel m) {
        float[] head = at(m, LucciForm.IDLE, 0.0F, "head");
        float[] jaw = at(m, LucciForm.IDLE, 0.0F, "jaw");
        Check.that(Math.abs(jaw[2] - head[2]) > 0.1F, "the jaw sits clear of the head's pivot, ahead of it");
        return Math.signum(jaw[2] - head[2]);
    }

    /**
     * The forms move the way they face (6.6.6 to 6.6.9 read the pack's clips the wrong way round: every blow went behind the back,
     * the knees bent the wrong way, the gallop leant back): the fingers, fists and kicks thrown ahead, the guard up in front, the gallop
     * leaning forward onto all fours.
     */
    static void facing() throws Exception {
        float s = LucciForm.SCALE;
        for (boolean awakened : new boolean[] {false, true}) {
            DragonModel m = read(awakened ? "awakened" : "hybrid");
            String form = awakened ? "the awakened form" : "the hybrid";
            float f = forward(m);
            float[] tip0 = at(m, LucciForm.FINGER_R, 0.0F, "index_tip_r");
            float[] tip = at(m, LucciForm.FINGER_R, LucciForm.fingerAt(awakened), "index_tip_r");
            Check.that(f * (tip[2] - tip0[2]) * s > 0.6F, form + "'s Finger Pistol thrust ahead: " + f * (tip[2] - tip0[2]) * s);
            for (String hand : new String[] {"hand_r", "hand_l"}) {
                float[] a = at(m, LucciForm.ROKUOGAN, 0.0F, hand);
                float[] b = at(m, LucciForm.ROKUOGAN, LucciForm.kingAt(awakened), hand);
                Check.that(f * (b[2] - a[2]) * s > 0.5F, form + "'s Six King Gun driven ahead (" + hand + "): " + f * (b[2] - a[2]) * s);
            }
            float[] foot0 = at(m, LucciForm.RANKYAKU_KICK, 0.0F, "foot_r");
            float[] foot = at(m, LucciForm.RANKYAKU_KICK, LucciForm.kickAt(awakened), "foot_r");
            Check.that(f * (foot[2] - foot0[2]) * s > 0.5F && foot[1] > foot0[1], form + "'s kick swung up ahead: "
                + f * (foot[2] - foot0[2]) * s);
            float[] torso = at(m, LucciForm.GUARD_IDLE, 10.0F, "torso");
            for (String hand : new String[] {"hand_r", "hand_l"}) {
                float[] h = at(m, LucciForm.GUARD_IDLE, 10.0F, hand);
                Check.that(f * (h[2] - torso[2]) * s > 0.3F, form + "'s guard up in front (" + hand + "): " + f * (h[2] - torso[2]) * s);
            }
            float[] standing = at(m, LucciForm.IDLE, 0.0F, "head");
            DragonPose pose = new DragonPose(m);
            LucciForm.Motion mo = new LucciForm.Motion();
            mo.gaits[0] = 0.0F;
            mo.gaits[2] = 1.0F;
            mo.cycle = 0.5F;
            LucciForm.pose(m, pose, mo, 0.0F);
            float[] head = new float[3];
            float[] hips = new float[3];
            pose.origin(m.bone("head"), head);
            pose.origin(m.bone("hips"), hips);
            Check.that(f * (head[2] - hips[2]) * s > 0.6F && head[1] < standing[1] - 1.0F, form + " gallops leaning forward onto all fours: "
                + f * (head[2] - hips[2]) * s + " ahead, " + (standing[1] - head[1]) + " lower");
            float[] level = looked(m, 0.0F);
            float[] down = looked(m, 30.0F);
            float[] up = looked(m, -30.0F);
            Check.that(down[1] < level[1] - 0.05F && up[1] > level[1] + 0.05F, form + "'s head follows the look: the jaw "
                + (down[1] - level[1]) + " looking down, " + (up[1] - level[1]) + " looking up");
        }
    }

    /** Where the jaw is from the head's pivot, standing, the look {@code pitch} degrees down. */
    static float[] looked(DragonModel m, float pitch) {
        DragonPose pose = new DragonPose(m);
        LucciForm.Motion mo = new LucciForm.Motion();
        mo.look = pitch;
        LucciForm.pose(m, pose, mo, 0.0F);
        float[] jaw = new float[3];
        float[] head = new float[3];
        pose.origin(m.bone("jaw"), jaw);
        pose.origin(m.bone("head"), head);
        return new float[] {jaw[0] - head[0], jaw[1] - head[1], jaw[2] - head[2]};
    }

    /** HexB1tDev's awakened kit: the chain, the holds, the cutscenes' beats inside their clips, the ultimate's path. */
    static void awakened() throws Exception {
        Check.that(AwakenedRules.click(-1, 0) == AwakenedRules.SIX_START && AwakenedRules.click(0, 2) == AwakenedRules.SIX_QUEUE
            && AwakenedRules.click(0, AwakenedRules.SIX_END[0] + 2) == AwakenedRules.SIX_NEXT
            && AwakenedRules.click(0, AwakenedRules.SIX_END[0] + AwakenedRules.SIX_WINDOW + 5) == AwakenedRules.SIX_START
            && AwakenedRules.click(4, AwakenedRules.SIX_END[4]) == AwakenedRules.SIX_NONE
            && AwakenedRules.click(4, AwakenedRules.SIX_END[4] + AwakenedRules.SIX_REST) == AwakenedRules.SIX_START, "Six Styles' chain");
        DragonModel m = read("awakened");
        for (int i = 0; i < 5; i++) {
            int clip = LucciForm.M1_1 + i;
            Check.that(AwakenedRules.SIX_AT[i] < AwakenedRules.SIX_END[i] && AwakenedRules.SIX_END[i] <= LucciForm.ticks(clip, true),
                "each blow lands within its clip: " + LucciForm.CLIPS[clip]);
            String hand = i % 2 == 0 ? "hand_r" : "hand_l";
            float[] rest = at(m, clip, 0.0F, hand);
            float[] hit = at(m, clip, AwakenedRules.SIX_AT[i], hand);
            float s = LucciForm.SCALE;
            float ahead = forward(m) * (hit[2] - rest[2]) * s;
            Check.that(ahead > 0.4F || (ahead > 0.0F && (hit[1] - rest[1]) * s > 0.6F), "the " + LucciForm.CLIPS[clip]
                + " hand is thrown out ahead at the hit: " + ahead + ", " + (hit[1] - rest[1]) * s);
        }
        Check.that(AwakenedRules.PISTOL_OPEN == LucciForm.ticks(LucciForm.X_START, true) && AwakenedRules.PISTOL_RELEASE == LucciForm.ticks(
            LucciForm.X_RELEASE, true) && AwakenedRules.PISTOL_FINAL_AT < AwakenedRules.PISTOL_RELEASE, "Finger Pistol's opening, loop and thrust");
        Check.that(AwakenedRules.DRIVE_LENGTH == LucciForm.ticks(LucciForm.INFINITY, true) && AwakenedRules.DEMISE_LENGTH == LucciForm.ticks(
            LucciForm.DEMISE, true), "the cutscenes as long as HexB1tDev's clips");
        int last = AwakenedRules.DRIVE_DASH;
        for (int[] beats : new int[][] {AwakenedRules.DRIVE_JABS, AwakenedRules.DRIVE_SIDES, {AwakenedRules.DRIVE_SLAM}}) {
            for (int b : beats) {
                Check.that(b > last && b < AwakenedRules.DRIVE_LENGTH, "Infinity Drive's beats in order within its clip: " + b);
                last = b;
            }
        }
        last = AwakenedRules.DEMISE_LAUNCH;
        for (int b : AwakenedRules.DEMISE_STRIKES) {
            Check.that(b > last && b < AwakenedRules.DEMISE_TOP, "the Sky Walk's blows in order before the top: " + b);
            float[] root = at(m, LucciForm.DEMISE, b, "root");
            Check.that(root[1] * LucciForm.SCALE > 1.2F, "the Sky Walk's blow at " + b + " is thrown in the air: " + root[1] * LucciForm.SCALE);
            last = b;
        }
        Check.that(AwakenedRules.DEMISE_TOP < AwakenedRules.DEMISE_DIVE && AwakenedRules.DEMISE_DIVE < AwakenedRules.DEMISE_IMPACT
            && AwakenedRules.DEMISE_IMPACT < AwakenedRules.DEMISE_HELD && AwakenedRules.DEMISE_HELD < AwakenedRules.DEMISE_LENGTH, "the ultimate's acts");
        Check.that(AwakenedRules.DEMISE_IMPACT < AwakenedRules.DEMISE_SHOCKS[0] && AwakenedRules.DEMISE_SHOCKS[AwakenedRules.DEMISE_SHOCKS.length
            - 1] < AwakenedRules.DEMISE_FLARE && AwakenedRules.DEMISE_FLARE <= AwakenedRules.DEMISE_BEAM_END && AwakenedRules.DEMISE_THROW
            < AwakenedRules.DEMISE_HELD && AwakenedRules.DEMISE_HELD < AwakenedRules.DEMISE_LAND, "the beam's shocks, its flare, the throw and the landing");
        // HexB1tDev's scene: the user high over the foe while the beam holds it, down again by the landing
        for (int t = AwakenedRules.DEMISE_DIVE; t <= AwakenedRules.DEMISE_FLARE; t += 4) {
            float[] root = at(m, LucciForm.DEMISE, t, "root");
            Check.that(root[1] * LucciForm.SCALE > 20.0F, "the user high in the sky as the beam fires at " + t + ": " + root[1] * LucciForm.SCALE);
        }
        float[] land = at(m, LucciForm.DEMISE, AwakenedRules.DEMISE_LAND + 2, "root");
        Check.that(Math.abs(land[1] * LucciForm.SCALE) < 0.3F, "down on the ground by the landing: " + land[1] * LucciForm.SCALE);
        // the one caught on the scene's track: taken where it stands, thrown high, shaken by each blow, driven into the ground in
        // front of the beam, thrown back after it; a cutscene's teleports, at most six blocks a tick (driven down by the beam)
        double[] prev = AwakenedRules.demiseHold(0);
        for (int t = 1; t <= AwakenedRules.DEMISE_LENGTH; t++) {
            double[] h = AwakenedRules.demiseHold(t);
            double step = Math.sqrt((h[0] - prev[0]) * (h[0] - prev[0]) + (h[1] - prev[1]) * (h[1] - prev[1]) + (h[2] - prev[2]) * (h[2] - prev[2]));
            Check.that(step < 6.5, "the one caught follows the scene at tick " + t + ": " + step);
            prev = h;
        }
        for (int b : AwakenedRules.DEMISE_STRIKES) {
            double[] h = AwakenedRules.demiseHold(b);
            float[] root = at(m, LucciForm.DEMISE, b, "root");
            Check.that(h[1] > 15.0 && Math.abs(root[1] * LucciForm.SCALE - (h[1] + 1.0)) < 8.0, "the foe high in the sky by the user for the blow at "
                + b + ": " + h[1] + ", " + root[1] * LucciForm.SCALE);
        }
        Check.that(AwakenedRules.demiseHold(AwakenedRules.DEMISE_IMPACT)[1] == 0.0 && Math.abs(AwakenedRules.demiseHold(0)[0] - AwakenedRules.STAND)
            < 0.05 && Math.abs(AwakenedRules.demiseHold(0)[1]) < 0.05, "taken where it stands, driven into the ground: " + AwakenedRules.demiseHold(0)[0]);
        double[] thrown = AwakenedRules.demiseHold(AwakenedRules.DEMISE_HELD);
        Check.that(thrown[0] > AwakenedRules.STAND + 2.5 && thrown[1] < 0.3, "thrown back out of the crater: " + thrown[0] + ", " + thrown[1]);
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
            FangArt.fang(sink, 0, 1.5, 4 + age, 0, 0, 1, -1, 0, 0, LucciRules.RAKE_WIDTH, age, 0.0, false, true, true, 3);
            FangArt.fang(sink, 0, 1.5, 4 + age, 0, 0, 1, -0.8, 0.6, 0, LucciRules.CROSS_WIDTH, age, 0.0, true, false, false, 4);
            FangArt.king(sink, 0, 2, 1, 0, 0, 1, LucciRules.ROKU_REACH, LucciRules.ROKU_HALF, age, false, 5); // the hybrid's alone: never in black fire
            FangArt.slip(sink, 1, 0, 0, LucciRules.AWAKENED_HEIGHT, 1, 0, age, FangArt.VIOLET, 7);
            FangArt.quake(sink, 0, 0, 5, LucciRules.TEKKAI_RADIUS, 0x7FB238, age, FangArt.STEEL, 8);
            FangArt.rend(sink, 0, 1.5, 5, 0, 0, 1, 1.0, 1.0, age, FangArt.AMBER, 9);
            FangArt.flurry(sink, 0, 1.8, 1, 0, 0, 1, LucciRules.BARRAGE_REACH, false, age, FangArt.STEEL, 10);
            FangArt.sweep(sink, 0, 1.4, 3, 0, 1, LucciRules.WHEEL_REACH, FangArt.fan(5), 1, true, age, FangArt.AMBER, 11);
            FangArt.meet(sink, 0, 1.4, 14, 0, 0, 1, LucciRules.CROSS_TILT, LucciRules.CROSS_BURST, age, FangArt.STEEL, 18);
            FangArt.ward(sink, 0, 1.4, 3, 0, 0, 1, age, FangArt.AMBER, 12);
            FangArt.burst(sink, 0, 0, 3, 0, 1, age, FangArt.STEEL, 13);
            FangArt.launch(sink, 0, 1, 3, 0, 0, 1, LucciRules.RAKE_WIDTH, age, FangArt.STEEL, 14);
            FangArt.cut(sink, 0, 1, 5, 0, 0, 1, 1, 0, 0, age, FangArt.STEEL, 15);
            FangArt.ring(sink, 0, 1, 5, 0, 0, 1, 1.3, age, FangArt.STEEL, 16);
            FangArt.pierce(sink, 0, 1, 5, 0, 0, 1, 1.0, age, FangArt.AMBER, 17);
            peak = Math.max(peak, count[0]);
        }
        // the awakened kit: each effect within the budget on its own, and the busiest moment of the ultimate (the beam over the ground
        // it has struck and a shock running out from it) together
        long most = 0;
        long ult = 0;
        for (int k = 0; k < 13; k++) {
            for (double age = 0.0; age <= 80.0; age += 0.5) {
                count[0] = 0;
                switch (k) {
                    case 0 -> FangArt.six(sink, 0, 1.6, 6, 0, 0, 1, 4, age, 1);
                    case 1 -> FangArt.jab(sink, 0, 1.6, 6, 0, 0, 1, age, 2);
                    case 2 -> FangArt.lance(sink, 0, 1.6, 6, 0, 0, 1, age, 3);
                    case 3 -> FangArt.blast(sink, 0, 1.4, 6, AwakenedRules.SONIC_RADIUS, age, 4);
                    case 4 -> FangArt.sonic(sink, 0, 1.6, 6 + age, 0, 0, 1, 1, 0, 0, AwakenedRules.SONIC_WIDTH, age * AwakenedRules.SONIC_SPEED, age,
                        0.0, 5);
                    case 5 -> FangArt.doom(sink, 0, 1.2, 6, 0, 1, age, 6);
                    case 6 -> DemiseArt.launch(sink, 0, 1.2, 6, age, 7);
                    case 7 -> DemiseArt.finale(sink, 0, 0, 8, age, 9);
                    case 9 -> FangArt.kick(sink, 0, 1.4, 6, 0, 0, 1, age, 10);
                    case 10 -> FangArt.dash(sink, 0, 1.6, -9, 0, 1.6, 6, age, 11);
                    case 11 -> FangArt.cross(sink, 0, 1.4, 6, 0, 0, 1, 1.6, age, 12);
                    case 12 -> FangArt.crash(sink, 0, 1.4, 6, age, 13);
                    default -> {
                        // the beam's busiest: the beam itself, its foot struck, a shock running out
                        DemiseArt.beam(sink, 0, 28, 8, 0, 0, 8, DemiseArt.BEAM * 1.4, age * 0.1, 1.0, age, 9);
                        DemiseArt.impact(sink, 0, 0, 8, age, 9);
                        DemiseArt.shock(sink, 0, 0.1, 8, 1.0 + age * 0.05, 0.08, 1.0, 9);
                        DemiseArt.flare(sink, 0, 1, 8, 3.6, DemiseArt.RED, 0.9);
                    }
                }
                if (k != 8) {
                    most = Math.max(most, count[0]);
                } else {
                    ult = Math.max(ult, count[0]);
                }
            }
        }
        Check.that(most > 500 && most < 9000, "each of the awakened kit's effects within the budget: " + most + " quads at most");
        Check.that(ult < 14000, "the ultimate's busiest moment within the budget: " + ult + " quads");
        FireMesh.palette(FireMesh.BAND);
        Check.that(finite[0], "every effect's geometry finite");
        // every one of the human's and the hybrid's effects drawn at once, which no fight does: within what any fruit's whole scene is held to
        Check.that(peak > 100 && peak < 16000, "the leopard's effects at once within the budget: " + peak + " quads");
        count[0] = 0;
        FangArt.king(sink, 0, 0, 0, 0, 0, 1, 6, 30, FangArt.KING_LIFE + 1, false, 1);
        FangArt.fang(sink, 0, 0, 0, 0, 0, 1, -1, 0, 0, 4, 3, 1.0, false, true, false, 1);
        FangArt.rend(sink, 0, 0, 0, 0, 0, 1, 1.0, 1.0, FangArt.REND_LIFE + 1, FangArt.AMBER, 1);
        FangArt.pierce(sink, 0, 0, 0, 0, 0, 1, 1.0, FangArt.PIERCE_LIFE + 1, FangArt.AMBER, 1);
        FangArt.flurry(sink, 0, 0, 0, 0, 0, 1, 4, false, FangArt.FLURRY_LIFE + 1, FangArt.STEEL, 1);
        FangArt.sweep(sink, 0, 0, 0, 0, 1, 2.7, 0.3, 1, true, FangArt.SWEEP_LIFE + 1, FangArt.AMBER, 1);
        FangArt.meet(sink, 0, 0, 0, 0, 0, 1, 38, 4, FangArt.MEET_LIFE + 1, FangArt.STEEL, 1);
        FangArt.boom(sink, 0, 0, 0, 3, 21, 20, FangArt.VIOLET, true, 1);
        FangArt.ward(sink, 0, 0, 0, 0, 0, 1, FangArt.WARD_LIFE + 1, FangArt.AMBER, 1);
        FangArt.ring(sink, 0, 0, 0, 0, 0, 1, 1.0, FangArt.RING_LIFE + 1, FangArt.STEEL, 1);
        FangArt.burst(sink, 0, 0, 0, 0, 1, FangArt.BURST_LIFE + 1, FangArt.STEEL, 1);
        FangArt.launch(sink, 0, 0, 0, 0, 0, 1, 4, FangArt.LAUNCH_LIFE + 1, FangArt.STEEL, 1);
        FangArt.slip(sink, 0, 0, 0, 2, 1, 0, FangArt.SLIP_LIFE + 1, FangArt.STEEL, 1);
        FangArt.quake(sink, 0, 0, 0, 3, 0x7FB238, FangArt.QUAKE_LIFE + 1, FangArt.STEEL, 1);
        FangArt.cut(sink, 0, 0, 0, 0, 0, 1, 1, 0, 0, FangArt.CUT_LIFE + 1, FangArt.STEEL, 1);
        FangArt.lance(sink, 0, 0, 0, 0, 0, 1, FangArt.LANCE_LIFE + 1, 1);
        FangArt.jab(sink, 0, 0, 0, 0, 0, 1, FangArt.PIERCE_LIFE + 1, 1);
        FangArt.kick(sink, 0, 0, 0, 0, 0, 1, FangArt.KICK_LIFE + 1, 1);
        FangArt.dash(sink, 0, 0, 0, 0, 0, 5, FangArt.DASH_LIFE + 1, 1);
        FangArt.cross(sink, 0, 0, 0, 0, 0, 1, 1.6, FangArt.REND_LIFE + 1, 1);
        FangArt.crash(sink, 0, 0, 0, FangArt.CRASH_LIFE + 1, 1);
        FangArt.six(sink, 0, 0, 0, 0, 0, 1, 4, FangArt.SIX_LIFE + 1, 1);
        FangArt.blast(sink, 0, 0, 0, 3, FangArt.BLAST_LIFE + 1, 1);
        FangArt.doom(sink, 0, 0, 0, 0, 1, FangArt.DOOM_LIFE + 1, 1);
        DemiseArt.finale(sink, 0, 0, 0, DemiseArt.FINALE_LIFE + 1, 1);
        DemiseArt.impact(sink, 0, 0, 0, DemiseArt.IMPACT_LIFE + 1, 1);
        DemiseArt.launch(sink, 0, 0, 0, DemiseArt.LAUNCH_LIFE + 1, 1);
        DemiseArt.hit(sink, 0, 0, 0, 0, 0, 1, DemiseArt.HIT_LIFE + 1, 1);
        DemiseArt.step(sink, 0, 0, 0, DemiseArt.STEP_LIFE + 1, 1);
        Check.that(count[0] == 0, "nothing drawn past an effect's life");
    }

    /** What the moves take hold of is where the clips have the hands and the feet, and nothing holds its user up in the air. */
    static void holds() throws Exception {
        // the pounce: seized low in front, raised over the head, driven down with the paws by the slam
        double top = 0.0;
        double[] was = LucciScene.grip(false, LucciForm.POUNCE_GRAB_SLAM, 0);
        for (int t = 0; t <= LucciForm.SLAM_AT; t++) {
            double[] g = LucciScene.grip(false, LucciForm.POUNCE_GRAB_SLAM, t);
            Check.that(g[0] > 0.7 && Math.abs(g[2]) < 0.4, "the one seized is between the paws, in front, at " + t + ": " + g[0] + ", " + g[2]);
            Check.that(Math.abs(g[1] - was[1]) < 1.0, "carried, never jumped, at " + t);
            top = Math.max(top, g[1]);
            was = g;
        }
        Check.that(top > 2.0 && was[1] < 1.1, "raised and driven down: " + top + " to " + was[1]);
        for (int i = 0; i < LucciForm.HYBRID_KICKS.length; i++) {
            double[] f = LucciScene.foot(false, LucciForm.KICK_BARRAGE, Math.round(LucciForm.HYBRID_KICKS[i] * 20.0F));
            Check.that(f[1] > 0.7 && f[0] > 0.7, "Fang Wheel's kick " + i + " goes off a raised foot: " + f[1] + " up, " + f[0] + " ahead");
        }
        Check.that(FangArt.fan(5) == 0.0 && FangArt.fan(0) == -FangArt.fan(1) && FangArt.fan(2) == -FangArt.fan(3), "its fangs fanned to both sides, the last straight on");
        double chest = LucciScene.bone(true, LucciForm.X_HOLD, LucciScene.HAND_R, 5, true)[1];
        Check.that(Math.abs(chest - AwakenedRules.FISTS) < 0.9, "who is held on the awakened fists is held where they strike: " + chest);
        // Infinity Drive: on the fists, up with the leap, down with the slam
        for (double tall : new double[] {0.9, 1.8, 3.2}) {
            double h = AwakenedRules.driveHold(0, tall);
            for (double t = 0.5; t <= AwakenedRules.DRIVE_LENGTH; t += 0.5) {
                double n = AwakenedRules.driveHold(t, tall);
                Check.that(n >= 0.0 && Math.abs(n - h) < 1.4, "the one caught is carried, never jumped, at " + t + ": " + (n - h));
                h = n;
            }
            Check.that(AwakenedRules.driveHold(AwakenedRules.DRIVE_DASH, tall) == 0.0 && AwakenedRules.driveHold(AwakenedRules.DRIVE_SLAM, tall) == 0.0,
                "it stands where it was met and ends in the ground");
        }
        for (int at : AwakenedRules.DRIVE_SIDES) {
            double body = AwakenedRules.driveHold(at, 1.8) + 0.9;
            double hips = LucciScene.bone(true, LucciForm.INFINITY, "hips", at, false)[1];
            Check.that(body > hips - 0.5 && body < hips + 2.5, "the blows from every side meet it in the air by the leopard at " + at + ": " + body + ", hips " + hips);
        }
        Check.that(AwakenedRules.lifted(2.5, 1.8) > 1.5 && AwakenedRules.lifted(2.5, 8.0) == 0.1, "a giant is not held under the ground");
        Check.that(AwakenedRules.stepIn(2.0) == 0.0 && AwakenedRules.stepIn(5.5) == AwakenedRules.SIX_STEP && AwakenedRules.stepIn(9.0) == 0.0,
            "a blow steps in on a foe just out of reach, never on one far off");
        // Cross Cut: the first blade still hangs where it was aimed when the second comes through it
        for (double far : new double[] {0.0, 5.0, 11.3, 22.0, 60.0}) {
            double d = LucciRules.crossing(far);
            Check.that(d >= LucciRules.CROSS_NEAREST && d <= LucciRules.CROSS_RANGE, "they cross within reach, never in the user's face: " + d);
            int flight = LucciRules.flight(d);
            Check.that(LucciRules.CROSS_FIRST + flight + LucciRules.crossHang(d) == LucciRules.CROSS_SECOND + flight, "the two end together at " + d);
        }
        String moves = Files.readString(SRC.resolve("server/LucciMoves.java"));
        String awake = Files.readString(SRC.resolve("server/AwakenedMoves.java"));
        Check.that(!(moves + awake).matches("(?s).*Math\\.min\\([a-z.()_0-9]*f_82480_, 0\\.0\\).*") && moves.contains("Carry.along(")
            && awake.contains("Carry.along("), "no rush, skid or walk of it holds its user up over a drop");
        for (String src : new String[] {moves, awake, Files.readString(SRC.resolve("server/LucciServer.java"))}) {
            Check.that(!src.contains("FightSounds") && !src.contains("\"piece.iron") && !src.contains("\"piece.supa") && !src.contains("\"piece.wild"),
                "every sound of the leopard is its own");
        }
        Check.that(moves.contains("AlloMoves.close(player, at)") && moves.contains("ground == null ? 1 : 0"), "a stomp in the air breaks no ground");
        String art = Files.readString(SRC.resolve("lucci/FangArt.java"));
        Check.that(!art.contains("void coil(") && !art.contains("void tongue(") && !art.contains("FireMesh.ring("), "no hoops, coils or strings of fire");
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
        Check.that(fx.contains("FangArt.fang(") && !fx.contains("SixArt."), "its blades are its own, never the Six Powers'");
        Check.that(fx.contains("case DEMISE -> UshiArt.ring(") && fx.contains("AwakenedFx.demise(m.user())"),
            "Heaven's Demise keeps its own rings while every other blow is the leopard's");
        String awake = Files.readString(SRC.resolve("server/AwakenedMoves.java"));
        Check.that(awake.contains("BossGuard.immovable(body)") && awake.contains("CrowdControl.allow(") && awake.contains("Pins.pin(")
            && awake.contains("ConquerorAura.exploded(") && awake.contains("ItoMoves.lightning(") && !awake.contains("piece.client."),
            "the awakened kit: the guard at every hold, the one caught pinned, the Conqueror's lightning, no client class");
        Check.that(awake.contains("No target in range"), "Infinity Drive and Heaven's Demise need a foe in sight");
        String gate = Files.readString(SRC.resolve("server/CombatActions.java"));
        Check.that(gate.contains("Pins.pinned(player, now)") && gate.contains("Pins.pinned(player, now(player))"),
            "one caught in a cutscene uses no power and no style");
        Check.that(com.hexhaki.piece.server.AwakenedMoves.AWAKE >= 793 && com.hexhaki.piece.server.AwakenedMoves.SCENE < 800,
            "the awakened kit's messages within 780 to 799");
        String afx = Files.readString(SRC.resolve("client/lucci/AwakenedFx.java"));
        Check.that(afx.contains("AwakenedArt.trail(") && afx.contains("CameraType.THIRD_PERSON_BACK") && fx.contains("AwakenedFx.accept("),
            "the cutscenes filmed in the third person, their trails drawn off the clip");
        Check.that(afx.contains("AwakenedMoves.WALL && !demise(m.user()) ? CRASH") && afx.contains("AwakenedArt.wall(") && afx.contains("AwakenedArt.flash("),
            "Heaven's Demise's ground and its blows keep their own look");
        for (String move : new String[] {"six", "jab", "lance", "kick", "sonic", "blast", "dash", "cross", "doom", "crash", "flurry", "sweep"}) {
            Check.that(afx.contains("FangArt." + move + "("), "the kit draws " + move);
        }
        Check.that(moves.contains("AwakenedMoves.FLURRY") && moves.contains("AwakenedMoves.SWEEP"), "Leopard Barrage's fists and Fang Wheel's kicks are seen");
        String mode = Files.readString(SRC.resolve("client/CombatMode.java"));
        Check.that(mode.contains("LucciFx.selfPhase() != com.hexhaki.piece.lucci.LucciForm.HUMAN") && mode.contains("UshiFx.selfHybrid()"),
            "in any fruit's form the style tab is locked");
        String build = Files.readString(Path.of("build.py"));
        Check.that(build.contains("EXPECTED_NEKO_SHA256") && build.contains("LucciForm") == false && build.contains("NekoKit|NekoMoves")
            == false && build.contains("Neko(Kit|Moves|Server|Fx|Client)"), "the build bans only the old Leopard's remains");
    }

    /**
     * Every cutscene's camera (the leopard's Infinity Drive and Heaven's Demise, the phoenix's Majestic Kick in both forms, Galaxy Impact)
     * placed by DragonCamera.shot: its line back drawn from open air above what it looks at, and lifted out of any block it would stand in,
     * so a target driven into the ground never takes the camera under it.
     */
    static void cutsceneCameras() throws Exception {
        String cam = Files.readString(SRC.resolve("client/dragon/DragonCamera.java"));
        Check.that(cam.contains("return air(entity, clip(entity, air(entity, look), cam));"), "the shot's line drawn from open air, the camera lifted out");
        for (String file : new String[] {"client/lucci/AwakenedFx.java", "client/phoenix/PhoenixFx.java", "client/ironfist/GalaxyFx.java"}) {
            String src = Files.readString(SRC.resolve(file));
            Check.that(src.contains("DragonCamera.shot(") && !src.matches("(?s).*DragonCamera\\.clip\\([a-zA-Z_.0-9]+, (f|s|shot)\\[1\\].*"),
                file + ": its cutscene camera kept out of the ground");
        }
    }
}
