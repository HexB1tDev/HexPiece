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
import com.hexhaki.piece.client.soru.IkokuFx;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.style.SoulView;
import com.hexhaki.piece.sword.NapoleonItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;

/**
 * The Soru Soru no Mi's view: its moves are played through the player's own eyes (soru/SoulArms) or, for whoever chose the third person, in the frame
 * of whatever the homies do (style/SoulView), what is aimed at shown by the forms' reticle (client/FormAim). Maser Cannon, and Napoleon for as long as he is a
 * sword in the hand ({@link #blade}), turn the view to the one from behind (client/sword/SwordCamera); the player's own eyes come back
 * {@link SoulView#LINGER} ticks after that, if that is where the view was.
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

    /** Whether Napoleon is a sword in the player's own hand now, or on his way into it or out of it: the X, his cuts, Ikoku Sovereignty. */
    public static boolean blade(LocalPlayer player) {
        net.minecraft.world.item.ItemStack held = player.m_21205_();
        return NapoleonItem.is(held) && NapoleonItem.form(held) != NapoleonRules.HAT || IkokuFx.ghost(player.m_19879_(), 0.0F) >= 0.0;
    }

    /** Whether the view is to be from behind now: with Napoleon a sword in the hand, in Maser Cannon, or shortly after it. */
    public static boolean wanted(LocalPlayer player) {
        if (blade(player)) {
            last = FirstPersonLight.now();
            return true;
        }
        int packed = homies(player);
        if (packed == 0) {
            last = Long.MIN_VALUE / 4;
            return false;
        }
        int id = player.m_19879_();
        long now = FirstPersonLight.now();
        boolean lately = now >= last && now - last < SoulView.LINGER;
        if (SoulView.behind(FirstPersonLight.current(id), now - FirstPersonLight.started(id))
            || lately && BodyLock.elsewhere()) {
            last = now; // (knocked down or in a scene the view is not this one's to change: the time after it begins once it is over)
            return true;
        }
        return lately;
    }

    /** The frame of one's own homies now, of Napoleon's blade without them, or null when none of them are out (or a gun in the hand keeps its own view and sight). */
    public static SoulView.Frame frame(LocalPlayer player) {
        int packed = homies(player);
        if (packed == 0) {
            return blade(player) ? SoulView.BLADE : null;
        }
        int id = player.m_19879_();
        String clip = FirstPersonLight.current(id);
        double ticks = FirstPersonLight.now() - FirstPersonLight.started(id);
        boolean riding = SoruRules.riding(packed);
        if (com.hexhaki.piece.client.gun.GunClient.gun(id) != null && !riding && !SoulView.framed(clip, ticks)) {
            return null;
        }
        return SoulView.of(clip, ticks, player.m_146909_(), riding);
    }
}
