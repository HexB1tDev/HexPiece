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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.fleet.ShipBlows;
import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A fruit's, a blade's, a fist's or the Haki's blow landing on the ships its shape meets. Every move calls one of these where it lands its
 * blow on bodies (the same centre, reach and damage), so a hull takes the move's own blow by fleet/ShipBlows whether or not anyone stood
 * in it; and every move that ends in an explosion strikes the hulls in it by itself (ConquerorAura.exploded, {@link #blast}).
 *
 * <ul>
 *   <li>Only a player's blows (a crew fighting on its own deck never wrecks it).</li>
 *   <li>Never a ship of the user's own nor a crewmate's, nor the one she stands on (unless it is one of the sea's own: boarding her and
 *       smashing her decks sinks her). On the one she stands on only a blow reaching down into her deck counts (her rail is no wall to
 *       her: a sword fight with her crew on her deck, or a shot fired off it, leaves her be). They stop a move all the same:
 *       fleet/Hulls.</li>
 *   <li>One user's blows count on one ship once every ShipBlows.GAP ticks, a harder one in between for what it is harder by: a move that
 *       lingers or a beam hurts her twice a second.</li>
 *   <li>Quiet (the move's own sound is the moment's one: THE SOUND RULE); her hull shudders, and the striker's line over the hotbar
 *       shows her hull left.</li>
 *   <li>One of the sea's own ships struck by a player standing on a ship of hers turns on that ship (FleetShip.provoke).</li>
 * </ul>
 */
public final class ShipStrikes {
    private ShipStrikes() {
    }

    /** A blow round {@code at} reaching {@code radius} (a burst, a punch's spot, an explosion). */
    public static void sphere(LivingEntity user, Vec3 at, double radius, float damage) {
        blow(user, at, at, radius, damage);
    }

    /** A blow along the way from {@code a} to {@code b}, {@code radius} wide (a beam, a slash's sweep, a dash, a drill). */
    public static void line(LivingEntity user, Vec3 a, Vec3 b, double radius, float damage) {
        blow(user, a, b, radius, damage);
    }

    /** The same by a weapon that has its own measure for the sea's own ships: {@code sea} off one of those, {@code damage} as a blow on a body for a player's. */
    public static void line(LivingEntity user, Vec3 a, Vec3 b, double radius, float damage, float sea) {
        if (ready(user, damage)) {
            blow(new Blow(user, damage, sea), a, b, radius);
        }
    }

    /** A blow in front of the user: from her eye along her look out to {@code reach}, within {@code degrees} of it. */
    public static void ahead(LivingEntity user, double reach, double degrees, float damage) {
        cone(user, user.m_146892_(), user.m_20154_(), reach, degrees, damage);
    }

    /**
     * A blow from {@code from} along {@code way} (unit) out to {@code reach}, within {@code degrees} of it: taken as the way's line, as
     * wide as half the cone's mouth (at least a block).
     */
    public static void cone(LivingEntity user, Vec3 from, Vec3 way, double reach, double degrees, float damage) {
        double wide = Math.max(1.0, reach * Math.sin(Math.toRadians(Math.min(90.0, degrees))) * 0.5);
        blow(user, from, from.m_82549_(way.m_82490_(reach)), wide, damage);
    }

    /** A blow all round the user (the Conqueror's release, a shockwave from the body). */
    public static void ring(LivingEntity user, double radius, float damage) {
        Vec3 c = user.m_20182_().m_82520_(0.0, user.m_20206_() * 0.5, 0.0);
        blow(user, c, c, radius, damage);
    }

    /**
     * A flying wall (a Haki slash's plane): along the way from {@code a} to {@code b}, standing from {@code low} to {@code high} (world
     * heights), {@code thick} through; each ship once ({@code once}: the ids already struck, the ship's added when it is).
     */
    public static void wall(LivingEntity user, Vec3 a, Vec3 b, double low, double high, double thick, float damage,
                            java.util.Set<Integer> once) {
        if (!ready(user, damage)) {
            return;
        }
        AABB box = new AABB(Math.min(a.f_82479_, b.f_82479_), low, Math.min(a.f_82481_, b.f_82481_), Math.max(a.f_82479_, b.f_82479_), high,
            Math.max(a.f_82481_, b.f_82481_)).m_82400_(thick);
        Blow blow = new Blow(user, damage);
        for (FleetShip ship : new ArrayList<>(Decks.ships(user.m_9236_()))) {
            if (once != null && once.contains(ship.m_19879_()) || !blow.may(ship, box)) {
                continue;
            }
            // the wall's height nearest her deck's middle
            double y = Math.max(low, Math.min(high, ship.frame.y + ship.type.deckY * 0.5));
            if (ship.metBy(a.f_82479_, y, a.f_82481_, b.f_82479_, y, b.f_82481_, thick, ship == blow.aboard())
                && blow.land(ship) && once != null) {
                once.add(ship.m_19879_());
            }
        }
    }

    /**
     * Where a flying thing of the user's (a fist, a bead, a meteor) going from {@code a} to {@code b}, {@code radius} round, first meets a
     * ship's hull, or null: it bursts there as at a wall (fleet/Hulls.first: anyone's ship but the one the user stands on).
     */
    public static Vec3 hull(LivingEntity user, Vec3 a, Vec3 b, double radius) {
        return ready(user, 1.0F) ? Hulls.first(user.m_9236_(), user, a, b, radius) : null;
    }

    /**
     * Something vast coming down on the ships themselves (the Bajrang Gun's fist on the sea): every one that its {@code radius} round
     * {@code at} meets is crushed at {@code power} (fleet/ShipBlows.crush), past what a blow may take of a hull otherwise. The user's own
     * ships and a crewmate's are spared as by every blow.
     */
    public static void crush(ServerPlayer user, Vec3 at, double radius, double power) {
        if (!ready(user, 1.0F)) {
            return;
        }
        AABB box = new AABB(at.f_82479_, at.f_82480_, at.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_).m_82400_(radius);
        Blow blow = new Blow(user, 1.0F);
        for (FleetShip ship : new ArrayList<>(Decks.ships(user.m_9236_()))) {
            if (blow.may(ship, box) && ship.metBy(at.f_82479_, at.f_82480_, at.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_, radius)) {
                float counted = ship.struck(user.m_20148_(), ShipBlows.crush(power, ship.owner == null));
                if (counted > 0.0F) {
                    ship.damage(counted, user, true);
                }
            }
        }
    }

    /** A move's explosion round {@code at} (server/ConquerorAura.exploded: every fruit's, blade's and fist's goes through it). */
    public static void blast(LivingEntity user, Vec3 at, double radius) {
        blow(user, at, at, radius, ShipBlows.blast(radius));
    }

    /**
     * Gear 5's moves (the original jar's GearServerController), through ConquerorAura.gear (PiecePatch.gearLightning: every effect it
     * sends goes past it first): the effect {@code kind} at {@code at} of its own {@code size} lands its blow (fleet/ShipBlows.gear). A
     * fist's landing (IMPACT: on a body, or at the arm's full reach) strikes along the arm from the eye; the rest round their spot.
     */
    public static void gear(ServerPlayer player, Enum<?> kind, Vec3 at, float size) {
        if (player == null || kind == null || at == null) {
            return;
        }
        String name = kind.name();
        float damage = ShipBlows.gear(name, size);
        if (!ready(player, damage)) {
            return;
        }
        double reach = ShipBlows.gearReach(name, size);
        if ("IMPACT".equals(name)) {
            blow(player, player.m_146892_(), at, reach, damage);
        } else {
            blow(player, at, at, reach, damage);
        }
    }

    /**
     * The Slow fruit's photons along the way from {@code a} to {@code b}, {@code radius} wide: every ship they strike barely makes way for
     * {@code ticks} (FleetShip.slow); those a blow spares are spared this too. No harm to a hull.
     */
    public static void slow(LivingEntity user, Vec3 a, Vec3 b, double radius, int ticks) {
        if (!ready(user, 1.0F)) {
            return;
        }
        AABB box = new AABB(Math.min(a.f_82479_, b.f_82479_), Math.min(a.f_82480_, b.f_82480_), Math.min(a.f_82481_, b.f_82481_),
            Math.max(a.f_82479_, b.f_82479_), Math.max(a.f_82480_, b.f_82480_), Math.max(a.f_82481_, b.f_82481_)).m_82400_(radius);
        Blow blow = new Blow(user, 1.0F);
        for (FleetShip ship : Decks.ships(user.m_9236_())) {
            if (blow.may(ship, box) && (ship != blow.aboard() || ship.natural) && ship.metBy(a.f_82479_, a.f_82480_, a.f_82481_, b.f_82479_,
                b.f_82480_, b.f_82481_, radius, ship == blow.aboard())) {
                ship.slow(ticks);
            }
        }
    }

    /**
     * A wall of air along the way from {@code a} to {@code b}, {@code radius} wide: every ship it meets is thrown along {@code way}
     * (FleetShip.shove), {@code power} as hard; those a blow spares are spared this too. No harm to a hull.
     */
    public static void shove(LivingEntity user, Vec3 a, Vec3 b, double radius, Vec3 way, double power) {
        if (!ready(user, 1.0F)) {
            return;
        }
        AABB box = Hulls.round(a, b).m_82400_(radius);
        Blow blow = new Blow(user, 1.0F);
        for (FleetShip ship : new ArrayList<>(Decks.ships(user.m_9236_()))) {
            if (blow.may(ship, box) && ship != blow.aboard() && ship.metBy(a.f_82479_, a.f_82480_, a.f_82481_, b.f_82479_, b.f_82480_, b.f_82481_, radius)) {
                ship.shove(way.f_82479_, way.f_82481_, power);
            }
        }
    }

    private static boolean ready(LivingEntity user, float damage) {
        return user instanceof ServerPlayer && damage > 0.0F && user.m_9236_() instanceof ServerLevel level && !Decks.ships(level).isEmpty();
    }

    private static void blow(LivingEntity user, Vec3 a, Vec3 b, double radius, float damage) {
        if (ready(user, damage)) {
            blow(new Blow(user, damage, Float.NaN), a, b, radius);
        }
    }

    private static void blow(Blow blow, Vec3 a, Vec3 b, double radius) {
        AABB box = new AABB(Math.min(a.f_82479_, b.f_82479_), Math.min(a.f_82480_, b.f_82480_), Math.min(a.f_82481_, b.f_82481_),
            Math.max(a.f_82479_, b.f_82479_), Math.max(a.f_82480_, b.f_82480_), Math.max(a.f_82481_, b.f_82481_)).m_82400_(radius);
        for (FleetShip ship : new ArrayList<>(Decks.ships(blow.user.m_9236_()))) {
            if (blow.may(ship, box) && ship.metBy(a.f_82479_, a.f_82480_, a.f_82481_, b.f_82479_, b.f_82480_, b.f_82481_, radius,
                ship == blow.aboard())) {
                blow.land(ship);
            }
        }
    }

    /** One blow of a player's: what it takes off a hull, where she stands (looked up once). */
    private static final class Blow {
        final ServerPlayer user;
        final float damage;
        /** What it takes off one of the sea's own ships, or NaN: as much as such a blow does (ShipBlows.onSea). */
        final float sea;
        boolean looked;
        FleetShip aboard;

        Blow(LivingEntity user, float damage) {
            this(user, damage, Float.NaN);
        }

        Blow(LivingEntity user, float damage, float sea) {
            this.user = (ServerPlayer) user;
            this.damage = damage;
            this.sea = sea;
        }

        /**
         * Whether the ship may be struck by her at all: afloat, near the blow's box, and neither hers nor her crew's (CrewServer.passes:
         * their hulls stop a move like any other, unharmed).
         */
        boolean may(FleetShip ship, AABB box) {
            return ship.solid() && ship.m_6084_() && ship.near(box, 0.0) && !CrewServer.passes(ship, this.user.m_20148_());
        }

        /** The ship she stands on (looked up once), or null. */
        FleetShip aboard() {
            if (!this.looked) {
                this.aboard = Decks.aboard(this.user);
                this.looked = true;
            }
            return this.aboard;
        }

        /** The blow lands on a ship it met (not the one she stands on but the sea's own); true when any of it counted (ShipBlows.counted). */
        boolean land(FleetShip ship) {
            if (ship == this.aboard() && !ship.natural) {
                return false;
            }
            boolean haki = com.hexhaki.data.HakiData.flag(this.user, "armamentOn");
            float counted = ship.struck(this.user.m_20148_(), ship.owner == null ? Float.isNaN(this.sea) ? ShipBlows.onSea(this.damage, haki) : ShipBlows.offSea(this.sea, haki)
                : ShipBlows.onPlayers(this.damage, haki, ship.maxHealth));
            if (counted <= 0.0F) {
                return false;
            }
            ship.damage(counted, this.user, false);
            if (this.aboard != null && this.aboard != ship) {
                ship.provoke(this.aboard);
            }
            return true;
        }
    }
}
