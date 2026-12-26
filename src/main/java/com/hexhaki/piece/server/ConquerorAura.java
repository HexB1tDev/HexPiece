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

import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiType;
import com.hexhaki.gameplay.HakiProgression;
import com.hexhaki.piece.haki.SparkRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * The Conqueror's Haki on its user, on the server:
 * <ul>
 *   <li>The release's charge fills faster the higher the Conqueror's mastery ({@link #rate}: the original's 0.625 a tick, 8 s to full,
 *       times {@link #speed}: 2.5 s at mastery 1000).</li>
 *   <li>With Ryou on and the Conqueror's Haki awakened, its lightning sparks off the body on most moves (haki/SparkRules says which clips
 *       are one; PiecePatch hooks HakiServerController.animate), at most one burst every {@link #GAP} ticks, more arcs the higher the
 *       mastery. Between moves there is none: it never sparks by itself, nor with a pose, a step, a dodge or a blow taken.</li>
 *   <li>A blade drawn by a Conqueror bursts with it (server/SwordServer).</li>
 * </ul>
 * Each is one small message (S2CUoFx kinds {@link #SPARKS}, {@link #BLADE}) to those near; every client builds the arcs itself
 * (haki/ConquerorSparks) and draws them as the release's 3D lightning, capped by HakiBolts.MOST.
 */
public final class ConquerorAura {
    /** S2CUoFx kinds: arcs off a body (size: how many, ticks: the seed), a burst off a drawn blade (x, y, z the hand, a its way, size its length). */
    public static final int SPARKS = 80;
    public static final int BLADE = 81;
    /**
     * 2.9.5: S2CUoFx kinds: a player's Conqueror's charge began (size: the ticks it takes to fill) and ended (G let go, or the charge
     * cut short): every client near holds the charge's sound between the two (client/haki/ConquerorChargeSound).
     */
    public static final int CHARGE = 82;
    public static final int CHARGE_END = 83;
    /** 3.1.2: the Conqueror's lightning mixed into a Gura quake (x, y, z the point, size its radius, bx the ground under it, ticks the seed). */
    public static final int MIXED = 84;
    /**
     * The Conqueror's gust (G tapped, server/ConquerorGust): from (x, y, z) along (a) (unit), b.x its reach, b.y its half angle (degrees), size
     * its strength (the releaser's mastery, 0 to 1), ticks how long it is drawn, id its seed (client/haki/GustFx, haki/GustArt).
     */
    public static final int GUST = 85;
    /**
     * Somebody the gust takes: the middle of their body (x, y, z), the way it blows past them (a) (unit), b.x how many ticks after this it
     * reaches them, size how tall they are, ticks how long it is drawn, id its seed; the user is who let it out (client/haki/GustFx).
     */
    public static final int GUST_STRUCK = 88;
    /** Two gusts met: (x, y, z) where, (a) from the first releaser to the second (unit), size how far round, bx the second's entity id. */
    public static final int GUST_MET = 90;
    /**
     * A held release goes off: (x, y, z) the releaser's feet, a.x how far the ground is under them (blocks, 0 or less), a.y 1 where there
     * is any near, b.x the release's radius, b.y its charge (0 to 1), ticks how long it is drawn, id its seed (client/haki/ReleaseFx).
     */
    public static final int BURST = 87;
    /**
     * 4.8.6 (the owner, of Thunder Bagua's crash: "more lightning, like up, like going up into the sky, like it should be a big thing if
     * the Conqueror is available"): the release's own bolts shot from a point (x, y, z) up into the sky; size how thick, id how many,
     * ticks their seed (client/haki/ConquerorSparksClient).
     */
    public static final int SKY = 86;
    /** At most one burst a player this often (ticks), and the share of moves that spark. */
    static final int GAP = 8;
    static final double MOVE_CHANCE = 0.6;
    private static final Map<UUID, Long> NEXT = WorldMemory.of(new HashMap<>());
    /** 2.9.5: the players whose charge the clients are holding the sound of. */
    private static final java.util.Set<UUID> CHARGING = WorldMemory.of(new java.util.HashSet<>());

    private ConquerorAura() {
    }

    /** How much faster than the original the charge fills at {@code mastery} (0 to 1000): 1 at none, 3.2 at the most. */
    public static double speed(int mastery) {
        double t = Math.max(0.0, Math.min(1.0, mastery / 1000.0));
        return 1.0 + 2.2 * Math.pow(t, 0.85);
    }

    /** The release's charge a tick (the original's 0.625) for {@code player} (PiecePatch: HakiServerController.tickConquerorCharge). */
    public static double rate(ServerPlayer player) {
        try {
            return 0.625 * speed(HakiData.mastery(player, HakiType.CONQUEROR));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.rate");
            return 0.625;
        }
    }

    /**
     * 3.1.3: whether {@code player} has Ryou on (Armament with Ryou: the {@code armamentOn} and {@code acocOn} flags), whatever their
     * Conqueror's Haki (the Gura fruit's moves reach further with it: GuraMoves.boost).
     */
    public static boolean ryou(ServerPlayer player) {
        try {
            return HakiData.flag(player, "armamentOn") && HakiData.flag(player, "acocOn");
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.ryou");
            return false;
        }
    }

    /** Whether {@code player}'s moves throw the Conqueror's lightning now: Ryou on, and the Conqueror's Haki awakened. */
    static boolean awakened(ServerPlayer player) {
        try {
            return HakiData.flag(player, "armamentOn") && HakiData.flag(player, "acocOn") && HakiProgression.conquerorAwakened(player);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.awakened");
            return false;
        }
    }

    /** How many arcs a burst off the body throws at the player's Conqueror mastery: 2 to 6. */
    static int arcs(ServerPlayer player) {
        return 2 + Math.min(4, HakiData.mastery(player, HakiType.CONQUEROR) / 220);
    }

    /** PiecePatch: {@code player} was set playing the clip {@code name} (HakiServerController.animate): most moves spark, and nothing else does. */
    public static void moved(ServerPlayer player, String name) {
        try {
            ClipHold.played(player, name); // every clip passes here: another clip ends a held one
            PoseGuard.played(player, name); // and one that goes round is watched until its move is over
            if (!SparkRules.strikes(name) || !awakened(player)) {
                return;
            }
            long now = player.m_9236_().m_46467_();
            Long next = NEXT.get(player.m_20148_());
            if (next != null && now < next || player.m_217043_().m_188500_() > MOVE_CHANCE) {
                return;
            }
            NEXT.put(player.m_20148_(), now + GAP);
            send(player, SPARKS, Vec3.f_82478_, Vec3.f_82478_, arcs(player));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.moved");
            // a spark never stops a move
        }
    }

    /** server/SwordServer: {@code player} drew a blade: if they have the Conqueror's Haki, lightning bursts off it. */
    public static void drew(ServerPlayer player) {
        try {
            if (!awakened(player)) {
                return;
            }
            Vec3 look = player.m_20154_();
            Vec3 side = look.m_82537_(new Vec3(0, 1, 0));
            side = side.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : side.m_82541_();
            Vec3 hand = player.m_146892_().m_82549_(look.m_82490_(0.45)).m_82549_(side.m_82490_(0.35)).m_82520_(0, -0.45, 0);
            Vec3 way = look.m_82520_(0, 0.35, 0).m_82541_();
            send(player, BLADE, hand, way, 2.2);
            NEXT.put(player.m_20148_(), player.m_9236_().m_46467_() + GAP);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.drew");
            // a spark never stops a draw
        }
    }

    /**
     * 2.9.5, every server tick for a player (ConquerorCharge, which reads the original's {@code conquerorCharging} flag): the clients
     * near are told the moment their charge begins and the moment it ends, so the charge's sound lasts exactly as long as G is held.
     */
    static void charging(ServerPlayer player, boolean charging) {
        try {
            UUID id = player.m_20148_();
            if (charging && CHARGING.add(id)) {
                send(player, CHARGE, Vec3.f_82478_, Vec3.f_82478_, 100.0 / Math.max(0.01, rate(player)));
            } else if (!charging && CHARGING.remove(id)) {
                send(player, CHARGE_END, Vec3.f_82478_, Vec3.f_82478_, 0);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.charging");
            // a sound never stops the charge
        }
    }

    /** An NPC's charge (a warlord's: server/WarlordHaki) heard as a player's, begun or ended, filling in {@code ticks}. */
    static void npcCharge(net.minecraft.world.entity.LivingEntity body, boolean begun, double ticks) {
        try {
            PieceNetwork.around(body, new S2CUoFx(begun ? CHARGE : CHARGE_END, 0, body.m_19879_(), 0, 0, 0, 0, 0, 0, 0, 0, 0,
                (float) (begun ? ticks : 0.0), 0));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.npcCharge");
            // a sound never stops the charge
        }
    }

    static void send(ServerPlayer player, int kind, Vec3 at, Vec3 way, double size) {
        int seed = (int) (player.m_217043_().m_188500_() * Integer.MAX_VALUE);
        PieceNetwork.around(player, new S2CUoFx(kind, 0, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_,
            (float) way.f_82480_, (float) way.f_82481_, 0, 0, 0, (float) size, seed));
    }

    /**
     * 3.1.2 (the owner: "if hockey Rio is activated, I think that the moves should add lightning from the Conqueror effect to it. Because
     * if you check Blackbeard's attacks, you can see that he apparently can use Conquerors mixed with the fruit"): a burst of the
     * Conqueror's lightning at {@code at} ({@code radius} blocks, {@code count} arcs, grounding {@code floor} blocks under it), when the
     * player has Ryou on and the Conqueror's Haki awakened (as every other spark of it); returns whether it went.
     */
    public static boolean mixed(ServerPlayer player, Vec3 at, double radius, int count, double floor) {
        return mixed(player, at, radius, count, floor, false);
    }

    /**
     * 3.1.4 (the owner, with a screenshot of a glowing white orb over his head while the Gura fruit's right click gathered with Haki on:
     * "the right click gets the little glowing orb above the player instead of around the fist"): {@code atFist}: every client puts it
     * on the fist where that client draws it (the bubble's place), not where the server guesses the fist is.
     */
    public static boolean mixed(ServerPlayer player, Vec3 at, double radius, int count, double floor, boolean atFist) {
        return mixed(player, at, radius, count, floor, atFist, 0.0);
    }

    /** 3.1.6: as above, its arcs {@code thick} times as thick (0: the usual; the Gura ultimate's "thick lightning"). */
    public static boolean mixed(ServerPlayer player, Vec3 at, double radius, int count, double floor, boolean atFist, double thick) {
        try {
            if (!awakened(player)) {
                return false;
            }
            int seed = (int) (player.m_217043_().m_188500_() * Integer.MAX_VALUE);
            PieceNetwork.around(player, new S2CUoFx(MIXED, count, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) thick, 0, 0,
                (float) floor, 0, atFist ? 1.0F : 0.0F, (float) radius, seed));
            return true;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.mixed");
            return false; // lightning never stops a move
        }
    }

    /**
     * 3.5.8 (the owner's Iron Fist remake: "red Haki lightning", "black lightning with crimson outlines" on its Ryou moves): the very same
     * burst of the Conqueror's release's own bolts as {@link #mixed}, thrown whenever the move asks (it has checked Ryou itself), not
     * only with the Conqueror's Haki awakened. Visual only.
     */
    public static void bolts(ServerPlayer player, Vec3 at, double radius, int count, double floor, double thick) {
        try {
            int seed = (int) (player.m_217043_().m_188500_() * Integer.MAX_VALUE);
            PieceNetwork.around(player, new S2CUoFx(MIXED, count, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) thick, 0, 0,
                (float) floor, 0, 0.0F, (float) radius, seed));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.bolts");
            // lightning never stops a move
        }
    }

    /** 4.8.6: {@code count} of the Conqueror's bolts shot up into the sky from {@code at} ({@link #SKY}), {@code thick} as thick. */
    public static void sky(ServerPlayer player, Vec3 at, int count, double thick) {
        try {
            int seed = (int) (player.m_217043_().m_188500_() * Integer.MAX_VALUE);
            PieceNetwork.around(player, new S2CUoFx(SKY, count, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, 0.0F, 0.0F, 0.0F, 0.0F,
                0.0F, 0.0F, (float) thick, seed));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.sky");
            // lightning never stops a move
        }
    }

    /** Whether {@code player} has the Conqueror's Haki awakened (Galaxy Impact asks for it). */
    public static boolean conqueror(ServerPlayer player) {
        try {
            return HakiProgression.conquerorAwakened(player);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.conqueror");
            return false;
        }
    }

    /** 3.1.5: at most one small explosion's lightning a player this often (ticks); a big one (radius 4 and up) always throws it. */
    static final int BLAST_GAP = 6;
    private static final Map<UUID, Long> BLAST_NEXT = WorldMemory.of(new HashMap<>());

    /**
     * An explosion of a move's (every fruit's, blade's and fist's calls it where it goes off): it strikes the ships' hulls it reaches
     * (ShipStrikes.blast), and with the Conqueror's Haki awakened the lightning is thrown out of it ({@link #lightning}).
     */
    public static void exploded(ServerPlayer player, net.minecraft.server.level.ServerLevel level, Vec3 at, double radius) {
        if (player != null) {
            ShipStrikes.blast(player, at, radius);
        }
        lightning(player, level, at, radius);
    }

    /**
     * The Conqueror's lightning out of an explosion: thrown outward from it (never along the beam that caused it), as wide as the blast,
     * grounded on the ground under it. Visual only: it stuns no one.
     */
    public static void lightning(ServerPlayer player, net.minecraft.server.level.ServerLevel level, Vec3 at, double radius) {
        try {
            if (player == null || !awakened(player)) {
                return;
            }
            long now = level.m_46467_();
            Long next = BLAST_NEXT.get(player.m_20148_());
            if (radius < 4.0 && next != null && now < next) {
                return;
            }
            BLAST_NEXT.put(player.m_20148_(), now + BLAST_GAP);
            Vec3 under = MaguMoves.ground(level, at, 0.5, 8.0);
            double floor = under != null ? Math.max(-8.0, Math.min(0.0, under.f_82480_ - at.f_82480_)) : -0.5;
            int count = (int) Math.max(3, Math.min(14, 3 + radius * 0.9));
            mixed(player, at, Math.max(1.8, Math.min(9.0, radius * 0.8)), count, floor);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.lightning");
            // lightning never stops a blast
        }
    }

    /** 3.1.5: Gear 5's effects (S2CGearFx.Kind's names) that are a blow landing or a blast: the lightning comes out of these. */
    static final java.util.Set<String> GEAR_BLASTS = java.util.Set.of("IMPACT", "AWAKEN_BURST", "AWAKEN_LAND", "COIL_RELEASE",
        "RUBBER_FIELD", "STAR_GUN");

    /**
     * 3.1.5, PiecePatch.gearLightning: Gear 5 sent its effect {@code kind} at {@code at} ({@code size}: its own scale, about 0.5 to 4):
     * a blow's impact, a landing, the coil's release, the giant fist's slam or the star gun throws the Conqueror's lightning out of it
     * ({@link #lightning}); its bounces and its own lightning do not. What each does to a ship is ShipStrikes.gear's.
     */
    public static void gear(ServerPlayer player, Enum<?> kind, Vec3 at, float size) {
        try {
            ShipStrikes.gear(player, kind, at, size); // 5.4.0: Gear 5's blows on the ships they meet
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.gear");
            // a ship never stops a move
        }
        try {
            if (player == null || kind == null || at == null || !GEAR_BLASTS.contains(kind.name())) {
                return;
            }
            lightning(player, (net.minecraft.server.level.ServerLevel) player.m_9236_(), at, Math.max(1.8, Math.min(10.0, size * 2.4)));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorAura.gear");
            // lightning never stops a move
        }
    }

    static void forget(UUID id) {
        NEXT.remove(id);
        BLAST_NEXT.remove(id);
        CHARGING.remove(id);
    }
}
