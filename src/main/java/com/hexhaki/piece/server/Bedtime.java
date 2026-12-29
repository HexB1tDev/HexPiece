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

import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's spouse waits up for them. When their bedtime comes (family/ShipLife.night) they go to the bed for two that is near, on land
 * (here) or aboard (fleet/DeckHome), sit down on their half of it with the legs out before them, and stay awake there until the player
 * comes: a word and a pat on the empty half when the player is near, and the bed's own scene (server/CosyServer) as soon as the player uses
 * the spouse or the bed. Up again after it with the night still on, they go on waiting. Nobody waits for one who is asleep or not there.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Bedtime {
    /** How far off their bed may be (blocks; up and down), and how long the way there may take (ticks). */
    static final int REACH = 24;
    static final int REACH_UP = 6;
    static final int WAY = 700;
    /** So near the bed they get onto it (blocks), and so near where the way there ended short of it. */
    static final double INTO = 1.1;
    static final double SHORT = 2.4;
    /** Until they look for a bed again, having found none or no way to it (ticks). */
    static final int AGAIN = 400;
    static final int SOON = 200;
    /** One told to follow goes to bed only with the player this near it (blocks), and is up again when they leave it further behind than this. */
    static final double BY = 20.0;
    static final double LEFT = 32.0;
    /** How near the player is greeted (blocks), and how long until they are again (ticks). */
    static final double NEAR = 7.0;
    static final int WORD = 1500;
    /** ... and until they ask again for the anchor to be dropped (ticks). */
    static final int UNDER_WAY = 2400;
    /** How far they turn the head after the player (degrees). */
    static final double TURN = 58.0;

    /** One waiting on land: the player's half, their own, and since when. */
    private record Bed(BlockPos at, BlockPos by, CosyBed frame, long began) {
    }

    private static final Map<UUID, Bed> BEDS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> LATER = WorldMemory.times(new HashMap<>());
    /** When one last sat in bed (game ticks), and last had a word for the player from there. */
    private static final Map<UUID, Long> SAT = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> SPOKE = WorldMemory.times(new HashMap<>());

    private Bedtime() {
    }

    // -------------------------------------------------------------------------------------------------------- who waits, for whom

    /** The player whom {@code mob} waits up for now: their spouse, in this level, awake and about; null for none. */
    public static ServerPlayer waitsFor(Mob mob, ServerLevel level) {
        String partner = FamilyServer.partnerOf(mob);
        if (partner.isEmpty() || !(level.m_46003_(UUID.fromString(partner)) instanceof ServerPlayer player) || !player.m_6084_()
            || player.m_5833_() || player.m_5803_() || FamilyServer.stage(player, mob) != FamilyServer.MARRIED) {
            return null;
        }
        return player;
    }

    /** Whether {@code npc} sits up in bed now. */
    public static boolean sits(LivingEntity npc) {
        Long at = SAT.isEmpty() ? null : SAT.get(npc.m_20148_());
        return at != null && Math.abs(npc.m_9236_().m_46467_() - at) <= 3;
    }

    /** The two blocks' beds {@code npc} waits in on land ({the player's, theirs}), or null. */
    static BlockPos[] waitsIn(LivingEntity npc) {
        Bed bed = BEDS.get(npc.m_20148_());
        return bed == null ? null : new BlockPos[] {bed.at(), bed.by()};
    }

    /**
     * Aboard {@code npc}'s own player's ship at night with her anchor up nobody goes to bed (fleet/Beds.moored): they say so, near the player,
     * once in a while.
     */
    public static void underWay(Mob npc, ServerLevel level, long now) {
        if (!PathPace.beat(now, npc, 40) || now - SPOKE.getOrDefault(npc.m_20148_(), Long.MIN_VALUE / 2) <= UNDER_WAY || ShipFamily.talking(npc, now)) {
            return;
        }
        ServerPlayer player = waitsFor(npc, level);
        if (player != null && player.m_20280_(npc) < NEAR * NEAR * 4.0) {
            SPOKE.put(npc.m_20148_(), now);
            Bubbles.say(npc, CosyServer.line(npc, player, "sailing"));
        }
    }

    /** First in each tick of their brain: one whom nothing keeps sitting there any more is up again. */
    public static <T extends Mob & Acts> void watch(T mob, long now) {
        Gesture shown = mob.gesture();
        if (!shown.abed() || sits(mob)) {
            return;
        }
        if (shown != Gesture.BED_OUT && mob.f_20916_ <= 0 && !mob.m_5803_()) {
            BEDS.remove(mob.m_20148_());
            mob.act(Gesture.BED_OUT, now);
        } else if (shown.over((now - mob.gestureStart()) & 0x3FFFFFFF) || shown != Gesture.BED_OUT) {
            mob.act(Gesture.NONE, now);
        }
    }

    /** Whether {@code mob} may go to bed by themselves on land. */
    private static boolean free(Mob mob) {
        if (mob.m_20159_() || mob.m_5803_() || mob.m_20069_() || mob.f_20916_ > 0 || Decks.aboard(mob) != null || CosyServer.lies(mob)
            || RomanceActs.holds(mob) || RomanceActs.comesTo(mob) != null || Hearts.out(mob)) {
            return false;
        }
        return mob instanceof Civilian civilian ? !civilian.running() : mob instanceof SeaFighter fighter && !fighter.busy();
    }

    /** Whether {@code mob} keeps by its player, and they are further than {@code far} from the bed at {@code at}. */
    private static boolean away(Mob mob, ServerPlayer player, BlockPos at, double far) {
        return ShipFamily.heels(mob) && ChildBeds.off(player, at) > far;
    }

    // -------------------------------------------------------------------------------------------------------- on land

    /** Each tick with nothing more pressing: true while they are on the way to the bed or sit in it. */
    public static <T extends Mob & Acts> boolean tick(T mob, ServerLevel level, long now) {
        Bed bed = BEDS.get(mob.m_20148_());
        if (bed == null) {
            if (PathPace.beat(now, mob, 40)) {
                seek(mob, level, now);
            }
            return false;
        }
        ServerPlayer player = waitsFor(mob, level);
        boolean sitting = sits(mob);
        if (player == null || !ShipLife.night(level.m_46468_(), mob.m_20148_().hashCode(), false) || !free(mob) || !stands(level, bed)
            || away(mob, player, bed.by(), LEFT)) {
            leave(mob, now, SOON);
            return false;
        }
        if (!sitting && ShipFamily.talking(mob, now)) {
            return false; // on the way there: whoever talks to them first
        }
        if (!sitting) {
            double dx = bed.by().m_123341_() + 0.5 - mob.m_20185_();
            double dz = bed.by().m_123343_() + 0.5 - mob.m_20189_();
            double off = Math.sqrt(dx * dx + dz * dz);
            boolean flat = Math.abs(bed.by().m_123342_() + 0.5 - mob.m_20186_()) < 1.6;
            boolean ended = mob.m_21573_().m_26571_();
            if (!flat || off > INTO && !(ended && off < SHORT)) {
                if (now - bed.began() > WAY) {
                    leave(mob, now, AGAIN);
                    return false;
                }
                if (ended || now % 20 == 0) {
                    mob.m_21573_().m_26519_(bed.by().m_123341_() + 0.5, bed.by().m_123342_(), bed.by().m_123343_() + 0.5, 0.8);
                }
                return true;
            }
        }
        double[] at = new double[3];
        double[] foot = new double[3];
        bed.frame().place(bed.frame().pillow(), 0.0, CosyBed.SEAT, at);
        bed.frame().place(bed.frame().pillow(), 0.0, CosyBed.SEAT - 1.0, foot);
        sit(mob, player, at, foot, now);
        return true;
    }

    /** Whether both halves are there still, with nobody else in them. */
    private static boolean stands(ServerLevel level, Bed bed) {
        return CosyServer.head(level, bed.at()) != null && CosyServer.head(level, bed.by()) != null;
    }

    private static void leave(Mob mob, long now, int until) {
        BEDS.remove(mob.m_20148_());
        LATER.put(mob.m_20148_(), now + until);
    }

    private static <T extends Mob & Acts> void seek(T mob, ServerLevel level, long now) {
        if (FamilyServer.partnerOf(mob).isEmpty() || !ShipLife.night(level.m_46468_(), mob.m_20148_().hashCode(), false)
            || now < LATER.getOrDefault(mob.m_20148_(), 0L) || !free(mob) || waitsFor(mob, level) == null) {
            return;
        }
        CosyServer.Two two = CosyServer.two(level, mob.m_20183_(), REACH, REACH_UP);
        if (two == null || taken(mob, two) || away(mob, waitsFor(mob, level), two.by(), BY)) {
            LATER.put(mob.m_20148_(), now + AGAIN);
            return;
        }
        BEDS.put(mob.m_20148_(), new Bed(two.at(), two.by(), two.frame(), now));
    }

    /** Whether somebody else's spouse waits there. */
    private static boolean taken(Mob mob, CosyServer.Two two) {
        for (Map.Entry<UUID, Bed> other : BEDS.entrySet()) {
            if (!other.getKey().equals(mob.m_20148_()) && (other.getValue().at().equals(two.at()) || other.getValue().by().equals(two.by())
                || other.getValue().at().equals(two.by()) || other.getValue().by().equals(two.at()))) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------------------------------------- in it

    /**
     * Sitting on the mattress this tick at {@code at}, the legs towards {@code foot} (both in the world), whatever carries the bed; the head
     * after the player when they are near, with a word and a pat on the place beside.
     */
    public static <T extends Mob & Acts> void sit(T mob, ServerPlayer player, double[] at, double[] foot, long now) {
        boolean fresh = !sits(mob);
        SAT.put(mob.m_20148_(), now);
        mob.m_21573_().m_26573_();
        mob.m_6034_(at[0], at[1], at[2]);
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        Gesture shown = mob.gesture();
        if (fresh || !shown.abed() || shown == Gesture.BED_OUT) {
            mob.act(Gesture.BED_IN, now);
        } else if (shown.over((now - mob.gestureStart()) & 0x3FFFFFFF)) {
            mob.act(Gesture.WAIT_UP, now);
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-(foot[0] - at[0]), foot[2] - at[2]));
        double off = 0.0;
        double eye = mob.m_20188_() - 0.5;
        double near = player == null ? Double.MAX_VALUE : player.m_20280_(mob);
        if (near < NEAR * NEAR * 4.0) {
            double to = Math.toDegrees(Math.atan2(-(player.m_20185_() - at[0]), player.m_20189_() - at[2]));
            off = ((to - yaw) % 360.0 + 540.0) % 360.0 - 180.0;
            off = Math.max(-TURN, Math.min(TURN, off));
            eye += Math.max(-3.0, Math.min(3.0, (player.m_20188_() - eye) * 8.0 / Math.max(1.5, Math.sqrt(near))));
        }
        double a = Math.toRadians(yaw + off);
        mob.m_146922_(yaw);
        mob.f_20883_ = yaw;
        mob.m_21563_().m_24946_(at[0] - Math.sin(a) * 8.0, eye, at[2] + Math.cos(a) * 8.0);
        if (near < NEAR * NEAR && shown == Gesture.WAIT_UP && !ShipFamily.talking(mob, now)
            && now - SPOKE.getOrDefault(mob.m_20148_(), Long.MIN_VALUE / 2) > WORD) {
            SPOKE.put(mob.m_20148_(), now);
            mob.act(Gesture.PAT, now);
            Bubbles.say(mob, CosyServer.line(mob, player, "waitup"));
        }
    }

    /** Up from a ship's bed (fleet/DeckHome): the pose lets go by itself ({@link #watch}). */
    public static void risen(LivingEntity npc) {
        SAT.remove(npc.m_20148_());
    }

    /** Off the bed at once (the scene in it begins, or something else has them). */
    static void ends(LivingEntity npc) {
        SAT.remove(npc.m_20148_());
        BEDS.remove(npc.m_20148_());
    }

    /** The evening in bed over: nobody is greeted right after getting up from it. */
    static void after(LivingEntity npc, long now) {
        SPOKE.put(npc.m_20148_(), now);
    }

    // -------------------------------------------------------------------------------------------------------- the player comes

    /** {@code player} uses {@code npc}: if they sit up in bed for them, the two of them lie down (a sneaking one picks them up: {@link CarryServer}). */
    static boolean answers(ServerPlayer player, LivingEntity npc) {
        if (player.m_6144_() || !(npc instanceof Mob mob) || !sits(npc) || !(npc.m_9236_() instanceof ServerLevel level) || waitsFor(mob, level) != player) {
            return false;
        }
        joins(player, npc);
        return true;
    }

    private static void joins(ServerPlayer player, LivingEntity npc) {
        String word = CosyServer.start(player, npc);
        if (word != null) {
            Bubbles.say(npc, CosyServer.line(npc, player, word));
        }
    }

    /** {@code player} uses bed {@code bed} of {@code ship}: true if their spouse waits up in it, or in the other half of it. */
    public static boolean aboard(ServerPlayer player, FleetShip ship, int bed) {
        if (CarryServer.toBed(player, ship, bed)) {
            return true; // carried there
        }
        Mob waits = null;
        for (Entity e : ship.aboard) {
            if (e instanceof Mob mob && sits(mob) && FleetServer.waitsIn(ship, mob, bed) && waitsFor(mob, (ServerLevel) player.m_9236_()) == player) {
                waits = mob;
            }
        }
        if (waits == null) {
            return false;
        }
        joins(player, waits);
        return true;
    }

    /** A bed of blocks used: the same on land. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void uses(PlayerInteractEvent.RightClickBlock event) {
        if (BEDS.isEmpty() || !(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND || player.m_6144_()
            || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.m_8055_(pos);
        if (!(state.m_60734_() instanceof BedBlock)) {
            return;
        }
        net.minecraft.core.Direction way = state.m_61143_(net.minecraft.world.level.block.HorizontalDirectionalBlock.f_54117_);
        BlockPos head = state.m_61143_(BedBlock.f_49440_) == BedPart.HEAD ? pos : pos.m_7918_(way.m_122429_(), 0, way.m_122431_());
        Mob waits = null;
        for (Map.Entry<UUID, Bed> bed : BEDS.entrySet()) {
            if ((bed.getValue().at().equals(head) || bed.getValue().by().equals(head)) && level.m_8791_(bed.getKey()) instanceof Mob mob
                && waitsFor(mob, level) == player && mob.m_20280_(player) < 144.0) {
                waits = mob;
            }
        }
        if (waits != null) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            joins(player, waits);
        }
    }
}
