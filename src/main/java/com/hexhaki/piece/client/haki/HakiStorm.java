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

import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ReleaseRules;
import com.lowdragmc.photon.client.fx.FX;
import java.util.ArrayList;
import java.util.List;

/**
 * The lightning of a held Conqueror's Haki, and all that is left of the original's own compositions for it. What else a charge and a release
 * look like is haki/ReleaseArt's (client/haki/ReleaseFx): the original's blast, domes, pressure fronts, horizon cracks and puffs are taken
 * out of both ({@link HakiBolts#bare}), or they would play over it.
 *
 * <p>The patch calls {@link #release} as the original's {@code HakiVfx.conquerorRelease(charge, variant, seed)} hands back its
 * composition: at full charge the {@link ConquerorStorm} (a few huge bolts reaching far, not many) is painted into it
 * ({@link HakiBolts#pending}), so it is let go with it, from the same point, when the original plays it; {@link HakiBolts} lays it on the
 * terrain and lands its strikes. A partial release has the original's range lightning instead. All of it lands silently: a release is
 * heard as its one explosion (server/ConquerorSounds).
 */
public final class HakiStorm {
    static final long SALT = 0x5354_4F52L;
    /** From so full a charge on the storm is let out. */
    static final float FULL = 0.96F;

    private HakiStorm() {
    }

    /**
     * {@code conquerorRelease}'s range lightning (the patch sends both its calls here): a partial release's own, its second pass (the
     * same bolts again from another seed, 7 ticks later) left out; none for a full one, which has the storm.
     */
    public static void range(FX fx, float charge, int mastery, long seed, boolean release, int baseDelay) {
        if (baseDelay > 0 || charge >= FULL) {
            return;
        }
        com.hexhaki.client.vfx.HakiVfx.addConquerorRangeLightning(fx, charge, mastery, seed, release, baseDelay);
        HakiBolts.silence(fx);
    }

    /**
     * The charge's lightning ({@code HakiVfx.conquerorCharge}'s last call, its visual sent now and then while G is held), as the original
     * draws it since it stuns whom it touches, landing silently (the charge is heard as its own held sound, ConquerorChargeSound), and
     * nothing else of the original's charge: its puffs hid the stones that hang round the player.
     */
    public static void charge(FX fx, float charge, int mastery, long seed, boolean release, int baseDelay) {
        com.hexhaki.client.vfx.HakiVfx.addConquerorRangeLightning(fx, charge, mastery, seed, release, baseDelay);
        HakiBolts.silence(fx);
        HakiBolts.bare(fx);
    }

    /** An aftershock ({@code HakiVfx.aftershock}; no release sends one any more), silent. */
    public static FX aftershock(float power, long seed) {
        FX fx = com.hexhaki.client.vfx.HakiVfx.aftershock(power, seed);
        HakiBolts.silence(fx);
        return fx;
    }

    /** {@code conquerorRelease}'s composition, its charge (0..1), its variant (mastery x 4 + mode) and its seed. */
    public static void release(FX fx, float charge, int variant, long seed) {
        try {
            if (fx == null) {
                return;
            }
            HakiBolts.bare(fx);
            HakiBolts.silence(fx);
            if (charge < FULL) {
                return;
            }
            int mastery = Math.max(0, variant / 4);
            HakiBolts.Pending pending = HakiBolts.pending(fx);
            List<Bolt> storm = new ArrayList<>();
            for (ConquerorStorm.Strand strand : ConquerorStorm.release(mastery, seed, true)) { // (every full release is the supreme one)
                for (Bolt bolt : ConquerorStorm.bolts(strand)) {
                    storm.add(bolt.paced(ReleaseRules.PACE));
                }
            }
            pending.bolts.addAll(storm);
            pending.ground.addAll(storm);
            pending.wave = ConquerorStorm.reach(mastery);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HakiStorm.release");
            // the release's own effects go on without its lightning
        }
    }
}
