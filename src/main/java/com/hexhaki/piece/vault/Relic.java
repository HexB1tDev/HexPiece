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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.OldWorld;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * The six relics that open the vaults (pure): what each is, the places of the old world it was left at, and which places of an island hold
 * one. A vault asks for three of them, and its own island never holds any of those three: they are carried over the sea.
 */
public enum Relic {
    SUN("sun_eye", "The Sun's Eye", "I shut where the first people laughed and danced. Look where stone still laughs at the sky.", 0xFFFFC83C,
        Find.TEMPLE, Find.STEPS, Find.SUN, Find.FALLEN_SUN, Find.SUNKEN_SUN, Find.SUNSTONE, Find.LAUGH, Find.OBELISK),
    DRAGON("dragon_fang", "The Dragon's Fang", "I bit once, and was left behind. Look where the great worm climbs, or guards a road that is gone.", 0xFFE0523C,
        Find.GATE, Find.DRAGON, Find.DRAGON_HEAD, Find.CAVE, Find.CAGE, Find.TOWER),
    LION("lion_heart", "The Lion's Heart", "I beat under a mane of stone. Look where he sits, and where his brothers line the way.", 0xFFE08A2C,
        Find.LION, Find.LIONSTONE, Find.AVENUE, Find.CIRCLE, Find.SHRINE, Find.HAND),
    KING("king_signet", "The King's Signet", "I sealed his orders, and his grave. Look where a king sleeps, kneels, or has fallen.", 0xFFB45AE0,
        Find.KING, Find.FEET, Find.GIANT, Find.SKULL, Find.BLADE, Find.GRAVES, Find.WORDS),
    TIDE("tide_pearl", "The Tide Pearl", "The sea forgot me on dry land. Look by what swam there once, or was made to.", 0xFF4AD0D8,
        Find.SERPENT, Find.TORTOISE, Find.TABLET, Find.BONES, Find.WRECK, Find.ANCHOR, Find.WATCHERS, Find.WELL),
    PHOENIX("phoenix_feather", "The Phoenix Feather", "I fell burning and did not burn. Look high: by wings, by lamps, by a house among leaves.", 0xFF5AA0FF,
        Find.PHOENIX, Find.KIRIN, Find.LIGHTHOUSE, Find.TREEHOUSE, Find.WINDMILL, Find.CHAPEL, Find.CAMP, Find.STONE);

    /** How many relics a vault's door asks for, and how many an island's places hold at most. */
    public static final int ASKED = 3;
    public static final int HELD = 2;
    /** How long after it was taken another lies in a relic's place (ticks: six days). */
    public static final long BACK = 144_000L;

    public final String id;
    public final String label;
    /** What the door says of it. */
    public final String riddle;
    public final int colour;
    private final Set<Find> homes;

    Relic(String id, String label, String riddle, int colour, Find... homes) {
        this.id = id;
        this.label = label;
        this.riddle = riddle;
        this.colour = colour;
        this.homes = EnumSet.copyOf(Arrays.asList(homes));
    }

    /** Whether it may lie at such a place. */
    public boolean at(Find f) {
        return this.homes.contains(f);
    }

    public Set<Find> homes() {
        return Collections.unmodifiableSet(this.homes);
    }

    public static Relic of(Find f) {
        for (Relic r : values()) {
            if (r.at(f)) {
                return r;
            }
        }
        return null;
    }

    public static Relic of(String id) {
        for (Relic r : values()) {
            if (r.id.equals(id)) {
                return r;
            }
        }
        return null;
    }

    /** The three the vault of {@code seed} asks for, each hollow of its door its own. */
    public static Relic[] asked(long seed) {
        List<Relic> all = new ArrayList<>(Arrays.asList(values()));
        Collections.shuffle(all, new Random(seed * 0x5DEECE66DL + 0xB7L));
        return all.subList(0, ASKED).toArray(new Relic[0]);
    }

    /** Which places of an island hold a relic: at most {@link #HELD}, no two alike, none that the island's own vault asks for. */
    public static Map<OldWorld.Site, Relic> on(List<OldWorld.Site> island) {
        Set<Relic> not = EnumSet.noneOf(Relic.class);
        List<OldWorld.Site> places = new ArrayList<>();
        for (OldWorld.Site s : island) {
            if (s.state == OldWorld.NEVER || s.state == OldWorld.GOES) {
                continue;
            }
            if (s.find.vault()) {
                not.addAll(Arrays.asList(asked(s.seed)));
            } else if (of(s.find) != null) {
                places.add(s);
            }
        }
        places.sort(Comparator.comparingDouble(s -> Grain.at(s.seed, s.x, 77, s.z)));
        Map<OldWorld.Site, Relic> out = new LinkedHashMap<>();
        for (OldWorld.Site s : places) {
            Relic r = of(s.find);
            if (out.size() < HELD && not.add(r)) {
                out.put(s, r);
            }
        }
        return out;
    }
}
