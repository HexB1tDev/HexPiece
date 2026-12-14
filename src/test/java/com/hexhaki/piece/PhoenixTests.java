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

import com.hexhaki.piece.itsumade.ItsuFlight;
import com.hexhaki.piece.phoenix.PhoenixFlight;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 6.1.5, the Phoenix reworked: its flight an elytra's taken loosely (phoenix/PhoenixFlight: momentum, glides, dives and climbs, an air
 * brake, hanging once slow), the fastest and most agile of the flying Zoans, the winged human at a share of it; cooldowns in the Gura
 * fruit's range.
 */
public final class PhoenixTests {
    private PhoenixTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        flight();
        moves();
        Check.done("PhoenixTests");
    }

    static void flight() {
        double s = 0.0;
        int ticks = 0;
        while (s < PhoenixFlight.CRUISE * 0.95 && ticks < 200) {
            s = PhoenixFlight.speed(s, true, false, false, 0.0);
            ticks++;
        }
        Check.that(ticks <= 30, "flapping level, it reaches its cruise within a second and a half: " + ticks + " ticks");
        double surge = s;
        for (int i = 0; i < 60; i++) {
            surge = PhoenixFlight.speed(surge, true, true, false, 0.0);
        }
        Check.that(surge > PhoenixFlight.SURGE * 0.9, "sprinting it surges: " + surge);
        double dive = surge;
        for (int i = 0; i < 60; i++) {
            dive = PhoenixFlight.speed(dive, true, true, false, 0.9);
        }
        Check.that(dive > surge + 0.3 && dive <= PhoenixFlight.MOST + 1.0E-9, "a dive builds speed to its most: " + dive);
        // let go: it glides on, slowly
        double glide = dive;
        for (int i = 0; i < 20; i++) {
            glide = PhoenixFlight.speed(glide, false, false, false, 0.0);
        }
        Check.that(glide > dive * 0.6, "let go, it glides on its momentum (a second later still " + glide + ")");
        // a glide downward keeps or builds its speed, a glide upward bleeds it into a hang
        double down = 1.0;
        double up = 1.0;
        for (int i = 0; i < 40; i++) {
            down = PhoenixFlight.speed(down, false, false, false, 0.5);
            up = PhoenixFlight.speed(up, false, false, false, -0.6);
        }
        Check.that(down >= 1.0 && up == 0.0, "gliding down holds speed (" + down + "), gliding up spends it to a hang");
        // the air brake
        double brake = PhoenixFlight.SURGE;
        int stop = 0;
        while (brake > 0.0 && stop < 100) {
            brake = PhoenixFlight.speed(brake, false, false, true, 0.0);
            stop++;
        }
        Check.that(stop <= 16, "the sneak's air brake brings a surge to a hang in under a second: " + stop + " ticks");
        Check.that(PhoenixFlight.MOST * PhoenixFlight.HALF < PhoenixFlight.MOST && PhoenixFlight.HALF >= 0.6, "the winged human a share of it");
        // the fastest and quickest of the flying Zoans
        Check.that(PhoenixFlight.CRUISE > ItsuFlight.CRUISE && PhoenixFlight.SURGE > ItsuFlight.SURGE && PhoenixFlight.TURN > ItsuFlight.TURN,
            "faster and more agile than the Itsumade");
        Check.that(PhoenixFlight.MOST <= 2.3, "its top speed held for chunk loading");
        double[] h = {0.0, 0.0, 1.0};
        int turn = 0;
        while (h[0] < Math.sin(Math.toRadians(80.0)) && turn < 100) {
            PhoenixFlight.heading(h, 1.0, 0.0, 0.0);
            turn++;
        }
        Check.that(turn >= 3 && turn <= 14, "a quarter turn in " + turn + " ticks (agile, never instant)");
    }

    static void moves() throws Exception {
        String src = Files.readString(Path.of(SRC + "server/PhoenixMoves.java"));
        Matcher m = Pattern.compile("static final int (\\w+)_COOL = (\\d+);").matcher(src);
        int n = 0;
        while (m.find()) {
            int ticks = Integer.parseInt(m.group(2));
            Check.that(ticks <= 200, m.group(1) + ": its cooldown " + ticks / 20.0 + " s, in the Gura fruit's range");
            n++;
        }
        Check.that(n >= 7, "every Phoenix cooldown checked (" + n + ")");
        String wings = Files.readString(Path.of(SRC + "client/phoenix/PhoenixWingsClient.java"));
        Check.that(wings.contains("value = Dist.CLIENT") && wings.contains("PhoenixFlight.speed(") && wings.contains("PhoenixFlight.HALF")
            && wings.contains("handsOff"), "one's own phoenix and winged human flown by PhoenixFlight, hands off while a move drives it");
    }
}
