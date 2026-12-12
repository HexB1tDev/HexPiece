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
package com.hexhaki.piece.client;

import com.hexhaki.piece.FormPain;
import com.hexhaki.piece.PieceSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.6.7 (the owner, item 18: the full forms "don't really demonstrate pain"): a player hurt in a full form cries as the creature it is,
 * not as a person. Minecraft plays the hurt grunt the moment the body's hurt time is set (LivingEntity.handleDamageEvent: hurtTime =
 * hurtDuration, then playHurtSound); so a person's grunt heard while a Dragon, Phoenix or Itsumade player's hurt time is at its full
 * {@link FormPain#HURT} is that player's: it is not played, and their form's cry is, at them (FormPain's sounds: Minecraft's own).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FormPainSounds {
    private FormPainSounds() {
    }

    @SubscribeEvent
    public static void play(PlaySoundEvent event) {
        try {
            SoundInstance sound = event.getSound();
            ResourceLocation id = sound == null ? null : sound.m_7904_();
            if (id == null || !FormPain.humanHurt(id.m_135827_(), id.m_135815_())) {
                return;
            }
            ClientLevel level = Minecraft.m_91087_().f_91073_;
            if (level == null) {
                return;
            }
            for (Player player : level.m_6907_()) {
                if (player.f_20916_ != FormPain.HURT) {
                    continue;
                }
                String cry = cry(player.m_19879_());
                SoundEvent event2 = cry == null ? null : PieceSounds.event(cry);
                if (event2 != null) {
                    event.setSound(null);
                    level.m_7785_(player.m_20185_(), player.m_20186_() + 1.0, player.m_20189_(), event2, SoundSource.PLAYERS, 1.4F,
                        0.9F + player.m_217043_().m_188501_() * 0.2F, false);
                    return;
                }
            }
        } catch (RuntimeException failure) {
            // a sound is played as it was
        }
    }

    /** The cry of the form {@code id} is in now, or null (a person). */
    static String cry(int id) {
        if (com.hexhaki.piece.client.dragon.DragonClient.inForm(id)) {
            return FormPain.DRAGON;
        }
        if (com.hexhaki.piece.client.phoenix.PhoenixFx.inForm(id)) {
            return FormPain.PHOENIX;
        }
        if (com.hexhaki.piece.client.itsumade.ItsuFx.inForm(id)) {
            return FormPain.ITSUMADE;
        }
        if (com.hexhaki.piece.client.bakotsu.BakoFx.inForm(id)) {
            return FormPain.BAKOTSU;
        }
        if (com.hexhaki.piece.client.sandworm.WormFx.inForm(id)) {
            return FormPain.SANDWORM;
        }
        return null;
    }
}
