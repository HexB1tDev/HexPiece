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
import com.hexhaki.piece.lucci.LucciBodies;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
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
 * The Neko Neko no Mi's forms on the server: a tap of Z turns the human into the hybrid and the hybrid or the awakened form back into
 * the human; Z held ({@code LucciRules.AWAKEN_HOLD}) awakens the human or the hybrid, the last thing the fruit's leveling unlocks; each change timed by lucci/LucciForm (the swell, HexB1tDev's transformation, the way
 * back). The body takes the form's size and stride from the change on; the sea, death, leaving, sleep or a mount end it at once. Every
 * client near is told each phase as it begins (S2CUoFx {@link #FORM}: id the phase, ticks into it) and draws it (client/lucci/LucciFx).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LucciServer {
    /** S2CUoFx: a form's phase (id) begun {@code ticks} ago, at the feet (x, y, z); bx 1: with the dust and the sound of the change. */
    public static final int FORM = 780;
    /** The stride's own modifier on Forge's step height. */
    static final UUID STRIDE = UUID.fromString("8a3c51e6-2f97-4d0b-b1c4-6e0f5d29a713");
    /** The forms' own modifier on the movement speed. */
    static final UUID SPEED = UUID.fromString("3e6b9f12-7c4a-4d58-9a21-c5f0e8b37d64");

    static final class State {
        int phase;
        long since;
        /** Held into the Awakening from the human: the swell runs on into the transformation. */
        boolean awakenNext;
    }

    private static final Map<UUID, State> FORMS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> RESTING = WorldMemory.of(new HashMap<>());
    /** When Z went down (its hold timed here: a tap acts as it is let go, a hold of AWAKEN_HOLD awakens); fired once it has acted. */
    private static final Map<UUID, long[]> Z_DOWN = WorldMemory.of(new HashMap<>());

    private LucciServer() {
    }

    /** The phase {@code player} is in (server side; {@link LucciForm#HUMAN} when none). */
    public static int phase(Player player) {
        State s = player == null ? null : FORMS.get(player.m_20148_());
        return s == null ? LucciForm.HUMAN : s.phase;
    }

    /** Whether {@code player} is in a form (the change into it and the way back included). */
    public static boolean out(Player player) {
        return phase(player) != LucciForm.HUMAN;
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Ticks into the phase {@code player} is in. */
    static long ticks(ServerPlayer player) {
        State s = FORMS.get(player.m_20148_());
        return s == null ? 0 : now(player) - s.since;
    }

    /** Z down ({@code down}) or let go: timed, so a tap changes the form as it is let go and a hold awakens (see {@link #tick}). */
    public static void formKey(ServerPlayer player, boolean down) {
        long now = now(player);
        if (down) {
            Z_DOWN.put(player.m_20148_(), new long[] {now, 0});
            return;
        }
        long[] z = Z_DOWN.remove(player.m_20148_());
        if (z != null && z[1] == 0) {
            form(player, false);
        }
    }

    /** Z held long enough: the Awakening, once. */
    static void held(ServerPlayer player) {
        long[] z = Z_DOWN.get(player.m_20148_());
        if (z != null && z[1] == 0 && now(player) - z[0] >= LucciRules.AWAKEN_HOLD) {
            z[1] = 1;
            form(player, true);
        }
    }

    /**
     * Z: the next form, as lucci/LucciRules.form decides it ({@code held}: the Awakening, the last thing the fruit's leveling unlocks;
     * never in the middle of a change, never twice within FORM_REST).
     */
    public static void form(ServerPlayer player, boolean held) {
        long now = now(player);
        Long rest = RESTING.get(player.m_20148_());
        if (rest != null && now < rest || player.m_5833_()) {
            return;
        }
        int phase = phase(player);
        boolean unlocked = FruitData.unlocked(player, LucciKit.AWAKEN);
        if (held && !unlocked && (phase == LucciForm.HUMAN || phase == LucciForm.HYBRID)) {
            return;
        }
        int to = LucciRules.form(phase, held, unlocked);
        if ((to == LucciRules.TO_AWAKENED || to == LucciRules.TO_HYBRID) && !MoveRests.formReady(player, to == LucciRules.TO_AWAKENED)) {
            return;
        }
        if (to == LucciRules.TO_AWAKENED && phase == LucciForm.HUMAN) {
            // from the human: the swell into the hybrid first, running on into the transformation
            if (player.m_5803_() || player.m_20159_() || FruitServer.inSea(player) || !room(player, true)) {
                if (!room(player, true)) {
                    Say.hint(player, Say.Look.FRUIT, "No room here for the awakened leopard");
                }
                return;
            }
            enter(player, LucciForm.SHIFT, true);
            FORMS.get(player.m_20148_()).awakenNext = true;
            RESTING.put(player.m_20148_(), now + LucciRules.FORM_REST);
            return;
        }
        switch (to) {
            case LucciRules.TO_HYBRID -> {
                if (player.m_5803_() || player.m_20159_() || FruitServer.inSea(player)) {
                    return;
                }
                if (!room(player, false)) {
                    Say.hint(player, Say.Look.FRUIT, "No room here for the leopard's body");
                    return;
                }
                enter(player, LucciForm.SHIFT, true);
            }
            case LucciRules.TO_AWAKENED -> {
                if (!room(player, true)) {
                    Say.hint(player, Say.Look.FRUIT, "No room here for the awakened leopard");
                    return;
                }
                enter(player, LucciForm.AWAKENING, true);
            }
            case LucciRules.TO_HUMAN -> enter(player, phase == LucciForm.AWAKENED ? LucciForm.REVERT_AWAKENED : LucciForm.REVERT_HYBRID, true);
            default -> {
                return;
            }
        }
        RESTING.put(player.m_20148_(), now + LucciRules.FORM_REST);
    }

    /** Whether the form's body fits where the player stands. */
    static boolean room(ServerPlayer player, boolean awakened) {
        Vec3 feet = player.m_20182_();
        double half = LucciRules.width(awakened) * 0.5;
        AABB body = new AABB(feet.f_82479_ - half, feet.f_82480_, feet.f_82481_ - half, feet.f_82479_ + half,
            feet.f_82480_ + LucciRules.height(awakened), feet.f_82481_ + half);
        return player.m_9236_().m_45756_(player, body.m_82400_(-1.0E-3));
    }

    /** {@code player} into {@code phase} now: the moves under way dropped, the body resized, every client told. */
    static void enter(ServerPlayer player, int phase, boolean change) {
        LucciMoves.forget(player);
        if (phase == LucciForm.HUMAN) {
            State was = FORMS.remove(player.m_20148_());
            if (was != null) {
                MoveRests.let(player, was.phase == LucciForm.AWAKENED || was.phase == LucciForm.REVERT_AWAKENED || was.phase == LucciForm.AWAKENING);
            }
        } else {
            State s = FORMS.computeIfAbsent(player.m_20148_(), k -> new State());
            s.phase = phase;
            s.since = now(player);
        }
        refresh(player, phase);
        Vec3 feet = player.m_20182_();
        PieceNetwork.around(player, new S2CUoFx(FORM, phase, player.m_19879_(), feet.f_82479_, feet.f_82480_, feet.f_82481_, 0, 0, 0,
            change ? 1 : 0, 0, 0, 0, 0));
        if (change) {
            boolean going = phase == LucciForm.SHIFT || phase == LucciForm.AWAKENING;
            if (phase != LucciForm.AWAKENING) {
                ItoMoves.sound(player, feet, going ? com.hexhaki.piece.lucci.LucciSounds.GROWL : com.hexhaki.piece.lucci.LucciSounds.BACK, 1.1F, 1.0F);
            }
            if (phase == LucciForm.AWAKENING) {
                // the awakening's roar, the black mane bursting into fire with it (client/lucci/LucciFx)
                ItoMoves.sound(player, feet.m_82520_(0.0, 2.5, 0.0), com.hexhaki.piece.lucci.LucciSounds.ROAR, 2.2F, 1.0F);
            }
            ItoMoves.lightning(player, feet.m_82520_(0.0, 1.5, 0.0)); // the Conqueror's lightning off the change (Haki, Ryou)
        }
    }

    /** Back to the human at once (the fruit gone, death, the sea, leaving); {@code puff}: seen and heard. */
    public static void restore(ServerPlayer player, boolean puff) {
        if (!FORMS.containsKey(player.m_20148_())) {
            return;
        }
        RESTING.put(player.m_20148_(), now(player) + LucciRules.FORM_REST);
        enter(player, LucciForm.HUMAN, puff);
    }

    /** The body's size and stride made the phase's (the server's own list first: the size event reads it). */
    static void refresh(ServerPlayer player, int phase) {
        ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STRIDE, "Neko Neko stride",
            phase == LucciForm.HUMAN ? 0.0 : LucciRules.STEP);
        // the forms run far faster than the human: the hybrid by 60 percent, the awakened form twice as fast
        double fast = LucciForm.awakened(phase) || phase == LucciForm.AWAKENING ? com.hexhaki.piece.lucci.AwakenedRules.AWAKENED_SPEED
            : LucciForm.hybrid(phase) || phase == LucciForm.SHIFT ? com.hexhaki.piece.lucci.AwakenedRules.HYBRID_SPEED : 0.0;
        net.minecraft.world.entity.ai.attributes.AttributeInstance speed = player.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_);
        if (speed != null) {
            if (speed.m_22111_(SPEED) != null) {
                speed.m_22120_(SPEED);
            }
            if (fast > 0.0) {
                speed.m_22118_(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPEED, "Neko Neko speed", fast,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
        ((Entity) player).m_6210_();
    }

    /** The size of a player in a form (both sides: the server's list here, a client's in lucci/LucciBodies). Sleeping keeps the bed's. */
    @SubscribeEvent
    public static void size(EntityEvent.Size event) {
        try {
            Entity entity = event.getEntity();
            if (!(entity instanceof Player player) || player.m_9236_() == null || player.m_5803_()) {
                return;
            }
            int phase = player.m_9236_().f_46443_ ? LucciBodies.client(player.m_19879_()) : phase(player);
            float[] size = LucciBodies.size(phase);
            if (size[0] > 0.0F) {
                event.setNewSize(EntityDimensions.m_20395_(size[0], size[1]), false);
                event.setNewEyeHeight(size[2]);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "LucciServer.size");
            // a body is never left without a size: the game's own
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.f_19797_ % 40 == 0 && FruitData.fruit(player) == Fruit.NEKO) {
            com.hexhaki.piece.lucci.DemiseScene.ahead(); // (read before the moves ask for them)
            com.hexhaki.piece.lucci.LucciScene.ahead();
        }
        State s = FORMS.get(player.m_20148_());
        if (s == null) {
            held(player);
            LucciMoves.tick(player);
            return;
        }
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.NEKO || player.m_5803_() || player.m_20159_()) {
            restore(player, player.m_6084_());
            return;
        }
        if (FruitServer.inSea(player)) {
            restore(player, true); // the sea takes the fruit's power, and the form with it
            return;
        }
        int length = LucciForm.length(s.phase);
        if (length > 0 && now(player) - s.since >= length) {
            int next = LucciForm.next(s.phase);
            if (next == LucciForm.HUMAN) {
                RESTING.put(player.m_20148_(), now(player) + LucciRules.FORM_REST);
            }
            boolean awaken = s.phase == LucciForm.SHIFT && s.awakenNext;
            s.awakenNext = false;
            if (awaken && room(player, true)) {
                enter(player, LucciForm.AWAKENING, true); // held from the human: the swell runs on into the transformation
            } else {
                enter(player, next, false);
            }
        }
        held(player);
        LucciMoves.tick(player);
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
            Z_DOWN.remove(player.m_20148_());
            LucciMoves.gone(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
        }
    }

    /** A player who starts seeing someone in a form sees it (and sizes it) too, as far into its phase as it is. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            State s = FORMS.get(target.m_20148_());
            if (s != null) {
                int ticks = (int) Math.min(Integer.MAX_VALUE, now(target) - s.since);
                PieceNetwork.sendTo(viewer, new S2CUoFx(FORM, s.phase, target.m_19879_(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, ticks));
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        FORMS.clear();
        RESTING.clear();
        Z_DOWN.clear();
    }
}
