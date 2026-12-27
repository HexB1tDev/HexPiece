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
package com.hexhaki.piece.progress;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Every number of the levels, the attributes and the fruits' prices. Defaults here; a server's {@code config/hexpiece-progression.json}
 * (written with these defaults the first time, server/ProgressServer) overrides any of them; the server sends the client what it shows
 * (network/S2CProgress). Pure: read from fleet/MiniJson's maps.
 *
 * <p>A fruit's moves are bought one by one with skill points in the Fruit tab: each costs what its weight costs ({@link MoveBook}), or its
 * own number in {@link #moves} (by its fruit and name).</p>
 */
public final class ProgressConfig {
    /** The levels: the XP from one level to the next is {@code base + linear * level + square * level^2}; the highest level. */
    public double xpBase = 50.0;
    public double xpLinear = 12.0;
    public double xpSquare = 0.35;
    /** Levels have no end anyone is told of; the counting stops quietly here. */
    public int maxLevel = 9999;

    /**
     * The file's version. A file from before version 3 (four masteries and three Haki of 100 points each, no level cap, a fruit's moves
     * bought by their weight) keeps its experience and event settings and takes everything else anew. Version 4 made Vitality weaker: a
     * version 3 file that still has the Vitality it was written with ({@link #VITALITY_3}) takes the new one, one that set its own keeps it.
     * Version 5 made the world's events seldom, in the same way ({@link #EVENTS_4}).
     */
    public static final int VERSION = 5;
    /** Vitality's health a point, its most health and its toughness in version 3. */
    private static final double[] VITALITY_3 = {20.0, 1000.0, 9.0};
    /** The real minutes between two events in version 4, at least and at most. */
    private static final double[] EVENTS_4 = {20.0, 40.0};
    /** Whether the file read was older than {@link #VERSION} (server/ProgressServer writes it again). */
    public boolean stale;

    /**
     * Each attribute takes at most {@link #caps} points, and its effect grows in a straight line to its "at the top" value there.
     * Strength: a fruit's, an ability's and a Haki punch's damage. Stamina: the pool of Energy every Haki burns. Vitality: the first half
     * of the points give health up to {@code vitalityMost} (Minecraft's own most health is 1024), the second half make the player tougher
     * (damage taken divided by up to {@code 1 + vitalityToughness}), the health bar showing the health so gained. Armament and Visual: the
     * share of their Haki's Energy no longer burnt, and Visual's chance to slip a blow, from {@code visualDodgeBase} up. Conqueror: the
     * release's and the gust's range, up to {@code 1 + conquerorRange} times.
     */
    public final int[] caps = {100, 100, 100, 100, 100, 100, 100};
    public double strengthBonus = 2.0;
    public double staminaBase = 200.0;
    public double staminaBonus = 800.0;
    public double vitalityHealth = 16.0;
    public double vitalityMost = 800.0;
    public double vitalityToughness = 5.0;
    public double expertiseSpeed = 3.0;
    public double expertiseRepair = 1.5;
    public double expertiseLuck = 5.0;
    public double armamentSaving = 0.6;
    public double visualSaving = 0.5;
    public double visualDodgeBase = 0.25;
    public double visualDodge = 0.8;
    public double conquerorRange = 2.0;
    /**
     * What the first Legend rank of a Haki adds (ProgressRules.legendary says how much each later one does): to what Armament adds to a hit,
     * to what its coat keeps off, to the Conqueror's range, to how long it holds whom it fells, and to its weight in a clash of wills.
     */
    public double legendArmament = 0.25;
    public double legendGuard = 0.06;
    public double legendRange = 0.1;
    public double legendHold = 0.1;
    public double legendWill = 200.0;

    /** The most points {@code a} takes. */
    public int cap(Attribute a) {
        return Math.max(1, this.caps[a.ordinal()]);
    }

    /** What a move of each weight costs to unlock, and the fruit moves with a price of their own (moveKey). */
    public final Map<MoveBook.Weight, Integer> prices = new java.util.EnumMap<>(MoveBook.Weight.class);
    public final Map<String, Integer> moves = new HashMap<>();
    /** Every fruit move's rest is multiplied by this. */
    public double cooldowns = 1.0;

    /** The XP each deed is worth (server/ProgressServer and, later, the quests). */
    public final Map<String, Double> xp = new LinkedHashMap<>();

    /** Phase 6: the timed world events: how often (real minutes, at random between), their countdown (seconds), each one's settings. */
    public double eventsEveryMin = 90.0;
    public double eventsEveryMax = 180.0;
    public int eventsCountdown = 180;
    public final Map<String, EventSetting> events = new LinkedHashMap<>();

    /** An event's settings: on at all, its length (real minutes), an average share's XP and Hexes, the least level to take part. */
    public record EventSetting(boolean on, int minutes, double xp, int hexes, int level) {
    }

    /** {@code e}'s settings (its defaults unless the file says otherwise). */
    public EventSetting event(com.hexhaki.piece.event.WorldEvent e) {
        EventSetting s = this.events.get(e.key());
        return s != null ? s : new EventSetting(true, e.minutes, e.xp, e.hexes, e.level);
    }

    public ProgressConfig() {
        for (MoveBook.Weight w : MoveBook.Weight.values()) {
            this.prices.put(w, w.price);
        }
        for (com.hexhaki.piece.event.WorldEvent e : com.hexhaki.piece.event.WorldEvent.values()) {
            this.events.put(e.key(), new EventSetting(true, e.minutes, e.xp, e.hexes, e.level));
        }
        this.xp.put("kill_per_health", 0.5);
        this.xp.put("npc_factor", 2.0);
        this.xp.put("player_factor", 3.0);
        this.xp.put("sea_beast", 600.0);
        this.xp.put("ship_sunk", 400.0);
        this.xp.put("dish", 12.0);
        this.xp.put("new_dish", 40.0);
        this.xp.put("fish", 6.0);
        this.xp.put("repair_per_100", 15.0);
        this.xp.put("treasure", 300.0);
        this.xp.put("robbery", 60.0);
        this.xp.put("kill_cap", 400.0);
        this.xp.put("legend", 5000.0);
    }

    /** The one in use (the server's after it loads; the client's as the server sent it). */
    private static volatile ProgressConfig current = new ProgressConfig();

    public static ProgressConfig get() {
        return current;
    }

    public static void use(ProgressConfig config) {
        current = config == null ? new ProgressConfig() : config;
    }

    public double xp(String deed) {
        return this.xp.getOrDefault(deed, 0.0);
    }

    /** The points {@code fruit}'s move {@code name} costs ({@code line}: its line in the book); a gift of the fruit or its form nothing. */
    public int price(String fruit, String name, MoveBook.Line line) {
        Integer own = this.moves.get(moveKey(fruit, name));
        if (own != null) {
            return Math.max(0, own);
        }
        return line == null || line.gift() ? 0 : Math.max(0, this.prices.getOrDefault(line.weight(), line.weight().price));
    }

    static String moveKey(String fruit, String name) {
        return (fruit == null ? "" : fruit.toUpperCase(Locale.ROOT)) + "/" + (name == null ? "" : name.toLowerCase(Locale.ROOT));
    }

    // ------------------------------------------------------------------------------------------------------------ reading and writing

    /** This config with what {@code json} (MiniJson's map of the file) sets: unknown keys and wrong types left at their defaults. */
    @SuppressWarnings("unchecked")
    public static ProgressConfig read(Object json) {
        ProgressConfig c = new ProgressConfig();
        if (!(json instanceof Map<?, ?> root)) {
            return c;
        }
        Map<String, Object> m = (Map<String, Object>) root;
        int version = (int) num(m.get("version"), 1, 1, 1_000);
        c.stale = version < VERSION;
        Object levels = m.get("levels");
        if (levels instanceof Map<?, ?> l) {
            c.xpBase = num(l.get("xp_base"), c.xpBase, 1, 1e7);
            c.xpLinear = num(l.get("xp_linear"), c.xpLinear, 0, 1e6);
            c.xpSquare = num(l.get("xp_square"), c.xpSquare, 0, 1e5);
            if (version >= 3) {
                c.maxLevel = (int) num(l.get("max_level"), c.maxLevel, 2, 9999);
            }
        }
        Object attributes = m.get("attributes");
        if (attributes instanceof Map<?, ?> a && version >= 3) { // an older file's attributes were others: the new defaults
            for (Attribute at : Attribute.values()) {
                c.caps[at.ordinal()] = (int) num(a.get(capKey(at)), c.caps[at.ordinal()], 1, 100_000);
            }
            c.strengthBonus = num(a.get("strength_bonus_at_top"), c.strengthBonus, 0, 1000);
            c.staminaBase = num(a.get("stamina_energy_at_start"), c.staminaBase, 10, 1e6);
            c.staminaBonus = num(a.get("stamina_energy_added_at_top"), c.staminaBonus, 0, 1e6);
            c.vitalityHealth = num(a.get("vitality_health_per_point"), c.vitalityHealth, 0, 1000);
            c.vitalityMost = num(a.get("vitality_health_most"), c.vitalityMost, 0, 1004);
            c.vitalityToughness = num(a.get("vitality_toughness_at_top"), c.vitalityToughness, 0, 1000);
            if (version < 4 && c.vitalityHealth == VITALITY_3[0] && c.vitalityMost == VITALITY_3[1] && c.vitalityToughness == VITALITY_3[2]) {
                ProgressConfig now = new ProgressConfig();
                c.vitalityHealth = now.vitalityHealth;
                c.vitalityMost = now.vitalityMost;
                c.vitalityToughness = now.vitalityToughness;
            }
            c.expertiseSpeed = num(a.get("expertise_speed_at_top"), c.expertiseSpeed, 0, 100);
            c.expertiseRepair = num(a.get("expertise_repair_at_top"), c.expertiseRepair, 0, 100);
            c.expertiseLuck = num(a.get("expertise_luck_at_top"), c.expertiseLuck, 0, 100);
            c.armamentSaving = num(a.get("armament_energy_saved_at_top"), c.armamentSaving, 0, 1);
            c.visualSaving = num(a.get("visual_energy_saved_at_top"), c.visualSaving, 0, 1);
            c.visualDodgeBase = num(a.get("visual_dodge_at_start"), c.visualDodgeBase, 0, 1);
            c.visualDodge = num(a.get("visual_dodge_at_top"), c.visualDodge, 0, 1);
            c.conquerorRange = num(a.get("conqueror_range_at_top"), c.conquerorRange, 0, 100);
            c.legendArmament = num(a.get("legend_armament_power"), c.legendArmament, 0, 100);
            c.legendGuard = num(a.get("legend_armament_guard"), c.legendGuard, 0, 100);
            c.legendRange = num(a.get("legend_conqueror_range"), c.legendRange, 0, 100);
            c.legendHold = num(a.get("legend_conqueror_hold"), c.legendHold, 0, 100);
            c.legendWill = num(a.get("legend_conqueror_will"), c.legendWill, 0, 100_000);
        }
        if (m.get("fruits") instanceof Map<?, ?> u) {
            if (u.get("prices") instanceof Map<?, ?> prices) {
                for (MoveBook.Weight w : MoveBook.Weight.values()) {
                    c.prices.put(w, (int) num(prices.get(w.name().toLowerCase(Locale.ROOT)), c.prices.get(w), 0, 100_000));
                }
            }
            c.cooldowns = num(u.get("cooldown_times"), c.cooldowns, 0.05, 20);
            if (u.get("moves") instanceof Map<?, ?> fruits) {
                for (Map.Entry<?, ?> f : fruits.entrySet()) {
                    if (f.getValue() instanceof Map<?, ?> moves) {
                        for (Map.Entry<?, ?> mv : moves.entrySet()) {
                            c.moves.put(moveKey(String.valueOf(f.getKey()), String.valueOf(mv.getKey())), (int) num(mv.getValue(), 0, 0, 100_000));
                        }
                    }
                }
            }
        }
        if (m.get("events") instanceof Map<?, ?> ev) {
            c.eventsEveryMin = num(ev.get("every_least_minutes"), c.eventsEveryMin, 1, 10_000);
            c.eventsEveryMax = num(ev.get("every_most_minutes"), c.eventsEveryMax, c.eventsEveryMin, 10_000);
            if (version < 5 && c.eventsEveryMin == EVENTS_4[0] && c.eventsEveryMax == EVENTS_4[1]) {
                ProgressConfig now = new ProgressConfig();
                c.eventsEveryMin = now.eventsEveryMin;
                c.eventsEveryMax = now.eventsEveryMax;
            }
            c.eventsCountdown = (int) num(ev.get("countdown_seconds"), c.eventsCountdown, 0, 3600);
            for (com.hexhaki.piece.event.WorldEvent e : com.hexhaki.piece.event.WorldEvent.values()) {
                if (ev.get(e.key()) instanceof Map<?, ?> one) {
                    EventSetting d = c.events.get(e.key());
                    boolean on = one.get("on") instanceof Boolean b ? b : d.on();
                    c.events.put(e.key(), new EventSetting(on, (int) num(one.get("minutes"), d.minutes(), 1, 240),
                        num(one.get("xp"), d.xp(), 0, 1e7), (int) (one.get("hexes") == null && one.get("emeralds") != null
                        ? num(one.get("emeralds"), 0, 0, 10_000) * com.hexhaki.piece.hexes.HexRules.GEM // a file from before Hexes
                        : num(one.get("hexes"), d.hexes(), 0, 250_000)),
                        (int) num(one.get("min_level"), d.level(), 1, 100_000)));
                }
            }
        }
        if (m.get("xp") instanceof Map<?, ?> x) {
            for (Map.Entry<?, ?> e : x.entrySet()) {
                String k = String.valueOf(e.getKey());
                if (c.xp.containsKey(k)) {
                    c.xp.put(k, num(e.getValue(), c.xp.get(k), 0, 1e7));
                }
            }
        }
        return c;
    }

    static String capKey(Attribute a) {
        return a.name().toLowerCase(Locale.ROOT) + "_max_points";
    }

    static double num(Object v, double fallback, double least, double most) {
        if (!(v instanceof Number n) || Double.isNaN(n.doubleValue()) || Double.isInfinite(n.doubleValue())) {
            return fallback;
        }
        return Math.max(least, Math.min(most, n.doubleValue()));
    }

    /** The defaults as the file is first written (every key read() knows, a short note on each section). */
    public String write() {
        StringBuilder s = new StringBuilder();
        s.append("{\n");
        s.append("  \"_note\": \"HexPiece progression. Edit and restart the server. XP from one level to the next: xp_base + xp_linear * level + xp_square * level^2. Each attribute takes at most its max_points; its effect grows in a straight line to its at_top value there. A Haki goes on past them, a Legend rank for each time they are filled: legend_ is what the first adds (each later one less, without end). fruits: what a move of each weight costs in the Fruit tab, how many times as long every fruit cooldown is, and a price of its own for a move by its fruit and name.\",\n");
        s.append("  \"version\": ").append(VERSION).append(",\n");
        s.append("  \"levels\": {\"xp_base\": ").append(n(this.xpBase)).append(", \"xp_linear\": ").append(n(this.xpLinear))
            .append(", \"xp_square\": ").append(n(this.xpSquare)).append(", \"max_level\": ").append(this.maxLevel).append("},\n");
        s.append("  \"attributes\": {\n");
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        for (Attribute at : Attribute.values()) {
            rows.add(new Object[] {capKey(at), (double) this.caps[at.ordinal()]});
        }
        Object[][] more = {
            {"strength_bonus_at_top", this.strengthBonus}, {"stamina_energy_at_start", this.staminaBase},
            {"stamina_energy_added_at_top", this.staminaBonus}, {"vitality_health_per_point", this.vitalityHealth},
            {"vitality_health_most", this.vitalityMost}, {"vitality_toughness_at_top", this.vitalityToughness},
            {"expertise_speed_at_top", this.expertiseSpeed}, {"expertise_repair_at_top", this.expertiseRepair},
            {"expertise_luck_at_top", this.expertiseLuck}, {"armament_energy_saved_at_top", this.armamentSaving},
            {"visual_energy_saved_at_top", this.visualSaving}, {"visual_dodge_at_start", this.visualDodgeBase},
            {"visual_dodge_at_top", this.visualDodge}, {"conqueror_range_at_top", this.conquerorRange},
            {"legend_armament_power", this.legendArmament}, {"legend_armament_guard", this.legendGuard},
            {"legend_conqueror_range", this.legendRange}, {"legend_conqueror_hold", this.legendHold}, {"legend_conqueror_will", this.legendWill}};
        rows.addAll(java.util.Arrays.asList(more));
        Object[][] a = rows.toArray(new Object[0][]);
        for (int i = 0; i < a.length; i++) {
            s.append("    \"").append(a[i][0]).append("\": ").append(n((Double) a[i][1])).append(i + 1 < a.length ? ",\n" : "\n");
        }
        s.append("  },\n");
        s.append("  \"fruits\": {\"prices\": {");
        int k = 0;
        for (MoveBook.Weight w : MoveBook.Weight.values()) {
            s.append(k++ == 0 ? "" : ", ").append('"').append(w.name().toLowerCase(Locale.ROOT)).append("\": ").append(this.prices.get(w));
        }
        s.append("}, \"cooldown_times\": ").append(n(this.cooldowns)).append(", \"moves\": {");
        Map<String, Map<String, Integer>> byFruit = new java.util.TreeMap<>();
        for (Map.Entry<String, Integer> e : this.moves.entrySet()) {
            int cut = e.getKey().indexOf('/');
            byFruit.computeIfAbsent(e.getKey().substring(0, cut), f -> new java.util.TreeMap<>()).put(e.getKey().substring(cut + 1), e.getValue());
        }
        int f = 0;
        for (Map.Entry<String, Map<String, Integer>> fruit : byFruit.entrySet()) {
            s.append(f++ == 0 ? "" : ", ").append('"').append(quote(fruit.getKey())).append("\": {");
            int m = 0;
            for (Map.Entry<String, Integer> mv : fruit.getValue().entrySet()) {
                s.append(m++ == 0 ? "" : ", ").append('"').append(quote(mv.getKey())).append("\": ").append(mv.getValue());
            }
            s.append('}');
        }
        s.append("}},\n");
        s.append("  \"events\": {\"every_least_minutes\": ").append(n(this.eventsEveryMin)).append(", \"every_most_minutes\": ")
            .append(n(this.eventsEveryMax)).append(", \"countdown_seconds\": ").append(this.eventsCountdown);
        for (Map.Entry<String, EventSetting> e : this.events.entrySet()) {
            EventSetting v = e.getValue();
            s.append(",\n    \"").append(e.getKey()).append("\": {\"on\": ").append(v.on()).append(", \"minutes\": ").append(v.minutes())
                .append(", \"xp\": ").append(n(v.xp())).append(", \"hexes\": ").append(v.hexes()).append(", \"min_level\": ")
                .append(v.level()).append('}');
        }
        s.append("},\n");
        s.append("  \"xp\": {");
        k = 0;
        for (Map.Entry<String, Double> e : this.xp.entrySet()) {
            s.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(n(e.getValue()));
        }
        s.append("}\n}\n");
        return s.toString();
    }

    static String quote(String text) {
        StringBuilder out = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (ch == '"' || ch == '\\') {
                out.append('\\');
            }
            if (ch >= ' ') {
                out.append(ch);
            }
        }
        return out.toString();
    }

    static String n(double v) {
        return v == Math.rint(v) && Math.abs(v) < 1e15 ? String.valueOf((long) v) : String.valueOf(v);
    }
}
