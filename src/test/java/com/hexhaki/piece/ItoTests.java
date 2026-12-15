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

import com.hexhaki.piece.ito.ItoArt;
import com.hexhaki.piece.server.ItoKit;
import com.hexhaki.piece.server.ItoMoves;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 6.1.8, Overheat reworked: held, a ball of red-hot string winds itself in front of the palm and grows with the charge; let go, the ball
 * tears open in a burst at the palm (fire, a ring, strings lashing out), the release kicks its user back and shakes the ground, the
 * Conqueror's lightning out of the palm; the rope burns along its length.
 */
public final class ItoTests {
    private ItoTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        ball();
        release();
        Check.done("ItoTests");
    }

    /** The ball of string grows with the charge, and is drawn at every charge. */
    static void ball() {
        int small = quads((sink) -> ItoArt.knot(sink, 0, 0, 5, 0, 0, 1, 0.15, 20, false, 3));
        int full = quads((sink) -> ItoArt.knot(sink, 0, 0, 5, 0, 0, 1, 1.0, 20, false, 3));
        Check.that(small > 200 && full > small, "the ball of string grows with the charge (" + small + " to " + full + " quads)");
        Check.that(ItoMoves.HEAT_FULL <= 30, "full in a second and a half: " + ItoMoves.HEAT_FULL);
    }

    /** The release: a burst at the palm while it lasts, then gone; the kick, the quake and the lightning on the server. */
    static void release() throws Exception {
        int burst = quads((sink) -> ItoArt.muzzle(sink, 0, 0, 5, 0, 0, 1, 1.0, 1.0, false, 3, 1.0));
        int after = quads((sink) -> ItoArt.muzzle(sink, 0, 0, 5, 0, 0, 1, 1.0, ItoArt.MUZZLE_LIFE + 1.0, false, 3, 1.0));
        Check.that(burst > 300 && after == 0, "the ball tears open in a burst at the palm, then it is gone (" + burst + " quads)");
        String moves = Files.readString(Path.of(SRC + "server/ItoMoves.java"));
        String fire = moves.substring(moves.indexOf("static void heatFire("));
        fire = fire.substring(0, fire.indexOf("\n    }\n"));
        Check.that(fire.contains("HEAT_KICK") && fire.contains("Impact.quake(level, from") && fire.contains("lightning(player, from)"),
            "the release kicks its user back, shakes the ground and throws the Conqueror's lightning out of the palm");
        Check.that(!ItoKit.OVERHEAT.description().contains("you"), "its text never addresses the player");
    }

    interface Draw {
        void draw(com.hexhaki.piece.dragon.FireMesh.Sink sink);
    }

    static int quads(Draw draw) {
        int[] n = {0};
        draw.draw((xyz, argb) -> n[0]++);
        return n[0];
    }
}
