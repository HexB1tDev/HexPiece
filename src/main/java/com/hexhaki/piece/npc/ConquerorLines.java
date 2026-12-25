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

import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.mind.Awe;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * What everybody says of a player's Conqueror's Haki, by who they are to them and by its colour ({@code assets/hexhaki/talk/conqueror.txt},
 * written as npc/HeartLines' are, each word {@code who_colour}; server/HakiAwe).
 */
public final class ConquerorLines {
    public static final String PATH = "/assets/hexhaki/talk/conqueror.txt";
    /** Whatever the colour. */
    public static final String ANY = "any";
    /** Whatever the colour, once it has had somebody on the ground. */
    public static final String FELL = "fell";
    /** One in so many says something that has nothing to do with the colour. */
    static final int PLAIN = 3;
    private static HeartLines loaded;

    private ConquerorLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = ConquerorLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** What the colour of {@code will} is called in the lines: no will found yet is the red, as it looks. */
    public static String colour(ConquerorWill will) {
        return switch (will) {
            case STRENGTH -> "strength";
            case KING -> "king";
            case CONTROL -> "control";
            case FREEDOM -> "freedom";
            case FURY -> "fury";
            case AMBITION -> "ambition";
            default -> "red";
        };
    }

    /** Every word there is. */
    public static List<String> words() {
        List<String> out = new ArrayList<>();
        for (Awe.Who who : Awe.Who.values()) {
            out.add(who.word() + "_" + ANY);
            out.add(who.word() + "_" + FELL);
            for (ConquerorWill will : ConquerorWill.CHOSEN) {
                out.add(who.word() + "_" + colour(will));
            }
        }
        return out;
    }

    /**
     * What one of {@code who}, of {@code temper}, says of {@code will} for {@code roll}, the player called {@code called}. {@code fell}: it
     * had them on the ground, or, for one of the player's own, anybody; nobody speaks of falling where nobody fell.
     */
    public static String pick(Awe.Who who, String temper, ConquerorWill will, boolean fell, int roll, String called) {
        int of = Math.floorMod(roll >> 9, PLAIN);
        return get().pick(who.word() + "_" + (of == 0 ? ANY : of == 1 && fell ? FELL : colour(will)), temper, roll, called, 0L);
    }
}
