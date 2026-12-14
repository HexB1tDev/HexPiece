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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 6.1.4, the Itsumade reimagined (docs/handoff/yokai-plan.md): its flight a heavy sky predator's (itsumade/ItsuFlight), every move
 * answering at once (a tap fires the beams), its cooldowns in the Gura fruit's range, and nothing drawn along the ground.
 */
public final class ItsuTests {
    private ItsuTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        flight();
        moves();
        Check.done("ItsuTests");
    }

    /** The flight's curve: cruise and surge reached, a dive builds speed to its most, a climb spends it, letting go coasts to a hover. */
    static void flight() {
        double s = 0.0;
        int ticks = 0;
        while (s < ItsuFlight.CRUISE * 0.95 && ticks < 200) {
            s = ItsuFlight.speed(s, true, false, 0.0);
            ticks++;
        }
        Check.that(ticks <= 40, "level and driven, it reaches its cruise within two seconds: " + ticks + " ticks");
        Check.that(ItsuFlight.CRUISE > 0.6 && ItsuFlight.CRUISE < 1.0, "its cruise outruns the old creative flight (0.06, about 0.6 a tick)");
        double surge = s;
        for (int i = 0; i < 60; i++) {
            surge = ItsuFlight.speed(surge, true, true, 0.0);
        }
        Check.that(surge > ItsuFlight.SURGE * 0.9 && surge <= ItsuFlight.SURGE + 1.0E-9, "sprinting it surges: " + surge);
        double dive = surge;
        for (int i = 0; i < 60; i++) {
            dive = ItsuFlight.speed(dive, true, true, 0.8);
        }
        Check.that(dive > surge + 0.3 && dive <= ItsuFlight.MOST + 1.0E-9, "a dive builds speed to its most: " + dive);
        double climb = dive;
        for (int i = 0; i < 20; i++) {
            climb = ItsuFlight.speed(climb, true, false, -0.8);
        }
        Check.that(climb < dive - 0.4 && climb >= ItsuFlight.LEAST, "a climb trades the speed back: " + climb);
        double coast = climb;
        for (int i = 0; i < 40; i++) {
            coast = ItsuFlight.speed(coast, false, false, 0.0);
        }
        Check.that(coast < 0.05, "let go, it coasts down to a hover: " + coast);
        Check.that(ItsuFlight.MOST <= 2.0, "its top speed is held under 2 blocks a tick (chunk loading)");
        // the heading: a quarter turn swings round over several ticks (wide arcs), never in one
        double[] h = {0.0, 0.0, 1.0};
        ItsuFlight.heading(h, 1.0, 0.0, 0.0);
        Check.that(h[0] > 0.05 && h[0] < 0.3, "one tick turns it only a little toward the look: " + h[0]);
        int turn = 1;
        while (h[0] < Math.sin(Math.toRadians(80.0)) && turn < 100) {
            ItsuFlight.heading(h, 1.0, 0.0, 0.0);
            turn++;
        }
        Check.that(turn >= 6 && turn <= 24, "a quarter turn takes " + turn + " ticks (heavy, sweeping)");
        Check.near(h[0] * h[0] + h[1] * h[1] + h[2] * h[2], 1.0, 1.0E-9, "the heading stays a unit");
    }

    /** Cooldowns in the Gura fruit's range, the beams fired by a tap, no fire left along the ground. */
    static void moves() throws Exception {
        String form = Files.readString(Path.of(SRC + "server/ItsuMoves.java"));
        String human = Files.readString(Path.of(SRC + "server/ItsuSaint.java"));
        Matcher m = Pattern.compile("static final int (\\w+)_COOL = (\\d+);").matcher(form + human);
        int n = 0;
        while (m.find()) {
            int ticks = Integer.parseInt(m.group(2));
            boolean long_ = m.group(1).equals("REBIRTH") || m.group(1).equals("DEATH") || m.group(1).equals("PRESENCE");
            Check.that(ticks <= (long_ ? 600 : 240), m.group(1) + ": its cooldown " + ticks / 20.0 + " s");
            n++;
        }
        Check.that(n >= 10, "every move's cooldown checked (" + n + ")");
        Check.that(form.contains("Math.max(held, BEAM_LEAST)") && human.contains("Math.max(held, BLAST_LEAST)"),
            "a tap fires the beam and the blast at once (never thrown away)");
        String uo = Files.readString(Path.of(SRC + "server/UoMoves.java"));
        String fx = Files.readString(Path.of(SRC + "client/itsumade/ItsuFx.java"));
        Check.that(!form.contains("GROUND_FIRE") && !form.contains("groundFire") && !uo.contains("groundFire") && !fx.contains("GROUND_FIRE"),
            "Calamity Sweep leaves nothing along the ground");
        String kit = Files.readString(Path.of(SRC + "server/ItsuKit.java"));
        Check.that(!kit.contains("a slow move") && !kit.contains("leaving black fire"), "its texts as it now is");
        String flight = Files.readString(Path.of(SRC + "client/itsumade/ItsuFlightClient.java"));
        Check.that(flight.contains("value = Dist.CLIENT") && flight.contains("ItsuFlight.speed(") && flight.contains("handsOff"),
            "one's own Itsumade flown by ItsuFlight on its client, hands off while a move drives it");
    }
}
