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
import com.hexhaki.piece.allo.AlloBodies;
import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.allo.AlloRules;
import com.hexhaki.piece.allo.AlloSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Ryu Ryu no Mi, Model: Allosaurus's forms on the server: a tap of Z turns the human into the hybrid and the hybrid or the beast back
 * into the human; Z held ({@code AlloRules.Z_HOLD}) grows the human or the hybrid into the full beast (the Awakening: Ancient Beast, the
 * last thing the fruit's leveling unlocks; the human through the hybrid's change first) and sinks the beast back into the hybrid; each
 * change timed by allo/AlloForm on HexB1tDev's transformation clips. The body takes the form's size, stride and speed from the change on; the sea,
 * death, leaving, sleep or a mount end it at once. Every client near is told each phase as it begins (S2CUoFx {@link #FORM}) and draws
 * it (client/allo/AlloFx).
 * Apex Predator, the fruit's passive, lives here too: every blow the user lands in a form raises its ferocity, every attack that lands
 * on nothing and every moment out of the fight lowers it, and the forms run faster, stand firmer and hit harder the more of it there is
 * (allo/AlloRules). The user is told its ferocity for its meter (S2CUoFx {@link #FEROCITY}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class AlloServer {
    /** S2CUoFx: a form's phase (id) begun {@code ticks} ago, at the feet (x, y, z); a the facing the ultimate began on; bx 1: a change. */
    public static final int FORM = 830;
    /** S2CUoFx to the user alone: its ferocity (id, 0 to 100). */
    public static final int FEROCITY = 831;
    static final UUID STRIDE = UUID.fromString("5d0e7a21-93c4-4b6f-8e12-a47c09b3f5d8");
    static final UUID SPEED = UUID.fromString("c41f8e07-2b6d-4a95-b3e8-1d70f5a26c94");
    static final UUID FOOTING = UUID.fromString("7a92c5e3-0f18-4d47-9b6a-e3c851d40f27");

    static final class State {
        int phase;
        long since;
        /** The facing the ultimate began on (degrees). */
        float yaw;
        /** The hybrid's change going on into the beast as it ends (Z held from the human). */
        boolean onward;
    }

    /** One user's ferocity, when it last landed a blow and the share its modifiers were last set to. */
    static final class Fury {
        double ferocity;
        long landed = Long.MIN_VALUE / 2;
        int told = -1;
        double share = -1.0;
    }

    private static final Map<UUID, State> FORMS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> RESTING = WorldMemory.of(new HashMap<>());
    /** Z down: when it went down, and whether its hold has been acted on (1). */
    private static final Map<UUID, long[]> Z_DOWN = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Fury> FURY = WorldMemory.of(new HashMap<>());

    private AlloServer() {
    }

    /** The phase {@code player} is in (server side; {@link AlloForm#HUMAN} when none). */
    public static int phase(Player player) {
        State s = player == null ? null : FORMS.get(player.m_20148_());
        return s == null ? AlloForm.HUMAN : s.phase;
    }

    /** Whether {@code player} is in a form (the change into it, the ultimate and the way back included). */
    public static boolean out(Player player) {
        return phase(player) != AlloForm.HUMAN;
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Ticks into the phase {@code player} is in. */
    static long ticks(ServerPlayer player) {
        State s = FORMS.get(player.m_20148_());
        return s == null ? 0 : now(player) - s.since;
    }

    /** The facing the phase began on (the ultimate's). */
    static float yaw(ServerPlayer player) {
        State s = FORMS.get(player.m_20148_());
        return s == null ? player.m_146908_() : s.yaw;
    }

    /** Z down ({@code down}) or let go: a tap changes the form as it is let go, a hold acts once it is long enough ({@link #held}). */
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

    /** Z held long enough: the Ancient Beast (or, from the beast, the hybrid), once a hold. */
    static void held(ServerPlayer player) {
        if (Z_DOWN.isEmpty()) {
            return;
        }
        long[] z = Z_DOWN.get(player.m_20148_());
        if (z != null && z[1] == 0 && now(player) - z[0] >= AlloRules.Z_HOLD) {
            z[1] = 1;
            form(player, true);
        }
    }

    /**
     * Z tapped or ({@code held}) held: the next form, as allo/AlloRules.form decides it (the beast once its leveling unlocks it; never in
     * the middle of a change or the ultimate, never twice within FORM_REST).
     */
    public static void form(ServerPlayer player, boolean held) {
        long now = now(player);
        Long rest = RESTING.get(player.m_20148_());
        if (rest != null && now < rest || player.m_5833_()) {
            return;
        }
        int phase = phase(player);
        boolean open = FruitData.unlocked(player, AlloKit.BEAST);
        switch (AlloRules.form(phase, held, open)) {
            case AlloRules.TO_HYBRID, AlloRules.THROUGH_TO_BEAST -> {
                if (player.m_5803_() || player.m_20159_() || FruitServer.inSea(player)) {
                    return;
                }
                boolean onward = AlloRules.form(phase, held, open) == AlloRules.THROUGH_TO_BEAST;
                if (!MoveRests.formReady(player, onward)) {
                    return;
                }
                if (!room(player, onward)) {
                    Say.hint(player, Say.Look.FRUIT, onward ? "No room here for the Ancient Beast" : "No room here for the allosaurus");
                    return;
                }
                enter(player, AlloForm.SHIFT, true);
                State s = FORMS.get(player.m_20148_());
                if (s != null) {
                    s.onward = onward;
                }
            }
            case AlloRules.TO_BEAST -> {
                if (!MoveRests.formReady(player, true)) {
                    return;
                }
                if (!room(player, true)) {
                    Say.hint(player, Say.Look.FRUIT, "No room here for the Ancient Beast");
                    return;
                }
                enter(player, AlloForm.GROW, true);
            }
            case AlloRules.BACK_TO_HYBRID -> enter(player, AlloForm.SHRINK, true);
            case AlloRules.TO_HUMAN -> enter(player, phase == AlloForm.BEAST ? AlloForm.BEAST_REVERT : AlloForm.REVERT, true);
            default -> {
                return;
            }
        }
        RESTING.put(player.m_20148_(), now + AlloRules.FORM_REST);
    }

    /** Whether the form's body fits where the player stands. */
    static boolean room(ServerPlayer player, boolean beast) {
        Vec3 feet = player.m_20182_();
        double half = AlloRules.width(beast) * 0.5;
        AABB body = new AABB(feet.f_82479_ - half, feet.f_82480_, feet.f_82481_ - half, feet.f_82479_ + half,
            feet.f_82480_ + AlloRules.height(beast), feet.f_82481_ + half);
        return player.m_9236_().m_45756_(player, body.m_82400_(-1.0E-3));
    }

    /** {@code player} into {@code phase} now: the moves under way dropped, the body resized, every client told. */
    static void enter(ServerPlayer player, int phase, boolean change) {
        AlloMoves.forget(player);
        float yaw = player.m_146908_();
        State was = FORMS.get(player.m_20148_());
        if (was != null && (phase == AlloForm.HUMAN || phase == AlloForm.SHRINK)) {
            MoveRests.let(player, AlloForm.big(was.phase));
        }
        if (phase == AlloForm.HUMAN) {
            FORMS.remove(player.m_20148_());
        } else {
            State s = FORMS.computeIfAbsent(player.m_20148_(), k -> new State());
            s.phase = phase;
            s.since = now(player);
            s.yaw = yaw;
            s.onward = false;
        }
        refresh(player, phase);
        Vec3 feet = player.m_20182_();
        PieceNetwork.around(player, new S2CUoFx(FORM, phase, player.m_19879_(), feet.f_82479_, feet.f_82480_, feet.f_82481_, yaw, 0, 0,
            change ? 1 : 0, 0, 0, 0, 0));
        if (!change) {
            return;
        }
        boolean beast = AlloForm.big(phase);
        switch (phase) {
            case AlloForm.SHIFT -> {
                ItoMoves.sound(player, feet, AlloSounds.MORPH, 1.2F, 1.1F);
                AlloMoves.later(player, AlloForm.SHIFT_BURST, () -> ItoMoves.fx(player, AlloMoves.DUST, 1, player.m_20182_(), Vec3.f_82478_, 0, 0, 2.6, 0));
                AlloMoves.later(player, AlloForm.SHIFT_ROAR, () -> roar(player, false));
            }
            case AlloForm.GROW -> {
                ItoMoves.sound(player, feet, AlloSounds.MORPH, 2.0F, 0.85F);
                ItoMoves.sound(player, feet, AlloSounds.GROWL_BEAST, 1.4F, 0.9F);
                AlloMoves.later(player, AlloForm.GROW_BURST, () -> burst(player));
                AlloMoves.later(player, AlloForm.GROW_ROAR, () -> roar(player, true));
            }
            default -> {
                ItoMoves.sound(player, feet, AlloSounds.BACK, beast ? 1.6F : 1.0F, beast ? 0.8F : 1.0F);
                ItoMoves.fx(player, AlloMoves.DUST, 3, feet, Vec3.f_82478_, 0, 0, beast ? 4.0 : 1.6, 0);
            }
        }
        ItoMoves.lightning(player, feet.m_82520_(0.0, beast ? 4.0 : 1.8, 0.0)); // the Conqueror's lightning off the change (Haki, Ryou)
    }

    /** The beast out of the hybrid: the ground breaks under its weight as it comes. */
    static void burst(ServerPlayer player) {
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, AlloMoves.DUST, 2, feet, Vec3.f_82478_, 0, 0, 6.0, 0);
        AlloMoves.broken(player, feet, StyleCombat.facing(player), AlloRules.BURST, 0.8, AlloSounds.SLAM, 1.6F);
        AlloMoves.quake(player, feet, 22.0, 0.4F, 10);
    }

    /** The roar a change ends on: the hybrid's sharp, the beast's deep and long. */
    static void roar(ServerPlayer player, boolean beast) {
        Vec3 at = player.m_20182_().m_82520_(0.0, beast ? 8.0 : 3.2, 0.0);
        ItoMoves.sound(player, at, beast ? AlloSounds.BELLOW : AlloSounds.ROAR, beast ? 3.0F : 2.0F, 1.0F);
        ItoMoves.fx(player, AlloMoves.ROAR_RING, 0, at, StyleCombat.facing(player), beast ? 1 : 0, 0, beast ? 6.0 : 2.5, 0);
        ItoMoves.lightning(player, at);
    }

    /** Back to the human at once (the fruit gone, death, the sea, leaving); {@code puff}: seen and heard. */
    public static void restore(ServerPlayer player, boolean puff) {
        if (!FORMS.containsKey(player.m_20148_())) {
            return;
        }
        RESTING.put(player.m_20148_(), now(player) + AlloRules.FORM_REST);
        enter(player, AlloForm.HUMAN, puff);
    }

    /** The body's size, stride, speed and footing made the phase's and the ferocity's (the server's own list first: the size event reads it). */
    static void refresh(ServerPlayer player, int phase) {
        Fury f = FURY.get(player.m_20148_());
        double share = f == null || phase == AlloForm.HUMAN ? 0.0 : AlloRules.share(f.ferocity);
        if (f != null) {
            f.share = share;
        }
        boolean beast = AlloForm.big(phase);
        ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STRIDE, "Ryu Ryu stride",
            phase == AlloForm.HUMAN ? 0.0 : beast ? AlloRules.BEAST_STEP : AlloRules.HYBRID_STEP);
        ProgressServer.modifier(player, Attributes.f_22278_, FOOTING, "Ryu Ryu footing", AlloRules.FEROCITY_FOOTING * share);
        double fast = phase == AlloForm.HUMAN ? 0.0 : (beast ? AlloRules.BEAST_SPEED : AlloRules.HYBRID_SPEED) + AlloRules.FEROCITY_SPEED * share;
        AttributeInstance speed = player.m_21051_(Attributes.f_22279_);
        if (speed != null) {
            if (speed.m_22111_(SPEED) != null) {
                speed.m_22120_(SPEED);
            }
            if (fast > 0.0) {
                speed.m_22118_(new AttributeModifier(SPEED, "Ryu Ryu speed", fast, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
        ((Entity) player).m_6210_();
    }

    // ------------------------------------------------------------------------------------------------------ Apex Predator

    static Fury fury(ServerPlayer player) {
        return FURY.computeIfAbsent(player.m_20148_(), k -> new Fury());
    }

    /** The user's ferocity (0 to 100). */
    public static double ferocity(ServerPlayer player) {
        Fury f = FURY.get(player.m_20148_());
        return f == null ? 0.0 : f.ferocity;
    }

    /** One of the user's attacks landed on nothing. */
    static void missed(ServerPlayer player) {
        if (out(player)) {
            Fury f = fury(player);
            f.ferocity = AlloRules.missed(f.ferocity);
        }
    }

    /** A blow of the user's in a form: harder for the ferocity, and the ferocity raised. */
    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        Entity source = event.getSource().m_7639_();
        if (!(source instanceof ServerPlayer player) || source == event.getEntity() || !out(player)
            || FruitData.fruit(player) != Fruit.RYU) {
            return;
        }
        Fury f = fury(player);
        event.setAmount(AlloRules.fierce(event.getAmount(), f.ferocity));
        f.ferocity = AlloRules.landed(f.ferocity);
        f.landed = now(player);
    }

    /** The ferocity drained out of the fight, the modifiers kept with it, the user told. */
    static void furyTick(ServerPlayer player, int phase) {
        Fury f = FURY.get(player.m_20148_());
        if (f == null) {
            return;
        }
        f.ferocity = phase == AlloForm.HUMAN ? Math.max(0.0, f.ferocity - AlloRules.FEROCITY_DRAIN * 4.0)
            : AlloRules.drained(f.ferocity, now(player) - f.landed);
        double share = phase == AlloForm.HUMAN ? 0.0 : AlloRules.share(f.ferocity);
        if (Math.abs(share - f.share) >= 0.05 || share == 0.0 && f.share > 0.0) {
            refresh(player, phase);
        }
        int told = (int) Math.round(f.ferocity);
        if (told != f.told && (player.f_19797_ % 4 == 0 || told == 0)) {
            f.told = told;
            PieceNetwork.sendTo(player, new S2CUoFx(FEROCITY, told, player.m_19879_(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the events

    /** The size of a player in a form (both sides: the server's list here, a client's in allo/AlloBodies). Sleeping keeps the bed's. */
    @SubscribeEvent
    public static void size(EntityEvent.Size event) {
        try {
            Entity entity = event.getEntity();
            if (!(entity instanceof Player player) || player.m_9236_() == null || player.m_5803_()) {
                return;
            }
            int phase = player.m_9236_().f_46443_ ? AlloBodies.client(player.m_19879_()) : phase(player);
            float[] size = AlloBodies.size(phase);
            if (size[0] > 0.0F) {
                event.setNewSize(EntityDimensions.m_20395_(size[0], size[1]), false);
                event.setNewEyeHeight(size[2]);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AlloServer.size");
            // a body is never left without a size: the game's own
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.f_19797_ % 40 == 0 && FruitData.fruit(player) == Fruit.RYU) {
            com.hexhaki.piece.allo.AlloScene.ahead(); // (read before the first form asks for it: a tick never waits for the models)
        }
        held(player);
        State s = FORMS.get(player.m_20148_());
        if (s == null) {
            furyTick(player, AlloForm.HUMAN);
            AlloMoves.tick(player);
            return;
        }
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.RYU || player.m_5803_() || player.m_20159_()) {
            restore(player, player.m_6084_());
            return;
        }
        if (FruitServer.inSea(player)) {
            restore(player, true); // the sea takes the fruit's power, and the form with it
            return;
        }
        int length = AlloForm.length(s.phase);
        if (length > 0 && now(player) - s.since >= length) {
            int next = AlloForm.next(s.phase);
            if (next == AlloForm.HUMAN) {
                RESTING.put(player.m_20148_(), now(player) + AlloRules.FORM_REST);
            }
            if (s.phase == AlloForm.SHIFT && s.onward) {
                // Z held from the human: the hybrid's change ends straight in the beast's growth, if the beast still fits here
                if (room(player, true)) {
                    enter(player, AlloForm.GROW, true);
                    RESTING.put(player.m_20148_(), now(player) + AlloRules.FORM_REST);
                    furyTick(player, phase(player));
                    AlloMoves.tick(player);
                    return;
                }
                Say.hint(player, Say.Look.FRUIT, "No room here for the Ancient Beast");
            }
            enter(player, next, false);
        }
        furyTick(player, phase(player));
        AlloMoves.tick(player);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
            FURY.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
            RESTING.remove(player.m_20148_());
            FURY.remove(player.m_20148_());
            Z_DOWN.remove(player.m_20148_());
            AlloMoves.gone(player);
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
                PieceNetwork.sendTo(viewer, new S2CUoFx(FORM, s.phase, target.m_19879_(), 0, 0, 0, s.yaw, 0, 0, 0, 0, 0, 0, ticks));
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        FORMS.clear();
        RESTING.clear();
        FURY.clear();
        Z_DOWN.clear();
    }
}
