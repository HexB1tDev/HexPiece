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
package com.hexhaki.piece.wild;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;

/**
 * 6.1.9: the wildlife's voices: an event per species and use, piece.wild.&lt;id&gt;.&lt;use&gt; (HexPiece's own sound effects,
 * sounds/piece/wild, tools/wild_sounds.py writes their events): its call now and then, its hurt and death, its attack and its
 * warning (the species that have them).
 */
public final class WildSounds {
    private WildSounds() {
    }

    public static final String AMBIENT = "ambient";
    public static final String HURT = "hurt";
    public static final String DEATH = "death";
    public static final String ATTACK = "attack";
    public static final String WARN = "warn";

    /** The uses {@code kind} has a sound for. */
    public static List<String> uses(WildKind kind) {
        List<String> out = new ArrayList<>(List.of(AMBIENT, HURT, DEATH));
        if (kind.fights()) {
            out.add(ATTACK);
        }
        if (kind.warn != null) {
            out.add(WARN);
        }
        return out;
    }

    public static String event(WildKind kind, String use) {
        return "piece.wild." + kind.id + "." + use;
    }

    /** Every event, for registering (PieceSounds). */
    public static List<String> events() {
        List<String> out = new ArrayList<>();
        for (WildKind kind : WildKind.values()) {
            for (String use : uses(kind)) {
                out.add(event(kind, use));
            }
        }
        return out;
    }

    public static SoundEvent get(WildKind kind, String use) {
        return com.hexhaki.piece.PieceSounds.event(event(kind, use));
    }

    /** {@code use}'s sound from {@code body}, heard by everyone near (a little varied in pitch). */
    public static void play(Mob body, WildKind kind, String use) {
        SoundEvent sound = get(kind, use);
        if (sound == null) {
            return;
        }
        float pitch = 0.92F + body.m_217043_().m_188501_() * 0.16F;
        body.m_9236_().m_6263_(null, body.m_20185_(), body.m_20186_() + body.m_20206_() * 0.5, body.m_20189_(), sound,
            kind.temper == WildKind.Temper.HOSTILE ? SoundSource.HOSTILE : SoundSource.NEUTRAL, use.equals(AMBIENT) ? 1.2F : 1.6F, pitch);
    }
}
