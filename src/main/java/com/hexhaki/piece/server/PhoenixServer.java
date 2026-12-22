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
import com.hexhaki.piece.phoenix.PhoenixRules;
import com.hexhaki.piece.style.FightSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Tori Tori no Mi's forms and passives on the server. A tap of Z turns the human into the half form and the half form back; Z held
 * ({@code PhoenixRules.Z_HOLD}) turns the human or the half form into the full phoenix, the Awakening, the last thing the fruit's
 * leveling unlocks; a tap of Z in the full phoenix turns it back into the human. Each change is timed by phoenix/PhoenixRules and every
 * client near is told each phase as it begins (S2CUoFx {@link #FORM}: id the phase, ticks into it) and draws it (client/phoenix/PhoenixFx).
 * <p>
 * The forms fly on the game's own creative flight, given back as it was when the form goes (server/FlightBack): the half form cannot walk,
 * so its flight is kept on every tick; the full phoenix may land and walk. The sea, death, leaving, a change of world or the fruit taken
 * end a form; a mark in the player's data gives a flight back after a crash. No fall counts in a form or just after it.
 * <p>
 * The regeneration: twenty seconds without a wound and the body burns with blue and yellow flame (S2CUoFx {@link #REGEN}) and is whole
 * again, in any form.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PhoenixServer {
    /** S2CUoFx: a form's phase (id) begun {@code ticks} ago, at the feet; bx 1: with the burst and the sound of the change. */
    public static final int FORM = 400;
    /** S2CUoFx: the regeneration's blue flames on the user's body (ticks how long). */
    public static final int REGEN = 401;
    /** Every client is told the phase again this often (ticks), for whoever comes near later. */
    public static final int RESEND = 40;
    /** The player data's mark: the flight is the phoenix's (cleared when it is given back). */
    static final String MARK = "HexPiecePhoenixFlight";

    static final class State {
        int phase;
        long since;
        boolean hadMayfly;
        float oldSpeed = 0.05F;
    }

    private static final Map<UUID, State> FORMS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> RESTING = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> SOFT = WorldMemory.of(new HashMap<>());
    /** When Z went down (its hold timed here: a tap acts as it is let go, a hold acts once it is long enough); [1] 1 once it acted. */
    private static final Map<UUID, long[]> Z_DOWN = WorldMemory.of(new HashMap<>());
    /** The regeneration: {last wound (tick), 1 once healed since}. */
    private static final Map<UUID, long[]> WOUNDS = WorldMemory.of(new HashMap<>());

    private PhoenixServer() {
    }

    /** The phase {@code player} is in (server side; HUMAN when none). */
    public static int phase(Player player) {
        State s = player == null ? null : FORMS.get(player.m_20148_());
        return s == null ? PhoenixRules.HUMAN : s.phase;
    }

    /** Whether {@code player} is in a form (the change into it and the way back included): server/Transformed.zoan asks. */
    public static boolean out(Player player) {
        return phase(player) != PhoenixRules.HUMAN;
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Ticks into the phase {@code player} is in. */
    static long ticks(ServerPlayer player) {
        State s = FORMS.get(player.m_20148_());
        return s == null ? 0 : now(player) - s.since;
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

    /** Z held long enough: the full phoenix, once. */
    static void held(ServerPlayer player) {
        long[] z = Z_DOWN.get(player.m_20148_());
        if (z != null && z[1] == 0 && now(player) - z[0] >= PhoenixRules.Z_HOLD) {
            z[1] = 1;
            form(player, true);
        }
    }

    /** Z: the next form as phoenix/PhoenixRules.form decides it; never in the middle of a change, never twice within FORM_REST. */
    public static void form(ServerPlayer player, boolean held) {
        long now = now(player);
        Long rest = RESTING.get(player.m_20148_());
        if (rest != null && now < rest || player.m_5833_()) {
            return;
        }
        int phase = phase(player);
        boolean unlocked = FruitData.unlocked(player, PhoenixKit.AWAKEN);
        switch (PhoenixRules.form(phase, held, unlocked)) {
            case PhoenixRules.TO_SEMI, PhoenixRules.TO_FULL -> {
                if (player.m_5803_() || player.m_20159_() || FruitServer.inSea(player)) {
                    return;
                }
                boolean full = PhoenixRules.form(phase, held, unlocked) == PhoenixRules.TO_FULL;
                enter(player, full ? PhoenixRules.FULL_IN : PhoenixRules.SEMI_IN, true);
            }
            case PhoenixRules.TO_HUMAN -> enter(player, PhoenixRules.full(phase) ? PhoenixRules.FULL_OUT : PhoenixRules.SEMI_OUT, true);
            case PhoenixRules.TO_LOCKED -> {
                player.m_5661_(net.minecraft.network.chat.Component.m_237113_("§7The Awakening is the last power the fruit unlocks."), true);
                return;
            }
            default -> {
                return;
            }
        }
        RESTING.put(player.m_20148_(), now + PhoenixRules.FORM_REST);
    }

    /** {@code player} into {@code phase} now: the moves under way dropped, the flight made the phase's, every client told. */
    static void enter(ServerPlayer player, int phase, boolean change) {
        PhoenixMoves.forget(player);
        State s = FORMS.get(player.m_20148_());
        if (phase == PhoenixRules.HUMAN) {
            FORMS.remove(player.m_20148_());
            if (s != null) {
                giveBack(player, s);
            }
            chestBack(player);
        } else {
            if (s == null) {
                s = new State();
                s.hadMayfly = FlightBack.own(player); // only a survival flight of the player's own is given back
                s.oldSpeed = player.m_150110_().m_35942_();
                FORMS.put(player.m_20148_(), s);
                player.getPersistentData().m_128379_(MARK, true);
            }
            s.phase = phase;
            s.since = now(player);
            fly(player, phase, true);
        }
        tell(player, phase, 0, change);
        if (change) {
            Vec3 feet = player.m_20182_();
            boolean going = phase == PhoenixRules.SEMI_IN || phase == PhoenixRules.FULL_IN;
            ItoMoves.sound(player, feet, going ? com.hexhaki.piece.OwnerSounds.TORI_TRANSFORM : com.hexhaki.piece.OwnerSounds.TORI_DETRANSFORM,
                1.0F, phase == PhoenixRules.SEMI_IN ? 1.15F : 1.0F);
            if (going) {
                ItoMoves.sound(player, feet, FightSounds.FLAME_IGNITE, 0.9F, phase == PhoenixRules.FULL_IN ? 0.7F : 0.95F);
                ItoMoves.lightning(player, feet.m_82520_(0.0, 1.2, 0.0)); // the Conqueror's lightning off the change (Haki, Ryou)
            }
        }
    }

    static void tell(ServerPlayer player, int phase, int ticks, boolean change) {
        Vec3 feet = player.m_20182_();
        PieceNetwork.around(player, new S2CUoFx(FORM, phase, player.m_19879_(), feet.f_82479_, feet.f_82480_, feet.f_82481_, 0, 0, 0,
            change ? 1 : 0, 0, 0, 0, ticks));
    }

    /** Back to the human at once (the fruit gone, death, leaving, a change of world); {@code puff}: seen and heard. */
    public static void restore(ServerPlayer player, boolean puff) {
        State s = FORMS.get(player.m_20148_());
        if (s == null) {
            if (player.getPersistentData().m_128471_(MARK)) {
                giveBack(player, new State()); // a flight left over from a crash
            }
            return;
        }
        RESTING.put(player.m_20148_(), now(player) + PhoenixRules.FORM_REST);
        enter(player, PhoenixRules.HUMAN, puff);
    }

    /** The form's flight: allowed, at the form's speed; the half form always flying, the full phoenix taking off as it comes. */
    static void fly(ServerPlayer player, int phase, boolean begin) {
        Abilities abilities = player.m_150110_();
        float speed = PhoenixRules.full(phase) ? PhoenixRules.FULL_FLY : PhoenixRules.SEMI_FLY;
        boolean changed = !abilities.f_35936_ || abilities.m_35942_() != speed;
        abilities.f_35936_ = true;
        abilities.m_35943_(speed);
        boolean forced = PhoenixRules.semi(phase) && phase != PhoenixRules.SEMI_OUT || begin && phase == PhoenixRules.FULL_IN;
        if (forced && !abilities.f_35935_) {
            abilities.f_35935_ = true;
            changed = true;
        }
        if (changed) {
            player.m_6885_();
        }
    }

    /** The flight as it was before (a creative or spectator player keeps it), and no fall counted after it. */
    static void giveBack(ServerPlayer player, State state) {
        FlightBack.giveBack(player, state.hadMayfly, state.oldSpeed);
        player.getPersistentData().m_128473_(MARK);
        SOFT.put(player.m_20148_(), now(player) + PhoenixRules.SOFT_LANDING);
    }

    /** Where the chestplate the half form took off is kept (the player's saved data: never lost to a crash or a logout). */
    static final String CHEST = "hexpiece.phoenix_chest";

    /**
     * The half form wears no chestplate (the arms are the wings): the one on is taken off and kept for the player, and one put on while
     * the form is out goes to the inventory (or the ground) instead.
     */
    static void chestOff(ServerPlayer player) {
        net.minecraft.world.item.ItemStack worn = player.m_6844_(net.minecraft.world.entity.EquipmentSlot.CHEST);
        if (worn.m_41619_()) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        player.m_8061_(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.f_41583_);
        if (!data.m_128441_(CHEST)) {
            data.m_128365_(CHEST, worn.m_41739_(new CompoundTag()));
        } else if (!player.m_150109_().m_36054_(worn)) {
            player.m_36176_(worn, false);
        }
    }

    /** The chestplate kept back on when the half form is over (into the inventory, or the ground, if another is on by then). */
    static void chestBack(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.m_128441_(CHEST)) {
            return;
        }
        net.minecraft.world.item.ItemStack kept = net.minecraft.world.item.ItemStack.m_41712_(data.m_128469_(CHEST));
        data.m_128473_(CHEST);
        if (kept.m_41619_()) {
            return;
        }
        if (player.m_6844_(net.minecraft.world.entity.EquipmentSlot.CHEST).m_41619_()) {
            player.m_8061_(net.minecraft.world.entity.EquipmentSlot.CHEST, kept);
        } else if (!player.m_150109_().m_36054_(kept)) {
            player.m_36176_(kept, false);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        regen(player);
        State s = FORMS.get(player.m_20148_());
        if (s == null) {
            held(player);
            PhoenixMoves.tick(player);
            return;
        }
        if (!player.m_6084_() || FruitData.fruit(player) != Fruit.TORI || player.m_5803_() || player.m_20159_()) {
            restore(player, player.m_6084_());
            return;
        }
        if (FruitServer.inSea(player) && s.phase != PhoenixRules.SEMI_OUT && s.phase != PhoenixRules.FULL_OUT) {
            enter(player, PhoenixRules.full(s.phase) ? PhoenixRules.FULL_OUT : PhoenixRules.SEMI_OUT, true); // the sea takes the form
            RESTING.put(player.m_20148_(), now(player) + PhoenixRules.FORM_REST);
            return;
        }
        player.f_19789_ = 0.0F;
        if (PhoenixRules.semi(s.phase) && s.phase != PhoenixRules.SEMI_OUT) {
            chestOff(player); // the arms are the wings: no chestplate on them
        }
        long ticks = now(player) - s.since;
        int length = PhoenixRules.length(s.phase);
        if (length > 0 && ticks >= length) {
            int next = PhoenixRules.next(s.phase);
            if (next == PhoenixRules.HUMAN) {
                RESTING.put(player.m_20148_(), now(player) + PhoenixRules.FORM_REST);
            }
            enter(player, next, false);
            if (next == PhoenixRules.HUMAN) {
                held(player);
                PhoenixMoves.tick(player);
                return;
            }
        } else {
            fly(player, s.phase, false); // something else took the flight (a game mode changed): the form's again
            if (now(player) % RESEND == 0) {
                tell(player, s.phase, (int) Math.min(Integer.MAX_VALUE, ticks), false);
            }
        }
        held(player);
        PhoenixMoves.tick(player);
    }

    // ------------------------------------------------------------------------------------------------------ the regeneration

    /** Majestic Kick's cutscene is between its kicker and its target: nobody else's blow reaches either through it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void filmed(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        net.minecraft.world.entity.LivingEntity body = event.getEntity();
        if (!body.m_9236_().f_46443_ && !event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_) && PhoenixMoves.filmed(body)) {
            event.setCanceled(true);
        }
    }

    /** A wound on a Phoenix eater: its twenty seconds start again. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void wounded(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled() && event.getAmount() > 0.0F
            && FruitData.fruit(player) == Fruit.TORI) {
            WOUNDS.put(player.m_20148_(), new long[] {now(player), 0});
        }
    }

    /** Twenty seconds without a wound: the body burns blue and yellow and is whole again (once until the next wound). */
    static void regen(ServerPlayer player) {
        long[] w = WOUNDS.get(player.m_20148_());
        if (w == null || !player.m_6084_() || FruitData.fruit(player) != Fruit.TORI) {
            return;
        }
        long now = now(player);
        if (!PhoenixRules.regenDue(now, w[0], player.m_21223_(), player.m_21233_(), w[1] != 0)) {
            if (now - w[0] > PhoenixRules.REGEN_AFTER * 4L) {
                WOUNDS.remove(player.m_20148_()); // long healed: forgotten
            }
            return;
        }
        w[1] = 1;
        player.m_21153_(player.m_21233_());
        Vec3 feet = player.m_20182_();
        PieceNetwork.around(player, new S2CUoFx(REGEN, 0, player.m_19879_(), feet.f_82479_, feet.f_82480_, feet.f_82481_, 0, 0, 0, 0, 0, 0,
            0, PhoenixRules.REGEN_BURN));
        ItoMoves.sound(player, feet, FightSounds.FLAME_IGNITE, 0.8F, 1.25F);
        ItoMoves.sound(player, feet, FightSounds.FLAME_WHOOSH, 0.6F, 1.1F);
    }

    // ------------------------------------------------------------------------------------------------------ the game's events

    /** No fall damage in a form or just after it. */
    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Long until = SOFT.get(player.m_20148_());
            if (FORMS.containsKey(player.m_20148_()) || until != null && now(player) < until) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
            WOUNDS.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CompoundTag data = player.getPersistentData();
            if (data.m_128471_(MARK)) {
                restore(player, false); // the server stopped with a form out (a crash): its flight is not the player's
            }
            chestBack(player); // a chestplate the half form kept when the server stopped

        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
            RESTING.remove(player.m_20148_());
            SOFT.remove(player.m_20148_());
            Z_DOWN.remove(player.m_20148_());
            WOUNDS.remove(player.m_20148_());
            PhoenixMoves.gone(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player, false);
        }
    }

    /** A player who starts seeing someone in a form sees it too, as far into its phase as it is. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            State s = FORMS.get(target.m_20148_());
            if (s != null) {
                int ticks = (int) Math.min(Integer.MAX_VALUE, now(target) - s.since);
                PieceNetwork.sendTo(viewer, new S2CUoFx(FORM, s.phase, target.m_19879_(), target.m_20185_(), target.m_20186_(), target.m_20189_(),
                    0, 0, 0, 0, 0, 0, 0, ticks));
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        FORMS.clear();
        RESTING.clear();
        SOFT.clear();
        Z_DOWN.clear();
        WOUNDS.clear();
        PhoenixMoves.clear();
    }
}
