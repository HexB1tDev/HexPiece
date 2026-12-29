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
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.wild.WildAnimal;
import com.hexhaki.piece.wild.WildBrain;
import com.hexhaki.piece.wild.WildKind;
import com.hexhaki.piece.wild.WildRules;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The land's wild animals (wild/WildKind, wild/WildRules): now and then one comes about a player, alone, a little way off and out of
 * their sight, where the country is its own (data/hexhaki/tags/worldgen/biome/home/&lt;id&gt;): on natural dry ground, inland, away from
 * people, never in the water nor by the sea, and never where others of the wild already are.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WildServer {
    private static final int TRIES = 24;
    private static final Map<WildKind, TagKey<?>> HOME = new EnumMap<>(WildKind.class);
    private static final TagKey<?> OCEAN = biome("minecraft:is_ocean");
    private static final TagKey<?> BEACH = biome("minecraft:is_beach");
    private static final TagKey<?> RIVER = biome("minecraft:is_river");
    private static final TagKey<?> SWAMP = biome("forge:is_swamp");

    static {
        for (WildKind kind : WildKind.values()) {
            if (!kind.sea) {
                HOME.put(kind, biome("hexhaki:home/" + kind.id));
            }
        }
    }

    private WildServer() {
    }

    private static TagKey<?> biome(String id) {
        return TagKey.m_203882_(Registries.f_256952_, new ResourceLocation(id));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        if ((level.m_46467_() + player.m_19879_() * 97L) % WildRules.LAND_EVERY != 0L || !Activity.active(player)) {
            return;
        }
        if (level.m_213780_().m_188500_() < WildRules.LAND_CHANCE) {
            come(level, player);
        }
    }

    /** One of the wild about {@code player}, if the country there has a place for it; null if not. */
    static WildAnimal come(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.m_213780_();
        Vec3 look = player.m_20154_();
        for (int k = 0; k < TRIES; k++) {
            double a = random.m_188500_() * Math.PI * 2.0;
            double far = WildRules.LAND_CLOSE + (WildRules.LAND_FAR - WildRules.LAND_CLOSE) * random.m_188500_();
            if (far < WildRules.LAND_SEEN && Math.cos(a) * look.f_82479_ + Math.sin(a) * look.f_82481_ > 0.0) {
                continue; // before their eyes: only from farther off
            }
            int x = (int) Math.floor(player.m_20185_() + Math.cos(a) * far);
            int z = (int) Math.floor(player.m_20189_() + Math.sin(a) * far);
            if (!inland(level, x, z)) {
                continue;
            }
            int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            Holder<?> here = level.m_204166_(BlockPos.m_274561_(x, y, z));
            List<WildKind> kinds = new ArrayList<>();
            HOME.forEach((kind, home) -> {
                if (here.m_203656_(home)) {
                    kinds.add(kind);
                }
            });
            WildKind kind = WildRules.pick(kinds, random.m_188500_());
            Vec3 at = new Vec3(x + 0.5, y, z + 0.5);
            if (kind == null || !WildRules.comes(kind, random.m_188500_()) || WildBrain.crowded(level, kind, at) || people(level, at)) {
                continue;
            }
            WildAnimal animal = PieceEntities.WILD.get(kind).get().m_20615_(level);
            if (animal == null) {
                return null;
            }
            animal.m_7678_(at.f_82479_, at.f_82480_, at.f_82481_, (float) (random.m_188500_() * 360.0), 0.0F);
            if (level.m_45786_(animal) && level.m_7967_(animal)) {
                return animal;
            }
        }
        return null;
    }

    /** Whether the column (x, z) is natural dry ground, inland ({@link WildRules#inland}: the country round it looked at). */
    static boolean inland(ServerLevel level, int x, int z) {
        if (!WildBrain.dry(level, x, z)) {
            return false;
        }
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= level.m_5736_() || !level.m_8055_(BlockPos.m_274561_(x, y - 1, z)).m_204336_(TownGrowth.UNDER)) {
            return false;
        }
        Holder<?> here = level.m_204166_(BlockPos.m_274561_(x, y, z));
        boolean marsh = here.m_203656_(RIVER) || here.m_203656_(SWAMP);
        int known = 0;
        int wet = 0;
        boolean sea = here.m_203656_(OCEAN) || here.m_203656_(BEACH);
        for (double[] off : WildRules.round()) {
            int ox = (int) Math.floor(x + off[0]);
            int oz = (int) Math.floor(z + off[1]);
            BlockPos at = BlockPos.m_274561_(ox, level.m_5736_(), oz);
            if (sea || !Loaded.at(level, at)) {
                continue;
            }
            Holder<?> there = level.m_204166_(at);
            sea = there.m_203656_(OCEAN) || there.m_203656_(BEACH);
            known++;
            wet += WildBrain.dry(level, ox, oz) ? 0 : 1;
        }
        return WildRules.inland(known, wet, sea, marsh);
    }

    /** Whether any of the towns' people are near {@code at}. */
    private static boolean people(ServerLevel level, Vec3 at) {
        double r = WildRules.PEOPLE_CLEAR;
        return !level.m_6443_(Civilian.class, new AABB(at.f_82479_ - r, at.f_82480_ - r, at.f_82481_ - r, at.f_82479_ + r, at.f_82480_ + r,
            at.f_82481_ + r), c -> c.m_6084_()).isEmpty();
    }
}
