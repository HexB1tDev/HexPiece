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
 * The owner's Progression list, phase 1: every number of the levels and the attributes (the owner: "All quest requirements, rewards,
 * durations and attribute bonuses must be configurable, persistent, server-authoritative"). Defaults here; a server's
 * {@code config/hexpiece-progression.json} (written with these defaults the first time, server/ProgressServer) overrides any of them;
 * the server sends the client what it shows (network/S2CProgress). Pure: read from fleet/MiniJson's maps.
 *
 * <p>Fruit moves unlock by points in the Fruit attribute (the owner: "Devil Fruit abilities unlock through Fruit attribute investment
 * instead of player levels"): by the key a move sits on, Z 0, X 5, C 10, V 20, B 30, N 40 and M (a fruit's Awakening, where it has one)
 * 50; a move named in {@link #moves} (by its fruit and name) needs its own number (the owner: "Requirements must be configurable per
 * fruit and ability").</p>
 */
public final class ProgressConfig {
    /** The levels: the XP from one level to the next is {@code base + linear * level + square * level^2}; the highest level. */
    public double xpBase = 50.0;
    public double xpLinear = 12.0;
    public double xpSquare = 0.35;
    /** The highest level (the owner, 5.6.9: "the max level should be like ... 5,000"). */
    public int maxLevel = 5000;

    /**
     * The file's version: a file older than this has the defaults that changed since in place of its own (version 2, 5.7.0: the
     * highest level 500 to 5000, Vitality levelling off at {@link #vitalityMost}) and is written again.
     */
    public static final int VERSION = 2;
    /** Whether the file read was older than {@link #VERSION} (server/ProgressServer writes it again). */
    public boolean stale;

    /**
     * 5.7.0, the one power system (the owner: "it should be different for each one of the things ... 100 points for visual being the
     * maximum ... each one equals like 1% ... Conquer can go up to 5,000 ... Fruit ... up to 5,000, also making it ridiculous at 5,000
     * ... Same for all the others ... a long time grinding thing"): each attribute takes at most {@link #caps} points (Visual 100, the
     * rest 5,000) and its effect grows in a straight line to its "at the top" value at the cap. Vitality: the first points give
     * {@code vitalityHealth} health each up to {@code vitalityMost} (Minecraft's own most health is 1024); every point past that makes
     * the player tougher (damage taken divided by up to {@code 1 + vitalityToughness} at the cap), the health bar showing the health so
     * gained.
     */
    public final int[] caps = {5000, 5000, 5000, 5000, 100, 5000, 5000, 5000};
    public double vitalityHealth = 2.0;
    public double vitalityMost = 1000.0;
    public double vitalityToughness = 9.0;
    public double enduranceReduction = 0.6;
    public double enduranceKnockbackMax = 1.0;
    public double combatBonus = 4.0;
    public double armamentBonus = 4.0;
    public double armamentGuard = 0.4;
    public double armamentDurability = 3.0;
    public double visualDodge = 1.0;
    public double visualCatch = 1.0;
    public double visualRange = 32.0;
    public double conquerorRange = 2.0;
    public double conquerorStun = 4.0;
    public double conquerorPressure = 4.0;
    public double fruitBonus = 9.0;
    public double expertiseSpeed = 3.0;
    public double expertiseRepair = 1.5;
    public double expertiseLuck = 5.0;

    /** The most points {@code a} takes. */
    public int cap(Attribute a) {
        return Math.max(1, this.caps[a.ordinal()]);
    }

    /**
     * Fruit points a move needs by its key (Z X C V B N M), and by a fruit's move's own name. A fruit's Awakening is the last thing its
     * leveling unlocks: it needs {@link #awakening}, and never less than ten points over the most any key needs (6.2.9).
     */
    public final Map<String, Integer> keys = new LinkedHashMap<>(Map.of("Z", 0, "X", 5, "C", 10, "V", 20, "B", 30, "N", 40, "M", 50));
    public int awakening = 60;
    public final Map<String, Integer> moves = new HashMap<>();

    /** The XP each deed is worth (server/ProgressServer and, later, the quests). */
    public final Map<String, Double> xp = new LinkedHashMap<>();

    /** Phase 6: the timed world events: how often (real minutes, at random between), their countdown (seconds), each one's settings. */
    public double eventsEveryMin = 20.0;
    public double eventsEveryMax = 40.0;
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

    /** A move's key letter as the kits write it ("Z", "[N]", "[M]", "LMB hold": the first letter of Z X C V B N M, else null). */
    public static String key(String raw) {
        if (raw == null) {
            return null;
        }
        String k = raw.replace("[", "").replace("]", "").trim().toUpperCase(Locale.ROOT);
        return k.length() >= 1 && "ZXCVBNM".indexOf(k.charAt(0)) >= 0 && (k.length() == 1 || !Character.isLetter(k.charAt(1)))
            ? k.substring(0, 1) : null;
    }

    /** The Fruit points {@code fruit}'s move {@code name} on key {@code rawKey} needs (0 for a move on no key of these). */
    public int fruitPoints(String fruit, String name, String rawKey) {
        Integer own = this.moves.get(moveKey(fruit, name));
        if (own != null) {
            return Math.max(0, own);
        }
        if (name != null && name.toLowerCase(Locale.ROOT).contains("awaken")) {
            int last = 0;
            for (int points : this.keys.values()) {
                last = Math.max(last, points);
            }
            return Math.max(this.awakening, last + 10); // the last unlock of all
        }
        String key = key(rawKey);
        return key == null ? 0 : Math.max(0, this.keys.getOrDefault(key, 0));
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
            if (version >= 2) {
                c.maxLevel = (int) num(l.get("max_level"), c.maxLevel, 2, 10_000);
            }
        }
        Object attributes = m.get("attributes");
        if (attributes instanceof Map<?, ?> a && version >= 2) { // an older file's attributes meant other things: the new defaults
            for (Attribute at : Attribute.values()) {
                c.caps[at.ordinal()] = (int) num(a.get(capKey(at)), c.caps[at.ordinal()], 1, 100_000);
            }
            c.vitalityHealth = num(a.get("vitality_health_per_point"), c.vitalityHealth, 0, 100);
            c.vitalityMost = num(a.get("vitality_health_most"), c.vitalityMost, 0, 1004);
            c.vitalityToughness = num(a.get("vitality_toughness_at_top"), c.vitalityToughness, 0, 1000);
            c.enduranceReduction = num(a.get("endurance_reduction_at_top"), c.enduranceReduction, 0, 0.95);
            c.enduranceKnockbackMax = num(a.get("endurance_knockback_at_top"), c.enduranceKnockbackMax, 0, 1);
            c.combatBonus = num(a.get("combat_bonus_at_top"), c.combatBonus, 0, 1000);
            c.armamentBonus = num(a.get("armament_bonus_at_top"), c.armamentBonus, 0, 1000);
            c.armamentGuard = num(a.get("armament_guard_at_top"), c.armamentGuard, 0, 0.95);
            c.armamentDurability = num(a.get("armament_durability_at_top"), c.armamentDurability, 0, 1000);
            c.visualDodge = num(a.get("visual_dodge_at_top"), c.visualDodge, 0, 1);
            c.visualCatch = num(a.get("visual_catch_at_top"), c.visualCatch, 0, 1);
            c.visualRange = num(a.get("visual_range_at_top"), c.visualRange, 0, 256);
            c.conquerorRange = num(a.get("conqueror_range_at_top"), c.conquerorRange, 0, 100);
            c.conquerorStun = num(a.get("conqueror_stun_at_top"), c.conquerorStun, 0, 100);
            c.conquerorPressure = num(a.get("conqueror_pressure_at_top"), c.conquerorPressure, 0, 100);
            c.fruitBonus = num(a.get("fruit_bonus_at_top"), c.fruitBonus, 0, 1000);
            c.expertiseSpeed = num(a.get("expertise_speed_at_top"), c.expertiseSpeed, 0, 100);
            c.expertiseRepair = num(a.get("expertise_repair_at_top"), c.expertiseRepair, 0, 100);
            c.expertiseLuck = num(a.get("expertise_luck_at_top"), c.expertiseLuck, 0, 100);
        }
        Object unlocks = m.get("fruit_unlocks");
        if (unlocks instanceof Map<?, ?> u) {
            if (u.get("keys") instanceof Map<?, ?> keys) {
                for (Map.Entry<?, ?> e : keys.entrySet()) {
                    String k = key(String.valueOf(e.getKey()));
                    if (k != null) {
                        c.keys.put(k, (int) num(e.getValue(), c.keys.getOrDefault(k, 0), 0, 100_000));
                    }
                }
            }
            c.awakening = (int) num(u.get("awakening"), c.awakening, 0, 100_000);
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
        s.append("  \"_note\": \"HexPiece progression. Edit and restart the server. XP from one level to the next: xp_base + xp_linear * level + xp_square * level^2. Each attribute takes at most its max_points; its effect grows in a straight line to its at_top value there. Vitality: health_per_point each up to vitality_health_most (Minecraft's own most is 1024), then tougher (damage divided by up to 1 + vitality_toughness_at_top).\",\n");
        s.append("  \"version\": ").append(VERSION).append(",\n");
        s.append("  \"levels\": {\"xp_base\": ").append(n(this.xpBase)).append(", \"xp_linear\": ").append(n(this.xpLinear))
            .append(", \"xp_square\": ").append(n(this.xpSquare)).append(", \"max_level\": ").append(this.maxLevel).append("},\n");
        s.append("  \"attributes\": {\n");
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        for (Attribute at : Attribute.values()) {
            rows.add(new Object[] {capKey(at), (double) this.caps[at.ordinal()]});
        }
        Object[][] more = {
            {"vitality_health_per_point", this.vitalityHealth}, {"vitality_health_most", this.vitalityMost},
            {"vitality_toughness_at_top", this.vitalityToughness}, {"endurance_reduction_at_top", this.enduranceReduction},
            {"endurance_knockback_at_top", this.enduranceKnockbackMax}, {"combat_bonus_at_top", this.combatBonus},
            {"armament_bonus_at_top", this.armamentBonus}, {"armament_guard_at_top", this.armamentGuard},
            {"armament_durability_at_top", this.armamentDurability}, {"visual_dodge_at_top", this.visualDodge},
            {"visual_catch_at_top", this.visualCatch}, {"visual_range_at_top", this.visualRange},
            {"conqueror_range_at_top", this.conquerorRange}, {"conqueror_stun_at_top", this.conquerorStun},
            {"conqueror_pressure_at_top", this.conquerorPressure}, {"fruit_bonus_at_top", this.fruitBonus},
            {"expertise_speed_at_top", this.expertiseSpeed}, {"expertise_repair_at_top", this.expertiseRepair},
            {"expertise_luck_at_top", this.expertiseLuck}};
        rows.addAll(java.util.Arrays.asList(more));
        Object[][] a = rows.toArray(new Object[0][]);
        for (int i = 0; i < a.length; i++) {
            s.append("    \"").append(a[i][0]).append("\": ").append(n((Double) a[i][1])).append(i + 1 < a.length ? ",\n" : "\n");
        }
        s.append("  },\n");
        s.append("  \"fruit_unlocks\": {\"keys\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : this.keys.entrySet()) {
            s.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        s.append("}, \"awakening\": ").append(this.awakening).append(", \"moves\": {");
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

    /** The keys the Fruit page lists, in key order. */
    public List<String> keyOrder() {
        return List.of("Z", "X", "C", "V", "B", "N", "M");
    }
}
