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

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.noro.NoroSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Noro Noro no Mi's slowdown: whatever Noroma photons hit, people, creatures or shots, moves in extreme slow motion for 30 seconds;
 * what strikes it in that time adds up without taking effect and lands all at once when the time is over.
 *
 * <ul>
 *   <li>A living body is slowed in time, never stunned: a creature lives one tick in {@link #TIME} (it walks, turns, attacks, jumps and
 *       falls as ever, only {@link #TIME} times slower); a player, who moves themself, walks at {@link #PLAYER_SLOWNESS}'s pace and floats
 *       down.</li>
 *   <li>A projectile (an arrow, a fireball, a trident...): it hangs in the air, crawling along its way at {@link #CRAWL} of its speed
 *       without falling, until the slowdown ends and it flies on at its full speed again.</li>
 *   <li>Delayed Kinetic Force: every blow a slowed body takes from someone (any attacker's: blades, fists, arrows, moves) does nothing
 *       yet: its damage and its push add up, each hanging on the body as a dent of light where it landed, and all land at once when the
 *       slowdown ends or the user calls Time's Up, as a burst of photons (the Conqueror's lightning out of it with the user's Haki). At
 *       most {@link #MOST_SHARE} of its health and {@link #MOST_DAMAGE} (never a one-hit kill from full health). A share of a release
 *       strikes everybody close by ({@link #SHOCK}).</li>
 * </ul>
 * Everyone sees it: one S2CUoFx (SLOW) names the body and how long; the clients draw its dial and its held blows and keep a slowed
 * projectile's crawl in step themselves.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NoroSlow {
    /** The slowdown's length (ticks: 30 s). */
    public static final int LENGTH = 600;
    /** A slowed creature lives one tick in this many (time runs this many times slower for it). */
    public static final int TIME = 3;
    /** A slowed player's Slowness amplifier (3: 40% of their speed, near a third). */
    static final int PLAYER_SLOWNESS = 3;
    /** A slowed projectile crawls at this much of its speed. */
    public static final double CRAWL = 0.04;
    /** The stored blows' cap: this share of the body's most health, and this much. */
    static final double MOST_SHARE = 0.6;
    static final float MOST_DAMAGE = 40.0F;
    /** The stored push: so much a blow, at most so much (blocks a tick). */
    static final double PUSH_EACH = 0.35;
    static final double PUSH_MOST = 2.6;
    /** At most this many slowed things at once (the oldest let go first). */
    static final int MOST = 64;

    /** One slowed thing. */
    static final class Slow {
        final Entity body;
        final ServerPlayer user;
        final ServerLevel level;
        long until;
        /** A projectile's own velocity, to give back. */
        Vec3 velocity;
        float stored;
        int blows;
        double pushX;
        double pushY;
        double pushZ;

        Slow(Entity body, ServerPlayer user, ServerLevel level) {
            this.body = body;
            this.user = user;
            this.level = level;
        }
    }

    static final Map<Integer, Slow> SLOWED = WorldMemory.of(new HashMap<>());
    private static boolean releasing;

    private NoroSlow() {
    }

    /** Whether {@code body} is slowed now. */
    public static boolean slowed(Entity body) {
        return !SLOWED.isEmpty() && SLOWED.containsKey(body.m_19879_());
    }

    /**
     * {@code body} hit by the user's photons: slowed for {@link #LENGTH} ticks (again: the clock starts over, the stored blows kept).
     * Returns whether it is newly slowed.
     */
    public static boolean slow(ServerPlayer user, Entity body) {
        if (body == user || !body.m_6084_() || body instanceof Player p && (p.m_5833_() || p.m_7500_())
            || com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return false; // a boss is never slowed: every blow on it lands at once
        }
        ServerLevel level = (ServerLevel) user.m_9236_();
        long now = level.m_46467_();
        Slow s = SLOWED.get(body.m_19879_());
        boolean fresh = s == null;
        if (fresh) {
            if (SLOWED.size() >= MOST) {
                Integer oldest = null;
                long when = Long.MAX_VALUE;
                for (Map.Entry<Integer, Slow> e : SLOWED.entrySet()) {
                    if (e.getValue().until < when) {
                        when = e.getValue().until;
                        oldest = e.getKey();
                    }
                }
                if (oldest != null) {
                    end(SLOWED.get(oldest), true);
                }
            }
            s = new Slow(body, user, level);
            if (body instanceof Projectile shot) {
                s.velocity = shot.m_20184_();
                Borrowed.weight(shot);
            }
            SLOWED.put(body.m_19879_(), s);
            NoroMoves.sounds(user, body.m_20182_(), NoroSounds.SLOW, 0.9F, 1.0F, 2, 4);
        }
        s.until = now + LENGTH;
        Vec3 crawl = s.velocity != null ? s.velocity.m_82490_(CRAWL) : Vec3.f_82478_;
        if (body instanceof Projectile shot) {
            shot.m_20256_(crawl);
            shot.f_19812_ = true;
        }
        effects(body);
        PieceNetwork.around(body, new S2CUoFx(NoroMoves.SLOW, body.m_19879_(), user.m_19879_(), body.m_20185_(), body.m_20186_(), body.m_20189_(),
            (float) crawl.f_82479_, (float) crawl.f_82480_, (float) crawl.f_82481_, body instanceof Projectile ? 1 : 0, 0, 0, 0, LENGTH));
        return fresh;
    }

    /**
     * What a slowed player's own client feels (refreshed every second while it lasts): they walk slowly and float down. A creature
     * needs none: its slowed time ({@link #time}) slows everything it does.
     */
    static void effects(Entity body) {
        if (body instanceof Player player) {
            player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 30, PLAYER_SLOWNESS, false, false, false));
            player.m_7292_(new MobEffectInstance(MobEffects.f_19591_, 30, 0, false, false, false));
        }
    }

    /** Ends a slowdown: the projectile flies on, the stored blows land at once ({@code release}), everyone is told. */
    static void end(Slow s, boolean release) {
        SLOWED.remove(s.body.m_19879_());
        Entity body = s.body;
        if (body instanceof Projectile shot && body.m_6084_()) {
            Borrowed.weightBack(shot);
            if (s.velocity != null) {
                shot.m_20256_(s.velocity);
            }
            shot.f_19812_ = true;
        }
        PieceNetwork.around(body, S2CUoFx.of(NoroMoves.UNSLOW, body.m_19879_(), 0));
        if (release && s.blows > 0 && body instanceof LivingEntity living && living.m_6084_()) {
            unleash(s, living);
        }
    }

    /** Delayed Kinetic Force: every stored blow at once: the damage (capped), the push, a burst of photons, the Conqueror's lightning. */
    static void unleash(Slow s, LivingEntity body) {
        ServerPlayer user = s.user.m_213877_() ? null : s.user;
        float damage = (float) Math.min(Math.min(s.stored, MOST_DAMAGE), body.m_21233_() * MOST_SHARE);
        double push = Math.sqrt(s.pushX * s.pushX + s.pushY * s.pushY + s.pushZ * s.pushZ);
        double k = push > PUSH_MOST ? PUSH_MOST / push : 1.0;
        Vec3 middle = StyleCombat.middle(body);
        releasing = true;
        try {
            body.f_19802_ = 0;
            if (user != null) {
                body.m_6469_(StyleCombat.of(user), damage);
            }
        } finally {
            releasing = false;
        }
        body.m_20334_(s.pushX * k, Math.max(0.25, s.pushY * k + 0.3), s.pushZ * k);
        body.f_19864_ = true;
        float size = (float) Math.min(1.0, 0.25 + s.blows * 0.12 + damage / 30.0);
        PieceNetwork.around(body, new S2CUoFx(NoroMoves.RELEASE, body.m_19879_(), user != null ? user.m_19879_() : 0, middle.f_82479_,
            middle.f_82480_, middle.f_82481_, 0, 0, 0, s.blows, 0, 0, size, 0));
        if (user != null) {
            NoroMoves.sounds(user, middle, NoroSounds.RELEASE, 0.8F + size * 0.6F, 1.05F - size * 0.15F, 2, 6);
            ConquerorAura.exploded(user, s.level, middle, 2.0 + 3.0 * size);
            shock(user, body, middle, damage * SHOCK, shockReach(size), size);
        }
    }

    /** How far a release throws what is round it, and how hard, of its own damage. */
    static final float SHOCK = 0.35F;

    public static double shockReach(double size) {
        return 1.5 + 2.0 * size;
    }

    /** A release goes off among others: a share of it on everybody close by. Whoever is slowed holds it back with the rest of their blows. */
    private static void shock(ServerPlayer user, LivingEntity body, Vec3 middle, float damage, double reach, double size) {
        if (damage < 0.5F) {
            return;
        }
        for (LivingEntity near : PikaMoves.foes(user, middle, reach)) {
            if (near == body) {
                continue;
            }
            boolean held = slowed(near);
            near.m_6469_(StyleCombat.of(user), damage);
            if (!held && !com.hexhaki.piece.boss.BossGuard.immovable(near)) {
                Vec3 way = near.m_20182_().m_82546_(body.m_20182_());
                double flat = Math.max(0.2, Math.sqrt(way.f_82479_ * way.f_82479_ + way.f_82481_ * way.f_82481_));
                double push = 0.4 + 0.7 * size;
                near.m_20334_(way.f_82479_ / flat * push, 0.25 + 0.25 * size, way.f_82481_ / flat * push);
                near.f_19864_ = true;
            }
        }
    }

    /**
     * Time's Up at {@code from}: every slowdown {@code user} put on ends as the shell of light reaches it (noro/PhotonArt.SNAP_SPEED), its
     * blows landing at once. Returns how many.
     */
    static int timesUp(ServerPlayer user, Vec3 from) {
        List<Slow> mine = new ArrayList<>();
        for (Slow s : SLOWED.values()) {
            if (s.user == user) {
                mine.add(s);
            }
        }
        for (Slow s : mine) {
            int when = when(s.body.m_20182_().m_82554_(from));
            NoroMoves.later(user, when, () -> {
                if (SLOWED.get(s.body.m_19879_()) == s) {
                    end(s, true);
                }
            });
        }
        return mine.size();
    }

    /** How long Time's Up takes to reach somebody {@code away} blocks off (ticks): the shell's own pace, never long. */
    public static int when(double away) {
        return 1 + (int) Math.min(15.0, away / com.hexhaki.piece.noro.PhotonArt.SNAP_SPEED);
    }

    /**
     * The server stopping (NoroKit.reset, before the world is saved): every slowed shot given back its fall and its speed, so none is
     * saved hanging in the air for good; nothing is told or released (no one is left to see it).
     */
    static void clear() {
        for (Slow s : SLOWED.values()) {
            if (s.body instanceof Projectile shot && s.velocity != null) {
                Borrowed.weightBack(shot);
                shot.m_20256_(s.velocity);
            }
        }
        SLOWED.clear();
        releasing = false;
    }

    /** Delayed Kinetic Force: a blow on a slowed body from someone is held back, added to the rest (a small pink flash shows it). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void blow(LivingAttackEvent event) {
        if (SLOWED.isEmpty() || releasing) {
            return;
        }
        LivingEntity body = event.getEntity();
        // the server's alone: a client's own swing posts this event too (LivingEntity.hurt on the client), and in one game the client
        // shares SLOWED with the built-in server: a client body found there would send packets from the client's world
        if (!(body.m_9236_() instanceof ServerLevel)) {
            return;
        }
        Slow s = SLOWED.get(body.m_19879_());
        Entity attacker = event.getSource().m_7639_();
        if (s == null || attacker == null || attacker == body || event.getAmount() <= 0.0F) {
            return;
        }
        event.setCanceled(true);
        s.stored += event.getAmount();
        s.blows++;
        Vec3 way = body.m_20182_().m_82546_(attacker.m_20182_());
        Vec3 flat = new Vec3(way.f_82479_, 0, way.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : flat.m_82541_();
        s.pushX += flat.f_82479_ * PUSH_EACH;
        s.pushY += PUSH_EACH * 0.4;
        s.pushZ += flat.f_82481_ * PUSH_EACH;
        Vec3 at = StyleCombat.middle(body);
        PieceNetwork.around(body, new S2CUoFx(NoroMoves.STORE, body.m_19879_(), attacker.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            (float) flat.f_82479_, 0, (float) flat.f_82481_, s.blows, 0, 0, 0, 0));
        s.level.m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.PieceSounds.event(NoroSounds.STORE),
            net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 0.9F + Math.min(0.5F, s.blows * 0.05F)); // each blow held a little higher
    }

    /**
     * A slowed creature's time runs {@link #TIME} times slower: it lives only one tick in {@link #TIME} (the rest are skipped whole:
     * its legs, its mind, its blows, its fall), so it moves on, slowly, and is never stunned. A player moves themself: never skipped.
     */
    @SubscribeEvent
    public static void time(LivingEvent.LivingTickEvent event) {
        if (SLOWED.isEmpty()) {
            return;
        }
        LivingEntity body = event.getEntity();
        if (body instanceof Player || !(body.m_9236_() instanceof ServerLevel level) || !SLOWED.containsKey(body.m_19879_())) {
            return;
        }
        if ((level.m_46467_() + body.m_19879_()) % TIME != 0) {
            event.setCanceled(true);
        }
    }

    /** The world's tick: projectiles kept crawling, effects refreshed, slowdowns that are over ended (their blows landing). */
    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SLOWED.isEmpty() || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        List<Slow> over = new ArrayList<>();
        for (Slow s : SLOWED.values()) {
            if (s.level != level) {
                continue;
            }
            if (!s.body.m_6084_() || s.body.m_9236_() != level) {
                over.add(s);
                continue;
            }
            if (now >= s.until) {
                over.add(s);
                continue;
            }
            if (s.body instanceof Projectile shot && s.velocity != null) {
                shot.m_20256_(s.velocity.m_82490_(CRAWL));
            } else if (now % 20 == 0) {
                effects(s.body);
            }
        }
        for (Slow s : over) {
            end(s, s.body.m_6084_());
        }
    }
}
