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
import com.hexhaki.piece.sandworm.WormForm;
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
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The SandWorm's form on the server, as the Bakotsu's (server/BakoServer): Z turns the human into the SandWorm (WormForm.FORMING,
 * then WORM) and back (UNFORMING), each way inside the black bubble (FormBubble: the summoning circle under it, the film closing, its
 * burst); a press while it changes is ignored; after turning back no new form for {@link #REST}. It stands still while the bubble holds
 * it. In its form (its passives): a little faster than the player's own pace, a block stepped over, 90% of every knockback taken away
 * and a hide as hard as armour ("Sand-Hardened Hide"); never left on the player (leaving, death, a change of world, the server
 * stopping: logging back in clears them). Under the ground (the Sand Dive, server/WormMoves) it runs at three times a player's pace.
 * The sea turns it back. Every client is told its phase ({@link #PHASE}) and each move's clip ({@link #CLIP}), again every
 * {@link #RESEND} ticks for whoever comes near later.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WormServer {
    /** The SandWorm's messages (client/sandworm/WormFx: 640 to 679): its phase (bx, ticks in it), a clip of its (bx, ticks into it). */
    public static final int PHASE = 640;
    public static final int CLIP = 641;
    public static final int REST = 60;
    public static final int RESEND = 40;
    /** Its passives' modifiers (fixed ids, so the same ones are found and taken off). */
    static final UUID SPEED_ID = UUID.fromString("b3e71c0a-5d29-4f86-8e14-7a62c9d0f531");
    static final UUID STEP_ID = UUID.fromString("6d0f2a85-c917-4b3e-a548-e21b7f93c06d");
    static final UUID HEAVY_ID = UUID.fromString("2a9c5e17-f06b-4d38-9b72-c84e1d3a65f0");
    static final UUID HIDE_ID = UUID.fromString("e5148b2f-73ad-4c09-b6e1-0f9d2c7a84b3");
    static final UUID DIG_ID = UUID.fromString("71c8d4e0-9a3f-4b52-8d6e-3b05f1a297c4");
    /**
     * 20% over the player's own speed (0.1), two blocks more to stride over for its size (1.6 more: 2.2), 90% of knockback resisted,
     * 8 points of armour; under the ground, three times the player's own speed (0.12 + 0.18 = 0.3).
     */
    public static final double SPEED = 0.02;
    static final double STEP = 1.6;
    static final double HEAVY = 0.9;
    static final double HIDE = 8.0;
    static final double DIG = 0.18;
    /** Its roar, the ground breaking under it and its coming out of it, its bite, the suction, its shockwave, its slither, its tail, the ground cracking. */
    public static final String ROAR = "piece.worm.roar";
    public static final String DIG_SOUND = "piece.worm.dig";
    public static final String EMERGE = "piece.worm.emerge";
    public static final String BITE = "piece.worm.bite";
    public static final String SUCK = "piece.worm.suck";
    public static final String BOOM = "piece.worm.boom";
    public static final String SLITHER = "piece.worm.slither";
    public static final String LASH = "piece.worm.lash";
    public static final String CRACK_SOUND = "piece.worm.crack";
    public static final String[] SOUNDS = {ROAR, DIG_SOUND, EMERGE, BITE, SUCK, BOOM, SLITHER, LASH, CRACK_SOUND};

    static final class State {
        int phase = WormForm.HUMAN;
        long start;
        int clip = -1;
        long clipStart;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final Map<UUID, Long> RESTING = new HashMap<>();

    private WormServer() {
    }

    /** The player's form now. */
    public static int phase(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state == null ? WormForm.HUMAN : state.phase;
    }

    /** Whether the player is the SandWorm now (not while it changes). */
    public static boolean inForm(ServerPlayer player) {
        return phase(player) == WormForm.WORM;
    }

    /** Z: the human becomes the SandWorm, the SandWorm the human; not while it changes. */
    public static void toggle(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        int phase = state == null ? WormForm.HUMAN : state.phase;
        long now = player.m_9236_().m_46467_();
        if (phase == WormForm.HUMAN) {
            Long rest = RESTING.get(player.m_20148_());
            if (rest != null && now < rest && !OpMode.on(player) || player.m_5833_() || FruitServer.inSea(player)) {
                return;
            }
            State fresh = new State();
            STATES.put(player.m_20148_(), fresh);
            enter(player, fresh, WormForm.FORMING, now);
        } else if (phase == WormForm.WORM) {
            enter(player, state, WormForm.UNFORMING, now);
        }
    }

    /** The sea (or the fruit taken while it is out): it goes back as it does on Z. */
    public static void revert(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        if (state != null && state.phase == WormForm.WORM) {
            enter(player, state, WormForm.UNFORMING, player.m_9236_().m_46467_());
        }
    }

    /** At once, without the way back (the fruit gone, death, leaving): the human, its passives taken off. */
    public static void restore(ServerPlayer player) {
        State state = STATES.remove(player.m_20148_());
        passives(player, false);
        if (state != null) {
            tell(player, WormForm.HUMAN, 0);
            RESTING.put(player.m_20148_(), player.m_9236_().m_46467_() + REST);
        }
    }

    static void enter(ServerPlayer player, State state, int phase, long now) {
        state.phase = phase;
        state.start = now;
        state.clip = -1;
        tell(player, phase, 0);
        Vec3 at = player.m_20182_();
        if (phase == WormForm.FORMING) {
            // the Awakening: the arms swung out as the circle opens and the film closes (the Bakotsu's own, tools/bako_anims.py)
            ItoMoves.animate(player, "bako_awaken");
            ItoMoves.sound(player, at, ItsuServer.GATE_FORM, 1.4F, 0.7F);
            ItoMoves.sound(player, at, BakoServer.BUBBLE, 1.6F, 0.8F);
            BakoMoves.circle(player, at, WormForm.BUBBLE + 1.5, FormBubble.TICKS + 10);
            hold(player, FormBubble.BURST);
        } else if (phase == WormForm.UNFORMING) {
            passives(player, false);
            clip(player, WormForm.MOUTH_OPEN);
            ItoMoves.sound(player, at, BakoServer.BUBBLE, 1.8F, 0.65F);
            hold(player, FormBubble.BURST);
        } else if (phase == WormForm.WORM) {
            passives(player, true);
        }
    }

    /** The bubble holds the body still until it bursts (the game's own slowness, unseen). */
    static void hold(ServerPlayer player, int ticks) {
        player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, ticks, 9, false, false, false));
    }

    /** Its passives on or off. */
    static void passives(ServerPlayer player, boolean on) {
        ProgressServer.modifier(player, Attributes.f_22279_, SPEED_ID, "HexPiece SandWorm pace", on ? SPEED : 0.0);
        ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STEP_ID, "HexPiece SandWorm stride",
            on ? STEP : 0.0);
        ProgressServer.modifier(player, Attributes.f_22278_, HEAVY_ID, "HexPiece SandWorm weight", on ? HEAVY : 0.0);
        ProgressServer.modifier(player, Attributes.f_22284_, HIDE_ID, "HexPiece SandWorm hide", on ? HIDE : 0.0);
        if (!on) {
            digging(player, false);
        }
    }

    /** Its pace under the ground (the Sand Dive) on or off. */
    static void digging(ServerPlayer player, boolean on) {
        ProgressServer.modifier(player, Attributes.f_22279_, DIG_ID, "HexPiece SandWorm burrowing", on ? DIG : 0.0);
    }

    static void tell(ServerPlayer player, int phase, int ticks) {
        ItoMoves.fx(player, PHASE, 0, player.m_20182_(), Vec3.f_82478_, phase, 0, 0, ticks);
    }

    /** One of its clips (WormForm.CLIPS) played on every client from now (its moves', server/WormMoves). */
    public static void clip(ServerPlayer player, int clip) {
        clip(player, clip, 0);
    }

    /** As {@link #clip(ServerPlayer, int)}, started {@code from} ticks into it (a quicker wind-up: its slow opening skipped). */
    public static void clip(ServerPlayer player, int clip, int from) {
        State state = STATES.get(player.m_20148_());
        if (state != null) {
            state.clip = clip;
            state.clipStart = player.m_9236_().m_46467_() - from;
        }
        ItoMoves.fx(player, CLIP, 0, player.m_20182_(), Vec3.f_82478_, clip, 0, 0, from);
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
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.WORM) {
            restore(player);
            return;
        }
        Vec3 at = player.m_20182_();
        if (state.phase == WormForm.FORMING && ticks == FormBubble.BURST) {
            // it bursts: the SandWorm rears up out of it as its rising clip has it and roars
            ItoMoves.sound(player, at, BakoServer.BURST, 2.2F, 0.7F);
            ItoMoves.sound(player, at, ItsuServer.VANISH, 1.6F, 0.5F);
            ItoMoves.sound(player, at, ROAR, 3.0F, 0.9F);
            clip(player, WormForm.RISE);
            ConquerorAura.mixed(player, at.m_82520_(0.0, 2.0, 0.0), 4.0, 10, -0.2);
        } else if (state.phase == WormForm.UNFORMING && ticks == FormBubble.BURST) {
            ItoMoves.sound(player, at, BakoServer.BURST, 1.8F, 0.9F);
            ItoMoves.sound(player, at, ItsuServer.VANISH, 1.2F, 0.8F);
        }
        if (state.phase == WormForm.FORMING && ticks >= WormForm.FORM_TICKS) {
            enter(player, state, WormForm.WORM, now);
            state.clip = WormForm.RISE;
            state.clipStart = now - (WormForm.FORM_TICKS - FormBubble.BURST);
        } else if (state.phase == WormForm.WORM && FruitServer.inSea(player)) {
            enter(player, state, WormForm.UNFORMING, now);
        } else if (state.phase == WormForm.UNFORMING && ticks >= WormForm.UNFORM_TICKS) {
            STATES.remove(player.m_20148_());
            RESTING.put(player.m_20148_(), now + REST);
            tell(player, WormForm.HUMAN, 0);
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

    /** A player who starts seeing a SandWorm sees it as it is, its clip with it. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            State state = STATES.get(target.m_20148_());
            if (state != null) {
                long now = target.m_9236_().m_46467_();
                int ticks = (int) Math.min(Integer.MAX_VALUE, now - state.start);
                com.hexhaki.piece.network.PieceNetwork.sendTo(viewer, new com.hexhaki.piece.network.S2CUoFx(PHASE, 0, target.m_19879_(),
                    target.m_20185_(), target.m_20186_(), target.m_20189_(), 0, 0, 0, state.phase, 0, 0, 0, ticks));
                if (state.clip >= 0 && (WormForm.held(state.clip) || now - state.clipStart < WormForm.TICKS[state.clip])) {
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
