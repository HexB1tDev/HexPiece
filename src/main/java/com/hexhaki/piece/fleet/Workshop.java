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
package com.hexhaki.piece.fleet;

import java.util.List;

/**
 * 6.6.3: the shipwright's workshop, the rules (pure: server/WorkshopServer keeps each player's queue, ui/ShipyardView draws it). What the
 * shipwright's menu makes (a fitting's kit, a piece of furniture, a figurehead's carving) is no longer handed over at the press: its
 * materials are taken at once and the piece is worked on for a while, one at a time, the next one waiting its turn. A queue holds at
 * most {@link #MOST} pieces; a piece taken out of the queue before it is done gives its materials back.
 */
public final class Workshop {
    private Workshop() {
    }

    /** What a piece in the queue is: a fitting's kit, a piece of furniture, or a figurehead's carving. */
    public static final int KIT = 0;
    public static final int FURNITURE = 1;
    public static final int CARVING = 2;
    /** The most pieces one player's queue holds (the one worked on included). */
    public static final int MOST = 5;
    /** Ticks a second. */
    static final int SECOND = 20;

    /** One piece in the queue: what it is, its id, how long it takes in all and how long it still needs (ticks). */
    public record Job(int kind, String id, int total, int left) {
        /** How far along it is (0 just started, 1 done). */
        public double progress() {
            return this.total <= 0 ? 1.0 : Math.max(0.0, Math.min(1.0, 1.0 - this.left / (double) this.total));
        }

        /** The same piece {@code ticks} further along (never below none left). */
        public Job worked(int ticks) {
            return new Job(this.kind, this.id, this.total, Math.max(0, this.left - ticks));
        }
    }

    /**
     * How long a piece takes (ticks): a base by what it is, and a little more for every material it is made of, so a crate is quick and
     * a gun or a great carving is not. A kit: 6 seconds and half a second a material, 6 to 20 seconds; furniture: 4 seconds and half a
     * second a material, 4 to 24; a carving: 12 seconds and a second a material, 12 to 40.
     */
    public static int ticks(int kind, List<Shipwright.Part> cost) {
        int parts = 0;
        for (Shipwright.Part p : cost) {
            parts += Math.max(0, p.count());
        }
        double seconds = switch (kind) {
            case KIT -> clamp(6.0 + 0.5 * parts, 6.0, 20.0);
            case CARVING -> clamp(12.0 + parts, 12.0, 40.0);
            default -> clamp(4.0 + 0.5 * parts, 4.0, 24.0);
        };
        return (int) Math.round(seconds * SECOND);
    }

    static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** The item a piece becomes ("hexhaki:deck_cannon_kit", "hexhaki:mooring_bitts", "hexhaki:figurehead_skull"). */
    public static String item(int kind, String id) {
        return "hexhaki:" + (kind == CARVING ? Figureheads.ITEM_PREFIX + id : id);
    }

    /** A piece's name as the menu shows it. */
    public static String name(int kind, String id) {
        if (kind == KIT) {
            return Shipwright.kindName(id) + " kit";
        }
        if (kind == CARVING) {
            Figureheads.Carving c = Figureheads.get(id);
            return c == null ? id : Figureheads.title(c);
        }
        return Dockyard.name(id);
    }

    /** A piece's name as the queue shows it, short: a carving by its own name ("Skull"), a kit by its fitting's ("Deck cannon kit"). */
    public static String shortName(int kind, String id) {
        if (kind == CARVING) {
            Figureheads.Carving c = Figureheads.get(id);
            return c == null ? id : c.name();
        }
        return name(kind, id);
    }

    /** Whether a piece of this kind and id is one the workshop makes (an unknown one, from an older world, is dropped). */
    public static boolean known(int kind, String id) {
        return switch (kind) {
            case KIT -> Shipwright.KITS.contains(id) && !Shipwright.OLD_KITS.containsKey(id);
            case FURNITURE -> Dockyard.piece(id) != null;
            case CARVING -> Figureheads.get(id) != null;
            default -> false;
        };
    }

    /** What a piece is made of (empty: an unknown one). */
    public static List<Shipwright.Part> cost(int kind, String id) {
        return switch (kind) {
            case KIT -> Shipwright.kit(id);
            case FURNITURE -> Dockyard.materials(id);
            case CARVING -> Figureheads.get(id) == null ? List.of() : Figureheads.get(id).materials();
            default -> List.of();
        };
    }

    /** A wait in words: "0:08", "1:05". */
    public static String clock(int ticks) {
        int seconds = (Math.max(0, ticks) + SECOND - 1) / SECOND;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    /** How long the whole queue still takes (ticks). */
    public static int remaining(List<Job> jobs) {
        int n = 0;
        for (Job j : jobs) {
            n += j.left();
        }
        return n;
    }
}
