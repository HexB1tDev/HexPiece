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
package com.hexhaki.piece.treasure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntUnaryOperator;

/**
 * Who has a share in a great foe's fall, and how often anything great pays the same player (pure). Everyone who did a real part of the
 * fighting has a chest of their own; nobody is ahead of anybody, and nobody is paid for a single blow. What has paid a player rests for that
 * player alone: the others find it as they left it.
 */
public final class Shares {
    /** A warlord, a vault or a relic's stone that has paid a player pays them again after this long (ticks: three hours of the world's time). */
    public static final long REST = 216_000L;
    /** What an old ruin keeps for a player lies there again after this long (ticks: a day of the world's time). */
    public static final long RUIN = 1_728_000L;
    /** The part of all that the players dealt that makes a fighter: this share of it, or this part of an even share where there are many. */
    static final double LEAST = 0.05;
    static final double EVEN = 0.25;
    /** How many times in a hundred a foe beaten before gives up the blade it guards; the first time it always does. */
    public static final int BLADE = 12;
    /** What a foe that has paid not long ago is still worth in XP and renown. */
    public static final double AGAIN = 0.25;

    private static final class Part {
        final String name;
        double dealt;

        Part(String name) {
            this.name = name;
        }
    }

    private final Map<UUID, Part> parts = new LinkedHashMap<>();
    /** Whose blow is on its way, and what the foe had before it. */
    private UUID striker;
    private String called = "";
    private double had;

    /** {@code dealt} of its health taken by the player {@code who}. */
    public void add(UUID who, String name, double dealt) {
        if (dealt > 0.0 && dealt < Double.POSITIVE_INFINITY) {
            this.parts.computeIfAbsent(who, id -> new Part(name)).dealt += dealt;
        }
    }

    /** {@code who} strikes it while it has {@code had} of its health: what comes of that is theirs once it {@link #lands}. */
    public void strikes(UUID who, String name, double had) {
        this.striker = who;
        this.called = name;
        this.had = had;
    }

    /** The blow has landed and left it {@code now}; told before anyone is paid for its fall too, so that the last blow counts. */
    public void lands(double now) {
        UUID who = this.striker;
        this.striker = null;
        if (who != null) {
            this.add(who, this.called, this.had - Math.max(0.0, now));
        }
    }

    public void clear() {
        this.striker = null;
        this.parts.clear();
    }

    /** Whether {@code who} hurt it at all. */
    public boolean hurt(UUID who) {
        return this.parts.containsKey(who);
    }

    /** Everyone who did a real part of it, whoever did most first. */
    public List<UUID> fought() {
        double all = 0.0;
        for (Part p : this.parts.values()) {
            all += p.dealt;
        }
        double least = all * Math.min(LEAST, EVEN / Math.max(1, this.parts.size()));
        List<UUID> out = new ArrayList<>();
        this.parts.forEach((id, p) -> {
            if (p.dealt >= least) {
                out.add(id);
            }
        });
        out.sort((a, b) -> Double.compare(this.parts.get(b).dealt, this.parts.get(a).dealt));
        return out;
    }

    /** Everyone who hurt it, but too little for a share. */
    public List<UUID> grazed() {
        List<UUID> out = new ArrayList<>(this.parts.keySet());
        out.removeAll(this.fought());
        return out;
    }

    public String name(UUID who) {
        Part p = this.parts.get(who);
        return p == null ? "" : p.name;
    }

    // ------------------------------------------------------------------------------------------------------------- kept
    public String text() {
        StringBuilder out = new StringBuilder();
        this.parts.forEach((id, p) -> out.append(out.length() > 0 ? ";" : "").append(id).append(' ').append(p.dealt).append(' ').append(p.name));
        return out.toString();
    }

    /** What {@link #text} said; whoever cannot be made out of it is left out. */
    public void read(String text) {
        this.parts.clear();
        for (String one : text.split(";")) {
            String[] w = one.split(" ", 3);
            if (w.length == 3) {
                try {
                    this.add(UUID.fromString(w[0]), w[2], Double.parseDouble(w[1]));
                } catch (IllegalArgumentException other) {
                    // not one of its own lines
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- how often
    /** How long yet until what paid at {@code at} (null: never) pays again after {@code rest} ticks; 0: it does. A clock set back counts as over. */
    public static long left(Long at, long now, long rest) {
        return at == null || now < at || now - at >= rest ? 0L : rest - (now - at);
    }

    /** Whether the blade is in the chest: always {@code first}, now and then after. */
    public static boolean blade(boolean first, IntUnaryOperator rand) {
        return first || rand.applyAsInt(100) < BLADE;
    }

    /** {@code ticks} as it is told: "2 h 10 min", "40 min", "under a minute". */
    public static String told(long ticks) {
        long minutes = (ticks + 599L) / 1200L;
        if (minutes < 1L) {
            return "under a minute";
        }
        return minutes < 60L ? minutes + " min" : minutes % 60L == 0L ? minutes / 60L + " h" : String.format(Locale.ROOT, "%d h %d min", minutes / 60L, minutes % 60L);
    }
}
