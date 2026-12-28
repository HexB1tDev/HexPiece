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

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.Wear;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * What a partner says about the jewels the player gives them ({@code assets/hexhaki/talk/jewels.txt}, written as {@link HeartLines}' own): the first
 * breath of it, the word for this very piece, the thanks after it, and all that comes of wearing it.
 */
public final class JewelLines {
    public static final String PATH = "/assets/hexhaki/talk/jewels.txt";
    /** Every word there is but for the places' ({@link #on}, {@link #admires}). */
    private static final String[] WORDS = {"gasp", "first", "grand", "colour", "swap", "same", "swim", "thanks", "off", "back_on", "bed", "ask", "none", "returned", "wearing", "borrow", "more", "less", "any", "lent"};
    private static HeartLines loaded;

    private JewelLines() {
    }

    /** The word for a piece just put on in {@code place}, and for looking at one worn there. */
    public static String on(Wear place) {
        return "on_" + part(place);
    }

    public static String admires(Wear place) {
        return "admires_" + part(place);
    }

    private static String part(Wear place) {
        return switch (place) {
            case HEAD -> "head";
            case EARS -> "ears";
            case NECK -> "neck";
            case WRIST -> "wrist";
            default -> "ring";
        };
    }

    /** Every word there is to have lines for. */
    public static List<String> words() {
        List<String> out = new ArrayList<>(List.of(WORDS));
        for (Wear place : Wear.values()) {
            if (place != Wear.LEFT_HAND) {
                out.add(on(place));
                out.add(admires(place));
            }
        }
        return out;
    }

    /**
     * The word for {@code jewel} given and put on in {@code place}: something this grand; the first they ever had from the player; in their favourite
     * colour; worn over a swimsuit; in place of another; or what is said of that place.
     */
    public static String word(Jewel jewel, Wear place, boolean first, String favourite, boolean swims, boolean swapped, int roll) {
        if (jewel.rank.ordinal() >= Rank.LEGENDARY.ordinal()) {
            return "grand";
        }
        if (first) {
            return "first";
        }
        if (colour(jewel).equals(favourite)) {
            return "colour";
        }
        if (swims) {
            return "swim";
        }
        return swapped && Math.floorMod(roll, 2) == 0 ? "swap" : on(place);
    }

    /** What colour a jewel is, as {@link Like#COLOUR} has them. */
    public static String colour(Jewel jewel) {
        String name = jewel.name();
        return name.contains("RUBY") ? "red" : name.contains("SAPPHIRE") || name.contains("LAPIS") || name.contains("TURQUOISE") ? "sea blue" : name.contains("EMERALD") ? "forest green"
            : name.contains("ONYX") || name.contains("SKULL") || name.contains("CORSAIR") ? "black" : name.contains("AMETHYST") ? "purple"
            : name.contains("PEARL") || name.contains("DIAMOND") ? "white" : name.contains("MOON") || name.contains("WING") ? "silver" : "gold";
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = JewelLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
