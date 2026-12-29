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
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.FurnitureItem;
import com.hexhaki.piece.fleet.Locker;
import com.hexhaki.piece.fleet.Prism;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.Still;
import com.hexhaki.piece.fleet.Stove;
import com.hexhaki.piece.network.C2SFurniture;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/**
 * 5.1.5 (the owner: "I want a lot of the things in the ships to be usable"; their cabin collection, fleet/Dockyard): a player's word to
 * a ship's furniture (network/C2SFurniture), checked here against her own: the piece in hand set at the place one aims at (her owner
 * alone; 5.2.4: on her grid where it fits, no one standing there), a piece turned (5.2.4: Shift + left-click), a piece taken up (sneaking, an empty hand: its item back, with what it
 * held and what stood on it), and a piece used for what it is: Minecraft's own menus (the crafting bench, the stoves, the brewing table,
 * the anvil, grindstone, loom and cartography table) on her own slots and work, her chests, lockers and bookshelves (the captain's
 * locker hers alone), her beds, the washstand's fresh water and the navigation table's reckoning. Every menu closes as soon as one walks
 * off from its piece, she sinks or it is taken up.
 */
public final class FurnitureServer {
    /** How far from a piece one may use it, and keep its menu open (blocks, eyes to its middle). */
    static final double USE_REACH = Dockyard.REACH + 1.0;
    static final double KEEP_REACH = Dockyard.REACH + 2.5;

    private FurnitureServer() {
    }

    public static void act(ServerPlayer p, int shipId, int action, String id) {
        if (!(p.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(shipId) instanceof FleetShip ship) || !ship.m_6084_()
            || !p.m_6084_() || p.m_5833_() || !ship.solid()) {
            return;
        }
        Dockyard.Rooms rooms = ship.rooms();
        if (rooms == null || Dockyard.kind(id) == 0) {
            return;
        }
        if (ship.natural) {
            ShipyardServer.refuse(p, "She sails under her own flag: she is no one's to take"); // 5.3.8: the sea's own ship
            return;
        }
        String piece = action == C2SFurniture.PLACE ? heldPiece(p) : ship.furniture.get(id);
        Dockyard.Socket socket = piece == null ? null : rooms.socket(ship.furniture, id, piece);
        if (socket == null || !reaches(p, ship, socket, piece)) {
            return; // (the client aims as the server does: a word from further is stale or false)
        }
        switch (action) {
            case C2SFurniture.PLACE -> place(p, ship, rooms, socket, piece);
            case C2SFurniture.TAKE -> take(p, ship, rooms, socket);
            case C2SFurniture.USE -> use(p, level, ship, socket);
            case C2SFurniture.UPGRADE -> upgrade(p, ship, socket);
            case C2SFurniture.ROTATE -> rotate(p, ship, rooms, socket, 1);
            case C2SFurniture.BACK -> rotate(p, ship, rooms, socket, -1);
            default -> {
            }
        }
    }

    /** The piece in either hand (its id), or null. */
    static String heldPiece(Player p) {
        ItemStack held = held(p);
        return held == null ? null : ((FurnitureItem) held.m_41720_()).piece;
    }

    /** Whether the piece at its place is within reach of one's eyes and in sight (none of her walls or decks between). */
    static boolean reaches(Player p, FleetShip ship, Dockyard.Socket socket, String id) {
        double[] eye = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20188_(), p.m_20189_(), eye);
        double[] m = Dockyard.middle(socket, Dockyard.piece(id));
        double dx = m[0] - eye[0];
        double dy = m[1] - eye[1];
        double dz = m[2] - eye[2];
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d > USE_REACH + 1.0) {
            return false;
        }
        if (d < 1e-6) {
            return true;
        }
        // in sight short of the piece's own box (about a block before its middle; a piece set on a wall, its wall)
        return Dockyard.clear(ship.met(), eye, new double[] {dx / d, dy / d, dz / d}, Math.max(0.0, d - 1.0), socket.socket());
    }

    /** Whether {@code p} may go on using the piece {@code piece} at {@code socket} of hers (its menu stays open while true). */
    static boolean near(Player p, FleetShip ship, String socket, String piece) {
        if (!ship.m_6084_() || !ship.solid() || !piece.equals(ship.furniture.get(socket)) || !p.m_6084_()) {
            return false;
        }
        double[] w = ship.pieceWorld(socket);
        if (w == null) {
            return false;
        }
        double dx = w[0] - p.m_20185_();
        double dy = w[1] - p.m_20188_();
        double dz = w[2] - p.m_20189_();
        return dx * dx + dy * dy + dz * dz <= KEEP_REACH * KEEP_REACH;
    }

    // ------------------------------------------------------------------------------------------------------------ placing

    /** The piece in either hand (its stack), or null. */
    static ItemStack held(Player p) {
        if (p.m_21205_().m_41720_() instanceof FurnitureItem) {
            return p.m_21205_();
        }
        return p.m_21206_().m_41720_() instanceof FurnitureItem ? p.m_21206_() : null;
    }

    static void place(ServerPlayer p, FleetShip ship, Dockyard.Rooms rooms, Dockyard.Socket socket, String piece) {
        ItemStack held = held(p);
        if (held == null) {
            return;
        }
        String why = ShipyardServer.refused(p, ship);
        if (why == null) {
            why = Dockyard.refused(rooms, ship.furniture, socket.socket(), piece);
        }
        if (why == null && com.hexhaki.piece.fleet.GunPlaces.inWay(ship.type, rooms, socket.socket(), piece)) {
            why = "Too near one of her guns";
        }
        if (why == null && (standing(ship, socket, piece) || ship.inDoorway(socket.socket()))) {
            why = "Someone is standing there";
        }
        if (why != null) {
            ShipyardServer.refuse(p, why);
            return;
        }
        ship.unhung(socket.socket()); // (a door is hung shut)
        ship.furniture.put(socket.socket(), piece);
        ship.refit();
        Quests.post(p, com.hexhaki.piece.quest.Deed.FURNISH, piece, 1); // the owner's Progression list: a living space aboard
        if (!p.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        FleetSounds.repair(ship, p);
        ShipyardServer.tell(p, Dockyard.name(piece) + " set (" + socket.room() + ")");
    }

    /**
     * 5.2.4 (the owner: "The user should be able to rotate it, like by shift left clicking on things"): the piece at {@code socket}
     * turned a quarter in place (a wall's piece: to her next wall about its square), the next turn that fits; what it holds and what
     * stands on it go with it. Her owner alone; no one asleep or sitting on it, no one where it would stand.
     */
    static void rotate(ServerPlayer p, FleetShip ship, Dockyard.Rooms rooms, Dockyard.Socket socket, int way) {
        String id = socket.socket();
        String piece = ship.furniture.get(id);
        if (piece == null) {
            return;
        }
        if (Dockyard.kind(id) == Dockyard.DOOR) {
            return; // (a door hangs as its frame does)
        }
        String why = ShipyardServer.refused(p, ship);
        if (why == null && (ship.sleepingIn(id) || ship.seated(id))) {
            why = "Someone is on it";
        }
        if (why != null) {
            ShipyardServer.refuse(p, why);
            return;
        }
        String to = Dockyard.turned(rooms, ship.furniture, id, piece, way);
        if (to == null || com.hexhaki.piece.fleet.GunPlaces.inWay(ship.type, rooms, to, piece)) {
            ShipyardServer.refuse(p, "No room to turn the " + Dockyard.name(piece) + " here");
            return;
        }
        Dockyard.Socket now = rooms.socket(ship.furniture, to, piece);
        if (now != null && Dockyard.kind(id) != Dockyard.TOP && standing(ship, now, piece)) {
            ShipyardServer.refuse(p, "Someone is standing there");
            return;
        }
        ship.rekey(id, to);
        ship.refit();
        FleetSounds.repair(ship, p);
    }

    /** Whether anyone stands where the piece's solid would be (they would be in it; on top of it is not in it). */
    static boolean standing(FleetShip ship, Dockyard.Socket socket, String piece) {
        java.util.List<Prism> solids = Dockyard.solids(socket, Dockyard.piece(piece));
        if (solids.isEmpty()) {
            return false;
        }
        java.util.List<Entity> near = new java.util.ArrayList<>(ship.aboard);
        if (ship.m_9236_() instanceof ServerLevel level) {
            near.addAll(level.m_6907_());
        }
        double[] l = new double[3];
        for (Entity e : near) {
            ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            double r = e.m_20205_() * 0.5;
            for (Prism solid : solids) {
                double dx = l[0] - solid.cx;
                double dz = l[2] - solid.cz;
                if (l[1] + e.m_20206_() > solid.minY && l[1] < solid.maxY && Math.abs(dx * solid.ux + dz * solid.uz) <= solid.a + r
                    && Math.abs(-dx * solid.uz + dz * solid.ux) <= solid.b + r) {
                    return true;
                }
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------ taking up

    static void take(ServerPlayer p, FleetShip ship, Dockyard.Rooms rooms, Dockyard.Socket socket) {
        String piece = ship.furniture.get(socket.socket());
        if (piece == null) {
            return;
        }
        String why = ShipyardServer.refused(p, ship);
        if (why != null) {
            ShipyardServer.refuse(p, why);
            return;
        }
        java.util.List<String> gone = new java.util.ArrayList<>(Dockyard.onTop(ship.furniture, socket.socket()));
        gone.add(socket.socket());
        for (String s : gone) {
            if (ship.sleepingIn(s)) {
                ShipyardServer.refuse(p, "Someone is asleep in it");
                return;
            }
            if (ship.seated(s)) {
                ShipyardServer.refuse(p, "Someone is sitting on it"); // 5.1.9
                return;
            }
        }
        for (String s : gone) {
            String what = ship.furniture.remove(s);
            ship.empty(s, p, null);
            net.minecraft.world.item.Item item = com.hexhaki.piece.PieceItems.furniture(what);
            if (item != null) {
                ItemStack stack = new ItemStack(item, 1);
                if (!p.m_150109_().m_36054_(stack)) {
                    p.m_36176_(stack, false);
                }
            }
        }
        ship.refit();
        FleetSounds.repair(ship, p);
        ShipyardServer.tell(p, Dockyard.name(piece) + " taken up");
    }

    // ------------------------------------------------------------------------------------------------------------ climbing

    /**
     * 5.1.9 (the owner: "lots of upgradable storage"): the stores crate at {@code socket} climbed to the next one up (a Stores Crate to an
     * Iron-Banded Crate, to a Brass-Bound Crate, to a Strongroom Chest), what it takes paid from one's inventory (creative: free), her owner
     * alone; its things kept in its bigger hold (FleetShip.locker), a menu still open on it closed.
     */
    static void upgrade(ServerPlayer p, FleetShip ship, Dockyard.Socket socket) {
        String id = ship.furniture.get(socket.socket());
        Dockyard.Piece piece = Dockyard.piece(id);
        if (piece == null) {
            return;
        }
        String next = piece.upgradeTo();
        if (next == null || Dockyard.piece(next) == null) {
            ShipyardServer.refuse(p, "The " + Dockyard.name(id) + " climbs no further");
            return;
        }
        String why = ShipyardServer.refused(p, ship);
        if (why != null) {
            ShipyardServer.refuse(p, why);
            return;
        }
        if (!ShipyardServer.pay(p, Dockyard.upgrade(id))) {
            return; // (pay says what is missing)
        }
        ship.furniture.put(socket.socket(), next);
        ship.locker(socket.socket()); // (its hold grown now, its things in it)
        ship.refit();
        FleetSounds.repair(ship, p);
        ShipyardServer.tell(p, "The " + Dockyard.name(id) + " is now a " + Dockyard.name(next) + ": " + Dockyard.piece(next).rows() * 9 + " slots");
    }

    // ------------------------------------------------------------------------------------------------------------ using

    static void use(ServerPlayer p, ServerLevel level, FleetShip ship, Dockyard.Socket socket) {
        String id = ship.furniture.get(socket.socket());
        Dockyard.Piece piece = Dockyard.piece(id);
        if (piece == null) {
            return;
        }
        String name = Dockyard.name(id);
        Predicate<Player> ok = who -> near(who, ship, socket.socket(), id);
        double[] w = ship.pieceWorld(socket.socket());
        ContainerLevelAccess access = ContainerLevelAccess.m_39289_(level, BlockPos.m_274561_(w[0], w[1], w[2]));
        Component title = Component.m_237113_(name);
        switch (piece.behavior()) {
            case Dockyard.SEAT -> {
                // 5.1.9: sat down on it (a bench's free place nearest), facing its front
                if (p.m_20159_() || !ship.sit(p, socket.socket())) {
                    ShipyardServer.refuse(p, "There's no free place on the " + name);
                }
            }
            case Dockyard.CRAFTING -> p.m_5893_(new SimpleMenuProvider((i, inv, who) -> new net.minecraft.world.inventory.CraftingMenu(i, inv, access) {
                @Override
                public boolean m_6875_(Player player) {
                    return ok.test(player);
                }
            }, title));
            case Dockyard.ANVIL -> p.m_5893_(new SimpleMenuProvider((i, inv, who) -> new net.minecraft.world.inventory.AnvilMenu(i, inv, access) {
                @Override
                public boolean m_6875_(Player player) {
                    return ok.test(player);
                }
            }, title));
            case Dockyard.GRINDSTONE -> p.m_5893_(new SimpleMenuProvider((i, inv, who) -> new net.minecraft.world.inventory.GrindstoneMenu(i, inv, access) {
                @Override
                public boolean m_6875_(Player player) {
                    return ok.test(player);
                }
            }, title));
            case Dockyard.LOOM -> p.m_5893_(new SimpleMenuProvider((i, inv, who) -> new net.minecraft.world.inventory.LoomMenu(i, inv, access) {
                @Override
                public boolean m_6875_(Player player) {
                    return ok.test(player);
                }
            }, title));
            case Dockyard.CARTOGRAPHY -> p.m_5893_(new SimpleMenuProvider((i, inv, who) ->
                new net.minecraft.world.inventory.CartographyTableMenu(i, inv, access) {
                    @Override
                    public boolean m_6875_(Player player) {
                        return ok.test(player);
                    }
                }, title));
            case Dockyard.FURNACE, Dockyard.SMOKER, Dockyard.BLAST -> {
                Stove stove = ship.stove(socket.socket());
                if (stove == null) {
                    return;
                }
                stove.items.near = ok;
                p.m_5893_(new SimpleMenuProvider((i, inv, who) -> switch (piece.behavior()) {
                    case Dockyard.SMOKER -> new net.minecraft.world.inventory.SmokerMenu(i, inv, stove.items, stove.data);
                    case Dockyard.BLAST -> new net.minecraft.world.inventory.BlastFurnaceMenu(i, inv, stove.items, stove.data);
                    default -> new net.minecraft.world.inventory.FurnaceMenu(i, inv, stove.items, stove.data);
                }, title));
            }
            case Dockyard.BREWING -> {
                Still still = ship.still(socket.socket());
                if (still == null) {
                    return;
                }
                still.items.near = ok;
                p.m_5893_(new SimpleMenuProvider((i, inv, who) -> new net.minecraft.world.inventory.BrewingStandMenu(i, inv, still.items, still.data),
                    title));
            }
            case Dockyard.BED -> {
                int bed = FleetServer.bedAt(ship, socket.socket(), p);
                if (bed >= 0) {
                    FleetServer.sleep(p, ship, bed);
                }
            }
            case Dockyard.LAMP -> {
                // 5.2.0: lit, or put out (her lights laid again on every client: client/fleet/ShipLights)
                boolean alight = ship.toggleLamp(socket.socket());
                FleetSounds.at(level, w[0], w[1] + 0.4, w[2], alight ? FleetSounds.LAMP_ON : FleetSounds.LAMP_OUT, 0.8F, 1.0F);
            }
            case Dockyard.DOORS -> {
                String why = ship.useDoor(level, socket.socket(), p);
                if (why != null) {
                    ShipyardServer.refuse(p, why);
                }
            }
            case Dockyard.WASHSTAND -> wash(p, level, w);
            case Dockyard.NAVIGATION -> DecorServer.say(p, reckoning(ship));
            default -> {
                com.hexhaki.piece.fleet.Decor what = com.hexhaki.piece.fleet.Decor.of(id);
                if (what != null) {
                    DecorServer.use(p, level, ship, socket.socket(), what, w);
                    return;
                }
                Locker box = ship.locker(socket.socket());
                if (box == null) {
                    return;
                }
                if (Dockyard.PRIVATE.equals(piece.behavior()) && ship.owner != null && !ship.owner.equals(p.m_20148_()) && !p.m_20310_(2)) {
                    ShipyardServer.refuse(p, "The " + name + " is her captain's alone");
                    return;
                }
                box.near = ok;
                int rows = box.m_6643_() / 9;
                // 5.1.9: up to six rows (the stores crates upgraded: 36, 45, 54 slots)
                net.minecraft.world.inventory.MenuType<?> type = switch (rows) {
                    case 1 -> net.minecraft.world.inventory.MenuType.f_39957_;
                    case 2 -> net.minecraft.world.inventory.MenuType.f_39958_;
                    case 4 -> net.minecraft.world.inventory.MenuType.f_39960_;
                    case 5 -> net.minecraft.world.inventory.MenuType.f_39961_;
                    case 6 -> net.minecraft.world.inventory.MenuType.f_39962_;
                    default -> net.minecraft.world.inventory.MenuType.f_39959_;
                };
                p.m_5893_(new SimpleMenuProvider((i, inv, who) -> new net.minecraft.world.inventory.ChestMenu(type, i, inv, box, rows), title));
            }
        }
    }

    /** The washstand: a glass bottle filled with water, an empty bucket with a bucket of water. */
    static void wash(ServerPlayer p, ServerLevel level, double[] w) {
        net.minecraft.world.InteractionHand hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        ItemStack held = p.m_21120_(hand);
        ItemStack filled;
        String sound;
        if (ShipyardServer.matches(held, "minecraft:glass_bottle")) {
            filled = new ItemStack(item("minecraft:potion"), 1);
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.m_128359_("Potion", "minecraft:water"); // a water bottle is a potion item whose potion is water
            filled.m_41751_(tag);
            sound = FleetSounds.FILL_BOTTLE;
        } else if (ShipyardServer.matches(held, "minecraft:bucket")) {
            filled = new ItemStack(item("minecraft:water_bucket"), 1);
            sound = FleetSounds.FILL_BUCKET;
        } else {
            ShipyardServer.refuse(p, "Hold a glass bottle or an empty bucket to fill it");
            return;
        }
        if (!p.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        if (held.m_41619_()) {
            p.m_21008_(hand, filled);
        } else if (!p.m_150109_().m_36054_(filled)) {
            p.m_36176_(filled, false);
        }
        FleetSounds.at(level, w[0], w[1], w[2], sound, 1.0F, 1.0F);
    }

    static net.minecraft.world.item.Item item(String id) {
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(ShipyardServer.id(id));
    }

    /** The navigation table: where she is, her heading and her speed. */
    static String reckoning(FleetShip ship) {
        String[] points = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        double bow = ((ship.yawDegrees() + 180.0) % 360.0 + 360.0) % 360.0; // her bow's compass bearing (north: -z)
        int point = (int) Math.round(bow / 22.5) % 16;
        double speed = Math.abs(ship.motion.speed) * 20.0;
        return String.format(java.util.Locale.ROOT, "X %d, Z %d · Heading %s · %.1f blocks/s", Math.round(ship.m_20185_()), Math.round(ship.m_20189_()),
            points[point], speed);
    }

    /** Whether {@code p} is aboard {@code ship} (her decks or her stations). */
    static boolean aboard(Player p, FleetShip ship) {
        return Decks.aboard(p) == ship || p.m_20202_() == ship;
    }
}
