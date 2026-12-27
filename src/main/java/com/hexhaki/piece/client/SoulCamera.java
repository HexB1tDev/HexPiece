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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.style.SoulView;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;

/**
 * The Soru Soru no Mi is played in the third person: every one of its moves turns the view to the one from behind (client/sword/SwordCamera),
 * in the frame of whatever its homies do (style/SoulView), what is aimed at shown by the forms' reticle (client/FormAim); the player's own
 * eyes come back {@link SoulView#LINGER} ticks after the last move, if that is where the view was. Between moves the first person is the
 * player's to choose, to build and to mine in; whoever plays in the third person has the homies' frame all the time.
 */
public final class SoulCamera {
    /** When one's own last move was seen (the game's time). */
    private static long last = Long.MIN_VALUE / 4;

    private SoulCamera() {
    }

    /** One's own homies' state (SoruRules.pack), or 0 when they are not out. */
    private static int homies(LocalPlayer player) {
        int id = player.m_19879_();
        CompoundTag state = FruitClient.fruit(id) == Fruit.SORU ? FruitClient.state(id) : null;
        int packed = state == null ? 0 : state.m_128451_("soruHomies");
        return SoruRules.shown(packed) ? packed : 0;
    }

    /** Whether the view is to be from behind now: in a move, or shortly after one. */
    public static boolean wanted(LocalPlayer player) {
        int packed = homies(player);
        if (packed == 0) {
            last = Long.MIN_VALUE / 4;
            return false;
        }
        int id = player.m_19879_();
        long now = FirstPersonLight.now();
        boolean lately = now >= last && now - last < SoulView.LINGER;
        if (SoulView.working(FirstPersonLight.current(id), now - FirstPersonLight.started(id), SoruRules.riding(packed))
            || lately && BodyLock.elsewhere()) {
            last = now; // (knocked down or in a scene the view is not this one's to change: the time after it begins once it is over)
            return true;
        }
        return lately;
    }

    /** The frame of one's own homies now, or null when they are not out (or a gun in the hand keeps its own view and sight). */
    public static SoulView.Frame frame(LocalPlayer player) {
        int packed = homies(player);
        if (packed == 0) {
            return null;
        }
        int id = player.m_19879_();
        String clip = FirstPersonLight.current(id);
        double ticks = FirstPersonLight.now() - FirstPersonLight.started(id);
        boolean riding = SoruRules.riding(packed);
        if (com.hexhaki.piece.client.gun.GunClient.gun(id) != null && !SoulView.working(clip, ticks, riding)) {
            return null;
        }
        return SoulView.of(clip, ticks, player.m_146909_(), riding);
    }
}
