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

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.clash.ClashBlows;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CStance;
import com.hexhaki.piece.network.S2CStyleFx;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.Slot;
import com.hexhaki.piece.style.StyleCombo;
import com.hexhaki.piece.style.StyleMove;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: a player's fighting style on the server. Presses come from the client ({@code C2SStyleAction}); the server decides: the string
 * ({@link StyleCombo}), the right click and the specials (each on its cooldown, a special only once the style's mastery opens it), and
 * drives the move tick by tick: the animation every client plays (the original's own animation packet), the user carried
 * ({@link StyleCombat#carry}), every blow landed on its tick ({@link StyleCombat#land}), Iron Body's guard and the Shark Skin Counter.
 * Blows that land raise the style's mastery; beating someone of the other side raises a pirate's bounty or a marine's honor.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class StyleServer {
    static final class State {
        StyleMove move;
        long start;
        StyleMove lastString;
        long lastStringStart;
        long queuedAt = -1;
        /** The heavy blow or a special pressed while a string blow landed, thrown at {@link #queuedMoveAt} (its cancel tick). */
        StyleMove queuedMove;
        long queuedMoveAt = -1;
        /** 2.1.2: combat mode (R): the style's moves only come out while it is on; its stance is held meanwhile. */
        boolean combat;
        final Map<StyleMove, Long> ready = new EnumMap<>(StyleMove.class);
        final Set<Integer> struck = new HashSet<>();
        /** 6.0.6: the tick of the blow the user is stepping into (server/Blows.close), stopped as it lands; -1 none. */
        int closing = -1;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private StyleServer() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), id -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** 2.1.4: is {@code player} in combat mode (R)? */
    public static boolean inCombat(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state != null && state.combat;
    }

    /** True while {@code player} is in a style move (the client's M1 does nothing else then). */
    public static boolean busy(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        return state != null && state.move != null;
    }

    /** 2.1.2: who holds which stance, for every client that sees {@code player} ({@code client/StanceLayer} plays it). */
    static S2CStance stance(ServerPlayer player, FightingStyle style) {
        return new S2CStance(player.m_19879_(), style == null ? -1 : style.ordinal());
    }

    /**
     * 2.1.2: combat mode on or off: the style's stance taken (or dropped) where everyone sees it, the player told on the action bar.
     * The stance is the clients' to hold ({@code client/StanceLayer}: a layer under every move), so nothing here re-plays it.
     */
    public static void combat(ServerPlayer player, boolean on) {
        PieceProfile profile = ProfileServer.of(player);
        if (on && (!profile.chosen() || !profile.style().choice() || !profile.style().armed())) {
            return;
        }
        // 3.7.7: a Zoan transformation keeps its user in fruit mode: no style while transformed (server/Transformed.zoan)
        if (on && Transformed.zoan(player)) {
            return;
        }
        State state = state(player);
        if (state.combat == on) {
            return;
        }
        state.combat = on;
        if (!on) {
            IronFist.forget(player); // 3.5.8: a held cannonball let go of, the air given back
            SixPowers.forget(player);
            BlackLeg.forget(player);
        }
        if (!on) {
            interrupt(player, state);
            SwordServer.stop(player);
        }
        PieceNetwork.around(player, stance(player, on ? profile.style() : null));
        // 4.2.2: no word here (combat mode now comes on by itself at every login and respawn: client/CombatMode says it on R's swap)
    }

    /** 3.5.8: an Iron Fist key let go (Meteor Fist's hold) or N (Galaxy Impact): {@code code} as C2SStyleAction carries it. */
    public static void ironInput(ServerPlayer player, int code) {
        PieceProfile profile = ProfileServer.of(player);
        if (!profile.chosen() || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        if (profile.style() == FightingStyle.SIX_POWERS) {
            SixPowers.input(player, code); // Moon Walk's steps (in or out of combat mode) and Storm Leg's key let go
            return;
        }
        if (profile.style() == FightingStyle.BLACK_LEG) {
            if (code >= SixPowers.GEPPO_KEY) {
                SixPowers.stride(player, code - SixPowers.GEPPO_KEY); // Sky Walk's strides up the air (in or out of combat mode)
            } else if (code == IronFist.N_KEY && inCombat(player)) {
                BlackLeg.toggle(player); // Diable Jambe: the leg set alight, or put out
            }
            return;
        }
        if (profile.style() != FightingStyle.BRAWLER) {
            return;
        }
        State state = state(player);
        if (!state.combat && code < IronFist.RELEASE) {
            return;
        }
        IronFist.press(player, code);
    }

    public static void press(ServerPlayer player, Slot slot) {
        PieceProfile profile = ProfileServer.of(player);
        FightingStyle style = profile.style();
        if (style.sword()) {
            if (slot.string()) {
                SwordServer.input(player, com.hexhaki.piece.network.C2SSword.PRESS);
            }
            return; // 2.1.4: the Swordsman's moves are the sword's (SwordServer)
        }
        if (!player.m_6084_() || player.m_5833_() || !player.m_21205_().m_41619_()) {
            return;
        }
        if (!profile.chosen() || !style.choice()) {
            return;
        }
        State state = state(player);
        if (!state.combat) {
            return;
        }
        long now = now(player);
        if (Clashes.staggered(player, now)) {
            return; // 2.3.6: knocked back by a clash, nothing thrown until it has passed
        }
        if (style == FightingStyle.BRAWLER) {
            IronFist.press(player, slot.ordinal()); // 3.5.8: Garp's Iron Fist is its own (server/IronFist)
            return;
        }
        if (style == FightingStyle.SIX_POWERS && SixPowers.busy(player)) {
            return; // breakdancing for Storm Leg, or sweeping the leg: nothing else starts
        }
        if (slot.string()) {
            if (state.move != null && !state.move.slot().string()) {
                return;
            }
            long at = StyleCombo.startFor(state.lastString, state.lastStringStart, now);
            if (at < 0) {
                return;
            }
            if (at > now) {
                state.queuedAt = at;
                return;
            }
            begin(player, state, StyleMove.of(style, StyleCombo.next(state.lastString, state.lastStringStart, now)), now);
            return;
        }
        StyleMove move = StyleMove.of(style, slot);
        if (move == null) {
            return;
        }
        // 5.7.0, the one power system: a style's moves open by Combat points on their key, as a fruit's by Fruit points (Z 0, X 5, C 10,
        // V 20, B 30; the string and the heavy blow always); 3.6.2: op mode opens every move
        if (ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.COMBAT) < points(move) && !OpMode.on(player)) {
            return;
        }
        Long ready = state.ready.get(move);
        if (ready != null && now < ready && !OpMode.on(player)) {
            return;
        }
        if (state.move != null && !(state.move.slot().string() && now >= state.start + state.move.cancel())) {
            // pressed while a string blow lands: kept for its cancel tick, so the string flows into it (a held move is not kept)
            if (state.move.slot().string() && move != StyleMove.SP_BLADE && now >= StyleCombo.keepFrom(state.move, state.start)) {
                state.queuedMove = move;
                state.queuedMoveAt = state.start + state.move.cancel();
                state.queuedAt = -1;
            }
            return;
        }
        if (move == StyleMove.SP_BLADE) {
            SixPowers.hold(player); // Storm Leg is charged while its key is held (server/SixPowers)
            return;
        }
        begin(player, state, move, now);
    }

    /** 6.0.2: Flying Finger Pistol: Plectrum's bullets: their turns off the look (degrees) and each one's share of a bullet's damage. */
    static final double[] BACHI_FAN = {9.0, 0.0, -9.0};
    static final float BACHI_SCALE = 0.75F;

    static void begin(ServerPlayer player, State state, StyleMove move, long now) {
        if (move == null) {
            return;
        }
        state.move = move;
        state.start = now;
        state.queuedAt = -1;
        state.queuedMove = null;
        state.struck.clear();
        state.closing = -1;
        if (move.slot().string()) {
            state.lastString = move;
            state.lastStringStart = now;
        }
        if (move.cooldown() > 0 && !OpMode.on(player)) { // 3.6.2: no cooldowns in op mode
            state.ready.put(move, now + move.cooldown());
        }
        FruitUtil.animate(player, move.animation(), 2);
        Vec3 look = StyleCombat.facing(player);
        PieceNetwork.around(player, new S2CStyleFx(move.ordinal(), 0, player.m_19879_(), player.m_20185_(), player.m_20186_(),
            player.m_20189_(), look.f_82479_, 0.0, look.f_82481_));
        if (move.slot() != Slot.M1_1 && move.slot().string()) {
            Impact.combo(player, move.display());
        }
        switch (move.effect()) {
            case VANISH -> {
                player.m_7292_(new MobEffectInstance(MobEffects.f_19609_, 6, 0, false, false, false));
                com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.style.FightSounds.SHAVE, 1.0F, 1.0F);
            }
            case GUARD -> player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, move.duration(), 1, false, false, false));
            default -> {
            }
        }
    }

    static void tick(ServerPlayer player, State state) {
        long now = now(player);
        if (state.queuedMove != null && now >= state.queuedMoveAt) {
            StyleMove queued = state.queuedMove;
            state.queuedMove = null;
            PieceProfile profile = ProfileServer.of(player);
            Long ready = state.ready.get(queued);
            if (state.combat && profile.style() == queued.style() && !interrupted(player) && !Clashes.staggered(player, now)
                && (ready == null || now >= ready || OpMode.on(player))) {
                begin(player, state, queued, now);
            }
        }
        if (state.queuedAt >= 0 && now >= state.queuedAt) {
            state.queuedAt = -1;
            PieceProfile profile = ProfileServer.of(player);
            if (profile.style().choice() && !interrupted(player) && !Clashes.staggered(player, now)) {
                begin(player, state, StyleMove.of(profile.style(), StyleCombo.next(state.lastString, state.lastStringStart, now)), now);
            }
        }
        StyleMove move = state.move;
        if (move == null) {
            return;
        }
        int tick = (int) (now - state.start);
        if (tick >= move.duration()) {
            state.move = null;
            return;
        }
        if (interrupted(player)) {
            interrupt(player, state);
            return;
        }
        StyleCombat.carry(player, move, tick);
        for (Hit hit : move.hits()) {
            // 6.0.6: a blow is stepped into, so the limb meets the body it is thrown at (server/Blows)
            int lead = Math.max(1, Math.min(com.hexhaki.piece.style.BlowFeel.CLOSE_LEAD, hit.tick() - 1));
            if (hit.tick() - lead == tick && Blows.close(player, move, hit, other -> FruitUtil.foe(player, other))) {
                state.closing = hit.tick();
            }
        }
        PieceProfile profile = null;
        for (Hit hit : move.hits()) {
            if (hit.tick() == tick) {
                if (state.closing == tick) {
                    Blows.stop(player);
                    state.closing = -1;
                }
                if (Clashes.landing(player, now, other -> FruitUtil.foe(player, other))) {
                    return; // 2.3.6: it met a blow coming back at it (or a blade came through it): nothing lands
                }
                if (profile == null) {
                    profile = ProfileServer.of(player);
                }
                int mastery = profile.mastery(move.style());
                int landed = StyleCombat.land(player, move, hit, mastery, other -> FruitUtil.foe(player, other), state.struck,
                    StyleCombat.of(player));
                if ((move == StyleMove.SP_FINGER_R || move == StyleMove.SP_FINGER_L) && armed(player)) {
                    // 2.4.1: with Armament Haki the finger pistol shoots a bullet of hardened air off the finger
                    AirServer.shoot(player, mastery, other -> FruitUtil.foe(player, other), StyleCombat.of(player));
                }
                if (move == StyleMove.SP_BACHI) {
                    // 6.0.2: Flying Finger Pistol: Plectrum: the strummed fingers fire bullets of air in a fan, with or without Haki
                    for (double turn : BACHI_FAN) {
                        AirServer.shoot(player, mastery, other -> FruitUtil.foe(player, other), StyleCombat.of(player), turn, BACHI_SCALE,
                            !armed(player));
                    }
                }
            }
        }
    }

    /** 5.7.0: the Combat points {@code move} needs: its key's, as the fruits' moves by Fruit points (progress/ProgressConfig.keys). */
    public static int points(StyleMove move) {
        String key = switch (move.slot()) {
            case SPECIAL_A -> "Z";
            case SPECIAL_B -> "X";
            case EXTRA_C -> "C";
            case EXTRA_V -> "V";
            case EXTRA_B -> "B";
            default -> null;
        };
        return key == null ? 0 : Math.max(0, com.hexhaki.piece.progress.ProgressConfig.get().keys.getOrDefault(key, 0));
    }

    /** 2.3.6: the style blow {@code player} has on its way {@code now} ({@code ClashBlows.style}), as a clash sees it; or null. */
    static ClashRules.Blow blow(ServerPlayer player, long now) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.move == null) {
            return null;
        }
        ClashBlows.Window window = ClashBlows.style(state.move, (int) (now - state.start));
        if (window == null) {
            return null;
        }
        int mastery = ProfileServer.of(player).mastery(state.move.style());
        return window.at(state.start, window.hit() * PieceRules.masteryDamage(mastery), armed(player), ryou(player));
    }

    /** 2.3.6: some form of Armament on (Armament, or Ryou over it): a bare blow that can meet a blade. */
    static boolean armed(ServerPlayer player) {
        return com.hexhaki.data.HakiData.flag(player, "armamentOn");
    }

    /** 2.3.6: the player's Ryou colour while Ryou is up (opaque), else 0. */
    static int ryou(ServerPlayer player) {
        return armed(player) && com.hexhaki.data.HakiData.flag(player, "acocOn") ? RyouServer.color(player) | 0xFF000000 : 0;
    }

    /**
     * 2.3.6: {@code player}'s style move cut off by a clash ({@code Clashes}): no more of its blows; {@code recoil}: knocked back (the
     * recoil plays: thrown back from the meeting, the stance found again), else (a blade came through a bare blow) simply dropped.
     */
    static void clashed(ServerPlayer player, boolean recoil) {
        State state = STATES.get(player.m_20148_());
        if (state == null || state.move == null) {
            return;
        }
        FightingStyle style = state.move.style();
        state.move = null;
        state.queuedAt = -1;
        FruitUtil.animate(player, recoil ? ClashRules.recoil(style) : "__clear__", recoil ? 2 : 3);
    }

    /**
     * 2.1.3: what cuts a style move short, its animation released cleanly so no arm is left stuck: death, something taken into the
     * main hand, an item in use, swimming, a ladder or vine, a mount.
     */
    static boolean interrupted(ServerPlayer player) {
        return !player.m_6084_() || !player.m_21205_().m_41619_() || player.m_6117_() || player.m_6069_() || player.m_6147_()
            || player.m_20159_();
    }

    /** 2.1.3: the move in hand stops where it is: no more blows, a queued blow dropped, its animation released for everyone. */
    static void interrupt(ServerPlayer player, State state) {
        if (state.move == null) {
            return;
        }
        state.move = null;
        state.queuedAt = -1;
        state.queuedMove = null;
        FruitUtil.animate(player, "__clear__", 3);
    }

    /** 2.1.3: switching styles or leaving combat mode lets go of a move in progress the same way. */
    public static void release(ServerPlayer player) {
        State state = STATES.get(player.m_20148_());
        if (state != null) {
            interrupt(player, state);
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            State state = STATES.get(player.m_20148_());
            if (state != null) {
                tick(player, state);
            }
        }
    }

    /** Iron Body: blows taken while it holds barely land, and whoever struck is thrown back. */
    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State state = STATES.get(player.m_20148_());
        if (state == null || state.move == null || state.move.effect() != StyleMove.Effect.GUARD) {
            return;
        }
        event.setAmount(event.getAmount() * 0.2F);
        if (event.getSource().m_7639_() instanceof LivingEntity attacker && attacker != player && attacker.m_20280_(player) < 25.0) {
            Vec3 away = attacker.m_20182_().m_82546_(player.m_20182_());
            double length = Math.max(0.01, Math.sqrt(away.f_82479_ * away.f_82479_ + away.f_82481_ * away.f_82481_));
            Impact.hit(player, attacker, Impact.Spec.medium(new Vec3(away.f_82479_ / length * 0.9, 0.25, away.f_82481_ / length * 0.9)));
            com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.style.FightSounds.HAKI_HIT, 0.8F, 1.1F); // a blow off iron
        }
    }

    /**
     * 2.8.4: Paper Art: while it holds, every blow aimed at the user (struck or shot by someone) flutters past: nothing lands, nothing
     * throws them, and the body drifts aside from the one who struck. A fall or a fire still finds them.
     */
    @SubscribeEvent
    public static void dodge(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State state = STATES.get(player.m_20148_());
        if (state == null || state.move == null || state.move.effect() != StyleMove.Effect.DODGE) {
            return;
        }
        net.minecraft.world.entity.Entity attacker = event.getSource().m_7639_();
        if (attacker == null || attacker == player) {
            return;
        }
        event.setCanceled(true);
        Vec3 away = player.m_20182_().m_82546_(attacker.m_20182_());
        double length = Math.max(0.01, Math.sqrt(away.f_82479_ * away.f_82479_ + away.f_82481_ * away.f_82481_));
        double ax = away.f_82479_ / length;
        double az = away.f_82481_ / length;
        // aside, a little away: as paper drifts off the air a hand pushes ahead of it
        double side = (player.m_217043_().m_188499_() ? 1.0 : -1.0) * 0.32;
        StyleCombat.push(player, new Vec3(-az * side + ax * 0.12, 0.04, ax * side + az * 0.12));
        com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.style.FightSounds.WHOOSH, 0.6F, 1.2F);
    }

    /**
     * A pirate who beats a marine (or the reverse) earns renown. 4.5.1: the higher the rank beaten, the more renown: a player by their
     * own rank (PieceRules.renownForRank),
     * an NPC by its; and felling what was attacking a townsperson earns some too (at most once every {@link #HELP_EVERY} ticks).
     */
    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (!(event.getSource().m_7639_() instanceof ServerPlayer killer) || event.getEntity() == killer) {
            return;
        }
        Faction side = ProfileServer.of(killer).faction();
        if (!side.choice()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer victim) {
            com.hexhaki.piece.PieceProfile them = ProfileServer.of(victim);
            if (them.faction() == side.enemy()) {
                ProfileServer.addRenown(killer, PieceRules.renownForRank(PieceRules.rank(them.faction(), them.renown())));
            }
            return;
        }
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob mob && mob.m_5448_() instanceof com.hexhaki.piece.npc.Civilian
            && mob.m_5448_().m_6084_()) {
            long now = killer.m_9236_().m_46467_();
            Long last = HELPED.get(killer.m_20148_());
            if (last == null || now - last >= HELP_EVERY) {
                HELPED.put(killer.m_20148_(), now);
                ProfileServer.addRenown(killer, PieceRules.HELP_CIVILIAN);
            }
        }
        int rank = NpcSides.rankIfEnemy(event.getEntity(), side);
        if (rank >= 0) {
            ProfileServer.addRenown(killer, PieceRules.renownForRank(rank)); // 4.5.3: by its rank, as a player's
        }
    }

    /** 4.5.1: when each player last earned renown for helping a townsperson (game time), and how often they may. */
    static final java.util.Map<java.util.UUID, Long> HELPED = new java.util.HashMap<>();
    static final long HELP_EVERY = 600L;

    /** 2.1.2: someone who starts seeing a player in combat mode sees their stance too. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            State state = STATES.get(subject.m_20148_());
            if (state != null && state.combat) {
                PieceNetwork.sendTo(viewer, stance(subject, ProfileServer.of(subject).style()));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        State gone = STATES.remove(event.getEntity().m_20148_());
        HELPED.remove(event.getEntity().m_20148_()); // the full review: per-player tables let go at logout
        if (gone != null && gone.combat && event.getEntity() instanceof ServerPlayer player) {
            PieceNetwork.around(player, stance(player, null));
        }
    }
}
