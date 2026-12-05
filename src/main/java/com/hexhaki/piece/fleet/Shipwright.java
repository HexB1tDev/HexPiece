package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 5.0.4 (the owner: "make at least like a hammer to change the upgrades like with a custom menu ... The entire ship should be entirely
 * customizable"; the pack's catalog: every ship starts bare, guns, berths and chests fitted into her outfit slots; a starter can be
 * refitted with a topsail; a captain trades up to the next hull): what the shipwright's hammer does, and what it costs (pure; the server
 * checks and pays it, server/ShipyardServer; the menu shows it, client/fleet/ShipyardScreen; FleetTests).
 *
 * <p>HexPiece has no money: everything is paid in Minecraft's own materials (a creative player pays nothing). The catalog's prices set the
 * hull upgrades' size: a plank for every 50 of its price, an iron ingot for every 250, a gold ingot for every 700.
 */
public final class Shipwright {
    /** One material and how many: a tag (planks, wool) or an item (minecraft:iron_ingot, ...). */
    public record Part(String material, int count) {
    }

    /** The materials one pays: by tag ("#minecraft:planks") or item id. */
    public static final String PLANKS = "#minecraft:planks";
    public static final String WOOL = "#minecraft:wool";
    /** 5.1.8: the cabin collection's mooring bitts and sawhorse take logs. */
    public static final String LOGS = "#minecraft:logs";
    public static final String IRON = "minecraft:iron_ingot";
    public static final String GOLD = "minecraft:gold_ingot";
    public static final String GUNPOWDER = "minecraft:gunpowder";
    public static final String CHEST = "minecraft:chest";

    /** How far from her (blocks, her nearest side) one may work on her with the hammer. */
    public static final double REACH = 12.0;
    /** A chest's slots (a Minecraft chest's: three rows). */
    public static final int CHEST_SLOTS = 27;

    /**
     * The actions (network/C2SShipyard). 5.1.1 (the pack's prompt: "Buying ... grants one tangible inventory item. Buying or unlocking must
     * never install equipment automatically"): INSTALL makes the slot's kit (paid) into the inventory; PLACE fits a held kit into its slot.
     */
    public static final int INSTALL = 0;
    public static final int PLACE = 5;
    public static final int REMOVE = 1;
    public static final int RIG = 2;
    public static final int UPGRADE = 3;
    public static final int OPTION = 4;
    /** 5.1.3: her livery ({@code a}) and sail cloth ({@code b}) set (free: they change only how she looks). */
    public static final int LIVERY = 6;
    /**
     * 5.1.8 (the owner: "there should be like a part of the menu ... a button like craft and auto attach. It's instantly put where it
     * should go"): the menu's Furniture tab. FURNISH a b: the catalogue's piece {@code a} (fleet/Dockyard.pieces) set in her first free
     * place that takes it (her lowest rooms first), made from its materials ({@code b} {@link #CRAFT}) or one carried ({@link #CARRIED}).
     */
    public static final int FURNISH = 7;
    public static final int CRAFT = 0;
    public static final int CARRIED = 1;

    private Shipwright() {
    }

    /** 5.1.1: the kit item of a slot kind (its registry name: hexhaki:&lt;kind&gt;), and the kinds there are. */
    public static final java.util.List<String> KITS = java.util.List.of("deck_cannon_kit", "triple_turret_kit", "berth_kit", "cargo_chest_kit");
    /**
     * 5.1.5: the kits the owner's cabin collection replaced (its corrected hulls have no berth or chest slots: beds and chests are
     * furniture): still known, so none in an inventory is lost, each turned into its piece (FittingKitItem).
     */
    public static final java.util.Map<String, String> OLD_KITS = java.util.Map.of("berth_kit", "captains_single_bed", "cargo_chest_kit", "cedar_sea_chest");

    /** What fitting a slot of {@code kind} costs. */
    public static List<Part> kit(String kind) {
        return switch (kind) {
            case "deck_cannon_kit" -> List.of(new Part(IRON, 6), new Part(PLANKS, 4), new Part(GUNPOWDER, 2));
            case "triple_turret_kit" -> List.of(new Part(IRON, 24), new Part(PLANKS, 8), new Part(GUNPOWDER, 6));
            case "berth_kit" -> List.of(new Part(WOOL, 3), new Part(PLANKS, 4));
            case "cargo_chest_kit" -> List.of(new Part(CHEST, 1), new Part(PLANKS, 2));
            default -> List.of(new Part(PLANKS, 8));
        };
    }

    /** A rig's cost (the topsail: sailcloth and spars; the working rig: nothing, it is what she was built with). */
    public static List<Part> rig(ShipType.Rig rig) {
        if (rig == null || rig.price() <= 0) {
            return List.of();
        }
        return List.of(new Part(WOOL, Math.max(4, rig.price() / 45)), new Part(PLANKS, Math.max(4, rig.price() / 60)));
    }

    /** Trading up to {@code next} (her next hull): its catalog price in materials. */
    public static List<Part> upgrade(ShipType next) {
        return priced(next.price);
    }

    /** 5.1.2: a price of the catalog's in materials (a plank for every 50, an iron ingot for every 250, a gold ingot for every 700). */
    public static List<Part> priced(int catalogPrice) {
        List<Part> out = new ArrayList<>();
        int price = Math.max(1000, catalogPrice);
        out.add(new Part(PLANKS, Math.round(price / 50.0F)));
        out.add(new Part(IRON, Math.round(price / 250.0F)));
        out.add(new Part(GOLD, Math.max(1, Math.round(price / 700.0F))));
        return out;
    }

    /** Back when a fitting is taken off: half of what it cost (rounded down), its chest's contents always (dropped where one stands). */
    public static List<Part> refund(List<Part> cost) {
        List<Part> out = new ArrayList<>();
        for (Part p : cost) {
            if (p.count() / 2 > 0) {
                out.add(new Part(p.material(), p.count() / 2));
            }
        }
        return out;
    }

    /** A slot's kind in words. */
    public static String kindName(String kind) {
        return switch (kind) {
            case "deck_cannon_kit" -> "Deck cannon";
            case "triple_turret_kit" -> "Triple turret";
            case "berth_kit" -> "Berth";
            case "cargo_chest_kit" -> "Cargo chest";
            default -> words(kind);
        };
    }

    /** A slot's socket in words: "gun__port_2" -> "Port 2", "bed__starboard_upper_fore" -> "Starboard upper fore". */
    public static String slotName(String socket) {
        int at = socket.indexOf("__");
        String place = at >= 0 ? socket.substring(at + 2) : socket;
        place = place.replace("_gun", "").replace("_crate", "");
        return words(place);
    }

    /** A material in words, as the menu lists it. */
    public static String materialName(String material, int count) {
        String one = switch (material) {
            case PLANKS -> "plank";
            case WOOL -> "wool";
            case LOGS -> "log";
            case IRON -> "iron ingot";
            case GOLD -> "gold ingot";
            case GUNPOWDER -> "gunpowder";
            case CHEST -> "chest";
            default -> words(material.substring(material.indexOf(':') + 1)).toLowerCase(Locale.ROOT);
        };
        boolean plural = count != 1 && !one.equals("wool") && !one.equals("gunpowder");
        return count + " " + one + (plural ? "s" : "");
    }

    /** A fitting choice in words: "winged_prow" -> "Winged prow"; "default" -> "Standard". */
    public static String choiceName(String choice) {
        return "default".equals(choice) ? "Standard" : words(choice);
    }

    public static String words(String id) {
        String s = id.replace('_', ' ').trim();
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /**
     * Why {@code ship} cannot be traded up now (null: it can): the last hull, someone at a gun or the helm, sinking or blown up, or her
     * next hull unknown.
     */
    public static String upgradeBlocked(ShipType type, boolean sinking, boolean manned) {
        if (type.bare.upgradeTo == null) {
            return "She is the biggest hull of her line";
        }
        if (ShipTypes.get(type.bare.upgradeTo) == null) {
            return "Her next hull is not in this game";
        }
        if (sinking) {
            return "She is sinking";
        }
        if (manned) {
            return "Someone is at her helm or a gun";
        }
        return null;
    }
}
