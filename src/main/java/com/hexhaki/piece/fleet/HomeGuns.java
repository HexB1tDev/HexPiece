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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.KrakenTentacle;
import com.hexhaki.piece.npc.SeaBeast;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.server.Bubbles;
import com.hexhaki.piece.server.ShipFamily;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A player's ship defended by those who live aboard her: with an enemy about (a ship of the sea's own that has taken her for its foe, a sea
 * beast hunting someone aboard, the Kraken's arms round her) the grown among them go to the guns that bear on it, load them out of the
 * cannonballs in the ship's own chests, one ball a barrel, and fire them as a sea ship's gunners do (fleet/CrewPosts deals the guns,
 * FleetShip.layAt lays them). They leave every gun a player is at, or wants, to the player; they never fire on a ship the ship's people are
 * aboard, nor where a ball would burst among them; without a cannonball left aboard they go below. The server's.
 */
final class HomeGuns {
    /** How often they look about them for an enemy, and for a gun (ticks). */
    static final int LOOK_EVERY = 20;
    /** How long after the last of an enemy they stay at the guns (ticks). */
    static final int STAND_DOWN = 200;
    /** How long a ball takes them from the chest to the barrel (ticks). */
    static final int LOADING = 24;
    /** How far past the two hulls an enemy ship is one (blocks), and how near a beast or the Kraken's arm must be. */
    static final double SHIPS = SeaBattle.RANGE + 16.0;
    static final double BEASTS = 64.0;
    static final double ARMS = 40.0;
    /** A ball bursts no nearer than this to anyone of the ship's (blocks). */
    static final double CLEAR = 7.0;

    private HomeGuns() {
    }

    /** One tick of {@code ship}: who is at which gun is settled once a second. */
    static void tick(FleetShip ship, ServerLevel level) {
        if (ship.natural || ship.owner == null || (ship.age + ship.m_19879_()) % LOOK_EVERY != 0) {
            return;
        }
        Entity foe = ship.solid() ? enemy(ship, level) : null;
        ship.homeFoe = foe;
        ship.boarded = ship.solid() && fight(ship);
        if (foe != null) {
            ship.homeFoeAt = ship.age;
        }
        if (ship.type.guns.isEmpty()) {
            return;
        }
        boolean quarters = foe != null || ship.homeFoeAt >= 0 && ship.age - ship.homeFoeAt < STAND_DOWN;
        List<Mob> hands = new ArrayList<>();
        for (Mob mob : ShipFamily.people(ship, level)) {
            boolean free = quarters && ShipFamily.gunner(mob, level.m_46467_()) && ship.boarderNear(mob) == null
                && (mob.m_20202_() == ship || Decks.aboard(mob) == ship);
            if (free) {
                hands.add(mob);
            } else {
                stand(ship, mob);
            }
        }
        if (!hands.isEmpty()) {
            deal(ship, level, foe, hands);
        }
    }

    /** Whether one of the sea's fighters aboard {@code ship} fights someone aboard her. */
    private static boolean fight(FleetShip ship) {
        for (Entity e : ship.aboard) {
            if (e instanceof SeaFighter fighter && fighter.fighting() && ship.boarderNear(fighter) != null) {
                return true;
            }
        }
        return false;
    }

    /** {@code mob} off the gun it holds, if it holds one. */
    static void stand(FleetShip ship, Mob mob) {
        if (ship.posts.containsKey(mob.m_20148_()) || manning(ship, mob)) {
            ship.leavePost(mob);
        }
    }

    /** Whether {@code mob} is at a gun of hers (one it had when the world was last left, too: its post is not kept). */
    private static boolean manning(FleetShip ship, Mob mob) {
        for (int g = 1; mob.m_20202_() == ship && g <= ship.type.guns.size() && g < ship.stationRider.length; g++) {
            if (ship.stationRider[g] == mob.m_19879_()) {
                return true;
            }
        }
        return false;
    }

    private static void deal(FleetShip ship, ServerLevel level, Entity foe, List<Mob> hands) {
        int guns = ship.type.guns.size();
        boolean balls = balls(ship) > 0;
        boolean[] usable = new boolean[guns];
        boolean[] bears = new boolean[guns];
        double[] l = new double[3];
        if (foe != null) {
            ship.frame.toLocal(foe.m_20185_(), foe.m_20186_(), foe.m_20189_(), l);
        }
        for (int g = 0; g < guns; g++) {
            ShipType.Point at = ship.stationPoint(g + 1);
            boolean taken = ship.stationRider[g + 1] >= 0 && level.m_6815_(ship.stationRider[g + 1]) instanceof Player;
            usable[g] = at != null && !taken && !ship.ancient(g) && (balls || ship.gunLoad[g] > 0);
            bears[g] = usable[g] && foe != null && SeaBattle.bears(ship.type.guns.get(g), l[0] - at.x(), l[2] - at.z());
        }
        int[] holding = new int[hands.size()];
        double[][] way = new double[hands.size()][guns];
        for (int k = 0; k < hands.size(); k++) {
            Mob mob = hands.get(k);
            Integer post = ship.posts.get(mob.m_20148_());
            holding[k] = post != null && ship.isGun(post) && usable[post - 1] ? post - 1 : CrewPosts.NONE;
            ship.frame.toLocal(mob.m_20185_(), mob.m_20186_(), mob.m_20189_(), l);
            for (int g = 0; g < guns; g++) {
                ShipType.Point at = ship.stationPoint(g + 1);
                way[k][g] = at == null ? Double.MAX_VALUE : Math.hypot(at.x() - l[0], at.z() - l[2]) + 2.0 * Math.abs(at.y() - l[1]);
            }
        }
        int[] dealt = CrewPosts.deal(bears, holding, way);
        for (int k = 0; k < hands.size(); k++) {
            Mob mob = hands.get(k);
            // to a gun that bears; at the one it holds it stays while the ship comes about
            int gun = dealt[k] != CrewPosts.NONE && (bears[dealt[k]] || dealt[k] == holding[k]) ? dealt[k] : CrewPosts.NONE;
            if (gun != CrewPosts.NONE && gun == holding[k]) {
                continue;
            }
            stand(ship, mob);
            if (gun != CrewPosts.NONE) {
                DeckHome.brushDown(mob, level.m_46467_());
                ship.rise(mob);
                ship.posts.put(mob.m_20148_(), gun + 1);
            }
        }
    }

    /** {@code hand} at gun {@code g} this tick: loads it, lays it on the enemy and fires it. */
    static void work(FleetShip ship, ServerLevel level, int g, Mob hand, double[] l, double[] aim) {
        ShipType.Gun gun = ship.type.guns.get(g);
        int capacity = Gunnery.capacity(gun);
        if (ship.gunLoad[g] < capacity && ship.gunReload[g] == 0) {
            boolean left = balls(ship) > 0;
            if (left) {
                if ((ship.age + g * 7) % LOADING == 0 && take(ship)) {
                    ship.gunLoad[g]++;
                    hand.m_21011_(InteractionHand.MAIN_HAND, true);
                    FleetSounds.at(level, hand.m_20185_(), hand.m_20186_() + 1.0, hand.m_20189_(), FleetSounds.LOAD, 1.0F,
                        0.9F + level.m_213780_().m_188501_() * 0.2F);
                }
                return;
            }
            if (ship.gunLoad[g] == 0) {
                ship.leavePost(hand);
                Bubbles.say(hand, ShipFamily.outOfBalls(hand, ship, level));
                return;
            }
        }
        Entity foe = ship.homeFoe;
        if (foe == null || !foe.m_6084_() || !clear(ship, level, foe)) {
            return;
        }
        if (foe instanceof FleetShip f) {
            if (f.solid()) {
                ship.layOn(level, g, f, l, aim, hand);
            }
            return;
        }
        double[] at = mark(foe);
        if (at[1] < level.m_5736_()) {
            return; // under the sea a ball never reaches it
        }
        ship.layAt(level, g, at, (foe.m_20185_() - foe.f_19790_) - (ship.frame.x - ship.before.x), (foe.m_20189_() - foe.f_19792_)
            - (ship.frame.z - ship.before.z), ship.radius() + foe.m_20205_() * 0.5, l, aim, hand);
    }

    /** Where a ball is meant to go on a creature: a sea beast's head, the middle of an arm. */
    static double[] mark(Entity foe) {
        if (foe instanceof SeaBeast beast) {
            net.minecraft.world.phys.Vec3 head = beast.head();
            return new double[] {head.f_82479_, head.f_82480_, head.f_82481_};
        }
        return new double[] {foe.m_20185_(), foe.m_20186_() + Math.min(5.0, foe.m_20206_() * 0.5), foe.m_20189_()};
    }

    /** Whether a ball may burst on {@code foe}: nobody of the ship's aboard it (a ship), nor within {@link #CLEAR} of it. */
    static boolean clear(FleetShip ship, ServerLevel level, Entity foe) {
        for (ServerPlayer player : level.m_6907_()) {
            if (foe instanceof FleetShip f ? Decks.state(player).saidShip == f.m_19879_() || player.m_20202_() == f : near(player, foe)) {
                return false;
            }
        }
        if (foe instanceof FleetShip) {
            return true;
        }
        for (Entity e : ship.aboard) {
            if (e instanceof LivingEntity && near(e, foe)) {
                return false;
            }
        }
        return true;
    }

    private static boolean near(Entity one, Entity foe) {
        double[] at = mark(foe);
        double dx = one.m_20185_() - at[0];
        double dy = one.m_20186_() - at[1];
        double dz = one.m_20189_() - at[2];
        return dx * dx + dy * dy + dz * dz < CLEAR * CLEAR;
    }

    /** The nearest enemy about {@code ship}, or null. */
    static Entity enemy(FleetShip ship, ServerLevel level) {
        Entity best = null;
        double bestD = Double.MAX_VALUE;
        for (FleetShip other : Decks.ships(level)) {
            if (other == ship || !other.natural || !other.solid() || other.foeShip(level) != ship) {
                continue;
            }
            double d = Math.hypot(other.frame.x - ship.frame.x, other.frame.z - ship.frame.z) - other.radius() - ship.radius();
            if (d < SHIPS && d < bestD) {
                bestD = d;
                best = other;
            }
        }
        for (Mob beast : level.m_6443_(Mob.class, ship.m_20191_().m_82400_(BEASTS), m -> m.m_6084_() && hunts(m, ship))) {
            double d = Math.hypot(beast.m_20185_() - ship.frame.x, beast.m_20189_() - ship.frame.z) - ship.radius();
            if (d < bestD) {
                bestD = d;
                best = beast;
            }
        }
        return best;
    }

    /** Whether a creature of the sea is after {@code ship} or someone aboard her. */
    static boolean hunts(Mob mob, FleetShip ship) {
        if (mob instanceof SeaBeast beast) {
            LivingEntity prey = beast.prey();
            return prey != null && (prey.m_20202_() == ship || Decks.aboard(prey) == ship || Decks.state(prey).saidShip == ship.m_19879_());
        }
        double reach = ship.radius() + ARMS;
        return (mob instanceof KrakenTentacle || mob instanceof Kraken) && mob.m_20280_(ship) < reach * reach;
    }

    /** How many cannonballs lie in the ship's chests. */
    static int balls(FleetShip ship) {
        int n = 0;
        Item ball = PieceItems.CANNONBALL.get();
        for (Locker box : ship.chests.values()) {
            for (int slot = 0; slot < box.m_6643_(); slot++) {
                ItemStack stack = box.m_8020_(slot);
                n += stack.m_41720_() == ball ? stack.m_41613_() : 0;
            }
        }
        return n;
    }

    /** One of them taken out; false if there is none. */
    private static boolean take(FleetShip ship) {
        Item ball = PieceItems.CANNONBALL.get();
        for (Locker box : ship.chests.values()) {
            for (int slot = 0; slot < box.m_6643_(); slot++) {
                ItemStack stack = box.m_8020_(slot);
                if (!stack.m_41619_() && stack.m_41720_() == ball) {
                    stack.m_41774_(1);
                    ((Container) box).m_6596_();
                    return true;
                }
            }
        }
        return false;
    }
}
