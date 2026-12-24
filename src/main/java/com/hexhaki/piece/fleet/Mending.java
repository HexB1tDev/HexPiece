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
package com.hexhaki.piece.fleet;

import java.util.List;

/**
 * 5.4.1 (the sea exploration plan, item 6: a way to repair a ship): how a ship's hull is mended, pure.
 * <ul>
 *   <li><b>By hand</b> (server/FleetServer.repair): sneaking aboard her with planks in hand and using them, a plank mends
 *       {@link #PER_PLANK} every {@link #HAND_TICKS} ticks, each carpenter at their own pace.</li>
 *   <li><b>Under fire</b> (a blow or a ball on her in the last {@link #UNDER_FIRE} ticks): patching holes as the balls come in is slow
 *       work, {@link #PER_PLANK_UNDER_FIRE} a plank and one plank every {@link #FIRE_TICKS} ticks for her whole crew, so a ship in a
 *       fight cannot be kept afloat on planks alone (a broadside takes more than her carpenters put back).</li>
 *   <li><b>At once</b> (the shipwright's hammer, the Hull tab: server/ShipyardServer): her whole hull mended for the planks it takes by
 *       hand ({@link #cost}), never under fire, never while she sinks, never one of the sea's own ships.</li>
 * </ul>
 */
public final class Mending {
    /** What one plank mends (two make good more than a cannonball's 40: the Breakwater's 2,000 take 80 planks). */
    public static final float PER_PLANK = 25.0F;
    /** A carpenter's pace by hand (ticks a plank). */
    public static final int HAND_TICKS = 5;
    /** How long after a blow or a ball she is under fire (ticks: 10 seconds). */
    public static final int UNDER_FIRE = 200;
    /** Under fire: what a plank mends, and her whole crew's pace (ticks a plank). */
    public static final float PER_PLANK_UNDER_FIRE = 7.0F;
    public static final int FIRE_TICKS = 20;
    /** The material the hammer's mending is paid in. */
    public static final String PLANKS = Shipwright.PLANKS;

    private Mending() {
    }

    /** Whether a ship last struck at {@code hitAt} (game ticks; Long.MIN_VALUE: never) is under fire at {@code now}. */
    public static boolean underFire(long hitAt, long now) {
        return hitAt != Long.MIN_VALUE && now >= hitAt && now - hitAt < UNDER_FIRE;
    }

    /** What one plank mends now. */
    public static float perPlank(boolean underFire) {
        return underFire ? PER_PLANK_UNDER_FIRE : PER_PLANK;
    }

    /**
     * Whether a plank may go in now: by hand at the carpenter's own pace since their last ({@code mine}), under fire at her crew's pace
     * since her last ({@code hers}); Long.MIN_VALUE: none yet (a clock gone back lets it).
     */
    public static boolean ready(long mine, long hers, long now, boolean underFire) {
        return ready(mine, hers, now, underFire, 1.0);
    }

    /**
     * The same for a hand {@code speed} times as quick (the Progression rules: Expertise's ship repair speed,
     * progress/ProgressRules.workSpeed): the gap between planks shortened by it, never under a tick.
     */
    public static boolean ready(long mine, long hers, long now, boolean underFire, double speed) {
        long last = underFire ? hers : mine;
        int gap = Math.max(1, (int) Math.ceil((underFire ? FIRE_TICKS : HAND_TICKS) / Math.max(1.0, speed)));
        return last == Long.MIN_VALUE || now < last || now - last >= gap;
    }

    /** How many planks mend a hull at {@code health} of {@code max} whole (by hand, out of fire). */
    public static int planks(float health, float max) {
        float missing = max - Math.max(0.0F, health);
        if (!(missing > 1.0E-3F) || !(max > 0.0F)) {
            return 0;
        }
        return (int) Math.ceil(missing / PER_PLANK - 1.0E-4);
    }

    /** What the shipwright's hammer asks to mend her whole at once (nothing when she is whole). */
    public static List<Shipwright.Part> cost(float health, float max) {
        int n = planks(health, max);
        return n == 0 ? List.of() : List.of(new Shipwright.Part(PLANKS, n));
    }

    /** Why the hammer cannot mend her now (null: it can). */
    public static String blocked(boolean natural, boolean sinking, boolean whole, boolean underFire) {
        if (natural) {
            return "She sails under her own flag";
        }
        if (sinking) {
            return "She is past mending";
        }
        if (whole) {
            return "Her hull is whole";
        }
        if (underFire) {
            return "She is under fire: mend her by hand";
        }
        return null;
    }
}
