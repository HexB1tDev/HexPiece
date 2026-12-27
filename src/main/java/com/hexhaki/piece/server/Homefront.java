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
import com.hexhaki.piece.family.Homeward;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.KinLines;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's family when the island turns on them (the rules: family/Homeward). Once the heat is high enough for a warship, or something
 * frightens them near the player, they keep by the player ({@link #rallies}) and nobody runs to a stranger's house ({@link #holds}); what is
 * after the player is server/Bonds' to answer. Told to go home, or badly hurt, they run, nothing harms them on the way, and out of sight they
 * are there ({@link #goes}); they stay until they are called or told to follow. A home in a part of the world nobody is near takes them in all
 * the same: they are kept with the world until it is there (server/FamilyRoll). Wherever they are they can be called to the player.
 *
 * <p>Whoever is neither following nor told to wait stays about where they were left ({@link #waits}): nobody wanders off for good.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Homefront {
    /** On a body: it is on its way home, or it is there and stays until told otherwise. */
    static final String SENT = "HexPieceSentHome";
    static final int GOING = 1;
    static final int THERE = 2;
    /** Where they were told to wait, or were left ({X, Y, Z}). */
    public static final String WAITS = "HexPieceWaits";
    /** How long it takes to tell the player who came home: several of them in one line (ticks). */
    static final int TELLS = 30;
    /** A place that cannot be reached is let be so long; how long a home once worked out is kept (ticks). */
    static final int STUCK = 40;
    static final int KNOWN = 60;
    /** How long somebody called is waited for before the player is told they cannot come (ticks). */
    static final int LATEST = 600;
    static final int SHOWN = 240;
    static final String NO_HOME = "No home is set: stand where it should be, and press Our home is here";
    /** Further than this from where they wait they walk back, or are taken there (blocks). */
    static final double STRAY = 24.0;

    /** Home, as it is now for one of a player's: what it is, and where ("" level: nowhere). */
    record Place(Homeward.Home home, String level, double x, double y, double z) {
        static final Place NONE = new Place(Homeward.Home.NONE, "", 0.0, 0.0, 0.0);

        boolean near(Mob body, double reach) {
            return this.near(ShipBerths.name((ServerLevel) body.m_9236_()), body.m_20185_(), body.m_20186_(), body.m_20189_(), reach);
        }

        boolean near(String world, double px, double py, double pz, double reach) {
            double dx = px - this.x;
            double dy = py - this.y;
            double dz = pz - this.z;
            return this.home != Homeward.Home.NONE && this.level.equals(world) && dx * dx + dy * dy + dz * dz <= reach * reach;
        }
    }

    enum Why { TOLD, HURT, FRIGHT, BACK }

    private static final class Trip {
        final UUID owner;
        final long since;
        final Why why;
        boolean seen = true;
        double angle;
        boolean aimed;
        double x;
        double z;
        int still;

        Trip(UUID owner, long since, Why why) {
            this.owner = owner;
            this.since = since;
            this.why = why;
        }
    }

    /** One who keeps by the player. */
    private static final class Post {
        final ServerPlayer player;
        final boolean child;
        double[] went;
        long stuck = -1;
        long fists = -1;

        Post(ServerPlayer player, boolean child) {
            this.player = player;
            this.child = child;
        }
    }

    /** Those round one player: each in their place, and which way they face. */
    private static final class Circle {
        final List<Integer> grown = new ArrayList<>();
        final List<Integer> small = new ArrayList<>();
        double front;
        long elsewhere = -1;
        long looked = -1;
        long nextWord;
        int spoke = -1;
    }

    /** Somebody called to the player: when they are there, and until when they are waited for. */
    private record Call(UUID owner, long at, long until) {
    }

    /** Who came home and has not been spoken of yet. */
    private static final class Arrived {
        final List<String> names = new ArrayList<>();
        String place = "";
        long at;
    }

    private record Known(Place place, long at) {
    }

    private static final Map<Integer, Trip> TRIPS = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Post> POSTS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Circle> CIRCLES = WorldMemory.of(new HashMap<>());
    private static final Map<Integer, Long> STIRRED = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Call> CALLS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> GREETED = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Arrived> ARRIVED = WorldMemory.of(new HashMap<>());
    private static final Map<String, Known> HOMES = WorldMemory.of(new HashMap<>());

    private Homefront() {
    }

    // ------------------------------------------------------------------------------------------------------ home

    /** Where home is for one of {@code player}'s ({@code aboard}: they live on the ship). */
    static Place home(ServerPlayer player, boolean aboard) {
        long now = player.m_9236_().m_46467_();
        String key = player.m_20148_() + (aboard ? "+" : "-");
        Known known = HOMES.get(key);
        if (known == null || now - known.at >= KNOWN || now < known.at) {
            HOMES.put(key, known = new Known(find(player, aboard), now));
        }
        return known.place;
    }

    private static Place find(ServerPlayer player, boolean aboard) {
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID id = player.m_20148_();
        FamilyRoll.House house = FamilyRoll.clan(server, id).house;
        if (house != null && ShipBerths.level(server, house.level()) == null) {
            house = null;
        }
        BlockPos bed = player.m_8961_();
        FleetShip ship = FamilyShip.loaded(server, id);
        ShipBerths.Berth noted = ship != null ? null : FamilyShip.noted(server, id);
        Homeward.Home home = Homeward.home(aboard, ship != null || noted != null, house != null, bed != null);
        return switch (home) {
            case SHIP, BERTH -> ship != null ? new Place(home, ShipBerths.name((ServerLevel) ship.m_9236_()), ship.m_20185_(), ship.m_20186_(), ship.m_20189_())
                : new Place(home, noted.level(), noted.x(), noted.y(), noted.z());
            case HOUSE -> new Place(home, house.level(), house.x() + 0.5, house.y(), house.z() + 0.5);
            case BED -> new Place(home, player.m_8963_().m_135782_().toString(), bed.m_123341_() + 0.5, bed.m_123342_(), bed.m_123343_() + 0.5);
            case NONE -> Place.NONE;
        };
    }

    /** {@code owner}'s family has another home to go to: it is worked out anew. */
    static void moved(UUID owner) {
        HOMES.keySet().removeIf(key -> key.startsWith(owner.toString()));
    }

    static boolean aboard(Mob body, UUID owner) {
        return owner.toString().equals(ShipFamily.homeOf(body));
    }

    static boolean athome(Mob body, ServerPlayer player) {
        return ShipFamily.stands(body) || home(player, aboard(body, player.m_20148_())).near(body, Homeward.AT_HOME);
    }

    /** {@code player} makes this the family's home; what is said of it (null: it cannot be here). */
    static String settles(ServerPlayer player) {
        if (Decks.aboard(player) != null || player.m_20159_() || !player.m_20096_()) {
            return null;
        }
        MinecraftServer server = player.m_284548_().m_7654_();
        BlockPos at = player.m_20183_();
        FamilyRoll.clan(server, player.m_20148_()).house = new FamilyRoll.House(ShipBerths.name(player.m_284548_()), at.m_123341_(), at.m_123342_(), at.m_123343_());
        FamilyRoll.changed(server);
        moved(player.m_20148_());
        return "This is home now. Whoever is told to go home comes here; whoever lives aboard your ship goes there.";
    }

    // ------------------------------------------------------------------------------------------------------ where they wait

    /** Where {@code mob} waits ({x, y, z}); null: nowhere in particular. */
    public static double[] waits(Mob mob) {
        CompoundTag data = mob.getPersistentData();
        if (!data.m_128441_(WAITS)) {
            return null;
        }
        CompoundTag at = data.m_128469_(WAITS);
        return new double[] {at.m_128451_("X") + 0.5, at.m_128451_("Y"), at.m_128451_("Z") + 0.5};
    }

    private static void anchor(Mob mob, double x, double y, double z) {
        CompoundTag at = new CompoundTag();
        at.m_128405_("X", (int) Math.floor(x));
        at.m_128405_("Y", (int) Math.floor(y));
        at.m_128405_("Z", (int) Math.floor(z));
        mob.getPersistentData().m_128365_(WAITS, at);
    }

    /** {@code mob} waits about where it stands. */
    static void waitsHere(Mob mob) {
        anchor(mob, mob.m_20185_(), mob.m_20186_(), mob.m_20189_());
    }

    /** One of the family's own beat, every five seconds: written down where they are, and kept about where they were left. */
    public static void beat(PathfinderMob body, ServerLevel level, long now) {
        if (FamilyRoll.owner(body) == null) {
            return;
        }
        FamilyRoll.note(body, level, now);
        if (!ShipFamily.heels(body) && waits(body) == null && Decks.aboard(body) == null && !TRIPS.containsKey(body.m_19879_())
            && !POSTS.containsKey(body.m_19879_()) && !CarryServer.carried(body) && !body.m_20159_()) {
            anchor(body, body.m_20185_(), body.m_20186_(), body.m_20189_());
        }
    }

    /** Told to follow {@code mob} is nobody's to wait for any more, nor on its way home. */
    public static void follows(Mob mob) {
        CompoundTag data = mob.getPersistentData();
        data.m_128473_(SENT);
        data.m_128473_(WAITS);
        TRIPS.remove(mob.m_19879_());
    }

    // ------------------------------------------------------------------------------------------------------ going home

    /** Whether {@code body} is on its way home: nothing harms it. */
    public static boolean away(LivingEntity body) {
        return !TRIPS.isEmpty() && TRIPS.containsKey(body.m_19879_());
    }

    /** Whether {@code body}, one of a player's, has a home to go to now. */
    static boolean homed(Mob body, ServerPlayer player) {
        return home(player, aboard(body, player.m_20148_())).home() != Homeward.Home.NONE;
    }

    /** {@code body} sets out for home; false if there is none, or it is there already (then it stays there). */
    static boolean sends(Mob body, ServerPlayer player, Why why, long now) {
        if (away(body) || CarryServer.carried(body)) {
            return false;
        }
        UUID owner = player.m_20148_();
        if (why != Why.BACK) {
            if (!homed(body, player)) {
                return false;
            }
            still(body, player, now);
            body.getPersistentData().m_128473_(WAITS);
            if (athome(body, player)) {
                body.getPersistentData().m_128405_(SENT, THERE);
                if (!ShipFamily.stands(body)) {
                    anchor(body, body.m_20185_(), body.m_20186_(), body.m_20189_());
                }
                return false;
            }
        }
        if (body instanceof PathfinderMob mob) {
            Bonds.leaves(mob, now);
            quits(mob, now);
        }
        if (why != Why.BACK) {
            body.getPersistentData().m_128405_(SENT, GOING);
        }
        TRIPS.put(body.m_19879_(), new Trip(owner, now, why));
        return true;
    }

    /** Up from whatever they do, and no longer at the player's heels. */
    private static void still(Mob body, ServerPlayer player, long now) {
        FleetShip ship = Decks.aboard(body);
        if (ship != null) {
            FleetServer.rises(body, ship);
        }
        if (body.m_5803_()) {
            body.m_5796_();
        }
        body.m_8127_();
        Bedtime.ends(body);
        RomanceActs.end(body, player, now);
        if (body instanceof Civilian civilian) {
            civilian.follow("");
        } else if (body instanceof Child child) {
            child.follow(false);
        } else if (body instanceof SeaFighter fighter && fighter.following()) {
            fighter.sail(fighter.leader(), false);
        }
        Fear fear = Minds.fear(body);
        if (fear != null) {
            fear.calm(now);
        }
    }

    /** Its tick on the way home: true while it runs. */
    public static boolean goes(PathfinderMob body, ServerLevel level, long now) {
        Trip trip = TRIPS.isEmpty() ? null : TRIPS.get(body.m_19879_());
        if (trip == null) {
            if (!PathPace.beat(now, body, 20) || body.getPersistentData().m_128451_(SENT) != GOING) {
                return false;
            }
            UUID owner = FamilyRoll.owner(body); // (the world was closed while it ran)
            if (owner == null) {
                body.getPersistentData().m_128473_(SENT);
                return false;
            }
            if (level.m_7654_().m_6846_().m_11259_(owner) == null) {
                return false;
            }
            TRIPS.put(body.m_19879_(), trip = new Trip(owner, now, Why.TOLD));
        }
        ServerPlayer player = level.m_7654_().m_6846_().m_11259_(trip.owner);
        if (player == null) {
            TRIPS.remove(body.m_19879_());
            return false; // (their player is gone from the server: on with it when they are back)
        }
        if (PathPace.beat(now, body, 5)) {
            double off = player.m_9236_() == level ? Math.sqrt(player.m_20280_(body)) : 1.0e6;
            trip.seen = off < 64.0 && faces(player, body) && Minds.sees(body, player, trip.seen, now);
            long t = now - trip.since;
            if (Homeward.gone(t, off, trip.seen)) {
                if (arrives(body, level, player, trip, now) || t > Homeward.MOST * 3L) {
                    TRIPS.remove(body.m_19879_());
                    return true;
                }
            }
            leg(body, player, trip, level, now);
        }
        return true;
    }

    /** Whether {@code player} looks toward {@code body}, more or less. */
    private static boolean faces(ServerPlayer player, LivingEntity body) {
        Vec3 look = player.m_20154_();
        double dx = body.m_20185_() - player.m_20185_();
        double dz = body.m_20189_() - player.m_20189_();
        return look.f_82479_ * dx + look.f_82481_ * dz > 0.25 * Math.hypot(dx, dz);
    }

    /** A leg of its way: from what is after them, else toward home, else out of the player's sight. */
    private static void leg(PathfinderMob body, ServerPlayer player, Trip trip, ServerLevel level, long now) {
        if (Decks.aboard(body) != null || body instanceof Child child && !child.age().walks()) {
            return; // (no room to run on a deck; the smallest cannot)
        }
        if (!trip.aimed) {
            trip.aimed = true;
            LivingEntity foe = Bonds.foe(player, body, 40.0);
            Place home = home(player, aboard(body, trip.owner));
            Vec3 look = player.m_20154_();
            double x = -look.f_82479_;
            double z = -look.f_82481_;
            if (foe != null) {
                x = body.m_20185_() - foe.m_20185_();
                z = body.m_20189_() - foe.m_20189_();
            } else if (home.near(body, 1.0e6)) {
                x = home.x() - body.m_20185_();
                z = home.z() - body.m_20189_();
            }
            trip.angle = Math.atan2(z, x);
        }
        double mx = body.m_20185_() - trip.x;
        double mz = body.m_20189_() - trip.z;
        trip.still = mx * mx + mz * mz < 0.05 ? trip.still + 1 : 0;
        trip.x = body.m_20185_();
        trip.z = body.m_20189_();
        if (trip.still > 2) {
            trip.angle += 0.9; // a wall, or water: another way
            trip.still = 0;
            body.m_21573_().m_26573_();
        }
        if (body.m_21573_().m_26571_() && Minds.take(MindBudget.Cost.PATH, now)) {
            body.m_21573_().m_26519_(body.m_20185_() + Math.cos(trip.angle) * 14.0, body.m_20186_(), body.m_20189_() + Math.sin(trip.angle) * 14.0, Homeward.RUNS);
        }
    }

    /** Out of sight: there. False if there is nowhere to be now. */
    private static boolean arrives(PathfinderMob body, ServerLevel level, ServerPlayer player, Trip trip, long now) {
        if (trip.why == Why.BACK) {
            double[] at = waits(body);
            if (at != null && level.m_143340_(BlockPos.m_274561_(at[0], at[1], at[2]))) {
                puff(body, level, trip.seen);
                put(body, level, at[0], at[1], at[2], 0);
            }
            return true;
        }
        Place home = home(player, aboard(body, trip.owner));
        if (home.home() == Homeward.Home.NONE) {
            body.getPersistentData().m_128473_(SENT);
            return true;
        }
        boolean here = home.level().equals(ShipBerths.name(level));
        String name = FamilyRoll.name(body);
        puff(body, level, trip.seen);
        body.getPersistentData().m_128405_(SENT, THERE);
        body.m_21573_().m_26573_();
        if (home.home().ship()) {
            FleetShip ship = here ? FamilyShip.loaded(level.m_7654_(), trip.owner) : null;
            if (ship != null && ship.m_9236_() == level && ship.ready() && ship.walkable()) {
                ship.bringAboard(body);
            } else if (!FamilyRoll.keeps(body, FamilyRoll.Where.ABOARD, level, now)) {
                return false;
            }
        } else if (here && level.m_143340_(BlockPos.m_274561_(home.x(), home.y(), home.z()))) {
            put(body, level, home.x(), home.y(), home.z(), body.m_19879_());
            anchor(body, home.x(), home.y(), home.z());
        } else {
            anchor(body, home.x(), home.y(), home.z());
            if (!FamilyRoll.keeps(body, FamilyRoll.Where.HOME, level, now)) {
                return false;
            }
        }
        arrived(player, name, home.home().place, now);
        return true;
    }

    /** {@code mob}, brought in where its home is, at home. */
    static void settled(Mob mob, ServerLevel level, Place home) {
        put(mob, level, home.x(), home.y(), home.z(), mob.m_19879_());
        anchor(mob, home.x(), home.y(), home.z());
        mob.getPersistentData().m_128405_(SENT, THERE);
    }

    private static void arrived(ServerPlayer player, String name, String place, long now) {
        Arrived arrived = ARRIVED.computeIfAbsent(player.m_20148_(), id -> new Arrived());
        if (arrived.names.isEmpty()) {
            arrived.at = now + TELLS;
        }
        arrived.names.add(name);
        arrived.place = arrived.place.isEmpty() || arrived.place.equals(place) ? place : "safe";
    }

    private static void puff(Mob body, ServerLevel level, boolean seen) {
        if (seen) {
            level.m_8767_(ParticleTypes.f_123796_, body.m_20185_(), body.m_20186_() + 0.7, body.m_20189_(), 9, 0.25, 0.45, 0.25, 0.02);
        }
    }

    /** {@code mob} set on its feet at (x, y, z), or beside it where there is room ({@code turn}: a side of its own to begin at). */
    static void put(Mob mob, ServerLevel level, double x, double y, double z, int turn) {
        double[] at = room(mob, level, x, y, z, turn);
        set(mob, at == null ? new double[] {x, y, z} : at);
    }

    /** The same, only where there is room for it; false: there is none, and it stays where it is. */
    static boolean fits(Mob mob, ServerLevel level, double x, double y, double z, int turn) {
        double[] at = room(mob, level, x, y, z, turn);
        if (at != null) {
            set(mob, at);
        }
        return at != null;
    }

    private static void set(Mob mob, double[] at) {
        mob.m_6021_(at[0], at[1], at[2]);
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        mob.m_21573_().m_26573_();
    }

    /** Where there is room for {@code mob} at (x, y, z) or a step beside it, with a floor under it; null if there is none. */
    private static double[] room(Mob mob, ServerLevel level, double x, double y, double z, int turn) {
        double w = mob.m_20205_() / 2.0;
        for (int i = 0; i < 12; i++) {
            double a = (turn + i) * 2.399963;
            double r = i < 8 ? 1.25 : 2.1;
            for (double up : new double[] {0.0, 1.0, -1.0}) {
                double nx = x + Math.cos(a) * r;
                double nz = z + Math.sin(a) * r;
                double ny = y + up;
                if (level.m_45756_(mob, new net.minecraft.world.phys.AABB(nx - w, ny + 0.01, nz - w, nx + w, ny + mob.m_20206_(), nz + w))
                    && !level.m_45756_(mob, new net.minecraft.world.phys.AABB(nx - w, ny - 0.55, nz - w, nx + w, ny - 0.01, nz + w))) {
                    return new double[] {nx, ny, nz};
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ frightened

    /**
     * {@code body} heard of what {@code by} did, and it is a player's own: near the player it keeps to them, at home it stays in, and
     * anywhere else it goes home. False: it takes fright as anybody would (no home to go to, or it is at the door).
     */
    static boolean holds(LivingEntity body, LivingEntity by) {
        if (!(body instanceof PathfinderMob mob) || !(body.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        UUID owner = FamilyRoll.owner(mob);
        if (owner == null) {
            return false;
        }
        if (away(mob) || ShipFamily.stands(mob)) {
            return true;
        }
        ServerPlayer player = level.m_7654_().m_6846_().m_11259_(owner);
        if (player == null) {
            return false;
        }
        long now = level.m_46467_();
        boolean home = athome(mob, player);
        boolean sent = mob.getPersistentData().m_128451_(SENT) > 0;
        if (!sent && player.m_9236_() == level && player.m_6084_() && !player.m_5833_() && player.m_20280_(mob) < Homeward.NEAR * Homeward.NEAR) {
            STIRRED.put(mob.m_19879_(), now);
            return true;
        }
        if (home) {
            return by.m_20280_(mob) > Homeward.AT_THE_DOOR * Homeward.AT_THE_DOOR;
        }
        return sends(mob, player, Why.FRIGHT, now);
    }

    /** Something is after its player and it lost them, or is hurt: what server/Bonds leaves to the family's own ways. False: none of theirs. */
    static boolean parted(PathfinderMob body, ServerPlayer player, boolean hurt, long now) {
        if (hurt) {
            return sends(body, player, Why.HURT, now);
        }
        STIRRED.put(body.m_19879_(), now);
        return true;
    }

    /** One struck, and badly hurt by now: home, if there is one (npc/Civilian, Child and SeaFighter as they are hurt). */
    public static void struck(PathfinderMob body) {
        float left = body.m_21223_() / Math.max(1.0F, body.m_21233_());
        if (left > (body instanceof Child child && child.blow() <= 0.0F ? Homeward.HURT_CHILD : Homeward.HURT) || !body.m_6084_()
            || !(body.m_9236_() instanceof ServerLevel level) || away(body) || ShipFamily.stands(body)) {
            return;
        }
        UUID owner = FamilyRoll.owner(body);
        ServerPlayer player = owner == null ? null : level.m_7654_().m_6846_().m_11259_(owner);
        if (player != null && sends(body, player, Why.HURT, level.m_46467_())) {
            say(body, player, "hurthome");
        }
    }

    // ------------------------------------------------------------------------------------------------------ by the player's side

    /** Its tick while the island is hot for its player: true while it keeps by them. */
    public static boolean rallies(PathfinderMob body, ServerLevel level, long now) {
        Post post = POSTS.isEmpty() ? null : POSTS.get(body.m_19879_());
        if (PathPace.beat(now, body, 10)) {
            ServerPlayer player = wanted(body, level, post != null, now);
            if (player == null || post != null && post.player != player) {
                if (post != null) {
                    quits(body, now);
                    parts(body, post.player, now);
                }
                return false;
            }
            if (post == null) {
                post = joins(body, player, now);
            }
        }
        if (post == null) {
            return false;
        }
        if (ShipFamily.talking(body, now)) {
            return false; // the player has a word with it
        }
        keeps(body, post, level, now);
        return true;
    }

    private static boolean stirred(LivingEntity body, long now) {
        Long at = STIRRED.isEmpty() ? null : STIRRED.get(body.m_19879_());
        if (at != null && now - at > Homeward.ALARM) {
            STIRRED.remove(body.m_19879_());
            return false;
        }
        return at != null;
    }

    /** The player {@code body} keeps by now; null: nobody. */
    private static ServerPlayer wanted(PathfinderMob body, ServerLevel level, boolean on, long now) {
        UUID owner = FamilyRoll.owner(body);
        if (owner == null || !(level.m_46003_(owner) instanceof ServerPlayer player)) {
            return null;
        }
        boolean stirred = stirred(body, now);
        if (WantedServer.heat(player) < Homeward.HEAT && !stirred || !player.m_6084_() || player.m_5833_() || player.m_5803_() || Decks.aboard(player) != null
            || player.m_20202_() instanceof FleetShip || body instanceof Child child && !child.age().walks() || !Bonds.able(body, now)
            || !stirred && Hearts.out(body)) {
            return null;
        }
        double off = player.m_20280_(body);
        if (!on && !ShipFamily.heels(body) && off > Homeward.NEAR * Homeward.NEAR) {
            return null;
        }
        return Homeward.rallies(WantedServer.heat(player), stirred, !stirred && athome(body, player), body.getPersistentData().m_128451_(SENT) > 0, false)
            ? player : null;
    }

    private static Post joins(PathfinderMob body, ServerPlayer player, long now) {
        Post post = new Post(player, body instanceof Child child && child.age() != ChildRules.Age.GROWN);
        POSTS.put(body.m_19879_(), post);
        Circle circle = CIRCLES.get(player.m_20148_());
        if (circle == null) {
            CIRCLES.put(player.m_20148_(), circle = new Circle());
            circle.front = player.m_146908_();
            circle.nextWord = now;
        }
        List<Integer> row = post.child ? circle.small : circle.grown;
        if (!row.contains(body.m_19879_())) {
            row.add(body.m_19879_());
        }
        Fear fear = Minds.fear(body);
        if (fear != null) {
            fear.calm(now);
        }
        Bedtime.ends(body);
        body.m_21573_().m_26573_();
        if (now >= circle.nextWord) {
            says(body, player, circle, post, "rally", now);
        }
        return post;
    }

    /** It leaves the player's side. */
    private static void quits(PathfinderMob body, long now) {
        Post post = POSTS.remove(body.m_19879_());
        if (post == null) {
            return;
        }
        Circle circle = CIRCLES.get(post.player.m_20148_());
        if (circle != null) {
            circle.grown.remove((Integer) body.m_19879_());
            circle.small.remove((Integer) body.m_19879_());
            if (circle.grown.isEmpty() && circle.small.isEmpty()) {
                CIRCLES.remove(post.player.m_20148_());
            }
        }
        if (((Acts) body).gesture().bond()) {
            ((Acts) body).act(Gesture.NONE, now);
        }
        body.m_21573_().m_26573_();
    }

    /** No longer by the player's side: aboard with them if they went aboard their ship; back to where it waited before, if it is over. */
    private static void parts(PathfinderMob body, ServerPlayer player, long now) {
        if (WantedServer.heat(player) >= Homeward.HEAT || stirred(body, now)) {
            FleetShip ship = Decks.aboard(player);
            if (ship != null && player.m_20148_().equals(ship.owner) && ship.walkable() && Bonds.able(body, now) && player.m_20280_(body) < STRAY * STRAY) {
                ship.bringAboard(body);
            }
            return;
        }
        double[] at = waits(body);
        if (at != null && !ShipFamily.heels(body) && Decks.aboard(body) == null && body.m_6084_() && player.m_9236_() == body.m_9236_()
            && body.m_20275_(at[0], at[1], at[2]) > STRAY * STRAY && !Bonds.on(body)) {
            sends(body, player, Why.BACK, now);
        }
    }

    private static void keeps(PathfinderMob body, Post post, ServerLevel level, long now) {
        ServerPlayer player = post.player;
        Circle circle = CIRCLES.get(player.m_20148_());
        if (circle == null) {
            return;
        }
        if (circle.looked != now) {
            circle.looked = now;
            turns(circle, player.m_146908_(), now);
        }
        double far = Math.sqrt(player.m_20280_(body));
        if (far > ChildRules.CATCH_UP) {
            if (player.m_20096_()) {
                double[] at = Homeward.spot(player.m_20185_(), player.m_20189_(), circle.front, post.child, place(circle, post, body));
                put(body, level, at[0], player.m_20186_(), at[1], body.m_19879_());
            }
            post.went = null;
            return;
        }
        double[] spot = Homeward.spot(player.m_20185_(), player.m_20189_(), circle.front, post.child, place(circle, post, body));
        double off = Math.hypot(spot[0] - body.m_20185_(), spot[1] - body.m_20189_());
        boolean there = off < (post.went == null ? 1.3 : 0.75) || now < post.stuck;
        Acts acts = (Acts) body;
        if (!there) {
            boolean moved = post.went == null || Math.hypot(post.went[0] - spot[0], post.went[1] - spot[1]) > 0.9;
            if ((moved || body.m_21573_().m_26571_()) && PathPace.beat(now, body, 5) && Minds.take(MindBudget.Cost.PATH, now)) {
                if (body.m_21573_().m_26519_(spot[0], player.m_20096_() ? player.m_20186_() : body.m_20186_(), spot[1], off > 8.0 ? 1.5 : off > 3.0 ? 1.3 : 1.0)) {
                    post.went = spot;
                } else {
                    post.stuck = now + STUCK;
                }
            }
            if (acts.gesture().bond()) {
                acts.act(Gesture.NONE, now);
            }
        } else {
            if (post.went != null) {
                post.went = null;
                body.m_21573_().m_26573_();
            }
            poses(body, post, circle, now);
        }
        if (now >= circle.nextWord && far < 8.0 && (circle.spoke != body.m_19879_() || circle.grown.size() + circle.small.size() < 2)) {
            says(body, player, circle, post, "insist", now);
        }
    }

    private static int place(Circle circle, Post post, LivingEntity body) {
        return Math.max(0, (post.child ? circle.small : circle.grown).indexOf(body.m_19879_()));
    }

    private static void turns(Circle circle, double yaw, long now) {
        if (!Homeward.elsewhere(circle.front, yaw)) {
            circle.elsewhere = -1;
        } else if (circle.elsewhere < 0) {
            circle.elsewhere = now;
        } else if (Homeward.turns(circle.front, yaw, now - circle.elsewhere)) {
            circle.front = yaw;
            circle.elsewhere = -1;
        }
    }

    /** Where it wants to be: watching what is ahead, now and then the player; the fists up, or down behind them, while there is reason to. */
    private static void poses(PathfinderMob body, Post post, Circle circle, long now) {
        double r = Math.toRadians(circle.front);
        double x = post.player.m_20185_() - Math.sin(r) * 12.0;
        double z = post.player.m_20189_() + Math.cos(r) * 12.0;
        Bonds.turn(body, x, z, 12.0F);
        if (Math.floorMod(now / 50L + body.m_19879_(), 4L) == 0L) {
            body.m_21563_().m_24960_(post.player, 14.0F, 20.0F);
        } else {
            body.m_21563_().m_24946_(x, body.m_146892_().f_82480_, z);
        }
        boolean alarm = stirred(body, now) || Bonds.troubled(post.player);
        Gesture gesture = post.child ? alarm || Math.floorMod(now / 100L + body.m_19879_(), 3L) != 0L ? Gesture.SHELTER : Gesture.NONE
            : (alarm || now < post.fists) && HakiAwe.temper(body) != SeaTalk.Temper.TIMID ? Gesture.FISTS : Gesture.NONE;
        Acts acts = (Acts) body;
        if ((acts.gesture() == Gesture.NONE || acts.gesture().bond())
            && (acts.gesture() != gesture || gesture != Gesture.NONE && (now - acts.gestureStart() & 0x3FFFFFFF) > 1150)) {
            acts.act(gesture, now);
        }
    }

    private static void says(LivingEntity body, ServerPlayer player, Circle circle, Post post, String word, long now) {
        if (!Minds.take(MindBudget.Cost.VOICE, now)) {
            return;
        }
        circle.nextWord = now + Homeward.WORD + body.m_217043_().m_188503_(Homeward.WORD);
        circle.spoke = body.m_19879_();
        post.fists = now + 90;
        say(body, player, word);
    }

    /** {@code body}'s words to {@code player} (talk/kin.txt). */
    static void say(LivingEntity body, ServerPlayer player, String word) {
        String line = line(body, player, word);
        if (!line.isEmpty()) {
            NpcBarks.quiet(body);
            Bubbles.say(body, line);
        }
    }

    static String line(LivingEntity body, ServerPlayer player, String word) {
        if (body instanceof Child child && !child.age().talks()) {
            return "";
        }
        String called = body instanceof Child child ? child.parentFemale() ? "Mom" : "Dad" : player.m_36316_().getName();
        Awe.Who who = HakiAwe.who(player, body);
        if (who == Awe.Who.LOVE && word.equals("insist") && !Bonds.willing(body)) {
            word = "keeps"; // they stand there all the same
        }
        return KinLines.pick(who == Awe.Who.LOVE || who == Awe.Who.CHILD ? who : Awe.Who.CREW, word, HakiAwe.temper(body).name(),
            body.m_217043_().m_188503_(1 << 20), called);
    }

    // ------------------------------------------------------------------------------------------------------ what the talk has

    /** What {@code npc}, one of {@code player}'s own, can be told about going home (npc/SeaTalk.Context: GOES, HOT, HERE); 0 for anyone else. */
    static int offered(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof PathfinderMob mob) || !player.m_20148_().equals(FamilyRoll.owner(mob))) {
            return 0;
        }
        long now = player.m_9236_().m_46467_();
        boolean hot = stirred(mob, now) || Bonds.on(mob) || Bonds.troubled(player);
        boolean warm = WantedServer.heat(player) >= Homeward.HEAT;
        boolean home = athome(mob, player);
        boolean goes = !home && homed(mob, player);
        boolean here = !hot && !warm && !FamilyServer.partnerOf(mob).isEmpty() && player.m_20096_() && Decks.aboard(player) == null
            && !house(player, Homeward.AT_HOME / 2.0);
        return (goes ? SeaTalk.Context.GOES : 0) | (hot && !home ? SeaTalk.Context.HOT : 0) | (warm ? SeaTalk.Context.WARM : 0)
            | (here ? SeaTalk.Context.HERE : 0) | Ashore.offered(player, npc);
    }

    /** Whether {@code npc} keeps by the player because the island is hot for them: that is what it speaks of first. */
    static boolean presses(LivingEntity npc) {
        return POSTS.containsKey(npc.m_19879_());
    }

    /** Whether the home {@code player} set is within {@code reach} of them. */
    static boolean house(ServerPlayer player, double reach) {
        FamilyRoll.House house = FamilyRoll.clan(player.m_284548_().m_7654_(), player.m_20148_()).house;
        return house != null && house.level().equals(ShipBerths.name(player.m_284548_()))
            && player.m_20275_(house.x() + 0.5, house.y(), house.z() + 0.5) <= reach * reach;
    }

    /** {@code player} tells {@code npc} to go home. */
    static void told(ServerPlayer player, LivingEntity npc) {
        if (npc instanceof Mob mob && sends(mob, player, Why.TOLD, player.m_9236_().m_46467_())) {
            say(npc, player, "gohome");
        }
    }

    /** Everybody of {@code player}'s sent home, or called to them ({@code come}), wherever they are; how many. */
    static int everyone(ServerPlayer player, boolean come) {
        MinecraftServer server = player.m_284548_().m_7654_();
        long now = player.m_9236_().m_46467_();
        int n = 0;
        int said = 0;
        for (FamilyRoll.One one : new ArrayList<>(FamilyRoll.clan(server, player.m_20148_()).people.values())) {
            if (come) {
                n += calls(player, one.id, now) ? 1 : 0;
                continue;
            }
            Mob mob = FamilyRoll.body(server, one.id);
            if (mob == null) {
                FamilyRoll.sent(player, one.id);
                n++;
            } else if (sends(mob, player, Why.TOLD, now)) {
                n++;
                if (said++ < 2) {
                    say(mob, player, "gohome"); // (not all of them at once)
                }
            }
        }
        return n;
    }

    // ------------------------------------------------------------------------------------------------------ called

    /** One of {@code player}'s called to them, wherever they are; false if they are nobody of theirs. */
    static boolean calls(ServerPlayer player, UUID id, long now) {
        MinecraftServer server = player.m_284548_().m_7654_();
        Mob mob = FamilyRoll.body(server, id);
        if (mob != null && !player.m_20148_().equals(FamilyRoll.owner(mob)) || mob == null && FamilyRoll.one(server, player.m_20148_(), id) == null) {
            return false;
        }
        if (mob != null && CarryServer.carried(mob)) {
            return true;
        }
        if (mob != null && mob.m_9236_() == player.m_9236_() && mob.m_20280_(player) < Homeward.WALKS * Homeward.WALKS && Decks.aboard(mob) == Decks.aboard(player)) {
            still(mob, player, now);
            heels(mob, player);
            say(mob, player, "comes");
            return true;
        }
        CALLS.put(id, new Call(player.m_20148_(), now + Homeward.COMES, now + LATEST));
        return true;
    }

    /** By {@code player}'s side from now on. */
    static void heels(Mob mob, ServerPlayer player) {
        follows(mob);
        if (mob instanceof Civilian civilian) {
            if (!FamilyServer.partnerOf(mob).isEmpty()) {
                civilian.follow(player.m_20148_().toString());
            }
        } else if (mob instanceof Child child) {
            child.follow(true);
        } else if (mob instanceof SeaFighter fighter) {
            fighter.sail(player.m_20148_().toString(), true);
        }
    }

    /** One called is due: 1 there, 0 not yet, -1 nowhere to be found. */
    private static int comes(ServerPlayer player, UUID id, long now) {
        if (!player.m_6084_() || player.m_5833_() || !player.m_20096_() && Decks.aboard(player) == null) {
            return 0; // (once the player stands somewhere one can stand)
        }
        ServerLevel level = player.m_284548_();
        MinecraftServer server = level.m_7654_();
        Mob mob = FamilyRoll.body(server, id);
        double[] at = {player.m_20185_(), player.m_20186_(), player.m_20189_()};
        if (mob != null) {
            if (CarryServer.carried(mob)) {
                return 1;
            }
            still(mob, player, now);
            Bonds.leaves((PathfinderMob) mob, now);
            if (mob.m_9236_() == level) {
                set(mob, player, level);
                return 1;
            }
            if (!FamilyRoll.keeps(mob, FamilyRoll.Where.HOME, (ServerLevel) mob.m_9236_(), now)) {
                return 0;
            }
        }
        mob = FamilyRoll.called(player, id, level, at);
        if (mob == null) {
            return FamilyRoll.seeking(player.m_20148_()) || FamilyRoll.remembered(server, player.m_20148_(), id) ? 0 : -1;
        }
        set(mob, player, level);
        return 1;
    }

    private static void set(Mob mob, ServerPlayer player, ServerLevel level) {
        FleetShip ship = Decks.aboard(player);
        if (ship != null && player.m_20148_().equals(ship.owner) && ship.walkable()) {
            ship.bringAboard(mob);
        } else {
            put(mob, level, player.m_20185_(), player.m_20186_(), player.m_20189_(), mob.m_19879_());
        }
        heels(mob, player);
        long now = level.m_46467_();
        Long last = GREETED.get(player.m_20148_());
        if (last == null || now - last > 30 || now < last) {
            GREETED.put(player.m_20148_(), now); // (several of them called at once: one speaks)
            say(mob, player, "comes");
        }
    }

    /** One of {@code player}'s, wherever they are, sent home from afar (the family's page); what is said of it. */
    static String sendsFar(ServerPlayer player, UUID id, long now) {
        MinecraftServer server = player.m_284548_().m_7654_();
        CALLS.remove(id);
        Mob mob = FamilyRoll.body(server, id);
        if (mob != null) {
            if (!player.m_20148_().equals(FamilyRoll.owner(mob))) {
                return "";
            }
            if (!homed(mob, player)) {
                return NO_HOME;
            }
            if (sends(mob, player, Why.TOLD, now)) {
                say(mob, player, "gohome");
                return FamilyRoll.name(mob) + " is on the way home";
            }
            return FamilyRoll.name(mob) + " is at home already";
        }
        return FamilyRoll.sent(player, id);
    }

    /** {@code player} looks for {@code id}: near enough, they glow for a while. */
    static boolean shows(ServerPlayer player, UUID id) {
        Mob mob = FamilyRoll.body(player.m_284548_().m_7654_(), id);
        if (mob == null || mob.m_9236_() != player.m_9236_()) {
            return false;
        }
        mob.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19619_, SHOWN, 0, false, false, false));
        return true;
    }

    @SubscribeEvent
    public static void homeTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level != level.m_7654_().m_129783_()) {
            return;
        }
        MinecraftServer server = level.m_7654_();
        long now = level.m_46467_();
        if (!CALLS.isEmpty() && now % 5 == 0) {
            for (Map.Entry<UUID, Call> e : new ArrayList<>(CALLS.entrySet())) {
                Call call = e.getValue();
                ServerPlayer player = server.m_6846_().m_11259_(call.owner());
                if (player == null || now < call.at()) {
                    if (player == null) {
                        CALLS.remove(e.getKey());
                    }
                    continue;
                }
                int there = comes(player, e.getKey(), player.m_9236_().m_46467_());
                if (there != 0 || now > call.until()) {
                    CALLS.remove(e.getKey());
                    if (there < 1) {
                        Say.hint(player, Say.Look.FAMILY, there < 0 ? "Nobody of that name is anywhere to be found" : "They could not come: try again where there is room");
                    }
                }
            }
        }
        if (!ARRIVED.isEmpty() && now % 10 == 0) {
            ARRIVED.entrySet().removeIf(e -> {
                Arrived arrived = e.getValue();
                if (now < arrived.at) {
                    return false;
                }
                ServerPlayer player = server.m_6846_().m_11259_(e.getKey());
                if (player != null) {
                    Say.to(player, Say.Look.FAMILY, "Home", Homeward.names(arrived.names) + (arrived.names.size() == 1 ? " is " : " are ") + arrived.place);
                }
                return true;
            });
        }
        if (now % 20 == 0) {
            for (ServerPlayer player : server.m_6846_().m_11314_()) {
                FamilyRoll.settles(player, player.m_9236_().m_46467_());
            }
        }
    }

    /** Whoever leaves the world is by nobody's side. */
    @SubscribeEvent
    public static void homeLeft(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel)) {
            return;
        }
        if (event.getEntity() instanceof PathfinderMob body && !(POSTS.isEmpty() && TRIPS.isEmpty() && STIRRED.isEmpty())) {
            Post post = POSTS.remove(body.m_19879_());
            Circle circle = post == null ? null : CIRCLES.get(post.player.m_20148_());
            if (circle != null) {
                circle.grown.remove((Integer) body.m_19879_());
                circle.small.remove((Integer) body.m_19879_());
            }
            TRIPS.remove(body.m_19879_());
            STIRRED.remove(body.m_19879_());
        } else if (event.getEntity() instanceof ServerPlayer player) {
            CIRCLES.remove(player.m_20148_());
            moved(player.m_20148_());
        }
    }
}
