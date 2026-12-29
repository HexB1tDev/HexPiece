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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.world.IslandSide;
import com.hexhaki.piece.world.Islands;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: pirates and marines turn up in patrols around players in the overworld ({@link SeaRules}: how often, how many at most): two
 * or three grunts, sometimes led by an officer, now and then a captain's crew: Marines where the Marines hold the island, pirates where
 * pirates haunt it (world/IslandSide), and fewer of either on free land, the side a player under a flag stands against first.
 * Placed as HexGhoul places its ghouls: on solid ground at the surface, out of any fluid, with room to stand.
 *
 * <p>6.0.7: rarer (SeaRules.PATROL_CHANCE), only round a player at the game (server/Activity), and never seen arriving: a patrol stands
 * up on a spot no player sees (server/Arrivals, SeaRules.PATROL_NEAR to PATROL_FAR out) and marches through the player's ground from
 * there (npc/SeaFighter.march), as a patrol on its round would.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeaSpawner {
    private SeaSpawner() {
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_() * 37L) % SeaRules.PATROL_EVERY != 0) {
            return;
        }
        RandomSource random = level.m_213780_();
        long island = Islands.id(player.m_20185_(), player.m_20189_(), level.m_7328_());
        if (Realm.deed(level, island) != null) {
            return; // someone's own land: no Marine and no pirate sets foot on it
        }
        int held = IslandSide.of(island, level.m_7328_());
        if (random.m_188501_() > SeaRules.patrolChance(held) || !Activity.active(player)) {
            return;
        }
        AABB around = player.m_20191_().m_82400_(SeaRules.CROWD_RANGE);
        if (level.m_6443_(SeaFighter.class, around, fighter -> fighter.m_6084_()).size() >= SeaRules.CROWD) {
            return;
        }
        Faction side = SeaRules.patrolSide(held, ProfileServer.of(player).faction(), random.m_188500_());
        double[] spot = Arrivals.hidden(level, player, SeaRules.PATROL_NEAR, SeaRules.PATROL_FAR, random);
        if (spot == null) {
            return;
        }
        // through the player's ground: to a spot a little way past them, on the far side from where the patrol stands up
        double dx = player.m_20185_() - spot[0];
        double dz = player.m_20189_() - spot[1];
        double l = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
        double past = SeaRules.PATROL_PAST * random.m_188500_();
        double side2 = (random.m_188500_() - 0.5) * 2.0 * SeaRules.PATROL_WIDE;
        double tx = player.m_20185_() + dx / l * past - dz / l * side2;
        double tz = player.m_20189_() + dz / l * past + dx / l * side2;
        long until = now + SeaRules.PATROL_MARCH;
        for (SeaFighter made : stand(level, side, spot[0], spot[1], SeaRules.patrol(SeasServer.sea(level, spot[0], spot[1]),
            random.m_188500_(), random.m_188500_()), random)) {
            made.march(tx + (random.m_188500_() - 0.5) * 4.0, tz + (random.m_188500_() - 0.5) * 4.0, until);
        }
    }

    /** A patrol of {@code side} with these ranks around (x, z); how many stood up. */
    public static int patrol(ServerLevel level, Faction side, double x, double z, int[] ranks, RandomSource random) {
        return stand(level, side, x, z, ranks, random).size();
    }

    /** 6.0.7: a patrol of {@code side} with these ranks around (x, z), each on a spot no player sees; those who stood up. */
    static List<SeaFighter> stand(ServerLevel level, Faction side, double x, double z, int[] ranks, RandomSource random) {
        List<SeaFighter> placed = new ArrayList<>();
        FightingStyle[] styles = SeaRules.styles(side);
        for (int i = 0; i < ranks.length; i++) {
            double px = x + (random.m_188500_() - 0.5) * 5.0;
            double pz = z + (random.m_188500_() - 0.5) * 5.0;
            if (!Arrivals.unseen(level, px, pz, SeaRules.PATROL_NEAR)) {
                continue;
            }
            SeaFighter made = place(level, side, px, pz, SeaRules.look(ranks[i], random.m_188503_(16)), styles[random.m_188503_(styles.length)], false);
            if (made != null) {
                placed.add(made);
            }
        }
        return placed;
    }

    /** One fighter on the surface at (x, z): on solid ground, out of any fluid, with room to stand (null if not). */
    public static SeaFighter place(ServerLevel level, Faction side, double x, double z, int look, FightingStyle style, boolean stays) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        BlockState ground = level.m_8055_(BlockPos.m_274561_(bx + 0.5, y - 1, bz + 0.5));
        if (ground.m_60795_() || !ground.m_60819_().m_76178_()) {
            return null;
        }
        SeaFighter fighter = (side == Faction.MARINE ? PieceEntities.MARINE : PieceEntities.PIRATE).get().m_20615_(level);
        if (fighter == null) {
            return null;
        }
        fighter.m_7678_(bx + 0.5, y, bz + 0.5, (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
        if (!level.m_45786_(fighter)) {
            return null;
        }
        fighter.setup(look, style);
        if (stays) {
            fighter.getPersistentData().m_128379_("HexPieceStays", true);
        }
        level.m_7967_(fighter);
        return fighter;
    }

    static List<SeaFighter> near(ServerLevel level, AABB area) {
        return level.m_6443_(SeaFighter.class, area, fighter -> fighter.m_6084_());
    }
}
