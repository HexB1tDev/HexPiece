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
import com.hexhaki.piece.itsumade.ItsuForm;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.9.4 (the owner: "New Fruit ... Rarity: Mythical Type: Zoan ... Moves: Only the transformation for now. Z - Transforms (DIsturbing
 * progressive transformation)"; "Fruit "????" Renamed to "Itsumade""): the Itsumade form on the server, as the phoenix's
 * (server/PhoenixServer): Z turns the human into the Itsumade (ItsuForm.FORMING, then ITSU) and back (UNFORMING); a press while it changes
 * is ignored; after turning back no new form for {@link #REST}. Its flight is the game's creative flight at {@link #FLY_SPEED}, handed
 * back as it was when the form goes, never left with the player (leaving, death, a change of world, the server stopping, a crash: the
 * mark in the player's data). No fall is counted while it is out or just after. The sea turns it back.
 * <p>
 * Every client is told its phase (S2CUoFx {@link #PHASE}: bx the phase, ticks how long it has been in it), again every {@link #RESEND}
 * ticks for whoever comes near later.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ItsuServer {
    /** The Itsumade's messages (client/itsumade/ItsuFx: 440 to 459). */
    public static final int PHASE = 440;
    /** Creative flight is 0.05 (sprinting doubles it): the Itsumade, a heavy monster, a little faster still. */
    public static final float FLY_SPEED = 0.06F;
    /** After the Itsumade goes, no new one for this long (ticks); no fall damage for this long. */
    public static final int REST = 60;
    static final int SOFT_LANDING = 200;
    public static final int RESEND = 40;
    /** The player data's mark: the flight is the Itsumade's (cleared when it is given back). */
    static final String MARK = "HexPieceItsuFlight";

    /**
     * The change's sounds (5.8.8: the black bubble, FormBubble): the ticks the bones crack inside the closed bubble at each of its
     * heaves, both ways; its fire catching as it bursts.
     */
    public static final long[] CRACKS = {FormBubble.GROW, FormBubble.GROW + 4, FormBubble.GROW + 8};
    public static final long[] CRACKS_BACK = CRACKS;
    /** 3.9.6: its bones cracking (recorded cracks: tools/itsumade_sounds.py). */
    public static final String CRACK = "piece.itsu.crack";
    /**
     * After 4.8.2 (the owner: "the sounds are a little shitty"; of the dragon's roar: "I don't want that roar anywhere near me again"):
     * its fire catching, its fire bursting off it going back (tools/itsumade_sounds.py: CC0 recordings; the cracks real bones breaking
     * too). 4.8.3 (the owner: "disturbing sounds like someone without any air in their lungs ... remove this shit ASAP"): the scream
     * and the Yokai Beam's screech, both voices, gone; nothing of the Itsumade's sounds is a voice.
     */
    public static final String IGNITE = "piece.itsu.ignite";
    public static final String DOUSE = "piece.itsu.douse";
    /** The tick of the change its fire catches (the bubble's burst: ItsuForm.change lights it from there). */
    static final long IGNITE_AT = FormBubble.BURST;
    /** 3.9.7: the passive's vanishing (server/ItsuPassive). */
    public static final String VANISH = "piece.itsu.vanish";
    /** 3.9.8: Gorosei Stare's glare and its throw (server/ItsuSaint). */
    public static final String STARE = "piece.itsu.stare";
    public static final String THROWN = "piece.itsu.thrown";
    /** 3.9.9: Hellish Teleport (server/ItsuGates): the menu, a gate bound and cleared, the pentagrams forming and humming, the blast up, the landing. */
    public static final String GATE_MENU = "piece.itsu.gate_menu";
    public static final String GATE_BIND = "piece.itsu.gate_bind";
    public static final String GATE_CLEAR = "piece.itsu.gate_clear";
    public static final String GATE_FORM = "piece.itsu.gate_form";
    public static final String GATE_HUM = "piece.itsu.gate_hum";
    public static final String GATE_GO = "piece.itsu.gate_go";
    public static final String GATE_LAND = "piece.itsu.gate_land";
    /** 5.8.7 (the owner's labelled sounds: "ItsumadeRoar"): its roar as its change ends and it stands as the Itsumade (tools/boss_sounds.py). */
    public static final String ROAR = "piece.itsu.roar";
    public static final String[] SOUNDS = {CRACK, IGNITE, DOUSE, VANISH, STARE, THROWN, GATE_MENU, GATE_BIND, GATE_CLEAR, GATE_FORM, GATE_HUM, GATE_GO,
        GATE_LAND, ROAR};
    /** 3.9.7: S2CUoFx kinds: black smoke the height bx of a body at the point (the passive's vanishing and its standing again). */
    public static final int SMOKE = 441;

    static boolean contains(long[] ticks, long t) {
        for (long k : ticks) {
            if (k == t) {
                return true;
            }
        }
        return false;
    }

    static final class State {
        int phase = ItsuForm.HUMAN;
        long start;
        boolean hadMayfly;
        float oldSpeed = 0.05F;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final Map<UUID, Long> RESTING = new HashMap<>();
    private static final Map<UUID, Long> SOFT = new HashMap<>();

    private ItsuServer() {
    }

    /** The player's form now. */
    public static int phase(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state == null ? ItsuForm.HUMAN : state.phase;
    }

    /** Z: the human becomes the Itsumade, the Itsumade the human; not while it changes. */
    public static void toggle(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        int phase = state == null ? ItsuForm.HUMAN : state.phase;
        long now = player.m_9236_().m_46467_();
        if (phase == ItsuForm.HUMAN) {
            Long rest = RESTING.get(player.m_20148_());
            if (rest != null && now < rest && !OpMode.on(player) || player.m_5833_() || FruitServer.inSea(player)) {
                return;
            }
            State fresh = new State();
            Abilities abilities = player.m_150110_();
            fresh.hadMayfly = FlightBack.own(player); // 5.3.3: only a survival flight of their own
            fresh.oldSpeed = abilities.m_35942_();
            STATES.put(player.m_20148_(), fresh);
            player.getPersistentData().m_128379_(MARK, true);
            enter(player, fresh, ItsuForm.FORMING, now);
            fly(player);
            ItoMoves.sound(player, player.m_20182_(), BakoServer.BUBBLE, 1.6F, 0.9F);
        } else if (phase == ItsuForm.ITSU) {
            enter(player, state, ItsuForm.UNFORMING, now);
            ItoMoves.sound(player, player.m_20182_(), BakoServer.BUBBLE, 1.8F, 0.75F);
            ItoMoves.sound(player, player.m_20182_(), DOUSE, 1.8F, 0.75F);
        }
    }

    /** The sea (or the fruit taken from the player while it is out): the Itsumade goes back as it does on Z. */
    public static void revert(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        if (state != null && state.phase == ItsuForm.ITSU) {
            enter(player, state, ItsuForm.UNFORMING, player.m_9236_().m_46467_());
        }
    }

    /** At once, without the way back (the fruit gone, death, leaving): the human, the flight given back. */
    public static void restore(ServerPlayer player) {
        State state = STATES.remove(player.m_20148_());
        if (state != null) {
            giveBack(player, state);
            tell(player, ItsuForm.HUMAN, 0);
        } else if (player.getPersistentData().m_128471_(MARK)) {
            giveBack(player, new State());
        }
    }

    static void enter(ServerPlayer player, State state, int phase, long now) {
        state.phase = phase;
        state.start = now;
        tell(player, phase, 0);
        // the human convulsing as the creature tears out of it, and drawn back in (tools/itsu_anims.py)
        if (phase == ItsuForm.FORMING) {
            ItoMoves.animate(player, "itsu_form");
        } else if (phase == ItsuForm.UNFORMING) {
            ItoMoves.animate(player, "itsu_unform");
        }
    }

    static void tell(ServerPlayer player, int phase, int ticks) {
        ItoMoves.fx(player, PHASE, 0, player.m_20182_(), Vec3.f_82478_, phase, 0, 0, ticks);
    }

    /** The Itsumade's flight: allowed, on, at its speed. */
    static void fly(ServerPlayer player) {
        Abilities abilities = player.m_150110_();
        boolean changed = !abilities.f_35936_ || abilities.m_35942_() != FLY_SPEED;
        abilities.f_35936_ = true;
        abilities.m_35943_(FLY_SPEED);
        if (!abilities.f_35935_) {
            abilities.f_35935_ = true;
            changed = true;
        }
        if (changed) {
            player.m_6885_();
        }
    }

    /** The flight as it was before (a creative or spectator player keeps it), and no fall counted after it. */
    static void giveBack(ServerPlayer player, State state) {
        FlightBack.giveBack(player, state.hadMayfly, state.oldSpeed); // 5.3.3: survival drops, whatever it was before
        player.getPersistentData().m_128473_(MARK);
        long now = player.m_9236_().m_46467_();
        RESTING.put(player.m_20148_(), now + REST);
        SOFT.put(player.m_20148_(), now + SOFT_LANDING);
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
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.ITSU) {
            restore(player);
            return;
        }
        player.f_19789_ = 0.0F;
        Abilities abilities = player.m_150110_();
        if (!abilities.f_35936_ || abilities.m_35942_() != FLY_SPEED) {
            // something else took the flight (a game mode change): the Itsumade's again
            abilities.f_35936_ = true;
            abilities.m_35943_(FLY_SPEED);
            player.m_6885_();
        }
        // the change heard: bones cracking with each lurch, its fire catching, the bones again going back (4.8.3: no scream)
        if (state.phase == ItsuForm.FORMING && contains(CRACKS, ticks)) {
            ItoMoves.sound(player, player.m_20182_(), CRACK, 1.3F, 0.55F + 0.04F * (ticks % 7));
        } else if (state.phase == ItsuForm.FORMING && ticks == IGNITE_AT) {
            ItoMoves.sound(player, player.m_20182_(), IGNITE, 2.2F, 0.8F);
            ItoMoves.sound(player, player.m_20182_(), BakoServer.BURST, 2.0F, 0.8F);
        } else if (state.phase == ItsuForm.UNFORMING && contains(CRACKS_BACK, ticks)) {
            ItoMoves.sound(player, player.m_20182_(), CRACK, 1.2F, 0.65F + 0.05F * (ticks % 5));
        } else if (state.phase == ItsuForm.UNFORMING && ticks == FormBubble.BURST) {
            ItoMoves.sound(player, player.m_20182_(), BakoServer.BURST, 1.8F, 1.0F);
        }
        if (state.phase == ItsuForm.FORMING && ticks >= ItsuForm.FORM_TICKS) {
            enter(player, state, ItsuForm.ITSU, now);
            ItoMoves.sound(player, player.m_20182_(), ROAR, 3.0F, 1.0F);
        } else if (state.phase == ItsuForm.ITSU && FruitServer.inSea(player)) {
            enter(player, state, ItsuForm.UNFORMING, now);
        } else if (state.phase == ItsuForm.UNFORMING && ticks >= ItsuForm.UNFORM_TICKS) {
            STATES.remove(player.m_20148_());
            giveBack(player, state);
            tell(player, ItsuForm.HUMAN, 0);
        } else if (now % RESEND == 0) {
            tell(player, state.phase, (int) Math.min(Integer.MAX_VALUE, ticks));
        }
    }

    /** No fall damage while the Itsumade is out or just after it. */
    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Long until = SOFT.get(player.m_20148_());
            if (STATES.containsKey(player.m_20148_()) || until != null && player.m_9236_().m_46467_() < until) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CompoundTag data = player.getPersistentData();
            if (data.m_128471_(MARK)) {
                // the server stopped with the Itsumade out (a crash): its flight is not the player's
                restore(player);
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
            RESTING.remove(player.m_20148_());
            SOFT.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
        }
    }

    /** A player who starts seeing an Itsumade sees it as it is. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            State state = STATES.get(target.m_20148_());
            if (state != null) {
                int ticks = (int) Math.min(Integer.MAX_VALUE, target.m_9236_().m_46467_() - state.start);
                com.hexhaki.piece.network.PieceNetwork.sendTo(viewer, new com.hexhaki.piece.network.S2CUoFx(PHASE, 0, target.m_19879_(),
                    target.m_20185_(), target.m_20186_(), target.m_20189_(), 0, 0, 0, state.phase, 0, 0, 0, ticks));
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        STATES.clear();
        RESTING.clear();
        SOFT.clear();
    }
}
