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
import com.hexhaki.devilfruit.data.AbilityMode;
import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.OwnerSounds;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.registry.ModSounds;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Nika fruit without Gear 5, on the server (client/gear/NikaKeys sends the keys, client/gomu/GomuFx draws what is told here):
 * <ul>
 *   <li><b>Jet Pistol</b> (Z, held and let go): the arm pressed into the shoulder; let go, the fist flies where the user looks, 10 blocks
 *       to 50 by how long it was held, through every body on its way to the first block. The user stands still and throws nothing else
 *       until the arm is back. With Haki on the fist is coated and whoever it strikes is knocked off their feet.</li>
 *   <li><b>Rocket</b> (X): both hands out to the body looked at, within 25 blocks; it is held where it stands while the arms pull the
 *       user in at full speed, and struck away as they meet. With Haki on the hands are coated, it is knocked off its feet and thrown
 *       further.</li>
 *   <li><b>Gatling</b> (C, held): a storm of fists where the user looks, 10 blocks at most; harder with Haki on.</li>
 *   <li><b>Swing</b> (B, held): a hand to a block, the arm a rope: the user's own client swings its body on it (gomu/GomuSwing), the
 *       server keeps what it must (no kick for floating, no fall counted until the ground).</li>
 *   <li>Always: rubber. Bullets bounce back at whoever fired them ({@link #rubber}).</li>
 * </ul>
 * One move at a time; a transformation, being knocked down or held, leaving the fruit's mode or the powers going off ends it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class GomuMoves {
    /** Gear 5's keys that come through here (gomu/GomuClock's four are the base form's). */
    public static final int DAWN = 10;
    public static final int BAJRANG = 11;
    /** A Gum-Gum Giant's left click (server/GiantRules). */
    public static final int GIANT = 12;
    /** The storm's lightning (server/StormBolt): called, clicked on, let go of. */
    public static final int STORM_CALL = 13;
    public static final int STORM_TAKE = 14;
    public static final int STORM_LET = 15;

    static final int NONE = -1;
    static final int WOUND = 0;
    static final int PUNCH = 1;
    static final int GRAB = 2;
    static final int FLIGHT = 3;
    static final int STORM = 4;
    static final int SWING = 5;

    /** A wound-up punch goes by itself after this long. */
    static final int HOLD_MOST = 200;
    /** Rests (ticks), by the move's number. */
    static final int[] REST = {30, 140, 120, 6};
    static final float JET_DAMAGE = 7.0F;
    static final float JET_CHARGED = 9.0F;
    static final float ROCKET_DAMAGE = 12.0F;
    static final float GATLING_DAMAGE = 1.5F;
    static final int GATLING_EVERY = 2;
    static final double GATLING_WIDE = 1.5;

    static final class State {
        int doing = NONE;
        long since;
        boolean left;
        boolean haki;
        double charge;
        double reach;
        Vec3 from;
        Vec3 way;
        /** Where the fist was the tick before, along its way. */
        double fist;
        boolean wall;
        boolean landed;
        final Set<Integer> struck = new HashSet<>();
        LivingEntity target;
        Vec3 held;
        long heldUntil;
        boolean holding;
        long flyAt;
        double told;
        final long[] next = new long[4];
        Vec3 grip;
        boolean mayfly;
        boolean lent;
        /** Let go of in the air: nothing is counted of the fall until the ground. */
        boolean falling;
        int grounded;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());

    private GomuMoves() {
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Whether one of the base form's moves runs for {@code player} (nothing else of the fruit starts meanwhile). */
    public static boolean busy(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && s.doing != NONE;
    }

    /** Armament or Ryou on: the fists come coated. */
    static boolean haki(ServerPlayer player) {
        return HakiData.flag(player, "armamentOn") || HakiData.flag(player, "acocOn");
    }

    /** What Haki makes of a blow (as the original's dawnPower: Armament's mastery, more with the Ryou). */
    static float power(ServerPlayer player) {
        if (!haki(player)) {
            return 1.0F;
        }
        float f = HakiData.mastery(player, HakiType.ARMAMENT) / 1000.0F;
        return (HakiData.flag(player, "acocOn") ? 1.75F : 1.4F) + 0.45F * f;
    }

    /** Whether any move of the Nika fruit has {@code player}'s body now, in either form (the Conqueror's Haki waits for it). */
    static boolean moving(ServerPlayer player) {
        return GearData.hasFruit(player) && (busy(player) || NikaWhip.busy(player) || BajrangGun.active(player) || StarGun.busy(player)
            || StormBolt.active(player) || NikaAwakening.turning(player));
    }

    /** Whether the Conqueror's Haki gathers in {@code player}: no move of the fruit begins until it is let out. */
    static boolean gathering(ServerPlayer player) {
        return HakiData.flag(player, "conquerorCharging");
    }

    /** Whether the fruit's eater may use its base form now. */
    static boolean ready(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && GearData.hasFruit(player) && GearData.mode(player) == AbilityMode.DEVIL_FRUIT
            && !Powers.off(player) && !GearData.flag(player, "gear5") && GearData.integer(player, "transformTick") == 0
            && !Knockdowns.down(player) && !Pins.pinned(player, now(player));
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    public static void key(ServerPlayer player, int move, boolean down, double x, double y, double z) {
        try {
            if (move == GIANT) {
                if (down) {
                    GiantRules.punch(player);
                }
                return;
            }
            if (move == STORM_TAKE || move == STORM_LET) {
                if (down && player.m_6084_() && !player.m_5833_()) {
                    if (move == STORM_TAKE) {
                        StormBolt.take(player);
                    } else {
                        StormBolt.let(player);
                    }
                }
                return;
            }
            if (move == DAWN || move == BAJRANG || move == STORM_CALL) {
                if (down) {
                    awake(player, move);
                }
                return;
            }
            State s = STATES.get(player.m_20148_());
            if (!down) {
                if (s != null) {
                    letGo(player, s, move);
                }
                return;
            }
            if (move < 0 || move >= REST.length || !ready(player) || gathering(player) || GearServerController.locked(player) || player.m_20159_()) {
                return;
            }
            if (s == null) {
                s = new State();
                STATES.put(player.m_20148_(), s);
            }
            long now = now(player);
            if (s.doing != NONE || now < s.next[move] && !HakiServerController.noCooldowns(player) || !CombatActions.fruitMay(player, now)) {
                return;
            }
            GearAbility ability = switch (move) {
                case GomuClock.JET -> GearAbility.PISTOL;
                case GomuClock.ROCKET -> GearAbility.ROCKET;
                case GomuClock.FLURRY -> GearAbility.GATLING;
                default -> GearAbility.PISTOL;
            };
            if (!learnt(player, ability)) {
                return;
            }
            switch (move) {
                case GomuClock.JET -> wind(player, s, now);
                case GomuClock.ROCKET -> grab(player, s, now);
                case GomuClock.FLURRY -> storm(player, s, now);
                default -> swing(player, s, now, new Vec3(x, y, z));
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a Nika fruit move could not start", failure);
            end(player, true);
        }
    }

    /** Whether {@code player} is in Gear 5 with its powers on and nothing of it running. */
    static boolean free(ServerPlayer player) {
        return !Powers.off(player) && !gathering(player) && player.m_6084_() && !player.m_5833_() && GearData.hasFruit(player)
            && GearData.mode(player) == AbilityMode.DEVIL_FRUIT && GearData.flag(player, "gear5") && !NikaWhip.busy(player)
            && !BajrangGun.active(player) && !StarGun.busy(player) && !StormBolt.active(player) && !GiantRules.giant(player)
            && !Knockdowns.down(player);
    }

    /** Gear 5's Dawn Whip, Bajrang Gun and lightning, each on its own key. */
    static void awake(ServerPlayer player, int move) {
        if (GearServerController.locked(player) || !free(player)) {
            return;
        }
        if (move == STORM_CALL) {
            StormBolt.call(player);
            return;
        }
        if (move == DAWN) {
            if (learnt(player, GearAbility.WHIP)) {
                NikaWhip.start(player, true);
            }
        } else if (learnt(player, GearAbility.GIANT) && rested(player, "cd_bajrang", "The Bajrang Gun")) {
            BajrangGun.begin(player);
        }
        GearServerController.broadcast(player);
        GearServerController.sync(player);
    }

    /** Whether the fruit's mastery has reached {@code ability}; its key says so when it has not. */
    static boolean learnt(ServerPlayer player, GearAbility ability) {
        if (GearData.unlocked(player, ability)) {
            return true;
        }
        player.m_5661_(Component.m_237113_("\u00a77Devil Fruit mastery " + ability.mastery + " required."), true);
        return false;
    }

    /** Whether the move that rests until {@code key} (GearData) may be thrown again; its key says how long is left when it may not. */
    static boolean rested(ServerPlayer player, String key, String name) {
        long left = GearData.longValue(player, key) - now(player);
        if (left <= 0 || HakiServerController.noCooldowns(player)) {
            return true;
        }
        long s = (left + 19) / 20;
        player.m_5661_(Component.m_237113_("\u00a77" + name + " rests: " + s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60), true);
        return false;
    }

    /** One's own screen told how long {@code move} still rests ({@code key}: until when, GearData): as it begins, and on coming back. */
    static void resting(ServerPlayer player, int move, String key) {
        long left = GearData.longValue(player, key) - now(player);
        if (left > 0 && !HakiServerController.noCooldowns(player)) {
            PieceNetwork.sendTo(player, message(player, GomuClock.COOL, move, Vec3.f_82478_, Vec3.f_82478_, 0, 0, 0, 0, (int) Math.min(Integer.MAX_VALUE, left)));
        }
    }

    static void letGo(ServerPlayer player, State s, int move) {
        long now = now(player);
        if (move == GomuClock.JET && s.doing == WOUND) {
            punch(player, s, now);
        } else if (move == GomuClock.FLURRY && s.doing == STORM) {
            stormEnd(player, s, now);
        } else if (move == GomuClock.ROPE && s.doing == SWING) {
            swingEnd(player, s, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ sent and heard

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 way, double bx, double by, double bz, double size, int ticks) {
        PieceNetwork.around(player, message(player, kind, id, at, way, bx, by, bz, size, ticks));
    }

    static S2CUoFx message(ServerPlayer player, int kind, int id, Vec3 at, Vec3 way, double bx, double by, double bz, double size, int ticks) {
        return new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_, (float) way.f_82480_,
            (float) way.f_82481_, (float) bx, (float) by, (float) bz, (float) size, ticks);
    }

    static void sound(ServerPlayer player, Vec3 at, SoundEvent event, float volume, float pitch) {
        player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume,
            pitch * (0.96F + 0.08F * player.m_217043_().m_188501_()));
    }

    /** {@code move} rests: {@link #REST} ticks from now, shortened by the fruit's Tempo; its user's screen is told. */
    static void cool(ServerPlayer player, State s, int move, long now) {
        if (!GearData.flag(player, "gear5")) {
            PowerTalk.used(player, "nika", 30); // in Gear 5 whoever is near speaks of that (server/PowerTalk.drums)
        }
        if (HakiServerController.noCooldowns(player)) {
            return;
        }
        int ticks = Math.max(1, Math.round(REST[move] * (1.0F - 0.32F * GearData.rank01(player,
            com.hexhaki.devilfruit.data.GearUpgrade.TEMPO))));
        s.next[move] = now + ticks;
        PieceNetwork.sendTo(player, message(player, GomuClock.COOL, move, Vec3.f_82478_, Vec3.f_82478_, 0, 0, 0, 0, ticks));
    }

    /** The user's shoulder, near enough: every client starts the arm at the shoulder it draws. */
    static Vec3 shoulder(ServerPlayer player, boolean left) {
        Vec3 face = StyleCombat.facing(player);
        double side = left ? 0.3 : -0.3;
        // to the user's left: the facing turned a quarter
        return player.m_20182_().m_82520_(face.f_82481_ * side, 1.3, -face.f_82479_ * side);
    }

    /** The arm that is free: the off hand's when the main one holds something and the other nothing. */
    static boolean freeLeft(ServerPlayer player) {
        boolean mainLeft = player.m_5737_() == net.minecraft.world.entity.HumanoidArm.LEFT;
        boolean off = !player.m_21205_().m_41619_() && player.m_21206_().m_41619_();
        return mainLeft != off;
    }

    /** One blow of a rubber fist: {@code thrown} what it gives the body; knocked off its feet with {@code down}. */
    static boolean blow(ServerPlayer player, LivingEntity body, float damage, Vec3 thrown, Hit.Weight weight, boolean down) {
        body.f_19802_ = 0;
        if (!body.m_6469_(StyleCombat.of(player), damage)) {
            return false;
        }
        Impact.hit(player, body, StyleCombat.spec(weight, thrown));
        if (down && body.m_6084_()) {
            Knockdowns.knocked(body, thrown, com.hexhaki.piece.style.BlowFeel.hold(weight));
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ Jet Pistol

    static void wind(ServerPlayer player, State s, long now) {
        s.doing = WOUND;
        s.since = now;
        s.left = freeLeft(player);
        s.haki = haki(player);
        HakiServerController.animate(player, s.left ? "gomu_jet_wind_left" : "gomu_jet_wind", 3);
        fx(player, GomuClock.CHARGE, s.left ? 1 : 0, player.m_20182_(), Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, 0, 0);
        PieceSounds.playAt(player, player.m_20185_(), player.m_20186_() + 1.2, player.m_20189_(), OwnerSounds.STRETCH, 0.9F, 1.1F);
    }

    static void punch(ServerPlayer player, State s, long now) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        s.charge = GomuClock.charge(now - s.since);
        s.haki = haki(player);
        double range = GomuClock.range(s.charge);
        Vec3 eye = player.m_146892_();
        Vec3 end = eye.m_82549_(player.m_20154_().m_82490_(range));
        BlockHitResult block = level.m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        s.wall = block.m_6662_() == HitResult.Type.BLOCK;
        Vec3 to = s.wall ? block.m_82450_() : end;
        Vec3 hull = ShipStrikes.hull(player, eye, to, GomuClock.size(s.charge));
        if (hull != null) {
            to = hull;
            s.wall = true;
        }
        s.from = shoulder(player, s.left);
        Vec3 line = to.m_82546_(s.from);
        double far = Math.max(1.2, line.m_82553_());
        s.way = line.m_82490_(1.0 / Math.max(1.0E-6, line.m_82553_()));
        // the middle of the fist stops where its knuckles touch
        s.reach = Math.max(1.0, far - (s.wall ? GomuClock.size(s.charge) * 0.8 : 0.0));
        s.doing = PUNCH;
        s.since = now;
        s.fist = 0.0;
        s.landed = false;
        s.struck.clear();
        HakiServerController.animate(player, s.left ? "gomu_jet_punch_left" : "gomu_jet_punch", 1);
        fx(player, GomuClock.FIRE, s.left ? 1 : 0, s.from, s.way, s.charge, s.haki ? 1 : 0, s.wall ? 1 : 0, s.reach, 0);
        Vec3 mid = player.m_20182_().m_82520_(0, 1.2, 0);
        sound(player, mid, ModSounds.GEAR5_PISTOL.get(), 1.2F, 1.15F - 0.3F * (float) s.charge);
        sound(player, mid, ModSounds.GEAR5_BAJRANG_SLAM.get(), 0.35F + 0.5F * (float) s.charge, 1.5F);
        ConquerorAura.mixed(player, s.from.m_82549_(s.way), 0.9, 3, -1.2);
        GearServerController.award(player, 4);
    }

    static void punchTick(ServerPlayer player, State s, long now) {
        double t = now - s.since;
        player.f_19789_ = 0.0F;
        double out = GomuClock.out(s.reach);
        if (!s.landed) {
            double fist = GomuClock.fist(Math.min(t, out), s.reach);
            double r = GomuClock.size(s.charge);
            Vec3 a = s.from.m_82549_(s.way.m_82490_(Math.max(0.0, s.fist - 0.4)));
            Vec3 b = s.from.m_82549_(s.way.m_82490_(fist + r * 0.8));
            for (LivingEntity body : PikaMoves.crossed(player, a, b, r * 0.9 + 0.2)) {
                if (s.struck.add(body.m_19879_())) {
                    jet(player, s, body);
                }
            }
            s.fist = fist;
            if (t >= out) {
                s.landed = true;
                if (s.wall) {
                    crash(player, s, r);
                }
            }
        }
        if (t >= GomuClock.jet(s.reach)) {
            s.doing = NONE;
            cool(player, s, GomuClock.JET, now);
            HakiServerController.animate(player, "__clear__", 3);
        }
    }

    /** The fist on a body. */
    static void jet(ServerPlayer player, State s, LivingEntity body) {
        float damage = GearServerController.punchDamage(player, JET_DAMAGE + JET_CHARGED * (float) s.charge) * power(player);
        double push = (s.haki ? 1.5 : 0.95) + 1.3 * s.charge;
        Vec3 thrown = s.way.m_82490_(push).m_82520_(0, 0.28 + 0.12 * s.charge, 0);
        Vec3 at = StyleCombat.middle(body);
        if (!blow(player, body, damage, thrown, s.haki || s.charge > 0.6 ? Hit.Weight.HEAVY : Hit.Weight.MEDIUM, s.haki)) {
            return;
        }
        fx(player, GomuClock.HIT, body.m_19879_(), at.m_82546_(s.way.m_82490_(body.m_20205_() * 0.4)), s.way, 0, s.haki ? 1 : 0, GomuClock.HIT_JET,
            GomuClock.size(s.charge), 0);
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, 1.0F, 1.15F - 0.3F * (float) s.charge);
        sound(player, at, ModSounds.GEAR5_IMPACT.get(), 1.1F, 0.9F);
        ConquerorAura.mixed(player, at, 1.6 + s.charge, 4, 1.0);
        Impact.quake((ServerLevel) player.m_9236_(), at, 10.0 + 8.0 * s.charge, 0.25F + 0.4F * (float) s.charge, 7);
        GearServerController.award(player, 5);
    }

    /** The fist on a block: the wall broken in (it repairs itself), the harder the longer the punch was held. */
    static void crash(ServerPlayer player, State s, double r) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 at = s.from.m_82549_(s.way.m_82490_(s.reach + r * 0.8));
        double crater = 0.6 + 1.5 * s.charge + (s.haki ? 0.6 : 0.0);
        fx(player, GomuClock.HIT, 0, at, s.way, 0, s.haki ? 1 : 0, GomuClock.HIT_WALL, r, 0);
        Craters.open(level, player, at, crater);
        ShipStrikes.sphere(player, at, r + 0.6, GearServerController.punchDamage(player, JET_DAMAGE + JET_CHARGED * (float) s.charge) * power(player));
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, 1.0F, 1.0F - 0.3F * (float) s.charge);
        sound(player, at, ModSounds.GEAR5_BAJRANG_IMPACT.get(), 0.35F + 0.6F * (float) s.charge, 1.35F - 0.3F * (float) s.charge);
        Impact.quake(level, at, 12.0 + 12.0 * s.charge, 0.3F + 0.5F * (float) s.charge, 9);
        ConquerorAura.exploded(player, level, at, 1.4 + 1.6 * s.charge);
    }

    // ------------------------------------------------------------------------------------------------------ Rocket

    static void grab(ServerPlayer player, State s, long now) {
        LivingEntity target = PikaMoves.aimed(player, GomuClock.ROCKET_RANGE, 0.07);
        if (target == null || !PikaMoves.seen(player, player.m_146892_(), StyleCombat.middle(target))) {
            player.m_5661_(Component.m_237113_("\u00a77Rocket needs a target within " + (int) GomuClock.ROCKET_RANGE + " blocks."), true);
            return;
        }
        s.doing = GRAB;
        s.since = now;
        s.target = target;
        s.haki = haki(player);
        s.holding = false;
        s.held = null;
        double reach = StyleCombat.middle(target).m_82554_(player.m_20182_().m_82520_(0, 1.3, 0));
        int until = (int) Math.ceil(GomuClock.grab(reach)) + GomuClock.ROCKET_TAUT;
        s.flyAt = now + until;
        s.reach = reach;
        HakiServerController.animate(player, "gomu_rocket", 2);
        fx(player, GomuClock.GRAB, target.m_19879_(), player.m_20182_(), Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, reach, until);
        sound(player, player.m_20182_().m_82520_(0, 1.2, 0), ModSounds.GEAR5_ROCKET.get(), 1.1F, 1.0F);
    }

    static void rocketTick(ServerPlayer player, State s, long now) {
        LivingEntity target = s.target;
        player.f_19789_ = 0.0F;
        if (target == null || !target.m_6084_() || target.m_9236_() != player.m_9236_()) {
            end(player, false);
            cool(player, s, GomuClock.ROCKET, now);
            return;
        }
        if (!s.holding && now - s.since >= GomuClock.grab(s.reach)) {
            hold(player, s, now);
        }
        if (s.held != null && now >= s.heldUntil) {
            unhold(s);
        }
        if (s.held != null) {
            // held where it was caught
            target.m_20256_(Vec3.f_82478_);
            target.f_19864_ = true;
            target.f_19789_ = 0.0F;
            if (target.m_20182_().m_82557_(s.held) > 0.15 * 0.15) {
                target.m_6021_(s.held.f_82479_, s.held.f_82480_, s.held.f_82481_);
            }
        }
        double apart = StyleCombat.middle(target).m_82554_(player.m_20182_().m_82520_(0, 1.0, 0)) - target.m_20205_() * 0.5;
        if (s.doing == GRAB && now >= s.flyAt) {
            s.doing = FLIGHT;
            s.since = now;
            fx(player, GomuClock.FLY, target.m_19879_(), player.m_20182_(), Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, apart, GomuClock.ROCKET_MOST);
            Vec3 mid = player.m_20182_().m_82520_(0, 1.0, 0);
            sound(player, mid, ModSounds.GEAR5_CARTOON_ZIP.get(), 1.2F, 0.9F);
            sound(player, mid, ModSounds.GEAR5_BAJRANG_SLAM.get(), 0.6F, 1.6F);
        } else if (s.doing == FLIGHT) {
            if (apart <= GomuClock.ROCKET_MEET + 0.4 || now - s.since >= 3 && apart <= GomuClock.ROCKET_MEET + 1.0) {
                meet(player, s, now);
            } else if (now - s.since >= GomuClock.ROCKET_MOST) {
                if (apart < 5.0) {
                    meet(player, s, now);
                } else {
                    end(player, false); // something stands in the way
                    cool(player, s, GomuClock.ROCKET, now);
                }
            }
        }
    }

    /** The hands close on the body: it is held where it stands until the user meets it (a boss only pulls the user in). */
    static void hold(ServerPlayer player, State s, long now) {
        s.holding = true;
        LivingEntity target = s.target;
        Vec3 at = StyleCombat.middle(target);
        sound(player, at, ModSounds.GEAR5_CARTOON_BOING.get(), 1.0F, 1.2F);
        int most = GomuClock.ROCKET_TAUT + (int) Math.ceil(s.reach / GomuClock.ROCKET_SPEED) + 8;
        int stunned = BossGuard.immovable(target) ? 0 : CrowdControl.hard(target, player, most);
        if (stunned > 0) {
            s.held = target.m_20182_();
            s.heldUntil = now + stunned;
            Pins.pin(target, now + stunned);
            Clashes.stagger(target, now, stunned);
        }
    }

    static void unhold(State s) {
        if (s.held != null) {
            Pins.unpin(s.target);
            s.held = null;
        }
    }

    static void meet(ServerPlayer player, State s, long now) {
        LivingEntity target = s.target;
        unhold(s);
        Vec3 at = StyleCombat.middle(target);
        Vec3 way = at.m_82546_(player.m_20182_().m_82520_(0, 1.0, 0));
        way = way.m_82553_() < 1.0E-3 ? player.m_20154_() : way.m_82541_();
        Vec3 flat = new Vec3(way.f_82479_, 0, way.f_82481_);
        flat = flat.m_82553_() < 0.15 ? StyleCombat.facing(player) : flat.m_82541_();
        double speed = s.haki ? 3.6 : 2.3;
        Vec3 thrown = flat.m_82490_(speed).m_82520_(0, (s.haki ? 0.75 : 0.6) + Math.max(0.0, way.f_82480_) * 0.6, 0);
        blow(player, target, GearServerController.punchDamage(player, ROCKET_DAMAGE) * power(player), thrown, Hit.Weight.HEAVY, s.haki);
        s.doing = NONE;
        cool(player, s, GomuClock.ROCKET, now);
        s.falling = true;
        s.grounded = 0;
        fx(player, GomuClock.LAND, target.m_19879_(), at.m_82546_(way.m_82490_(target.m_20205_() * 0.4)), way, 0, s.haki ? 1 : 0, 0, s.haki ? 1.15 : 0.85, 0);
        HakiServerController.animate(player, "gomu_rocket_hit", 1);
        ServerLevel level = (ServerLevel) player.m_9236_();
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, 1.2F, 0.85F);
        sound(player, at, ModSounds.GEAR5_BAJRANG_IMPACT.get(), 0.8F, 1.2F);
        Impact.quake(level, at, 22.0, s.haki ? 0.85F : 0.65F, 11);
        ShipStrikes.sphere(player, at, 1.5, ROCKET_DAMAGE);
        ConquerorAura.exploded(player, level, at, 2.6);
        GearServerController.award(player, 8);
    }

    // ------------------------------------------------------------------------------------------------------ Gatling

    static double stormReach(ServerPlayer player) {
        return Math.max(1.4, PikaMoves.point(player, GomuClock.GATLING_RANGE).m_82554_(player.m_146892_()));
    }

    static void storm(ServerPlayer player, State s, long now) {
        s.doing = STORM;
        s.since = now;
        s.haki = haki(player);
        s.told = stormReach(player);
        HakiServerController.animate(player, "gomu_gatling", 2);
        fx(player, GomuClock.GATLING, (int) (now & 0x7FFF), player.m_20182_(), Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, s.told, GomuClock.GATLING_MOST);
    }

    static void stormTick(ServerPlayer player, State s, long now) {
        long t = now - s.since;
        if (t >= GomuClock.GATLING_MOST) {
            stormEnd(player, s, now);
            return;
        }
        double reach = stormReach(player);
        if (Math.abs(reach - s.told) > 0.4) {
            s.told = reach;
            fx(player, GomuClock.GATLING, -1, player.m_20182_(), Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, reach, 0);
        }
        if (t < 2 || t % GATLING_EVERY != 0) {
            return;
        }
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 end = eye.m_82549_(look.m_82490_(reach));
        if (t % 4 == 0) {
            sound(player, eye, ModSounds.GEAR5_GATLING.get(), 0.75F, 1.1F);
        }
        boolean hit = false;
        float damage = GearServerController.punchDamage(player, GATLING_DAMAGE) * power(player);
        for (LivingEntity body : PikaMoves.crossed(player, eye, end, GATLING_WIDE)) {
            body.f_19802_ = 0;
            if (!body.m_6469_(StyleCombat.of(player), damage)) {
                continue;
            }
            hit = true;
            if (!BossGuard.immovable(body)) {
                // pinned by the storm: pushed a little, kept from closing in
                Vec3 v = body.m_20184_();
                body.m_20256_(new Vec3(look.f_82479_ * 0.16, Math.min(0.12, v.f_82480_ * 0.5 + 0.04), look.f_82481_ * 0.16));
                body.f_19864_ = true;
            }
            Vec3 at = StyleCombat.middle(body);
            double a = player.m_217043_().m_188500_() * Math.PI * 2.0;
            double off = body.m_20205_() * 0.5;
            Vec3 spot = at.m_82520_(Math.cos(a) * off, (player.m_217043_().m_188500_() - 0.4) * body.m_20206_() * 0.6, Math.sin(a) * off)
                .m_82546_(look.m_82490_(off));
            fx(player, GomuClock.HIT, body.m_19879_(), spot, look, 0, s.haki ? 1 : 0, GomuClock.HIT_GATLING, 0.3, 0);
            if (t % 12 == 0) {
                ConquerorAura.mixed(player, at, 1.3, 3, 1.0);
            }
        }
        if (hit) {
            sound(player, end, ModSounds.GEAR5_IMPACT.get(), 0.6F, 1.25F);
            if (t % 10 == 0) {
                GearServerController.award(player, 1);
            }
        } else if (reach < GomuClock.GATLING_RANGE - 0.5) {
            // the fists on a wall
            fx(player, GomuClock.HIT, 0, end.m_82520_((player.m_217043_().m_188500_() - 0.5) * 0.9, (player.m_217043_().m_188500_() - 0.5) * 0.9,
                (player.m_217043_().m_188500_() - 0.5) * 0.9), look, 0, s.haki ? 1 : 0, GomuClock.HIT_GATLING, 0.24, 0);
            if (t % 4 == 0) {
                sound(player, end, ModSounds.GEAR5_IMPACT.get(), 0.35F, 1.4F);
            }
        }
        ShipStrikes.ahead(player, reach, 12.0, damage);
    }

    /** Let go (or held its longest): the last fists send whoever is still in front flying back. */
    static void stormEnd(ServerPlayer player, State s, long now) {
        s.doing = NONE;
        cool(player, s, GomuClock.FLURRY, now);
        fx(player, GomuClock.END, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        HakiServerController.animate(player, "__clear__", 4);
        if (now - s.since < 10) {
            return;
        }
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 thrown = look.m_82490_(s.haki ? 1.5 : 1.1).m_82520_(0, 0.3, 0);
        for (LivingEntity body : PikaMoves.crossed(player, eye, eye.m_82549_(look.m_82490_(s.told)), GATLING_WIDE)) {
            Vec3 at = StyleCombat.middle(body);
            if (blow(player, body, GearServerController.punchDamage(player, GATLING_DAMAGE * 3.0F) * power(player), thrown, Hit.Weight.MEDIUM, false)) {
                fx(player, GomuClock.HIT, body.m_19879_(), at.m_82546_(look.m_82490_(body.m_20205_() * 0.5)), look, 0, s.haki ? 1 : 0, GomuClock.HIT_JET, 0.5, 0);
                PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, 0.9F, 1.1F);
                ConquerorAura.mixed(player, at, 1.8, 4, 1.0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Swing

    static void swing(ServerPlayer player, State s, long now, Vec3 grip) {
        Vec3 eye = player.m_146892_();
        if (!Double.isFinite(grip.f_82479_) || !Double.isFinite(grip.f_82480_) || !Double.isFinite(grip.f_82481_)
            || grip.m_82554_(eye) > GomuClock.SWING_RANGE + 8.0 || !solid(player, grip)) {
            PieceNetwork.sendTo(player, message(player, GomuClock.END, 1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0));
            return;
        }
        s.doing = SWING;
        s.since = now;
        s.left = freeLeft(player);
        s.haki = haki(player);
        s.grip = grip;
        s.falling = false;
        // the arm carries the user: no kick for floating, and never the game's own flight
        Abilities abilities = player.m_150110_();
        s.mayfly = abilities.f_35936_;
        s.lent = true;
        abilities.f_35936_ = true;
        player.m_6885_();
        HakiServerController.animate(player, s.left ? "gomu_swing_left" : "gomu_swing", 3);
        fx(player, GomuClock.SWING, s.left ? 1 : 0, grip, Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, grip.m_82554_(eye), 0);
        sound(player, eye, ModSounds.GEAR5_PISTOL.get(), 0.9F, 1.35F);
        ConquerorAura.mixed(player, grip, 0.9, 3, 0.0);
    }

    /** Whether a hand can hold on at {@code grip}: something solid within a fist of it. */
    static boolean solid(ServerPlayer player, Vec3 grip) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 eye = player.m_146892_();
        Vec3 in = grip.m_82546_(eye);
        in = in.m_82553_() < 1.0E-6 ? new Vec3(0, 1, 0) : in.m_82541_();
        for (int k = 0; k < 2; k++) {
            Vec3 p = grip.m_82549_(in.m_82490_(0.1 + 0.4 * k));
            BlockPos pos = BlockPos.m_274561_(p.f_82479_, p.f_82480_, p.f_82481_);
            if (level.m_46805_(pos) && !level.m_8055_(pos).m_60812_(level, pos).m_83281_()) {
                return true;
            }
        }
        return ShipStrikes.hull(player, grip.m_82546_(in.m_82490_(0.5)), grip.m_82549_(in.m_82490_(0.7)), 0.2) != null;
    }

    static void swingTick(ServerPlayer player, State s, long now) {
        player.f_19789_ = 0.0F;
        Abilities abilities = player.m_150110_();
        if (abilities.f_35935_ && !player.m_7500_()) {
            abilities.f_35935_ = false;
            player.m_6885_();
        }
        if (player.m_146892_().m_82554_(s.grip) > GomuClock.SWING_RANGE + 24.0 || (now - s.since) % 10 == 9 && !solid(player, s.grip)) {
            swingEnd(player, s, now);
        }
    }

    static void swingEnd(ServerPlayer player, State s, long now) {
        s.doing = NONE;
        s.falling = true;
        s.grounded = 0;
        cool(player, s, GomuClock.ROPE, now);
        giveBack(player, s);
        fx(player, GomuClock.END, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        HakiServerController.animate(player, "gomu_swing_off", 2);
        sound(player, player.m_20182_().m_82520_(0, 1.0, 0), ModSounds.GEAR5_CARTOON_BOING.get(), 0.6F, 1.3F);
    }

    /** The player's own flight as it was before the Swing. */
    static void giveBack(ServerPlayer player, State s) {
        if (!s.lent) {
            return;
        }
        s.lent = false;
        Abilities abilities = player.m_150110_();
        boolean creative = player.m_7500_() || player.m_5833_();
        abilities.f_35936_ = creative || s.mayfly;
        if (!abilities.f_35936_) {
            abilities.f_35935_ = false;
        }
        player.m_6885_();
    }

    // ------------------------------------------------------------------------------------------------------ rubber

    /** Whether bullets bounce off {@code player}: the fruit's passive, in every form, while the powers are not off. */
    public static boolean rubber(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && GearData.hasFruit(player) && !Powers.off(player);
    }

    /** A bullet bounced off {@code player} at {@code at}, back along {@code way}: seen and heard by everyone near. */
    static void bounced(ServerPlayer player, Vec3 at, Vec3 way) {
        fx(player, GomuClock.REFLECT, 0, at, way, 0, 0, 0, 0, 0);
        sound(player, at, ModSounds.GEAR5_CARTOON_BOING.get(), 0.9F, 1.1F);
        ConquerorAura.mixed(player, at, 0.8, 2, 0.5);
    }

    /** Any other mod's bullet that reaches the rubber body: turned round at its shooter, as fast as it came, once. */
    @SubscribeEvent
    public static void impact(ProjectileImpactEvent event) {
        try {
            if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit) || !(hit.m_82443_() instanceof ServerPlayer player)
                || !rubber(player)) {
                return;
            }
            Projectile ball = event.getProjectile();
            net.minecraft.world.entity.Entity shooter = ball.m_19749_();
            if (shooter == player || !JikiMoves.bullet(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(ball.m_6095_())))) {
                return;
            }
            event.setCanceled(true);
            Vec3 at = hit.m_82450_();
            Vec3 back = shooter == null ? ball.m_20184_().m_82490_(-1.0)
                : shooter.m_20182_().m_82520_(0, shooter.m_20206_() * 0.6, 0).m_82546_(at);
            Vec3 way = back.m_82553_() < 1.0E-6 ? player.m_20154_() : back.m_82541_();
            ball.m_5602_(player);
            ball.m_20256_(way.m_82490_(Math.max(0.7, ball.m_20184_().m_82553_())));
            ball.f_19864_ = true;
            bounced(player, at, way);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a bullet could not be bounced off the Nika fruit's eater", failure);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STATES.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        try {
            long now = now(player);
            if (s.falling) {
                player.f_19789_ = 0.0F;
                s.grounded = player.m_20096_() ? s.grounded + 1 : 0;
                if (s.grounded >= 2 || player.m_20069_() || player.m_150110_().f_35935_) {
                    s.falling = false;
                }
            }
            if (s.doing == NONE) {
                return;
            }
            if (!ready(player) || player.m_20159_()) {
                end(player, true);
                return;
            }
            switch (s.doing) {
                case WOUND -> {
                    if (now - s.since >= HOLD_MOST) {
                        punch(player, s, now);
                    }
                }
                case PUNCH -> punchTick(player, s, now);
                case GRAB, FLIGHT -> rocketTick(player, s, now);
                case STORM -> stormTick(player, s, now);
                default -> swingTick(player, s, now);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a Nika fruit move failed", failure);
            end(player, true);
        }
    }

    /** Whatever runs ends: {@code cut} off at once, or the arms coming back by themselves. */
    public static void end(ServerPlayer player, boolean cut) {
        State s = STATES.get(player.m_20148_());
        if (s == null || s.doing == NONE) {
            return;
        }
        boolean swung = s.doing == SWING;
        s.doing = NONE;
        unhold(s);
        giveBack(player, s);
        s.falling = swung || !player.m_20096_();
        s.grounded = 0;
        fx(player, GomuClock.END, cut ? 1 : 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        if (GearData.integer(player, "transformTick") == 0) {
            HakiServerController.animate(player, "__clear__", 3);
        }
    }

    /** No fall counted off a Swing or a Rocket until the ground. */
    @SubscribeEvent
    public static void fell(LivingFallEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s != null && (s.falling || s.doing == SWING || s.doing == FLIGHT)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            State s = STATES.remove(player.m_20148_());
            if (s != null) {
                unhold(s);
                giveBack(player, s);
            }
        }
    }

    @SubscribeEvent
    public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player, true);
        }
    }

    @SubscribeEvent
    public static void died(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player, true);
        }
    }
}
