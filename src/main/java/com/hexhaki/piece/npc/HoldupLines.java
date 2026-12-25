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
package com.hexhaki.piece.npc;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * What everybody says of a gun pointed at them, and of it ({@code assets/hexhaki/talk/holdup.txt}, written as npc/HeartLines' are;
 * server/HoldupServer): the one it is on, a player's own people, the street, a pirate, the Marines.
 */
public final class HoldupLines {
    public static final String PATH = "/assets/hexhaki/talk/holdup.txt";
    /** Every word there is. */
    public static final List<String> WORDS = List.of("ask", "beg", "stand", "bluff", "run", "give", "givemore", "nothing", "refuse", "kneel", "tell",
        "tellnone", "go", "angry", "down", "thanks", "crowd", "throw", "chased", "partner", "partnerstill", "spouse", "spousestill", "child",
        "childstill", "crew", "crewstill", "pirate", "pirateoff", "first", "again", "last", "take", "leave", "leavenow", "gone", "own", "awe");
    private static HeartLines loaded;

    private HoldupLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = HoldupLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** The way to somebody {@code dx} to the east and {@code dz} to the south, as one says it. */
    public static String way(double dx, double dz) {
        String[] all = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return "to the " + all[Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4.0)), 8)];
    }
}
