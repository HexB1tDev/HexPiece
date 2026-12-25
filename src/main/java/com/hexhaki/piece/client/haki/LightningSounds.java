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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.haki.LightningGate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.6.0, 5.1.5 (the owner: "if a sound is playing, none other will play until this one finishes"): every sound about to start on this
 * client is asked of {@link LightningGate}; ONE Haki sound plays at a time. The one playing is held here and the sound engine is asked
 * whether it still plays (SoundManager.isActive): until it has finished, every Haki sound of its rank or below is not played, and a
 * greater one stops it and plays in its place. One place for every source: the server's (the release, the clash, Thunder Bagua), the
 * original's client zaps and the expansion's (HakiBolts' storms and landings, HakiDraw and the sparks' zaps).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LightningSounds {
    /** The Haki sound playing now (or that was last let through), and its rank. */
    private static SoundInstance playing;
    private static int playingRank = LightningGate.NONE;
    /** Sounds waiting for the one playing to finish (the clash's struggle after its opening), each while its own test holds. */
    private static final List<Waiting> WAITING = new ArrayList<>();

    private record Waiting(int rank, BooleanSupplier still, Runnable start) {
    }

    private LightningSounds() {
    }

    /** The rank of the Haki sound still playing on this client ({@link LightningGate#NONE}: none). */
    static int playing() {
        if (playing == null) {
            return LightningGate.NONE;
        }
        try {
            if (Minecraft.m_91087_().m_91106_().m_120403_(playing)) {
                return playingRank;
            }
        } catch (RuntimeException failure) {
            // asked again next time
        }
        playing = null;
        playingRank = LightningGate.NONE;
        return LightningGate.NONE;
    }

    /**
     * Starts a Haki sound of {@code rank} now if the gate lets it, else as soon as the one playing has finished, if {@code still} holds
     * then (the clash's struggle: after the wills' first collision, never over it).
     */
    static void whenFree(int rank, BooleanSupplier still, Runnable start) {
        if (LightningGate.decide(rank, playing()) != LightningGate.Verdict.SKIP) {
            start.run();
        } else {
            WAITING.add(new Waiting(rank, still, start));
        }
    }

    @SubscribeEvent
    public static void play(PlaySoundEvent event) {
        try {
            SoundInstance sound = event.getSound();
            ResourceLocation id = sound == null ? null : sound.m_7904_();
            int rank = id == null ? LightningGate.NONE : LightningGate.rank(id.m_135827_(), id.m_135815_());
            if (rank == LightningGate.NONE) {
                return;
            }
            switch (LightningGate.decide(rank, playing())) {
                case SKIP -> event.setSound(null);
                case REPLACE -> {
                    SoundManager sounds = Minecraft.m_91087_().m_91106_();
                    sounds.m_120399_(playing);
                    playing = sound;
                    playingRank = rank;
                }
                default -> {
                    playing = sound;
                    playingRank = rank;
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "LightningSounds.play");
            // a sound is played as it was
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || WAITING.isEmpty()) {
            return;
        }
        if (Minecraft.m_91087_().f_91073_ == null) {
            WAITING.clear();
            return;
        }
        for (int i = 0; i < WAITING.size(); i++) {
            Waiting w = WAITING.get(i);
            if (!w.still().getAsBoolean()) {
                WAITING.remove(i--);
            } else if (LightningGate.decide(w.rank(), playing()) != LightningGate.Verdict.SKIP) {
                WAITING.remove(i--);
                w.start().run();
            }
        }
    }
}
