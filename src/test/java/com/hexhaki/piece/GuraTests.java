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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.GuraArt;
import com.hexhaki.piece.gura.GuraSounds;
import com.hexhaki.piece.server.GuraKit;
import com.hexhaki.piece.server.GuraMoves;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 6.1.7, the Gura Gura no Mi made flashier: Shima Yurashi holds its user still; the air cracks as a shattered mirror and every crack
 * opens with a burst; the Splitter is a blade of shattered air flown along the look (no rift along the floor, no row of craters under
 * Kaishin's shock); the fruit's own new sounds with its deep layer under them.
 */
public final class GuraTests {
    private GuraTests() {
    }

    static final String SRC = "src/main/java/com/hexhaki/piece/";

    public static void main(String[] args) throws Exception {
        still();
        glass();
        splitter();
        sounds();
        Check.done("GuraTests");
    }

    /** Held, Shima Yurashi keeps its user where they stand: the server stills the motion, the client the keys. */
    static void still() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        String shake = moves.substring(moves.indexOf("static void shakeTick("));
        shake = shake.substring(0, shake.indexOf("\n    }\n"));
        Check.that(shake.contains("m_20334_(0.0, Math.min(0.0") && shake.contains("f_19864_ = true"), "Shima Yurashi stills its user's motion");
        String fx = Files.readString(Path.of(SRC + "client/gura/GuraFx.java"));
        Check.that(fx.contains("SHAKES.containsKey("), "its user's keys held still on their own client");
    }

    /** The cracks' panes of glass come free and fade out; every crack opens with its burst. */
    static void glass() {
        double[] early = drawn((sink) -> GuraArt.crack(sink, 0, 0, 4, 0, 0, -1, 2.0, GuraArt.CRACK_HOLD - 1.0, 7));
        double[] late = drawn((sink) -> GuraArt.crack(sink, 0, 0, 4, 0, 0, -1, 2.0, GuraArt.CRACK_LIFE - 1.0, 7));
        double[] gone = drawn((sink) -> GuraArt.crack(sink, 0, 0, 4, 0, 0, -1, 2.0, GuraArt.CRACK_LIFE + 1.0, 7));
        Check.that(early[0] > 40 && late[1] < early[1] * 0.5 && gone[0] == 0, "the shattered glass fades out (" + early[1] + " to " + late[1] + ")");
        double[] burst = drawn((sink) -> GuraArt.crack(sink, 0, 0, 4, 0, 0, -1, 2.0, 1.0, 7));
        double[] calm = drawn((sink) -> GuraArt.crack(sink, 0, 0, 4, 0, 0, -1, 2.0, 12.0, 7));
        Check.that(burst[0] > calm[0] + 40, "a crack opens with its burst (" + burst[0] + " quads, then " + calm[0] + ")");
    }

    /** The Splitter flies in the air on its own line, never along the ground. */
    static void splitter() throws Exception {
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        String split = moves.substring(moves.indexOf("static void split("));
        split = split.substring(0, split.indexOf("/** The Splitter's blade flying along its line. */"));
        Check.that(split.contains("player.m_20154_()") && !split.contains("flat(player)") && !split.contains("new Rift("),
            "the Splitter flies along the look, not along the ground");
        Check.that(!moves.contains("craters < "), "no row of craters under Kaishin's shock");
        Check.that(GuraMoves.SPLIT_SPEED >= 2.0 && GuraMoves.SPLIT_LENGTH >= 24.0 && GuraMoves.SPLIT_AT <= 5, "a fast, far blade, let go at once");
        Check.that(GuraKit.SPLITTER.name().equals("Splitter") && !GuraKit.SPLITTER.description().contains("rift"), "its name and text");
        Check.that(moves.contains("Craters.open(this.level, this.owner, end, radius)") && moves.contains("ConquerorAura.exploded(this.owner, this.level, end"),
            "it bursts into a crater where it meets the ground or a wall, the Conqueror's lightning out of the burst");
        double[] flying = drawn((sink) -> GuraArt.splitter(sink, 0, 1, 2, 0, 0, 1, GuraMoves.SPLIT_LENGTH, GuraMoves.SPLIT_HALF,
            GuraMoves.SPLIT_SPEED, 4.0, 8));
        double[] over = drawn((sink) -> GuraArt.splitter(sink, 0, 1, 2, 0, 0, 1, 8.0, GuraMoves.SPLIT_HALF, GuraMoves.SPLIT_SPEED,
            8.0 / GuraMoves.SPLIT_SPEED + GuraArt.SPLIT_FADE + 0.5, 8));
        Check.that(flying[0] > 100 && over[0] == 0, "the blade drawn, and gone once it has shattered");
        Check.that(flying[2] > -GuraMoves.SPLIT_HALF - 1.0, "nothing of it drawn under its own foot (" + flying[2] + ")");
        Check.that(com.hexhaki.piece.style.HandMoves.moves("gura_split"), "its first-person hand move");
    }

    /** The new sounds: every Gura event plays the fruit's own folder, and each has its deep layer where it should. */
    static void sounds() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String event : new String[] {GuraSounds.BOOM, GuraSounds.CRACK, GuraSounds.RUMBLE, GuraSounds.CHARGE, GuraSounds.QUAKE,
            GuraSounds.CRUMBLE, GuraSounds.WAVE, GuraSounds.WHOOSH, GuraSounds.HIT}) {
            String entry = json.substring(json.indexOf("\"" + event + "\": {")).split("\n  }")[0];
            Check.that(entry.contains("\"hexhaki:piece/quake/") && !entry.contains("piece/owner/"), event + ": the fruit's new sound");
        }
        for (String event : new String[] {GuraSounds.DEEP, GuraSounds.DEEP_CRACK, GuraSounds.DEEP_TAIL, GuraSounds.DEEP_CHARGE}) {
            String entry = json.substring(json.indexOf("\"" + event + "\": {")).split("\n  }")[0];
            Check.that(entry.contains("\"hexhaki:piece/owner/quake_"), event + ": the deep layer");
        }
        Check.that(GuraSounds.DEEP.equals(GuraSounds.deep(GuraSounds.BOOM)) && GuraSounds.DEEP.equals(GuraSounds.deep(GuraSounds.QUAKE))
            && GuraSounds.DEEP_CRACK.equals(GuraSounds.deep(GuraSounds.CRACK)) && GuraSounds.deep(GuraSounds.WHOOSH) == null,
            "the deep layer under the booms, the quakes and the cracks");
        String moves = Files.readString(Path.of(SRC + "server/GuraMoves.java"));
        Check.that(moves.contains("GuraSounds.deep(name)"), "played under them");
    }

    interface Draw {
        void draw(FireMesh.Sink sink);
    }

    /** {quads, the summed alpha of every corner, the lowest y drawn}. */
    static double[] drawn(Draw draw) {
        double[] out = {0, 0, Double.MAX_VALUE};
        draw.draw((xyz, argb) -> {
            out[0]++;
            for (int k = 0; k < 4; k++) {
                out[1] += (argb[k] >>> 24) / 255.0;
                out[2] = Math.min(out[2], xyz[k * 3 + 1]);
            }
        });
        if (out[0] == 0) {
            out[2] = 0;
        }
        return out;
    }
}
