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
import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.ancient.AncientCannonItem;
import com.hexhaki.piece.ancient.AncientFit;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.ancient.AncientMount;
import com.hexhaki.piece.ancient.Bore;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.Gunnery;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.SeaBeast;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The ancient cannons on the server (ancient/AncientGun): set into a ship's gun and taken off it again, fired by the player at that gun,
 * and what their shots do to hulls (server/ShipStrikes), to bodies and to the sea's beasts. No shot ever changes a block.
 */
public final class AncientServer {
    /** A shot is measured from this far along its way, clear of the gun's own mouth. */
    private static final double CLEAR = 0.4;

    private AncientServer() {
    }

    // ------------------------------------------------------------------------------------------------------------------ set and taken off

    /**
     * {@code p}, within reach of gun {@code g} of {@code ship}, used it: with an ancient cannon in hand it is set into it, sneaking with
     * empty hands the one it carries is taken off. Whether the use was for one of the two.
     */
    public static boolean hand(ServerPlayer p, FleetShip ship, int g) {
        String key = Gunnery.key(ship.type.guns.get(g));
        AncientFit on = ship.ancients.get(key);
        ItemStack held = p.m_21205_();
        long now = p.m_9236_().m_46467_();
        if (held.m_41720_() instanceof AncientCannonItem item) {
            String no = !AncientMount.takes(ship.type, ship.type.guns.get(g)) ? "A turret has no room for it" : on != null ? "This gun carries " + on.gun.label + " already" : AncientFit.carries(ship.ancients, item.gun) ? "She carries " + item.gun.label + " already"
                : ShipyardServer.refused(p, ship);
            if (no != null) {
                Say.hint(p, Say.Look.SEA, no + ".");
                return true;
            }
            FleetServer.giveCannonballs(p, ship.unload(key));
            ship.ancients.put(key, AncientFit.set(item.gun, now));
            ship.tellAncients();
            if (!p.m_150110_().f_35937_) {
                held.m_41774_(1);
            }
            sound(ship, g, FleetSounds.LOAD, 1.2, 0.6);
            sound(ship, g, "piece.jiki.join", 1.0, 0.7);
            return true;
        }
        if (on == null || !p.m_6144_() || !held.m_41619_()) {
            return on != null; // (no ball is ever rammed into one)
        }
        String no = on.working(now) ? "It is still alight" : ShipyardServer.refused(p, ship);
        if (no != null) {
            Say.hint(p, Say.Look.SEA, no + ".");
            return true;
        }
        back(p, ship, key);
        sound(ship, g, FleetSounds.LOAD, 1.0, 0.8);
        return true;
    }

    /** The ancient cannon in the gun of {@code key}, if it carries one, off her and into {@code p}'s pack (a gun taken off, a ship traded up). */
    public static void back(ServerPlayer p, FleetShip ship, String key) {
        AncientFit on = ship.ancients.remove(key);
        if (on == null) {
            return;
        }
        ship.tellAncients();
        give(p, on.gun);
    }

    private static void give(ServerPlayer p, AncientGun gun) {
        ItemStack stack = AncientCannonItem.back(PieceItems.ANCIENTS.get(gun).get());
        if (!p.m_150109_().m_36054_(stack)) {
            p.m_36176_(stack, false);
        }
    }

    /** She has gone down: her ancient cannons are her owner's still, never the sea's (nobody's: they float up in a chest). */
    public static void sunk(FleetShip ship, ServerLevel level) {
        if (ship.ancients.isEmpty()) {
            return;
        }
        ServerPlayer owner = ship.owner == null ? null : level.m_7654_().m_6846_().m_11259_(ship.owner);
        List<AncientFit> hers = new java.util.ArrayList<>(ship.ancients.values());
        ship.ancients.clear();
        ship.tellAncients();
        for (AncientFit f : hers) {
            if (owner != null) {
                give(owner, f.gun);
                Say.to(owner, Say.Look.SEA, "", f.gun.label + " was saved from the wreck");
            } else {
                com.hexhaki.piece.fleet.FloatingCrate.throwUp(level, ship.frame.x, ship.frame.y + 2.0, ship.frame.z, 0.0, 0.2, 0.0,
                    List.of(AncientCannonItem.back(PieceItems.ANCIENTS.get(f.gun).get())), com.hexhaki.piece.fleet.ChestArt.MYTHICAL);
            }
        }
    }

    /** {@code p} has one of the few in their hands: the whole sea hears of it. */
    public static void found(ServerPlayer p, AncientGun gun) {
        String who = p.m_7755_().getString();
        for (ServerPlayer each : ((ServerLevel) p.m_9236_()).m_7654_().m_6846_().m_11314_()) {
            Say.to(each, Say.Look.TREASURE, "Ancient Cannon", who + " found " + gun.label);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ fired

    /** {@code gunner} pulls the trigger of gun {@code g}: false if it is a gun like any other. */
    public static boolean fire(ServerPlayer gunner, FleetShip ship, int g) {
        AncientFit on = ship.ancients.get(Gunnery.key(ship.type.guns.get(g)));
        if (on == null) {
            return false;
        }
        long now = gunner.m_9236_().m_46467_();
        boolean creative = gunner.m_150110_().f_35937_;
        if (creative ? on.working(now) : on.left(now) > 0) {
            if (!on.working(now)) {
                sound(ship, g, FleetSounds.DRY, 1.0, 1.0);
                Say.hint(gunner, Say.Look.SEA, on.gun.status(on.left(now)));
            }
            ship.gunReload[g] = Gunnery.LOAD_TICKS * 2; // one click, not a rattle while the attack key is held
            return true;
        }
        on.pulled = now;
        on.by = gunner.m_20148_();
        ship.tellAncients();
        ship.fired(level(ship));
        sound(ship, g, switch (on.gun) {
            case PLUTON -> "piece.gura.deep_charge";
            case GAON -> "piece.iron.charge";
            case FROST -> "piece.pika.gather";
        }, 3.0, on.gun == AncientGun.GAON ? 1.3 : 1.4);
        return true;
    }

    /** Every tick of a ship that carries any: those at work strike. */
    public static void tick(FleetShip ship, ServerLevel level) {
        if (ship.ancients.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        for (Map.Entry<String, AncientFit> e : new java.util.TreeMap<>(ship.ancients).entrySet()) { // (a shot may sink a ship, and hers go back to her owner)
            AncientFit on = e.getValue();
            if (!on.working(now)) {
                continue;
            }
            int g = ship.gunAt(e.getKey());
            int t = (int) on.into(now);
            if (g < 0) {
                continue;
            }
            ServerPlayer gunner = on.by != null && level.m_46003_(on.by) instanceof ServerPlayer p ? p : null;
            double[] pos = new double[3];
            double[] dir = new double[3];
            Bore.at(ship.type, ship.type.guns.get(g), on.gun, ship.frame, ship.gunYaw[g], ship.gunPitch[g], 0.0, null, pos, dir);
            Vec3 way = new Vec3(dir[0], dir[1], dir[2]);
            Vec3 from = new Vec3(pos[0], pos[1], pos[2]);
            if (t == on.gun.gather) {
                loosed(ship, g, on.gun, gunner, from);
            }
            if (gunner != null && on.gun.strikes(t)) {
                strike(level, ship, on.gun, gunner, from.m_82549_(way.m_82490_(CLEAR)), way, (t - on.gun.gather) / AncientGun.BEAT);
            }
        }
    }

    /** It lets go: its roar, the gun's own kick, with Ryou and the Conqueror's Haki the Conqueror's lightning out of its mouth. */
    private static void loosed(FleetShip ship, int g, AncientGun gun, ServerPlayer gunner, Vec3 from) {
        ship.kick(g);
        switch (gun) {
            case PLUTON -> sound(ship, g, "piece.jiki.beam", 5.0, 0.85);
            case GAON -> {
                sound(ship, g, "piece.jiki.blast", 5.0, 0.8);
                sound(ship, g, FleetSounds.CANNON, 4.0, 0.7);
            }
            case FROST -> {
                sound(ship, g, "piece.noro.beam", 4.0, 1.2);
                sound(ship, g, "piece.ice.wave", 3.0, 1.1);
            }
        }
        if (gunner != null) {
            ConquerorAura.mixed(gunner, from, 2.0, 7, -0.5);
        }
    }

    /** One beat of a shot from {@code from} along {@code way}: all it meets on its way, as far as the first wall or hull (the roar goes past hulls). */
    private static void strike(ServerLevel level, FleetShip ship, AncientGun gun, ServerPlayer gunner, Vec3 from, Vec3 way, int beat) {
        Vec3 end = end(level, ship, gun, from, way);
        double len = end.m_82554_(from);
        Vec3 into = end.m_82549_(way.m_82490_(0.6)); // (it stops a hair short of what stops it)
        double wide = gun == AncientGun.GAON ? gun.wide(len * 0.5) : gun.near;
        ShipStrikes.line(gunner, from, into, wide, gun.hull);
        if (gun.freeze > 0) {
            ShipStrikes.slow(gunner, from, into, wide, gun.freeze);
        }
        if (gun.shove > 0.0) {
            ShipStrikes.shove(gunner, from, into, wide, way, gun.shove);
        }
        AABB box = Hulls.round(from, into).m_82400_(gun.far + 1.0);
        for (LivingEntity body : level.m_6443_(LivingEntity.class, box, LivingEntity::m_6084_)) {
            if (body == gunner || Decks.aboard(body) == ship || !met(gun, body, from, way, len) || !FruitUtil.foe(gunner, body)
                || gun == AncientGun.GAON && Hulls.clip(level, from, body.m_20191_().m_82399_(), gunner).m_82450_().m_82554_(from) + 2.0 < body.m_20191_().m_82399_().m_82554_(from)) {
                continue;
            }
            body(gun, gunner, body, way, beat);
        }
        if (len < gun.reach - 0.5 || gun == AncientGun.GAON) {
            ConquerorAura.mixed(gunner, end, gun == AncientGun.GAON ? 5.0 : 3.0, 8, -1.0); // outward from where it goes off
        }
    }

    /** Whether {@code body} stands in the shot. */
    static boolean met(AncientGun gun, LivingEntity body, Vec3 from, Vec3 way, double len) {
        Vec3 c = body.m_20191_().m_82399_();
        double along = c.m_82546_(from).m_82526_(way);
        double wide = gun.wide(Math.max(0.0, along));
        AABB round = body.m_20191_().m_82400_(wide);
        return round.m_82390_(from) || round.m_82371_(from, from.m_82549_(way.m_82490_(len + 0.6))).isPresent();
    }

    private static void body(AncientGun gun, ServerPlayer gunner, LivingEntity body, Vec3 way, int beat) {
        if (body instanceof LegendBoss boss) {
            for (int k = 0; k < gun.balls(); k++) {
                boss.cannon(gunner); // by the beasts' own rule for a ship's guns
            }
            return;
        }
        float harm = gun.body;
        if (body instanceof SeaBeast beast) {
            harm = Math.max(harm, (float) (beast.healthMost() * com.hexhaki.piece.boss.BossRules.BEAST_BALL * gun.balls()));
        }
        if (gun.shove > 0.0) {
            PikaMoves.hit(gunner, body, harm, new Vec3(way.f_82479_ * 2.4 * gun.shove, 0.55, way.f_82481_ * 2.4 * gun.shove), true);
        } else {
            MaguMoves.hurt(gunner, body, harm);
        }
        if (gun.freeze > 0 && beat == gun.beats() - 1) {
            HieFreeze.freeze(gunner, body, gun.freeze / 2, false);
        }
    }

    /** Where a shot ends: the first block, and for a beam the first hull but her own. */
    static Vec3 end(ServerLevel level, FleetShip ship, AncientGun gun, Vec3 from, Vec3 way) {
        return Hulls.past(level, ship, from, from.m_82549_(way.m_82490_(gun.reach - CLEAR)), gun != AncientGun.GAON);
    }

    private static ServerLevel level(FleetShip ship) {
        return (ServerLevel) ship.m_9236_();
    }

    private static void sound(FleetShip ship, int g, String name, double volume, double pitch) {
        double[] pos = new double[3];
        double[] at = ship.type.pivots.get(ship.type.guns.get(g).pitchBone());
        ship.frame.toWorld(at[0], at[1], at[2], pos);
        FleetSounds.at(ship.m_9236_(), pos[0], pos[1], pos[2], name, (float) volume, (float) pitch);
    }
}
