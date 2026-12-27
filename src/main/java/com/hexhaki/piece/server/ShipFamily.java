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

import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.ShipLines;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Who lives aboard a player's ship, and what the voyage has them say. One asked aboard (a partner, a child, a friend) keeps the player's
 * id ({@link #ABOARD}): home is that player's ship, so a new hull needs nothing told; of several, the one {@link FamilyShip} has written down,
 * and she alone. They are brought back aboard when they are off her and near, never fall to a blow while aboard, and when she goes down
 * they are kept with the world ({@link Kept}) until the player stands on the deck of another ship.
 */
public final class ShipFamily {
    /** On one who lives aboard: whose ship; that they asked to go ashore, and wait for the player to stand on land. */
    static final String ABOARD = "HexPieceAboardOf";
    static final String LEAVING = "HexPieceGoesAshore";
    static final String DATA = "hexhaki_ship_family";
    /** How often a ship looks after those who live aboard, and looks at her voyage (her ticks). */
    static final int LOOK_EVERY = 20;
    /** The least time between two words of theirs aboard one ship, and between two of the everyday kind (ticks). */
    static final int WORD_GAP = 400;
    static final int IDLE_GAP = 3600;
    static final double HEARD = 24.0;
    /** How long between two words of the fish by her side (at the least, and as much again at the most), and of one same sea beast (ticks). */
    static final int FISH_GAP = 2400;
    static final int BEAST_GAP = 3600;
    /** How far off a fish and a sea beast are seen from her deck (blocks). */
    static final double FISH_SEEN = 18.0;
    static final double BEAST_SEEN = 80.0;
    /** How near a kiss another of them must be to see it (blocks). */
    static final double SEEN = 14.0;
    /** How far land is looked for round her (blocks). */
    static final int LAND = 72;

    /** One ship's voyage as last looked at, and when its people last spoke. */
    static final class Voyage {
        ShipLife.Watch watch;
        long spokeAt = Long.MIN_VALUE / 2;
        long idleAt;
        LivingEntity answers;
        ShipLife.Word answered;
        long answerAt;
        /** When a fish may be spoken of again; the sea beast last spoken of (entity id), and when; when a gun last went without a ball. */
        long fishAt;
        int beast = -1;
        long beastAt;
        /** Her owner was told once that the family lives aboard another ship of theirs. */
        boolean told;
        long emptyAt = Long.MIN_VALUE / 2;
        /** Which islands are no news to those aboard. */
        final com.hexhaki.piece.family.Landfall lands = new com.hexhaki.piece.family.Landfall();
    }

    private static final Map<UUID, Voyage> VOYAGES = WorldMemory.of(new HashMap<>());

    private ShipFamily() {
    }

    // ------------------------------------------------------------------------------------------------------ who they are

    /** Whether {@code npc} is of the kinds that can live aboard. */
    static boolean kind(LivingEntity npc) {
        return npc instanceof Civilian || npc instanceof Child || npc instanceof SeaFighter;
    }

    /** The id of the player on whose ship {@code npc} lives ("" none). */
    public static String homeOf(LivingEntity npc) {
        return npc.getPersistentData().m_128461_(ABOARD);
    }

    /** Whether {@code npc} lives aboard {@code ship}: aboard her owner's ship, and she is the one the family has. */
    public static boolean livesAboard(LivingEntity npc, FleetShip ship) {
        return ship.owner != null && !ship.natural && kind(npc) && ship.owner.toString().equals(homeOf(npc)) && FamilyShip.is(ship);
    }

    /** Whether {@code npc} was told to follow its player, and does. */
    public static boolean heels(LivingEntity npc) {
        return npc instanceof Child child ? child.following() : npc instanceof Civilian civilian ? civilian.following()
            : npc instanceof SeaFighter fighter && fighter.following();
    }

    /**
     * Whether {@code npc} goes about {@code ship} as at home: it lives aboard, or it is of her owner's own (their partner, their child, one who
     * sails with them) and has come along, unless it was told to keep by their side; at night, the ship at anchor, a spouse and a child go to
     * their beds all the same.
     */
    public static boolean atHome(LivingEntity npc, FleetShip ship) {
        if (heels(npc)) {
            return ship.owner != null && !ship.natural && turnsIn(npc, ship) && own(npc, ship.owner.toString());
        }
        if (livesAboard(npc, ship)) {
            return true;
        }
        if (ship.owner == null || ship.natural || !kind(npc)) {
            return false;
        }
        String owner = ship.owner.toString();
        return npc instanceof SeaFighter fighter && fighter.leader().equals(owner) || own(npc, owner);
    }

    /** The child or the partner of the player of id {@code owner}. */
    private static boolean own(LivingEntity npc, String owner) {
        return npc instanceof Child child ? child.parent().equals(owner) : FamilyServer.partnerOf(npc).equals(owner);
    }

    /** Whether it is bedtime for one who keeps by its player's side, aboard {@code ship} lying at anchor. */
    private static boolean turnsIn(LivingEntity npc, FleetShip ship) {
        return npc instanceof Mob mob && com.hexhaki.piece.fleet.FleetServer.moored(ship)
            && ShipLife.night(npc.m_9236_().m_46468_(), npc.m_20148_().hashCode(), young(mob));
    }

    /** Everyone of {@code ship}'s aboard her now: who is at home on her, and who sails with her owner; at her seats and guns too. */
    public static List<Mob> people(FleetShip ship, ServerLevel level) {
        List<Mob> out = new ArrayList<>();
        for (net.minecraft.world.entity.Entity e : ship.aboard) {
            if (e instanceof Mob mob && mob.m_6084_() && ours(mob, ship)) {
                out.add(mob);
            }
        }
        for (int rider : ship.stationRider) {
            if (rider >= 0 && level.m_6815_(rider) instanceof Mob mob && mob.m_6084_() && ours(mob, ship) && !out.contains(mob)) {
                out.add(mob);
            }
        }
        return out;
    }

    private static boolean ours(Mob mob, FleetShip ship) {
        return atHome(mob, ship) || ship.owner != null && !ship.natural && kind(mob) && mob instanceof SeaFighter fighter
            && fighter.leader().equals(ship.owner.toString());
    }

    /** Whether one of a ship's people can man a gun now: grown, not with child, nobody to attend to. */
    public static boolean gunner(Mob mob, long now) {
        return !young(mob) && FamilyServer.carrying(mob) == null && !talking(mob, now) && !RomanceActs.holds(mob) && RomanceActs.comesTo(mob) == null
            && !Hearts.out(mob);
    }

    /** What the one at a gun says when there is no cannonball left aboard ("" if that was said just now). */
    public static String outOfBalls(Mob hand, FleetShip ship, ServerLevel level) {
        Voyage v = VOYAGES.computeIfAbsent(ship.m_20148_(), id -> new Voyage());
        long now = level.m_46467_();
        if (now - v.emptyAt < ShipLife.SPELL) {
            return "";
        }
        v.emptyAt = now;
        return line(hand, level.m_7654_().m_6846_().m_11259_(ship.owner), ShipLife.Word.EMPTY);
    }

    /** The deck brush is a ship's: {@code mob}, off her with it in hand, puts it away; once put away it is out of mind. */
    public static <T extends Mob & com.hexhaki.piece.npc.Acts> void brush(T mob, long now) {
        com.hexhaki.piece.npc.Gesture gesture = mob.gesture();
        if (!com.hexhaki.piece.npc.DeckBrush.held(gesture)) {
            return;
        }
        if (gesture == com.hexhaki.piece.npc.Gesture.STOW) {
            if (gesture.over((now - mob.gestureStart()) & 0x3FFFFFFF)) {
                mob.act(com.hexhaki.piece.npc.Gesture.NONE, now);
            }
        } else if (Decks.aboard(mob) == null) {
            mob.act(com.hexhaki.piece.npc.Gesture.STOW, now);
        }
    }

    /** Whether {@code npc} is aboard a ship it is at home on: whatever scares it, there is nowhere to run to, and her people hold together. */
    public static boolean stands(LivingEntity npc) {
        if (npc.m_9236_().f_46443_) {
            return false;
        }
        FleetShip ship = npc.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(npc);
        return ship != null && atHome(npc, ship);
    }

    /** Whether {@code mob} is a child still (to bed early, seldom sitting). */
    public static boolean young(Mob mob) {
        return mob instanceof Child child && child.age() != ChildRules.Age.GROWN;
    }

    /** Whether it stands talking with a player now. */
    public static boolean talking(Mob mob, long now) {
        return mob instanceof Civilian civilian ? civilian.inTalk(now) : mob instanceof Child child ? child.inTalk(now)
            : mob instanceof SeaFighter fighter && fighter.inTalk(now);
    }

    /** How {@code npc} stands to the player as talk/aboard.txt has it. */
    static String who(LivingEntity npc) {
        return npc instanceof Child ? young((Mob) npc) ? "child" : "grown" : FamilyServer.couple(npc).m_128441_("Partner") ? "partner" : "friend";
    }

    /** {@code blow} on {@code npc}: aboard the ship they live on it is never their last (but what nothing survives: the void, a command). */
    public static float spared(LivingEntity npc, net.minecraft.world.damagesource.DamageSource source, float blow) {
        if (homeOf(npc).isEmpty() || npc.m_9236_().f_46443_ || source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return blow;
        }
        FleetShip ship = npc.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(npc);
        return ship == null || !livesAboard(npc, ship) ? blow : ShipLife.spared(blow, npc.m_21223_());
    }

    // ------------------------------------------------------------------------------------------------------ coming and going

    /** What the talk may offer: 0 nothing, 1 to come and live aboard, 2 to live ashore again, 3 that or to move to the player's other ship. */
    static int offered(ServerPlayer player, LivingEntity npc, int regard) {
        if (!kind(npc)) {
            return 0;
        }
        String home = homeOf(npc);
        if (home.equals(player.m_20148_().toString())) {
            return FamilyShip.other(player) != null ? 3 : 2;
        }
        boolean mine = FamilyServer.stage(player, npc) > 0 || npc instanceof Child;
        boolean friend = npc instanceof Civilian && regard >= ShipLife.TRUST && !FamilyServer.taken(npc, player);
        return home.isEmpty() && (mine || friend) && shipNear(player) != null ? 1 : 0;
    }

    /** The player's own ship they are on, else the nearest of theirs afloat within reach of them, or null. */
    static FleetShip shipNear(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return null;
        }
        FleetShip on = player.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(player);
        if (on != null && ShipBoard.afloat(on, player.m_20148_())) {
            return on;
        }
        FleetShip ship = ShipBoard.loaded(level.m_7654_(), player.m_20148_(), level, player.m_20185_(), player.m_20189_());
        return ship != null && ship.m_9236_() == level && ship.m_20280_(player) <= ShipLife.ASK_REACH * ShipLife.ASK_REACH ? ship : null;
    }

    /**
     * {@code npc} asked to live aboard {@code player}'s ship: brought to her deck if there is room; its answer. The family lives together: one
     * more comes to the ship the others have, or, where she is not at hand, the others to the ship {@code npc} was asked aboard of.
     */
    static String moveIn(ServerPlayer player, LivingEntity npc) {
        FleetShip ship = shipNear(player);
        if (ship == null || !(npc instanceof Mob mob)) {
            return line(npc, player, ShipLife.Word.FULL);
        }
        net.minecraft.server.MinecraftServer server = player.m_284548_().m_7654_();
        FleetShip home = FamilyShip.loaded(server, player.m_20148_());
        boolean alone = FamilyShip.living(server, player.m_20148_(), false, npc) == 0;
        boolean near = home != null && home.m_9236_() == player.m_9236_() && home.m_20280_(player) <= ShipLife.ASK_REACH * ShipLife.ASK_REACH;
        FleetShip to = alone || !near ? ship : home;
        if (who(npc).equals("friend") && FamilyShip.living(server, player.m_20148_(), true, npc) >= ShipLife.friends(to.type.tier)) {
            return line(npc, player, ShipLife.Word.FULL);
        }
        if (alone) {
            FamilyShip.claims(player, to);
        } else if (to != home) {
            FamilyShip.moves(player, to);
        }
        CompoundTag data = npc.getPersistentData();
        data.m_128359_(ABOARD, player.m_20148_().toString());
        data.m_128473_(LEAVING);
        data.m_128379_("HexPieceStays", true);
        if (npc instanceof SeaFighter fighter && fighter.leader().equals(player.m_20148_().toString())) {
            fighter.sail(fighter.leader(), false); // she has a home to go about in: no longer at their heels
        } else if (npc instanceof Civilian civilian) {
            civilian.follow("");
        } else if (npc instanceof Child child) {
            child.follow(false);
        }
        return line(npc, player, ShipLife.Word.MOVEIN);
    }

    /** {@code npc}, who lives aboard, told that the family moves to {@code player}'s other ship: everyone does; its answer. */
    static String movesShip(ServerPlayer player, LivingEntity npc) {
        FleetShip ship = FamilyShip.other(player);
        if (ship == null) {
            return line(npc, player, ShipLife.Word.FULL);
        }
        FamilyShip.moves(player, ship);
        return line(npc, player, ShipLife.Word.NEWSHIP);
    }

    /** {@code child} of the player of UUID {@code parent} (as text), born where {@code mother} is: aboard the ship the family lives on, it lives there. */
    static void born(LivingEntity mother, Child child, String parent) {
        FleetShip ship = mother.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(mother);
        if (ship != null && ship.owner != null && !ship.natural && ship.owner.toString().equals(parent) && FamilyShip.is(ship)) {
            child.getPersistentData().m_128359_(ABOARD, parent);
            child.follow(false);
        }
    }

    /** {@code npc} asked to live ashore again: the next time the player stands on land near the ship, it is set down beside them. */
    static String moveOut(ServerPlayer player, LivingEntity npc) {
        if (Decks.aboard(npc) == null && !(npc.m_20202_() instanceof FleetShip)) {
            settled(npc);
        } else {
            npc.getPersistentData().m_128379_(LEAVING, true);
        }
        return line(npc, player, ShipLife.Word.ASHORE);
    }

    private static void settled(LivingEntity npc) {
        npc.getPersistentData().m_128473_(ABOARD);
        npc.getPersistentData().m_128473_(LEAVING);
    }

    /** Those who live aboard {@code ship}, on her or near her. */
    static List<Mob> hers(FleetShip ship, ServerLevel level) {
        return level.m_6443_(Mob.class, ship.m_20191_().m_82400_(ShipLife.FETCH), m -> m.m_6084_() && livesAboard(m, ship));
    }

    // ------------------------------------------------------------------------------------------------------ aboard

    /** A player's ship's own tick (fleet/FleetShip): those off her brought back, those going ashore set down, the voyage spoken of. */
    public static void tick(FleetShip ship, ServerLevel level) {
        if (ship.owner == null || ship.natural || !ship.solid()) {
            return;
        }
        long now = level.m_46467_();
        Voyage v = VOYAGES.computeIfAbsent(ship.m_20148_(), id -> new Voyage());
        if (v.answers != null && now >= v.answerAt) {
            LivingEntity other = v.answers;
            v.answers = null;
            if (other.m_6084_() && !other.m_5803_()) {
                Bubbles.say(other, line(other, level.m_7654_().m_6846_().m_11259_(ship.owner), other instanceof Mob mob ? fits(mob, ship, v.answered) : v.answered));
            }
        }
        if ((now + ship.m_19879_()) % LOOK_EVERY != 0) {
            return;
        }
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        boolean ownerAboard = owner != null && owner.m_9236_() == level && Decks.state(owner).saidShip == ship.m_19879_();
        if (ownerAboard || owner != null && owner.m_20202_() == ship) {
            back(ship, level, owner);
        }
        int kin = FamilyShip.kin(ship, level);
        ship.kinStamp(kin);
        if (kin == com.hexhaki.piece.family.HomeShip.ELSEWHERE && ownerAboard && !v.told) {
            v.told = true;
            Say.to(owner, Say.SEA, "The family lives aboard " + FamilyShip.named(level.m_7654_(), ship.owner),
                "tell one of them to change ships, or press Move in on this one's Ship page");
        }
        List<Mob> hers = hers(ship, level);
        if (ownerAboard) {
            Ashore.aboard(ship, owner, hers, now);
        } else if (owner != null && Decks.aboard(owner) == null) {
            Ashore.ashore(owner);
        }
        for (Mob mob : hers) {
            if (mob.getPersistentData().m_128471_(LEAVING) && owner != null && !ownerAboard && owner.m_9236_() == level && owner.m_20096_()
                && owner.m_20202_() == null && Decks.aboard(owner) == null && owner.m_20280_(mob) <= ShipLife.ASHORE * ShipLife.ASHORE) {
                ship.rise(mob);
                settled(mob);
                mob.m_6021_(owner.m_20185_(), owner.m_20186_(), owner.m_20189_());
                continue;
            }
            if (Decks.aboard(mob) != ship && mob.m_20202_() != ship && fetched(mob, now)) {
                ship.bringAboard(mob);
            }
        }
        List<Mob> people = people(ship, level);
        if (!people.isEmpty()) {
            speak(ship, level, v, people, now);
        }
    }

    /** Whether {@code mob}, off the ship it lives aboard, is free to be brought back to her: nobody it follows, talks with or is held by. */
    static boolean fetched(Mob mob, long now) {
        return !heels(mob) && !CarryServer.carried(mob) && !talking(mob, now) && !RomanceActs.holds(mob);
    }

    /** What has changed about the voyage said by one of them near a player, another answering; else an everyday word now and then. */
    private static void speak(FleetShip ship, ServerLevel level, Voyage v, List<Mob> hers, long now) {
        long time = Math.floorMod(level.m_46468_(), 24000L);
        ShipLife.Watch watch = new ShipLife.Watch(Math.abs(ship.motion.speed) > 0.03, ship.motion.sails >= com.hexhaki.piece.fleet.ShipMotion.SAILS_MAX
            && ship.motion.speed > 0.1, now % 100 < LOOK_EVERY || v.watch == null ? land(ship, level) : v.watch.land(), level.m_46470_(),
            ship.threatened() || ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < ShipLife.CALM_AFTER, time < 13000L);
        ShipLife.Word word = ShipLife.noticed(v.watch, watch);
        v.watch = watch;
        if (now % 100 < LOOK_EVERY && landfall(ship, level, v, hers, now, watch) || hers.stream().anyMatch(Decks::hailing)) {
            return;
        }
        if (word == ShipLife.Word.LAND && nears(ship, level, v, now)) {
            word = null; // (called out long since)
        }
        if (word == null && now - v.spokeAt >= WORD_GAP && !watch.storm() && sights(ship, level, v, hers, now, watch.battle())) {
            return;
        }
        if (word == null && now >= v.idleAt && !watch.battle()) {
            word = v.idleAt == 0L ? null : ShipLife.Word.IDLE;
            v.idleAt = now + IDLE_GAP + level.m_213780_().m_188503_(IDLE_GAP);
        }
        if (word == null || now - v.spokeAt < WORD_GAP) {
            return;
        }
        List<Mob> awake = new ArrayList<>();
        for (Mob mob : hers) {
            if (!mob.m_5803_() && heard(mob, level)) {
                awake.add(mob);
            }
        }
        if (awake.isEmpty()) {
            return;
        }
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        Mob first = awake.remove(level.m_213780_().m_188503_(awake.size()));
        Bubbles.say(first, line(first, owner, fits(first, ship, word)));
        v.spokeAt = now;
        if (!awake.isEmpty()) {
            v.answers = awake.get(level.m_213780_().m_188503_(awake.size()));
            v.answered = word;
            v.answerAt = now + 60;
        }
    }

    /**
     * An island that has just come into sight of {@code ship} under way is called out to her captain aboard: by their partner if they can,
     * else by another of hers, up on the open deck (fleet/DeckHome). True if one of them sets about it.
     */
    private static boolean landfall(FleetShip ship, ServerLevel level, Voyage v, List<Mob> hers, long now, ShipLife.Watch watch) {
        if (level.m_46472_() != net.minecraft.world.level.Level.f_46428_) {
            return false;
        }
        com.hexhaki.piece.world.Shores.Shore shore = v.lands.sighted(com.hexhaki.piece.world.Shores.about(ship.m_20185_(), ship.m_20189_(), level.m_7328_(),
            com.hexhaki.piece.family.Landfall.FORGOTTEN), now, s -> stands(level, s));
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        if (shore == null || !watch.sailing() || watch.battle() || owner == null || owner.m_9236_() != level || owner.m_5803_()
            || Decks.aboard(owner) != ship && owner.m_20202_() != ship || hers.stream().anyMatch(Decks::hailing)) {
            return false;
        }
        List<Mob> callers = new ArrayList<>();
        for (Mob mob : hers) {
            if (!mob.m_5803_() && !ship.atGuns(mob) && !talking(mob, now) && !RomanceActs.holds(mob) && RomanceActs.comesTo(mob) == null
                && !Hearts.out(mob) && !CarryServer.carried(mob) && !DanceServer.dances(mob) && !CosyServer.lies(mob) && !DuoServer.with(mob)
                && !(mob instanceof Child child && !child.age().talks())) {
                callers.add(mob);
            }
        }
        callers.sort(java.util.Comparator.comparingInt(ShipFamily::callsFirst));
        for (Mob mob : callers) {
            if (Minds.take(com.hexhaki.piece.mind.MindBudget.Cost.PLACE, now) && Decks.hails(ship, mob, shore, level)) {
                return true;
            }
        }
        return false;
    }

    private static int callsFirst(Mob mob) {
        return switch (who(mob)) {
            case "partner" -> 0;
            case "grown" -> 1;
            case "friend" -> 2;
            default -> 3;
        };
    }

    /** Whether land does stand at {@code shore}, where the world is loaded: that is as far as anyone sees. */
    private static boolean stands(ServerLevel level, com.hexhaki.piece.world.Shores.Shore shore) {
        int sea = level.m_5736_();
        for (double deep : com.hexhaki.piece.family.Landfall.DEEP) {
            double[] at = shore.inland(deep);
            int x = (int) Math.floor(at[0]);
            int z = (int) Math.floor(at[1]);
            if (level.m_46749_(new BlockPos(x, sea, z))
                && level.m_6924_(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) > sea + 1) {
                return true;
            }
        }
        return false;
    }

    /** Whether the island {@code ship} nears was called out already; if not, it is no news any more: it is spoken of now. */
    private static boolean nears(FleetShip ship, ServerLevel level, Voyage v, long now) {
        boolean called = false;
        for (com.hexhaki.piece.world.Shores.Shore shore : com.hexhaki.piece.world.Shores.about(ship.m_20185_(), ship.m_20189_(), level.m_7328_(), LAND)) {
            called |= v.lands.knows(shore.island());
            v.lands.told(shore.island(), now);
        }
        return called;
    }

    /** {@code mob} calls out {@code shore} from {@code ship}'s deck: heard all over her, and read by her captain wherever they look. */
    public static void landCalled(FleetShip ship, Mob mob, com.hexhaki.piece.world.Shores.Shore shore, ServerLevel level) {
        long now = level.m_46467_();
        Voyage v = VOYAGES.computeIfAbsent(ship.m_20148_(), id -> new Voyage());
        v.lands.told(shore.island(), now);
        v.spokeAt = now;
        double[] to = new double[3];
        ship.frame.toLocal(shore.x(), ship.m_20186_(), shore.z(), to);
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        String said = line(mob, owner, ShipLife.Word.HAIL).replace("{where}", com.hexhaki.piece.family.Landfall.where(to[0], to[2]));
        Bubbles.say(mob, said);
        if (owner != null) {
            Say.raw(owner, Say.speech(mob instanceof Child child ? child.given() : FamilyServer.name(mob),
                (who(mob).equals("partner") ? Say.Look.LOVE : who(mob).equals("friend") ? Say.Look.CREW : Say.Look.FAMILY).colour, said));
        }
        HailSounds.shout(mob, level);
        List<Mob> others = new ArrayList<>();
        for (Mob other : people(ship, level)) {
            if (other != mob && !other.m_5803_() && !talking(other, now) && other.m_20280_(mob) <= SEEN * SEEN) {
                others.add(other);
            }
        }
        if (!others.isEmpty()) {
            v.answers = others.get(level.m_213780_().m_188503_(others.size()));
            v.answered = ShipLife.Word.LAND;
            v.answerAt = now + com.hexhaki.piece.npc.Gesture.HAIL.ticks + 20;
        }
    }

    /** ... and says what land it is: one of the captain's own, one on the chart, or one nobody has set foot on. */
    public static void landNamed(FleetShip ship, Mob mob, com.hexhaki.piece.world.Shores.Shore shore, ServerLevel level) {
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        com.hexhaki.piece.island.Deeds.Deed deed = Realm.deed(level, shore.island());
        ShipLife.Word word = deed != null && deed.owner().equals(ship.owner) ? ShipLife.Word.OURS
            : IslandServer.charted(level, shore.island()) ? ShipLife.Word.KNOWN : ShipLife.Word.LAND;
        Bubbles.say(mob, line(mob, owner, word).replace("{isle}", IslandServer.name(level, shore.island())));
    }

    /** {@code word} as {@code mob} has it: at a gun it does not speak of hiding, nor at the scrubbing of idling. */
    private static ShipLife.Word fits(Mob mob, FleetShip ship, ShipLife.Word word) {
        if (word == ShipLife.Word.BATTLE && ship.atGuns(mob)) {
            return ShipLife.Word.GUNS;
        }
        return word == ShipLife.Word.IDLE && mob instanceof com.hexhaki.piece.npc.Acts body
            && com.hexhaki.piece.npc.DeckBrush.held(body.gesture()) ? ShipLife.Word.CLEAN : word;
    }

    /**
     * What swims about her: a sea beast at the surface, or a fish, a dolphin, a whale by her side, seen by one of them out on deck, who points
     * at it and says so. True if one did.
     */
    private static boolean sights(FleetShip ship, ServerLevel level, Voyage v, List<Mob> hers, long now, boolean battle) {
        double sea = level.m_5736_();
        LivingEntity seen = null;
        ShipLife.Word word = ShipLife.Word.BEAST;
        for (com.hexhaki.piece.npc.SeaBeast beast : level.m_6443_(com.hexhaki.piece.npc.SeaBeast.class, ship.m_20191_().m_82400_(BEAST_SEEN),
            b -> b.m_6084_() && b.head().f_82480_ > sea - 1.5)) {
            if (beast.m_19879_() != v.beast || now - v.beastAt >= BEAST_GAP) {
                seen = beast;
                break;
            }
        }
        if (seen == null) {
            if (battle || now < v.fishAt) {
                return false;
            }
            word = ShipLife.Word.FISH;
            v.fishAt = v.fishAt == 0L ? now + FISH_GAP / 4 : now + LOOK_EVERY * 5L; // looked for again in a while
            double best = FISH_SEEN * FISH_SEEN;
            for (net.minecraft.world.entity.animal.WaterAnimal fish : level.m_6443_(net.minecraft.world.entity.animal.WaterAnimal.class,
                ship.m_20191_().m_82400_(FISH_SEEN * 0.7), f -> f.m_6084_() && f.m_20186_() > sea - 6.0)) {
                for (Mob mob : hers) {
                    double d = fish.m_20280_(mob);
                    if (d < best) {
                        best = d;
                        seen = fish;
                    }
                }
            }
            if (seen == null) {
                return false;
            }
        }
        Mob teller = null;
        double best = Double.MAX_VALUE;
        double[] l = new double[3];
        for (Mob mob : hers) {
            ship.frame.toLocal(mob.m_20185_(), mob.m_20186_(), mob.m_20189_(), l);
            double d = mob.m_20280_(seen);
            if (d < best && l[1] >= ship.type.deckY - 0.8 && !mob.m_5803_() && !ship.atGuns(mob) && !talking(mob, now) && !RomanceActs.holds(mob)
                && heard(mob, level)) {
                best = d;
                teller = mob;
            }
        }
        if (teller == null) {
            return false;
        }
        if (word == ShipLife.Word.BEAST) {
            v.beast = seen.m_19879_();
            v.beastAt = now;
        } else {
            v.fishAt = now + FISH_GAP + level.m_213780_().m_188503_(FISH_GAP);
        }
        if (teller.m_20202_() == null) {
            points(teller, seen, now);
        }
        Bubbles.say(teller, ShipLines.it(line(teller, level.m_7654_().m_6846_().m_11259_(ship.owner), word), seen.m_7755_().getString()));
        v.spokeAt = now;
        return true;
    }

    /** {@code mob} turns to {@code at} and points at it. */
    private static void points(Mob mob, LivingEntity at, long now) {
        if (mob instanceof com.hexhaki.piece.npc.Acts body && com.hexhaki.piece.npc.DeckBrush.held(body.gesture())) {
            return; // both hands full: it only says so
        }
        if (mob instanceof Civilian civilian) {
            civilian.marvel(at, com.hexhaki.piece.npc.Gesture.POINT, now);
        } else if (mob instanceof Child child) {
            child.marvel(at, com.hexhaki.piece.npc.Gesture.POINT, now);
        } else if (mob instanceof SeaFighter fighter) {
            fighter.greet(at, com.hexhaki.piece.npc.Gesture.POINT);
        }
    }

    /**
     * What {@code npc}, just kissed by {@code player}, says ({@code said} anywhere else): aboard the ship they live on it is of the sea as
     * often as not, and another of hers who sees it has something to say.
     */
    static String kissed(LivingEntity npc, ServerPlayer player, String said) {
        FleetShip ship = Decks.aboard(npc);
        if (ship == null || !livesAboard(npc, ship) || !(npc.m_9236_() instanceof ServerLevel level)) {
            return said;
        }
        List<Mob> near = new ArrayList<>();
        for (Mob mob : hers(ship, level)) {
            if (mob != npc && !mob.m_5803_() && mob.m_20280_(npc) <= SEEN * SEEN) {
                near.add(mob);
            }
        }
        if (!near.isEmpty()) {
            Voyage v = VOYAGES.computeIfAbsent(ship.m_20148_(), id -> new Voyage());
            v.answers = near.get(level.m_213780_().m_188503_(near.size()));
            v.answered = ShipLife.Word.KISSED;
            v.answerAt = level.m_46467_() + 30;
        }
        return who(npc).equals("partner") && level.m_213780_().m_188503_(2) == 0 ? line(npc, player, ShipLife.Word.KISSED) : said;
    }

    private static boolean heard(Mob mob, ServerLevel level) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20280_(mob) <= HEARD * HEARD && Voice.sees(mob, player)) {
                return true;
            }
        }
        return false;
    }

    /** Whether land stands over the sea within {@link #LAND} of her, where the world is loaded. */
    private static boolean land(FleetShip ship, ServerLevel level) {
        int sea = level.m_5736_();
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2.0 * i / 16.0;
            for (int r = LAND / 3; r <= LAND; r += LAND / 3) {
                int x = (int) Math.floor(ship.m_20185_() + Math.cos(a) * r);
                int z = (int) Math.floor(ship.m_20189_() + Math.sin(a) * r);
                if (level.m_46749_(new BlockPos(x, sea, z))
                    && level.m_6924_(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) > sea + 1) {
                    return true;
                }
            }
        }
        return false;
    }

    /** One of {@code npc}'s lines for {@code word} (talk/aboard.txt), the player's name in it. */
    static String line(LivingEntity npc, ServerPlayer player, ShipLife.Word word) {
        String temper = NpcBarks.temper(npc, NpcBarks.speaker(npc));
        String called = player == null ? "Captain" : npc instanceof Child child ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
        return ShipLines.get().pick(who(npc), word, temper, npc.m_217043_().m_188503_(1 << 20), called);
    }

    // ------------------------------------------------------------------------------------------------------ lost and found

    /** {@code ship} goes down: everyone who lives aboard is kept with the world until her owner has another. */
    public static void sunk(FleetShip ship) {
        if (ship.owner == null || ship.natural || !(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        VOYAGES.remove(ship.m_20148_());
        if (!FamilyShip.is(ship)) {
            visitors(ship, level);
            return;
        }
        Kept kept = kept(level);
        ServerPlayer owner = level.m_7654_().m_6846_().m_11259_(ship.owner);
        String word = "";
        int n = 0;
        for (Mob mob : hers(ship, level)) {
            ship.rise(mob);
            if (word.isEmpty() || who(mob).equals("partner")) {
                word = Say.speech(mob instanceof Child child ? child.given() : FamilyServer.name(mob), Say.Look.FAMILY.colour,
                    line(mob, owner, ShipLife.Word.SUNK));
            }
            CompoundTag tag = new CompoundTag();
            if (mob.m_20223_(tag)) {
                kept.people.computeIfAbsent(ship.owner, id -> new ArrayList<>()).add(tag);
                mob.m_146870_();
                n++;
            }
        }
        if (n == 0) {
            return;
        }
        kept.m_77762_();
        if (owner != null) {
            if (owner.m_9236_() == level && owner.m_20280_(ship) <= Bubbles.HEARD * Bubbles.HEARD) {
                Say.raw(owner, word); // (from the longboat: heard only from near her)
            }
            Say.to(owner, Say.SEA, "Safe in the longboat", "everyone who lived aboard returns with the next ship");
        }
    }

    /** {@code ship}, not the one the family has, goes down with some of them aboard: they are back on theirs. */
    private static void visitors(FleetShip ship, ServerLevel level) {
        FleetShip home = FamilyShip.loaded(level.m_7654_(), ship.owner);
        for (Mob mob : level.m_6443_(Mob.class, ship.m_20191_().m_82400_(ShipLife.FETCH), m -> m.m_6084_() && kind(m)
            && ship.owner.toString().equals(homeOf(m)) && (m.m_20202_() == ship || Decks.aboard(m) == ship))) {
            ship.rise(mob);
            mob.m_8127_();
            if (home != null && home.m_9236_() == level && home.walkable()) {
                home.bringAboard(mob);
            } else {
                FamilyRoll.keeps(mob, FamilyRoll.Where.ABOARD, level, level.m_46467_());
            }
        }
    }

    /** Those kept since her owner's last ship went down come aboard {@code ship}: the family lives on her from now on. */
    private static void back(FleetShip ship, ServerLevel level, ServerPlayer owner) {
        Kept kept = kept(level);
        List<CompoundTag> people = kept.people.get(ship.owner);
        if (people == null || people.isEmpty() || !ship.walkable()) {
            return;
        }
        FamilyShip.claims(owner, ship);
        List<CompoundTag> still = new ArrayList<>();
        LivingEntity last = null;
        for (CompoundTag tag : people) {
            net.minecraft.world.entity.Entity made = net.minecraft.world.entity.EntityType.m_20642_(tag, level).orElse(null);
            if (made instanceof Mob mob) {
                double[] spot = FleetServer.deckSpot(ship.type);
                double[] w = new double[3];
                ship.frame.toWorld(spot[0], spot[1], spot[2], w);
                mob.m_7678_(w[0], w[1], w[2], owner.m_146908_(), 0.0F);
                if (level.m_7967_(mob)) {
                    ship.bringAboard(mob);
                    last = mob;
                    continue;
                }
            }
            still.add(tag); // it could not come now: kept for the next look
        }
        if (still.isEmpty()) {
            kept.people.remove(ship.owner);
        } else {
            kept.people.put(ship.owner, still);
        }
        kept.m_77762_();
        if (last != null) {
            Bubbles.say(last, line(last, owner, ShipLife.Word.BACK));
        }
    }

    /** One of {@code owner}'s, of UUID {@code id}, taken out of those kept for the next ship; null: they are not among them. */
    static CompoundTag fetch(ServerLevel any, UUID owner, UUID id) {
        Kept kept = kept(any);
        List<CompoundTag> people = kept.people.get(owner);
        CompoundTag found = null;
        for (CompoundTag body : people == null ? List.<CompoundTag>of() : people) {
            if (body.m_128403_("UUID") && id.equals(body.m_128342_("UUID"))) {
                found = body;
            }
        }
        if (found != null) {
            people.remove(found);
            if (people.isEmpty()) {
                kept.people.remove(owner);
            }
            kept.m_77762_();
        }
        return found;
    }

    static Kept kept(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Kept::load, Kept::new, DATA);
    }

    /** The people of ships gone down, by their player, saved with the overworld. */
    static final class Kept extends SavedData {
        final Map<UUID, List<CompoundTag>> people = new HashMap<>();

        static Kept load(CompoundTag tag) {
            Kept kept = new Kept();
            int n = tag.m_128451_("n");
            for (int i = 0; i < n; i++) {
                CompoundTag one = tag.m_128469_("p" + i);
                if (one.m_128403_("owner")) {
                    kept.people.computeIfAbsent(one.m_128342_("owner"), id -> new ArrayList<>()).add(one.m_128469_("body"));
                }
            }
            return kept;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int n = 0;
            for (Map.Entry<UUID, List<CompoundTag>> e : this.people.entrySet()) {
                for (CompoundTag body : e.getValue()) {
                    CompoundTag one = new CompoundTag();
                    one.m_128362_("owner", e.getKey());
                    one.m_128365_("body", body);
                    tag.m_128365_("p" + n++, one);
                }
            }
            tag.m_128405_("n", n);
            return tag;
        }
    }
}
