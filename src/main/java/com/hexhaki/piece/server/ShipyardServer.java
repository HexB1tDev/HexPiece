package com.hexhaki.piece.server;

import com.hexhaki.piece.fleet.Decks;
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
 * 5.0.4 (the owner: a hammer "to change the upgrades like with a custom menu"): the shipwright's hammer's actions on the server
 * (network/C2SShipyard; the menu is client/fleet/ShipyardScreen): fitting a slot (a deck cannon, a triple turret, a berth, a cargo
 * chest), taking it off, setting her rig, choosing a fitting (her figurehead, ...) and trading her up to her line's next hull. Every one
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
        ShipType bare = ship.type.bare;
        String arg = "";
        if (action == Shipwright.INSTALL || action == Shipwright.REMOVE || action == Shipwright.PLACE) {
            if (a < 0 || a >= bare.slots.size()) {
                return;
            }
            arg = bare.slots.get(a).socket();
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
            if (a < 0 || a >= pieces.size() || (b != Shipwright.CRAFT && b != Shipwright.CARRIED)) {
                return;
            }
            arg = pieces.get(a).id();
        }
        String why = refused(player, ship);
        if (why != null) {
            tell(player, why);
            return;
        }
        switch (action) {
            case Shipwright.INSTALL -> install(player, ship, arg);
            case Shipwright.PLACE -> place(player, ship, arg);
            case Shipwright.REMOVE -> remove(player, ship, arg);
            case Shipwright.RIG -> rig(player, ship, arg);
            case Shipwright.OPTION -> option(player, ship, arg);
            case Shipwright.UPGRADE -> upgrade(player, level, ship);
            case Shipwright.FURNISH -> furnish(player, ship, arg, b == Shipwright.CARRIED);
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
     * 5.0.5: her new look from the menu's Apply (network/C2SShipLook): her paint, flag and name, checked against her type (malformed:
     * ignored) and her owner, reach and state as every other change; free (her look changes nothing of how she sails or fights).
     */
    public static void look(ServerPlayer player, int shipId, int[] paint, byte[] flag, String name) {
        if (!(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(shipId) instanceof FleetShip ship) || !ship.m_6084_()) {
            return;
        }
        if (!ShipLook.valid(ship.type.bare, paint, flag)) {
            return;
        }
        String why = refused(player, ship);
        if (why != null) {
            tell(player, why);
            return;
        }
        ship.paint = paint.clone();
        ship.flag = flag.clone();
        ship.name = ShipLook.cleanName(name);
        ship.refit();
        tell(player, "Her new look is set");
    }

    /** Why {@code player} may not work on {@code ship} now (null: they may). */
    static String refused(ServerPlayer player, FleetShip ship) {
        if (ship.owner != null && !ship.owner.equals(player.m_20148_()) && !player.m_20310_(2)) {
            return "She is not your ship";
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
        double[] l = new double[3];
        ship.frame.toLocal(player.m_20185_(), player.m_20186_(), player.m_20189_(), l);
        ShipType t = ship.type;
        double dx = Math.max(0.0, Math.max(t.minX - l[0], l[0] - t.maxX));
        double dz = Math.max(0.0, Math.max(t.minZ - l[2], l[2] - t.maxZ));
        double dy = Math.max(0.0, Math.max(t.minY - l[1], l[1] - t.maxY));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * 5.1.1: the kit for slot {@code socket}'s kind made (paid in materials) into the inventory: never fitted by it (the pack's prompt);
     * one fits it by holding it aboard her and right-clicking the slot that glows (client/fleet/KitAim, {@link #place}).
     */
    static void install(ServerPlayer player, FleetShip ship, String socket) {
        ShipType.Slot slot = ship.type.bare.slot(socket);
        if (slot == null) {
            return;
        }
        net.minecraft.world.item.Item kit = kitItem(slot.kind());
        if (kit == null || !pay(player, Shipwright.kit(slot.kind()))) {
            return;
        }
        ItemStack stack = new ItemStack(kit, 1);
        if (!player.m_150109_().m_36054_(stack)) {
            player.m_36176_(stack, false);
        }
        FleetSounds.repair(ship, player);
        tell(player, "A " + Shipwright.kindName(slot.kind()).toLowerCase(java.util.Locale.ROOT)
            + " kit: hold it aboard her and right-click the slot that glows green");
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
            tell(player, "Hold a " + Shipwright.kindName(slot.kind()).toLowerCase(java.util.Locale.ROOT) + " kit to fit that slot");
            return;
        }
        if (slot.kind().startsWith("berth") && ship.sleeping(socket)) {
            tell(player, "Someone is asleep aboard her");
            return;
        }
        if (!player.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        ship.installed.add(socket);
        ship.refit();
        FleetSounds.repair(ship, player);
        tell(player, Shipwright.kindName(slot.kind()) + " fitted (" + Shipwright.slotName(socket) + ")");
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
            tell(player, "Someone is asleep in that berth");
            return;
        }
        ship.dropChest(socket, player);
        int balls = ship.unload(socket); // 5.1.8: what was loaded in it, back to the player
        ship.installed.remove(socket);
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
     * Her trade up to her line's next hull, where she lies: the new hull takes her owner, her fittings where it has the same slots (the
     * rest given back as their refund, their chests emptied at one's feet), her fitting choices it has, a whole hull; everyone aboard is
     * set on her new deck at her helm; the old hull is gone. Refused without room for the bigger hull there (paid nothing).
     */
    static void upgrade(ServerPlayer player, ServerLevel level, FleetShip ship) {
        String why = ShipwrightServer.commissionBlocked(player, ship); // 5.1.2: her line, her state, one's standing
        if (why != null) {
            tell(player, why);
            return;
        }
        ShipType next = ShipTypes.get(ship.type.bare.upgradeTo);
        net.minecraftforge.registries.RegistryObject<net.minecraft.world.entity.EntityType<FleetShip>> kind =
            com.hexhaki.piece.PieceEntities.FLEET.get(next.id);
        FleetShip grown = kind == null ? null : kind.get().m_20615_(level);
        if (grown == null) {
            return;
        }
        grown.place(ship.m_20185_(), ship.m_20186_(), ship.m_20189_(), ship.frame.yaw);
        if (grown.blocked(level, grown.frame) > 0) {
            tell(player, "Not enough open water here for the " + next.name);
            return;
        }
        if (!pay(player, com.hexhaki.piece.fleet.Shipyard.commission(ship.type.bare, next, ship.health / Math.max(1.0F, ship.maxHealth)))) {
            return;
        }
        grown.owner = ship.owner != null ? ship.owner : player.m_20148_();
        List<Shipwright.Part> back = new ArrayList<>();
        for (String socket : ship.installed) {
            if (next.slot(socket) != null && next.slot(socket).kind().equals(ship.type.bare.slot(socket).kind())) {
                grown.installed.add(socket);
                grown.takeChest(socket, ship);
            } else {
                ship.dropChest(socket, player);
                giveKit(player, ship.type.bare.slot(socket).kind()); // 5.1.1: its kit back, to fit again
                com.hexhaki.piece.fleet.FleetServer.giveCannonballs(player, ship.unload(socket)); // 5.1.8: and its balls
            }
        }
        // 5.1.6: her furniture goes with her, piece by piece, into the new hull's places, with what it holds; what finds no place
        // comes back to the player with its contents; the new hull's own bench and stove where she brings none
        grown.furniture.clear();
        java.util.Map<String, String> into = new java.util.TreeMap<>();
        java.util.Map<String, String> moves = com.hexhaki.piece.fleet.Dockyard.moved(ship.rooms(), ship.furniture, grown.rooms(), into);
        grown.furniture.putAll(into);
        int left = 0;
        for (java.util.Map.Entry<String, String> e : ship.furniture.entrySet()) {
            String to = moves.get(e.getKey());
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
            player.m_5661_(Component.m_237113_(left + (left == 1 ? " piece" : " pieces") + " of her furniture found no place in the "
                + next.name + ": in your hands"), false);
        }
        for (java.util.Map.Entry<String, String> e : ship.options.entrySet()) {
            if (next.optionBones.containsKey(e.getKey()) && next.optionBones.get(e.getKey()).containsKey(e.getValue())) {
                grown.options.put(e.getKey(), e.getValue());
            }
        }
        // 5.0.5: her look goes with her: her name and flag, her paint where the new hull has the same part to paint
        grown.name = ship.name;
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
        grown.motion.anchored = ship.motion.anchored;
        grown.refit();
        grown.loadsFrom(ship); // 5.1.8: her guns go across with what is loaded in them
        List<Entity> aboard = new ArrayList<>(ship.aboard);
        level.m_7967_(grown);
        ship.m_146870_();
        ShipType.Point helm = grown.type.points.get("helm_control");
        double[] w = new double[3];
        for (Entity e : aboard) {
            if (helm != null) {
                grown.frame.toWorld(helm.x(), helm.y() + 0.05, helm.z() + 1.0, w);
            } else {
                grown.frame.toWorld(0.0, grown.type.deckY + 0.05, 0.0, w);
            }
            e.m_6021_(w[0], w[1], w[2]);
        }
        give(player, back);
        FleetSounds.launch(grown);
        tell(player, "She is the " + next.name + " now");
    }

    /**
     * 5.1.8 (the owner: "a button like craft and auto attach. It's instantly put where it should go. So the player has[n't] to be like
     * running around like a fucking maniac"): the menu's Furniture tab: {@code piece} set in her first free place that takes it (her
     * lowest rooms first; no one standing there), made from its materials (paid from one's inventory; creative: free) or, {@code
     * carried}, one of it taken from one's inventory. Her owner alone, within reach (as every other change, {@link #refused}).
     */
    static void furnish(ServerPlayer player, FleetShip ship, String piece, boolean carried) {
        com.hexhaki.piece.fleet.Dockyard.Rooms rooms = ship.rooms();
        String name = com.hexhaki.piece.fleet.Dockyard.name(piece);
        com.hexhaki.piece.fleet.Dockyard.Socket at = rooms == null ? null : place(rooms, ship, piece);
        if (at == null) {
            tell(player, "No free place on her takes a " + name);
            return;
        }
        if (carried) {
            Item item = com.hexhaki.piece.PieceItems.furniture(piece);
            Inventory inv = player.m_150109_();
            int slot = -1;
            for (int i = 0; i < inv.m_6643_() && item != null; i++) {
                if (inv.m_8020_(i).m_41720_() == item) {
                    slot = i;
                    break;
                }
            }
            if (slot < 0 && !player.m_150110_().f_35937_) {
                tell(player, "You carry no " + name);
                return;
            }
            if (slot >= 0 && !player.m_150110_().f_35937_) {
                inv.m_8020_(slot).m_41774_(1);
            }
        } else {
            java.util.List<Shipwright.Part> cost = com.hexhaki.piece.fleet.Dockyard.materials(piece);
            if (cost.isEmpty() || !pay(player, cost)) {
                return;
            }
        }
        ship.furniture.put(at.socket(), piece);
        ship.refit();
        com.hexhaki.piece.fleet.FleetSounds.repair(ship, player);
        tell(player, name + " set (" + Shipwright.slotName(at.room()) + ")");
    }

    /** Her first free place (her lowest rooms first) that takes {@code piece} with no one standing there, or null. */
    static com.hexhaki.piece.fleet.Dockyard.Socket place(com.hexhaki.piece.fleet.Dockyard.Rooms rooms, FleetShip ship, String piece) {
        com.hexhaki.piece.fleet.Dockyard.Socket best = null;
        for (com.hexhaki.piece.fleet.Dockyard.Socket s : rooms.sockets()) {
            if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, ship.furniture, s, piece) == null && (best == null || s.floorY() < best.floorY())
                && !FurnitureServer.standing(ship, s, piece)) {
                best = s;
            }
        }
        return best;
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
                tell(player, "Missing " + Shipwright.materialName(part.material(), part.count() - have));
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
        player.m_5661_(Component.m_237113_(text), true);
    }
}
