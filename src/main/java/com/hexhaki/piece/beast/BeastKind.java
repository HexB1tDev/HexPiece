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
package com.hexhaki.piece.beast;

/**
 * 5.4.6 (the owner: "Delete entirely the old Lord of the coast and add this one", then "heres a bunch of new sea beasts"): the giant sea
 * beasts, each the owner's GeckoLib model, texture and fourteen clips (input/seabeasts/HexPiece_Giant_Sea_Beasts.zip, packed as they are
 * under assets/hexpiece/: build.py beast_assets) at the size the pack gives (its Integration.txt: "Geometry and pivots are enlarged at
 * renderer scale 1"), and what each one does. Pure.
 * <p>
 * The Lord of the Coast keeps the owner's rules for it (4.2.4: "only 1 spawns at a time name is hexhaki:lordofthecoast, all mobs openly
 * avoid it ... they have 750 HP and each bite deals 15 hearts, they only attack in water or people close to it, they never get stunned
 * but can be spooked by strong conquerors haki and swim off"); the Sea Cow, the Sea Lion and the Sea Zebra are smaller sea kings made the
 * same way, a little weaker, each with its own move (the Sea Cow's horn ram, the Sea Lion's roar, the Sea Zebra's head toss).
 */
public enum BeastKind {
    //          entity id         model                length health bite  special      specAt   specHit bite@ lunge@ surface roarer spook deep  ram
    LORD("lordofthecoast", "lord_of_the_coast", 34.7, 750.0, 30.0F, "roar", -1.0, 0.0F, 0.83, 1.15, 4.4, true, 600, 16, false,
        "skull", 0.40, 0.90, 1.10, 1, 1),
    SEA_COW("sea_cow", "sea_cow", 23.4, 450.0, 22.0F, "horn_ram", 1.33, 26.0F, 0.88, 1.21, 4.1, false, 450, 12, true,
        "head", 0.35, 0.78, 1.00, 2, 1),
    SEA_LION("sea_lion", "sea_lion", 23.4, 400.0, 24.0F, "roar", -1.0, 0.0F, 0.76, 0.96, 3.65, true, 450, 12, false,
        "head", 0.38, 0.85, 1.05, 2, 1),
    SEA_ZEBRA("sea_zebra", "sea_zebra", 24.6, 350.0, 20.0F, "head_toss", 0.62, 16.0F, 0.63, 0.86, 3.25, false, 400, 12, false,
        "head", 0.40, 0.88, 1.10, 2, 1);

    /** Its entity's id (hexhaki:&lt;id&gt;: the Lord keeps the owner's hexhaki:lordofthecoast). */
    public final String id;
    /** Its GeckoLib files' name (assets/hexpiece/geo/&lt;model&gt;.geo.json, animations/, textures/entity/: the pack's own ids). */
    public final String model;
    /** How long it is (blocks, nose to tail, as Integration.txt measures it). */
    public final double length;
    public final double health;
    /** A bite's (and a lunge's) damage. */
    public final float bite;
    /** Its own move's clip: the Lord's and the Sea Lion's roar (shown from the surface), the Sea Cow's horn ram, the Sea Zebra's head toss. */
    public final String special;
    /** The special's contact (seconds into its clip; negative: it only shows), and its damage. */
    public final double specialAt;
    public final float specialHit;
    /** Jaw contact in the bite and the lunge (seconds into their clips: Integration.txt), and how long its surfacing takes. */
    public final double biteAt;
    public final double lungeAt;
    public final double surface;
    /** Whether its special is a roar (played from surface_idle, as the Lite's Animation_notes.txt says). */
    public final boolean roarer;
    /** A Conqueror's Haki of this mastery (of 1000) or more spooks it off (the Lord's: 600, the owner's rule's "strong"). */
    public final int spook;
    /** The water it comes up in: at least this deep (blocks). */
    public final int deep;
    /** Its special throws back what it hits (the horn ram) rather than up (the head toss). */
    public final boolean ram;
    /** The bone its head is (the Lord's skull, the others' head): what it aims and turns. */
    public final String head;
    /** Its speeds (blocks a tick): roaming, hunting, fleeing (the Lord's: the owner's 4.3.2 "its too slow" pace). */
    public final double roam;
    public final double hunt;
    public final double flee;
    /** How many may be in the world at once (the Lord: one, the owner's rule), and how often it is the one that comes. */
    public final int most;
    public final int weight;

    /**
     * 5.4.8 (the owner: "I want [sea beasts] to be bigger. They feel a bit too small as it is"): every beast is drawn and stands this many
     * times the pack's size: its model (client/npc/SeaBeastRenderer), its body's boxes (npc/SeaBeast.placeParts), its length, its
     * waterline and its box all alike.
     */
    public static final double SIZE = 1.4;
    /**
     * 5.4.8 (the owner: "the sea beasts are like a bit too fast swimming. Since they're gonna be even bigger than they are now, they should
     * swim way slower"): the speeds below, roaming, hunting and fleeing, are taken at this share.
     */
    public static final double PACE = 0.55;

    BeastKind(String id, String model, double length, double health, float bite, String special, double specialAt, float specialHit,
              double biteAt, double lungeAt, double surface, boolean roarer, int spook, int deep, boolean ram, String head, double roam,
              double hunt, double flee, int most, int weight) {
        this.id = id;
        this.model = model;
        this.length = length * SIZE;
        this.health = health;
        this.bite = bite;
        this.special = special;
        this.specialAt = specialAt;
        this.specialHit = specialHit;
        this.biteAt = biteAt;
        this.lungeAt = lungeAt;
        this.surface = surface;
        this.roarer = roarer;
        this.spook = spook;
        this.deep = deep;
        this.ram = ram;
        this.head = head;
        this.roam = roam * PACE;
        this.hunt = hunt * PACE;
        this.flee = flee * PACE;
        this.most = most;
        this.weight = weight;
    }

    /**
     * Where the sea's surface cuts it as it lies at the surface (surface_idle: blocks over its feet): the Lord's back and crest just
     * out, its head up; the others' heads and shoulders out, their flippers under (judged in tools/beast_view.py --water).
     */
    public double waterline() {
        return (this == LORD ? 3.8 : 3.4) * SIZE;
    }

    /**
     * How deep its whole body keeps under the surface as it roams (blocks from the surface to its feet): its back never shows (5.4.8: as
     * much deeper as it grew taller).
     */
    public double under() {
        return (this == LORD ? 8.0 : 12.0) + (SIZE - 1.0) * (this == LORD ? 5.8 : 6.5);
    }

    /** The world's box round its chest (blocks): what it stands in and swims with (npc/SeaBeastPart's boxes are its body). */
    public float boxWidth() {
        return (float) ((this == LORD ? 4.2 : this == SEA_COW ? 6.0 : this == SEA_LION ? 5.0 : 4.0) * SIZE);
    }

    public float boxHeight() {
        return (float) ((this == LORD ? 5.8 : this == SEA_COW ? 6.5 : 6.0) * SIZE);
    }

    /** Its sounds' prefix (piece.&lt;prefix&gt;.ambient, hurt, death, roar, snap, bite, splash, spooked: tools/vanilla_sounds.py BEASTS). */
    public String sounds() {
        return this == LORD ? "lord" : this.id;
    }

    /** Whether its special strikes (the horn ram, the head toss) rather than only shows (a roar). */
    public boolean specialStrikes() {
        return this.specialAt >= 0.0;
    }

    /** Whether a Conqueror's Haki of a releaser with this mastery spooks it. Nothing else ever stuns it. */
    public boolean spooks(int conquerorMastery) {
        return conquerorMastery >= this.spook;
    }

    /** The kind whose entity id is {@code id}, or null. */
    public static BeastKind of(String id) {
        for (BeastKind kind : values()) {
            if (kind.id.equals(id) || kind.model.equals(id)) {
                return kind;
            }
        }
        return null;
    }
}
