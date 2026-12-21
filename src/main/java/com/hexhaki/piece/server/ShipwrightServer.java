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

import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.Standing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.fleet.Shipyard;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CShipwright;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.registries.RegistryObject;

/**
 * 5.1.2 (the pack's prompt: "On interaction open a server-backed menu with three actions: Buy a starter, Refit my ship, and Commission the
 * next hull ... Tie each disabled action to its reason"): the shipwright's counter on the server. A townsperson of the shipwright's trade
 * (npc/Civilian, server/SeaTalkServer's "Let's talk ships.") opens it; every action is checked here again, whatever the counter showed:
 * the same shipwright alive and within {@link Shipyard#TALK}, the materials (a creative player pays nothing), and for a starter its berth
 * (the nearest open water near the shipwright where her whole hull and her masts fit, found again before anything is paid; kept in the
 * shipwright's own data while it stays free), for her next hull the ship's owner, her line, her state and one's standing. A starter is
 * launched owned, anchored, at the berth, her bow to the sea; the receipt names her and where she lies.
 */
public final class ShipwrightServer {
    /** The shipwright's berth (in their own data): x, y, z, heading, the type it was found for. */
    static final String BERTH = "HexPieceBerth";
    /** How long the shipwright stands by the player after each word at the counter or work at their dock (ticks). */
    static final long HOLD = 1200L;
    /** When a berth for a type was last looked for and none found (in the shipwright's data), and how long that holds (ticks). */
    static final String NO_BERTH = "HexPieceNoBerth_";
    static final long AGAIN = 600L;

    private ShipwrightServer() {
    }

    /** The counter of {@code npc} opened for {@code player} (or told again after an action). */
    public static void open(ServerPlayer player, Civilian npc) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        List<String> starters = Shipyard.starters();
        List<String> why = new ArrayList<>();
        String oneShip = ShipBoard.oneShipBlocked(player); // 5.4.9: one ship each
        for (String id : starters) {
            String reason = oneShip != null ? oneShip : ready(id);
            if (reason == null && berth(level, npc, id) == null) {
                reason = "No open water near this yard where she fits";
            }
            why.add(reason == null ? "" : reason);
        }
        FleetShip ship = ownShip(player, npc);
        String shipWhy = ship == null ? "None of your ships lies at this dock (within " + (int) Shipyard.DOCK + " blocks)" : "";
        String commissionWhy = ship == null ? shipWhy : commissionBlocked(player, ship);
        int condition = ship == null ? 100 : (int) Math.round(100.0 * ship.health / Math.max(1.0F, ship.maxHealth));
        PieceProfile profile = ProfileServer.of(player);
        int level0 = new Standing(profile.faction(), profile.renown()).level();
        PieceNetwork.sendTo(player, new S2CShipwright(npc.m_19879_(), npc.title(), starters, why, ship == null ? -1 : ship.m_19879_(),
            ship == null ? shipWhy : "", commissionWhy == null ? "" : commissionWhy, condition, level0, brigStanding(), flagshipStanding()));
    }

    /** {@code player}'s word at the counter of shipwright {@code npcId}: {@code action} (Shipyard: BUY, HAMMER, COMMISSION, REFIT; -1 refresh). */
    public static void act(ServerPlayer player, int npcId, int action, int a) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (action == Shipyard.LEAVE) {
            if (player.m_9236_().m_6815_(npcId) instanceof Civilian c) {
                c.talking(null, -1); // the counter closed: the shipwright free to go about the yard
            }
            return;
        }
        Civilian npc = shipwright(player, npcId);
        if (npc == null) {
            ShipyardServer.tell(player, "Stand by the shipwright to deal with them");
            return;
        }
        npc.talking(player, level.m_46467_() + HOLD);
        switch (action) {
            case Shipyard.BUY -> buy(player, level, npc, a);
            case Shipyard.HAMMER -> hammer(player);
            case Shipyard.COMMISSION -> {
                if (level.m_6815_(a) instanceof FleetShip ship && ship == ownShip(player, npc)) {
                    ShipyardServer.act(player, ship.m_19879_(), Shipwright.UPGRADE, 0, 0); // her owner, her state, the dock: all checked there
                }
            }
            case Shipyard.REFIT -> {
                return; // the hammer's menu opened at the dock: the shipwright held there (atDock holds them while it is used)
            }
            default -> {
            }
        }
        open(player, npc);
    }

    /** The shipwright {@code npcId} if {@code player} may deal with them now: a living shipwright within reach. */
    static Civilian shipwright(ServerPlayer player, int npcId) {
        if (player.m_9236_().m_6815_(npcId) instanceof Civilian c && c.m_6084_() && c.trade() == SeaTalk.Trade.SHIPWRIGHT
            && c.m_20280_(player) <= Shipyard.TALK * Shipyard.TALK) {
            return c;
        }
        return null;
    }

    /** Whether {@code player} stands by a shipwright whose dock {@code ship} lies at (the hammer's menu without the hammer). */
    public static boolean atDock(ServerPlayer player, FleetShip ship) {
        for (Civilian c : player.m_9236_().m_6443_(Civilian.class, player.m_20191_().m_82400_(Shipyard.TALK),
            c -> c.m_6084_() && c.trade() == SeaTalk.Trade.SHIPWRIGHT)) {
            if (c.m_20280_(player) <= Shipyard.TALK * Shipyard.TALK && dockDistance(c, ship) <= Shipyard.DOCK) {
                c.talking(player, player.m_9236_().m_46467_() + HOLD); // they stay by while their dock's work goes on
                return true;
            }
        }
        return false;
    }

    /**
     * How far {@code ship} lies from {@code npc}'s dock (her nearest side): from the shipwright, or from one of their berths (6.8.4: an
     * inland shipwright's berths lie by the shore, out of DOCK of them).
     */
    static double dockDistance(Civilian npc, FleetShip ship) {
        double d = ShipyardServer.distance(npc, ship);
        CompoundTag data = npc.getPersistentData();
        for (String id : ShipTypes.IDS) {
            if (data.m_128441_(BERTH + "_" + id)) {
                CompoundTag b = data.m_128469_(BERTH + "_" + id);
                d = Math.min(d, ShipyardServer.distance(b.m_128459_("X"), b.m_128459_("Y"), b.m_128459_("Z"), ship));
            }
        }
        return d;
    }

    /** {@code player}'s own ship nearest the shipwright within the dock, afloat and whole (null: none). */
    static FleetShip ownShip(ServerPlayer player, Civilian npc) {
        FleetShip best = null;
        double bestD = Shipyard.DOCK;
        for (FleetShip s : Decks.ships(player.m_9236_())) {
            if (!s.m_6084_() || s.wreck || s.sinkTicks > 0 || !player.m_20148_().equals(s.owner)) {
                continue;
            }
            double d = dockDistance(npc, s);
            if (d <= bestD) {
                bestD = d;
                best = s;
            }
        }
        return best;
    }

    /** Why her next hull cannot be commissioned now (null: it can). */
    static String commissionBlocked(ServerPlayer player, FleetShip ship) {
        boolean manned = false;
        for (int r : ship.stationRider) {
            manned |= r >= 0;
        }
        String why = Shipwright.upgradeBlocked(ship.type, ship.sinkTicks > 0, manned);
        if (why != null) {
            return why;
        }
        if (ship.sleeping(null)) {
            return "Someone is asleep aboard her"; // 5.8.2: never broken up under a sleeper (as a berth is never fitted or taken off)
        }
        if (Math.abs(ship.motion.speed) > 0.02) {
            return "Bring her to a stop first";
        }
        ShipType next = ShipTypes.get(ship.type.bare.upgradeTo);
        String ready = ready(next.id);
        if (ready != null) {
            return ready;
        }
        PieceProfile profile = ProfileServer.of(player);
        return Shipyard.standingBlocked(next.tier, new Standing(profile.faction(), profile.renown()).level(), brigStanding(), flagshipStanding(),
            player.m_150110_().f_35937_);
    }

    /** Why a hull cannot be built at all (null: it can): her entity unregistered or her model missing. */
    static String ready(String id) {
        RegistryObject<EntityType<FleetShip>> kind = PieceEntities.FLEET.get(id);
        return kind == null ? "Her plans are missing from this yard" : null;
    }

    public static int brigStanding() {
        return (int) Math.round(PieceConfig.get(PieceConfig.SHIPYARD_BRIG, Shipyard.BRIG_STANDING));
    }

    public static int flagshipStanding() {
        return (int) Math.round(PieceConfig.get(PieceConfig.SHIPYARD_FLAGSHIP, Shipyard.FLAGSHIP_STANDING));
    }

    // ------------------------------------------------------------------------------------------------------ buying

    static void buy(ServerPlayer player, ServerLevel level, Civilian npc, int index) {
        List<String> starters = Shipyard.starters();
        if (index < 0 || index >= starters.size()) {
            return;
        }
        String id = starters.get(index);
        ShipType t = ShipTypes.get(id);
        String oneShip = ShipBoard.oneShipBlocked(player); // 5.4.9 (the owner: "capped at one ship per player"): before anything is paid
        if (oneShip != null) {
            ShipyardServer.tell(player, oneShip);
            return;
        }
        if (ready(id) != null) {
            ShipyardServer.tell(player, ready(id));
            return;
        }
        FleetShip ship = PieceEntities.FLEET.get(id).get().m_20615_(level);
        if (ship == null) {
            return;
        }
        double[] at = berth(level, npc, id);
        if (at == null) {
            ShipyardServer.tell(player, "No open water near this yard where she fits");
            return;
        }
        if (!ShipyardServer.pay(player, Shipyard.starterCost(t))) {
            return;
        }
        ship.place(at[0], at[1], at[2], at[3]);
        ship.owner = player.m_20148_();
        ship.refit();
        level.m_7967_(ship);
        Quests.post(player, com.hexhaki.piece.quest.Deed.SHIP_BUY, ship.type.id, 1); // the owner's Progression list: a ship bought
        FleetSounds.launch(ship);
        FleetShip.starterFurniture(player); // 5.2.4: her bench and stove, to set anywhere aboard her
        double dx = at[0] - npc.m_20185_();
        double dz = at[2] - npc.m_20189_();
        player.m_5661_(Component.m_237113_("§6" + npc.title() + ": §fYour " + t.name + " is moored at the berth, "
            + Math.round(Math.sqrt(dx * dx + dz * dz)) + " blocks " + compass(dx, dz) + " of the yard (" + Math.round(at[0]) + ", "
            + Math.round(at[2]) + "). Her helm is yours. Her joiner's bench and cast iron stove are in your pack: set them anywhere on her "
            + "floors."), false);
    }

    static void hammer(ServerPlayer player) {
        if (!room(player)) {
            ShipyardServer.tell(player, "Your pack is full: make room for the hammer first");
            return; // declined before anything is paid
        }
        if (!ShipyardServer.pay(player, Shipyard.hammerCost())) {
            return;
        }
        ItemStack hammer = new ItemStack(PieceItems.SHIPWRIGHT_HAMMER.get(), 1);
        if (!player.m_150109_().m_36054_(hammer)) {
            player.m_36176_(hammer, false);
        }
        ShipyardServer.tell(player, "A Shipwright's Hammer: use it by your ship to work on her anywhere");
    }

    /** Whether {@code player}'s pack (its 36 main slots) has an empty slot. */
    static boolean room(ServerPlayer player) {
        for (int i = 0; i < 36; i++) {
            if (player.m_150109_().m_8020_(i).m_41619_()) {
                return true;
            }
        }
        return player.m_150110_().f_35937_;
    }

    /** "north-east" for a way (dx, dz) (Minecraft's north: -Z). */
    static String compass(double dx, double dz) {
        String[] names = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
        double a = Math.toDegrees(Math.atan2(-dx, dz));
        return names[Math.floorMod((int) Math.round(a / 45.0), 8)];
    }

    // ------------------------------------------------------------------------------------------------------ the berth

    /**
     * The shipwright's berth for a ship of {@code id}: x, y (the water's surface), z and heading, where her whole hull is in open
     * water and her masts in the open air; the one they keep while it stays free, else the nearest found (null: none).
     */
    static double[] berth(ServerLevel level, Civilian npc, String id) {
        RegistryObject<EntityType<FleetShip>> kind = PieceEntities.FLEET.get(id);
        FleetShip probe = kind == null ? null : kind.get().m_20615_(level);
        if (probe == null) {
            return null;
        }
        CompoundTag data = npc.getPersistentData();
        String key = BERTH + "_" + id; // a berth for each hull: a cutter is longer than a sloop
        if (data.m_128441_(key)) {
            CompoundTag b = data.m_128469_(key);
            double[] kept = {b.m_128459_("X"), b.m_128459_("Y"), b.m_128459_("Z"), b.m_128459_("Yaw")};
            if (fits(level, probe, kept)) {
                return kept;
            }
        }
        long now = level.m_46467_();
        String none = NO_BERTH + id;
        if (data.m_128441_(none) && now - data.m_128454_(none) < AGAIN && now >= data.m_128454_(none)) {
            return null; // looked for a moment ago and none found: not looked for again every time the counter opens
        }
        int cx = (int) Math.floor(npc.m_20185_());
        int cz = (int) Math.floor(npc.m_20189_());
        int cy = (int) Math.floor(npc.m_20186_());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        double[] at = near(level, probe, cx, cy, cz, 0, 0, Shipyard.BERTH_RANGE, pos);
        if (at == null) {
            // 6.8.4: no open water near (a village at its island's heart): the berth by the nearest shore
            List<int[]> found = new ArrayList<>();
            for (int r = 0; r < Shipyard.SHORE_RAYS; r++) {
                for (int[] o : Shipyard.ray(r)) {
                    if (!level.m_46749_(pos.m_122178_(cx + o[0], cy, cz + o[1]))) {
                        break;
                    }
                    if (!Double.isNaN(surface(level, cx + o[0], cz + o[1], pos))) {
                        found.add(o);
                        break;
                    }
                }
            }
            for (int[] shore : Shipyard.shores(found)) {
                at = near(level, probe, cx, cy, cz, shore[0], shore[1], Shipyard.SHORE_BERTH, pos);
                if (at != null) {
                    break;
                }
            }
        }
        if (at == null) {
            data.m_128356_(none, now);
            return null;
        }
        CompoundTag b = new CompoundTag();
        b.m_128347_("X", at[0]);
        b.m_128347_("Y", at[1]);
        b.m_128347_("Z", at[2]);
        b.m_128347_("Yaw", at[3]);
        data.m_128365_(key, b);
        data.m_128473_(none);
        return at;
    }

    /**
     * The nearest berth within {@code range} of the point (ox, oz) off the shipwright at (cx, cy, cz), her bow away from the shipwright
     * (Shipyard.headings), loaded water only (null: none).
     */
    static double[] near(ServerLevel level, FleetShip probe, int cx, int cy, int cz, int ox, int oz, int range,
                         BlockPos.MutableBlockPos pos) {
        for (int[] o : Shipyard.berthOrder(range, Shipyard.BERTH_STEP)) {
            int dx = ox + o[0];
            int dz = oz + o[1];
            if (!level.m_46749_(pos.m_122178_(cx + dx, cy, cz + dz))) {
                continue;
            }
            double surface = surface(level, cx + dx, cz + dz, pos);
            if (Double.isNaN(surface)) {
                continue;
            }
            for (double yaw : Shipyard.headings(dx, dz)) {
                double[] at = {cx + dx + 0.5, surface, cz + dz + 0.5, yaw};
                if (fits(level, probe, at)) {
                    return at;
                }
            }
        }
        return null;
    }

    /** The water's surface over (x, z) where it is open sea at least two blocks deep (NaN: not). */
    static double surface(ServerLevel level, int x, int z, BlockPos.MutableBlockPos pos) {
        int top = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        pos.m_122178_(x, top, z);
        FluidState fluid = level.m_6425_(pos);
        if (!fluid.m_205070_(FluidTags.f_13131_) || !level.m_6425_(pos.m_122178_(x, top - 2, z)).m_205070_(FluidTags.f_13131_)) {
            return Double.NaN;
        }
        return top + fluid.m_76182_();
    }

    /**
     * Whether a ship laid at {@code at} (x, y, z, heading) is clear: her hull's skin (stopping at the first probe in a block, then
     * FleetShip.blocked for the rest, other ships included) and the air over her decks.
     */
    static boolean fits(ServerLevel level, FleetShip probe, double[] at) {
        probe.place(at[0], at[1], at[2], at[3]);
        double[] probes = probe.type.probes();
        double[] p = new double[3];
        BlockPos.MutableBlockPos at0 = new BlockPos.MutableBlockPos();
        for (int i = 0; i < probes.length; i += 3) {
            probe.frame.toWorld(probes[i], probes[i + 1], probes[i + 2], p);
            at0.m_122169_(p[0], p[1], p[2]);
            if (!level.m_46749_(at0)) {
                return false;
            }
            BlockState state = level.m_8055_(at0);
            if (!state.m_60795_() && !state.m_60812_(level, at0).m_83281_()) {
                return false;
            }
        }
        if (probe.blocked(level, probe.frame) > 0) {
            return false;
        }
        ShipType t = probe.type;
        double[] w = new double[3];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (double z = t.minZ + 1.0; z <= t.maxZ - 1.0; z += 2.0) {
            double half = t.halfWidth(z, t.deckY);
            for (double x = -half + 0.5; x <= half - 0.5; x += 2.0) {
                for (double y = t.deckY + 1.5; y <= t.maxY; y += 2.0) {
                    probe.frame.toWorld(x, y, z, w);
                    pos.m_122169_(w[0], w[1], w[2]);
                    BlockState state = level.m_8055_(pos);
                    if (!state.m_60795_() && !state.m_60812_(level, pos).m_83281_()) {
                        return false; // a roof, a bridge or a tree over where her decks and masts would be
                    }
                }
            }
        }
        return true;
    }
}
