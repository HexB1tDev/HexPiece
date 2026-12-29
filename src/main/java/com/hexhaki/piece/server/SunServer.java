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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.Swim;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * People who catch some sun (npc/Swim has the rules): on a clear day one of the townsfolk, or a player's partner ashore, walks to a beach by
 * the open sea, puts a towel down, changes and lies there a while, on their back or sitting up, then dresses and goes home. Aboard a ship
 * fleet/DeckHome does the same with a spot by her rail ({@link #lie}), and most clear days those who live aboard go about in swimwear from the
 * morning on ({@link #aboard}). A word with them, a kiss, a fight or the rain gets them up.
 */
public final class SunServer {
    /** One's while in the sun: where, since when they are on the way, and until when they lie there (-1: on the way still). */
    static final class Bath {
        final BlockPos at;
        /** The way the feet point as they lie there: to the sea (degrees). */
        final float yaw;
        final long began;
        long until = -1;

        Bath(BlockPos at, float yaw, long began) {
            this.at = at;
            this.yaw = yaw;
            this.began = began;
        }
    }

    static final Map<Integer, Bath> BATHS = WorldMemory.of(new HashMap<>());
    /** When one who found no beach looks again (game ticks), by id. */
    static final Map<Integer, Long> AGAIN = WorldMemory.times(new HashMap<>());
    /** When one last lay in the sun (game ticks), by id: whoever has stopped gets up and dresses ({@link #watch}). */
    static final Map<Integer, Long> LAIN = WorldMemory.times(new HashMap<>());
    /** When one was last aboard in swimwear weather (game ticks), by id: they stay in it ({@link #aboard}). */
    static final Map<Integer, Long> DECKS = WorldMemory.times(new HashMap<>());
    /** How long after stepping ashore, or a cloud, one is still in it (ticks). */
    static final int DRIES = 200;
    /** How near their player is for a partner in the sun to call out to them (blocks). */
    static final double CALLS = 16.0;
    static final int LOOKS = 14;
    static final int WAY = 900;
    /** How long after getting up for a word or a kiss one is still in swimwear (ticks). */
    static final int STAYS = 400;
    /** A while in the sun is once a day: how long until one looks for a beach again after it, and after finding none. */
    static final int LATER = 12000;
    static final int SOON = 60;
    static final int LEFT = 1200;

    private SunServer() {
    }

    /** Whether {@code mob} may go off by themselves: in a town, or a player's partner who stays where they are. */
    static boolean free(Mob mob, long now) {
        if (mob.m_20159_() || mob.m_5803_() || mob.m_20069_() || Decks.aboard(mob) != null || RomanceActs.holds(mob) || Hearts.out(mob)) {
            return false;
        }
        boolean partner = FamilyServer.couple(mob).m_128441_("Partner");
        if (mob instanceof Civilian civilian) {
            return !civilian.running() && (civilian.home() != null || partner);
        }
        return partner && mob instanceof SeaFighter fighter && !fighter.busy() && !fighter.following();
    }

    /** Each tick aboard a player's ship, whatever they are at there: in swimwear on a clear day, in their clothes for a {@code battle}. */
    public static <T extends Mob & Bathes> void aboard(T mob, ServerLevel level, long now, boolean battle) {
        long time = level.m_46468_();
        if (battle || mob.m_5803_() || CarryServer.carried(mob) || !Swim.wears(mob.m_20148_().hashCode(), Math.floorDiv(time, 24000L), time, level.m_46471_())) {
            return;
        }
        DECKS.put(mob.m_19879_(), now);
        if (mob.swimwear() == 0 && PathPace.beat(now, mob, 20) && !ShipFamily.talking(mob, now) && !RomanceActs.holds(mob)) {
            mob.swimwear(Swim.outfit(FamilyServer.female(mob), mob.m_20148_().hashCode(), Math.floorDiv(time, 24000L)));
        }
    }

    /** First thing in each tick of their brain: one in swimwear, or lying in the sun, whom nothing keeps there any more, gets up and dresses. */
    public static <T extends Mob & Bathes> void watch(T mob, long now) {
        Gesture shown = mob.gesture();
        if (!shown.sun() && mob.swimwear() == 0) {
            return;
        }
        if (CarryServer.carried(mob)) {
            LAIN.put(mob.m_19879_(), now);
            DECKS.put(mob.m_19879_(), now); // nobody changes in somebody's arms: they stay in what they were picked up in
            return;
        }
        long lain = now - LAIN.getOrDefault(mob.m_19879_(), Long.MIN_VALUE / 2);
        if (shown.sun() && lain > 3) {
            if (mob.f_20916_ > 0) {
                mob.act(Gesture.NONE, now); // struck: no time to get up slowly
            } else if (shown != Gesture.RISE) {
                mob.act(Gesture.RISE, now);
            } else if (shown.over((now - mob.gestureStart()) & 0x3FFFFFFF)) {
                mob.act(Gesture.NONE, now);
            }
        }
        if (mob.swimwear() != 0 && lain > STAYS && now - DECKS.getOrDefault(mob.m_19879_(), Long.MIN_VALUE / 2) > DRIES && !ShipFamily.talking(mob, now) && !RomanceActs.holds(mob)) {
            mob.swimwear(0);
        }
    }

    /** Each tick with nothing else to do: true while the sun has them (they walk to the beach, or lie there). */
    public static <T extends Mob & Bathes> boolean tick(T mob, ServerLevel level, long now) {
        Bath bath = BATHS.get(mob.m_19879_());
        if (bath == null) {
            if (PathPace.beat(now, mob, 40)) {
                seek(mob, level, now);
            }
            return false;
        }
        long time = level.m_46468_();
        if (!Swim.sunny(time, level.m_46471_()) || (bath.until >= 0 ? now >= bath.until : now - bath.began > WAY) || !free(mob, now)
            || mob.f_20916_ > 0) {
            BATHS.remove(mob.m_19879_());
            dress(mob, now);
            return false;
        }
        double dx = bath.at.m_123341_() + 0.5 - mob.m_20185_();
        double dz = bath.at.m_123343_() + 0.5 - mob.m_20189_();
        if (dx * dx + dz * dz > (mob.gesture().sun() ? 4.0 : 0.5)) {
            if (now % 20 == 0 || mob.m_21573_().m_26571_()) {
                mob.m_21573_().m_26519_(bath.at.m_123341_() + 0.5, bath.at.m_123342_(), bath.at.m_123343_() + 0.5, 0.75);
            }
            return true;
        }
        mob.m_21573_().m_26573_();
        if (bath.until < 0) {
            bath.until = now + Swim.stay(mob.m_217043_().m_188500_());
        }
        lie(mob, level, now, bath.yaw);
        return true;
    }

    /** In the sun this tick, in swimwear, the feet towards {@code yaw}: down onto the towel, sitting up a while, lying back a while. */
    public static <T extends Mob & Bathes> void lie(T mob, ServerLevel level, long now, float yaw) {
        LAIN.put(mob.m_19879_(), now);
        if (mob.swimwear() == 0) {
            mob.swimwear(Swim.outfit(FamilyServer.female(mob), mob.m_20148_().hashCode(), Math.floorDiv(level.m_46468_(), 24000L)));
        }
        Gesture shown = mob.gesture();
        if (!shown.sun()) {
            mob.act(Gesture.SETTLE, now);
        } else if (shown.over((now - mob.gestureStart()) & 0x3FFFFFFF)) {
            mob.act(shown == Gesture.LOUNGE ? Gesture.SUN : shown == Gesture.RISE ? Gesture.SETTLE : Gesture.LOUNGE, now);
            if (shown == Gesture.SETTLE) {
                ask(mob, level);
            }
        }
        // the feet stay where they point: nothing passing by turns the head, and the body after it
        double a = Math.toRadians(yaw);
        mob.m_146922_(yaw);
        mob.m_146926_(0.0F);
        mob.f_20883_ = yaw;
        mob.m_5616_(yaw);
        mob.m_21563_().m_24946_(mob.m_20185_() - Math.sin(a) * 8.0, mob.m_20188_(), mob.m_20189_() + Math.cos(a) * 8.0);
    }

    /** Just lain down, a player's partner has a word for them if they are near. */
    private static void ask(Mob mob, ServerLevel level) {
        String partner = FamilyServer.partnerOf(mob);
        if (!partner.isEmpty() && level.m_46003_(java.util.UUID.fromString(partner)) instanceof ServerPlayer player && player.m_20280_(mob) < CALLS * CALLS) {
            Hearts.say(mob, player, "sun", 0);
        }
    }

    /** No more sun for {@code mob}: up from the towel; the rest is {@link #watch}'s. */
    public static <T extends Mob & Bathes> void dress(T mob, long now) {
        if (mob.gesture().sun() && mob.gesture() != Gesture.RISE) {
            LAIN.put(mob.m_19879_(), now - STAYS + Gesture.RISE.ticks);
            mob.act(Gesture.RISE, now);
        }
    }

    private static <T extends Mob & Bathes> void seek(T mob, ServerLevel level, long now) {
        long time = level.m_46468_();
        if (!Swim.sunny(time, level.m_46471_()) || !Swim.wants(mob.m_20148_().hashCode(), Math.floorDiv(time, 24000L), time)
            || now < AGAIN.getOrDefault(mob.m_19879_(), 0L) || !free(mob, now)) {
            return;
        }
        BATHS.values().removeIf(old -> now - old.began > WAY + Swim.MOST + LEFT); // whoever was there has gone from the world
        for (int i = 0; i < LOOKS; i++) {
            double angle = mob.m_217043_().m_188500_() * Math.PI * 2.0;
            double off = 3.0 + mob.m_217043_().m_188500_() * (Swim.REACH - 3.0);
            Bath bath = beach(level, (int) Math.floor(mob.m_20185_() + Math.cos(angle) * off),
                (int) Math.floor(mob.m_20189_() + Math.sin(angle) * off), now);
            if (bath != null && Math.abs(bath.at.m_123342_() - mob.m_20186_()) < 12.0 && !taken(bath.at)) {
                BATHS.put(mob.m_19879_(), bath);
                AGAIN.put(mob.m_19879_(), now + LATER);
                return;
            }
        }
        AGAIN.put(mob.m_19879_(), now + SOON);
    }

    /** Whether somebody's towel is there already. */
    private static boolean taken(BlockPos at) {
        for (Bath bath : BATHS.values()) {
            if (Math.abs(bath.at.m_123341_() - at.m_123341_()) < 3 && Math.abs(bath.at.m_123343_() - at.m_123343_()) < 3) {
                return true;
            }
        }
        return false;
    }

    /** The spot over (x, z) if it is a beach: level sand under the open sky, the water near and the open sea beyond it; else null. */
    static Bath beach(ServerLevel level, int x, int z, long now) {
        int sea = level.m_5736_();
        if (!Loaded.at(level, new BlockPos(x, sea, z))) {
            return null;
        }
        int y = Loaded.height(level, Heightmap.Types.WORLD_SURFACE, x, z);
        BlockPos feet = new BlockPos(x, y, z);
        if (y < sea || y > sea + 5 || !SunaTerrain.sand(level, new Vec3(x + 0.5, y, z + 0.5))) {
            return null;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Loaded.height(level, Heightmap.Types.WORLD_SURFACE, x + dx, z + dz) != y) {
                    return null; // no room to lie level
                }
            }
        }
        for (int way = 0; way < 8; way++) {
            double a = way * Math.PI / 4.0;
            boolean shore = false;
            for (int off = 2; off <= Swim.SHORE && !shore; off++) {
                shore = sea(level, x, z, a, off);
            }
            if (shore && sea(level, x, z, a, Swim.OPEN / 2) && sea(level, x, z, a, Swim.OPEN * 3 / 4) && sea(level, x, z, a, Swim.OPEN)) {
                return new Bath(feet, (float) Math.toDegrees(a) - 90.0F, now);
            }
        }
        return null;
    }

    private static boolean sea(ServerLevel level, int x, int z, double a, int off) {
        BlockPos at = new BlockPos(x + (int) Math.round(Math.cos(a) * off), level.m_5736_() - 1, z + (int) Math.round(Math.sin(a) * off));
        return Loaded.at(level, at) && level.m_6425_(at).m_205070_(FluidTags.f_13131_);
    }
}
