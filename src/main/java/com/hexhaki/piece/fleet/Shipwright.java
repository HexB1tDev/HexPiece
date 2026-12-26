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
import java.util.List;
import java.util.Locale;

/**
 * 5.0.4 (a hammer and its own menu for a ship's upgrades, every ship fully customizable; the pack's catalog: every ship starts bare, guns, berths and chests fitted into her outfit slots; a starter can be
 * refitted with a topsail; a captain trades up to the next hull): what the shipwright's hammer does, and what it costs (pure; the server
 * checks and pays it, server/ShipyardServer; the menu shows it, client/fleet/ShipyardScreen; FleetTests).
 *
 * <p>Everything is paid in materials (a creative player pays nothing); a bigger hull in the parts a ship is built from (fleet/ShipParts).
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
     * The actions (network/C2SShipyard). A bought fitting is an item one carries, never fitted by itself:
     * INSTALL makes the slot's kit (paid) into the inventory; PLACE fits a held kit into its slot.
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
     * 5.1.8: the menu's Furniture tab. FURNISH a b: the catalogue's piece {@code a} (fleet/Dockyard.pieces) made from its materials
     * ({@code b} {@link #CRAFT}); 5.2.4 (crafted from the menu, never placed by itself): into one's inventory, set by hand.
     */
    public static final int FURNISH = 7;
    public static final int CRAFT = 0;
    /**
     * 5.2.6: the menu's Figurehead tab. FIGUREHEAD a b: the catalogue's carving {@code a} (fleet/Figureheads.all), pressed as
     * {@code b} (Figureheads.CARVE: made from its materials into one's pack, as every bought thing is; FIT: one carried onto her bow, hers
     * given back; TAKE_OFF: hers back into one's pack; UPGRADE: hers carved up into the colossal one in place).
     */
    public static final int FIGUREHEAD = 8;
    /** 5.4.1 (the sea exploration's item 6, "A way to repair our ship"): the Hull tab's Mend: her whole hull mended at once (fleet/Mending). */
    public static final int MEND = 9;
    /**
     * 5.5.4 (the hull collection): SHELL a: her hull refitted to her {@code a}-th shape (ShipType.shells), paid in
     * materials ({@link #shell}), only at a shipwright's dock, her way off her, nobody at her helm or guns, room for that hull where she
     * lies and for her furniture on its squares (server/ShipyardServer.shellBlocked).
     */
    public static final int SHELL = 10;
    /** 6.6.3: CANCEL a: the {@code a}-th piece of one's workshop queue taken out, its materials given back (server/WorkshopServer). */
    public static final int CANCEL = 11;
    /**
     * 1.8.7: DESIGN a: she is made into the {@code a}-th other hull of her size (fleet/Shipyard.designs), paid in materials
     * ({@link #design}): her name, crew, health, chests, flag and fittings kept (server/ShipyardServer.design).
     */
    public static final int DESIGN = 12;
    /** 1.8.9: FAMILY: her owner's family, living aboard another ship of theirs, moves aboard her (server/FamilyShip.moves). */
    public static final int FAMILY = 13;
    /** blocks a tick: at most this way on her for her hull to be refitted (she lies still at the dock). */
    public static final double SHELL_STILL = 0.02;

    private Shipwright() {
    }

    /**
     * 5.4.9: a ship traded up to the bigger hull loses nothing aboard her: what goes where when she trades up to her next
     * hull (pure: server/ShipyardServer.upgrade does exactly this, FleetTests.upgradeKeepsAll proves nothing is lost on every line).
     * {@code kept}: her installed slots the new hull has by the same name and kind (their chests and loaded balls go across);
     * {@code returned}: the rest (their kit, contents and balls given back); {@code moves}: each piece of her furniture to its place on
     * the new hull's grid (Dockyard.moved: on her floor of the same name, never two on one place), {@code into} the new hull's furniture;
     * {@code back}: the pieces that found no place (given back with what they hold). {@code guns}: where the guns that go across stand on the
     * new hull (1.8.9: on the same decks, {@link ShipType#sameDecks}, where they stood; else none: each at its home), furniture beside them.
     */
    public record Carry(java.util.List<String> kept, java.util.List<String> returned, java.util.Map<String, String> moves,
        java.util.Map<String, String> into, java.util.List<String> back) {
    }

    public static Carry carry(ShipType bare, ShipType next, java.util.Collection<String> installed, Dockyard.Rooms rooms,
        java.util.Map<String, String> furniture, java.util.Map<String, GunPlaces.Place> guns, Dockyard.Rooms nextRooms) {
        java.util.List<String> kept = new java.util.ArrayList<>();
        java.util.List<String> returned = new java.util.ArrayList<>();
        for (String socket : installed) {
            ShipType.Slot was = bare.slot(socket);
            ShipType.Slot to = next.slot(socket);
            if (was != null && to != null && to.kind().equals(was.kind())) {
                kept.add(socket);
            } else {
                returned.add(socket);
            }
        }
        java.util.Map<String, String> into = new java.util.TreeMap<>();
        java.util.Map<String, String> moves = Dockyard.moved(rooms, furniture, nextRooms, into,
            ShipTypes.fitted(next, kept, java.util.Map.of(), guns));
        java.util.List<String> back = new java.util.ArrayList<>();
        for (String id : furniture.keySet()) {
            if (!moves.containsKey(id)) {
                back.add(id);
            }
        }
        return new Carry(kept, returned, moves, into, back);
    }

    /** 5.4.9 (one ship per player): why a captain may have no other ship now. */
    public static String oneShip(String hers) {
        return "One ship per captain: your " + hers + " is still afloat";
    }

    /** 5.1.1: the kit item of a slot kind (its registry name: hexhaki:&lt;kind&gt;), and the kinds there are. */
    public static final java.util.List<String> KITS = java.util.List.of("deck_cannon_kit", "triple_turret_kit", "berth_kit", "cargo_chest_kit");
    /**
     * 5.1.5: the kits HexB1tDev's cabin collection replaced (its corrected hulls have no berth or chest slots: beds and chests are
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

    /**
     * 5.5.4 (the hull collection): her hull refitted to {@code shell}: the shipwright's labour in planks, iron for its fastenings, by her
     * size (her line's tier); an armoured icebreaker's plates twice the iron and some blocks of it; back to her standard hull half the
     * planks and no iron.
     */
    public static List<Part> shell(ShipType type, ShipType.Shell shell) {
        int tier = Math.max(1, Math.min(3, type.tier));
        if (shell == null || ShipType.STANDARD_SHELL.equals(shell.id())) {
            return List.of(new Part(PLANKS, 8 + 8 * tier));
        }
        List<Part> out = new ArrayList<>();
        out.add(new Part(PLANKS, 16 + 16 * tier));
        out.add(new Part(IRON, (shell.ice() ? 8 : 4) * tier));
        if (shell.ice()) {
            out.add(new Part(IRON_BLOCK, 2 * tier));
        }
        return out;
    }

    /** 1.8.7: a ship made into another hull of her size: planks and iron as for another shape of hull, and wool for her sails cut anew. */
    public static List<Part> design(ShipType type) {
        int tier = Math.max(1, Math.min(3, type.tier));
        return List.of(new Part(PLANKS, 16 + 16 * tier), new Part(IRON, 4 * tier), new Part(WOOL, 4 * tier));
    }

    /** 1.8.7: a design as the menu's card tells it: her size, her gun mounts and how strong her hull is. */
    public static String design(ShipType to, Shipyard.Facts f) {
        return f.length() + "\u00d7" + f.beam() + ", hull " + Math.round(to.bare.hullStrength) + ", " + f.mounts() + (f.mounts() == 1 ? " gun" : " guns");
    }

    /** 5.5.4: blocks of iron (the icebreaker's armour). */
    public static final String IRON_BLOCK = "minecraft:iron_block";

    /**
     * 5.5.4: how {@code shell} sails as a line for the menu: its way under sail, its turning and its hull's strength against her standard
     * hull's ("+10% speed, -5% turning, +25% hull"), and an icebreaker's bow; "as built" for the standard.
     */
    public static String traits(ShipType.Shell shell) {
        List<String> parts = new ArrayList<>();
        percent(parts, shell.speed(), "speed");
        percent(parts, shell.turn(), "turning");
        percent(parts, shell.hull(), "hull");
        if (shell.ice()) {
            parts.add("breaks ice");
        }
        return parts.isEmpty() ? "As built: her own lines" : String.join(", ", parts);
    }

    static void percent(List<String> parts, double factor, String what) {
        long p = Math.round((factor - 1.0) * 100.0);
        if (p != 0) {
            parts.add((p > 0 ? "+" : "") + p + "% " + what);
        }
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
        String made = material.startsWith(ShipParts.SPACE) ? ShipParts.inWords(material) : null; // a ship's part, or a ship
        String one = made != null ? made : switch (material) {
            case PLANKS -> "plank";
            case WOOL -> "wool";
            case LOGS -> "log";
            case IRON -> "iron ingot";
            case GOLD -> "gold ingot";
            case GUNPOWDER -> "gunpowder";
            case CHEST -> "chest";
            // 5.2.6: a carving as its name reads ("hexhaki:figurehead_sea_dragon" -> "sea dragon figurehead")
            default -> material.startsWith("hexhaki:" + Figureheads.ITEM_PREFIX)
                ? words(material.substring(("hexhaki:" + Figureheads.ITEM_PREFIX).length())).toLowerCase(Locale.ROOT) + " figurehead"
                : words(material.substring(material.indexOf(':') + 1)).toLowerCase(Locale.ROOT);
        };
        // 5.2.6: as one says them: "4 blue ice", "2 tropical fish", "4 rose bushes", "2 sweet berries"
        String last = one.substring(one.lastIndexOf(' ') + 1);
        if (count == 1 || UNCOUNTED.contains(last) || last.endsWith("s")) {
            return count + " " + one;
        }
        return count + " " + one + (last.endsWith("sh") || last.endsWith("ch") || last.endsWith("x") ? "es" : "s");
    }

    /** A material's last word that takes no plural (wool, blue ice, tropical fish, lapis lazuli, blaze powder, ...). */
    private static final java.util.Set<String> UNCOUNTED = java.util.Set.of("wool", "string", "planking", "gunpowder", "powder", "ice", "fish", "cod", "salmon",
        "lazuli", "prismarine", "kelp", "beef", "leather", "redstone", "quartz", "coal", "charcoal", "wheat", "glowstone", "flint");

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
