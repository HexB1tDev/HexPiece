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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.gear.RubberJump;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gear 5's jump on the server. The player's own client lifts the jump (client/gear/NikaJumpClient: the body is the client's to move)
 * and says so here ({@link #jumped}); then:
 * <ul>
 *   <li>the body plays gear5_jump (Gear 5's laughing skip, held through the air) unless a move of the fruit is busy, then at the landing
 *       gear5_land and Gear 5's stance after it (or straight back to its run when it bounds on, as the original's walk does);</li>
 *   <li>no fall damage from the jump.</li>
 * </ul>
 * The original's walk switches between its run and its stance as the body leaves and touches the ground (GearServerController
 * .tickBouncyWalk); patch/PiecePatch has those two clips ask {@link #walkClip} first, which holds them back while the jump's clip plays
 * (the landing puts the right one back). Any other clip (a move thrown in the air) takes over: the head of HakiServerController.animate
 * tells {@link #played}, and the landing then leaves it alone.
 *
 * <p>The ground ripples like rubber ({@link #LAND}) only where a fall of more than {@link RubberJump#FALL_MIN} blocks ends in Gear 5,
 * however the body got up there: a high jump down, the Bajrang Gun, the bounding run, a ledge, a throw ({@link #FALLS}: each airborne
 * Gear 5 player's highest point). A jump on level ground leaves the ground as it is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NikaJump {
    /** S2CUoFx kind (of the Nika fruit's 160 to 179): the ground rippling round a landing (user, x y z the feet). */
    public static final int LAND = 163;
    static final String JUMP_CLIP = "gear5_jump";
    static final String LAND_CLIP = "gear5_land";
    /** How long the landing clip plays before the stance comes back. */
    static final int LAND_TICKS = 8;
    /** At most one jump in this many ticks; a jump not landed in {@link #LONGEST} ticks is forgotten. */
    static final int GAP = 5;
    static final int LONGEST = 200;

    static final class Jump {
        long at;
        /** Whether the jump's (or the landing's) clip is still the one playing. */
        boolean clip;
        boolean landed;
        long until;
    }

    static final Map<UUID, Jump> JUMPS = WorldMemory.of(new HashMap<>());
    /** 3.3.8: each Gear 5 player in the air, the highest their feet have been since they left the ground. */
    static final Map<UUID, Double> FALLS = WorldMemory.of(new HashMap<>());

    private NikaJump() {
    }

    /** C2SNikaJump: the player's client has just lifted a Gear 5 jump. */
    public static void jumped(ServerPlayer player) {
        if (!player.m_6084_() || player.m_5833_() || !GearData.flag(player, "gear5") || GearData.integer(player, "transformTick") > 0
            || player.m_150110_().f_35935_ || player.m_20159_() || NikaWhip.busy(player)) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        Jump last = JUMPS.get(player.m_20148_());
        if (last != null && !last.landed && now - last.at < GAP) {
            return;
        }
        Jump jump = new Jump();
        jump.at = now;
        if (!busy(player)) {
            HakiServerController.animate(player, JUMP_CLIP, 1);
            jump.clip = true;
        }
        JUMPS.put(player.m_20148_(), jump);
    }

    /** A move of the fruit that has its own clip going (the jump's would cut it). */
    static boolean busy(ServerPlayer player) {
        return GearData.flag(player, "gatling") || GearData.flag(player, "rocketing") || GearData.flag(player, "coilHeld")
            || GearData.flag(player, "lanceHolding") || GearData.flag(player, "giantHeld")
            || GearData.flag(player, "rubberWorldHeld") || GearData.integer(player, "bajrangPhase") != 0
            || GearData.integer(player, "grabHeld") != 0 || BajrangGun.active(player) || StormBolt.active(player);
    }

    /**
     * The ground rippling round a landing, seen by everyone near (bx the body's size, 1). The giant (Gigante, "gigante")
     * never turns the ground to rubber: its jumps, landings and falls leave the ground as it is.
     */
    static void ripple(ServerPlayer player) {
        if (giant(player)) {
            return;
        }
        PieceNetwork.around(player, new S2CUoFx(LAND, 0, player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), 0, 0, 0,
            1.0F, 0, 0, (float) RubberJump.LAND_RADIUS, 0));
    }

    /** Whether {@code player} is Gear 5's giant now (the original's flag). */
    static boolean giant(ServerPlayer player) {
        return GearData.flag(player, "gigante");
    }

    /** The clip Gear 5 stands or runs in (the original's own GearServerController.idleTrack). */
    static String idle(ServerPlayer player) {
        if (!GearData.flag(player, "gear5")) {
            return "__clear__";
        }
        return GearData.flag(player, "bounding") ? "gear5_run" : "gear5_stance";
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        boolean ground = player.m_20096_();
        if (ground && FALLS.isEmpty() && JUMPS.isEmpty()) {
            return;
        }
        falls(player, ground);
        if (JUMPS.isEmpty()) {
            return;
        }
        Jump jump = JUMPS.get(player.m_20148_());
        if (jump == null) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        if (!jump.landed) {
            if (now - jump.at > LONGEST || !player.m_6084_()) {
                JUMPS.remove(player.m_20148_());
                return;
            }
            if (now - jump.at < 3 || !player.m_20096_()) {
                return;
            }
            jump.landed = true;
            jump.until = now + LAND_TICKS;
            if (!jump.clip || !GearData.flag(player, "gear5")) {
                JUMPS.remove(player.m_20148_());
            } else if (GearData.flag(player, "bounding")) {
                // still on the move: the original's walk bounds straight on, in its run
                JUMPS.remove(player.m_20148_());
                HakiServerController.animate(player, "gear5_run", 3);
            } else {
                HakiServerController.animate(player, LAND_CLIP, 1);
            }
            return;
        }
        if (now >= jump.until) {
            JUMPS.remove(player.m_20148_());
            if (jump.clip) {
                HakiServerController.animate(player, idle(player), 4);
            }
        }
    }

    /**
     * A Gear 5 player in the air is followed to their highest point; landing more than {@link RubberJump#FALL_MIN} blocks under it, the
     * ground ripples round the feet, whether they jumped, were thrown or walked off a ledge. Flying, riding or water forget it.
     */
    static void falls(ServerPlayer player, boolean ground) {
        UUID id = player.m_20148_();
        double y = player.m_20186_();
        if (!ground) {
            Double peak = FALLS.get(id);
            if (player.m_150110_().f_35935_ || player.m_20159_() || player.m_20069_() || !player.m_6084_()) {
                if (peak != null) {
                    FALLS.remove(id);
                }
            } else if (peak != null) {
                if (y > peak) {
                    FALLS.put(id, y);
                }
            } else if (!player.m_5833_() && GearData.flag(player, "gear5")) {
                FALLS.put(id, y);
            }
            return;
        }
        Double peak = FALLS.remove(id);
        if (peak == null || !RubberJump.ripples(peak, y) || !GearData.flag(player, "gear5")) {
            return;
        }
        ripple(player);
    }

    /**
     * No fall damage from a jump begun in Gear 5, even if it ends after it. Any other fall in Gear 5 never hurts either: the original's
     * own GearEvents.fall calls it off from every height, and bounces the body.
     */
    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (!JUMPS.isEmpty() && event.getEntity() instanceof ServerPlayer player && JUMPS.containsKey(player.m_20148_())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        JUMPS.remove(event.getEntity().m_20148_());
        FALLS.remove(event.getEntity().m_20148_());
        WILLED.remove(event.getEntity().m_20148_());
    }

    /** 3.3.8: a death or another dimension forgets the height (no ripple where they come back). */
    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        FALLS.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        FALLS.remove(event.getEntity().m_20148_());
    }

    /** How long after the Conqueror's Haki is let out Gear 5 takes its stance again (its longest clip is over by then). */
    static final int WILL = 60;
    /** Each Gear 5 player whose Conqueror's clip is the one playing: which. */
    static final Map<UUID, String> WILLED = WorldMemory.of(new HashMap<>());

    /**
     * The Conqueror's Haki in Gear 5 (server/ConquerorRelease.animate): its charge, its release, or the charge given up ({@code
     * __clear__}). Gear 5 always stands or runs in a clip of its own, so its stance comes back once the Conqueror's is over instead of
     * nothing at all. Whether the clip was played here.
     */
    static boolean willed(ServerPlayer player, String name, int fade) {
        if (!GearData.flag(player, "gear5")) {
            return false;
        }
        if ("__clear__".equals(name)) {
            HakiServerController.animate(player, idle(player), Math.max(fade, 4));
            return true;
        }
        HakiServerController.animate(player, name, fade);
        WILLED.put(player.m_20148_(), name);
        if (!com.hexhaki.data.HakiData.flag(player, "conquerorCharging")) {
            ItoMoves.later(player, WILL, () -> {
                if (name.equals(WILLED.remove(player.m_20148_())) && GearData.flag(player, "gear5")) {
                    HakiServerController.animate(player, idle(player), 6);
                }
            });
        }
        return true;
    }

    /** patch/PiecePatch, at the head of HakiServerController.animate: {@code player} was set playing {@code name}. */
    public static void played(ServerPlayer player, String name) {
        if (!WILLED.isEmpty() && !name.equals(WILLED.get(player.m_20148_()))) {
            WILLED.remove(player.m_20148_()); // another clip took the Conqueror's place: it keeps the body
        }
        if (JUMPS.isEmpty() || JUMP_CLIP.equals(name) || LAND_CLIP.equals(name)) {
            return;
        }
        Jump jump = JUMPS.get(player.m_20148_());
        if (jump != null) {
            jump.clip = false;
        }
    }

    /**
     * patch/PiecePatch: the original's walk (GearServerController.tickBouncyWalk) plays its run, its stance or nothing as the body leaves
     * and touches the ground: held back while the jump's clip plays (the landing puts back the one the walk is in by then); anything else
     * as it was.
     */
    public static void walkClip(ServerPlayer player, String name, int fade) {
        if (NikaWhip.holds(player, name)) {
            return; // 3.4.4: Goof Ball, its daze or Dawn Whip is playing its own clip
        }
        boolean walk = "gear5_run".equals(name) || "gear5_stance".equals(name) || "__clear__".equals(name);
        if (walk && (NikaAwakening.turning(player) || StarGun.busy(player))) {
            return; // Gear 5 is bursting out of the body, or its arm is out: they put the walk's own clip back when they are over
        }
        if (walk && com.hexhaki.data.HakiData.flag(player, "conquerorCharging")) {
            return; // the Conqueror's Haki gathers in the body: its own clip until it is let out
        }
        if (!JUMPS.isEmpty() && walk) {
            Jump jump = JUMPS.get(player.m_20148_());
            if (jump != null && jump.clip) {
                return;
            }
        }
        HakiServerController.animate(player, name, fade);
    }
}
