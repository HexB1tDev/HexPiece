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

import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.gear.BoltClock;
import com.hexhaki.piece.gear.BoltShape;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.Hit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gear 5's lightning, on the server (gear/BoltClock holds its beats and paths, client/gear/BoltFx shows it).
 * <ul>
 *   <li>Called in a thunderstorm by Rubber World's key with the look turned straight up ({@link #call}): a bolt of the game's own strikes
 *       the open ground just ahead, with everything the game's own does, and stays where it fell, turned to rubber, for {@link
 *       BoltClock#HANG} ticks.</li>
 *   <li>It is its caller's alone. Anyone else in it, or taking hold of it, is struck as by the game's lightning; the caller never is.</li>
 *   <li>Taken hold of ({@link #take}), it carries its caller up to its middle and round and round, faster and faster; let go of ({@link
 *       #let}, or by itself at {@link BoltClock#MOST}), it slings them where they look, and the blast there is as strong as the ring was
 *       fast: every foe in it struck and thrown off its feet, the ships in it struck, the ground torn open (it closes again:
 *       server/Craters), the Conqueror's lightning thrown outward from it.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class StormBolt {
    /** Its rest (ticks), shortened by the fruit's Tempo; none is counted unless a bolt fell. */
    static final int REST = 1200;
    /** How near the bolt's middle a body is in it, and how often the same body is struck. */
    static final double IN_IT = 0.95;
    static final int AGAIN = 20;
    /** After it the fall is forgiven this long. */
    static final int SAFE_AFTER = 120;

    static final class Bolt {
        final ServerLevel level;
        final int seed;
        final Vec3 foot;
        final long born;
        final BoltShape shape;
        final Map<Integer, Long> struck = new HashMap<>();
        /** Taken hold of (game time), or -1. */
        long taken = -1;
        BoltClock.Run run;
        boolean mayfly;

        Bolt(ServerLevel level, int seed, Vec3 foot, long born) {
            this.level = level;
            this.seed = seed;
            this.foot = foot;
            this.born = born;
            this.shape = new BoltShape(seed);
        }
    }

    private static final Map<UUID, Bolt> BOLTS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> SAFE = WorldMemory.of(new HashMap<>());
    private static final ResourceLocation BOLT = ResourceLocation.m_214293_("minecraft", "lightning_bolt");
    private static final ResourceLocation THUNDER = ResourceLocation.m_214293_("minecraft", "entity.lightning_bolt.thunder");
    private static final ResourceLocation CRACK = ResourceLocation.m_214293_("minecraft", "entity.lightning_bolt.impact");

    private StormBolt() {
    }

    /** Whether {@code player} holds a bolt now (nothing else of Gear 5 starts meanwhile). */
    public static boolean active(ServerPlayer player) {
        Bolt bolt = BOLTS.get(player.m_20148_());
        return bolt != null && bolt.taken >= 0;
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    // ------------------------------------------------------------------------------------------------------ called

    /** The key, the look turned to the sky (server/GomuMoves has checked Gear 5 and that nothing else of it runs). */
    static void call(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long now = now(player);
        if (BOLTS.containsKey(player.m_20148_()) || !GearData.unlocked(player, GearAbility.RUBBER_WORLD) || player.m_20159_()
            || player.m_146909_() > BoltClock.SKYWARD + 6.0F) {
            return;
        }
        if (!level.m_46470_()) {
            player.m_5661_(Component.m_237113_("\u00a77Only a thunderstorm answers."), true);
            return;
        }
        if (now < GearData.longValue(player, "cd_stormBolt") && !HakiServerController.noCooldowns(player)) {
            player.m_5661_(Component.m_237113_("\u00a77The sky is still charging: "
                + (GearData.longValue(player, "cd_stormBolt") - now + 19) / 20 + "s"), true);
            return;
        }
        Vec3 foot = place(level, player);
        if (foot == null) {
            player.m_5661_(Component.m_237113_("\u00a77No open sky here."), true);
            return;
        }
        if (!HakiServerController.noCooldowns(player)) {
            GearServerController.setCooldown(player, "stormBolt", REST);
        }
        int seed = player.m_217043_().m_188503_(1 << 24);
        Bolt bolt = new Bolt(level, seed, foot, now);
        BOLTS.put(player.m_20148_(), bolt);
        if (bolt(level) instanceof LightningBolt real) {
            real.m_6034_(foot.f_82479_, foot.f_82480_, foot.f_82481_);
            real.m_20879_(player);
            level.m_7967_(real);
        }
        send(player, BoltClock.FELL, bolt, foot, Vec3.f_82478_, 0.0F);
        sound(player, foot, com.hexhaki.piece.PieceSounds.event(GearSounds.WIND), 2.0F, 0.6F);
    }

    /** Open ground just ahead of {@code player}, near its own height, the sky over it (else nearer, else to a side), or null. */
    static Vec3 place(ServerLevel level, ServerPlayer player) {
        double yaw = Math.toRadians(player.m_146908_());
        for (double far : new double[] {BoltClock.AHEAD, BoltClock.AHEAD - 2.0, BoltClock.AHEAD + 2.0}) {
            for (int side = 0; side < 7; side++) {
                double a = yaw + (side + 1) / 2 * (side % 2 == 0 ? -1 : 1) * Math.toRadians(35.0);
                double x = Math.floor(player.m_20185_() - Math.sin(a) * far) + 0.5;
                double z = Math.floor(player.m_20189_() + Math.cos(a) * far) + 0.5;
                int top = level.m_6924_(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
                if (Math.abs(top - player.m_20186_()) <= 7.0) {
                    return new Vec3(x, top, z);
                }
            }
        }
        return null;
    }

    private static Entity bolt(ServerLevel level) {
        EntityType<?> type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(BOLT);
        return type == null ? null : type.m_20615_(level);
    }

    /** The caller is never struck by lightning while a bolt of theirs stands (nor by the bolt itself as it falls). */
    @SubscribeEvent
    public static void struck(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && BOLTS.containsKey(player.m_20148_())) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ taken hold of

    /** A right click on a bolt: the clicker's own is taken hold of, anyone else's strikes them. */
    static void take(ServerPlayer player) {
        Bolt own = BOLTS.get(player.m_20148_());
        long now = now(player);
        if (own != null && own.taken < 0 && own.level == player.m_9236_() && near(player, own) < BoltClock.REACH + 2.0) {
            begin(player, own, now);
            return;
        }
        for (Map.Entry<UUID, Bolt> e : BOLTS.entrySet()) {
            Bolt bolt = e.getValue();
            if (bolt != own && bolt.taken < 0 && bolt.level == player.m_9236_() && near(player, bolt) < BoltClock.REACH + 2.0) {
                strike(bolt, player, now);
                return;
            }
        }
    }

    static double near(ServerPlayer player, Bolt bolt) {
        double dx = player.m_20185_() - bolt.foot.f_82479_;
        double dz = player.m_20189_() - bolt.foot.f_82481_;
        double dy = player.m_20186_() - bolt.foot.f_82480_;
        return dy < -8.0 || dy > BoltClock.HIGH ? Double.MAX_VALUE : Math.sqrt(dx * dx + dz * dz);
    }

    private static void begin(ServerPlayer player, Bolt bolt, long now) {
        if (!GearData.flag(player, "gear5") || player.m_20159_() || !GomuMoves.free(player) || GearServerController.locked(player)) {
            return;
        }
        Vec3 from = player.m_20182_();
        bolt.taken = now;
        bolt.run = new BoltClock.Run(bolt.seed, bolt.foot.f_82479_, bolt.foot.f_82480_, bolt.foot.f_82481_, from.f_82479_, from.f_82480_, from.f_82481_);
        GearData.longValue(player, "lockUntil", now + BoltClock.MOST + 80);
        fly(player, bolt, true);
        player.f_19789_ = 0.0F;
        send(player, BoltClock.TAKEN, bolt, bolt.foot, from.m_82546_(bolt.foot), 0.0F);
        HakiServerController.animate(player, "nika_bolt_leap", 4);
        PowerTalk.great(player, "bolt", 3);
        GearServerController.broadcast(player);
    }

    /** The left click: let go of toward where the user looks, once it turns. */
    static void let(ServerPlayer player) {
        Bolt bolt = BOLTS.get(player.m_20148_());
        if (bolt == null || bolt.taken < 0 || bolt.run.released()) {
            return;
        }
        long t = now(player) - bolt.taken;
        if (t >= BoltClock.READY) {
            sling(player, bolt, t);
        }
    }

    private static void sling(ServerPlayer player, Bolt bolt, long t) {
        Vec3 to = aimed(player, bolt, t);
        bolt.run.let(t, to.f_82479_, to.f_82480_, to.f_82481_);
        GearData.longValue(player, "lockUntil", now(player) + bolt.run.over() - t + 5);
        send(player, BoltClock.LET, bolt, to, Vec3.f_82478_, (float) t);
        HakiServerController.animate(player, "nika_bolt_dash", 4);
        Vec3 at = axis(bolt, t);
        sound(player, at, com.hexhaki.piece.PieceSounds.event(GearSounds.CRACK), 5.0F, 0.7F);
        sound(player, at, com.hexhaki.piece.PieceSounds.event(IronSounds.DASH), 6.0F, 0.6F);
        sound(player, at, vanilla(CRACK), 5.0F, 1.2F);
        ConquerorAura.mixed(player, at, 6.0, 4, -8.0, false, 1.6);
    }

    static Vec3 axis(Bolt bolt, double t) {
        double[] c = new double[3];
        bolt.run.axis(t, c);
        return new Vec3(c[0], c[1], c[2]);
    }

    /**
     * Where the user's look meets the world from the ring's middle (the camera stands behind it on the same line): a foe near the line,
     * else the first block, else the end of the flight.
     */
    static Vec3 aimed(ServerPlayer player, Bolt bolt, double t) {
        double[] c = new double[3];
        Vec3 look = player.m_20154_();
        bolt.run.sight(t, look.f_82479_, look.f_82480_, look.f_82481_, c);
        Vec3 from = new Vec3(c[0], c[1], c[2]).m_82549_(look.m_82490_(BoltClock.BEHIND));
        Vec3 end = from.m_82549_(look.m_82490_(BoltClock.FAR));
        BlockHitResult wall = bolt.level.m_45547_(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_().m_82554_(from) : BoltClock.FAR;
        Vec3 best = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : end;
        double score = Double.MAX_VALUE;
        for (LivingEntity body : ItoMoves.foes(player, from.m_82549_(look.m_82490_(reach * 0.5)), reach * 0.5 + 4.0)) {
            Vec3 rel = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0).m_82546_(from);
            double along = rel.m_82526_(look);
            double of = BoltClock.aimed(along, rel.m_82546_(look.m_82490_(along)).m_82553_(), body.m_20205_(), reach);
            if (of < score) {
                score = of;
                best = from.m_82549_(rel);
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------------ the tick

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Long safe = SAFE.get(player.m_20148_());
        if (safe != null) {
            if (now(player) < safe) {
                player.f_19789_ = 0.0F;
            } else {
                SAFE.remove(player.m_20148_());
            }
        }
        Bolt bolt = BOLTS.get(player.m_20148_());
        if (bolt == null) {
            return;
        }
        if (!player.m_6084_() || player.m_9236_() != bolt.level || !GearData.hasFruit(player) || !GearData.flag(player, "gear5")) {
            forget(player);
            return;
        }
        try {
            if (bolt.taken < 0) {
                stand(player, bolt);
            } else {
                hold(player, bolt);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the lightning in Gear 5's hands stopped", failure);
            forget(player);
        }
    }

    /** The bolt waiting: whoever else is in it is struck. */
    private static void stand(ServerPlayer player, Bolt bolt) {
        long age = now(player) - bolt.born;
        if (age > BoltClock.HANG) {
            BOLTS.remove(player.m_20148_());
            send(player, BoltClock.GONE, bolt, bolt.foot, Vec3.f_82478_, 0.0F);
            return;
        }
        if (age < 4 || age % 2 != 0) {
            return;
        }
        Vec3 f = bolt.foot;
        double wide = 6.0; // the trunk steps aside at most five blocks in its first sixteen
        double[] at = new double[2];
        for (Entity body : bolt.level.m_45976_(LivingEntity.class, new AABB(f.f_82479_ - wide, f.f_82480_ - 1.0, f.f_82481_ - wide,
            f.f_82479_ + wide, f.f_82480_ + 15.0, f.f_82481_ + wide))) {
            if (body == player || !body.m_6084_() || body.m_5833_() || Kin.of(player, body)) {
                continue;
            }
            for (double up = 0.0; up <= body.m_20206_(); up += 0.6) {
                bolt.shape.place(0, Math.max(0.0, body.m_20186_() + up - f.f_82480_), at);
                double dx = body.m_20185_() - f.f_82479_ - at[0];
                double dz = body.m_20189_() - f.f_82481_ - at[1];
                double reach = IN_IT + body.m_20205_() * 0.5;
                if (dx * dx + dz * dz < reach * reach) {
                    strike(bolt, (LivingEntity) body, now(player));
                    break;
                }
            }
        }
    }

    /** {@code body} struck as by the game's own lightning (its damage, its fire, whatever else it does to that body). */
    private static void strike(Bolt bolt, LivingEntity body, long now) {
        Long last = bolt.struck.get(body.m_19879_());
        if (last != null && now - last < AGAIN) {
            return;
        }
        bolt.struck.put(body.m_19879_(), now);
        if (bolt(bolt.level) instanceof LightningBolt real) {
            real.m_6034_(body.m_20185_(), body.m_20186_(), body.m_20189_());
            body.m_8038_(bolt.level, real);
        }
        SoundEvent crack = vanilla(CRACK);
        if (crack != null) {
            bolt.level.m_6263_(null, body.m_20185_(), body.m_20186_(), body.m_20189_(), crack, SoundSource.WEATHER, 1.0F, 1.3F);
        }
    }

    /** The bolt held: its beats, by the ticks since it was taken hold of. */
    private static void hold(ServerPlayer player, Bolt bolt) {
        long t = now(player) - bolt.taken;
        BoltClock.Run r = bolt.run;
        player.f_19789_ = 0.0F;
        if (!r.released()) {
            Vec3 hands = axis(bolt, t);
            if (t == BoltClock.CROUCH) {
                Vec3 from = new Vec3(r.fromX, r.fromY, r.fromZ);
                sound(player, from, com.hexhaki.piece.PieceSounds.event(IronSounds.DASH), 1.6F, 1.1F);
                sound(player, from, com.hexhaki.piece.PieceSounds.event(GearSounds.WIND), 1.4F, 1.0F);
            } else if (t == BoltClock.GRAB) {
                HakiServerController.animate(player, "nika_bolt_hold", 4);
                sound(player, hands, vanilla(CRACK), 4.0F, 1.0F);
                sound(player, hands, com.hexhaki.piece.PieceSounds.event(GearSounds.WIND), 4.0F, 0.5F);
                ConquerorAura.mixed(player, hands, 5.0, 3, -6.0, false, 1.2);
            } else if (t == BoltClock.PULLED) {
                sound(player, hands, com.hexhaki.piece.PieceSounds.event(GearSounds.CRACK), 4.0F, 0.8F);
                sound(player, hands, com.hexhaki.piece.PieceSounds.event(IronSounds.SWING), 5.0F, 0.6F);
            } else if (t == BoltClock.SPIN + 10) {
                // the clouds light up round the first quick turns
                sound(player, hands, vanilla(THUNDER), 6.0F, 1.0F);
                Impact.quake(bolt.level, hands, 40.0, 0.35F, 12);
            }
            if (t == BoltClock.READY) {
                player.m_5661_(Component.m_237113_("\u00a7b\u00a7lLEFT CLICK \u00a7r\u00a77strikes where the view points"), true);
            }
            if (t > BoltClock.SPIN && t % Math.max(3, Math.round(16 - 12 * BoltClock.power(t))) == 0) {
                double power = BoltClock.power(t);
                sound(player, hands, com.hexhaki.piece.PieceSounds.event(IronSounds.SWING), (float) (2.0 + 2.5 * power), (float) (0.6 + 0.8 * power));
            }
            if (t > BoltClock.SPIN && t % 24 == 0) {
                double power = BoltClock.power(t);
                ConquerorAura.mixed(player, hands, 5.0 + 5.0 * power, 2 + (int) (3 * power), -8.0, false, 1.0 + power);
                if (power > 0.4) {
                    sound(player, hands, vanilla(THUNDER), 4.0F, 1.2F);
                }
            }
            if (t >= BoltClock.MOST) {
                sling(player, bolt, t);
            }
            return;
        }
        if (t == r.hit()) {
            blast(player, bolt);
            HakiServerController.animate(player, "nika_bolt_land", 4);
        }
        if (t >= r.hit() + BoltClock.STAY) {
            BOLTS.remove(player.m_20148_());
            fly(player, bolt, false);
            SAFE.put(player.m_20148_(), now(player) + SAFE_AFTER);
            GearData.longValue(player, "lockUntil", 0L);
            GearServerController.broadcast(player);
        }
    }

    /** What the blast of a ring at {@code power} does, {@code fall} from 1 at its middle to 0 at its edge. */
    static double damage(double power, double fall) {
        return (28.0 + 42.0 * power) * (0.4 + 0.6 * fall);
    }

    private static void blast(ServerPlayer player, Bolt bolt) {
        BoltClock.Run r = bolt.run;
        ServerLevel level = bolt.level;
        double power = BoltClock.power(r.release);
        double reach = BoltClock.reach(power);
        Vec3 at = new Vec3(r.toX, r.toY, r.toZ);
        sound(player, at, vanilla(THUNDER), 10.0F, 0.8F);
        sound(player, at, vanilla(CRACK), 8.0F, 0.6F);
        sound(player, at, com.hexhaki.piece.PieceSounds.event(IronSounds.BOOM), 8.0F, 0.6F);
        sound(player, at, com.hexhaki.piece.PieceSounds.event(IronSounds.RUMBLE), 6.0F, 0.5F);
        Impact.quake(level, at, 70.0 + 60.0 * power, (float) (0.5 + 0.5 * power), 24);
        ShipStrikes.sphere(player, at, reach, (float) (com.hexhaki.piece.fleet.ShipBlows.ULTIMATE_BLOW * (0.4 + 0.6 * power)));
        float gear = BajrangGun.gear(player);
        Vec3 way = new Vec3(r.wayX, 0.0, r.wayZ);
        for (LivingEntity body : ItoMoves.foes(player, at, reach)) {
            Vec3 away = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0).m_82546_(at);
            double d = away.m_82553_();
            double fall = Math.max(0.0, 1.0 - d / reach);
            // outward from the blast, and on along the way it came
            Vec3 out = (d < 0.05 ? way : away.m_82490_(1.0 / d)).m_82490_(1.2 + 1.8 * fall).m_82549_(way.m_82490_(0.7 * fall))
                .m_82520_(0.0, 0.6 + 0.6 * fall, 0.0);
            if (LucciMoves.hit(player, body, (float) damage(power, fall) * gear, out, Hit.Weight.HEAVY)) {
                HakiFalls.knockDown(level, body, (int) (30 + 50 * fall), false);
            }
        }
        Craters.open(level, player, at, 3.5 + 4.0 * power);
        IronFist.debris(player, at, reach * 0.8, 1.2, 16);
        // the Conqueror's lightning thrown outward from the blast (visual only)
        ConquerorAura.exploded(player, level, at.m_82520_(0.0, 1.5, 0.0), Math.min(12.0, reach * 0.7));
        ConquerorAura.mixed(player, at.m_82520_(0.0, 2.0, 0.0), reach * 1.2, 6 + (int) (6 * power), -2.0, false, 1.6 + power);
    }

    // ------------------------------------------------------------------------------------------------------ its end

    /** Cut short, or the bolt left standing taken away (death, a log out, another world, Gear 5 over): gone from every screen. */
    public static void forget(ServerPlayer player) {
        Bolt bolt = BOLTS.remove(player.m_20148_());
        if (bolt == null) {
            return;
        }
        send(player, BoltClock.GONE, bolt, bolt.foot, Vec3.f_82478_, 0.0F);
        if (bolt.taken >= 0) {
            fly(player, bolt, false);
            GearData.longValue(player, "lockUntil", 0L);
            if (player.m_6084_()) {
                SAFE.put(player.m_20148_(), now(player) + SAFE_AFTER);
                HakiServerController.animate(player, GearData.flag(player, "gear5") ? "gear5_stance" : "__clear__", 4);
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
            SAFE.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** Lets the user hang in the air while the bolt carries them (so no server kicks a floating fighter), or gives it back. */
    private static void fly(ServerPlayer player, Bolt bolt, boolean on) {
        Abilities abilities = player.m_150110_();
        if (on) {
            bolt.mayfly = abilities.f_35936_;
            abilities.f_35936_ = true;
            abilities.f_35935_ = false;
        } else {
            abilities.f_35936_ = player.m_7500_() || player.m_5833_() || bolt.mayfly;
            if (!abilities.f_35936_) {
                abilities.f_35935_ = false;
            }
        }
        player.m_6885_();
    }

    /** One of its beats to everyone near: {@code a} what goes with it (TAKEN: where the user stood off its foot; LET: ({@code at}) the
     * place struck, {@code size} the ticks since it was taken). */
    private static void send(ServerPlayer player, int kind, Bolt bolt, Vec3 at, Vec3 a, float size) {
        PieceNetwork.around(player, new S2CUoFx(kind, bolt.seed, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, 0.0F, 0.0F, 0.0F, size, 0));
    }

    private static SoundEvent vanilla(ResourceLocation name) {
        return net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(name);
    }

    private static void sound(ServerPlayer player, Vec3 at, SoundEvent event, float volume, float pitch) {
        BajrangGun.sound(player, at, event, volume, pitch);
    }
}
