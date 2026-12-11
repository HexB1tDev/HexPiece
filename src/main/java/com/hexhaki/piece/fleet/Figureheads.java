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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 5.2.6 (the owner, with input/fleet/HexPiece_Figureheads.zip and HexPiece_Colossal_Figureheads.zip: "These are figureheads for the
 * ships. They can be included, bought, purchased, crafted. They are replacements for the ones in the front that can be like upgradable
 * and just make sure it looks good and like placed properly. I already added the right measurements and the exact position it goes
 * in. So you just have to pretty much drop it there and that's it."): the owner's 46 carvings and 8 colossal ones, each fitted to every
 * hull by the owner (their packs' Fitted/&lt;ship&gt;/&lt;carving&gt;.geo.json, as they are: tools/figureheads.py).
 *
 * <p>Its catalogue (data/hexpiece/figureheads.json): each carving's id, name, group, whether it is colossal, what carving it takes its
 * materials (fleet/Shipwright.Part, as the shipwright's menu pays them), the regular carving a colossal one is carved up from and what
 * that upgrade takes, the colossal one a regular carving carves up into. A ship wears one (FleetShip.figurehead) in place of her own;
 * its model is drawn on her bow by client/fleet/Carving. Pure: no Minecraft class.
 */
public final class Figureheads {
    /** One carving. {@code from}: the regular carving a colossal one is carved up from (null: none); {@code upgradeTo}: the reverse. */
    public record Carving(String id, String name, String group, String groupName, boolean colossal, List<Shipwright.Part> materials,
                          String from, List<Shipwright.Part> upgrade, String upgradeTo) {
    }

    /** A carving's item: hexhaki:figurehead_&lt;id&gt; (fleet/FigureheadItem). */
    public static final String ITEM_PREFIX = "figurehead_";

    private static List<Carving> carvings;
    private static Map<String, Carving> byId;

    private Figureheads() {
    }

    /** Every carving, in the catalogue's order (its groups, the colossal ones last; empty if the jar has none). */
    public static synchronized List<Carving> all() {
        if (carvings == null) {
            String json = Dockyard.resource("/data/hexpiece/figureheads.json");
            carvings = json == null ? List.of() : parse(json);
            Map<String, Carving> map = new LinkedHashMap<>();
            for (Carving c : carvings) {
                map.put(c.id(), c);
            }
            byId = map;
        }
        return carvings;
    }

    /** A carving by id, or null. */
    public static Carving get(String id) {
        all();
        return id == null ? null : byId.get(id);
    }

    /** A carving's place in {@link #all} (-1: none). */
    public static int index(String id) {
        return all().indexOf(get(id));
    }

    /** Every carving's id, in order. */
    public static List<String> ids() {
        List<String> out = new ArrayList<>();
        for (Carving c : all()) {
            out.add(c.id());
        }
        return out;
    }

    /** Its model fitted to a hull (the owner's fitting for that hull: its cubes where her own figurehead's were). */
    public static String geo(String ship, String id) {
        return "hexpiece:geo/figureheads/" + ship + "/" + id + ".geo.json";
    }

    /** Its item's id (hexhaki:figurehead_&lt;id&gt;). */
    public static String item(String id) {
        return "hexhaki:" + ITEM_PREFIX + id;
    }

    /** Its name as the menu and the item give it: "Wyvern Figurehead". */
    public static String title(Carving c) {
        return c.name() + " Figurehead";
    }

    public static List<Carving> parse(String json) {
        List<Carving> out = new ArrayList<>();
        for (Object o : ShipTypes.list(ShipTypes.obj(MiniJson.parse(json), "figureheads").get("carvings"), "carvings")) {
            Map<String, Object> m = ShipTypes.obj(o, "carving");
            String id = ShipTypes.str(m.get("id"), "carving id");
            out.add(new Carving(id, ShipTypes.str(m.get("name"), id + ".name"), ShipTypes.str(m.get("group"), id + ".group"),
                m.get("group_name") instanceof String g ? g : "", Boolean.TRUE.equals(m.get("colossal")), parts(m.get("materials"), id),
                m.get("from") instanceof String f && !f.isEmpty() ? f : null, parts(m.get("upgrade"), id),
                m.get("upgrade_to") instanceof String u && !u.isEmpty() ? u : null));
        }
        return Collections.unmodifiableList(out);
    }

    static List<Shipwright.Part> parts(Object value, String id) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        List<Shipwright.Part> parts = new ArrayList<>();
        for (Object e : list) {
            List<?> pair = ShipTypes.list(e, id + " material");
            parts.add(new Shipwright.Part(ShipTypes.str(pair.get(0), id + " material"), (int) ShipTypes.num(pair.get(1), id + " count")));
        }
        return List.copyOf(parts);
    }

    /**
     * What the menu's press on {@code c} does for a ship wearing {@code fitted} ("": her own) when one carries {@code carried} of it:
     * TAKE_OFF (it is hers: back into one's pack), FIT (one carries it: onto her, free), UPGRADE (a colossal carving of the one she wears:
     * its upgrade paid, hers carved up in place) or CARVE (its materials paid: carved and fitted).
     */
    public static int press(Carving c, String fitted, int carried) {
        if (c.id().equals(fitted)) {
            return TAKE_OFF;
        }
        if (carried > 0) {
            return FIT;
        }
        if (c.from() != null && c.from().equals(fitted)) {
            return UPGRADE;
        }
        return CARVE;
    }

    /** The menu's presses (network/C2SShipyard's {@code b} with Shipwright.FIGUREHEAD). */
    public static final int CARVE = 0;
    public static final int FIT = 1;
    public static final int TAKE_OFF = 2;
    public static final int UPGRADE = 3;

    /** What {@code press} takes from one's inventory (FIT and TAKE_OFF: nothing to pay). */
    public static List<Shipwright.Part> cost(Carving c, int press) {
        return press == CARVE ? c.materials() : press == UPGRADE ? c.upgrade() : List.of();
    }

    /** A press in words, as its button reads. */
    public static String label(int press) {
        return switch (press) {
            case FIT -> "Fit";
            case TAKE_OFF -> "Take off";
            case UPGRADE -> "Upgrade";
            default -> "Carve";
        };
    }
}
