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
package com.hexhaki.piece.client.cosy;

import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.fleet.DecorCues.Cue;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The scenes' sounds (cosy/LoveSounds, duo/DuoCues) on this client, where they happen and on the very tick the scene is seen at; and a
 * little tune for the player alone, as what somebody says to them has a mood.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LoveFx {
    /** How far off a scene is heard (blocks). */
    static final double HEARD = 14.0;
    private static final List<Cue> TUNE = new ArrayList<>();
    private static int at;

    private LoveFx() {
    }

    /** One of the game's own sounds by its name, or one of the mod's ("piece...."); null: there is no such thing. */
    static SoundEvent sound(String name) {
        return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_(name.startsWith("piece.") ? "hexhaki" : "minecraft", name));
    }

    /** {@code cue} heard at a place in the world, if anybody is near enough to hear it; null cues are silence. */
    public static void play(ClientLevel level, double x, double y, double z, Cue cue) {
        Entity self = Minecraft.m_91087_().f_91074_;
        if (cue == null || level == null || self == null || self.m_20275_(x, y, z) > HEARD * HEARD) {
            return;
        }
        SoundEvent sound = sound(cue.sound());
        if (sound != null) {
            level.m_7785_(x, y, z, sound, SoundSource.NEUTRAL, cue.loud(), cue.pitch(), false);
        }
    }

    /** {@code cue} heard from {@code body}'s head, in its own voice where it is one. */
    public static void play(ClientLevel level, Entity body, Cue cue) {
        if (cue != null && body != null) {
            play(level, body.m_20185_(), body.m_20188_(), body.m_20189_(),
                LoveSounds.voiced(cue, body instanceof LivingEntity living && com.hexhaki.piece.server.FamilyServer.female(living)));
        }
    }

    /** {@code tune} for this player alone, in place of any still playing. */
    public static void tune(LoveSounds.Tune tune) {
        TUNE.clear();
        at = 0;
        if (tune != null) {
            TUNE.addAll(tune.cues());
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TUNE.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null || minecraft.f_91074_ == null) {
            TUNE.clear();
            return;
        }
        while (!TUNE.isEmpty() && TUNE.get(0).tick() <= at) {
            Cue cue = TUNE.remove(0);
            play(minecraft.f_91073_, minecraft.f_91074_.m_20185_(), minecraft.f_91074_.m_20188_(), minecraft.f_91074_.m_20189_(),
                new Cue(cue.tick(), cue.sound(), cue.loud() * 0.6F, cue.pitch()));
        }
        at++;
    }
}
