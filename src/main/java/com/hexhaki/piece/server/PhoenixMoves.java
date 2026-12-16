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

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.phoenix.PhoenixForm;
import com.hexhaki.piece.phoenix.PhoenixMoveArt;
import com.hexhaki.piece.phoenix.PhoenixStrike;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.7.2 (the owner: "Proceed"; the reference's Move Info and GIFs, docs/handoff/next-ai-3.6.3.md AD): the Phoenix's moves, each in both
 * forms (the human's and the phoenix's: server/PhoenixServer.phase). X Fujiazami: the dash in blue fire (the phoenix: the ram), carrying
 * whoever it meets and throwing them on at its end; C Talon Slam: the leap, the burning leg, the slam and its crater (the phoenix, held:
 * Hawk Rush, the rush, the grab, the whirl and the throw). The server moves the user and decides every hit; every client draws it from
 * small messages (S2CUoFx kinds 401 to 405: client/phoenix/PhoenixFx, the fire phoenix/PhoenixMoveArt). The Conqueror's lightning out of
 * every blast and at every blow (POINT ONE). Damage about the reference's fifth (its 60 is 12).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PhoenixMoves {
    /** Fujiazami: user; bx FUJI_CHARGE (x, y, z the feet), FUJI_DASH (x, y, z from, a the whole way), FUJI_END (x, y, z where, a the way);
     * by 1 as the phoenix. */
    public static final int FUJI = 401;
    public static final int FUJI_CHARGE = 0;
    public static final int FUJI_DASH = 1;
    public static final int FUJI_END = 2;
    /** 3.7.5: the phoenix's X, the fire tornado: x, y, z its foot at the start, a its step a tick, size its size (1, 1.4 with the
     * Conqueror's Haki and Ryou), ticks how long it runs. */
    public static final int FUJI_TORNADO = 3;
    /** Talon Slam: user; bx TALON_CROUCH, TALON_LEAP (x, y, z the feet), TALON_TOP (ticks the hang), TALON_BLAST (x, y, z the ground). */
    public static final int TALON = 402;
    public static final int TALON_CROUCH = 0;
    public static final int TALON_LEAP = 1;
    public static final int TALON_TOP = 2;
    public static final int TALON_BLAST = 3;
    /** Hawk Rush: user; bx HAWK_WRAP, HAWK_RUSH (on), HAWK_GRAB (id the body seized), HAWK_END. */
    public static final int HAWK = 403;
    public static final int HAWK_WRAP = 0;
    public static final int HAWK_RUSH = 1;
    public static final int HAWK_GRAB = 2;
    public static final int HAWK_END = 3;
    /** 3.7.5: the throw's blast (x, y, z where the one thrown was). */
    public static final int HAWK_THROW = 4;
    /** The human's temporary phoenix wings and tail: user; bx 1 on (ticks how long, by the pose: WINGS_SWEPT, WINGS_SPREAD), 0 off. */
    public static final int WINGS = 404;
    public static final int WINGS_SWEPT = 0;
    public static final int WINGS_SPREAD = 1;
    /** The human's flight (the owner: "Do the wings and the tail of the phoenix. That's enough."): the wings spread and the tail grown. */
    public static final int WINGS_FLIGHT = 2;
    /**
     * The phoenix's pose for a move: user; bx the act (ACT_*: 0 none: the move over), ticks how long. 5.6.5 (the owner's clips: "wait I
     * got animations done for you, apropriate them to the apropriate moves"): each act one of the owner's clips (phoenix/PhoenixClips),
     * sent at the very tick its blow lands so the clip's own contact lands with it: X the Fire Tornado's Wing Slash (ticks the wind: its
     * contact as the tornado rises); C Hawk Rush's Talon Snatch, reaching as it rushes, the claws closing on the grab and letting go at
     * the throw (ticks the whirl); V the Phoenix Brand's climb (Takeoff), its Phoenix Cry at the top (its peak as the dive starts), the
     * dive held, Phoenix Kick talons first, its contact at the impact; B the Phoenix Cannon's Beam Charge held as it charges, its beam cue
     * as it fires.
     */
    public static final int ACT = 405;
    public static final int ACT_SLASH = 1;
    public static final int ACT_SNATCH = 2;
    public static final int ACT_SEIZE = 3;
    public static final int ACT_RISE = 4;
    public static final int ACT_CRY = 5;
    public static final int ACT_DIVE = 6;
    public static final int ACT_KICK = 7;
    public static final int ACT_IMPACT = 8;
    public static final int ACT_BEAM = 9;
    public static final int ACT_FIRE = 10;
    /** 5.6.5: how many ticks the talons are thrown forward before the Brand's impact (its dive closes 2 to 5 blocks a tick). */
    public static final int KICK_LEAD = 3;
    /**
     * 3.7.3: Phoenix Inferno: user; bx INFERNO_FORM (x, y, z the chest: the wings and tail forming), INFERNO_KICK (x, y, z the hip, a the
     * way; by 1 the last kick, up), INFERNO_LAND (x, y, z the feet: the burst scattering the wings), VORTEX_ON (x, y, z the ground under
     * it, ticks), VORTEX_RISE (x, y, z where it rose from), VORTEX_DIVE (a the way down), VORTEX_BLAST (x, y, z the ground).
     */
    public static final int INFERNO = 406;
    public static final int INFERNO_FORM = 0;
    public static final int INFERNO_KICK = 1;
    public static final int INFERNO_LAND = 2;
    public static final int VORTEX_ON = 10;
    public static final int VORTEX_RISE = 11;
    public static final int VORTEX_DIVE = 12;
    public static final int VORTEX_BLAST = 13;
    /**
     * 3.7.3: Bluebird: user; bx BLUE_CHARGE (ticks the longest hold; by 1 the phoenix), BLUE_FIRE (id the ball, x, y, z from, a its step
     * a tick, size its heart, ticks its longest flight), BLUE_BOOM (id the ball, x, y, z where, size the blast's radius), BLUE_OFF.
     */
    public static final int BLUE = 407;
    public static final int BLUE_CHARGE = 0;
    public static final int BLUE_FIRE = 1;
    public static final int BLUE_BOOM = 2;
    public static final int BLUE_OFF = 3;
    /** 3.7.7: the phoenix's flamethrower (M1 held): user; bx 1 on, 0 off. */
    public static final int FLAME = 408;
    /**
     * 3.7.7 (the owner: "Transformed M1, shall make the bird open it's beak and act as a flamethrower (blasting flames at the target like the
     * dragon does)"), as the dragon's breath (server/UoMoves.flame): how far it reaches (blocks), its cone's half-angle (degrees), how long
     * it can be held (ticks), the shortest flame (ticks), its burn every {@link #FLAME_EVERY} ticks, how long a body caught burns
     * (seconds), its cooldown once it stops; where the beak is (blocks over the feet, ahead along the look: the phoenix's, hovering).
     */
    public static final double FLAME_RANGE = 24.0;
    static final double FLAME_CONE = 10.0;
    public static final int FLAME_MAX = 100;
    static final int FLAME_LEAST = 6;
    /** After 4.8.2 (the owner: "better to use and better for combo potential / burst damage"): a burn every 4 ticks of 2.6 (was 5 of 3). */
    static final int FLAME_EVERY = 4;
    public static final float FLAME_HURT = 2.6F;
    static final int FLAME_FIRE = 5;
    static final int FLAME_COOL = 80;
    public static final double BEAK_UP = 2.2;
    public static final double BEAK_AHEAD = 2.3;

    /**
     * Damage (the reference's at max level, about a fifth: Fujiazami 60 and 75, Talon Slam 7 then 70, Hawk Rush 95). After 4.8.2 (the
     * owner: "give every move some love, same idea but better and more graceful, better to use and better for combo potential / burst
     * damage"): Fujiazami a burn as it catches ({@link #FUJI_CATCH_HURT}) and more if the dash ends on a wall ({@link #FUJI_WALL_HURT});
     * the slam 15 (was 14); Hawk Rush's grab 5 (was 4), its throw 14 (was 15) and the crash where the one thrown lands
     * ({@link #HAWK_CRASH_HURT}).
     */
    public static final float FUJI_HURT = 12.0F;
    public static final float FUJI_CATCH_HURT = 3.0F;
    public static final float FUJI_WALL_HURT = 4.0F;
    public static final float FUJI_RAM_HURT = 15.0F;
    public static final float TALON_LEAP_HURT = 1.5F;
    public static final float TALON_SLAM_HURT = 15.0F;
    public static final float HAWK_GRAB_HURT = 5.0F;
    /** About how long Hawk Rush holds what it seized (ticks), as the shared hard-control ladder counts it. */
    static final int HAWK_HOLD = 40;
    public static final float HAWK_THROW_HURT = 14.0F;
    public static final float HAWK_CRASH_HURT = 6.0F;
    /**
     * Who is caught along the dash (blocks from the one dashing), how far the stagger at the leap reaches. After 4.8.2: wider catches
     * (2.6, was 2.2; the leap's 3.5, was 3; Hawk Rush's 3, was 2.6) and a quicker rush (1.75, was 1.5).
     */
    public static final double FUJI_CATCH = 2.6;
    public static final double FUJI_RAM_CATCH = 3.0;
    public static final double TALON_STAGGER = 3.5;
    public static final double HAWK_CATCH = 3.0;
    public static final double HAWK_SPEED = 1.75;
    /**
     * After 4.8.2, the combo windows: how long each finisher holds whoever it struck (ticks, the slowness the sword's stun is: long enough
     * for the next move to land, not to lock): the dash's throw (more against a wall), the leap's stagger, the slam, the last kick, the
     * Hawk Rush's grab and throw and crash, a sphere's blast (the Phoenix Brand's and the Phoenix Cannon's with them).
     */
    public static final int FUJI_STUN = 14;
    public static final int FUJI_WALL_STUN = 22;
    public static final int TALON_LEAP_STUN = 18;
    public static final int TALON_STUN = 16;
    public static final int INFERNO_STUN = 20;
    public static final int HAWK_STUN = 20;
    public static final int BLUE_STUN = 12;
    /** 6.1.5: the cooldowns in the Gura fruit's range (were 140, 240, 180, 200, 260, 220). */
    static final int FUJI_COOL = 100;
    /** 3.7.5: the fire tornado (the owner: "X transformed becomes a massive tornado like the dragon fruit but bigger and made of beautiful
     * flames (blue and yellow), causes burn and damage + carry stun"): its pace, how far it runs, its burn every 10 ticks, how long a
     * body caught burns (seconds), its cooldown. After 4.8.2: quicker (0.55, was 0.5), steered after the look (at most
     * {@link #TORNADO_TURN} degrees a tick, while its phoenix is within {@link #TORNADO_LEASH}), a burn every {@link #TORNADO_EVERY} ticks
     * of 1.8 (was 10 of 2.5), and at its end it bursts ({@link #TORNADO_END_HURT}, {@link #TORNADO_END_RADIUS}). */
    public static final double TORNADO_SPEED = 0.55;
    public static final double TORNADO_RANGE = 35.0;
    public static final float TORNADO_HURT = 1.8F;
    static final int TORNADO_EVERY = 6;
    static final double TORNADO_TURN = 5.0;
    static final double TORNADO_LEASH = 48.0;
    public static final float TORNADO_END_HURT = 8.0F;
    public static final double TORNADO_END_RADIUS = 4.5;
    static final int TORNADO_FIRE = 4;
    static final int TORNADO_COOL = 160;
    static final int TALON_COOL = 120;
    static final int HAWK_COOL = 140;
    /** 3.7.3 (the reference's: Phoenix Inferno 12 ticks of 2.5 then 75, transformed 42 ticks of 0.9, 75 the leap, 75 the slam; Bluebird
     * 45, transformed 4 of 45). */
    /** After 4.8.2: the kicks growing harder (0.5 to 1.1, were 0.5 each), the last 16 (was 15). */
    public static final float INFERNO_KICK_HURT = 0.5F;
    public static final float INFERNO_KICK_MOST = 1.1F;
    public static final float INFERNO_LAST_HURT = 16.0F;
    public static final float BLUE_HURT = 9.0F;
    static final int INFERNO_COOL = 180;
    static final int BLUE_COOL = 160;
    /** After 4.8.2: Bluebird's sphere turns toward the one aimed at when it flew (degrees a tick), seen again every few ticks. */
    static final double BLUE_HOME = 3.5;
    static final int BLUE_TELL = 3;

    /**
     * After 4.8.2 (the owner: "better for combo potential / burst damage"): the Blue Flame Brand. Every Phoenix blow that lands brands its
     * foe with blue flame for {@link #BRAND_TICKS} (seen: {@link #BRAND}); each other key's move already on the brand makes the blow
     * {@link #BRAND_STEP} harder (X, C, V, B, M1: three different, +40%); the third different key's move to land on it bursts the brand
     * (BRAND_BURST, the phoenix's BRAND_BURST_BIRD: the Conqueror's lightning out of the burst) and it is gone. A combo of three moves is
     * the burst.
     */
    public static final int BRAND = 409;
    /**
     * After 4.8.2 (the owner, of the phoenix's V and B: "lame very lame, in every way"; asked, they chose these): the Phoenix Cannon (its
     * B: CANNON_CHARGE the orb in the beak, x, y, z the user's feet; CANNON_FIRE the shot, x, y, z the beak, a its step, size its charge,
     * ticks its flight; CANNON_BOOM its blast, size its radius; CANNON_OFF the charge dropped) and the Phoenix Brand (its V: DIVE_UP the
     * climb, x, y, z the feet; DIVE_TOP the flare at the top; DIVE_STRIKE the dive, x, y, z where it began, a to where it strikes, ticks
     * its longest; DIVE_BOOM the impact, size the blast's radius; DIVE_OFF over before it struck). Their fire: phoenix/PhoenixStrike.
     */
    public static final int CANNON = 410;
    public static final int CANNON_CHARGE = 0;
    public static final int CANNON_FIRE = 1;
    public static final int CANNON_BOOM = 2;
    public static final int CANNON_OFF = 3;
    public static final int DIVE = 411;
    public static final int DIVE_UP = 0;
    public static final int DIVE_TOP = 1;
    public static final int DIVE_STRIKE = 2;
    public static final int DIVE_BOOM = 3;
    public static final int DIVE_OFF = 4;
    /** The Phoenix Brand's blast, the extra blow on those it dragged down, its pillar's burn (every DIVE_BURN_EVERY ticks), its hold. */
    public static final float DIVE_HURT = 22.0F;
    public static final float DIVE_TALON_HURT = 8.0F;
    public static final float DIVE_BURN_HURT = 1.2F;
    static final int DIVE_BURN_EVERY = 5;
    public static final int DIVE_STUN = 18;
    /** Who the dive drags down with it (blocks round the phoenix's chest). */
    public static final double DIVE_CATCH = 2.8;
    /** The Phoenix Cannon: each one it pierces (more for the charge), its blast (more for the charge), the line's reach round it. */
    public static final float CANNON_PIERCE_HURT = 8.0F;
    public static final float CANNON_PIERCE_MORE = 6.0F;
    public static final float CANNON_HURT = 16.0F;
    public static final float CANNON_MORE = 8.0F;
    public static final double CANNON_WIDE = 1.4;
    static final int CANNON_RECOIL = 3;
    public static final int BRAND_TICKS = 80;
    public static final float BRAND_STEP = 0.2F;
    public static final int BRAND_MOVES = 3;
    public static final float BRAND_BURST = 8.0F;
    public static final float BRAND_BURST_BIRD = 10.0F;
    /** The brand's keys (one bit each). */
    public static final int KEY_X = 0;
    public static final int KEY_C = 1;
    public static final int KEY_V = 2;
    public static final int KEY_B = 3;
    public static final int KEY_M1 = 4;

    static final class State {
        long busyUntil;
        UoMoves.Live move;
        /** Hawk Rush held (let go: it ends once the shortest rush is done). */
        boolean hawkHeld;
        /** 3.7.3: Bluebird held (let go: the ball flies, once the shortest hold is done). */
        boolean blueHeld;
        /** 3.7.7: M1 held (let go: the flame stops, once the shortest is done). */
        boolean flameHeld;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final List<UoMoves.Live> LIVE = new ArrayList<>();
    private static int seeds;

    private PhoenixMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, int ticks) {
        ItoMoves.fx(player, kind, id, at, a, bx, by, 0, ticks);
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double size, int ticks) {
        ItoMoves.fx(player, kind, id, at, a, bx, by, size, ticks);
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        ItoMoves.sound(player, at, name, volume, pitch);
    }

    /** Whether the user is the phoenix now (the change itself: neither). */
    static boolean phoenix(ServerPlayer player) {
        return PhoenixServer.phase(player) == PhoenixForm.PHOENIX;
    }

    static boolean changing(ServerPlayer player) {
        int phase = PhoenixServer.phase(player);
        return phase == PhoenixForm.FORMING || phase == PhoenixForm.UNFORMING;
    }

    /**
     * A blow of fire on {@code body} by the move on key {@code key} (KEY_*): damage (its brand's bonus on it), a push, held {@code stun}
     * ticks (0: not), the Conqueror's lightning at it; then branded (and the brand burst, the third key). Whether it landed.
     */
    static boolean hit(ServerPlayer player, LivingEntity body, float damage, Vec3 push, int key, int stun) {
        float bonus = brandBonus(player, body, key);
        boolean landed = MaguMoves.hurt(player, body, (ItoMoves.coated(player) ? damage * 1.25F : damage) * bonus);
        if (landed) {
            StyleCombat.push(body, push);
            stun(body, stun);
        }
        ItoMoves.lightning(player, StyleCombat.middle(body));
        if (landed) {
            brand(player, body, key);
        }
        return landed;
    }

    /** After 4.8.2: {@code body} held {@code ticks} (the sword's stun: slowness IV), the combo's window. */
    static void stun(LivingEntity body, int ticks) {
        if (ticks > 0) {
            body.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_, ticks, 3, false, false,
                false));
        }
    }

    /**
     * After 4.8.2: a blast of the Phoenix's at {@code at} (as UoMoves.explode: everyone within {@code radius}, the nearer the harder, set
     * alight {@code fire} seconds, thrown by {@code knock}, the Conqueror's lightning out of it), each blow through {@link #hit} (the brand,
     * the stun). The bodies it struck.
     */
    static List<LivingEntity> blast(ServerPlayer user, ServerLevel level, Vec3 at, Vec3 dir, double radius, float damage, int fire, double knock,
                                    int key, int stun) {
        ConquerorAura.exploded(user, level, at, radius);
        ShipStrikes.sphere(user, at, radius, damage); // 5.4.0: the ships it meets
        List<LivingEntity> struck = new ArrayList<>();
        for (LivingEntity body : ItoMoves.foes(user, at, radius + 1.0)) {
            Vec3 middle = StyleCombat.middle(body);
            double d = middle.m_82554_(at);
            if (d > radius + body.m_20205_() * 0.5) {
                continue;
            }
            float share = (float) Math.max(0.35, 1.0 - d / (radius + 0.5));
            Vec3 away = middle.m_82546_(at);
            away = away.m_82556_() < 1.0E-6 ? dir : away.m_82541_();
            Vec3 launch = away.m_82490_(knock * share).m_82549_(dir.m_82490_(0.3 * knock)).m_82520_(0.0, 0.35 * knock * share, 0.0);
            if (hit(user, body, damage * share, Vec3.f_82478_, key, stun)) {
                if (fire > 0) {
                    body.m_20254_(fire);
                }
                Impact.hit(user, body, StyleCombat.spec(knock > 1.5 ? com.hexhaki.piece.style.Hit.Weight.HEAVY
                    : com.hexhaki.piece.style.Hit.Weight.MEDIUM, launch));
                struck.add(body);
            }
        }
        return struck;
    }

    /** A brand on a foe: whose, until when, its keys (a bit each). */
    static final class Brand {
        UUID owner;
        long until;
        int keys;
    }

    static final Map<Integer, Brand> BRANDS = new HashMap<>();

    /** How much harder a blow of {@code key} is on {@code body}'s brand (1 + BRAND_STEP for each other key on it). */
    static float brandBonus(ServerPlayer user, LivingEntity body, int key) {
        Brand b = BRANDS.get(body.m_19879_());
        if (b == null || !b.owner.equals(user.m_20148_()) || now(user) > b.until) {
            return 1.0F;
        }
        return 1.0F + BRAND_STEP * Integer.bitCount(b.keys & ~(1 << key));
    }

    /** {@code body} branded by {@code key} (shown when it is new or its keys change); the third different key bursts it. */
    static void brand(ServerPlayer user, LivingEntity body, int key) {
        long now = now(user);
        Brand b = BRANDS.get(body.m_19879_());
        if (b == null || !b.owner.equals(user.m_20148_()) || now > b.until) {
            b = new Brand();
            b.owner = user.m_20148_();
            BRANDS.put(body.m_19879_(), b);
        }
        int had = b.keys;
        b.keys |= 1 << key;
        boolean told = had != b.keys || b.until - now < BRAND_TICKS / 2;
        b.until = now + BRAND_TICKS;
        if (Integer.bitCount(b.keys) >= BRAND_MOVES) {
            BRANDS.remove(body.m_19879_());
            Vec3 at = StyleCombat.middle(body);
            fx(user, BRAND, body.m_19879_(), at, Vec3.f_82478_, 1, 0, 1.0, (int) PhoenixBlastTicks.BURST);
            if (MaguMoves.hurt(user, body, phoenix(user) ? BRAND_BURST_BIRD : BRAND_BURST)) {
                Impact.hit(user, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.HEAVY, new Vec3(0.0, 0.45, 0.0)));
            }
            ConquerorAura.exploded(user, (ServerLevel) user.m_9236_(), at, 2.5); // POINT ONE: the burst throws the lightning out of it
            sound(user, at, UoSounds.BLAST, 1.5F, 1.35F);
            return;
        }
        if (told) {
            // its keys' count in the size (the clients show more flames for more)
            fx(user, BRAND, body.m_19879_(), StyleCombat.middle(body), Vec3.f_82478_, 0, 0, Integer.bitCount(b.keys), BRAND_TICKS);
        }
    }

    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (s.move != null && !LIVE.contains(s.move)) {
            s.move = null; // it ended without saying so (its user gone and back)
        }
        if (now < s.busyUntil || s.move != null || player.m_20159_() || changing(player)) {
            return;
        }
        boolean bird = phoenix(player);
        if (slot == PhoenixKit.FUJIAZAMI.slot()) {
            com.hexhaki.fruit.FruitMove move = bird ? PhoenixKit.FUJIAZAMI_PHOENIX : PhoenixKit.FUJIAZAMI;
            if (ItoMoves.ready(player, move)) {
                ItoMoves.cool(player, move, bird ? TORNADO_COOL : FUJI_COOL);
                // 3.7.5: as the phoenix, X is the fire tornado (the ram is gone: "the phoenix should never do a 360")
                start(player, s, bird ? new FireTornado(player, now) : new Dash(player, false, now));
            }
        } else if (slot == PhoenixKit.TALON_SLAM.slot()) {
            if (bird) {
                if (ItoMoves.ready(player, PhoenixKit.HAWK_RUSH)) {
                    ItoMoves.cool(player, PhoenixKit.HAWK_RUSH, HAWK_COOL);
                    s.hawkHeld = true;
                    start(player, s, new Rush(player, now));
                }
            } else if (ItoMoves.ready(player, PhoenixKit.TALON_SLAM)) {
                ItoMoves.cool(player, PhoenixKit.TALON_SLAM, TALON_COOL);
                start(player, s, new Slam(player, now));
            }
        } else if (slot == PhoenixKit.INFERNO.slot()) {
            com.hexhaki.fruit.FruitMove move = bird ? PhoenixKit.INFERNO_PHOENIX : PhoenixKit.INFERNO;
            if (ItoMoves.ready(player, move)) {
                ItoMoves.cool(player, move, INFERNO_COOL);
                // after 4.8.2: as the phoenix the Phoenix Brand (was the whirlpool)
                start(player, s, bird ? new Dive(player, now) : new Kicks(player, now));
            }
        } else if (slot == PhoenixKit.BLUEBIRD.slot()) {
            com.hexhaki.fruit.FruitMove move = bird ? PhoenixKit.BLUEBIRD_PHOENIX : PhoenixKit.BLUEBIRD;
            if (ItoMoves.ready(player, move)) {
                ItoMoves.cool(player, move, BLUE_COOL);
                s.blueHeld = true;
                // after 4.8.2: as the phoenix the Phoenix Cannon (was one great sphere)
                start(player, s, bird ? new Cannon(player, now) : new Charge(player, false, now));
            }
        }
    }

    static void release(ServerPlayer player, int slot) {
        State s = STATES.get(player.m_20148_());
        if (s != null && slot == PhoenixKit.TALON_SLAM.slot()) {
            s.hawkHeld = false;
        }
        if (s != null && slot == PhoenixKit.BLUEBIRD.slot()) {
            s.blueHeld = false;
        }
    }

    /**
     * 3.7.7: M1 held down or let go as the phoenix (network/C2SDragon): the flamethrower on (not while another move runs, while it
     * changes, or before its cooldown is over) and off. Returns at once for anyone who is not the phoenix.
     */
    public static void flame(ServerPlayer player, boolean on) {
        if (!on) {
            State s = STATES.get(player.m_20148_());
            if (s != null) {
                s.flameHeld = false;
            }
            return;
        }
        if (!phoenix(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (s.move != null && !LIVE.contains(s.move)) {
            s.move = null;
        }
        if (now < s.busyUntil || s.move != null || player.m_20159_() || !ItoMoves.ready(player, PhoenixKit.FLAMETHROWER)) {
            return;
        }
        s.flameHeld = true;
        start(player, s, new Flame(player, now));
    }

    static void start(ServerPlayer player, State s, UoMoves.Live move) {
        s.move = move;
        LIVE.add(move);
    }

    static void done(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s != null) {
            s.move = null;
            s.busyUntil = now(player) + 4;
        }
    }

    /** Sets the user going at {@code v} (blocks a tick) this tick, their fall forgotten (the game's gravity made up for). */
    static void drive(ServerPlayer player, Vec3 v) {
        // the game's pull down (0.08 a tick) made up for, unless standing on the ground or flying (the phoenix: no gravity)
        boolean still = player.m_20096_() && v.f_82480_ <= 0.0 || player.m_150110_().f_35935_;
        player.m_20256_(v.m_82520_(0.0, still ? 0.0 : 0.08, 0.0));
        player.f_19864_ = true;
        player.f_19789_ = 0.0F;
    }

    /** Holds {@code body} at {@code at} this tick (carried, seized). */
    static void pin(LivingEntity body, Vec3 at) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // a boss is struck, never carried nor seized
        }
        body.m_20256_(Vec3.f_82478_);
        body.f_19864_ = true;
        body.m_6021_(at.f_82479_, at.f_82480_, at.f_82481_);
    }

    // ------------------------------------------------------------------------------------------------------ X: Fujiazami

    /**
     * Fujiazami (the reference's: "dashes forward in a burst blue flames and pulls anyone in range with it eventually throwing the
     * enemy forward dealing damage after the dash is finished"): the fire gathering at the feet (the phoenix: its wings swept forward),
     * the dash along the look (the human level along the ground, the phoenix the way it looks), whoever comes within reach carried in
     * front, thrown on at its end in a spray of flame (the Conqueror's lightning out of it). A wall stops it short.
     */
    static final class Dash implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final boolean bird;
        final long born;
        final int seed = ++seeds;
        final int wind;
        final int ticks;
        final double reach;
        final List<LivingEntity> caught = new ArrayList<>();
        Vec3 way;
        Vec3 from;
        boolean over;

        Dash(ServerPlayer user, boolean bird, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.bird = bird;
            this.born = now;
            this.wind = bird ? PhoenixMoveArt.FUJI_WIND : PhoenixMoveArt.FUJI_CHARGE;
            this.ticks = bird ? PhoenixMoveArt.FUJI_RAM : PhoenixMoveArt.FUJI_DASH;
            this.reach = bird ? PhoenixMoveArt.FUJI_RAM_REACH : PhoenixMoveArt.FUJI_REACH;
            Vec3 feet = user.m_20182_();
            if (bird) {
                sound(user, feet, UoSounds.GUST, 1.2F, 1.1F);
            } else {
                ItoMoves.animate(user, "phoenix_fuji");
                fx(user, WINGS, this.seed, feet, Vec3.f_82478_, 1, WINGS_SWEPT, this.wind + this.ticks + 10);
                sound(user, feet, UoSounds.FLAME_START, 1.0F, 1.2F);
            }
            fx(user, FUJI, this.seed, feet, user.m_20154_(), FUJI_CHARGE, bird ? 1 : 0, this.wind);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level || !STATES.containsKey(this.user.m_20148_())) {
                this.over = true;
                return true;
            }
            long t = now - this.born;
            if (t < this.wind) {
                drive(this.user, Vec3.f_82478_);
                return false;
            }
            if (t == this.wind) {
                Vec3 look = this.user.m_20154_();
                this.way = this.bird ? look.m_82541_() : ItoMoves.flat(this.user);
                this.from = this.user.m_20182_();
                Vec3 to = IronFist.blocked(this.user, this.from, this.way, this.reach);
                fx(this.user, FUJI, this.seed, this.from, to.m_82546_(this.from), FUJI_DASH, this.bird ? 1 : 0, this.ticks);
                sound(this.user, this.from, IronSounds.DASH, 1.2F, this.bird ? 0.8F : 1.0F);
                sound(this.user, this.from, UoSounds.WHOOSH, 1.2F, this.bird ? 0.75F : 0.95F);
            }
            Vec3 at = this.user.m_20182_();
            if (t < this.wind + this.ticks) {
                double step = this.reach / this.ticks;
                Vec3 before = at;
                drive(this.user, this.way.m_82490_(step));
                // whoever comes within reach is carried in front
                double catchR = this.bird ? FUJI_RAM_CATCH : FUJI_CATCH;
                Vec3 middle = at.m_82520_(0.0, 1.0, 0.0);
                ShipStrikes.sphere(this.user, middle, catchR, this.bird ? FUJI_RAM_HURT : FUJI_HURT); // 5.4.0: the ram into a hull
                for (LivingEntity body : ItoMoves.foes(this.user, middle, catchR)) {
                    if (!this.caught.contains(body)) {
                        this.caught.add(body);
                        // after 4.8.2: a burn as it is caught up (the brand on it from the first touch)
                        hit(this.user, body, FUJI_CATCH_HURT, Vec3.f_82478_, KEY_X, 0);
                        Impact.hit(this.user, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.LIGHT, Vec3.f_82478_));
                    }
                }
                Vec3 front = at.m_82549_(this.way.m_82490_(this.bird ? 2.4 : 1.4));
                for (LivingEntity body : this.caught) {
                    if (body.m_6084_()) {
                        pin(body, front.m_82549_(this.way.m_82490_(step)));
                    }
                }
                // a wall: it stops short (the dash's own end comes now), whoever it carries crushed against it
                if (t > this.wind + 1 && this.last != null && before.m_82554_(this.last) < step * 0.25) {
                    this.wall = true;
                    end(at);
                    return true;
                }
                this.last = before;
                return false;
            }
            end(at);
            return true;
        }

        Vec3 last;
        boolean wall;

        void end(Vec3 at) {
            this.over = true;
            Vec3 heart = at.m_82520_(0.0, 1.0, 0.0).m_82549_(this.way.m_82490_(this.bird ? 2.4 : 1.4));
            fx(this.user, FUJI, this.seed, heart, this.way, FUJI_END, this.bird ? 1 : 0, PhoenixMoveArt.FUJI_BURST);
            drive(this.user, this.way.m_82490_(0.2));
            Vec3 flat = new Vec3(this.way.f_82479_, 0.0, this.way.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : flat.m_82541_();
            // after 4.8.2 (the owner: "better for combo potential"): thrown up in front, not far off (was 1.8 on, 0.55 up), held a moment
            // for the next move; crushed on a wall, harder and held longer
            for (LivingEntity body : this.caught) {
                if (body.m_6084_()) {
                    Vec3 push = this.wall ? flat.m_82490_(-0.3).m_82520_(0.0, 0.35, 0.0) : flat.m_82490_(this.bird ? 1.4 : 0.9).m_82520_(0.0, 0.75, 0.0);
                    float hurt = (this.bird ? FUJI_RAM_HURT : FUJI_HURT) + (this.wall ? FUJI_WALL_HURT : 0.0F);
                    hit(this.user, body, hurt, push, KEY_X, this.wall ? FUJI_WALL_STUN : FUJI_STUN);
                    Impact.hit(this.user, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.HEAVY, push));
                }
            }
            ConquerorAura.exploded(this.user, this.level, heart, this.bird ? 4.0 : 3.0);
            sound(this.user, heart, UoSounds.BLAST, this.bird ? 2.0F : 1.4F, this.bird ? 0.85F : 1.05F);
            done(this.user);
        }
    }

    /** The fire art's lifetimes (phoenix/PhoenixBlast) as tick counts for the messages. */
    static final class PhoenixBlastTicks {
        static final double BURST = com.hexhaki.piece.phoenix.PhoenixBlast.BURST_LIFE;
    }

    /**
     * 3.7.5, X as the phoenix (the owner: "X transformed becomes a massive tornado like the dragon fruit but bigger and made of beautiful
     * flames (blue and yellow), causes burn and damage + carry stun. (With COnqueror + Ryou haki makes lightning from the tornado e makes
     * it bigger."): the phoenix sweeps its wings forward and beats them, and a fire tornado rises in front of it and runs on along the
     * ground the way it looked ({@link #TORNADO_RANGE} blocks): whoever its funnel takes is carried round and up in it (the stun), burnt
     * ({@link #TORNADO_HURT} every 10 ticks, set alight) and flung on at its end. With the Conqueror's Haki and Ryou on it is 1.4 times as
     * big and throws the Conqueror's lightning out of its funnel.
     */
    static final class FireTornado implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final long born;
        final int seed = ++seeds;
        final List<LivingEntity> caught = new ArrayList<>();
        final double big;
        Vec3 base;
        Vec3 step;
        int life;
        boolean turned;
        double toldY;
        boolean over;

        FireTornado(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            this.big = ConquerorAura.awakened(user) ? 1.4 : 1.0;
            fx(user, ACT, this.seed, user.m_20182_(), Vec3.f_82478_, ACT_SLASH, 0, PhoenixMoveArt.FUJI_WIND);
            // its flames end as the tornado rises (the charge's life is its ticks and 2)
            fx(user, FUJI, this.seed, user.m_20182_(), Vec3.f_82478_, FUJI_CHARGE, 1, PhoenixMoveArt.FUJI_WIND - 2);
            sound(user, user.m_20182_(), UoSounds.GUST, 1.3F, 0.9F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level) {
                return true;
            }
            long t = now - this.born;
            if (t < PhoenixMoveArt.FUJI_WIND) {
                if (STATES.containsKey(this.user.m_20148_())) {
                    drive(this.user, Vec3.f_82478_);
                }
                return false;
            }
            if (this.base == null) {
                Vec3 flat = ItoMoves.flat(this.user);
                Vec3 ahead = this.user.m_20182_().m_82549_(flat.m_82490_(4.0));
                Vec3 g = ItoMoves.ground(this.level, ahead, 3.0, 16.0);
                this.base = g != null ? g : ahead;
                this.step = flat.m_82490_(TORNADO_SPEED);
                this.life = (int) Math.round(TORNADO_RANGE / TORNADO_SPEED);
                this.toldY = this.base.f_82480_;
                fx(this.user, FUJI, this.seed, this.base, this.step, FUJI_TORNADO, 0, this.big, this.life);
                sound(this.user, this.base, UoSounds.TORNADO, 2.0F, 0.9F);
                sound(this.user, this.base, UoSounds.FLAME_START, 1.6F, 0.8F);
                done(this.user);
            }
            int age = (int) (t - PhoenixMoveArt.FUJI_WIND);
            // after 4.8.2 (the owner: "better to use"): steered after its phoenix's look while it is near, a few degrees a tick; the
            // clients told of its new way every few ticks it turns
            if (this.user.m_6084_() && this.user.m_20182_().m_82554_(this.base) < TORNADO_LEASH && phoenix(this.user)) {
                Vec3 want = ItoMoves.flat(this.user);
                double have = Math.atan2(this.step.f_82481_, this.step.f_82479_);
                double aim = Math.atan2(want.f_82481_, want.f_82479_);
                double turn = Math.atan2(Math.sin(aim - have), Math.cos(aim - have));
                double most = Math.toRadians(TORNADO_TURN);
                if (Math.abs(turn) > 1.0E-3) {
                    double a = have + Math.max(-most, Math.min(most, turn));
                    this.step = new Vec3(Math.cos(a) * TORNADO_SPEED, 0.0, Math.sin(a) * TORNADO_SPEED);
                    this.turned = true;
                }
            }
            if (this.turned && age % 4 == 0 && age + 4 < this.life) {
                this.turned = false;
                fx(this.user, FUJI, this.seed, this.base, this.step, FUJI_TORNADO, 0, this.big, this.life - age);
            }
            Vec3 next = this.base.m_82549_(this.step);
            Vec3 g = ItoMoves.ground(this.level, next, 2.0, 6.0);
            this.base = g != null && Math.abs(g.f_82480_ - next.f_82480_) < 1.6 ? g : next;
            // up or down a slope: the clients told where its foot is now (they run it on flat)
            if (Math.abs(this.base.f_82480_ - this.toldY) > 0.6) {
                this.turned = true;
                this.toldY = this.base.f_82480_;
            }
            if (age % 80 == 0 && age > 0 && age + 20 < this.life) {
                sound(this.user, this.base.m_82520_(0.0, 2.0, 0.0), UoSounds.TORNADO, 2.0F, 0.9F);
            }
            double tall = com.hexhaki.piece.phoenix.PhoenixBlast.TORNADO_TALL * this.big;
            double low = com.hexhaki.piece.phoenix.PhoenixBlast.TORNADO_LOW * this.big;
            double high = com.hexhaki.piece.phoenix.PhoenixBlast.TORNADO_HIGH * this.big;
            ShipStrikes.line(this.user, this.base, this.base.m_82520_(0.0, tall, 0.0), high, TORNADO_HURT * 2.0F); // 5.4.0: grinding a hull
            for (LivingEntity body : ItoMoves.foes(this.user, this.base.m_82520_(0.0, tall * 0.5, 0.0), high + tall * 0.5)) {
                double h = Math.max(0.0, Math.min(tall, body.m_20186_() - this.base.f_82480_));
                double radius = low + (high - low) * h / tall;
                double dx = body.m_20185_() - this.base.f_82479_;
                double dz = body.m_20189_() - this.base.f_82481_;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > radius + 0.6 || body.m_20186_() < this.base.f_82480_ - 1.0) {
                    continue;
                }
                if (!this.caught.contains(body)) {
                    this.caught.add(body);
                }
                // carried round the funnel (counter-clockwise from above), drawn to a ring inside it, lifted, on with it
                double ring = Math.max(1.0, radius * 0.55);
                double ux = r < 1.0E-3 ? 1.0 : dx / r;
                double uz = r < 1.0E-3 ? 0.0 : dz / r;
                double pull = (ring - r) * 0.35;
                double vx = -uz * 0.6 + ux * pull + this.step.f_82479_;
                double vz = ux * 0.6 + uz * pull + this.step.f_82481_;
                double vy = h < tall - 2.0 ? 0.24 : 0.02;
                body.m_20334_(vx, vy, vz);
                body.f_19864_ = true;
                body.f_19789_ = 0.0F;
                if (age % TORNADO_EVERY == 0) {
                    hit(this.user, body, TORNADO_HURT, Vec3.f_82478_, KEY_X, 0);
                    body.m_20254_(TORNADO_FIRE);
                }
            }
            // the Conqueror's lightning out of its funnel (visual only)
            if (this.big > 1.0 && age % 6 == 0) {
                double a = age * 0.7;
                double h = tall * (0.2 + 0.6 * ((age * 0.37) % 1.0));
                double rad = low + (high - low) * h / tall;
                ConquerorAura.mixed(this.user, this.base.m_82520_(Math.cos(a) * rad, h, Math.sin(a) * rad), 4.0, 3, -1.0);
            }
            if (age >= this.life) {
                this.over = true;
                // after 4.8.2 (the owner: "burst damage"): it bursts where it ends, flinging up whoever it carried (held a moment, for the
                // next move)
                Vec3 heart = this.base.m_82520_(0.0, tall * 0.35, 0.0);
                double radius = TORNADO_END_RADIUS * this.big;
                blast(this.user, this.level, heart, new Vec3(0.0, 1.0, 0.0), radius, TORNADO_END_HURT, TORNADO_FIRE, 1.2, KEY_X, FUJI_STUN);
                fx(this.user, BLUE, ++seeds, heart, this.step, BLUE_BOOM, 0, radius, (int) PhoenixBlastTicks.BURST);
                sound(this.user, heart, UoSounds.EXPLODE, 1.6F, 1.05F);
                Vec3 forward = this.step.m_82541_();
                for (LivingEntity body : this.caught) {
                    if (body.m_6084_()) {
                        body.m_20334_(forward.f_82479_ * 0.8, 0.9, forward.f_82481_ * 0.8);
                        body.f_19864_ = true;
                    }
                }
                return true;
            }
            return false;
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Talon Slam

    /**
     * Talon Slam (the reference's: "the user jumps up, stunning players that are near, lights their right leg on fire, and then smashes
     * down in front or below them with an explosion of blue flames"): the crouch, the leap ({@link PhoenixMoveArt#TALON_HEIGHT} up, those
     * within {@link #TALON_STAGGER} staggered), the hang with the leg lit, the dive onto the ground in front (or the one aimed at) and the
     * blast (the Conqueror's lightning out of it: UoMoves.explode) with its burning crater.
     */
    static final class Slam implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final long born;
        final int seed = ++seeds;
        Vec3 feet;
        Vec3 target;
        final List<LivingEntity> lifted = new ArrayList<>();
        boolean over;

        Slam(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            this.feet = user.m_20182_();
            ItoMoves.animate(user, "phoenix_talon");
            fx(user, TALON, this.seed, this.feet, Vec3.f_82478_, TALON_CROUCH, 0, PhoenixMoveArt.TALON_CROUCH);
            // 3.7.6 (the owner: the arms become the wings "for every move literally"): the arms are wings from the crouch to the slam
            fx(user, WINGS, this.seed, user.m_20182_(), Vec3.f_82478_, 1, WINGS_SPREAD, PhoenixMoveArt.TALON_CROUCH + PhoenixMoveArt.TALON_RISE
                + PhoenixMoveArt.TALON_HANG + PhoenixMoveArt.TALON_DIVE + 2);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level || !STATES.containsKey(this.user.m_20148_())) {
                this.over = true;
                return true;
            }
            long t = now - this.born;
            int crouch = PhoenixMoveArt.TALON_CROUCH;
            int top = crouch + PhoenixMoveArt.TALON_RISE;
            int hang = top + PhoenixMoveArt.TALON_HANG;
            if (t < crouch) {
                drive(this.user, Vec3.f_82478_);
                return false;
            }
            if (t == crouch) {
                this.feet = this.user.m_20182_();
                fx(this.user, TALON, this.seed, this.feet, Vec3.f_82478_, TALON_LEAP, 0, 10);
                sound(this.user, this.feet, IronSounds.DASH, 1.2F, 0.7F);
                // after 4.8.2 (the owner: "better for combo potential"): those near lifted with the leap and held (was a small hop), the
                // slam's marks
                ShipStrikes.sphere(this.user, this.feet.m_82520_(0.0, 1.0, 0.0), TALON_STAGGER, TALON_LEAP_HURT); // 5.4.0
                for (LivingEntity body : ItoMoves.foes(this.user, this.feet.m_82520_(0.0, 1.0, 0.0), TALON_STAGGER)) {
                    Vec3 lift = new Vec3(0.0, 0.55, 0.0);
                    hit(this.user, body, TALON_LEAP_HURT, lift, KEY_C, TALON_LEAP_STUN);
                    Impact.hit(this.user, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.MEDIUM, lift));
                    this.lifted.add(body);
                }
            }
            if (t < top) {
                // risen on an eased curve: quick off the ground, slowing to the top
                double a = PhoenixMoveArt.TALON_HEIGHT * ease((t - crouch + 1) / (double) PhoenixMoveArt.TALON_RISE);
                double b = PhoenixMoveArt.TALON_HEIGHT * ease((t - crouch) / (double) PhoenixMoveArt.TALON_RISE);
                drive(this.user, new Vec3(0.0, a - b, 0.0));
                return false;
            }
            if (t == top) {
                fx(this.user, TALON, this.seed, this.user.m_20182_(), Vec3.f_82478_, TALON_TOP, 0, PhoenixMoveArt.TALON_HANG);
                sound(this.user, this.user.m_20182_(), UoSounds.FLAME_START, 1.1F, 0.9F);
            }
            if (t < hang) {
                drive(this.user, Vec3.f_82478_);
                return false;
            }
            if (t == hang) {
                // after 4.8.2: the slam goes for the one aimed at, else the nearest it lifted (it is under it), else ahead
                LivingEntity aimed = PikaMoves.aimed(this.user, PhoenixMoveArt.TALON_REACH + 2.0, 0.8);
                if (aimed == null) {
                    double best = Double.MAX_VALUE;
                    for (LivingEntity body : this.lifted) {
                        double d = body.m_20280_(this.user);
                        if (body.m_6084_() && d < best) {
                            best = d;
                            aimed = body;
                        }
                    }
                }
                Vec3 at = this.user.m_20182_();
                Vec3 ahead = aimed != null ? aimed.m_20182_() : this.feet.m_82549_(ItoMoves.flat(this.user).m_82490_(PhoenixMoveArt.TALON_REACH * 0.6));
                Vec3 flatTo = new Vec3(ahead.f_82479_ - at.f_82479_, 0.0, ahead.f_82481_ - at.f_82481_);
                if (flatTo.m_82553_() > PhoenixMoveArt.TALON_REACH) {
                    flatTo = flatTo.m_82541_().m_82490_(PhoenixMoveArt.TALON_REACH);
                }
                Vec3 g = ItoMoves.ground(this.level, at.m_82549_(flatTo), 2.0, PhoenixMoveArt.TALON_HEIGHT + 8.0);
                this.target = g != null ? g : new Vec3(at.f_82479_ + flatTo.f_82479_, this.feet.f_82480_, at.f_82481_ + flatTo.f_82481_);
                sound(this.user, at, UoSounds.WHOOSH, 1.2F, 0.8F);
            }
            Vec3 at = this.user.m_20182_();
            Vec3 to = this.target.m_82546_(at);
            boolean landed = t > hang + 1 && (this.user.m_20096_() || to.m_82553_() < 0.6);
            if (!landed && t < hang + PhoenixMoveArt.TALON_DIVE) {
                double speed = 1.0 + 0.35 * (t - hang);
                drive(this.user, to.m_82553_() <= speed ? to : to.m_82541_().m_82490_(speed));
                return false;
            }
            this.over = true;
            Vec3 ground = this.user.m_20096_() ? this.user.m_20182_() : this.target;
            drive(this.user, Vec3.f_82478_);
            // after 4.8.2: set alight and popped up, held a moment for the next move (was thrown off, free)
            blast(this.user, this.level, ground.m_82520_(0.0, 0.5, 0.0), new Vec3(0.0, 1.0, 0.0), PhoenixMoveArt.TALON_RADIUS, TALON_SLAM_HURT, 3,
                1.1, KEY_C, TALON_STUN);
            Impact.quake(this.level, ground, 16.0, 0.55F, 10);
            fx(this.user, TALON, this.seed, ground, Vec3.f_82478_, TALON_BLAST, 0, PhoenixMoveArt.TALON_CRATER);
            sound(this.user, ground, UoSounds.EXPLODE, 1.6F, 1.1F);
            done(this.user);
            return true;
        }

        static double ease(double t) {
            t = Math.max(0.0, Math.min(1.0, t));
            return 1.0 - (1.0 - t) * (1.0 - t);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C (the phoenix): Hawk Rush

    /**
     * Hawk Rush (the reference's: "the user begins to fly until it makes a contact of a opponent, then the user grabs the opponent with a
     * deadly claw grab and knocks the opponent forward. This move can be held to fly for a longer time"): the wings wrapped forward, the
     * rush along the look while C is held (the shortest {@link PhoenixMoveArt#HAWK_LEAST}, the longest {@link PhoenixMoveArt#HAWK_MOST}),
     * the first one met seized under the claws, whirled round once and thrown on.
     */
    static final class Rush implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final long born;
        final int seed = ++seeds;
        LivingEntity seized;
        long grabbed = -1;
        boolean over;

        Rush(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            fx(user, HAWK, this.seed, ItoMoves.chest(user), Vec3.f_82478_, HAWK_WRAP, 0, PhoenixMoveArt.HAWK_WRAP);
            fx(user, ACT, this.seed, user.m_20182_(), Vec3.f_82478_, ACT_SNATCH, 0, PhoenixMoveArt.HAWK_WRAP + PhoenixMoveArt.HAWK_MOST);
            sound(user, user.m_20182_(), UoSounds.GUST, 1.2F, 1.3F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level || !STATES.containsKey(this.user.m_20148_()) || !phoenix(this.user)) {
                stop();
                return true;
            }
            long t = now - this.born;
            int wrap = PhoenixMoveArt.HAWK_WRAP;
            if (t < wrap) {
                drive(this.user, Vec3.f_82478_);
                return false;
            }
            Vec3 look = this.user.m_20154_();
            if (t == wrap) {
                fx(this.user, HAWK, this.seed, this.user.m_20182_(), look, HAWK_RUSH, 0, PhoenixMoveArt.HAWK_MOST);
                sound(this.user, this.user.m_20182_(), UoSounds.WHOOSH, 1.4F, 0.8F);
            }
            if (this.seized == null) {
                State s = STATES.get(this.user.m_20148_());
                boolean held = s != null && s.hawkHeld;
                if (t - wrap >= PhoenixMoveArt.HAWK_MOST || !held && t - wrap >= PhoenixMoveArt.HAWK_LEAST) {
                    stop();
                    return true;
                }
                drive(this.user, look.m_82490_(HAWK_SPEED));
                Vec3 claws = this.user.m_20182_().m_82549_(look.m_82490_(1.2));
                ShipStrikes.sphere(this.user, claws, HAWK_CATCH, HAWK_GRAB_HURT); // 5.4.0: the talons into a hull
                for (LivingEntity body : ItoMoves.foes(this.user, claws, HAWK_CATCH)) {
                    if (com.hexhaki.piece.boss.BossGuard.immovable(body) || !CrowdControl.allow(body, this.user, HAWK_HOLD)) {
                        // a boss (or a player seized again and again by players: the shared hard-control ladder) is raked by the
                        // talons and the rush ends on it: never seized, whirled or thrown
                        hit(this.user, body, HAWK_GRAB_HURT, Vec3.f_82478_, KEY_C, 0);
                        sound(this.user, claws, IronSounds.SLAM, 1.2F, 1.3F);
                        stop();
                        return true;
                    }
                    this.seized = body;
                    this.grabbed = now;
                    hit(this.user, body, HAWK_GRAB_HURT, Vec3.f_82478_, KEY_C, 0);
                    fx(this.user, HAWK, body.m_19879_(), StyleCombat.middle(body), look, HAWK_GRAB, 0, PhoenixMoveArt.HAWK_WHIRL);
                    fx(this.user, ACT, this.seed, this.user.m_20182_(), Vec3.f_82478_, ACT_SEIZE, 0, PhoenixMoveArt.HAWK_WHIRL);
                    sound(this.user, claws, IronSounds.SLAM, 1.2F, 1.3F);
                    break;
                }
                return false;
            }
            // 3.7.5 (the owner: "the moves should never make the bird spin a 360"): seized, carried a moment under its claws as it climbs,
            // then thrown on the way it looks in a blast of its fire
            long w = now - this.grabbed;
            drive(this.user, look.m_82490_(0.35).m_82520_(0.0, 0.12, 0.0));
            if (w < PhoenixMoveArt.HAWK_WHIRL && this.seized.m_6084_()) {
                pin(this.seized, this.user.m_20182_().m_82549_(look.m_82490_(1.6)).m_82520_(0.0, -1.1, 0.0));
                return false;
            }
            if (this.seized.m_6084_()) {
                // after 4.8.2 (the owner: "better to use"): thrown the way it looks, up, on or down into the ground (was always flat), and
                // where they come down they crash in a burst of its fire (Crash)
                Vec3 at = StyleCombat.middle(this.seized);
                Vec3 throwWay = look.m_82490_(2.6).m_82520_(0.0, look.f_82480_ < -0.3 ? 0.0 : 0.3, 0.0);
                hit(this.user, this.seized, HAWK_THROW_HURT, throwWay, KEY_C, HAWK_STUN);
                Impact.hit(this.user, this.seized, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.HEAVY, throwWay));
                fx(this.user, HAWK, this.seed, at, look, HAWK_THROW, 0, (int) PhoenixBlastTicks.BURST);
                ConquerorAura.exploded(this.user, this.level, at, 2.5);
                sound(this.user, at, UoSounds.BLAST, 1.4F, 1.2F);
                LIVE.add(new Crash(this.user, this.seized, now));
            }
            stop();
            return true;
        }

        void stop() {
            this.over = true;
            fx(this.user, HAWK, this.seed, this.user.m_20182_(), Vec3.f_82478_, HAWK_END, 0, 0);
            fx(this.user, ACT, this.seed, this.user.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            done(this.user);
        }
    }

    /**
     * After 4.8.2: the one Hawk Rush threw, watched until they come down (on the ground or into a wall, within {@link #CRASH_WATCH}
     * ticks): there they crash in a burst of blue and gold fire ({@link #HAWK_CRASH_HURT}, those beside them too), held a moment.
     */
    static final int CRASH_WATCH = 30;
    public static final double CRASH_RADIUS = 3.5;

    static final class Crash implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final LivingEntity body;
        final long born;
        boolean over;

        Crash(ServerPlayer user, LivingEntity body, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.body = body;
            this.born = now;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over || !this.user.m_6084_() || !this.body.m_6084_() || this.body.m_9236_() != this.level || now - this.born > CRASH_WATCH) {
                return true;
            }
            long t = now - this.born;
            if (t < 3 || !this.body.m_20096_() && !this.body.f_19862_) {
                return false;
            }
            this.over = true;
            Vec3 at = this.body.m_20182_().m_82520_(0.0, 0.6, 0.0);
            blast(this.user, this.level, at, new Vec3(0.0, 1.0, 0.0), CRASH_RADIUS, HAWK_CRASH_HURT, 2, 0.8, KEY_C, TALON_STUN);
            fx(this.user, BLUE, ++seeds, at, Vec3.f_82478_, BLUE_BOOM, 0, CRASH_RADIUS, (int) PhoenixBlastTicks.BURST);
            Impact.quake(this.level, at, 12.0, 0.5F, 8);
            sound(this.user, at, IronSounds.SLAM, 1.4F, 1.0F);
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ 3.7.3, V: Phoenix Inferno

    /**
     * Phoenix Inferno, human (the reference's: "The user forms temporary wings and a tail and then does a barrage of kicks dealing
     * multiple ticks of damage before doing a backflip, ending the move"): the wings and tail form in a burst of fire, twelve kicks at
     * whoever is in front (held where they stand), the last kick up launching them, a backflip, the landing burst scattering the wings.
     */
    /** After 4.8.2: how far in front the kicked are held through the barrage (blocks). */
    static final double INFERNO_HOLD = 2.0;

    static final class Kicks implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final long born;
        final int seed = ++seeds;
        final List<LivingEntity> held = new ArrayList<>();
        boolean over;

        Kicks(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            ItoMoves.animate(user, "phoenix_inferno");
            fx(user, WINGS, this.seed, user.m_20182_(), Vec3.f_82478_, 1, WINGS_SPREAD, PhoenixMoveArt.INFERNO_FLIP + 2);
            fx(user, INFERNO, this.seed, ItoMoves.chest(user), Vec3.f_82478_, INFERNO_FORM, 0, 14);
            sound(user, user.m_20182_(), UoSounds.FLAME_START, 1.1F, 1.0F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level || !STATES.containsKey(this.user.m_20148_())) {
                this.over = true;
                return true;
            }
            long t = now - this.born;
            Vec3 flat = ItoMoves.flat(this.user);
            Vec3 feet = this.user.m_20182_();
            Vec3 hip = feet.m_82520_(0.0, 0.75, 0.0);
            int form = PhoenixMoveArt.INFERNO_FORM;
            int last = PhoenixMoveArt.INFERNO_LAST;
            if (t >= form && t < last && (t - form) % PhoenixMoveArt.INFERNO_EVERY == 0) {
                int k = (int) ((t - form) / PhoenixMoveArt.INFERNO_EVERY);
                fx(this.user, INFERNO, this.seed + (int) t, hip, flat, INFERNO_KICK, 0, 6);
                ItoMoves.sounds(this.user, hip, com.hexhaki.piece.pika.PikaSounds.KICK_BLAST, 0.7F, 1.2F + 0.05F * (t % 4), 1, 2);
                // after 4.8.2 (the owner: "burst damage"): each kick harder than the one before (0.5 to 1.1)
                float hurt = INFERNO_KICK_HURT + (INFERNO_KICK_MOST - INFERNO_KICK_HURT) * k / Math.max(1, PhoenixMoveArt.INFERNO_KICKS - 1);
                ShipStrikes.ahead(this.user, PhoenixMoveArt.INFERNO_REACH, 60.0, hurt); // 5.4.0: the kicks on a hull
                for (LivingEntity body : ItoMoves.ahead(this.user, PhoenixMoveArt.INFERNO_REACH, 60.0)) {
                    if (!this.held.contains(body)) {
                        this.held.add(body);
                    }
                    hit(this.user, body, hurt, Vec3.f_82478_, KEY_V, 0);
                }
            }
            // whoever is kicked is held through the barrage, after 4.8.2 drawn to the kick's reach in front (never kicked out of it);
            // the user stepping in after one too far
            if (t < last) {
                Vec3 spot = feet.m_82549_(flat.m_82490_(INFERNO_HOLD));
                double far = 0.0;
                for (LivingEntity body : this.held) {
                    if (body.m_6084_()) {
                        Vec3 to = new Vec3(spot.f_82479_ - body.m_20185_(), 0.0, spot.f_82481_ - body.m_20189_());
                        far = Math.max(far, to.m_82553_());
                        body.m_20256_(to.m_82490_(0.35).m_82520_(0.0, body.m_20096_() ? 0.0 : -0.02, 0.0));
                        body.f_19864_ = true;
                        body.f_19789_ = 0.0F;
                    }
                }
                if (t >= form && far > 1.2) {
                    drive(this.user, flat.m_82490_(Math.min(0.25, far * 0.1)));
                }
            }
            if (t == last) {
                fx(this.user, INFERNO, this.seed, hip, flat, INFERNO_KICK, 1, 6);
                sound(this.user, hip, com.hexhaki.piece.pika.PikaSounds.KICK_BLAST, 1.2F, 0.85F);
                // after 4.8.2: launched high (1.3 up, was 1.2) and held a moment: the window for the sphere or the dash
                ShipStrikes.ahead(this.user, PhoenixMoveArt.INFERNO_REACH + 0.5, 70.0, INFERNO_LAST_HURT); // 5.4.0
                for (LivingEntity body : ItoMoves.ahead(this.user, PhoenixMoveArt.INFERNO_REACH + 0.5, 70.0)) {
                    Vec3 up = flat.m_82490_(0.5).m_82520_(0.0, 1.3, 0.0);
                    hit(this.user, body, INFERNO_LAST_HURT, up, KEY_V, INFERNO_STUN);
                    Impact.hit(this.user, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.HEAVY, up));
                }
                // the backflip's hop up and back
                drive(this.user, flat.m_82490_(-0.25).m_82520_(0.0, 0.5, 0.0));
            }
            if (t > last && t < PhoenixMoveArt.INFERNO_FLIP) {
                this.user.f_19789_ = 0.0F;
            }
            if (t == PhoenixMoveArt.INFERNO_FLIP) {
                fx(this.user, INFERNO, this.seed, feet, flat, INFERNO_LAND, 0, 14);
                sound(this.user, feet, UoSounds.BLAST, 1.0F, 1.3F);
                ConquerorAura.exploded(this.user, this.level, feet.m_82520_(0.0, 1.0, 0.0), 2.5);
            }
            if (t >= PhoenixMoveArt.INFERNO_LAND) {
                this.over = true;
                done(this.user);
                return true;
            }
            return false;
        }
    }

    /**
     * After 4.8.2 (the owner, of the phoenix's old V, a whirlpool, a rise and a dive: "lame very lame, in every way"; asked, they chose
     * "Phoenix Brand dive"): Marco's dive kick. The phoenix climbs {@link PhoenixStrike#DIVE_HEIGHT} on beating wings (less under a roof),
     * flares at the top, and locks onto where its rider looks (the one aimed at, else the first block on the look within
     * {@link PhoenixStrike#DIVE_RANGE}, else the ground under the look's end; looking up or level, the ground ahead): it dives on it as a
     * meteor, faster and faster, talons first at the end, dragging whoever it meets down with it; the impact's blast
     * ({@link #DIVE_HURT}, the dragged a talon's blow more), the ground shaken, and a pillar of blue fire left standing that burns whoever
     * is in it ({@link #DIVE_BURN_HURT} every {@link #DIVE_BURN_EVERY} ticks); it climbs back out of it, wings spread. The Conqueror's
     * lightning out of the blast (POINT ONE).
     */
    static final class Dive implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        long born;
        final int seed = ++seeds;
        final List<LivingEntity> caught = new ArrayList<>();
        Vec3 from;
        Vec3 apex;
        Vec3 target;
        Vec3 ground;
        long struck = -1;
        long hit = -1;
        boolean reaching;
        boolean freed;
        Vec3 last;

        Dive(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            this.from = user.m_20182_();
            fx(user, DIVE, this.seed, this.from, Vec3.f_82478_, DIVE_UP, 0, PhoenixStrike.DIVE_RISE);
            fx(user, ACT, this.seed, this.from, Vec3.f_82478_, ACT_RISE, 0, PhoenixStrike.DIVE_RISE);
            sound(user, this.from, UoSounds.GUST, 1.6F, 0.8F);
            sound(user, this.from, UoSounds.WHOOSH, 1.4F, 0.7F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            boolean gone = !this.user.m_6084_() || this.user.m_9236_() != this.level;
            if (this.hit >= 0) {
                return burn(now, gone);
            }
            if (gone || !STATES.containsKey(this.user.m_20148_()) || !phoenix(this.user)) {
                fx(this.user, DIVE, this.seed, this.user.m_20182_(), Vec3.f_82478_, DIVE_OFF, 0, 0);
                fx(this.user, ACT, this.seed, this.user.m_20182_(), Vec3.f_82478_, 0, 0, 0);
                return true;
            }
            long t = now - this.born;
            int rise = PhoenixStrike.DIVE_RISE;
            int top = rise + PhoenixStrike.DIVE_HANG;
            if (t < rise) {
                // up on an eased curve, quick off and slowing to the top; a roof stops it short
                double a = PhoenixStrike.DIVE_HEIGHT * Slam.ease((t + 1) / (double) rise);
                double b = PhoenixStrike.DIVE_HEIGHT * Slam.ease(t / (double) rise);
                Vec3 at = this.user.m_20182_();
                if (t > 2 && this.last != null && at.f_82480_ - this.last.f_82480_ < 0.05) {
                    this.born -= rise - t; // stopped by a roof: the flare now
                    return false;
                }
                this.last = at;
                drive(this.user, new Vec3(0.0, a - b, 0.0));
                return false;
            }
            if (t == rise) {
                this.apex = this.user.m_20182_();
                fx(this.user, DIVE, this.seed, ItoMoves.chest(this.user), Vec3.f_82478_, DIVE_TOP, 0, 12);
                fx(this.user, ACT, this.seed, this.apex, Vec3.f_82478_, ACT_CRY, 0, PhoenixStrike.DIVE_HANG);
                sound(this.user, this.apex, UoSounds.FLAME_START, 1.6F, 0.85F);
            }
            if (t < top) {
                drive(this.user, Vec3.f_82478_);
                return false;
            }
            Vec3 at = this.user.m_20182_();
            if (this.struck < 0) {
                this.struck = now;
                this.apex = at;
                this.target = aim(at);
                fx(this.user, DIVE, this.seed, at, this.target.m_82546_(at), DIVE_STRIKE, 0, PhoenixStrike.DIVE_MOST);
                fx(this.user, ACT, this.seed, at, Vec3.f_82478_, ACT_DIVE, 0, PhoenixStrike.DIVE_MOST);
                sound(this.user, at, UoSounds.WHOOSH, 2.0F, 0.6F);
                sound(this.user, at, IronSounds.DASH, 1.4F, 0.7F);
            }
            long d = now - this.struck;
            Vec3 to = this.target.m_82546_(at);
            double speed = Math.min(5.0, 2.0 + 0.45 * d);
            Vec3 way = to.m_82556_() < 1.0E-6 ? new Vec3(0.0, -1.0, 0.0) : to.m_82541_();
            // whoever it meets is dragged down with it, held under its talons
            Vec3 chest = ItoMoves.chest(this.user);
            for (LivingEntity body : ItoMoves.foes(this.user, chest, DIVE_CATCH)) {
                if (!this.caught.contains(body)) {
                    this.caught.add(body);
                    hit(this.user, body, 3.0F, Vec3.f_82478_, KEY_V, 0);
                }
            }
            Vec3 under = at.m_82549_(way.m_82490_(Math.min(speed, to.m_82553_()) + 1.6));
            for (LivingEntity body : this.caught) {
                if (body.m_6084_()) {
                    pin(body, under);
                }
            }
            if (!this.reaching && to.m_82553_() < speed * KICK_LEAD) {
                // talons first at the end: the kick's wind-up for the last ticks of the dive, its contact at the impact (ACT_IMPACT)
                this.reaching = true;
                fx(this.user, ACT, this.seed, at, Vec3.f_82478_, ACT_KICK, 0, KICK_LEAD);
            }
            boolean landed = d > 1 && (this.user.m_20096_() || this.user.f_19862_ || to.m_82553_() <= 0.6);
            if (!landed && d < PhoenixStrike.DIVE_MOST) {
                drive(this.user, to.m_82553_() <= speed ? to : way.m_82490_(speed));
                return false;
            }
            impact(now, way);
            return false;
        }

        /** Where the dive goes: the one aimed at, else the look's first block, else the ground under its end; never up or level. */
        Vec3 aim(Vec3 at) {
            LivingEntity aimed = PikaMoves.aimed(this.user, PhoenixStrike.DIVE_RANGE, 0.1);
            if (aimed != null && aimed.m_20186_() < at.f_82480_ - 2.0) {
                return aimed.m_20182_();
            }
            Vec3 eye = this.user.m_146892_();
            Vec3 look = this.user.m_20154_();
            Vec3 end = eye.m_82549_(look.m_82490_(PhoenixStrike.DIVE_RANGE));
            net.minecraft.world.phys.BlockHitResult wall = this.level.m_45547_(new net.minecraft.world.level.ClipContext(eye, end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.user));
            Vec3 point = wall.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK ? wall.m_82450_() : end;
            if (wall.m_6662_() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
                Vec3 g = ItoMoves.ground(this.level, point, 4.0, 48.0);
                point = g != null ? g : point;
            }
            if (point.f_82480_ > at.f_82480_ - 3.0) {
                Vec3 ahead = at.m_82549_(ItoMoves.flat(this.user).m_82490_(16.0));
                Vec3 g = ItoMoves.ground(this.level, ahead, 2.0, 48.0);
                point = g != null ? g : ahead.m_82520_(0.0, -PhoenixStrike.DIVE_HEIGHT, 0.0);
            }
            return point;
        }

        void impact(long now, Vec3 way) {
            this.hit = now;
            Vec3 at = this.user.m_20182_();
            Vec3 g = ItoMoves.ground(this.level, at, 2.0, 6.0);
            this.ground = g != null ? g : at;
            drive(this.user, Vec3.f_82478_);
            Vec3 heart = this.ground.m_82520_(0.0, 0.8, 0.0);
            for (LivingEntity body : this.caught) {
                if (body.m_6084_()) {
                    Vec3 up = new Vec3(0.0, 0.9, 0.0);
                    hit(this.user, body, DIVE_TALON_HURT, up, KEY_V, DIVE_STUN);
                }
            }
            blast(this.user, this.level, heart, new Vec3(0.0, 1.0, 0.0), PhoenixStrike.DIVE_RADIUS, DIVE_HURT, 4, 1.8, KEY_V, DIVE_STUN);
            Impact.quake(this.level, this.ground, 30.0, 0.95F, 14);
            fx(this.user, DIVE, this.seed, this.ground, way, DIVE_BOOM, 0, PhoenixStrike.DIVE_RADIUS, PhoenixStrike.DIVE_PILLAR);
            fx(this.user, ACT, this.seed, at, Vec3.f_82478_, ACT_IMPACT, 0, PhoenixStrike.DIVE_RECOVER);
            sound(this.user, heart, UoSounds.EXPLODE, 2.4F, 0.75F);
        }

        /** After the impact: the climb back out, wings spread (then the user is free), and the pillar burning to its end. */
        boolean burn(long now, boolean gone) {
            long a = now - this.hit;
            if (!this.freed) {
                if (gone || a >= PhoenixStrike.DIVE_RECOVER || !STATES.containsKey(this.user.m_20148_())) {
                    this.freed = true;
                    if (!gone) {
                        done(this.user);
                    }
                } else {
                    drive(this.user, new Vec3(0.0, 0.32, 0.0));
                }
            }
            if (a > 0 && a % DIVE_BURN_EVERY == 0 && !gone) {
                double tall = PhoenixStrike.DIVE_PILLAR_TALL;
                for (LivingEntity body : ItoMoves.foes(this.user, this.ground.m_82520_(0.0, tall * 0.5, 0.0), tall * 0.5 + 2.0)) {
                    double dx = body.m_20185_() - this.ground.f_82479_;
                    double dz = body.m_20189_() - this.ground.f_82481_;
                    double h = body.m_20186_() - this.ground.f_82480_;
                    if (dx * dx + dz * dz <= PhoenixStrike.DIVE_PILLAR_ROUND * PhoenixStrike.DIVE_PILLAR_ROUND * 1.6 && h > -1.0 && h < tall) {
                        hit(this.user, body, DIVE_BURN_HURT, new Vec3(0.0, 0.25, 0.0), KEY_V, 0);
                        body.m_20254_(3);
                    }
                }
            }
            return a >= PhoenixStrike.DIVE_PILLAR && this.freed;
        }
    }

    // ------------------------------------------------------------------------------------------------------ 3.7.3, B: Bluebird

    /**
     * Bluebird held (the reference's: "The user forms temporary wings and creates a ball of yellow and blue flame in front of them. When
     * they let go of their mouse, the projectile will be launched forward ... Holding this skill increases its hitbox. On transform user
     * fires 4 balls instead of one"): the wings and tail, the ball growing in front of the chest while B is held (the phoenix: its wings
     * held spread, the flames gathering, a white orb at its chest), let go (after the shortest hold, or at the longest) and it flies.
     */
    static final class Charge implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final boolean bird;
        final long born;
        final int seed = ++seeds;
        long fired = -1;
        double size;
        boolean over;

        Charge(ServerPlayer user, boolean bird, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.bird = bird;
            this.born = now;
            if (!bird) {
                ItoMoves.animate(user, "phoenix_bluebird");
                fx(user, WINGS, this.seed, user.m_20182_(), Vec3.f_82478_, 1, WINGS_SPREAD, PhoenixMoveArt.BLUE_MOST + 8);
            }
            fx(user, BLUE, this.seed, ItoMoves.chest(user), Vec3.f_82478_, BLUE_CHARGE, bird ? 1 : 0, PhoenixMoveArt.BLUE_MOST);
            sound(user, user.m_20182_(), UoSounds.CHARGE, 1.0F, bird ? 0.9F : 1.2F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            boolean gone = !this.user.m_6084_() || this.user.m_9236_() != this.level || !STATES.containsKey(this.user.m_20148_())
                || this.bird != phoenix(this.user);
            if (gone) {
                this.over = true;
                fx(this.user, BLUE, this.seed, this.user.m_20182_(), Vec3.f_82478_, BLUE_OFF, 0, 0);
                fx(this.user, ACT, this.seed, this.user.m_20182_(), Vec3.f_82478_, 0, 0, 0);
                return true;
            }
            long t = now - this.born;
            if (this.fired < 0) {
                State s = STATES.get(this.user.m_20148_());
                boolean held = s != null && s.blueHeld;
                if (this.bird) {
                    drive(this.user, Vec3.f_82478_);
                }
                if (t < PhoenixMoveArt.BLUE_MOST && (held || t < PhoenixMoveArt.BLUE_LEAST)) {
                    return false;
                }
                this.fired = now;
                this.size = PhoenixMoveArt.blueSize(t);
                if (!this.bird) {
                    ItoMoves.animate(this.user, "phoenix_bluebird_throw");
                    fx(this.user, WINGS, this.seed, this.user.m_20182_(), Vec3.f_82478_, 1, WINGS_SPREAD, 8);
                }
            }
            long f = now - this.fired;
            // 3.7.5 (the owner: "the B move should be 1 projectile"); 3.7.6 a sphere of flames ("a sphere not a bird")
            int balls = 1;
            if (f % PhoenixMoveArt.BLUE_GAP == 0 && f / PhoenixMoveArt.BLUE_GAP < balls) {
                int k = (int) (f / PhoenixMoveArt.BLUE_GAP);
                Vec3 look = this.user.m_20154_();
                double speed = this.bird ? PhoenixMoveArt.BLUE_BIRD_SPEED : PhoenixMoveArt.BLUE_SPEED;
                double heart = this.bird ? 2.2 : this.size;
                Vec3 from = ItoMoves.chest(this.user).m_82549_(look.m_82490_(this.bird ? 3.0 : 1.2)).m_82520_(0.0, this.bird ? 0.8 : 0.0, 0.0);
                Ball ball = new Ball(this.user, from, look.m_82490_(speed), heart, this.bird, ++seeds);
                // after 4.8.2 (the owner: "better to use"): it curves toward the one aimed at as it flew (a generous aim)
                ball.target = PikaMoves.aimed(this.user, PhoenixMoveArt.BLUE_RANGE, 0.12);
                LIVE.add(ball);
                fx(this.user, BLUE, ball.id, from, look.m_82490_(speed), BLUE_FIRE, this.bird ? 1 : 0, heart,
                    (int) (PhoenixMoveArt.BLUE_RANGE / speed) + 2);
                sound(this.user, from, UoSounds.FIREBALL, 1.2F, this.bird ? 0.9F + 0.08F * k : 1.0F);
                if (k == balls - 1) {
                    this.over = true;
                    if (this.bird) {
                        fx(this.user, ACT, this.seed, this.user.m_20182_(), Vec3.f_82478_, 0, 0, 0);
                    }
                    done(this.user);
                    return true;
                }
            }
            return false;
        }
    }

    /** One of Bluebird's balls in flight: on until it meets someone, a block or the end of its range; then its blast. */
    static final class Ball implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final Vec3 step;
        final double size;
        final boolean bird;
        final int id;
        Vec3 at;
        Vec3 way;
        LivingEntity target;
        double gone;
        int age;
        boolean turned;
        boolean over;

        Ball(ServerPlayer user, Vec3 from, Vec3 step, double size, boolean bird, int id) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.at = from;
            this.step = step;
            this.size = size;
            this.bird = bird;
            this.id = id;
            this.way = step;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level) {
                this.over = true;
                return true;
            }
            this.age++;
            // after 4.8.2: turned toward its target a few degrees a tick (its speed kept); the clients told of its new way now and then
            if (this.target != null && this.target.m_6084_() && this.target.m_9236_() == this.level) {
                Vec3 want = StyleCombat.middle(this.target).m_82546_(this.at);
                double speed = this.way.m_82553_();
                if (want.m_82556_() > 1.0E-4 && speed > 1.0E-6) {
                    Vec3 have = this.way.m_82490_(1.0 / speed);
                    Vec3 to = want.m_82541_();
                    double angle = Math.acos(Math.max(-1.0, Math.min(1.0, have.m_82526_(to))));
                    double most = Math.toRadians(BLUE_HOME);
                    if (angle > 1.0E-3) {
                        double f = Math.min(1.0, most / angle);
                        Vec3 dir = have.m_82490_(1.0 - f).m_82549_(to.m_82490_(f)).m_82541_();
                        this.way = dir.m_82490_(speed);
                        this.turned = true;
                    }
                }
            }
            if (this.turned && this.age % BLUE_TELL == 0) {
                this.turned = false;
                double speed = Math.max(1.0E-3, this.way.m_82553_());
                fx(this.user, BLUE, this.id, this.at, this.way, BLUE_FIRE, this.bird ? 1 : 0, this.bird ? 2.2 : this.size,
                    (int) ((PhoenixMoveArt.BLUE_RANGE - this.gone) / speed) + 2);
            }
            Vec3 next = this.at.m_82549_(this.way);
            net.minecraft.world.phys.BlockHitResult block = this.level.m_45547_(new net.minecraft.world.level.ClipContext(this.at, next,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.user));
            boolean wall = block.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK;
            if (wall) {
                next = block.m_82450_();
            }
            // 5.4.0: it bursts on a hull as on a body
            boolean met = !ItoMoves.foes(this.user, next, this.size * 0.5 + 0.6).isEmpty()
                || ShipStrikes.hull(this.user, this.at, next, this.size * 0.5) != null;
            this.at = next;
            this.gone += this.way.m_82553_();
            if (wall || met || this.gone >= PhoenixMoveArt.BLUE_RANGE) {
                this.over = true;
                // the massive blast: wide (the phoenix's the widest), harder the bigger the sphere (3.7.6: a great explosion, no bird)
                boolean bird = this.bird;
                // 4.8.2 (the owner: "The explosion of the final move on the transformed and the untransformed version, the explosion is far
                // too small"): about twice (were 7, and 2.5 + 2 the size)
                // (after 4.8.2 only the human's: the phoenix's B is the Phoenix Cannon)
                double radius = 5.5 + 4.0 * this.size;
                float hurt = BLUE_HURT * (float) (0.8 + 0.4 * this.size);
                // after 4.8.2: through the brand, set alight, those it struck held a moment
                blast(this.user, this.level, this.at, this.way.m_82541_(), radius, hurt, 3, 1.4, KEY_B, BLUE_STUN);
                Impact.quake(this.level, this.at, radius * 3.0, 0.6F, 10);
                fx(this.user, BLUE, this.id, this.at, this.way, BLUE_BOOM, bird ? 1 : 0, radius, (int) PhoenixBlastTicks.BURST);
                sound(this.user, this.at, UoSounds.EXPLODE, 1.4F, 1.15F);
                return true;
            }
            return false;
        }
    }

    /**
     * After 4.8.2 (the owner, of the phoenix's old B, one great sphere: "lame very lame, in every way"; asked, they chose "Phoenix
     * Cannon"): B held as the phoenix: it hangs where it is, beak open, a white-hot orb growing in it (PhoenixStrike.charge: full at
     * {@link PhoenixStrike#CANNON_MOST}); let go (after the shortest) it fires at the crosshair (UoMoves.toward) very fast, the recoil
     * throwing the phoenix back, wings flared: the shot (CannonShot) pierces everyone on its line and bursts at its end.
     */
    static final class Cannon implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final long born;
        final int seed = ++seeds;
        long fired = -1;
        Vec3 way;
        boolean over;

        Cannon(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            fx(user, CANNON, this.seed, user.m_20182_(), Vec3.f_82478_, CANNON_CHARGE, 0, PhoenixStrike.CANNON_MOST);
            fx(user, ACT, this.seed, user.m_20182_(), Vec3.f_82478_, ACT_BEAM, 0, PhoenixStrike.CANNON_MOST);
            sound(user, user.m_20182_(), UoSounds.CHARGE, 1.2F, 0.8F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level || !STATES.containsKey(this.user.m_20148_()) || !phoenix(this.user)) {
                this.over = true;
                fx(this.user, CANNON, this.seed, this.user.m_20182_(), Vec3.f_82478_, CANNON_OFF, 0, 0);
                return true;
            }
            long t = now - this.born;
            if (this.fired < 0) {
                State s = STATES.get(this.user.m_20148_());
                boolean held = s != null && s.blueHeld;
                drive(this.user, Vec3.f_82478_);
                if (t < PhoenixStrike.CANNON_MOST && (held || t < PhoenixStrike.CANNON_LEAST)) {
                    if (t == PhoenixStrike.CANNON_MOST / 2) {
                        sound(this.user, beak(this.user), UoSounds.CHARGE, 1.0F, 1.2F);
                    }
                    return false;
                }
                this.fired = now;
                double charge = PhoenixStrike.charge(t);
                Vec3 from = beak(this.user);
                this.way = UoMoves.toward(this.user, from, PhoenixStrike.CANNON_RANGE);
                Vec3 step = this.way.m_82490_(PhoenixStrike.CANNON_SPEED);
                CannonShot shot = new CannonShot(this.user, from, step, charge, ++seeds);
                LIVE.add(shot);
                fx(this.user, CANNON, shot.id, from, step, CANNON_FIRE, 0, charge, (int) (PhoenixStrike.CANNON_RANGE / PhoenixStrike.CANNON_SPEED) + 2);
                fx(this.user, ACT, this.seed, this.user.m_20182_(), Vec3.f_82478_, ACT_FIRE, 0, 8);
                sound(this.user, from, UoSounds.FIREBALL, 1.6F, 0.7F);
            }
            long f = now - this.fired;
            if (f < CANNON_RECOIL) {
                // the recoil: thrown back along the shot, a little up
                drive(this.user, this.way.m_82490_(-0.9 + 0.25 * f).m_82520_(0.0, 0.08, 0.0));
                return false;
            }
            this.over = true;
            done(this.user);
            return true;
        }
    }

    /** The Phoenix Cannon's shot: on very fast until a block or its range; everyone near its line pierced once; then its blast. */
    static final class CannonShot implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final Vec3 step;
        final double charge;
        final int id;
        final java.util.Set<Integer> pierced = new java.util.HashSet<>();
        Vec3 at;
        double gone;
        boolean over;

        CannonShot(ServerPlayer user, Vec3 from, Vec3 step, double charge, int id) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.at = from;
            this.step = step;
            this.charge = charge;
            this.id = id;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over || !this.user.m_6084_() || this.user.m_9236_() != this.level) {
                return true;
            }
            Vec3 next = this.at.m_82549_(this.step);
            net.minecraft.world.phys.BlockHitResult block = this.level.m_45547_(new net.minecraft.world.level.ClipContext(this.at, next,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.user));
            boolean wall = block.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK;
            if (wall) {
                next = block.m_82450_();
            }
            // everyone near the line from here to there, pierced once each
            Vec3 seg = next.m_82546_(this.at);
            double len = seg.m_82553_();
            Vec3 dir = len < 1.0E-6 ? this.step.m_82541_() : seg.m_82490_(1.0 / len);
            double wide = CANNON_WIDE + 0.6 * this.charge;
            Vec3 mid = this.at.m_82549_(seg.m_82490_(0.5));
            ShipStrikes.line(this.user, this.at, next, wide, CANNON_PIERCE_HURT + CANNON_PIERCE_MORE * (float) this.charge); // 5.4.0: through a hull
            for (LivingEntity body : ItoMoves.foes(this.user, mid, len * 0.5 + wide + 1.0)) {
                if (this.pierced.contains(body.m_19879_())) {
                    continue;
                }
                Vec3 rel = StyleCombat.middle(body).m_82546_(this.at);
                double along = Math.max(0.0, Math.min(len, rel.m_82526_(dir)));
                double off = rel.m_82546_(dir.m_82490_(along)).m_82553_();
                if (off <= wide + body.m_20205_() * 0.5) {
                    this.pierced.add(body.m_19879_());
                    Vec3 push = dir.m_82490_(1.2).m_82520_(0.0, 0.2, 0.0);
                    hit(this.user, body, CANNON_PIERCE_HURT + CANNON_PIERCE_MORE * (float) this.charge, push, KEY_B, 8);
                    body.m_20254_(3);
                    Impact.hit(this.user, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.MEDIUM, push));
                }
            }
            this.at = next;
            this.gone += len;
            if (wall || this.gone >= PhoenixStrike.CANNON_RANGE) {
                this.over = true;
                double radius = PhoenixStrike.cannonRadius(this.charge);
                blast(this.user, this.level, this.at, dir, radius, CANNON_HURT + CANNON_MORE * (float) this.charge, 4, 1.8, KEY_B, BLUE_STUN);
                Impact.quake(this.level, this.at, radius * 3.0, 0.7F, 10);
                fx(this.user, CANNON, this.id, this.at, dir, CANNON_BOOM, 0, radius, (int) PhoenixBlastTicks.BURST);
                sound(this.user, this.at, UoSounds.EXPLODE, 2.0F, 0.95F);
                return true;
            }
            return false;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the rest

    // ------------------------------------------------------------------------------------------------------ M1: the flamethrower

    /** 3.7.7: where the phoenix's beak is (as it hovers: PhoenixForm's model placed as client/phoenix/PhoenixFx places it). */
    static Vec3 beak(ServerPlayer player) {
        return player.m_20182_().m_82520_(0.0, BEAK_UP, 0.0).m_82549_(player.m_20154_().m_82490_(BEAK_AHEAD));
    }

    /**
     * The phoenix's flamethrower (M1 held), as the dragon's breath (server/UoMoves.breathe): the beak opens and a cone of blue fire pours
     * out of it onto what the player aims at (UoMoves.toward: the crosshair's first block or foe), stopped by the first block; every
     * {@link #FLAME_EVERY} ticks whoever is in it is burnt and set alight, the Conqueror's lightning at the one burnt (or where the flame
     * strikes a wall: POINT ONE). It lasts while M1 is held, at most {@link #FLAME_MAX} ticks; its cooldown starts when it stops.
     */
    static final class Flame implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final long born;
        boolean over;

        Flame(ServerPlayer user, long now) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            fx(user, FLAME, 0, user.m_20182_(), Vec3.f_82478_, 1, 0, FLAME_MAX);
            sound(user, beak(user), UoSounds.FLAME_START, 1.8F, 1.15F);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            State s = STATES.get(this.user.m_20148_());
            long t = now - this.born;
            if (!this.user.m_6084_() || this.user.m_9236_() != this.level || s == null || !phoenix(this.user) || t > FLAME_MAX
                || !s.flameHeld && t >= FLAME_LEAST) {
                stop();
                return true;
            }
            if (t % FLAME_EVERY == 0) {
                burn();
            }
            if (t >= 30 && (t - 30) % 45 == 0) {
                sound(this.user, beak(this.user), UoSounds.FLAME_LOOP, 1.6F, 1.15F); // its roar held while it burns
            }
            return false;
        }

        void stop() {
            this.over = true;
            fx(this.user, FLAME, 0, this.user.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            ItoMoves.cool(this.user, PhoenixKit.FLAMETHROWER, FLAME_COOL);
            done(this.user);
        }

        /** One burn of the cone. */
        void burn() {
            Vec3 from = beak(this.user);
            Vec3 look = UoMoves.toward(this.user, from, FLAME_RANGE);
            Vec3 to = from.m_82549_(look.m_82490_(FLAME_RANGE));
            net.minecraft.world.phys.BlockHitResult wall = this.level.m_45547_(new net.minecraft.world.level.ClipContext(from, to,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.user));
            boolean blocked = wall.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK;
            double reach = blocked ? wall.m_82450_().m_82554_(from) : FLAME_RANGE;
            double tan = Math.tan(Math.toRadians(FLAME_CONE));
            net.minecraft.world.phys.AABB box = UoMoves.box(from, from.m_82549_(look.m_82490_(reach))).m_82400_(reach * tan + 1.0);
            ShipStrikes.cone(this.user, from, look, reach, FLAME_CONE, FLAME_HURT); // 5.4.0: the flames on a hull
            boolean struck = false;
            for (LivingEntity body : this.level.m_6443_(LivingEntity.class, box, e -> e != this.user && e.m_6084_() && !e.m_5833_()
                && com.hexhaki.fruit.FruitUtil.foe(this.user, e))) {
                Vec3 rel = StyleCombat.middle(body).m_82546_(from);
                double along = rel.m_82526_(look);
                if (along < 0.0 || along > reach) {
                    continue;
                }
                double off = rel.m_82546_(look.m_82490_(along)).m_82553_();
                if (off <= along * tan + 0.8 + body.m_20205_() * 0.5) {
                    hit(this.user, body, FLAME_HURT, look.m_82490_(0.2), KEY_M1, 0);
                    body.m_20254_(FLAME_FIRE);
                    struck = true;
                }
            }
            if (!struck && blocked) {
                ItoMoves.lightning(this.user, wall.m_82450_()); // the Conqueror's lightning where the flame strikes
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ flight (4.8.2)

    /**
     * 4.8.2 (the owner: "Whenever a player starts like double clicks like space, they should start forming and transforming their arms ...
     * and like fly in a badass way with it"): the human's flight, toggled by jump pressed twice (client/FruitKeyN, ability
     * {@link #FLY_ABILITY}): the arms burn into the phoenix's wings, spread while they fly (sprinting doubles the speed: the game's own
     * flight), ended by jump twice again or by landing. Never in the whole phoenix (it has its own flight) nor while it changes.
     */
    public static final int FLY_ABILITY = 42;
    static final float FLY_SPEED = 0.11F;
    static final java.util.Set<UUID> FLYING = new java.util.HashSet<>();

    static void flight(ServerPlayer player) {
        if (PhoenixServer.phase(player) != PhoenixForm.HUMAN || player.m_20159_()) {
            return;
        }
        if (!FLYING.contains(player.m_20148_())) {
            fly(player, true); // ended by the game's own jump twice or by landing (flightTick)
        }
    }

    static void fly(ServerPlayer player, boolean on) {
        net.minecraft.world.entity.player.Abilities a = player.m_150110_();
        if (on) {
            FLYING.add(player.m_20148_());
            a.f_35936_ = true;
            a.f_35935_ = true;
            a.m_35943_(FLY_SPEED);
            player.m_6885_();
            player.m_20256_(player.m_20184_().m_82520_(0.0, 0.45, 0.0));
            player.f_19864_ = true;
            fx(player, WINGS, ++seeds, player.m_20182_(), Vec3.f_82478_, 1, WINGS_FLIGHT, 40);
            ItoMoves.animate(player, "phoenix_glide");
            sound(player, player.m_20182_(), UoSounds.EXPLODE, 0.5F, 1.6F);
        } else {
            FLYING.remove(player.m_20148_());
            if (!player.m_7500_() && !player.m_5833_()) {
                a.f_35936_ = false;
                a.f_35935_ = false;
            }
            a.m_35943_(0.05F);
            player.m_6885_();
            fx(player, WINGS, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            ItoMoves.animate(player, "phoenix_unform"); // the arms let down
        }
    }

    /** Each tick of a flying human: the wings kept spread (sent again every second), the flight ended once they stop flying or land. */
    static void flightTick(ServerPlayer player) {
        if (FLYING.isEmpty() || !FLYING.contains(player.m_20148_())) {
            return;
        }
        if (!player.m_6084_() || PhoenixServer.phase(player) != PhoenixForm.HUMAN || !player.m_150110_().f_35935_) {
            fly(player, false);
            return;
        }
        if (player.f_19797_ % 20 == 0) {
            fx(player, WINGS, ++seeds, player.m_20182_(), Vec3.f_82478_, 1, WINGS_FLIGHT, 40);
        }
        // after 4.8.2: how they fly is every client's own pick from their movement (client/phoenix/PhoenixFlightClient: hover, cruise,
        // sprint, glide), no longer phoenix_glide played again every two seconds
    }

    static void forget(ServerPlayer player) {
        if (FLYING.contains(player.m_20148_())) {
            fly(player, false);
        }
        State s = STATES.remove(player.m_20148_());
        if (s != null && s.move != null) {
            fx(player, ACT, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            fx(player, WINGS, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            fx(player, HAWK, 0, player.m_20182_(), Vec3.f_82478_, HAWK_END, 0, 0);
            fx(player, BLUE, 0, player.m_20182_(), Vec3.f_82478_, BLUE_OFF, 0, 0);
            fx(player, FLAME, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            fx(player, CANNON, 0, player.m_20182_(), Vec3.f_82478_, CANNON_OFF, 0, 0);
            fx(player, DIVE, 0, player.m_20182_(), Vec3.f_82478_, DIVE_OFF, 0, 0);
        }
    }

    static void clear() {
        STATES.clear();
        LIVE.clear();
        BRANDS.clear();
    }

    /** The world's tick: every move under way. */
    @SubscribeEvent
    public static void phoenixTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        // after 4.8.2: the brands long gone forgotten (a brand is over at its time; this only keeps the map small)
        if (!BRANDS.isEmpty() && now % 100 == 0) {
            BRANDS.values().removeIf(b -> now - b.until > 200 || b.until - now > BRAND_TICKS * 4L);
        }
        if (LIVE.isEmpty()) {
            return;
        }
        List<UoMoves.Live> due = new ArrayList<>();
        for (UoMoves.Live live : LIVE) {
            if (live.level() == level) {
                due.add(live);
            }
        }
        for (UoMoves.Live live : due) {
            boolean over;
            try {
                over = live.tick(now);
            } catch (RuntimeException failure) {
                over = true;
            }
            if (over) {
                LIVE.remove(live);
            }
        }
    }
}
