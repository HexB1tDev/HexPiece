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

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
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
 * 4.1.9 (the owner: "new civilian mob (like humans in hexghoul)"): townsfolk turn up around players in the overworld by day (npc/
 * CivilianRules: how often, how many at most), one to three together, placed as the patrols are (SeaSpawner): on solid ground at the
 * surface, out of any fluid, with room to stand.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CivilianSpawner {
    private CivilianSpawner() {
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_() * 53L) % CivilianRules.EVERY != 0) {
            return;
        }
        long time = level.m_46468_() % 24000L;
        if (time > 12500L && time < 23500L) {
            return; // night: they are home
        }
        RandomSource random = level.m_213780_();
        if (random.m_188501_() > CivilianRules.CHANCE) {
            return;
        }
        AABB around = player.m_20191_().m_82400_(CivilianRules.CROWD_RANGE);
        if (level.m_6443_(Civilian.class, around, civilian -> civilian.m_6084_()).size() >= CivilianRules.CROWD) {
            return;
        }
        double angle = random.m_188500_() * Math.PI * 2;
        double distance = CivilianRules.NEAR + random.m_188500_() * (CivilianRules.FAR - CivilianRules.NEAR);
        double x = player.m_20185_() + Math.cos(angle) * distance;
        double z = player.m_20189_() + Math.sin(angle) * distance;
        int count = 1 + random.m_188503_(3);
        for (int i = 0; i < count; i++) {
            place(level, x + (random.m_188500_() - 0.5) * 6.0, z + (random.m_188500_() - 0.5) * 6.0,
                random.m_188503_(CivilianRules.LOOKS.length), false);
        }
    }

    /** One townsperson of {@code look} on the surface at (x, z) (null if there is no room); {@code stays}: it never goes. */
    public static Civilian place(ServerLevel level, double x, double z, int look, boolean stays) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        BlockState ground = level.m_8055_(BlockPos.m_274561_(bx + 0.5, y - 1, bz + 0.5));
        if (ground.m_60795_() || !ground.m_60819_().m_76178_()) {
            return null;
        }
        Civilian civilian = PieceEntities.CIVILIAN.get().m_20615_(level);
        if (civilian == null) {
            return null;
        }
        civilian.m_7678_(bx + 0.5, y, bz + 0.5, (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
        if (!level.m_45786_(civilian)) {
            return null;
        }
        civilian.setup(look);
        if (stays) {
            civilian.getPersistentData().m_128379_("HexPieceStays", true);
        }
        level.m_7967_(civilian);
        return civilian;
    }
}
