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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.ushi.UshiBodies;
import com.hexhaki.piece.ushi.UshiRules;
import com.hexhaki.piece.ushi.UshiSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Ushi Ushi no Mi's giraffe hybrid on the server. Z turns the human into the hybrid and back at once, the air thrown off the body as it
 * shoots up ({@link #burstOut}); every client is told (S2CUoFx {@link #FORM}) and draws the hybrid's own model over the player (client/ushi/UshiFx), its idle,
 * walk or run by how the body moves. While the hybrid is out the body is the model's size: its hitbox {@link UshiRules#WIDTH} across and
 * {@link UshiRules#HEIGHT} tall, its eyes at the model's ({@link #size}, on both sides: ushi/UshiBodies holds the clients' own list), and
 * its stride climbs a whole block. It only comes out where there is room for that body. The sea, death, leaving, sleeping, a change of
 * world or the fruit lost turn it back. Cooldowns are the fruit's own and are kept through every change.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class UshiServer {
    /** S2CUoFx: the form (bx 1 the hybrid, 0 the human; ticks since it changed), for the user and everyone who sees them. */
    public static final int FORM = 760;
    /** The step bonus's own modifier on Forge's step height. */
    static final UUID STRIDE = UUID.fromString("5d1f7a2e-8c43-4b9e-a6f1-2c7e9b3d4a60");

    static final class State {
        long since;
    }

    private static final Map<UUID, State> HYBRID = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> RESTING = WorldMemory.of(new HashMap<>());

    private UshiServer() {
    }

    /** Whether {@code player} is the hybrid now (server side). */
    public static boolean hybrid(Player player) {
        return player != null && HYBRID.containsKey(player.m_20148_());
    }

    /** Ticks since {@code player} became the hybrid (0 if not). */
    static long since(ServerPlayer player) {
        State s = HYBRID.get(player.m_20148_());
        return s == null ? 0 : player.m_9236_().m_46467_() - s.since;
    }

    /** Z: the human becomes the hybrid, the hybrid the human (not twice within {@link UshiRules#FORM_REST}). */
    public static void toggle(ServerPlayer player) {
        long now = player.m_9236_().m_46467_();
        Long rest = RESTING.get(player.m_20148_());
        if (rest != null && now < rest || player.m_5833_()) {
            return;
        }
        if (HYBRID.containsKey(player.m_20148_())) {
            restore(player, true);
            return;
        }
        if (player.m_5803_() || player.m_20159_() || FruitServer.inSea(player) || !MoveRests.formReady(player, false)) {
            return;
        }
        if (!room(player)) {
            Say.hint(player, Say.Look.FRUIT, "No room here for the giraffe's body");
            return;
        }
        State s = new State();
        s.since = now;
        HYBRID.put(player.m_20148_(), s);
        RESTING.put(player.m_20148_(), now + UshiRules.FORM_REST);
        changed(player, true);
    }

    /** Whether the hybrid's body fits where the player stands (its hitbox over the feet, nothing solid in it). */
    static boolean room(ServerPlayer player) {
        Vec3 feet = player.m_20182_();
        double half = UshiRules.WIDTH * 0.5;
        AABB body = new AABB(feet.f_82479_ - half, feet.f_82480_, feet.f_82481_ - half, feet.f_82479_ + half, feet.f_82480_ + UshiRules.HEIGHT,
            feet.f_82481_ + half);
        return player.m_9236_().m_45756_(player, body.m_82400_(-1.0E-3));
    }

    /** Back to the human (the fruit gone, death, leaving: at once); {@code puff}: with the air and the sound. */
    public static void restore(ServerPlayer player, boolean puff) {
        if (HYBRID.remove(player.m_20148_()) == null) {
            return;
        }
        RESTING.put(player.m_20148_(), player.m_9236_().m_46467_() + UshiRules.FORM_REST);
        MoveRests.let(player, false);
        UshiMoves.forget(player);
        if (puff) {
            changed(player, false);
        } else {
            refresh(player, false);
            PieceNetwork.around(player, new S2CUoFx(FORM, 0, player.m_19879_(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
        }
    }

    /** The form changed: the body resized, every client told, the air it moves seen, heard and felt. */
    static void changed(ServerPlayer player, boolean hybrid) {
        refresh(player, hybrid);
        Vec3 feet = player.m_20182_();
        PieceNetwork.around(player, new S2CUoFx(FORM, 0, player.m_19879_(), feet.f_82479_, feet.f_82480_, feet.f_82481_, 0, 0, 0, hybrid ? 1 : 0,
            1, 0, 0, 0));
        ItoMoves.sound(player, feet, hybrid ? UshiSounds.GROW : UshiSounds.SHRINK, 1.0F, 1.0F);
        if (hybrid) {
            burstOut(player, feet);
        }
        ItoMoves.lightning(player, feet.m_82520_(0.0, hybrid ? 2.0 : 1.0, 0.0)); // the Conqueror's lightning off the change (Haki, Ryou)
    }

    /** The hybrid shooting up out of the body: the air thrown off it pushes everybody hostile close by a step back, hurting no one. */
    static void burstOut(ServerPlayer player, Vec3 feet) {
        for (LivingEntity body : ItoMoves.foes(player, feet.m_82520_(0.0, 1.0, 0.0), UshiRules.OUT_REACH)) {
            Vec3 out = new Vec3(body.m_20185_() - feet.f_82479_, 0.0, body.m_20189_() - feet.f_82481_);
            out = out.m_82556_() < 1.0E-6 ? StyleCombat.facing(player) : out.m_82541_();
            JikiMoves.push(body, new Vec3(out.f_82479_ * 0.55, 0.25, out.f_82481_ * 0.55));
        }
    }

    /** The body's size and stride made the form's (the server's own list first: the size event reads it). */
    static void refresh(ServerPlayer player, boolean hybrid) {
        ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STRIDE, "Ushi Ushi stride",
            hybrid ? UshiRules.STEP : 0.0);
        ((Entity) player).m_6210_();
    }

    /**
     * The size of a player who is the hybrid (both sides: the server's list here, a client's in ushi/UshiBodies, told by
     * client/ushi/UshiFx): the model's hitbox and eyes. Sleeping keeps the bed's.
     */
    @SubscribeEvent
    public static void size(EntityEvent.Size event) {
        try {
            Entity entity = event.getEntity();
            if (!(entity instanceof Player player) || player.m_9236_() == null || player.m_5803_()) {
                return;
            }
            boolean hybrid = player.m_9236_().f_46443_ ? UshiBodies.client(player.m_19879_()) : HYBRID.containsKey(player.m_20148_());
            if (hybrid) {
                event.setNewSize(EntityDimensions.m_20395_(UshiRules.WIDTH, UshiRules.HEIGHT), false);
                event.setNewEyeHeight(UshiRules.EYE);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "UshiServer.size");
            // a body is never left without a size: the game's own
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !HYBRID.containsKey(player.m_20148_())) {
            return;
        }
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.USHI || player.m_5803_() || player.m_20159_()) {
            restore(player, player.m_6084_());
            return;
        }
        if (FruitServer.inSea(player)) {
            restore(player, true); // the sea takes the fruit's power, and the hybrid with it
            return;
        }
        UshiMoves.tick(player);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
            RESTING.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
        }
    }

    /** A player who starts seeing the hybrid sees it (and sizes it) too. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            State s = HYBRID.get(target.m_20148_());
            if (s != null) {
                int ticks = (int) Math.min(Integer.MAX_VALUE, target.m_9236_().m_46467_() - s.since);
                PieceNetwork.sendTo(viewer, new S2CUoFx(FORM, 0, target.m_19879_(), 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, ticks));
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        HYBRID.clear();
        RESTING.clear();
    }
}
