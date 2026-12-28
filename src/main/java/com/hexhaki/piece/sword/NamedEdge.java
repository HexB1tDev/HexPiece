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
package com.hexhaki.piece.sword;

/**
 * What a legendary or a mythical blade does that no other does, read from its name (pure): one named edge to a blade, set free by the cut its
 * right click lands. It is seen by everyone near ({@link NamedArt}) and never does damage of its own. A hold is short, a player is only ever
 * slowed by it, a boss not even that much, and whoever was caught in one is safe from the next for a while, whoever's blade it is
 * (server/NamedEdges).
 */
public enum NamedEdge {
    ECLIPSE(Katana.OBSIDIAN_ECLIPSE, "Eclipse", Deed.DARK, "A black sun opens over whoever is cut and takes the light from their eyes."),
    SHATTERGLASS(Katana.FROSTGLASS, "Shatterglass", Deed.HOLD, "A pane of ice stands where the cut went, closes round the one it met, and breaks."),
    RED_MOON(Katana.BLOOD_MOON, "Red Moon", Deed.MARK, "A red moon rises behind whoever is cut: for a while they can be seen through any wall."),
    FALLING_STARS(Katana.STARFALL, "Falling Stars", Deed.WEIGH, "Stars come down round whoever is cut and bring them to the ground."),
    RIBCAGE(Katana.DRAGONBONE, "Ribcage", Deed.HOLD, "The ribs of something very old close over whoever is cut."),
    REBIRTH(Katana.IMPERIAL_PHOENIX, "Rebirth", Deed.CLEANSE, "Wings of fire open behind the wielder and burn off poison, wither, slowness and flames."),
    BLACK_CROSS(Katana.YORU, "Black Cross", Deed.WEAKEN, "The cut stays in the air as a black cross, and the arm that meant to answer it is weaker."),
    CRIMSON_WAKE(Katana.SCARLET_CORSAIR, "Crimson Wake", Deed.DRAW, "A red wave breaks over whoever is cut and carries them to the wielder."),
    BAMBOO_GROVE(Katana.JADE_SHOGUN, "Bamboo Grove", Deed.HOLD, "Bamboo shoots up round whoever is cut and fences them in."),
    SEA_KINGS_COIL(Katana.LEVIATHAN, "Sea King's Coil", Deed.HOLD, "A sea king of water winds itself round whoever is cut."),
    A_THOUSAND_WISHES(Katana.THOUSAND_WISHES, "A Thousand Wishes", Deed.WISH, "Petals burst from the cut, and one of the wishes tied to the blade comes true: its wielder's wounds close a little."),
    DAYBREAK(Katana.CROWN_OF_DAWN, "Daybreak", Deed.DAZZLE, "The sun comes up behind whoever is cut and dazzles them."),
    KNEEL(Katana.SOVEREIGNS_CUT, "Kneel", Deed.WEAKEN, "A crown comes down on whoever is cut, heavier than it looks."),
    DRAGONS_JAWS(Katana.CINDER_DRAGON, "Dragon's Jaws", Deed.SCATTER, "Jaws of fire shut on whoever is cut and throw back everyone beside them."),
    CLOUDBREAK(Katana.HEAVENS_COMPASS, "Cloudbreak", Deed.LIFT, "A compass of light turns under whoever is cut, and the wind it finds takes them up."),
    TALONS(Katana.GRYPHON, "Talons", Deed.HASTE, "Three talons follow the cut, and the wielder is light on their feet."),
    IRON_THORNS(Katana.IRON_MACE, "Iron Thorns", Deed.SCATTER, "Thorns of iron burst from the blow and throw back everyone beside it."),
    GATHERING_CLOUDS(Katana.MURAKUMOGIRI, "Gathering Clouds", Deed.DARK, "Clouds gather round whoever is cut until they see nothing else."),
    LATE_BLOSSOM(Katana.YAKUZA_KASEN, "Late Blossom", Deed.WEAKEN, "Nothing is seen but a silver line. A moment later it blossoms.");

    /** What it does to whom. */
    public enum Deed {
        /** Whoever is cut is held where they stand. */
        HOLD,
        /** Whoever is cut sees little for a moment. */
        DARK, DAZZLE,
        /** Whoever is cut is outlined for everyone. */
        MARK,
        /** Whoever is cut is brought to the ground, to the wielder, or into the air. */
        WEIGH, DRAW, LIFT,
        /** Whoever is cut strikes weaker. */
        WEAKEN,
        /** Those beside whoever is cut are thrown back. */
        SCATTER,
        /** For the wielder: what clings to them gone, a little life, a light foot. */
        CLEANSE, WISH, HASTE;

        /** Whether it is the wielder it touches, and not whoever is cut. */
        public boolean own() {
            return this == CLEANSE || this == WISH || this == HASTE;
        }
    }

    /** Ticks before a wielder's next one, whichever blade they hold; and how long whoever was caught in one is safe from the next. */
    public static final int REST = 120;
    public static final int SAFE = 200;
    /** The most it takes with one cut, and how far beside whoever is cut it still throws (blocks). */
    public static final int MOST = 3;
    public static final double BESIDE = 3.5;
    /** How long it is seen (ticks). */
    public static final double SEEN = 30.0;

    public final Katana blade;
    public final String label;
    public final Deed deed;
    public final String text;

    NamedEdge(Katana blade, String label, Deed deed, String text) {
        this.blade = blade;
        this.label = label;
        this.deed = deed;
        this.text = text;
    }

    /** The one of {@code blade}, or null: only a legendary or a mythical blade has one, and Napoleon has a will of his own. */
    public static NamedEdge of(Katana blade) {
        for (NamedEdge e : values()) {
            if (e.blade == blade) {
                return e;
            }
        }
        return null;
    }

    /** What it is heard by as it opens, one of the jar's own sounds; then its loudness and its pitch. */
    public record Heard(String sound, float volume, float pitch) {
    }

    /** The one it opens with. */
    public Heard heard() {
        return switch (this) {
            case ECLIPSE -> new Heard("piece.uo.gather", 0.8F, 0.6F);
            case SHATTERGLASS -> new Heard("piece.ice.erupt", 0.8F, 1.3F);
            case RED_MOON -> new Heard("piece.vault.bell", 0.6F, 0.6F);
            case FALLING_STARS -> new Heard("piece.vault.crown", 0.9F, 1.4F);
            case RIBCAGE -> new Heard("piece.ryu.crunch", 0.8F, 0.7F);
            case REBIRTH -> new Heard("piece.tori.wing", 1.0F, 0.9F);
            case BLACK_CROSS -> new Heard("piece.sword.slash", 1.0F, 0.6F);
            case CRIMSON_WAKE -> new Heard("piece.gura.wave", 0.6F, 1.2F);
            case BAMBOO_GROVE -> new Heard("piece.uo.whoosh", 0.8F, 1.4F);
            case SEA_KINGS_COIL -> new Heard("piece.dragon.water", 1.0F, 0.8F);
            case A_THOUSAND_WISHES -> new Heard("piece.vault.crown", 0.8F, 1.8F);
            case DAYBREAK -> new Heard("piece.pika.sword_on", 0.8F, 0.8F);
            case KNEEL -> new Heard("piece.vault.bell", 0.8F, 1.2F);
            case DRAGONS_JAWS -> new Heard("piece.uo.bite", 1.0F, 0.9F);
            case CLOUDBREAK -> new Heard("piece.uo.gust", 0.8F, 1.3F);
            case TALONS -> new Heard("piece.tori.talon", 0.9F, 1.1F);
            case IRON_THORNS -> new Heard("piece.iron.iron", 1.0F, 0.7F);
            case GATHERING_CLOUDS -> new Heard("piece.conqueror.gust", 0.8F, 0.7F);
            case LATE_BLOSSOM -> new Heard("piece.sword.shing", 0.8F, 1.3F);
        };
    }

    /** Who is met: anybody, a player, a boss. */
    public enum Met {
        ANYBODY, PLAYER, BOSS
    }

    /** How long it lasts on {@code met}, in ticks (0: not at all). */
    public int ticks(Met met) {
        return switch (this.deed) {
            case HOLD -> met == Met.PLAYER ? 30 : met == Met.BOSS ? 16 : 34;
            case WEIGH -> met == Met.PLAYER ? 24 : met == Met.BOSS ? 0 : 30;
            case DARK, DAZZLE -> met == Met.PLAYER ? 26 : met == Met.BOSS ? 0 : 50;
            case WEAKEN -> met == Met.BOSS ? 40 : 60;
            case MARK -> 100;
            case WISH -> 50;
            case HASTE -> 60;
            default -> 0;
        };
    }

    /** How strongly it slows {@code met} (the game's own numbering, 0 the weakest; -1: not at all): a player can always still walk. */
    public int slows(Met met) {
        return switch (this.deed) {
            case HOLD -> met == Met.PLAYER ? 1 : met == Met.BOSS ? 0 : 6;
            case WEIGH -> met == Met.PLAYER ? 0 : met == Met.BOSS ? -1 : 2;
            default -> -1;
        };
    }

    /** How far it moves {@code met} (blocks a tick): nothing moves a boss. */
    public double moves(Met met) {
        return met == Met.BOSS ? 0.0 : switch (this.deed) {
            case DRAW -> met == Met.PLAYER ? 0.45 : 0.7;
            case LIFT -> met == Met.PLAYER ? 0.5 : 0.75;
            case WEIGH -> met == Met.PLAYER ? 0.5 : 0.9;
            case SCATTER -> met == Met.PLAYER ? 0.5 : 0.8;
            default -> 0.0;
        };
    }
}
