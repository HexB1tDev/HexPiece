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

import com.hexhaki.piece.server.HieKit;
import com.hexhaki.piece.server.HieMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 6.1.6, the Ice fruit reworked: the Ice Saber gone for good and the Ice Glove in its place (N); Ice Road a held skate on real ice that
 * freezes under the skates; Ice Age's freezing wind; every block of ice the fruit lays put back as it was; cooldowns in the Gura fruit's
 * range.
 */
public final class HieTests {
    private HieTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        saberGone();
        glove();
        road();
        ice();
        Check.done("HieTests");
    }

    /** No trace of the Ice Saber: no move, no clip, no art, no message. */
    static void saberGone() throws Exception {
        for (String f : new String[] {"server/HieKit.java", "server/HieMoves.java", "hie/HieArt.java", "client/hie/HieFx.java",
            "client/hie/HieClient.java", "server/FruitEnergy.java", "style/HandMoves.java", "server/HieFreeze.java"}) {
            String src = Files.readString(Path.of(SRC + f));
            Check.that(!src.contains("hie_saber") && !src.contains("SABER_ON") && !src.contains("saberUntil") && !src.contains("HieArt.saber")
                && !src.contains("Ice Saber\", \"[N]"), f + ": the Ice Saber gone");
        }
        for (String clip : new String[] {"hie_saber_draw", "hie_saber_cut_1", "hie_saber_cut_2"}) {
            Check.that(!Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json")), clip + " removed");
        }
    }

    static void glove() throws Exception {
        Check.that(HieKit.GLOVE.name().equals("Ice Glove") && HieKit.MOVES.contains(HieKit.GLOVE), "the Ice Glove is the fruit's N");
        Check.that(HieMoves.GLOVE_AT <= 8, "the Glove's blow lands within 0.4 s of the key: " + HieMoves.GLOVE_AT);
        Check.that(HieMoves.GLOVE_REACH >= 4.0 && HieMoves.GLOVE_BLAST >= 8.0, "it reaches the one in front, its cone further");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/hie_glove.json"))
            && com.hexhaki.piece.style.HandMoves.moves("hie_glove"), "its clip and its first-person hand move");
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Check.that(moves.contains("HieFreeze.freeze(player, struck, GLOVE_HOLD") && moves.contains("ConquerorAura.mixed(player, hand"),
            "the one struck frozen solid; the Conqueror's lightning out of the blow");
        String energy = Files.readString(Path.of(SRC + "server/FruitEnergy.java"));
        Check.that(energy.contains("{\"hie_glove\", \"20\"}"), "its energy");
    }

    /** Ice Road held: skated while B is held, the ice laid under the skates, the punch at its end; nothing shot along the ground. */
    static void road() throws Exception {
        Check.that(HieKit.ICE_ROAD.key().contains("hold"), "Ice Road is a held move");
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Check.that(moves.contains("static void skateTick(") && moves.contains("static void skateEnd(")
            && moves.contains("slot == HieKit.ICE_ROAD.slot() && s.skateFrom >= 0"), "skated while held, the fist driven in when let go");
        Check.that(HieMoves.SKATE_SPEED >= 0.8 && HieMoves.SKATE_SPEED <= 1.6 && HieMoves.SKATE_MOST >= 40, "a fast skate, a few seconds long");
        String fx = Files.readString(Path.of(SRC + "client/hie/HieFx.java"));
        Check.that(!fx.contains("ROADS") && fx.contains("HieArt.skate(") && fx.contains("static void skate("),
            "no road drawn shooting out along the ground; the skater's wind drawn where it is; its own client carries it");
    }

    /** Every block of ice the fruit lays goes back as it was, after a while (server/Scars); Ice Age has its freezing wind. */
    static void ice() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/HieMoves.java"));
        Matcher m = Pattern.compile("freezeColumn\\(player, [^;]*\\);").matcher(moves);
        int n = 0;
        while (m.find()) {
            Check.that(m.group().contains("GROUND_BACK"), "laid ice goes back: " + m.group());
            n++;
        }
        Check.that(n >= 2, "Ice Age's ground and the road's both go back (" + n + ")");
        Check.that(HieMoves.GROUND_BACK > 0 && HieMoves.GROUND_BACK <= 200, "the ice melts back after a while: " + HieMoves.GROUND_BACK / 20.0 + " s");
        Check.that(Files.readString(Path.of(SRC + "client/hie/HieFx.java")).contains("HieArt.ageWind("), "Ice Age's freezing wind drawn");
        Matcher c = Pattern.compile("cool\\(player, HieKit\\.(\\w+), (\\d+)\\)").matcher(moves);
        int k = 0;
        while (c.find()) {
            int ticks = Integer.parseInt(c.group(2));
            Check.that(ticks <= 200, c.group(1) + ": its cooldown " + ticks / 20.0 + " s");
            k++;
        }
        Check.that(k >= 6, "every cooldown checked (" + k + ")");
        // the Ice Ball holds whoever it closes on for the ball's whole life: never shortened, never broken by blows from others
        String freeze = Files.readString(Path.of(SRC + "server/HieFreeze.java"));
        Check.that(freeze.contains("if (ball) {") && freeze.contains("if (!CrowdControl.allow(body, owner, ticks)) {"),
            "an Ice Ball's hold is all or nothing on the ladder, never cut short inside a ball still standing");
        Check.that(freeze.contains("if (hold.taken >= BREAKS && !hold.ball) {"), "an Ice Ball's crystal is not broken by blows: it stands its life");
        Check.that(moves.contains("HieFreeze.freeze(player, body, BALL_HOLD, true);"), "the ball's hold lasts as long as the ball");
    }
}
