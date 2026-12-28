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
package com.hexhaki.piece.jewel;

/**
 * Where a jewel is worn (pure): one piece in each place, a ring on either hand. All that somebody wears goes over the wire as one number
 * ({@link #pack}); what is saved goes by the places' names.
 */
public enum Wear {
    HEAD("Head", "a crown, a tiara or a laurel"),
    EARS("Ears", "earrings"),
    NECK("Neck", "a necklace, a collar or a brooch"),
    WRIST("Wrist", "a bracelet or a bangle"),
    RIGHT_HAND("Right hand", "a ring"),
    LEFT_HAND("Left hand", "a ring");

    public static final int PLACES = values().length;
    public final String label;
    /** What goes there. */
    public final String takes;

    Wear(String label, String takes) {
        this.label = label;
        this.takes = takes;
    }

    /** The place {@code jewel} is worn in (a ring's: the right hand), or null for a stone, a cup or a coin that is only carried. */
    public static Wear of(Jewel jewel) {
        if (jewel == null) {
            return null;
        }
        return switch (jewel) {
            case GOLDEN_LAUREL, SAPPHIRE_TIARA, RUBY_CROWN, TRIDENT_CROWN -> HEAD;
            case GOLD_HOOPS, EMERALD_EARRING, PEARL_EARRINGS, WING_EAR_CUFF -> EARS;
            case NAUTILUS_BROOCH -> NECK;
            case SUN_CUFF, RUBY_BANGLE, EMERALD_BRACELET, DIAMOND_BRACELET -> WRIST;
            case GOLD_BAND, ANCHOR_SIGNET, EMERALD_RING, SAPPHIRE_RING, SKULL_RING, RUBY_HEART_RING, DIAMOND_SOLITAIRE, DRAGON_RING -> RIGHT_HAND;
            default -> jewel.kind == Jewel.Kind.NECKLACE ? NECK : null;
        };
    }

    /**
     * Where {@code jewel} goes on somebody wearing {@code worn} (one key a place, "" for none): its place; a ring, the hand that has none yet, the
     * right one first, and the right one again when both have.
     */
    public static Wear goes(Jewel jewel, String[] worn) {
        Wear place = of(jewel);
        return place == RIGHT_HAND && !worn[RIGHT_HAND.ordinal()].isEmpty() && worn[LEFT_HAND.ordinal()].isEmpty() ? LEFT_HAND : place;
    }

    /** The place of that name ("NECK"), or null. */
    public static Wear named(String name) {
        for (Wear w : values()) {
            if (w.name().equals(name)) {
                return w;
            }
        }
        return null;
    }

    /** Each place's pieces, in {@link Jewel}'s own order (a ring's are both hands'). */
    private static final Jewel[][] KEPT = new Jewel[PLACES][];
    /** How many bits a place has in {@link #pack}'s number. */
    private static final int[] WIDE = {5, 5, 6, 5, 5, 5};

    static {
        for (Wear w : values()) {
            KEPT[w.ordinal()] = java.util.Arrays.stream(Jewel.values()).filter(j -> of(j) == (w == LEFT_HAND ? RIGHT_HAND : w)).toArray(Jewel[]::new);
        }
    }

    /** Every piece worn in this place. */
    public Jewel[] pieces() {
        return KEPT[this.ordinal()].clone();
    }

    /** The pieces to wear among {@code carried}, each kind once, the finest first. */
    public static java.util.List<Jewel> among(java.util.Collection<Jewel> carried) {
        return carried.stream().filter(j -> j != null && of(j) != null).distinct().sorted(java.util.Comparator.comparingInt((Jewel j) -> -j.worth).thenComparing(j -> j)).toList();
    }

    /** What {@link #pack}'s number becomes with {@code jewel} put where it goes; the same number if that very piece is there already. */
    public static int with(int packed, Jewel jewel) {
        Jewel[] worn = new Jewel[PLACES];
        String[] names = new String[PLACES];
        for (Wear w : values()) {
            worn[w.ordinal()] = at(packed, w);
            names[w.ordinal()] = worn[w.ordinal()] == null ? "" : worn[w.ordinal()].name();
        }
        if (of(jewel) != null) {
            worn[goes(jewel, names).ordinal()] = jewel;
        }
        return pack(worn);
    }

    /** What somebody wears ({@code worn}: one a place, null for none), as one number. */
    public static int pack(Jewel[] worn) {
        int out = 0;
        int shift = 0;
        for (int p = 0; p < PLACES; p++) {
            Jewel[] all = KEPT[p];
            for (int i = 0; i < all.length; i++) {
                out |= all[i] == worn[p] ? i + 1 << shift : 0;
            }
            shift += WIDE[p];
        }
        return out;
    }

    /** {@link #pack}'s number with nothing in {@code place}. */
    public static int without(int packed, Wear place) {
        int p = place.ordinal();
        int shift = 0;
        for (int i = 0; i < p; i++) {
            shift += WIDE[i];
        }
        return packed & ~((1 << WIDE[p]) - 1 << shift);
    }

    /** What is worn in {@code place} of {@link #pack}'s number; null: nothing, or something this version does not know. */
    public static Jewel at(int packed, Wear place) {
        int p = place.ordinal();
        int shift = 0;
        for (int i = 0; i < p; i++) {
            shift += WIDE[i];
        }
        int one = (packed >> shift & (1 << WIDE[p]) - 1) - 1;
        return one >= 0 && one < KEPT[p].length ? KEPT[p][one] : null;
    }
}
