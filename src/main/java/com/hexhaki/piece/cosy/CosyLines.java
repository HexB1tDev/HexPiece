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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What the spouse says in bed ({@code assets/hexhaki/talk/cosy.txt}, written as npc/HeartLines' own): lying down, at every touch and every
 * way of lying, at a right moment, a wish and what came of it, to whatever the player says, out of nowhere, and getting up.
 */
public final class CosyLines {
    public static final String PATH = "/assets/hexhaki/talk/cosy.txt";
    private static HeartLines loaded;

    private CosyLines() {
    }

    /** Every word there is to have lines for. */
    public static List<String> words() {
        List<String> out = new ArrayList<>(List.of("first", "nobed", "notnow", "sailing", "waitup", "idle", "sweet", "granted", "pout", "enough", "heart", "full", "up", "morning", "under", "after"));
        for (CosyScene.Act act : new CosyScene.Act[] {CosyScene.Act.HAIR, CosyScene.Act.SQUEEZE, CosyScene.Act.KISS, CosyScene.Act.HANDS, CosyScene.Act.TICKLE}) {
            out.add(act.name().toLowerCase(Locale.ROOT));
        }
        for (CosyScene.Posture lying : CosyScene.Posture.values()) {
            out.add(lying.name().toLowerCase(Locale.ROOT));
            out.add("in_" + lying.name().toLowerCase(Locale.ROOT));
        }
        for (CosyGame.Want want : CosyGame.Want.values()) {
            out.add("wish_" + want.name().toLowerCase(Locale.ROOT));
        }
        for (CosyGame.Word word : CosyGame.Word.values()) {
            out.add("say_" + word.name().toLowerCase(Locale.ROOT));
        }
        return out;
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = CosyLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
