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
package com.hexhaki.piece.town;

import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * An island's town as its people (pure): everyone who lives there, each with a home and a trade, whether or not anyone is near enough for
 * them to be about. Nobody in it is counted by who happens to be loaded, so no one is ever replaced who still lives; one who died or left
 * keeps their place open for a day, and then someone of the same trade moves in (server/Towns).
 */
public final class Town {
    /** Someone's home: who, the look they are dressed as (npc/CivilianRules), where, and when they were lost (-1: they live here). */
    public record Home(UUID who, int look, int x, int y, int z, long lost) {
        public SeaTalk.Trade trade() {
            return CivilianRules.trade(this.look);
        }
    }

    /** Someone to come: their trade, and the open home they take ({@code null}: a new one near another's). */
    public record Owed(SeaTalk.Trade trade, Home open) {
    }

    /** A gathering of so many people is a town. */
    public static final int LEAST = 6;
    /** An open place stays open this long (ticks); a town's posts are looked over this long after the last new face. */
    public static final long OPEN = 24_000L;
    static final long SETTLED = 1_200L;
    /** The "lost" of a home no one has lived in yet: someone may come at once. */
    static final long NEVER = 0L;
    /** What every town has, and how many: the mayor and the noble first, for no town is built with them. */
    static final Object[][] POSTS = {{SeaTalk.Trade.MAYOR, 1}, {SeaTalk.Trade.NOBLE, 1}, {SeaTalk.Trade.DEALER, 1}, {SeaTalk.Trade.JEWELER, 1}, {SeaTalk.Trade.MERCHANT, 2},
        {SeaTalk.Trade.SHIPWRIGHT, 1}, {SeaTalk.Trade.INNKEEPER, 1}, {SeaTalk.Trade.COOK, 1}, {SeaTalk.Trade.DOCTOR, 1},
        {SeaTalk.Trade.FARMER, 1}, {SeaTalk.Trade.FISHER, 1}, {SeaTalk.Trade.DOCKHAND, 1}, {SeaTalk.Trade.TOWNSFOLK, 4}};
    /** How far from home people go about: by day, a mayor, a noble, a dealer or a jeweler (always found at the same corner), and anyone by night (blocks). */
    static final double ABOUT = 24.0;
    static final double ABOUT_POST = 10.0;
    static final double ABOUT_NIGHT = 6.0;

    private final Map<UUID, Home> homes = new LinkedHashMap<>();
    private boolean founded;
    private long newest;

    public Home home(UUID who) {
        return this.homes.get(who);
    }

    public List<Home> homes() {
        return new ArrayList<>(this.homes.values());
    }

    /** How many live here now. */
    public int people() {
        int n = 0;
        for (Home h : this.homes.values()) {
            n += h.lost < 0 ? 1 : 0;
        }
        return n;
    }

    public boolean founded() {
        return this.founded;
    }

    /** {@code who} lives here: their home, the one they had or this one. */
    public Home settle(UUID who, int look, int x, int y, int z, long now) {
        Home h = this.homes.get(who);
        if (h == null) {
            h = new Home(who, look, x, y, z, -1);
            this.newest = now;
        } else if (h.lost >= 0) {
            h = new Home(who, look, h.x, h.y, h.z, -1);
        }
        this.homes.put(who, h);
        this.founded |= this.homes.size() >= LEAST;
        return h;
    }

    /** {@code who} still lives here but is of {@code look}'s trade from now on (or of none). True if they were of another. */
    public boolean turned(UUID who, int look) {
        Home h = this.homes.get(who);
        if (h == null || h.lost >= 0 || h.trade() == CivilianRules.trade(look)) {
            return false;
        }
        this.homes.put(who, new Home(who, look, h.x, h.y, h.z, h.lost));
        return true;
    }

    /** {@code who} died or moved away: their place is open. True if they lived here. */
    public boolean lose(UUID who, long now) {
        Home h = this.homes.get(who);
        if (h == null || h.lost >= 0) {
            return false;
        }
        this.homes.put(who, new Home(who, h.look, h.x, h.y, h.z, now));
        return true;
    }

    /** {@code who} has taken the open place {@code open}. */
    public Home take(Home open, UUID who, int look) {
        this.homes.remove(open.who);
        Home h = new Home(who, look, open.x, open.y, open.z, -1);
        this.homes.put(who, h);
        return h;
    }

    /** A new home stands open at (x, y, z) for someone of {@code look}, who may come at once ({@link #owed}). */
    public void open(int look, int x, int y, int z) {
        UUID who = UUID.randomUUID();
        this.homes.put(who, new Home(who, look, x, y, z, NEVER));
    }

    /** The one of {@code trade}, living here or lost, has their home at (x, y, z) from now on: who, or null if there is none. */
    public UUID house(SeaTalk.Trade trade, int x, int y, int z) {
        for (Home h : this.homes.values()) {
            if (h.trade() == trade) {
                this.homes.put(h.who, new Home(h.who, h.look, x, y, z, h.lost));
                return h.who;
            }
        }
        return null;
    }

    /**
     * The town has been built anew, or for the first time: {@code people} are the homes it has now. Whoever lived here keeps their trade and moves
     * into the first home of it that is free, or, where there is none, into one that stands empty of somebody of no trade, or shares one; the
     * homes nobody has taken stand open for somebody who may come at once.
     */
    public void anew(List<Folk.One> people) {
        List<Folk.One> free = new ArrayList<>(people);
        List<Home> old = new ArrayList<>(this.homes.values());
        this.homes.clear();
        List<Home> left = new ArrayList<>();
        for (Home h : old) {
            if (h.lost >= 0) {
                continue; // somebody gone long since: the homes are others now
            }
            Folk.One to = first(free, h.trade());
            if (to == null) {
                left.add(h);
            } else {
                free.remove(to);
                this.homes.put(h.who, new Home(h.who, h.look, to.x(), to.y(), to.z(), -1));
            }
        }
        int shared = 0;
        for (Home h : left) {
            Folk.One to = first(free, SeaTalk.Trade.TOWNSFOLK);
            if (to != null) {
                free.remove(to);
            } else if (people.isEmpty()) {
                this.homes.put(h.who, h);
                continue;
            } else {
                List<Folk.One> doors = people.stream().filter(o -> !o.within()).toList();
                doors = doors.isEmpty() ? people : doors;
                to = doors.get(shared++ % doors.size());
            }
            this.homes.put(h.who, new Home(h.who, h.look, to.x(), to.y(), to.z(), -1));
        }
        for (Folk.One o : free) {
            this.open(CivilianRules.lookOf(o.trade(), Math.floorMod(o.x() * 31 + o.z(), 16)), o.x(), o.y(), o.z());
        }
        this.founded |= this.homes.size() >= LEAST;
    }

    private static Folk.One first(List<Folk.One> of, SeaTalk.Trade trade) {
        for (Folk.One o : of) {
            if (o.trade() == trade) {
                return o;
            }
        }
        return null;
    }

    /** A home nobody has lived in yet, or null: {@code n} says which of them. */
    public Home fresh(int n) {
        List<Home> all = this.homes().stream().filter(h -> h.lost == NEVER).toList();
        return all.isEmpty() ? null : all.get(Math.floorMod(n, all.size()));
    }

    /** No one could come to the open home {@code h} now: the others come first. */
    public void last(Home h) {
        if (this.homes.remove(h.who, h)) {
            this.homes.put(h.who, h);
        }
    }

    private int of(SeaTalk.Trade trade) {
        int n = 0;
        for (Home h : this.homes.values()) {
            n += h.trade() == trade ? 1 : 0;
        }
        return n;
    }

    /** Who should come next, or null: a post never filled, then whoever's place has been open for a day. */
    public Owed owed(long now) {
        if (!this.founded) {
            return null;
        }
        for (Object[] post : POSTS) {
            SeaTalk.Trade trade = (SeaTalk.Trade) post[0];
            boolean built = trade != SeaTalk.Trade.MAYOR && trade != SeaTalk.Trade.NOBLE;
            if (this.of(trade) < (Integer) post[1] && (!built || now - this.newest >= SETTLED)) {
                return new Owed(trade, null);
            }
        }
        for (Home h : this.homes.values()) {
            if (h.lost == NEVER || h.lost > NEVER && now - h.lost >= OPEN) {
                return new Owed(h.trade(), h);
            }
        }
        return null;
    }

    /** How far {@code trade} goes from home. */
    public static double about(SeaTalk.Trade trade, boolean night) {
        return night ? ABOUT_NIGHT : trade == SeaTalk.Trade.MAYOR || trade == SeaTalk.Trade.NOBLE
            || trade == SeaTalk.Trade.DEALER || trade == SeaTalk.Trade.JEWELER ? ABOUT_POST : ABOUT;
    }

    /**
     * A stroll's end for one standing (dx, dz) from home who goes about {@code range} blocks: {@code turn} and {@code far} (0 to 1) say
     * which way and how far. From home: {x, z}. One out too far turns back for it.
     */
    public static double[] stroll(double dx, double dz, double range, double turn, double far) {
        double angle = turn * Math.PI * 2.0;
        double reach = 3.0 + far * 6.0;
        double l = Math.sqrt(dx * dx + dz * dz);
        if (l > range) {
            double to = Math.max(0.0, Math.min(range * 0.5, l - 12.0));
            return new double[] {dx / l * to, dz / l * to};
        }
        double x = dx + Math.cos(angle) * reach;
        double z = dz + Math.sin(angle) * reach;
        double out = Math.sqrt(x * x + z * z);
        return out <= range ? new double[] {x, z} : new double[] {x / out * range, z / out * range};
    }

    /** As it is saved. */
    public String text() {
        StringBuilder out = new StringBuilder().append(this.founded ? 1 : 0).append(',').append(this.newest);
        for (Home h : this.homes.values()) {
            out.append(';').append(h.who).append(',').append(h.look).append(',').append(h.x).append(',').append(h.y).append(',').append(h.z)
                .append(',').append(h.lost);
        }
        return out.toString();
    }

    /** Read back; null if it cannot be. */
    public static Town read(String text) {
        try {
            String[] parts = text.split(";");
            Town t = new Town();
            String[] head = parts[0].split(",");
            t.founded = head[0].equals("1");
            t.newest = Long.parseLong(head[1]);
            for (int i = 1; i < parts.length; i++) {
                String[] p = parts[i].split(",");
                UUID who = UUID.fromString(p[0]);
                t.homes.put(who, new Home(who, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                    Long.parseLong(p[5])));
            }
            return t;
        } catch (RuntimeException unreadable) {
            return null;
        }
    }
}
