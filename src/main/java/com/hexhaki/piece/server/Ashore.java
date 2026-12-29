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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.family.Homeward;
import com.hexhaki.piece.family.Stroll;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.ShipLines;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A player's partner and children ashore with them (family/Stroll has the places, npc/Civilian and npc/Child call it for whoever was told to
 * come along): they walk beside the player, look about where the player stands, are brought up out of sight when they fall behind, have
 * something to say of every place of the old world that is found (talk/ashore.txt), wait by the door of a vault's trial and make something
 * of it when the player gets no further (vault/Hints), and keep out of the hall while its guardian fights. Back on the deck of the ship
 * they live on, they go about her as at home again.
 */
public final class Ashore {
    /** How near the player those are who are asked along together, or to wait. */
    static final double ASKED = 48.0;
    /** How far a word carries, and how long after a line another of them answers it (ticks). */
    static final double HEARD = 24.0;
    static final int ANSWERS = 80;
    /** Between two words about nothing much, and how long the player stands before one (ticks). */
    static final int REST_GAP = 9600;
    static final int RESTS = 700;
    /** How long the player is back on the deck before those who live there go their own ways (ticks). */
    static final int BACK = 200;
    /** One not heard of for so long is no longer on the walk (ticks). */
    private static final int LOST = 40;
    private static final String CAME = "HexPieceCameAshore";

    /** One of them on the walk. */
    private static final class Walker {
        long seen;
        long next;
        long lost;
        int failed;
        /** Where it is to go (x, y, z), how near is near enough, whether a way there is still to be looked for; where it was last sent. */
        double[] goal;
        double reach;
        boolean asks;
        double[] went;
        Vec3 points;
        long pointed;
    }

    /** Something to be said. */
    private record Word(long at, int who, String line, Vec3 points) {
    }

    /** One player's walk. */
    private static final class Party {
        long looked = Long.MIN_VALUE;
        long checked;
        double x;
        double z;
        double vx;
        double vz;
        double front;
        long moved;
        /** Whether the player stands on a ship's deck or rides; whether they are inside a vault. */
        boolean away;
        boolean vault;
        /** The ground they last stood on. */
        double ground;
        long wordAt = Long.MIN_VALUE / 2;
        long deckAt = -1L;
        final Map<Integer, Walker> walkers = new HashMap<>();
        final List<Integer> grown = new ArrayList<>();
        final List<Integer> small = new ArrayList<>();
        final List<Word> words = new ArrayList<>();
        /** The places they have had their say about. */
        final Set<String> told = new HashSet<>();
    }

    private static final Map<UUID, Party> PARTIES = WorldMemory.of(new HashMap<>());

    private Ashore() {
    }

    // ------------------------------------------------------------------------------------------------------ the walk

    /** The walk of {@code player} as it is this tick. */
    private static Party party(ServerPlayer player, long now) {
        Party party = PARTIES.computeIfAbsent(player.m_20148_(), id -> new Party());
        if (party.looked == now) {
            return party;
        }
        boolean begins = party.looked == Long.MIN_VALUE || now - party.looked > LOST || now < party.looked;
        double dx = player.m_20185_() - party.x;
        double dz = player.m_20189_() - party.z;
        if (begins || dx * dx + dz * dz > 9.0) {
            party.front = player.m_146908_();
            party.vx = 0.0;
            party.vz = 0.0;
            party.moved = now;
            party.ground = player.m_20186_();
        } else {
            double t = Math.max(1L, now - party.looked);
            party.vx += (dx / t - party.vx) * 0.25;
            party.vz += (dz / t - party.vz) * 0.25;
            party.front = Stroll.front(party.front, party.vx, party.vz);
        }
        party.x = player.m_20185_();
        party.z = player.m_20189_();
        if (Math.hypot(party.vx, party.vz) >= Stroll.WALKS) {
            party.moved = now;
        }
        if (player.m_20096_()) {
            party.ground = player.m_20186_();
        }
        if (begins || now - party.checked >= 10L) {
            party.checked = now;
            party.away = Decks.aboard(player) != null || player.m_20159_();
            party.vault = VaultServer.in(player);
            party.walkers.values().removeIf(w -> now - w.seen > LOST || now < w.seen);
            party.grown.retainAll(party.walkers.keySet());
            party.small.retainAll(party.walkers.keySet());
        }
        party.looked = now;
        says(party, player, now);
        return party;
    }

    /** {@code body}, told to come along with {@code player}, ashore with them: one tick of the walk; false where a deck or a saddle is under one of the two. */
    public static boolean walks(PathfinderMob body, ServerPlayer player, ServerLevel level, long now) {
        Party party = party(player, now);
        if (party.away || Decks.aboard(body) != null) {
            return false;
        }
        int id = body.m_19879_();
        Stroll.Pace pace = pace(body);
        List<Integer> row = pace == Stroll.Pace.GROWN ? party.grown : party.small;
        Walker w = party.walkers.get(id);
        if (w == null) {
            w = new Walker();
            party.walkers.put(id, w);
            body.getPersistentData().m_128379_(CAME, true);
        }
        if (!row.contains(id)) { // (a child has grown up on the way, too)
            party.grown.remove((Integer) id);
            party.small.remove((Integer) id);
            row.add(id);
            Collections.sort(row);
        }
        w.seen = now;
        if (points(body, w, now)) {
            return true;
        }
        int place = Math.max(0, row.indexOf(id));
        int k = pace == Stroll.Pace.GROWN ? place : party.grown.size() + place;
        double speed = Math.hypot(party.vx, party.vz);
        Vec3 hold = party.vault ? VaultServer.holds(player, k) : null;
        if (party.vault && hold == null) {
            w.goal = null;
            return false; // on a vault's stair, in single file
        }
        boolean walking = hold == null && now - party.moved < Stroll.STANDS;
        boolean child = walking && pace == Stroll.Pace.CHILD && speed >= Stroll.WALKS;
        if (w.goal == null || now >= w.next) {
            aims(party, w, player, level, hold, pace, place, k, walking, child && Stroll.runs(id, now), id, now);
            double off = Math.hypot(w.goal[0] - body.m_20185_(), w.goal[2] - body.m_20189_());
            w.next = now + Stroll.searches(off, walking) + w.failed * 6L;
            w.asks = true;
        }
        if (brings(body, player, level, w, hold, place, now)) {
            return true;
        }
        double off = Math.hypot(w.goal[0] - body.m_20185_(), w.goal[2] - body.m_20189_());
        boolean there = (hold != null || speed < Stroll.WALKS) && off < (w.went == null ? w.reach * 1.5 : w.reach) && Math.abs(w.goal[1] - body.m_20186_()) < 2.5;
        if (there || child && Stroll.lets(id, now, ahead(party, body))) {
            if (w.went != null) {
                w.went = null;
                body.m_21573_().m_26573_();
            }
            gazes(body, player, party, id, now);
            return true;
        }
        if (w.asks && (w.went == null || body.m_21573_().m_26571_() || Math.hypot(w.went[0] - w.goal[0], w.went[2] - w.goal[2]) > 1.0)
            && Minds.take(MindBudget.Cost.PATH, now)) {
            w.asks = false;
            w.failed = body.m_21573_().m_26519_(w.goal[0], w.goal[1], w.goal[2], Stroll.haste(off, speed)) ? 0 : Math.min(6, w.failed + 1);
            w.went = w.goal;
        }
        if (walking && (now / 60L + id) % 5L == 0L && off < 4.0) {
            body.m_21563_().m_24960_(player, 10.0F, 20.0F); // a glance now and then
        }
        return true;
    }

    /** Where {@code w} is to go now: its own place, or, where there is nothing to stand on there (a tower, a bridge, a ledge), to the player themselves. */
    private static void aims(Party party, Walker w, ServerPlayer player, ServerLevel level, Vec3 hold, Stroll.Pace pace, int place, int k, boolean walking, boolean runs,
        int id, long now) {
        w.reach = 0.9;
        if (hold != null) {
            w.goal = new double[] {hold.f_82479_, hold.f_82480_, hold.f_82481_};
            return;
        }
        double x = player.m_20185_();
        double z = player.m_20189_();
        double[] spot = walking ? Stroll.walks(x, z, party.vx, party.vz, party.front, pace, place, runs)
            : Stroll.stands(x, z, party.front, pace, k, party.grown.size() + party.small.size(), id, now);
        double y = floor(level, spot[0], party.ground, spot[1]);
        if (Double.isNaN(y)) {
            w.goal = new double[] {x, party.ground, z};
            w.reach = 1.6 + 0.7 * k;
        } else {
            w.goal = new double[] {spot[0], y, spot[1]};
        }
    }

    /** What there is to stand on at (x, z), no more than a few steps above or below {@code y}, with room over it; not a number: nothing. */
    private static double floor(ServerLevel level, double x, double y, double z) {
        BlockPos at = BlockPos.m_274561_(x, y + 0.1, z);
        if (!Loaded.at(level, at)) {
            return Double.NaN;
        }
        for (int up : new int[] {0, 1, -1, 2, -2, 3, -3}) {
            BlockPos foot = at.m_7918_(0, up, 0);
            if (blocks(level, foot.m_7495_()) && !blocks(level, foot) && !blocks(level, foot.m_7918_(0, 1, 0))) {
                return foot.m_123342_();
            }
        }
        return Double.NaN;
    }

    private static boolean blocks(ServerLevel level, BlockPos at) {
        BlockState state = level.m_8055_(at);
        return !state.m_60795_() && !state.m_60812_(level, at).m_83281_();
    }

    /**
     * {@code body}, whose player stands before a vault's guardian, waits out of the hall, whatever else there is to be afraid of; true while
     * it does.
     */
    public static boolean shelters(PathfinderMob body, ServerLevel level, long now) {
        if (!VaultServer.fought() || !ShipFamily.heels(body)) {
            return false;
        }
        ServerPlayer player = leads(body, level);
        return player != null && VaultServer.fights(player) && walks(body, player, level, now);
    }

    /** Whether {@code who} came along with a player: a guardian's blows are not for them. */
    public static boolean with(LivingEntity who) {
        return (who instanceof Civilian || who instanceof Child) && ShipFamily.heels(who);
    }

    private static ServerPlayer leads(LivingEntity body, ServerLevel level) {
        String id = body instanceof Child child ? child.parent() : body instanceof Civilian civilian ? civilian.follows() : "";
        return !id.isEmpty() && level.m_46003_(UUID.fromString(id)) instanceof ServerPlayer player && player.m_6084_() && !player.m_5833_() ? player : null;
    }

    private static Stroll.Pace pace(LivingEntity body) {
        return !(body instanceof Child child) || child.age().ordinal() >= ChildRules.Age.TEEN.ordinal() ? Stroll.Pace.GROWN
            : child.age() == ChildRules.Age.CHILD ? Stroll.Pace.CHILD : Stroll.Pace.TODDLER;
    }

    /** How far {@code body} is ahead of the player on the way they all go (below zero: behind). */
    private static double ahead(Party party, LivingEntity body) {
        double r = Math.toRadians(party.front);
        return -(body.m_20185_() - party.x) * Math.sin(r) + (body.m_20189_() - party.z) * Math.cos(r);
    }

    /** One left too far behind is brought up: behind the player's back where there is room, else beside them. */
    private static boolean brings(PathfinderMob body, ServerPlayer player, ServerLevel level, Walker w, Vec3 hold, int place, long now) {
        double dx = body.m_20185_() - (hold == null ? player.m_20185_() : hold.f_82479_);
        double dz = body.m_20189_() - (hold == null ? player.m_20189_() : hold.f_82481_);
        double dy = body.m_20186_() - (hold == null ? player.m_20186_() : hold.f_82480_);
        double far = Math.sqrt(dx * dx + dz * dz + dy * dy);
        if (far < Stroll.LAGS || now < w.lost || hold == null && !player.m_20096_()) {
            return false;
        }
        Vec3 look = player.m_20154_();
        boolean unseen = Stroll.unseen(look.f_82479_, look.f_82481_, body.m_20185_() - player.m_20185_(), body.m_20189_() - player.m_20189_());
        if (!Stroll.brought(far, unseen)) {
            return false;
        }
        w.lost = now + 20L;
        w.went = null;
        w.goal = null;
        w.failed = 0;
        if (hold != null) {
            Homefront.put(body, level, hold.f_82479_, hold.f_82480_, hold.f_82481_, body.m_19879_());
            return true;
        }
        double r = Math.toRadians(player.m_146908_());
        double[] at = Homeward.spot(player.m_20185_() + Math.sin(r) * 2.0, player.m_20189_() - Math.cos(r) * 2.0, player.m_146908_(), body instanceof Child, place);
        if (!Homefront.fits(body, level, at[0], player.m_20186_(), at[1], body.m_19879_())) {
            Homefront.put(body, level, player.m_20185_(), player.m_20186_(), player.m_20189_(), body.m_19879_());
        }
        return true;
    }

    /** Standing about: a look at the player, at one of the others, out over the land. */
    private static void gazes(PathfinderMob body, ServerPlayer player, Party party, int id, long now) {
        int at = Stroll.looks(id, now);
        if (at == 1 && party.walkers.size() > 1) {
            List<Integer> others = new ArrayList<>(party.grown);
            others.addAll(party.small);
            Entity other = body.m_9236_().m_6815_(others.get((others.indexOf(id) + 1) % others.size()));
            if (other != null && other != body) {
                body.m_21563_().m_24960_(other, 8.0F, 16.0F);
                return;
            }
        }
        if (at == 2) {
            double dx = body.m_20185_() - player.m_20185_();
            double dz = body.m_20189_() - player.m_20189_();
            double l = Math.max(0.1, Math.hypot(dx, dz));
            body.m_21563_().m_24946_(body.m_20185_() + dx / l * 12.0, body.m_146892_().f_82480_, body.m_20189_() + dz / l * 12.0);
            return;
        }
        body.m_21563_().m_24960_(player, 8.0F, 16.0F);
    }

    /** Whether it stands pointing at something now. */
    private static boolean points(PathfinderMob body, Walker w, long now) {
        if (w.points == null) {
            return false;
        }
        Acts acts = (Acts) body;
        long t = now - w.pointed;
        if (t < 0 || t > Gesture.POINT.ticks + 12 || t > 10 && acts.gesture() != Gesture.POINT) {
            if (acts.gesture() == Gesture.POINT) {
                acts.act(Gesture.NONE, now);
            }
            w.points = null;
            return false;
        }
        body.m_21573_().m_26573_();
        w.went = null;
        body.m_21563_().m_24946_(w.points.f_82479_, w.points.f_82480_, w.points.f_82481_);
        if (t == 10) {
            if (acts.gesture() == Gesture.NONE) {
                acts.act(Gesture.POINT, now); // turned to it by now
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ what they say

    private static void says(Party party, ServerPlayer player, long now) {
        for (int i = party.words.size() - 1; i >= 0; i--) {
            Word word = party.words.get(i);
            if (now < word.at()) {
                continue;
            }
            party.words.remove(i);
            if (now - word.at() < LOST && player.m_9236_().m_6815_(word.who()) instanceof PathfinderMob body && body.m_6084_() && !body.m_5803_()
                && body.m_20280_(player) < HEARD * HEARD) {
                NpcBarks.quiet(body);
                Bubbles.say(body, word.line());
                Walker w = party.walkers.get(word.who());
                if (word.points() != null && w != null) {
                    w.points = word.points();
                    w.pointed = now;
                }
            }
        }
        if (now - party.moved > RESTS && now - party.wordAt > REST_GAP && !party.vault && !party.away && !party.walkers.isEmpty()) {
            speaks(party, player, "rest", 0, false, now);
        }
    }

    /** One of them says {@code word}, in {@code wait} ticks; {@code answered}: and another has something to add. */
    private static boolean speaks(Party party, ServerPlayer player, String word, int wait, boolean answered, long now) {
        List<Mob> near = new ArrayList<>();
        for (Map.Entry<Integer, Walker> e : party.walkers.entrySet()) {
            if (now - e.getValue().seen < LOST && player.m_9236_().m_6815_(e.getKey()) instanceof Mob mob && mob.m_20280_(player) < HEARD * HEARD
                && !(mob instanceof Child child && !child.age().talks())) {
                near.add(mob);
            }
        }
        party.wordAt = now;
        long at = now + wait;
        for (int i = 0; i < (answered ? 2 : 1) && !near.isEmpty(); i++) {
            Mob mob = near.remove(any(player, near.size()));
            String line = line(mob, player, word);
            if (!line.isEmpty()) {
                party.words.add(new Word(at, mob.m_19879_(), line, null));
                at += ANSWERS;
            }
        }
        return at > now + wait;
    }

    private static int any(ServerPlayer player, int of) {
        return player.m_217043_().m_188503_(of);
    }

    /** One of {@code npc}'s lines for {@code word} (talk/ashore.txt); "" if there is none. */
    static String line(LivingEntity npc, ServerPlayer player, String word) {
        return ShipLines.ashore().pick(ShipFamily.who(npc), word, NpcBarks.temper(npc, NpcBarks.speaker(npc)), npc.m_217043_().m_188503_(1 << 20), called(npc, player));
    }

    private static String called(LivingEntity npc, ServerPlayer player) {
        return npc instanceof Child child ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
    }

    /** The walk of {@code player} if somebody is on it now, or null. */
    private static Party walk(ServerPlayer player, long now) {
        Party party = PARTIES.get(player.m_20148_());
        return party == null || now - party.looked > LOST || party.walkers.isEmpty() ? null : party;
    }

    /** {@code player} stands before a place of the old world of the kind {@code word}; {@code place}: which one: they speak of each once. */
    static void found(ServerPlayer player, String word, String place) {
        long now = player.m_9236_().m_46467_();
        Party party = PARTIES.isEmpty() ? null : walk(player, now);
        if (party != null && !party.away && party.told.add(place)) {
            speaks(party, player, word, 50, true, now);
        }
    }

    /** Something has happened on the walk of {@code player}: a relic found, a trial begun, a guardian awake or fallen. */
    static void event(ServerPlayer player, String word, int wait) {
        long now = player.m_9236_().m_46467_();
        Party party = PARTIES.isEmpty() ? null : walk(player, now);
        if (party != null) {
            speaks(party, player, word, wait, true, now);
        }
    }

    /** One of those with {@code player} says {@code hint} of the trial they are at, pointing at {@code at} (null: at nothing); false if nobody can. */
    static boolean hints(ServerPlayer player, String hint, Vec3 at) {
        long now = player.m_9236_().m_46467_();
        Party party = PARTIES.isEmpty() ? null : walk(player, now);
        if (party == null) {
            return false;
        }
        Mob best = null;
        for (int id : party.walkers.keySet()) {
            if (player.m_9236_().m_6815_(id) instanceof Mob mob && mob.m_20280_(player) < HEARD * HEARD && !(mob instanceof Child child && !child.age().talks())
                && (best == null || best instanceof Child && !(mob instanceof Child))) {
                best = mob;
            }
        }
        if (best == null) {
            return false;
        }
        party.words.add(new Word(now, best.m_19879_(), best instanceof Child ? called(best, player) + "! " + hint : hint, at));
        party.wordAt = now;
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ asked along, asked to wait

    /** Those of {@code player}'s own who are near and on their feet; {@code along}: who walk with them, or who do not. */
    private static List<Mob> own(ServerPlayer player, boolean along) {
        List<Mob> out = new ArrayList<>();
        String me = player.m_20148_().toString();
        for (Mob mob : player.m_9236_().m_6443_(Mob.class, player.m_20191_().m_82400_(ASKED), m -> m instanceof Child || m instanceof Civilian || m instanceof SeaFighter)) {
            boolean mine = mob instanceof Child child ? child.parent().equals(me) && child.age().walks() : FamilyServer.partnerOf(mob).equals(me);
            if (mine && mob.m_6084_() && !mob.m_5803_() && !CarryServer.carried(mob) && !Homefront.away(mob) && ShipFamily.heels(mob) == along) {
                out.add(mob);
            }
        }
        return out;
    }

    /** What the talk may offer: all of them asked along, where two and more are near and one of them is not; to wait, where two walk with them. */
    static int offered(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Child) && !((npc instanceof Civilian || npc instanceof SeaFighter) && FamilyServer.partnerOf(npc).equals(player.m_20148_().toString()))) {
            return 0;
        }
        int waits = own(player, false).size();
        int comes = own(player, true).size();
        return (waits > 0 && waits + comes > 1 ? SeaTalk.Context.COME : 0) | (comes > 1 ? SeaTalk.Context.WAIT : 0);
    }

    /** {@code npc} is told for all of them to come along, or to wait where they are; what it says to that. */
    static String everyone(ServerPlayer player, LivingEntity npc, boolean come) {
        long now = player.m_9236_().m_46467_();
        List<Mob> all = own(player, !come);
        for (Mob mob : all) {
            if (mob instanceof Child child) {
                child.follow(come);
                if (!come) {
                    Homefront.waitsHere(child);
                }
            } else if (mob instanceof Civilian civilian) {
                civilian.follow(come ? player.m_20148_().toString() : "");
            } else if (mob instanceof SeaFighter fighter) {
                fighter.sail(player.m_20148_().toString(), come);
            }
        }
        all.remove(npc);
        all.removeIf(m -> m instanceof Child child && !child.age().talks());
        if (come && !all.isEmpty()) {
            Mob other = all.get(any(player, all.size()));
            party(player, now).words.add(new Word(now + ANSWERS / 2, other.m_19879_(), line(other, player, "along"), null));
        }
        return line(npc, player, come ? "everyone" : "wait");
    }

    // ------------------------------------------------------------------------------------------------------ back aboard

    /**
     * {@code owner} is on the deck of {@code ship}, theirs, and {@code hers} live on her: whoever walked with them ashore and is aboard again
     * goes about as at home once the player has been back for a while.
     */
    static void aboard(FleetShip ship, ServerPlayer owner, List<Mob> hers, long now) {
        List<Mob> back = new ArrayList<>();
        for (Mob mob : hers) {
            if (mob.getPersistentData().m_128471_(CAME) && ShipFamily.heels(mob) && Decks.aboard(mob) == ship) {
                back.add(mob);
            }
        }
        if (back.isEmpty()) {
            return;
        }
        Party party = PARTIES.computeIfAbsent(owner.m_20148_(), id -> new Party());
        if (party.deckAt < 0L || now < party.deckAt) {
            party.deckAt = now;
        }
        if (now - party.deckAt < BACK) {
            return;
        }
        for (Mob mob : back) {
            mob.getPersistentData().m_128473_(CAME);
            if (mob instanceof Child child) {
                child.follow(false);
            } else if (mob instanceof Civilian civilian) {
                civilian.follow("");
            } else if (mob instanceof SeaFighter fighter) {
                fighter.sail(fighter.leader(), false);
            }
            party.walkers.remove(mob.m_19879_());
        }
        back.removeIf(m -> m instanceof Child child && !child.age().talks());
        if (!back.isEmpty()) {
            Mob one = back.get(any(owner, back.size()));
            NpcBarks.quiet(one);
            Bubbles.say(one, line(one, owner, "home"));
        }
    }

    /** {@code owner} is not on a deck of theirs now. */
    static void ashore(ServerPlayer owner) {
        Party party = PARTIES.get(owner.m_20148_());
        if (party != null) {
            party.deckAt = -1L;
        }
    }
}
