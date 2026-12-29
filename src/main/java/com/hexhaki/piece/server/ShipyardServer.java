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
package com.hexhaki.piece.server;

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Figureheads;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 5.0.4: the shipwright's hammer's actions on the server
 * (network/C2SShipyard; the menu is client/fleet/ShipyardScreen): fitting a slot (a deck cannon, a triple turret, a berth, a cargo
 * chest), taking it off, setting her rig, choosing a fitting (her figurehead, ...), trading her up to her line's next hull and making her into another hull of her size. Every one
 * checked here, whatever the menu showed: her owner (or anyone, for a ship with none; an operator always), within {@link Shipwright#REACH}
 * of her, she afloat and whole enough, the materials in one's inventory (a creative player pays nothing). One answer each, over the
 * hotbar.
 */
public final class ShipyardServer {
    private static final net.minecraft.tags.TagKey<Item> WOOL =
        net.minecraft.tags.ItemTags.create(new ResourceLocation("minecraft", "wool"));
    private static final net.minecraft.tags.TagKey<Item> LOGS =
        net.minecraft.tags.ItemTags.create(new ResourceLocation("minecraft", "logs"));

    private ShipyardServer() {
    }

    /**
     * {@code player} asks for {@code action} on ship {@code shipId}: {@code a} a slot's, a rig's or a fitting slot's index in her own
     * lists, {@code b} a fitting choice's index (-1 its standard). Unknown indices are ignored.
     */
    public static void act(ServerPlayer player, int shipId, int action, int a, int b) {
        if (!(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(shipId) instanceof FleetShip ship) || !ship.m_6084_()) {
            return;
        }
        if (action == Shipwright.CANCEL) {
            WorkshopServer.cancel(player, a); // 6.6.3: one's own queue only, whoever's ship the menu is open on
            return;
        }
        ShipType bare = ship.type.bare;
        String arg = "";
        if (action == Shipwright.INSTALL || action == Shipwright.REMOVE || action == Shipwright.PLACE) {
            if (a < 0 || a >= bare.slots.size()) {
                return;
            }
            arg = bare.slots.get(a).socket();
        } else if (action == Shipwright.SHELL) {
            if (a < 0 || a >= bare.shells.size()) {
                return;
            }
            arg = bare.shells.get(a).id();
        } else if (action == Shipwright.DESIGN) {
            List<String> designs = com.hexhaki.piece.fleet.Shipyard.designs(bare);
            if (a < 0 || a >= designs.size()) {
                return;
            }
            arg = designs.get(a);
        } else if (action == Shipwright.RIG) {
            if (a < 0 || a >= bare.rigs.size()) {
                return;
            }
            arg = bare.rigs.get(a).id();
        } else if (action == Shipwright.OPTION) {
            List<String> slots = new ArrayList<>(bare.optionBones.keySet());
            if (a < 0 || a >= slots.size()) {
                return;
            }
            List<String> choices = new ArrayList<>(bare.optionBones.get(slots.get(a)).keySet());
            choices.remove("default");
            if (b >= choices.size()) {
                return;
            }
            arg = slots.get(a) + "=" + (b < 0 ? "default" : choices.get(b));
        }
        if (action == Shipwright.LIVERY && !ShipLook.validCloth(bare, a, b)) {
            return;
        }
        if (action == Shipwright.FURNISH) {
            java.util.List<com.hexhaki.piece.fleet.Dockyard.Piece> pieces = com.hexhaki.piece.fleet.Dockyard.pieces();
            if (a < 0 || a >= pieces.size() || b != Shipwright.CRAFT) {
                return;
            }
            arg = pieces.get(a).id();
        }
        if (action == Shipwright.FIGUREHEAD) {
            java.util.List<Figureheads.Carving> carvings = Figureheads.all();
            if (a < 0 || a >= carvings.size() || b < Figureheads.CARVE || b > Figureheads.UPGRADE) {
                return;
            }
            arg = carvings.get(a).id();
        }
        String why = refused(player, ship);
        if (why != null) {
            refuse(player, why);
            return;
        }
        switch (action) {
            case Shipwright.INSTALL -> install(player, ship, arg);
            case Shipwright.PLACE -> place(player, ship, arg);
            case Shipwright.REMOVE -> remove(player, ship, arg);
            case Shipwright.RIG -> rig(player, ship, arg);
            case Shipwright.OPTION -> option(player, ship, arg);
            case Shipwright.UPGRADE -> upgrade(player, level, ship);
            case Shipwright.MEND -> mend(player, level, ship);
            case Shipwright.SHELL -> shell(player, level, ship, arg);
            case Shipwright.DESIGN -> design(player, level, ship, arg);
            case Shipwright.FAMILY -> FamilyShip.moves(player, ship);
            case Shipwright.FURNISH -> furnish(player, ship, arg);
            case Shipwright.FIGUREHEAD -> figurehead(player, ship, Figureheads.get(arg), b);
            case Shipwright.LIVERY -> {
                boolean changed = ship.livery != a || ship.sails != b;
                ship.livery = a;
                ship.sails = b;
                ship.refit();
                if (changed) {
                    tell(player, "Her " + (a == ShipLook.STANDARD ? "standard" : bare.liveries.get(a)) + " livery, " + (b == ShipLook.PLAIN ? "plain"
                        : "heraldic") + " sails");
                }
            }
            default -> {
            }
        }
    }

    /**
     * 5.0.5: her new look from the menu's Apply (network/C2SShipLook): her paint, sails, flag and name, checked against her type (malformed:
     * ignored) and her owner, reach and state as every other change; free (her look changes nothing of how she sails or fights). 7.1.8:
     * a crew's ship flies the crew's banner, its captain's to choose: from anyone else her flag is left as it is, the rest taken.
     */
    public static void look(ServerPlayer player, int shipId, int[] paint, byte[] flag, String name, int[] sails) {
        if (!(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(shipId) instanceof FleetShip ship) || !ship.m_6084_()) {
            return;
        }
        if (!ShipLook.valid(ship.type.bare, paint, flag) || !com.hexhaki.piece.fleet.SailPaint.valid(ship.type.bare, sails)) {
            return;
        }
        String why = refused(player, ship);
        if (why != null) {
            refuse(player, why);
            return;
        }
        ship.paint = paint.clone();
        ship.sailPaint = sails.clone();
        if (CrewServer.bannerRefused(player, ship) == null) {
            CrewServer.hoist(player, ship, flag);
        }
        ship.name = ShipLook.cleanName(name);
        ship.refit();
        tell(player, "Her new look is set");
        Quests.post(player, com.hexhaki.piece.quest.Deed.SHIP_LOOK, "look", 1);
    }

    /** Why {@code player} may not work on {@code ship} now (null: they may). */
    static String refused(ServerPlayer player, FleetShip ship) {
        if (ship.natural) {
            return "She sails under her own flag: she is no one's to take"; // 5.3.8: the sea's own ship
        }
        String crew = CrewServer.refusedAboard(player, ship, com.hexhaki.piece.crew.CrewRules.Right.BUILD);
        if (crew != null) {
            return crew; // 6.0.9: her owner's; on the crew captain's ship every member's; a member's own, the captain's and officers' too
        }
        if (ship.sinkTicks > 0 || ship.wreck) {
            return "She is past mending";
        }
        if (Decks.aboard(player) != ship && distance(player, ship) > Shipwright.REACH && !ShipwrightServer.atDock(player, ship)) {
            return "Get closer to her"; // 5.1.2: or stand by the shipwright of the dock she lies at
        }
        return null;
    }

    /** How far {@code player} is from her nearest side (blocks, her frame: across her outline). */
    public static double distance(Entity player, FleetShip ship) {
        return distance(player.m_20185_(), player.m_20186_(), player.m_20189_(), ship);
    }

    /** How far the point (x, y, z) is from her nearest side (blocks, her frame: across her outline). */
    public static double distance(double x, double y, double z, FleetShip ship) {
        double[] l = new double[3];
        ship.frame.toLocal(x, y, z, l);
        ShipType t = ship.type;
        double dx = Math.max(0.0, Math.max(t.minX - l[0], l[0] - t.maxX));
        double dz = Math.max(0.0, Math.max(t.minZ - l[2], l[2] - t.maxZ));
        double dy = Math.max(0.0, Math.max(t.minY - l[1], l[1] - t.maxY));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * 5.1.1: the kit for slot {@code socket}'s kind made (paid in materials) into the inventory: never fitted by it;
     * one fits it by holding it aboard her and right-clicking the slot that glows (client/fleet/KitAim, {@link #place}).
     */
    static void install(ServerPlayer player, FleetShip ship, String socket) {
        ShipType.Slot slot = ship.type.bare.slot(socket);
        if (slot == null) {
            return;
        }
        // 6.6.3: the kit worked on in the workshop (fleet/Workshop), into one's pack when it is done
        if (kitItem(slot.kind()) != null && WorkshopServer.start(player, com.hexhaki.piece.fleet.Workshop.KIT, slot.kind())) {
            FleetSounds.repair(ship, player);
        }
    }

    /** A kind's kit item (null if it has none). */
    static net.minecraft.world.item.Item kitItem(String kind) {
        var kit = com.hexhaki.piece.PieceItems.KIT_ITEMS.get(kind);
        return kit == null ? null : kit.get();
    }

    /** 5.1.1: a held kit fitted into slot {@code socket} (it must be her slot of the kit's kind, empty; the kit spent unless creative). */
    static void place(ServerPlayer player, FleetShip ship, String socket) {
        ShipType.Slot slot = ship.type.bare.slot(socket);
        if (slot == null || ship.installed.contains(socket)) {
            return;
        }
        net.minecraft.world.item.Item kit = kitItem(slot.kind());
        ItemStack held = kit == null ? null : player.m_21205_().m_41720_() == kit ? player.m_21205_()
            : player.m_21206_().m_41720_() == kit ? player.m_21206_() : null;
        if (held == null) {
            refuse(player, "Hold a " + Shipwright.kindName(slot.kind()).toLowerCase(java.util.Locale.ROOT) + " kit to fit that slot");
            return;
        }
        if (slot.kind().startsWith("berth") && ship.sleeping(socket)) {
            refuse(player, "Someone is asleep aboard her");
            return;
        }
        // 1.8.8: a gun's own place may be taken up by one that was set beside it
        String near = com.hexhaki.piece.fleet.GunPlaces.holds(slot) ? com.hexhaki.piece.fleet.GunPlaces.refused(ship.type, socket, null) : null;
        if (near != null) {
            refuse(player, near);
            return;
        }
        // 5.8.2: never set where someone stands (inside it they would sink through her or walk out through her side), as furniture
        java.util.Set<String> with = new java.util.TreeSet<>(ship.installed);
        with.add(socket);
        if (ship.inTheWay(com.hexhaki.piece.fleet.ShipTypes.fitted(com.hexhaki.piece.fleet.ShipTypes.shelled(ship.type, ship.shell), with,
            ship.furniture, ship.gunPlaces)) != null) {
            refuse(player, "Someone is standing there");
            return;
        }
        if (!player.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        ship.installed.add(socket);
        ship.refit();
        FleetSounds.repair(ship, player);
        tell(player, Shipwright.kindName(slot.kind()) + " fitted (" + Shipwright.slotName(socket) + ")");
        Quests.post(player, com.hexhaki.piece.quest.Deed.SHIP_FIT, slot.kind(), 1); // the Progression list: a fitting
    }

    /** A kit given back (when a fitting comes off). */
    static void giveKit(ServerPlayer player, String kind) {
        net.minecraft.world.item.Item kit = kitItem(kind);
        if (kit == null) {
            give(player, Shipwright.refund(Shipwright.kit(kind)));
            return;
        }
        ItemStack stack = new ItemStack(kit, 1);
        if (!player.m_150109_().m_36054_(stack)) {
            player.m_36176_(stack, false);
        }
    }

    static void remove(ServerPlayer player, FleetShip ship, String socket) {
        ShipType.Slot slot = ship.type.bare.slot(socket);
        if (slot == null || !ship.installed.contains(socket)) {
            return;
        }
        if (slot.kind().startsWith("berth") && ship.sleeping(socket)) {
            refuse(player, "Someone is asleep in that berth");
            return;
        }
        ship.dropChest(socket, player);
        int balls = ship.unload(socket); // 5.1.8: what was loaded in it, back to the player
        AncientServer.back(player, ship, socket);
        ship.installed.remove(socket);
        ship.gunPlaces.remove(socket);
        ship.refit();
        giveKit(player, slot.kind()); // 5.1.1: its kit back, to fit again
        com.hexhaki.piece.fleet.FleetServer.giveCannonballs(player, balls);
        FleetSounds.repair(ship, player);
        tell(player, Shipwright.kindName(slot.kind()) + " taken off (" + Shipwright.slotName(socket) + ")");
    }

    static void rig(ServerPlayer player, FleetShip ship, String id) {
        ShipType.Rig rig = ship.type.bare.rig(id);
        if (rig == null || rig.id().equals(ship.rig)) {
            return;
        }
        if (!pay(player, Shipwright.rig(rig))) {
            return;
        }
        ship.rig = rig.id();
        ship.refit();
        FleetSounds.repair(ship, player);
        tell(player, "Rig set: " + Shipwright.choiceName(rig.id()));
    }

    /**
     * 5.5.4: her hull refitted to the shape {@code id}, paid in materials
     * (Shipwright.shell), when {@link #shellBlocked} has nothing against it; her damage kept as a share of the new hull's strength.
     */
    static void shell(ServerPlayer player, ServerLevel level, FleetShip ship, String id) {
        com.hexhaki.piece.fleet.ShipType.Shell shell = ship.type.bare.shell(id);
        if (shell == null || id.equals(ship.shell)) {
            return;
        }
        String why = shellBlocked(level, ship, id);
        if (why != null) {
            refuse(player, why);
            return;
        }
        if (!pay(player, Shipwright.shell(ship.type.bare, shell))) {
            return;
        }
        for (int rider : ship.stationRider) {
            if (rider >= 0 && level.m_6815_(rider) instanceof net.minecraft.world.entity.Mob hand) {
                hand.m_8127_(); // her own people step off her helm and guns meanwhile, and man them again after
            }
        }
        ship.shell = id;
        // 1.8.8: her guns stay where they stand if that hull has room for every one of them there; else all of them go home
        boolean home = !ship.gunPlaces.isEmpty() && gunsIn(ship, id).isEmpty();
        if (home) {
            ship.gunPlaces.clear();
        }
        ship.refit();
        FleetSounds.repair(ship, player);
        tell(player, "Her hull refitted: " + shell.name() + (home ? ", her guns back at their own places" : ""));
    }

    /** Where her guns stand in shell {@code id}: where they are, if every one of them can there, else all of them at their homes. */
    private static java.util.Map<String, com.hexhaki.piece.fleet.GunPlaces.Place> gunsIn(FleetShip ship, String id) {
        return com.hexhaki.piece.fleet.GunPlaces.stand(com.hexhaki.piece.fleet.ShipTypes.shelled(ship.type, id), ship.installed, ship.furniture,
            ship.gunPlaces) ? ship.gunPlaces : java.util.Map.of();
    }

    /**
     * Why her hull cannot be refitted to {@code id} now, or null. The hammer works on her wherever she lies: her way off her
     * ({@link Shipwright#SHELL_STILL}), no player at her helm or guns (her own people step off them, {@link #shell}), nobody asleep aboard, room
     * for that hull where she lies, and every piece of her furniture with room on that hull's own squares (fleet/Dockyard.rooms(ship, shell)).
     * Whoever stands where her new planks go is set clear on them (fleet/Refit: FleetShip.refit for mobs, client/fleet/FleetClient for players).
     */
    static String shellBlocked(ServerLevel level, FleetShip ship, String id) {
        String why = stillAndClear(level, ship);
        if (why != null) {
            return why;
        }
        ShipType next = com.hexhaki.piece.fleet.ShipTypes.fitted(com.hexhaki.piece.fleet.ShipTypes.shelled(ship.type, id), ship.installed,
            ship.furniture, gunsIn(ship, id));
        if (ship.blocked(level, ship.frame, next) > ship.blocked(level, ship.frame)) {
            return "That hull has no room where she lies";
        }
        com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(ship.type.bare.id, id);
        if (rooms != null) {
            for (java.util.Map.Entry<String, String> e : ship.furniture.entrySet()) {
                if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, ship.furniture, e.getKey(), e.getValue(), e.getKey()) != null
                    || com.hexhaki.piece.fleet.GunPlaces.inWay(next, rooms, e.getKey(), e.getValue())) {
                    return "Her " + com.hexhaki.piece.fleet.Dockyard.name(e.getValue()) + " has no room in that hull: take it up first";
                }
            }
        }
        return null;
    }

    /** Why the shipwright cannot work on her hull itself now, or null: under way, a player at her helm or guns, someone asleep aboard. */
    static String stillAndClear(ServerLevel level, FleetShip ship) {
        if (Math.abs(ship.motion.speed) > Shipwright.SHELL_STILL) {
            return "She is under way: stop her first, sails furled";
        }
        for (int rider : ship.stationRider) {
            if (rider >= 0 && level.m_6815_(rider) instanceof net.minecraft.world.entity.player.Player at) {
                return at.m_7755_().getString() + " is at her helm or guns: they must be clear";
            }
        }
        return ship.sleeping(null) ? "Someone is asleep aboard her" : null; // 5.8.2: her planks never changed round a sleeper
    }

    static void option(ServerPlayer player, FleetShip ship, String pair) {
        int eq = pair.indexOf('=');
        if (eq <= 0) {
            return;
        }
        String slot = pair.substring(0, eq);
        String choice = pair.substring(eq + 1);
        java.util.Map<String, java.util.List<String>> choices = ship.type.bare.optionBones.get(slot);
        if (choices == null || (!choices.containsKey(choice) && !"default".equals(choice))) {
            return;
        }
        if ("default".equals(choice)) {
            ship.options.remove(slot);
        } else {
            ship.options.put(slot, choice);
        }
        ship.refit();
        FleetSounds.repair(ship, player);
    }

    /**
     * 5.4.1 (the sea exploration's item 6): her whole hull mended at once for the planks mending her by hand takes (fleet/Mending.cost);
     * never under fire (then it is a plank at a time by hand), never while she sinks.
     */
    static void mend(ServerPlayer player, ServerLevel level, FleetShip ship) {
        boolean fire = com.hexhaki.piece.fleet.Mending.underFire(ship.hitAt, level.m_46467_());
        String why = com.hexhaki.piece.fleet.Mending.blocked(ship.natural, ship.sinkTicks > 0 || ship.wreck, ship.health >= ship.maxHealth, fire);
        if (why != null) {
            refuse(player, why);
            return;
        }
        if (!pay(player, com.hexhaki.piece.fleet.Mending.cost(ship.health, ship.maxHealth))) {
            return;
        }
        ship.health = ship.maxHealth;
        ship.mendAt = level.m_46467_();
        com.hexhaki.piece.fleet.FleetSounds.repair(ship, player);
        tell(player, "Her hull is whole again");
    }

    /**
     * Her trade up to her line's next hull, where she lies: the new hull takes everything of hers ({@link #across}), whole; everyone aboard
     * is set on her new deck at her helm (on the same decks grown stronger: where they are); the old hull is given back. Refused without room for the bigger hull there (paid nothing).
     */
    static void upgrade(ServerPlayer player, ServerLevel level, FleetShip ship) {
        String why = ShipwrightServer.tradeUpBlocked(player, ship); // her line, her state
        if (why != null) {
            refuse(player, why);
            return;
        }
        ShipType next = ShipTypes.get(ship.type.bare.upgradeTo);
        FleetShip grown = laid(level, ship, next);
        if (grown == null) {
            return;
        }
        boolean same = next.sameDecks(ship.type.bare);
        if (grown.blocked(level, grown.frame) > (same ? ship.blocked(level, ship.frame) : 0)) {
            refuse(player, "Not enough open water here for the " + next.name);
            return;
        }
        if (!pay(player, com.hexhaki.piece.fleet.Shipyard.tradeUp(ship.type.bare, next))) {
            return;
        }
        List<Entity> aboard = new ArrayList<>(ship.aboard);
        across(player, level, ship, grown);
        // everyone and everything aboard set on her new deck by her helm; 1.8.9: on the same decks, where they are
        if (same) {
            places(ship, grown, aboard);
        } else {
            double[] spot = com.hexhaki.piece.fleet.FleetServer.deckSpot(grown.type);
            for (Entity e : aboard) {
                aboard(grown, e, spot);
            }
        }
        if (!player.m_150110_().f_35937_) {
            give(player, List.of(new Shipwright.Part(com.hexhaki.piece.fleet.ShipParts.hull(ship.type.bare.id), 1))); // 7.1.9: her old hull is kept
        }
        FleetSounds.launch(grown);
        tell(player, "She is the " + next.name + " now");
    }

    /**
     * 1.8.7: she is made into {@code id}, another hull of her size (fleet/Shipyard.designs), where she lies, paid in materials
     * (Shipwright.design), when {@link #designBlocked} has nothing against it: everything of hers goes across ({@link #across}), her damage
     * as a share of the new hull's strength, and everyone aboard keeps their place on her, or the nearest clear one (fleet/Refit.place).
     */
    static void design(ServerPlayer player, ServerLevel level, FleetShip ship, String id) {
        ShipType next = ShipTypes.get(id);
        FleetShip made = next == null || ShipwrightServer.ready(id) != null ? null : laid(level, ship, next);
        if (made == null) {
            return;
        }
        String why = designBlocked(level, ship, made);
        if (why != null) {
            refuse(player, why);
            return;
        }
        if (!pay(player, Shipwright.design(ship.type.bare))) {
            return;
        }
        List<Entity> aboard = new ArrayList<>(ship.aboard);
        for (int rider : ship.stationRider) {
            Entity at = rider < 0 ? null : level.m_6815_(rider);
            if (at != null) {
                at.m_8127_(); // whoever sits aboard her, and her own people at her helm and guns, on their feet meanwhile
                if (!aboard.contains(at)) {
                    aboard.add(at);
                }
            }
        }
        float share = ship.maxHealth > 0.0F ? Math.max(0.0F, Math.min(1.0F, ship.health / ship.maxHealth)) : 1.0F;
        across(player, level, ship, made);
        made.health = share * made.maxHealth;
        if (!next.side.equals(ship.type.side) && java.util.Arrays.equals(ship.flag, ShipLook.blankFlag())
            && ShipLook.validCloth(next, made.livery, ShipLook.PLAIN)) {
            made.sails = ShipLook.PLAIN; // no flag drawn: she does not sail off under the other side's emblem
            made.refit();
        }
        places(ship, made, aboard);
        FleetSounds.repair(made, player);
        tell(player, "She is " + one(next.name) + " now");
    }

    /** Everyone and everything of {@code aboard} from {@code ship} to the same place on {@code made}, or the nearest clear one (fleet/Refit.place). */
    private static void places(FleetShip ship, FleetShip made, List<Entity> aboard) {
        com.hexhaki.piece.fleet.DeckSolver solver = new com.hexhaki.piece.fleet.DeckSolver();
        double[] l = new double[3];
        for (Entity e : aboard) {
            double[] to = new double[3];
            ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            com.hexhaki.piece.fleet.Refit.place(solver, made.type, l[0], l[1], l[2], e.m_20205_() * 0.5, e.m_20206_(), to);
            aboard(made, e, to);
        }
    }

    /**
     * Why she cannot be made into {@code made} (that hull laid where she lies) now, or null: as her hull is refitted ({@link #shellBlocked}),
     * her way off her, no player at her helm or guns, nobody asleep aboard, room for that hull where she lies. Her own people step off
     * her helm and guns, and furniture that finds no place aboard comes back into the pack.
     */
    static String designBlocked(ServerLevel level, FleetShip ship, FleetShip made) {
        String why = stillAndClear(level, ship);
        if (why != null) {
            return why;
        }
        return made.blocked(level, made.frame) > ship.blocked(level, ship.frame) ? "Not enough open water here for " + one(made.type.name) : null;
    }

    /** "a Kestrel", "an Emberwake Brig". */
    static String one(String name) {
        return ("AEIOUaeiou".indexOf(name.charAt(0)) < 0 ? "a " : "an ") + name;
    }

    /** {@code next} laid where {@code ship} lies, in her hull's shape where that hull is made in it too (null: no such ship). */
    private static FleetShip laid(ServerLevel level, FleetShip ship, ShipType next) {
        net.minecraftforge.registries.RegistryObject<net.minecraft.world.entity.EntityType<FleetShip>> kind =
            com.hexhaki.piece.PieceEntities.FLEET.get(next.id);
        FleetShip made = kind == null ? null : kind.get().m_20615_(level);
        if (made == null) {
            return null;
        }
        // 5.5.4: her hull's shape goes with her where the other hull is made in it too (the hull collection has the same four for each)
        if (!ShipType.STANDARD_SHELL.equals(ship.shell) && next.shell(ship.shell) != null) {
            made.shell = ship.shell;
            made.refit();
        }
        made.takesPlaceOf(ship);
        return made;
    }

    /** {@code e} set on {@code ship} at {@code spot} (her frame); a player's client told where on her, as one back aboard is. */
    private static void aboard(FleetShip ship, Entity e, double[] spot) {
        double[] w = new double[3];
        ship.frame.toWorld(spot[0], spot[1], spot[2], w);
        e.m_6021_(w[0], w[1], w[2]);
        e.f_19789_ = 0.0F;
        com.hexhaki.piece.fleet.Decks.state(e).navPath = null;
        if (e instanceof ServerPlayer p) {
            com.hexhaki.piece.fleet.Decks.state(p).saidShip = -1;
            com.hexhaki.piece.network.PieceNetwork.sendTo(p, new com.hexhaki.piece.network.S2CFleetPlace(ship.m_20148_(), spot[0], spot[1],
                spot[2], 0.0F));
        }
    }

    /**
     * Everything of {@code ship}'s across to {@code grown}, laid where she lies, and {@code grown} in the world in her stead: her owner, her
     * fittings where it has the same slots with what their chests and guns hold (the rest given back as their kits, what they held too),
     * her furniture piece by piece with what it holds, her fitting choices it has, her look, name and journey, what she kept for her owner,
     * who follows her (server/ShipBerths). Whoever is aboard is the caller's to set on her.
     */
    private static void across(ServerPlayer player, ServerLevel level, FleetShip ship, FleetShip grown) {
        ShipType next = grown.type.bare;
        grown.owner = ship.owner != null ? ship.owner : player.m_20148_();
        // One plan, the one FleetTests.upgradeKeepsAll proves keeps everything (fleet/Shipwright.carry)
        grown.furniture.clear();
        // 1.8.9: on the same decks her guns stay where they were set up, and so everything stays in its place
        if (next.sameDecks(ship.type.bare)) {
            for (java.util.Map.Entry<String, com.hexhaki.piece.fleet.GunPlaces.Place> e : ship.gunPlaces.entrySet()) {
                if (next.slot(e.getKey()) != null) {
                    grown.gunPlaces.put(e.getKey(), e.getValue());
                }
            }
        }
        Shipwright.Carry plan = Shipwright.carry(ship.type.bare, next, ship.installed, ship.rooms(), ship.furniture, grown.gunPlaces, grown.rooms());
        for (String socket : plan.kept()) {
            grown.installed.add(socket);
            grown.takeChest(socket, ship);
        }
        for (String socket : plan.returned()) {
            ship.dropChest(socket, player);
            ShipType.Slot slot = ship.type.bare.slot(socket);
            if (slot != null) {
                giveKit(player, slot.kind()); // 5.1.1: its kit back, to fit again
            }
            com.hexhaki.piece.fleet.FleetServer.giveCannonballs(player, ship.unload(socket)); // 5.1.8: and its balls
        }
        // 5.1.6: her furniture goes with her, piece by piece, with what it holds; 5.2.4: each to the nearest place of the new hull's
        // grid that fits it, on her floor of the same name; what finds no place comes back to the player with its contents
        grown.furniture.putAll(plan.into());
        int left = 0;
        for (java.util.Map.Entry<String, String> e : ship.furniture.entrySet()) {
            String to = plan.moves().get(e.getKey());
            if (to != null) {
                grown.takeFurniture(to, ship, e.getKey());
                continue;
            }
            ship.empty(e.getKey(), player, null);
            net.minecraft.world.item.Item item = com.hexhaki.piece.PieceItems.furniture(e.getValue());
            if (item != null) {
                ItemStack stack = new ItemStack(item, 1);
                if (!player.m_150109_().m_36054_(stack)) {
                    player.m_36176_(stack, false);
                }
            }
            left++;
        }
        if (left > 0) {
            Say.to(player, Say.SEA, next.name, left + (left == 1 ? " piece" : " pieces") + " of furniture found no place aboard \u00a77(back in the pack)");
        }
        for (java.util.Map.Entry<String, String> e : ship.options.entrySet()) {
            if (next.optionBones.containsKey(e.getKey()) && next.optionBones.get(e.getKey()).containsKey(e.getValue())) {
                grown.options.put(e.getKey(), e.getValue());
            }
        }
        // 5.0.5: her look goes with her: her name and flag, her paint where the new hull has the same part to paint
        grown.name = ship.name;
        grown.figurehead = ship.figurehead; // 5.2.6: her carving (every one is fitted to every hull)
        grown.flag = ship.flag.clone();
        // 5.2.1: her journey goes on in the new hull (her chart: her track and the land seen)
        FleetShip.loadChart(grown.chart, FleetShip.chartTag(ship.chart));
        // 5.1.3: her livery and sail cloth too, where the new hull has them
        grown.livery = ShipLook.validCloth(next, ship.livery, ShipLook.HERALDIC) ? ship.livery : ShipLook.STANDARD;
        grown.sails = ShipLook.validCloth(next, ShipLook.STANDARD, ship.sails) ? ship.sails : ShipLook.HERALDIC;
        for (int i = 0; i < next.paintGroups.size(); i++) {
            for (int j = 0; j < ship.type.bare.paintGroups.size() && j < ship.paint.length; j++) {
                if (ship.type.bare.paintGroups.get(j).id().equals(next.paintGroups.get(i).id())) {
                    grown.paint[i] = ship.paint[j];
                }
            }
        }
        grown.sailPaint = com.hexhaki.piece.fleet.SailPaint.carry(ship.type, ship.sailPaint, next); // (and each sail's own colour)
        if (next.rig(ship.rig) != null) {
            grown.rig = ship.rig; // 1.8.7: the rig paid for, where the new hull has it
        }
        grown.motion.anchored = ship.motion.anchored;
        grown.recovered.addAll(ship.recovered); // 5.4.9: what she still kept for her owner (furniture that found no place) goes too
        ship.recovered.clear();
        grown.refit();
        grown.loadsFrom(ship); // 5.1.8: her guns go across with what is loaded in them
        for (String key : new java.util.ArrayList<>(ship.ancients.keySet())) {
            AncientServer.back(player, ship, key); // no such gun on the new hull
        }
        level.m_7967_(grown);
        com.hexhaki.piece.server.ShipBerths.succeed(level, ship, grown); // 5.4.9: a crewmate away comes back aboard the new hull
        ship.m_146870_();
    }

    /**
     * 5.1.8, The menu's Furniture tab: {@code piece} made from its materials (paid from one's inventory; creative: free) into one's
     * inventory, to set anywhere aboard her by hand. Her owner alone, within reach (as every other change, {@link #refused}).
     */
    static void furnish(ServerPlayer player, FleetShip ship, String piece) {
        Item item = com.hexhaki.piece.PieceItems.furniture(piece);
        if (item == null) {
            return;
        }
        // 6.6.3: the piece worked on in the workshop (fleet/Workshop), into one's pack when it is done
        if (WorkshopServer.start(player, com.hexhaki.piece.fleet.Workshop.FURNITURE, piece)) {
            com.hexhaki.piece.fleet.FleetSounds.repair(ship, player);
        }
    }

    /**
     * 5.2.6: the menu's Figurehead tab ({@code press}: fleet/Figureheads). CARVE: the carving made from its materials into one's pack
     * (creative: free), to fit with FIT; FIT: one carried set on her bow (spent unless creative), the carving she wore given back;
     * TAKE_OFF: hers given back, her own figurehead again; UPGRADE: hers (the colossal one's regular carving) carved up in place into the
     * colossal one, its upgrade paid. Each checked against her as she is now, whatever the menu showed.
     */
    static void figurehead(ServerPlayer player, FleetShip ship, Figureheads.Carving c, int press) {
        if (c == null) {
            return;
        }
        Item item = com.hexhaki.piece.PieceItems.figurehead(c.id());
        if (item == null) {
            return;
        }
        String title = Figureheads.title(c);
        switch (press) {
            case Figureheads.CARVE -> {
                // 6.6.3: carved in the workshop (fleet/Workshop), into one's pack when it is done, to Fit
                if (WorkshopServer.start(player, com.hexhaki.piece.fleet.Workshop.CARVING, c.id())) {
                    FleetSounds.repair(ship, player);
                }
            }
            case Figureheads.FIT -> {
                if (c.id().equals(ship.figurehead)) {
                    return;
                }
                ItemStack held = null;
                Inventory inv = player.m_150109_();
                for (int i = 0; i < inv.m_6643_() && held == null; i++) {
                    if (inv.m_8020_(i).m_41720_() == item) {
                        held = inv.m_8020_(i);
                    }
                }
                if (held == null && !player.m_150110_().f_35937_) {
                    refuse(player, "Carve the " + title + " first");
                    return;
                }
                if (held != null && !player.m_150110_().f_35937_) {
                    held.m_41774_(1);
                }
                String was = ship.figurehead;
                ship.figurehead = c.id();
                ship.refit();
                giveCarving(player, was);
                FleetSounds.repair(ship, player);
                tell(player, title + " fitted to her bow" + (was.isEmpty() ? "" : ": her old one is in the pack"));
            }
            case Figureheads.TAKE_OFF -> {
                if (!c.id().equals(ship.figurehead)) {
                    return;
                }
                ship.figurehead = "";
                ship.refit();
                giveCarving(player, c.id());
                FleetSounds.repair(ship, player);
                tell(player, title + " taken off: her own figurehead again");
            }
            case Figureheads.UPGRADE -> {
                if (c.from() == null || !c.from().equals(ship.figurehead)) {
                    refuse(player, "She must wear the " + Figureheads.title(Figureheads.get(c.from()) == null ? c : Figureheads.get(c.from()))
                        + " to carve it up");
                    return;
                }
                if (!pay(player, c.upgrade())) {
                    return;
                }
                ship.figurehead = c.id();
                ship.refit();
                FleetSounds.repair(ship, player);
                tell(player, "Her figurehead carved up: the colossal " + title);
            }
            default -> {
            }
        }
    }

    /** 5.2.6: a carving's item into one's pack (at one's feet if it is full; "": nothing). */
    static void giveCarving(ServerPlayer player, String carving) {
        Item item = carving.isEmpty() ? null : com.hexhaki.piece.PieceItems.figurehead(carving);
        if (item == null) {
            return;
        }
        ItemStack stack = new ItemStack(item, 1);
        if (!player.m_150109_().m_36054_(stack)) {
            player.m_36176_(stack, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------ paying

    /** Takes {@code cost} from {@code player}'s inventory if it is all there (true), else says what is missing (false). Creative: free. */
    static boolean pay(ServerPlayer player, List<Shipwright.Part> cost) {
        if (player.m_150110_().f_35937_) {
            return true;
        }
        Inventory inv = player.m_150109_();
        for (Shipwright.Part part : cost) {
            int have = count(inv, part.material());
            if (have < part.count()) {
                refuse(player, "Missing " + Shipwright.materialName(part.material(), part.count() - have));
                return false;
            }
        }
        for (Shipwright.Part part : cost) {
            int left = part.count();
            for (int i = 0; i < inv.m_6643_() && left > 0; i++) {
                ItemStack stack = inv.m_8020_(i);
                if (matches(stack, part.material())) {
                    int take = Math.min(left, stack.m_41613_());
                    stack.m_41774_(take);
                    left -= take;
                }
            }
        }
        return true;
    }

    /** How much of {@code material} is in {@code inv}. */
    public static int count(Inventory inv, String material) {
        int n = 0;
        for (int i = 0; i < inv.m_6643_(); i++) {
            ItemStack stack = inv.m_8020_(i);
            if (matches(stack, material)) {
                n += stack.m_41613_();
            }
        }
        return n;
    }

    public static boolean matches(ItemStack stack, String material) {
        if (stack.m_41619_()) {
            return false;
        }
        if (Shipwright.PLANKS.equals(material)) {
            return stack.m_204117_(com.hexhaki.piece.fleet.FleetServer.PLANKS);
        }
        if (Shipwright.WOOL.equals(material)) {
            return stack.m_204117_(WOOL);
        }
        if (Shipwright.LOGS.equals(material)) {
            return stack.m_204117_(LOGS);
        }
        Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(id(material));
        return item != null && stack.m_41720_() == item;
    }

    /** Gives {@code parts} back (a tag's material as oak planks or white wool), what does not fit dropped at one's feet. */
    static void give(ServerPlayer player, List<Shipwright.Part> parts) {
        for (Shipwright.Part part : parts) {
            String id = Shipwright.PLANKS.equals(part.material()) ? "minecraft:oak_planks"
                : Shipwright.WOOL.equals(part.material()) ? "minecraft:white_wool"
                : Shipwright.LOGS.equals(part.material()) ? "minecraft:oak_log" : part.material();
            Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(id(id));
            if (item == null) {
                continue;
            }
            int left = part.count();
            while (left > 0) {
                int n = Math.min(left, 64);
                ItemStack stack = new ItemStack(item, n);
                if (!player.m_150109_().m_36054_(stack)) {
                    player.m_36176_(stack, false);
                }
                left -= n;
            }
        }
    }

    /** "minecraft:iron_ingot" as a ResourceLocation. */
    static ResourceLocation id(String name) {
        int colon = name.indexOf(':');
        return new ResourceLocation(name.substring(0, colon), name.substring(colon + 1));
    }

    static void tell(ServerPlayer player, String text) {
        com.hexhaki.piece.network.PieceNetwork.sendTo(player, new com.hexhaki.piece.network.S2CYardWord(text, false));
    }

    /** Why {@code player}'s press did nothing: said in the menu, as {@link #tell}. */
    static void refuse(ServerPlayer player, String why) {
        com.hexhaki.piece.network.PieceNetwork.sendTo(player, new com.hexhaki.piece.network.S2CYardWord(why, true));
    }
}
