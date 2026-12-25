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

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.fleet.DecorCues.Cue;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The little tunes a loving moment ends in (cosy/LoveSounds.Tune), a note at a time for everybody near: a wish, a wish granted, a heart
 * filled. One at a time from any one heart, the newest.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LoveTunes {
    private record Playing(LivingEntity from, List<Cue> cues, long since, int next) {
    }

    private static final Map<UUID, Playing> PLAYING = WorldMemory.of(new HashMap<>());

    private LoveTunes() {
    }

    /** {@code tune} from {@code npc}, in place of any of theirs still playing. */
    public static void play(LivingEntity npc, LoveSounds.Tune tune) {
        if (npc != null) {
            PLAYING.put(npc.m_20148_(), new Playing(npc, tune.cues(), npc.m_9236_().m_46467_(), 0));
        }
    }

    /** {@code name}, a sound of their own voice, a woman's or a man's. */
    static void voice(LivingEntity npc, String name, float loud, float pitch) {
        Cue cue = LoveSounds.voiced(new Cue(0, name, loud, pitch), FamilyServer.female(npc));
        PieceSounds.play(npc, cue.sound(), cue.loud(), cue.pitch());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PLAYING.isEmpty()) {
            return;
        }
        Map<UUID, Playing> on = new HashMap<>();
        for (Iterator<Map.Entry<UUID, Playing>> all = PLAYING.entrySet().iterator(); all.hasNext();) {
            Map.Entry<UUID, Playing> one = all.next();
            Playing p = one.getValue();
            all.remove();
            if (p.from().m_213877_()) {
                continue;
            }
            long age = p.from().m_9236_().m_46467_() - p.since();
            int next = p.next();
            while (next < p.cues().size() && p.cues().get(next).tick() <= age) {
                Cue cue = p.cues().get(next++);
                PieceSounds.tone(p.from(), cue.sound(), cue.loud(), cue.pitch());
            }
            if (next < p.cues().size()) {
                on.put(one.getKey(), new Playing(p.from(), p.cues(), p.since(), next));
            }
        }
        PLAYING.putAll(on);
    }
}
