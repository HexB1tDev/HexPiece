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

import com.hexhaki.gore.Gore;
import com.hexhaki.gore.GoreBleed;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.sword.Katana;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * The wound every ball and every blade's cut leaves: the original's bleeding (gore/GoreBleed: 0.8 a second and stack, whatever armour is
 * worn), one stack for three seconds. Cut after cut keeps it open but takes nobody past {@link #MOST} of the five stacks: the deeper ones are
 * for the blades made for it (sword/BladeTrait.BLEED, the naginata) and the moves that bleed by themselves.
 */
public final class Wounds {
    /** How long one stays open (ticks), the stacks common cuts go up to, and what one takes in all at most. */
    public static final int LASTS = 60;
    public static final int MOST = 2;
    public static final float TAKES = 3 * 0.8F;

    private Wounds() {
    }

    /** How many stacks a common wound adds to a body with {@code open} of them already. */
    public static int adds(int open) {
        return open < MOST ? 1 : 0;
    }

    /** {@code by} has hurt {@code body} with a ball or an edge. */
    static void open(Entity by, LivingEntity body) {
        if (body.m_6084_()) {
            Gore.bleed(by, body, adds(GoreBleed.stacks(body)), LASTS);
        }
    }

    /** {@code by} has cut {@code body} with {@code blade} (null: a plain edge). */
    static void cut(Entity by, LivingEntity body, Katana blade) {
        if (cuts(blade)) {
            open(by, body);
        }
    }

    /** Whether {@code blade} has an edge that wounds: a mace is blunt, and Napoleon's wounds are the Soru Soru no Mi's own. */
    public static boolean cuts(Katana blade) {
        return blade == null || blade.category() != Katana.Category.MACE && blade != Katana.NAPOLEON;
    }

    /** The blade in the hands of a sailor or a warlord; null for anybody else. */
    static Katana held(Entity by) {
        return by instanceof SeaFighter sailor ? sailor.katana() : by instanceof Warlord lord ? lord.who().blade : null;
    }
}
