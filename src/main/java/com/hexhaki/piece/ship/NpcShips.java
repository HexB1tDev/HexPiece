package com.hexhaki.piece.ship;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 4.5.4 (the owner: "Pirates and Marines now spawn in their own big boats in the sea ... Each ship should carry between 2-8 NPCS ...
 * this has to be very careful in order to minimize lag and possible bugs"): the sides' ships at sea (ship/ShipPlans' brig and frigate,
 * built as any ship is: ShipAssembly.grid, ShipEntity.build), each crewed by 2 to 8 fighters of its side (their ranks by rarity, one of
 * the top tier its captain) standing on her deck as riders (as a player who launches a ship). Kept few and far: in deep open sea only,
 * {@link #LEAST} to {@link #MOST_AWAY} blocks from a player who has none within {@link #NEAR}, {@link #APART} from any other ship, at
 * most {@link #MOST} in the world; looked at every {@link #CHECK} ticks. Never kept: a ship no player has been within {@link #FAR} of for
 * {@link #GONE_AFTER} ticks is removed with her crew, and one found after a restart (her tag, not known) is removed at once.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NpcShips {
    /** A side's ship's persistent tag (her side's ordinal) and her crew's (the ship's uuid). */
    static final String SHIP_TAG = "HexPieceNpcShip";
    static final String CREW_TAG = "HexPieceShipCrew";
    static final int MOST = 4;
    static final int CHECK = 400;
    static final double NEAR = 256.0;
    static final double LEAST = 90.0;
    static final double MOST_AWAY = 128.0;
    static final double APART = 200.0;
    static final double FAR = 320.0;
    static final long GONE_AFTER = 2400L;
    /** How deep the sea must be under her (blocks). */
    static final int DEEP = 8;

    static final class Npc {
        final ShipEntity ship;
        final Faction side;
        final List<SeaFighter> crew = new ArrayList<>();
        long seen;

        Npc(ShipEntity ship, Faction side, long seen) {
            this.ship = ship;
            this.side = side;
            this.seen = seen;
        }
    }

    static final List<Npc> SHIPS = new ArrayList<>();

    private NpcShips() {
    }

    /** Whether {@code ship} is one of the sides' (her tag) that this server no longer knows (after a restart): to be removed. */
    static boolean orphan(ShipEntity ship) {
        if (!ship.getPersistentData().m_128441_(SHIP_TAG)) {
            return false;
        }
        for (Npc n : SHIPS) {
            if (n.ship == ship) {
                return false;
            }
        }
        return true;
    }

    /** The side of a ship of the sides', or UNSET for a player's. */
    public static Faction side(ShipEntity ship) {
        for (Npc n : SHIPS) {
            if (n.ship == ship) {
                return n.side;
            }
        }
        return Faction.UNSET;
    }

    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_
            || level.m_46467_() % CHECK != 0) {
            return;
        }
        long now = level.m_46467_();
        List<? extends Player> players = level.m_6907_();
        // the gone forgotten; the far kept until no one has been near for a while, then removed with their crews
        for (Iterator<Npc> it = SHIPS.iterator(); it.hasNext(); ) {
            Npc n = it.next();
            if (n.ship.m_213877_()) {
                n.crew.forEach(c -> c.m_146870_());
                it.remove();
                continue;
            }
            for (Player p : players) {
                if (p.m_20280_(n.ship) < FAR * FAR) {
                    n.seen = now;
                }
            }
            if (now - n.seen > GONE_AFTER) {
                n.crew.forEach(c -> c.m_146870_());
                n.ship.m_146870_();
                it.remove();
            }
        }
        // crew left from before a restart, near the players: gone
        for (Player p : players) {
            for (SeaFighter f : level.m_6443_(SeaFighter.class, p.m_20191_().m_82400_(MOST_AWAY), f -> f.getPersistentData().m_128441_(CREW_TAG))) {
                boolean known = false;
                for (Npc n : SHIPS) {
                    known |= n.crew.contains(f);
                }
                if (!known) {
                    f.m_146870_();
                }
            }
        }
        if (SHIPS.size() >= MOST || players.isEmpty()) {
            return;
        }
        // one new ship by a player who has none near
        Player who = players.get(level.m_213780_().m_188503_(players.size()));
        for (Npc n : SHIPS) {
            if (n.ship.m_20280_(who) < NEAR * NEAR) {
                return;
            }
        }
        double angle = level.m_213780_().m_188500_() * Math.PI * 2.0;
        double away = LEAST + (MOST_AWAY - LEAST) * level.m_213780_().m_188500_();
        double x = who.m_20185_() + Math.cos(angle) * away;
        double z = who.m_20189_() + Math.sin(angle) * away;
        if (!open(level, x, z)) {
            return;
        }
        for (ShipEntity other : level.m_45976_(ShipEntity.class, new AABB(x - APART, level.m_141937_(), z - APART, x + APART, level.m_151558_(),
            z + APART))) {
            if (other != null) {
                return;
            }
        }
        spawn(level, level.m_213780_().m_188499_() ? Faction.PIRATE : Faction.MARINE, x, z, now);
    }

    /** Deep open sea under and round (x, z): water at the sea's level and {@link #DEEP} under it, air over it, the chunks loaded. */
    static boolean open(ServerLevel level, double x, double z) {
        int sea = level.m_5736_();
        for (int dx = -16; dx <= 16; dx += 8) {
            for (int dz = -8; dz <= 8; dz += 8) {
                BlockPos top = BlockPos.m_274561_(x + dx, sea - 1, z + dz);
                if (!level.m_46805_(top)) {
                    return false;
                }
                BlockState surface = level.m_8055_(top);
                BlockState deep = level.m_8055_(BlockPos.m_274561_(x + dx, sea - 1 - DEEP, z + dz));
                BlockState over = level.m_8055_(BlockPos.m_274561_(x + dx, sea + 1, z + dz));
                if (surface.m_60819_().m_76178_() || deep.m_60819_().m_76178_() || !over.m_60795_()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** A ship of {@code side} at (x, z) on the sea, her heading at random, her crew aboard. */
    static ShipEntity spawn(ServerLevel level, Faction side, double x, double z, long now) {
        ShipPlans.Plan plan = side == Faction.PIRATE ? ShipPlans.pirate() : ShipPlans.marine();
        BlockState[] states = new BlockState[plan.palette().length];
        states[0] = Blocks.f_50016_.m_49966_();
        for (int i = 1; i < states.length; i++) {
            String[] id = plan.palette()[i].split(":", 2);
            Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id[0], id[1]));
            states[i] = block == null ? Blocks.f_50016_.m_49966_() : block.m_49966_();
        }
        ShipGrid grid = ShipAssembly.grid(level, plan.sx(), plan.sy(), plan.sz(), plan.cells().clone(), states);
        ShipEntity ship = PieceEntities.SHIP.get().m_20615_(level);
        if (ship == null) {
            return null;
        }
        double y = level.m_5736_();
        ship.m_6034_(x, y, z);
        ship.build(grid, states, 1.0F, 0.0F, plan.helm(), x, y, z);
        ship.physics.yaw = level.m_213780_().m_188500_() * Math.PI * 2.0;
        ship.snapshot();
        ship.getPersistentData().m_128405_(SHIP_TAG, side.ordinal());
        level.m_7967_(ship);
        Npc npc = new Npc(ship, side, now);
        SHIPS.add(npc);
        crew(level, npc, plan);
        return ship;
    }

    /** 2 to 8 of her side's fighters on her deck: a captain of the top tier, now and then an officer, the rest grunts. */
    static void crew(ServerLevel level, Npc npc, ShipPlans.Plan plan) {
        int count = 2 + level.m_213780_().m_188503_(7);
        FightingStyle[] styles = SeaRules.styles(npc.side);
        int mid = plan.sz() / 2;
        for (int i = 0; i < count; i++) {
            int tier = i == 0 ? 2 : i == 1 && level.m_213780_().m_188500_() < 0.5 ? 1 : 0;
            SeaFighter fighter = (npc.side == Faction.MARINE ? PieceEntities.MARINE : PieceEntities.PIRATE).get().m_20615_(level);
            if (fighter == null) {
                continue;
            }
            // on her deck, spread along her waist (between the quarterdeck and the forecastle), off her masts
            double lx = 6.5 + (i * 2.3) % 14.0;
            double lz = mid + 0.5 + ((i % 3) - 1) * 2.0;
            double ly = ShipPlans.DECK + 1;
            double[] w = new double[3];
            npc.ship.physics.toWorld(lx, ly, lz, w);
            fighter.m_7678_(w[0], w[1], w[2], (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
            fighter.setup(SeaRules.look(tier, level.m_213780_().m_188503_(16)), styles[level.m_213780_().m_188503_(styles.length)]);
            fighter.getPersistentData().m_128359_(CREW_TAG, npc.ship.m_20148_().toString());
            level.m_7967_(fighter);
            ShipRider r = new ShipRider(lx, ly, lz);
            r.width = fighter.m_20205_();
            r.height = fighter.m_20206_();
            r.onGround = true;
            npc.ship.riders.put(fighter.m_19879_(), r);
            fighter.m_7998_(npc.ship, true);
            npc.crew.add(fighter);
        }
    }
}
