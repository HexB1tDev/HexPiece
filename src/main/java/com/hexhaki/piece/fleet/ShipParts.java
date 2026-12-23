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

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 7.1.9: what a ship is built from (pure): the parts made at a crafting table (her keel, bow, midship and stern sections, her mast, sail,
 * helm and anchor, and the three hulls put together from them) and the ships put together from those parts. Read from
 * {@code data/hexhaki/ship_parts.json}, the one list the recipes, the names and the icons are made from too (tools/ship_parts.py), so the
 * shipwright's counter (ui/CounterView) always shows and takes exactly what the crafting table does.
 */
public final class ShipParts {
    /** A part's item: {@code id} "ship_mast", its name, a line about it, how many stack. */
    public record Made(String id, String name, String note, int stack) {
    }

    static final String SPACE = "hexhaki:";
    /** A ship's own item: this and her type's id. */
    public static final String SHIP = SPACE + "fleet_";

    /** The parts by item id ("hexhaki:ship_mast"), in the list's order. */
    private static final Map<String, Made> PARTS = new LinkedHashMap<>();
    /** Each part's and each ship's recipe: nine ingredients (a tag as "#minecraft:planks"), an empty place "". */
    private static final Map<String, String[]> GRIDS = new LinkedHashMap<>();
    /** Each ship's hull part, by the ship's item id. */
    private static final Map<String, String> HULLS = new LinkedHashMap<>();

    static {
        load();
    }

    private ShipParts() {
    }

    private static void load() {
        try (InputStream in = ShipParts.class.getResourceAsStream("/data/hexhaki/ship_parts.json")) {
            if (in == null) {
                throw new IllegalStateException("the jar has no data/hexhaki/ship_parts.json");
            }
            Map<String, Object> root = ShipTypes.obj(MiniJson.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8)), "ship parts");
            Map<String, Object> key = ShipTypes.obj(root.get("key"), "ship parts' key");
            for (Object o : ShipTypes.list(root.get("parts"), "ship parts")) {
                Map<String, Object> p = ShipTypes.obj(o, "ship part");
                String id = ShipTypes.str(p.get("id"), "ship part's id");
                PARTS.put(SPACE + id, new Made(id, ShipTypes.str(p.get("name"), id), ShipTypes.str(p.get("note"), id),
                    ((Number) p.get("stack")).intValue()));
                GRIDS.put(SPACE + id, grid(ShipTypes.list(p.get("pattern"), id), key, ""));
            }
            for (Map.Entry<String, Object> e : ShipTypes.obj(root.get("ships"), "ships' recipes").entrySet()) {
                Map<String, Object> s = ShipTypes.obj(e.getValue(), e.getKey());
                String hull = SPACE + ShipTypes.str(s.get("hull"), e.getKey());
                HULLS.put(SHIP + e.getKey(), hull);
                GRIDS.put(SHIP + e.getKey(), grid(ShipTypes.list(s.get("pattern"), e.getKey()), key, hull));
            }
        } catch (IOException failure) {
            throw new IllegalStateException("data/hexhaki/ship_parts.json could not be read", failure);
        }
    }

    private static String[] grid(List<?> pattern, Map<String, Object> key, String hull) {
        String[] out = new String[9];
        java.util.Arrays.fill(out, "");
        for (int y = 0; y < pattern.size(); y++) {
            String row = String.valueOf(pattern.get(y));
            for (int x = 0; x < row.length(); x++) {
                char c = row.charAt(x);
                if (c != ' ') {
                    out[y * 3 + x] = c == 'H' ? hull : ShipTypes.str(key.get(String.valueOf(c)), "ship parts' key " + c);
                }
            }
        }
        return out;
    }

    /** Every part, in the list's order. */
    public static List<Made> parts() {
        return new ArrayList<>(PARTS.values());
    }

    /** The part whose item is {@code item} (null: none of the ships' parts). */
    public static Made part(String item) {
        return PARTS.get(item);
    }

    /** Whether {@code item} is made from a recipe of this list (a part or a ship). */
    public static boolean made(String item) {
        return GRIDS.containsKey(item);
    }

    /** {@code item}'s recipe: nine ingredients, row by row, "" an empty place (null: not made here). */
    public static String[] grid(String item) {
        String[] g = GRIDS.get(item);
        return g == null ? null : g.clone();
    }

    /** What one {@code item} takes: a ship's hull first, then its parts, then what else, each once with its count. */
    public static List<Shipwright.Part> cost(String item) {
        Map<String, Integer> count = new LinkedHashMap<>();
        String hull = HULLS.get(item);
        if (hull != null) {
            count.put(hull, 0);
        }
        for (boolean parts : new boolean[] {true, false}) {
            for (String id : GRIDS.getOrDefault(item, new String[0])) {
                if (!id.isEmpty() && PARTS.containsKey(id) == parts) {
                    count.merge(id, 1, Integer::sum);
                }
            }
        }
        List<Shipwright.Part> out = new ArrayList<>();
        count.forEach((id, n) -> out.add(new Shipwright.Part(id, n)));
        return out;
    }

    /** What {@code item} takes in all, from the raw materials up. */
    public static List<Shipwright.Part> raw(String item) {
        Map<String, Integer> count = new LinkedHashMap<>();
        raw(item, count);
        List<Shipwright.Part> out = new ArrayList<>();
        count.forEach((id, n) -> out.add(new Shipwright.Part(id, n)));
        return out;
    }

    private static void raw(String item, Map<String, Integer> count) {
        for (String id : GRIDS.getOrDefault(item, new String[0])) {
            if (GRIDS.containsKey(id)) {
                raw(id, count);
            } else if (!id.isEmpty()) {
                count.merge(id, 1, Integer::sum);
            }
        }
    }

    /** Every ingredient any recipe here takes. */
    public static Set<String> ingredients() {
        Set<String> out = new LinkedHashSet<>();
        for (String[] g : GRIDS.values()) {
            for (String id : g) {
                if (!id.isEmpty()) {
                    out.add(id);
                }
            }
        }
        return out;
    }

    /** The item of a ship of type {@code ship}. */
    public static String item(String ship) {
        return SHIP + ship;
    }

    /** The hull part a ship of type {@code ship} is built on. */
    public static String hull(String ship) {
        return HULLS.get(SHIP + ship);
    }

    /**
     * What trading {@code old} up to {@code next} takes: the bigger hull, and every part the bigger ship carries more of (a mast, a sail);
     * her other parts go across with her, and her old hull comes back ({@link #hull}).
     */
    public static List<Shipwright.Part> tradeUp(String old, String next) {
        Map<String, Integer> had = new LinkedHashMap<>();
        for (Shipwright.Part p : cost(SHIP + old)) {
            had.put(p.material(), p.count());
        }
        List<Shipwright.Part> out = new ArrayList<>();
        for (Shipwright.Part p : cost(SHIP + next)) {
            int more = p.count() - had.getOrDefault(p.material(), 0);
            if (PARTS.containsKey(p.material()) && more > 0) {
                out.add(new Shipwright.Part(p.material(), more));
            }
        }
        return out;
    }

    /** A part's or a ship's name as a list of materials says it ("brig hull"; null: not of this list). */
    static String inWords(String item) {
        Made p = PARTS.get(item);
        if (p != null) {
            return p.name().toLowerCase(Locale.ROOT);
        }
        if (item.startsWith(SHIP)) {
            ShipType t = ShipTypes.get(item.substring(SHIP.length()));
            return t == null ? null : t.name;
        }
        return null;
    }
}
