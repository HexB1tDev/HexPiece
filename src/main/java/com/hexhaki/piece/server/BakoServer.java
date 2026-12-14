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
import com.hexhaki.piece.FormBubble;
import com.hexhaki.piece.bakotsu.BakoForm;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.8.8: the Bakotsu's form on the server, as the Itsumade's (server/ItsuServer): Z turns the human into the Bakotsu (BakoForm.FORMING,
 * then BAKO) and back (UNFORMING), each way inside the black bubble (FormBubble: the summoning circle under it, the film closing, its
 * burst); a press while it changes is ignored; after turning back no new form for {@link #REST}. It stands still while the bubble holds
 * it. In its form (its passives): +80% speed ("Supernatural Speed"), a block stepped over ("Mobility"), 75% of every knockback
 * taken away ("Heavy Body"), no fall damage (6.1.2: Death's Gallop runs through the air); never left on the player (leaving, death, a change of world, the server stopping: logging back in clears
 * them). The sea turns it back. Every client is told its phase ({@link #PHASE}) and each move's clip ({@link #CLIP}), again every
 * {@link #RESEND} ticks for whoever comes near later.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BakoServer {
    /** The Bakotsu's messages (client/bakotsu/BakoFx: 600 to 639): its phase (bx, ticks in it), a clip of its (bx, ticks into it). */
    public static final int PHASE = 600;
    public static final int CLIP = 601;
    public static final int REST = 60;
    public static final int RESEND = 40;
    /** Its passives' modifiers (fixed ids, so the same ones are found and taken off). */
    static final UUID SPEED_ID = UUID.fromString("4c8a6f1e-2b7d-4e59-9a31-6d0e5b8f2a17");
    static final UUID STEP_ID = UUID.fromString("9e3b1d52-7a4f-4c86-b0d2-31f8e6a5c940");
    static final UUID HEAVY_ID = UUID.fromString("1f7d2c94-e85b-4a63-8c19-5b2e0d7f6a38");
    /**
     * 5.9.0, sized to its giant body: +130% of the player's own speed (0.1), stepping over two blocks (1.6 more: 2.2), 90% of knockback
     * resisted.
     */
    public static final double SPEED = 0.13;
    static final double STEP = 1.6;
    static final double HEAVY = 0.9;
    /** Its roar (tools/boss_sounds.py: "Bakotsu#1"), its hooves, its bite; the bubble's own sounds (both yokai's). */
    public static final String ROAR = "piece.bako.roar";
    public static final String HOOF = "piece.bako.hoof";
    public static final String BITE = "piece.bako.bite";
    public static final String BUBBLE = "piece.form.bubble";
    public static final String BURST = "piece.form.burst";
    public static final String[] SOUNDS = {ROAR, HOOF, BITE, BUBBLE, BURST};

    static final class State {
        int phase = BakoForm.HUMAN;
        long start;
        int clip = -1;
        long clipStart;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final Map<UUID, Long> RESTING = new HashMap<>();

    private BakoServer() {
    }

    /** The player's form now. */
    public static int phase(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state == null ? BakoForm.HUMAN : state.phase;
    }

    /** Whether the player is the Bakotsu now (not while it changes). */
    public static boolean inForm(ServerPlayer player) {
        return phase(player) == BakoForm.BAKO;
    }

    /** Z: the human becomes the Bakotsu, the Bakotsu the human; not while it changes. */
    public static void toggle(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        int phase = state == null ? BakoForm.HUMAN : state.phase;
        long now = player.m_9236_().m_46467_();
        if (phase == BakoForm.HUMAN) {
            Long rest = RESTING.get(player.m_20148_());
            if (rest != null && now < rest && !OpMode.on(player) || player.m_5833_() || FruitServer.inSea(player)) {
                return;
            }
            State fresh = new State();
            STATES.put(player.m_20148_(), fresh);
            enter(player, fresh, BakoForm.FORMING, now);
        } else if (phase == BakoForm.BAKO) {
            enter(player, state, BakoForm.UNFORMING, now);
        }
    }

    /** The sea (or the fruit taken while it is out): it goes back as it does on Z. */
    public static void revert(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        if (state != null && state.phase == BakoForm.BAKO) {
            enter(player, state, BakoForm.UNFORMING, player.m_9236_().m_46467_());
        }
    }

    /** At once, without the way back (the fruit gone, death, leaving): the human, its passives taken off. */
    public static void restore(ServerPlayer player) {
        State state = STATES.remove(player.m_20148_());
        passives(player, false);
        if (state != null) {
            tell(player, BakoForm.HUMAN, 0);
            RESTING.put(player.m_20148_(), player.m_9236_().m_46467_() + REST);
        }
    }

    static void enter(ServerPlayer player, State state, int phase, long now) {
        state.phase = phase;
        state.start = now;
        state.clip = -1;
        tell(player, phase, 0);
        Vec3 at = player.m_20182_();
        if (phase == BakoForm.FORMING) {
            // the Awakening: the arms swung out as the circle opens and the film closes (tools/bako_anims.py)
            ItoMoves.animate(player, "bako_awaken");
            ItoMoves.sound(player, at, ItsuServer.GATE_FORM, 1.4F, 0.8F);
            ItoMoves.sound(player, at, BUBBLE, 1.6F, 0.9F);
            BakoMoves.circle(player, at, BakoForm.BUBBLE + 1.5, FormBubble.TICKS + 10);
            hold(player, FormBubble.BURST);
        } else if (phase == BakoForm.UNFORMING) {
            passives(player, false);
            clip(player, BakoForm.REVERT);
            ItoMoves.sound(player, at, BUBBLE, 1.8F, 0.75F);
            hold(player, FormBubble.BURST);
        } else if (phase == BakoForm.BAKO) {
            passives(player, true);
        }
    }

    /** The bubble holds the body still until it bursts (the game's own slowness, unseen). */
    static void hold(ServerPlayer player, int ticks) {
        player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, ticks, 9, false, false, false));
    }

    /** Its passives on or off. */
    static void passives(ServerPlayer player, boolean on) {
        ProgressServer.modifier(player, Attributes.f_22279_, SPEED_ID, "HexPiece Bakotsu speed", on ? SPEED : 0.0);
        ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STEP_ID, "HexPiece Bakotsu stride",
            on ? STEP : 0.0);
        ProgressServer.modifier(player, Attributes.f_22278_, HEAVY_ID, "HexPiece Bakotsu weight", on ? HEAVY : 0.0);
    }

    static void tell(ServerPlayer player, int phase, int ticks) {
        ItoMoves.fx(player, PHASE, 0, player.m_20182_(), Vec3.f_82478_, phase, 0, 0, ticks);
    }

    /** One of its clips (BakoForm.CLIPS) played on every client from now (its moves', server/BakoMoves). */
    public static void clip(ServerPlayer player, int clip) {
        clip(player, clip, 0);
    }

    /** One of its clips played on every client from {@code from} ticks into it (a move entered past its slow opening). */
    public static void clip(ServerPlayer player, int clip, int from) {
        State state = STATES.get(player.m_20148_());
        if (state != null) {
            state.clip = clip;
            state.clipStart = player.m_9236_().m_46467_() - from;
        }
        ItoMoves.fx(player, CLIP, 0, player.m_20182_(), Vec3.f_82478_, clip, 0, 0, from);
    }

    /** No fall damage in its form: the giant lands from a gallop through the air on its own four hooves. */
    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && inForm(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STATES.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        State state = STATES.get(player.m_20148_());
        if (state == null) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        long ticks = now - state.start;
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.BAKO) {
            restore(player);
            return;
        }
        Vec3 at = player.m_20182_();
        if (state.phase == BakoForm.FORMING && ticks == FormBubble.BURST) {
            // it bursts: the Bakotsu stands there, rears as its transform clip has it and roars
            ItoMoves.sound(player, at, BURST, 2.2F, 0.8F);
            ItoMoves.sound(player, at, ItsuServer.VANISH, 1.6F, 0.6F);
            ItoMoves.sound(player, at, ROAR, 3.0F, 1.0F);
            clip(player, BakoForm.TRANSFORM);
            ConquerorAura.mixed(player, at.m_82520_(0.0, 2.0, 0.0), 4.0, 10, -0.2);
        } else if (state.phase == BakoForm.UNFORMING && ticks == FormBubble.BURST) {
            ItoMoves.sound(player, at, BURST, 1.8F, 1.0F);
            ItoMoves.sound(player, at, ItsuServer.VANISH, 1.2F, 0.8F);
        }
        if (state.phase == BakoForm.FORMING && ticks >= BakoForm.FORM_TICKS) {
            enter(player, state, BakoForm.BAKO, now);
            state.clip = BakoForm.TRANSFORM;
            state.clipStart = now - (BakoForm.FORM_TICKS - FormBubble.BURST);
        } else if (state.phase == BakoForm.BAKO && FruitServer.inSea(player)) {
            enter(player, state, BakoForm.UNFORMING, now);
        } else if (state.phase == BakoForm.UNFORMING && ticks >= BakoForm.UNFORM_TICKS) {
            STATES.remove(player.m_20148_());
            RESTING.put(player.m_20148_(), now + REST);
            tell(player, BakoForm.HUMAN, 0);
        } else if (now % RESEND == 0) {
            tell(player, state.phase, (int) Math.min(Integer.MAX_VALUE, ticks));
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled()) {
            restore(player);
        }
    }

    /** Logging in: never its passives on a human (the server stopped with it out). */
    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            passives(player, false);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
            RESTING.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
        }
    }

    /** A player who starts seeing a Bakotsu sees it as it is, its clip with it. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            State state = STATES.get(target.m_20148_());
            if (state != null) {
                long now = target.m_9236_().m_46467_();
                int ticks = (int) Math.min(Integer.MAX_VALUE, now - state.start);
                com.hexhaki.piece.network.PieceNetwork.sendTo(viewer, new com.hexhaki.piece.network.S2CUoFx(PHASE, 0, target.m_19879_(),
                    target.m_20185_(), target.m_20186_(), target.m_20189_(), 0, 0, 0, state.phase, 0, 0, 0, ticks));
                if (state.clip >= 0 && now - state.clipStart < BakoForm.TICKS[state.clip]) {
                    com.hexhaki.piece.network.PieceNetwork.sendTo(viewer, new com.hexhaki.piece.network.S2CUoFx(CLIP, 0, target.m_19879_(),
                        target.m_20185_(), target.m_20186_(), target.m_20189_(), 0, 0, 0, state.clip, 0, 0, 0,
                        (int) (now - state.clipStart)));
                }
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        STATES.clear();
        RESTING.clear();
    }
}
