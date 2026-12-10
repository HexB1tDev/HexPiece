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
    public int maxLevel = 500;

    /** Each attribute's effect: what a point gives, and how it levels off (the "scale" of 1 - e^(-points / scale)). */
    public double vitalityHealth = 2.0;
    public double enduranceReduction = 0.5;
    public double enduranceScale = 100.0;
    public double enduranceKnockback = 0.005;
    public double enduranceKnockbackMax = 0.6;
    public double combatBonus = 1.0;
    public double combatScale = 120.0;
    public double armamentBonus = 0.8;
    public double armamentGuard = 0.3;
    public double armamentDurability = 0.5;
    public double armamentScale = 120.0;
    public double visualDodge = 0.25;
    public double visualCatch = 0.5;
    public double visualRange = 32.0;
    public double visualScale = 100.0;
    public double conquerorRange = 0.6;
    public double conquerorStun = 0.8;
    public double conquerorPressure = 0.5;
    public double conquerorScale = 100.0;
    public double fruitBonus = 0.8;
    public double fruitScale = 120.0;
    public double expertiseSpeed = 1.0;
    public double expertiseRepair = 0.5;
    public double expertiseLuck = 3.0;
    public double expertiseScale = 100.0;

    /** Fruit points a move needs by its key (Z X C V B N M; M is a fruit's Awakening), and by a fruit's move's own name. */
    public final Map<String, Integer> keys = new LinkedHashMap<>(Map.of("Z", 0, "X", 5, "C", 10, "V", 20, "B", 30, "N", 40, "M", 50));
    public int awakening = 50;
    public final Map<String, Integer> moves = new HashMap<>();

    /** The XP each deed is worth (server/ProgressServer and, later, the quests). */
    public final Map<String, Double> xp = new LinkedHashMap<>();

    /** Phase 6: the timed world events: how often (real minutes, at random between), their countdown (seconds), each one's settings. */
    public double eventsEveryMin = 20.0;
    public double eventsEveryMax = 40.0;
    public int eventsCountdown = 180;
    public final Map<String, EventSetting> events = new LinkedHashMap<>();

    /** An event's settings: on at all, its length (real minutes), an average share's XP and emeralds, the least level to take part. */
    public record EventSetting(boolean on, int minutes, double xp, int emeralds, int level) {
    }

    /** {@code e}'s settings (its defaults unless the file says otherwise). */
    public EventSetting event(com.hexhaki.piece.event.WorldEvent e) {
        EventSetting s = this.events.get(e.key());
        return s != null ? s : new EventSetting(true, e.minutes, e.xp, e.emeralds, e.level);
    }

    public ProgressConfig() {
        for (com.hexhaki.piece.event.WorldEvent e : com.hexhaki.piece.event.WorldEvent.values()) {
            this.events.put(e.key(), new EventSetting(true, e.minutes, e.xp, e.emeralds, e.level));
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
            return this.awakening;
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
        Object levels = m.get("levels");
        if (levels instanceof Map<?, ?> l) {
            c.xpBase = num(l.get("xp_base"), c.xpBase, 1, 1e7);
            c.xpLinear = num(l.get("xp_linear"), c.xpLinear, 0, 1e6);
            c.xpSquare = num(l.get("xp_square"), c.xpSquare, 0, 1e5);
            c.maxLevel = (int) num(l.get("max_level"), c.maxLevel, 2, 10_000);
        }
        Object attributes = m.get("attributes");
        if (attributes instanceof Map<?, ?> a) {
            c.vitalityHealth = num(a.get("vitality_health_per_point"), c.vitalityHealth, 0, 100);
            c.enduranceReduction = num(a.get("endurance_reduction_most"), c.enduranceReduction, 0, 0.95);
            c.enduranceScale = num(a.get("endurance_scale"), c.enduranceScale, 1, 1e5);
            c.enduranceKnockback = num(a.get("endurance_knockback_per_point"), c.enduranceKnockback, 0, 1);
            c.enduranceKnockbackMax = num(a.get("endurance_knockback_most"), c.enduranceKnockbackMax, 0, 1);
            c.combatBonus = num(a.get("combat_bonus_most"), c.combatBonus, 0, 10);
            c.combatScale = num(a.get("combat_scale"), c.combatScale, 1, 1e5);
            c.armamentBonus = num(a.get("armament_bonus_most"), c.armamentBonus, 0, 10);
            c.armamentGuard = num(a.get("armament_guard_most"), c.armamentGuard, 0, 0.95);
            c.armamentDurability = num(a.get("armament_durability_most"), c.armamentDurability, 0, 10);
            c.armamentScale = num(a.get("armament_scale"), c.armamentScale, 1, 1e5);
            c.visualDodge = num(a.get("visual_dodge_most"), c.visualDodge, 0, 0.9);
            c.visualCatch = num(a.get("visual_catch_most"), c.visualCatch, 0, 1);
            c.visualRange = num(a.get("visual_range_most"), c.visualRange, 0, 256);
            c.visualScale = num(a.get("visual_scale"), c.visualScale, 1, 1e5);
            c.conquerorRange = num(a.get("conqueror_range_most"), c.conquerorRange, 0, 10);
            c.conquerorStun = num(a.get("conqueror_stun_most"), c.conquerorStun, 0, 10);
            c.conquerorPressure = num(a.get("conqueror_pressure_most"), c.conquerorPressure, 0, 10);
            c.conquerorScale = num(a.get("conqueror_scale"), c.conquerorScale, 1, 1e5);
            c.fruitBonus = num(a.get("fruit_bonus_most"), c.fruitBonus, 0, 10);
            c.fruitScale = num(a.get("fruit_scale"), c.fruitScale, 1, 1e5);
            c.expertiseSpeed = num(a.get("expertise_speed_most"), c.expertiseSpeed, 0, 10);
            c.expertiseRepair = num(a.get("expertise_repair_most"), c.expertiseRepair, 0, 10);
            c.expertiseLuck = num(a.get("expertise_luck_most"), c.expertiseLuck, 0, 10);
            c.expertiseScale = num(a.get("expertise_scale"), c.expertiseScale, 1, 1e5);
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
                        num(one.get("xp"), d.xp(), 0, 1e7), (int) num(one.get("emeralds"), d.emeralds(), 0, 10_000),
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
        s.append("  \"_note\": \"HexPiece progression. Edit and restart the server. XP from one level to the next: xp_base + xp_linear * level + xp_square * level^2. An attribute's effect grows as most * (1 - e^(-points / scale)).\",\n");
        s.append("  \"levels\": {\"xp_base\": ").append(n(this.xpBase)).append(", \"xp_linear\": ").append(n(this.xpLinear))
            .append(", \"xp_square\": ").append(n(this.xpSquare)).append(", \"max_level\": ").append(this.maxLevel).append("},\n");
        s.append("  \"attributes\": {\n");
        Object[][] a = {
            {"vitality_health_per_point", this.vitalityHealth}, {"endurance_reduction_most", this.enduranceReduction},
            {"endurance_scale", this.enduranceScale}, {"endurance_knockback_per_point", this.enduranceKnockback},
            {"endurance_knockback_most", this.enduranceKnockbackMax}, {"combat_bonus_most", this.combatBonus}, {"combat_scale", this.combatScale},
            {"armament_bonus_most", this.armamentBonus}, {"armament_guard_most", this.armamentGuard},
            {"armament_durability_most", this.armamentDurability}, {"armament_scale", this.armamentScale},
            {"visual_dodge_most", this.visualDodge}, {"visual_catch_most", this.visualCatch}, {"visual_range_most", this.visualRange},
            {"visual_scale", this.visualScale}, {"conqueror_range_most", this.conquerorRange}, {"conqueror_stun_most", this.conquerorStun},
            {"conqueror_pressure_most", this.conquerorPressure}, {"conqueror_scale", this.conquerorScale}, {"fruit_bonus_most", this.fruitBonus},
            {"fruit_scale", this.fruitScale}, {"expertise_speed_most", this.expertiseSpeed}, {"expertise_repair_most", this.expertiseRepair},
            {"expertise_luck_most", this.expertiseLuck}, {"expertise_scale", this.expertiseScale}};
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
                .append(", \"xp\": ").append(n(v.xp())).append(", \"emeralds\": ").append(v.emeralds()).append(", \"min_level\": ")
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
