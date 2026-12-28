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

import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.mind.Bond;
import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.KinLines;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's own in danger beside them (the rules: mind/Bond; the words: npc/KinLines): the partner, the children and those who live aboard
 * their ship. What sets out after the player or one of them, strikes them or fights them is remembered here ({@link Guard}); while anything
 * is, those of the player's near them warn them of it, keep behind them, stand by them or get away, and see to them afterwards. Those who
 * fight for the player (npc/SeaFighter, a grown child) call out as well, and go for whatever is after any of them.
 *
 * <p>Nothing here looks about: with nobody after a player it costs nothing, and what it costs then is paid for as any other thinking.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Bonds {
    /** How far from the player what is after them still counts (blocks), and for how long after it last showed it (ticks). */
    static final double FAR = 34.0;
    static final long HOLDS = 140;
    /** One call of where it comes from for so long; one word of anything else; one wound seen to (ticks), and what that mends. */
    static final long CALLS = 120;
    static final long WORDS = 60;
    /** How long one waits for a moment to say something (ticks). */
    static final long PATIENCE = 80;
    static final long TENDS = 3600;
    static final float MENDS = 4.0F;
    /** Having got away they do not come back to it for so long. */
    static final long GONE = 300;
    /** From how far off a stone is thrown at it, and how often. */
    static final double THROW_NEAR = 3.5;
    static final double THROW = 15.0;
    static final int EVERY = 70;
    /** A stone leaves the hand so long after the arm goes back (npc/GesturePose). */
    static final int LOOSE = 9;
    static final int MOST = 24;
    /** What one with a gun of their own says as they stand by the player (aim/AimLines). */
    private static final String COVERS = "covers";
    /** How often what is over is cleared away, and how long a place that cannot be reached is let be (ticks). */
    static final int CLEARS = 100;
    static final int STUCK = 40;

    private static final class Threat {
        final LivingEntity body;
        long at;
        /** Whether it is after them; else only something that goes on beside them. */
        boolean real;
        boolean told;

        Threat(LivingEntity body) {
            this.body = body;
        }
    }

    /** What is after one player and theirs. */
    private static final class Guard {
        final ServerPlayer player;
        final Map<Integer, Threat> threats = new HashMap<>();
        /** Who keeps by them now, each in their place. */
        final List<Integer> behind = new ArrayList<>();
        final List<Integer> beside = new ArrayList<>();
        long nextCall;
        long nextWord;
        long nextTend;
        long checked = -1;

        Guard(ServerPlayer player) {
            this.player = player;
        }
    }

    private static final class Care {
        final Bond bond;
        final ServerPlayer player;
        LivingEntity at;
        boolean sees;
        double[] spot;
        double[] went;
        /** No way to its place was found: it makes do with where it is until then. */
        long stuck = -1;
        long nextThrow;
        long loose = -1;
        boolean spoke;
        /** Their mother or father gets them away from it. */
        boolean called;
        /** What it wants to say, and until when it waits for a moment to. */
        String say = "";
        long sayUntil = -1;

        Care(Bond bond, ServerPlayer player) {
            this.bond = bond;
            this.player = player;
        }
    }

    private static final Map<UUID, Guard> GUARDS = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Care> CARES = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Long> LEFT = WorldMemory.of(new HashMap<>());
    private static int clock;

    private Bonds() {
    }

    // ------------------------------------------------------------------------------------------------------------ what is after them

    /**
     * {@code by} is after {@code player} or one of theirs ({@code real}), or something it does goes on beside them. The people of a town are no
     * danger to anybody, whatever they throw.
     */
    static void threat(ServerPlayer player, LivingEntity by, boolean real, long now) {
        if (by == null || by == player || by instanceof Civilian || by instanceof Child || !by.m_6084_() || player.m_5833_() || by.m_9236_() != player.m_9236_() || Kin.of(player, by)
            || by instanceof SeaFighter fighter && fighter.leader().equals(player.m_20148_().toString()) || CrewServer.mates(player, by)
            || by.m_20280_(player) > FAR * FAR) {
            return;
        }
        Guard guard = GUARDS.get(player.m_20148_());
        if (guard == null || guard.player != player) { // (one who has come back to life is somebody new)
            GUARDS.put(player.m_20148_(), guard = new Guard(player));
        }
        checks(guard, player, now);
        Threat threat = guard.threats.get(by.m_19879_());
        if (threat == null) {
            if (guard.threats.size() >= MOST) {
                return;
            }
            guard.threats.put(by.m_19879_(), threat = new Threat(by));
        }
        threat.at = now;
        threat.real |= real;
    }

    /** The player {@code body} belongs to, or is, where they stand near enough to matter; null: nobody's. */
    private static ServerPlayer whose(LivingEntity body, ServerLevel level) {
        if (body instanceof ServerPlayer player) {
            return player;
        }
        if (!(body instanceof Mob mob) || !ShipFamily.kind(mob)) {
            return null;
        }
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20280_(body) < FAR * FAR && player.m_6084_() && (Kin.of(player, mob) || body instanceof SeaFighter fighter
                && fighter.leader().equals(player.m_20148_().toString()))) {
                return player;
            }
        }
        return null;
    }

    /** Something sets out after somebody. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void setsOut(LivingChangeTargetEvent event) {
        LivingEntity at = event.getNewTarget();
        if (at == null || event.getEntity() == null || !(at.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer player = whose(at, level);
        if (player != null) {
            threat(player, event.getEntity(), true, level.m_46467_());
        }
    }

    /** Somebody is struck. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void bondStruck(LivingHurtEvent event) {
        if (!(event.getEntity().m_9236_() instanceof ServerLevel level) || !(event.getSource().m_7639_() instanceof LivingEntity by) || by == event.getEntity()) {
            return;
        }
        ServerPlayer player = whose(event.getEntity(), level);
        if (player != null) {
            threat(player, by, true, level.m_46467_());
        }
    }

    /** {@code fighter} fights {@code foe} (npc/SeaFighter, now and then as it lasts). */
    static void fights(SeaFighter fighter, LivingEntity foe, ServerLevel level, long now) {
        ServerPlayer player = whose(foe, level);
        if (player != null) {
            threat(player, fighter, true, now);
        }
    }

    /**
     * {@code body} has heard of what {@code by} did: with its player beside it, and up to it, it keeps to them instead of running. False: it
     * takes fright as anybody would.
     */
    static boolean heard(LivingEntity body, LivingEntity by) {
        if (!(body instanceof PathfinderMob mob) || !(body.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        long now = level.m_46467_();
        ServerPlayer player = keeps(mob, level, false, now);
        if (player == null || player == by) {
            return false;
        }
        boolean after = by instanceof Mob hunter && (hunter.m_5448_() == body || hunter.m_5448_() == player)
            || by instanceof SeaFighter fighter && (fighter.foeNow() == body || fighter.foeNow() == player) || body.m_21188_() == by;
        threat(player, by, after, now);
        Guard guard = GUARDS.get(player.m_20148_());
        if (guard == null || !guard.threats.containsKey(by.m_19879_())) {
            return false;
        }
        Awe.Who who = HakiAwe.who(player, body);
        Bond.In in = in(mob, player, guard, who, now);
        return Bond.choose(who, HakiAwe.temper(body), in, null) != Bond.Stage.AWAY;
    }

    /** Whoever fights for {@code player}: what is after them or theirs, nearest to {@code body}; null: nothing. */
    public static LivingEntity foe(ServerPlayer player, LivingEntity body, double reach) {
        Guard guard = player == null || GUARDS.isEmpty() ? null : GUARDS.get(player.m_20148_());
        if (guard == null) {
            return null;
        }
        LivingEntity best = null;
        double least = reach * reach;
        for (Threat threat : guard.threats.values()) {
            double off = threat.body.m_20280_(body);
            if (threat.real && threat.body != body && threat.body.m_6084_() && !threat.body.m_5833_() && off < least
                && !(threat.body instanceof net.minecraft.world.entity.player.Player other && other.m_7500_())) {
                least = off;
                best = threat.body;
            }
        }
        return best;
    }

    /** Whether {@code body} is by its player's side in danger now: nothing of peace is asked of it. */
    public static boolean on(LivingEntity body) {
        return !CARES.isEmpty() && CARES.containsKey(body.m_19879_());
    }

    /** Whether something is after {@code player} or one of theirs now. */
    static boolean troubled(ServerPlayer player) {
        Guard guard = GUARDS.isEmpty() ? null : GUARDS.get(player.m_20148_());
        if (guard != null) {
            for (Threat threat : guard.threats.values()) {
                if (threat.real && threat.body.m_6084_()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Now and then: whoever nothing is after any more needs no guard. */
    @SubscribeEvent
    public static void bondClears(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || GUARDS.isEmpty() || ++clock % CLEARS != 0) {
            return;
        }
        GUARDS.values().removeIf(guard -> {
            ServerPlayer player = guard.player;
            if (player.m_213877_() || !player.m_6084_()) {
                return true;
            }
            checks(guard, player, player.m_9236_().m_46467_());
            return guard.threats.isEmpty() && CARES.values().stream().noneMatch(care -> care.player == player);
        });
    }

    /** Whoever leaves the world is after nobody any more, and by nobody's side. */
    @SubscribeEvent
    public static void bondLeft(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel) || GUARDS.isEmpty() && CARES.isEmpty()) {
            return;
        }
        Integer id = event.getEntity().m_19879_();
        CARES.remove(id);
        if (event.getEntity() instanceof ServerPlayer player) {
            GUARDS.remove(player.m_20148_());
        }
        for (Guard guard : GUARDS.values()) {
            guard.threats.remove(id);
            guard.behind.remove(id);
            guard.beside.remove(id);
        }
    }

    /** Whether a stone {@code by} threw is meant for {@code struck}: whatever is after the player they threw it for. */
    static boolean meant(LivingEntity by, LivingEntity struck) {
        Care care = CARES.get(by.m_19879_());
        Guard guard = care == null ? null : GUARDS.get(care.player.m_20148_());
        return guard != null && threatens(guard, struck);
    }

    /** What no longer is after them forgotten, twice a second at the most. */
    private static void checks(Guard guard, ServerPlayer player, long now) {
        if (now - guard.checked < 10) {
            return;
        }
        guard.checked = now;
        guard.threats.values().removeIf(threat -> {
            LivingEntity by = threat.body;
            if (!by.m_6084_() || by.m_213877_() || by.m_9236_() != player.m_9236_() || by.m_20280_(player) > FAR * FAR) {
                return true;
            }
            LivingEntity foe = by instanceof SeaFighter fighter ? fighter.foeNow() : by instanceof Mob mob ? mob.m_5448_() : null;
            if (foe != null && (foe == player || Kin.of(player, foe)) && !(by instanceof SeaFighter fighter && fighter.fleeing())) {
                threat.at = now;
            }
            return now - threat.at > HOLDS;
        });
    }

    // --------------------------------------------------------------------------------------------------------------------- each of them

    /** Whether {@code body} is with a player who is theirs, near enough to keep to them. */
    static boolean beside(LivingEntity body, ServerLevel level) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20280_(body) < Bond.REACH * Bond.REACH && player.m_6084_() && !player.m_5833_() && Kin.of(player, body)) {
                return true;
            }
        }
        return false;
    }

    /** The player {@code body} keeps by, near enough ({@code guarded}: of those something is after); null: it looks after itself. */
    private static ServerPlayer keeps(PathfinderMob body, ServerLevel level, boolean guarded, long now) {
        if (!(body instanceof Civilian) && !(body instanceof Child child && child.age().walks()) || !able(body, now)) {
            return null;
        }
        Long left = LEFT.get(body.m_19879_());
        if (left != null && now - left < GONE) {
            return null;
        }
        for (ServerPlayer player : level.m_6907_()) {
            if ((!guarded || GUARDS.containsKey(player.m_20148_())) && player.m_20280_(body) < Bond.REACH * Bond.REACH && player.m_6084_() && !player.m_5833_()
                && Kin.of(player, body)) {
                return player;
            }
        }
        return null;
    }

    /** Whether nothing else has hold of it. Aboard a ship her people have their own ways (server/ShipFamily). */
    static boolean able(PathfinderMob body, long now) {
        Gesture gesture = ((Acts) body).gesture();
        return body.m_6084_() && !BossGuard.immovable(body) && !body.m_5803_() && !body.m_20159_() && !gesture.together() && !gesture.down() && !gesture.solo()
            && !Wreck.wrecked(body) && !RomanceActs.holds(body) && !ShipFamily.stands(body) && Decks.aboard(body) == null
            && !(body instanceof Child child && CarryServer.carried(child));
    }

    private static Bond.In in(PathfinderMob body, ServerPlayer player, Guard guard, Awe.Who who, long now) {
        double danger = 0.0;
        double near = 1.0e6;
        for (Threat threat : guard.threats.values()) {
            danger += Minds.danger(threat.body, now);
            near = Math.min(near, threat.body.m_20280_(body));
        }
        int all = guard.threats.size();
        // whoever stands by them counts for something; and theirs know what they can do
        double strength = Minds.danger(player, now) * 1.5 + guard.beside.size() * 1.5 + (AimServer.armed(body) ? 2.0 + AimServer.skill(body) * 0.06 : 0.0);
        boolean kids = false;
        if (who == Awe.Who.LOVE && all > 0) {
            for (Child child : player.m_9236_().m_6443_(Child.class, body.m_20191_().m_82400_(12.0), c -> c.age().walks() && c.blow() <= 0.0F && Kin.of(player, c))) {
                kids |= child.m_6084_();
            }
        }
        return new Bond.In(now, all, Math.sqrt(near), Math.sqrt(body.m_20280_(player)), strength / Math.max(0.5, danger), body.m_21223_() / Math.max(1.0F, body.m_21233_()),
            player.m_21223_() / Math.max(1.0F, player.m_21233_()), kids, now >= guard.nextTend,
            who == Awe.Who.LOVE && willing(body));
    }

    /** Whether {@code body}, the player's partner, would rather fight beside them than stand behind them: a man, or whoever carries a gun. */
    static boolean willing(LivingEntity body) {
        return !FamilyServer.female(body) || AimServer.armed(body);
    }

    /** Its tick, with its player in danger beside it: true while that moves it. */
    public static boolean drives(PathfinderMob body, ServerLevel level, long now) {
        if (GUARDS.isEmpty() && CARES.isEmpty()) {
            return false;
        }
        Care care = CARES.get(body.m_19879_());
        if (care == null) {
            if (!PathPace.beat(now, body, 10) || !joins(body, level, now)) {
                return false;
            }
            care = CARES.get(body.m_19879_());
        }
        ServerPlayer player = care.player;
        Guard guard = GUARDS.get(player.m_20148_());
        if (guard == null || player.m_213877_() || !player.m_6084_() || player.m_9236_() != level || !able(body, now)) {
            ends(body, care, guard, now);
            return false;
        }
        Bond.Stage was = care.bond.stage();
        if (PathPace.beat(now, body, 5)) {
            checks(guard, player, now);
            if (PathPace.beat(now, body, 10)) {
                care.at = nearest(guard, player);
                care.sees = care.at != null && Minds.sees(body, care.at, care.sees, now);
                calls(body, care, guard, now);
            }
            care.bond.step(in(body, player, guard, care.bond.who(), now));
        }
        if (care.called) {
            care.called = false;
            care.bond.called(now);
        }
        Bond.Stage stage = care.bond.stage();
        if (stage != was) {
            enters(body, care, guard, was, stage, now);
        }
        if (stage == Bond.Stage.AWAY || stage == Bond.Stage.CALM) {
            LivingEntity from = care.at;
            ends(body, care, guard, now);
            if (stage == Bond.Stage.AWAY && from != null) {
                LEFT.put(body.m_19879_(), now);
                if (LEFT.size() > 256) {
                    LEFT.values().removeIf(at -> now - at > GONE);
                }
                if (!Homefront.parted(body, player, true, now)) { // home, if there is one
                    Minds.fear(body).flees(from, Fright.BLOWS, now);
                }
            } else if (stage == Bond.Stage.CALM && care.bond.who() != Awe.Who.CREW && was != Bond.Stage.AFTER && was != Bond.Stage.TEND) {
                Homefront.parted(body, player, false, now); // it lost them in the fight: after them
            }
            return false;
        }
        keeps(body, care, guard, stage, level, now);
        return true;
    }

    /** Whether something is after the player it belongs to, near enough: it is in it from now on. */
    private static boolean joins(PathfinderMob body, ServerLevel level, long now) {
        Fear fear = Minds.fear(body);
        ServerPlayer player = keeps(body, level, true, now);
        Guard guard = player == null ? null : GUARDS.get(player.m_20148_());
        if (guard == null) {
            return false;
        }
        checks(guard, player, now);
        if (guard.threats.isEmpty()) {
            return false;
        }
        Awe.Who who = HakiAwe.who(player, body);
        if (Bond.choose(who, HakiAwe.temper(body), in(body, player, guard, who, now), null) == Bond.Stage.AWAY && fear != null && fear.stirred()) {
            return false; // on the run already, and right to be
        }
        if (fear != null) {
            fear.calm(now); // it was running, and there they are
        }
        Care care = new Care(new Bond(who, HakiAwe.temper(body)), player);
        care.at = nearest(guard, player);
        AimServer.danger(body, player);
        CARES.put(body.m_19879_(), care);
        care.bond.alarm(false, now);
        body.m_21573_().m_26573_();
        return true;
    }

    /** What is after them, the nearest to the player. */
    private static LivingEntity nearest(Guard guard, ServerPlayer player) {
        LivingEntity best = null;
        double least = Double.MAX_VALUE;
        for (Threat threat : guard.threats.values()) {
            double off = threat.body.m_20280_(player) * (threat.real ? 1.0 : 4.0);
            if (off < least) {
                least = off;
                best = threat.body;
            }
        }
        return best;
    }

    /** One the player has not been told of, that {@code body} sees and the player may not. */
    private static Threat news(LivingEntity body, ServerPlayer player, Guard guard, long now) {
        if (now < guard.nextCall) {
            return null;
        }
        int looks = 0;
        for (Threat threat : guard.threats.values()) {
            if (threat.told || !threat.real || !Bond.worth(way(player, threat.body), Math.sqrt(threat.body.m_20280_(player)), untold(guard),
                Minds.danger(threat.body, now))) {
                continue;
            }
            if (Minds.sees(body, threat.body, false, now)) {
                return threat;
            }
            if (++looks >= 2) {
                break;
            }
        }
        return null;
    }

    private static int untold(Guard guard) {
        int n = 0;
        for (Threat threat : guard.threats.values()) {
            n += threat.real && !threat.told ? 1 : 0;
        }
        return n;
    }

    private static String way(ServerPlayer player, LivingEntity at) {
        return Bond.way(player.m_146908_(), at.m_20185_() - player.m_20185_(), at.m_20189_() - player.m_20189_());
    }

    /** It tells the player what it sees, if nobody has. */
    private static void calls(PathfinderMob body, Care care, Guard guard, long now) {
        Threat threat = news(body, care.player, guard, now);
        if (threat == null || !tells(body, care.player, guard, threat, now)) {
            return;
        }
        care.at = threat.body;
        care.bond.alarm(true, now);
    }

    private static boolean tells(LivingEntity body, ServerPlayer player, Guard guard, Threat threat, long now) {
        if (!Minds.take(MindBudget.Cost.VOICE, now)) {
            return false;
        }
        String word = Bond.call(way(player, threat.body), untold(guard), Minds.danger(threat.body, now));
        guard.nextCall = now + CALLS;
        guard.nextWord = now + WORDS;
        for (Threat other : guard.threats.values()) {
            other.told |= other == threat || word.equals("many");
        }
        says(body, player, word);
        return true;
    }

    /** The player {@code fighter} fights for while something is after somebody: whom it sails with, or whom it loves; null: none. */
    public static ServerPlayer captain(SeaFighter fighter) {
        return GUARDS.isEmpty() ? null : fighter.leaderNow() != null ? fighter.leaderNow()
            : fighter.m_9236_() instanceof ServerLevel level ? whose(fighter, level) : null;
    }

    /** One who fights for a player calls out what is after them (npc/SeaFighter, now and then). */
    public static void sailor(SeaFighter fighter, long now) {
        ServerPlayer player = captain(fighter);
        Guard guard = player == null ? null : GUARDS.get(player.m_20148_());
        if (guard == null || fighter.m_20280_(player) > Bond.REACH * Bond.REACH) {
            return;
        }
        checks(guard, player, now);
        Threat threat = news(fighter, player, guard, now);
        if (threat != null && tells(fighter, player, guard, threat, now)) {
            fighter.greet(threat.body, Gesture.POINT);
        }
    }

    private static void says(LivingEntity body, ServerPlayer player, String word) {
        String called = body instanceof Child child ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
        Awe.Who who = HakiAwe.who(player, body);
        String line = KinLines.pick(who, word, HakiAwe.temper(body).name(), body.m_217043_().m_188503_(1 << 20), called);
        if (!line.isEmpty()) {
            NpcBarks.quiet(body);
            Bubbles.say(body, line);
        }
    }

    /** It has {@code word} to say, by {@code chance}: as soon as nobody else speaks, or not at all. */
    private static void word(LivingEntity body, Care care, Guard guard, String word, double chance, long now) {
        care.say = body.m_217043_().m_188500_() < chance ? word : "";
        care.sayUntil = now + PATIENCE;
        speaks(body, care, guard, now);
    }

    private static void speaks(LivingEntity body, Care care, Guard guard, long now) {
        if (!care.say.isEmpty() && now >= guard.nextWord && now <= care.sayUntil && Minds.take(MindBudget.Cost.VOICE, now)) {
            guard.nextWord = now + WORDS;
            if (care.say.equals(COVERS)) {
                AimServer.covers(body, care.player);
            } else {
                says(body, care.player, care.say);
            }
            care.say = "";
        }
    }

    private static void enters(PathfinderMob body, Care care, Guard guard, Bond.Stage was, Bond.Stage stage, long now) {
        Integer id = body.m_19879_();
        guard.behind.remove(id);
        guard.beside.remove(id);
        care.spot = null;
        care.loose = -1;
        if (stage != Bond.Stage.BESIDE) {
            AimServer.lowers(body);
        }
        care.say = "";
        Awe.Who who = care.bond.who();
        if (((Acts) body).gesture() != Gesture.NONE) {
            ((Acts) body).act(Gesture.NONE, now);
        }
        switch (stage) {
            case START, WARN -> {
                body.m_21573_().m_26573_();
                if (stage == Bond.Stage.WARN) {
                    ((Acts) body).act(Gesture.POINT, now);
                }
            }
            case BEHIND -> {
                guard.behind.add(id);
                boolean stays = Bond.stubborn(who, HakiAwe.temper(body), in(body, care.player, guard, who, now));
                word(body, care, guard, stays ? "stay" : "cover", was == Bond.Stage.BESIDE ? 0.2 : 0.55, now);
            }
            case BESIDE -> {
                guard.beside.add(id);
                care.nextThrow = now + 30 + body.m_217043_().m_188503_(30);
                word(body, care, guard, AimServer.armed(body) ? COVERS : "stand", 0.6, now);
            }
            case AWAY -> {
                boolean kids = who == Awe.Who.LOVE && in(body, care.player, guard, who, now).kids();
                guard.nextWord = Math.min(guard.nextWord, now); // (nobody goes without a word)
                word(body, care, guard, kids ? "kids" : who != Awe.Who.CREW && Homefront.homed(body, care.player) ? "hurthome" : "away", 1.0, now);
                if (kids) {
                    for (Care other : CARES.values()) {
                        other.called |= other.player == care.player && other.bond.who() == Awe.Who.CHILD;
                    }
                }
            }
            case AFTER -> care.spoke = false;
            case TEND -> {
                guard.nextTend = now + TENDS;
                body.m_21573_().m_26573_();
                ((Acts) body).act(Gesture.TEND, now);
                guard.nextWord = Math.min(guard.nextWord, now);
                word(body, care, guard, "tend", 1.0, now);
            }
            default -> {
            }
        }
    }

    private static void keeps(PathfinderMob body, Care care, Guard guard, Bond.Stage stage, ServerLevel level, long now) {
        ServerPlayer player = care.player;
        LivingEntity at = care.at;
        speaks(body, care, guard, now);
        switch (stage) {
            case START, WARN -> {
                if (at != null) {
                    turn(body, at.m_20185_(), at.m_20189_(), 28.0F);
                    body.m_21563_().m_24960_(at, 30.0F, 30.0F);
                }
            }
            case BEHIND, BESIDE -> {
                if (care.loose >= 0) {
                    if (at != null) {
                        turn(body, at.m_20185_(), at.m_20189_(), 24.0F);
                    }
                    if (now >= care.loose) {
                        care.loose = -1;
                        if (at != null && at.m_6084_()) {
                            HoldupServer.stone(body, at, level, false);
                        }
                    }
                    return;
                }
                boolean beside = stage == Bond.Stage.BESIDE;
                List<Integer> row = beside ? guard.beside : guard.behind;
                if (care.spot == null || PathPace.beat(now, body, 5)) {
                    List<double[]> from = new ArrayList<>();
                    for (Threat threat : guard.threats.values()) {
                        from.add(new double[] {threat.body.m_20185_(), threat.body.m_20189_()});
                    }
                    if (!from.isEmpty()) {
                        care.spot = Bond.spot(player.m_20185_(), player.m_20189_(), from, beside, Math.max(0, row.indexOf(body.m_19879_())));
                    }
                }
                if (care.spot == null) {
                    return;
                }
                double off = Math.hypot(care.spot[0] - body.m_20185_(), care.spot[1] - body.m_20189_());
                boolean there = off < (care.went == null ? 1.25 : 0.7) || now < care.stuck;
                if (!there) {
                    boolean moved = care.went == null || Math.hypot(care.went[0] - care.spot[0], care.went[1] - care.spot[1]) > 0.9;
                    if ((moved || body.m_21573_().m_26571_()) && PathPace.beat(now, body, 5) && Minds.take(MindBudget.Cost.PATH, now)) {
                        if (body.m_21573_().m_26519_(care.spot[0], player.m_20096_() ? player.m_20186_() : body.m_20186_(), care.spot[1], off > 3.0 ? 1.4 : 1.05)) {
                            care.went = care.spot;
                        } else {
                            care.stuck = now + STUCK;
                        }
                    }
                    if (((Acts) body).gesture().bond()) {
                        ((Acts) body).act(Gesture.NONE, now);
                    }
                    if (off > 2.2 || at == null) {
                        return; // (its own way, its eyes where it goes)
                    }
                } else if (care.went != null) {
                    care.went = null;
                    body.m_21573_().m_26573_();
                }
                if (at != null) {
                    turn(body, at.m_20185_(), at.m_20189_(), 20.0F);
                    body.m_21563_().m_24960_(at, 24.0F, 24.0F);
                }
                if (!there) {
                    return;
                }
                Acts acts = (Acts) body;
                if (beside && body instanceof Civilian shot && AimServer.armed(body)) {
                    if (acts.gesture() != Gesture.NONE) {
                        acts.act(Gesture.NONE, now);
                    }
                    if (at != null && threatens(guard, at)) {
                        AimServer.shoots(shot, at, player, care.sees, now);
                    }
                    return;
                }
                if (acts.gesture() != stage.gesture || (now - acts.gestureStart() & 0x3FFFFFFF) > 1150) {
                    if (acts.gesture() == Gesture.NONE || acts.gesture().bond() || acts.gesture() == Gesture.THROW && (now - acts.gestureStart() & 0x3FFFFFFF) >= Gesture.THROW.ticks) {
                        acts.act(stage.gesture, now);
                    }
                }
                if (beside && now >= care.nextThrow && at != null && care.sees && threatens(guard, at)) {
                    double far = Math.sqrt(at.m_20280_(body));
                    if (far > THROW_NEAR && far < THROW && Bond.clear(body.m_20185_(), body.m_20189_(), at.m_20185_(), at.m_20189_(), player.m_20185_(), player.m_20189_())) {
                        care.nextThrow = now + EVERY + body.m_217043_().m_188503_(EVERY);
                        care.loose = now + LOOSE;
                        acts.act(Gesture.THROW, now);
                    } else {
                        care.nextThrow = now + 10;
                    }
                }
            }
            case AFTER -> {
                double off = Math.sqrt(body.m_20280_(player));
                if (off > 2.1) {
                    if ((body.m_21573_().m_26571_() || PathPace.beat(now, body, 10)) && Minds.take(MindBudget.Cost.PATH, now)) {
                        body.m_21573_().m_5624_(player, 1.15);
                    }
                } else {
                    body.m_21573_().m_26573_();
                    turn(body, player.m_20185_(), player.m_20189_(), 20.0F);
                }
                body.m_21563_().m_24960_(player, 30.0F, 30.0F);
                if (!care.spoke && off < 4.5) {
                    care.spoke = true;
                    boolean hurt = player.m_21223_() < player.m_21233_() * 0.7F;
                    word(body, care, guard, hurt ? "hurt" : "after", 0.8, now);
                }
            }
            case TEND -> {
                turn(body, player.m_20185_(), player.m_20189_(), 20.0F);
                body.m_21563_().m_24960_(player, 30.0F, 30.0F);
                if (care.bond.at(now) == 52) {
                    player.m_5634_(MENDS);
                    level.m_8767_(ParticleTypes.f_123750_, player.m_20185_(), player.m_20186_() + 1.4, player.m_20189_(), 4, 0.35, 0.3, 0.35, 0.02);
                }
            }
            default -> {
            }
        }
    }

    private static boolean threatens(Guard guard, LivingEntity at) {
        Threat threat = guard.threats.get(at.m_19879_());
        return threat != null && threat.real;
    }

    /** {@code body} has somewhere else to be: it is by nobody's side any more. */
    static void leaves(PathfinderMob body, long now) {
        Care care = CARES.isEmpty() ? null : CARES.get(body.m_19879_());
        if (care != null) {
            ends(body, care, GUARDS.get(care.player.m_20148_()), now);
        }
    }

    /** It is over for {@code body}. */
    private static void ends(PathfinderMob body, Care care, Guard guard, long now) {
        AimServer.lowers(body);
        CARES.remove(body.m_19879_());
        if (guard != null) {
            guard.behind.remove((Integer) body.m_19879_());
            guard.beside.remove((Integer) body.m_19879_());
        }
        Acts acts = (Acts) body;
        if (acts.gesture().bond() || acts.gesture() == Gesture.POINT) {
            acts.act(Gesture.NONE, now);
        }
    }

    /** The body turned toward (x, z), {@code most} degrees a tick. */
    static void turn(PathfinderMob body, double x, double z, float most) {
        float to = (float) Math.toDegrees(Math.atan2(body.m_20185_() - x, z - body.m_20189_()));
        float way = (float) Math.IEEEremainder(to - body.f_20883_, 360.0);
        float yaw = body.f_20883_ + Math.max(-most, Math.min(most, way));
        body.m_146922_(yaw);
        body.f_20883_ = yaw;
    }
}
