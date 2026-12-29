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
package com.hexhaki.piece.island;

import com.hexhaki.piece.ruin.Find;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/** The client's copy of the chart, as the server last sent it (network/S2CIslands), and where its player is (plain data, no client class). */
public final class Chart {
    private static final Map<Long, Isle> ISLES = new ConcurrentSkipListMap<>();
    /** Whether the player is on the chart's sea now, where, and which way they face (degrees, as the game counts them). */
    public static volatile boolean here;
    public static volatile double x;
    public static volatile double z;
    public static volatile float yaw;

    private Chart() {
    }

    /** {@code isles} drawn on it; {@code whole}: they are all of them. */
    public static void set(List<Isle> isles, boolean whole) {
        if (whole) {
            ISLES.clear();
        }
        for (Isle i : isles) {
            ISLES.put(i.id(), i);
        }
    }

    /** Where a legend may show itself (boss/BossGrounds): whose, its middle, how wide, and when it goes (this computer's clock). */
    public record Ground(boolean dragon, double x, double z, double radius, long ends) {
    }

    private static volatile List<Ground> grounds = List.of();

    /** The grounds as the server has them {@code now} (milliseconds), each lasting its ticks yet. */
    public static void grounds(List<com.hexhaki.piece.network.S2CGrounds.Mark> marks, long now) {
        List<Ground> all = new ArrayList<>();
        for (com.hexhaki.piece.network.S2CGrounds.Mark m : marks) {
            all.add(new Ground(m.dragon(), m.x(), m.z(), m.radius(), now + m.left() * 50L));
        }
        grounds = List.copyOf(all);
    }

    /** Those still there {@code now}. */
    public static List<Ground> grounds(long now) {
        return grounds.stream().filter(g -> g.ends() > now).toList();
    }

    /** A warlord's stronghold: who holds it (npc/WarlordRules), where, when he is back in it and when he has a chest for this player again (this computer's clock; past: now). */
    public record Hold(com.hexhaki.piece.npc.WarlordRules.Who who, double x, double z, long back, long pays) {
    }

    private static volatile List<Hold> holds = List.of();

    /** The strongholds as the server has them {@code now} (milliseconds). */
    public static void warlords(List<com.hexhaki.piece.network.S2CWarlords.Mark> marks, long now) {
        List<com.hexhaki.piece.npc.WarlordRules.Who> all = com.hexhaki.piece.npc.WarlordRules.Who.lords();
        List<Hold> out = new ArrayList<>();
        for (com.hexhaki.piece.network.S2CWarlords.Mark m : marks) {
            if (m.who() >= 0 && m.who() < all.size()) {
                out.add(new Hold(all.get(m.who()), m.x(), m.z(), now + m.back() * 50L, now + m.pays() * 50L));
            }
        }
        holds = List.copyOf(out);
    }

    public static List<Hold> holds() {
        return holds;
    }

    public static List<Isle> isles() {
        return new ArrayList<>(ISLES.values());
    }

    public static Isle of(long id) {
        return ISLES.get(id);
    }

    /** A place of the old world the player has found: which, where, and the island it is on. */
    public record Place(Find find, int x, int y, int z, long island) {
        public String target() {
            return Marks.find(this.island, this.find.key());
        }
    }

    private static volatile List<Place> places = List.of();

    /** {@code found} on it; {@code whole}: they are all the player has found. */
    public static void places(List<Place> found, boolean whole) {
        List<Place> all = new ArrayList<>(whole ? List.of() : places);
        for (Place p : found) {
            all.removeIf(o -> o.target().equals(p.target()));
            all.add(p);
        }
        places = List.copyOf(all);
    }

    public static List<Place> places() {
        return places;
    }

    public static Place place(String target) {
        for (Place p : places) {
            if (p.target().equals(target)) {
                return p;
            }
        }
        return null;
    }

    private static volatile List<Marks.Mark> marks = List.of();
    /** What the player is led to ({@link Marks#target}); "" nothing. */
    public static volatile String follow = "";

    public static void marks(List<Marks.Mark> all, String led) {
        marks = List.copyOf(all);
        follow = led;
    }

    public static List<Marks.Mark> marks() {
        return marks;
    }

    public static Marks.Mark mark(int id) {
        for (Marks.Mark m : marks) {
            if (m.id() == id) {
                return m;
            }
        }
        return null;
    }

    /** Somewhere the player is led to: its name, symbol and colour, where, and how high (NaN: not known). */
    public record Goal(String name, com.hexhaki.piece.chat.Glyph glyph, int colour, double x, double y, double z) {
    }

    /** Where {@link #follow} is, or null. */
    public static Goal goal() {
        String to = follow;
        if (to.startsWith("m")) {
            Marks.Mark m = mark(Integer.parseInt(to.substring(1)));
            Marks.Sign sign = m == null ? null : Marks.Sign.of(m.sign());
            return m == null ? null : new Goal(m.title(), sign.glyph, sign.colour, m.x() + 0.5, Double.NaN, m.z() + 0.5);
        }
        if (to.startsWith("f")) {
            Place p = place(to);
            return p == null ? null : new Goal(p.find().label, com.hexhaki.piece.chat.Glyph.STAR, 0xFFF0CF7E, p.x(), p.y(), p.z());
        }
        if (to.startsWith("b")) {
            int cut = to.indexOf(':');
            return new Goal("Quest board", com.hexhaki.piece.chat.Glyph.SCROLL, 0xFFFFF3DC, Integer.parseInt(to.substring(1, cut)) + 0.5, Double.NaN,
                Integer.parseInt(to.substring(cut + 1)) + 0.5);
        }
        Isle i = to.startsWith("i") ? of(Long.parseLong(to.substring(1))) : null;
        return i == null ? null : new Goal(i.name(), com.hexhaki.piece.chat.Glyph.ISLAND, 0xFFBFE4FF, i.x(), Double.NaN, i.z());
    }
}
