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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.bajrang.BajrangClock;
import com.hexhaki.piece.bajrang.BajrangPath;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Bajrang Gun (Gear 5's Giant held with Haki on), HexPiece's own: patch/PiecePatch has the original's {@code
 * GearServerController.beginBajrang} come here once the original has checked Gear 5, the Haki and the cooldown, and the original's own
 * phases never start (its fist layer, its clips and its slam stay idle).
 * <p>The move is a cutscene with a key run, the same on every screen (bajrang/BajrangClock, bajrang/BajrangPath): the user coils and
 * leaps into the sky, the right fist balloons overhead and the keys come up on the user's screen (client/bajrang/BajrangFx). Every key hit
 * is told here ({@link #keys}): the fist swells and its Armament coat spreads for all to see, the Conqueror's lightning crackling round it
 * (with the Conqueror's Haki and Ryou on). The run's end throws it: the fist swung over the front and down, the user diving on top of it,
 * and where it lands the blast: a crater torn out (grown back later), every foe in reach struck by the Nika fruit's own punch scaled by the
 * keys hit and thrown out from it, the ships in reach struck as by an ultimate, the ground shaken, and the Conqueror's lightning thrown
 * outward from the blast (POINT ONE; visual only). A broken run throws a smaller, weaker fist and plays no cinematic on the user's screen.
 * The server throws the fist by itself if the keys never end.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BajrangGun {
    /** One user's Bajrang Gun on the server (ticks are the level's game time). */
    static final class Run {
        final long begun;
        final int seed;
        final BajrangPath path;
        int hits;
        long release = -1;
        long slam = -1;
        long landed = -1;
        long over = -1;
        boolean mayfly;
        final Set<Integer> struck = new HashSet<>();

        Run(long begun, int seed, BajrangPath path) {
            this.begun = begun;
            this.seed = seed;
            this.path = path;
        }
    }

    static final Map<UUID, Run> RUNS = WorldMemory.of(new HashMap<>());
    private static int seeds;
    /** After the move the fall is forgiven this long (ticks), whatever the drop. */
    static final int SAFE_AFTER = 80;
    private static final Map<UUID, Long> SAFE = WorldMemory.of(new HashMap<>());

    private BajrangGun() {
    }

    /** Whether {@code player} is in the Bajrang Gun (every other Nika move waits: NikaRules.allowed, NikaJump). */
    public static boolean active(ServerPlayer player) {
        return RUNS.containsKey(player.m_20148_());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** PiecePatch: in place of the original's {@code GearServerController.beginBajrang} (Gear 5, Haki on and no cooldown checked). */
    public static void begin(ServerPlayer player) {
        if (active(player) || !player.m_6084_() || player.m_20159_() || player.m_5833_()) {
            return;
        }
        try {
            GearServerController.mechanicsCancel(player);
            GearServerController.endGigante(player, false);
        } catch (RuntimeException failure) {
            // the original's own state is never a reason to refuse the move
        }
        long now = now(player);
        Vec3 feet = player.m_20182_();
        Vec3 look = player.m_20154_();
        BajrangPath path = new BajrangPath(feet.f_82479_, feet.f_82480_, feet.f_82481_, look.f_82479_, look.f_82481_);
        Run run = new Run(now, ++seeds, path);
        RUNS.put(player.m_20148_(), run);
        // the original's other Gear 5 moves locked for as long as the move could last
        GearData.longValue(player, "lockUntil", now + BajrangClock.KEYS_MOST + BajrangClock.after(1.0, BajrangClock.HEIGHT) + 20);
        fly(player, run, true);
        player.f_19789_ = 0.0F;
        send(player, run, BajrangClock.BEGUN, feet, (float) path.fx, (float) path.fz, 0, 0.0F, BajrangClock.KEYS_MOST);
        HakiServerController.animate(player, "bajrang_rise", 4);
        player.m_5661_(Component.m_237113_("\u00a7c\u00a7lBAJRANG GUN"), true);
        sound(player, feet, IronSounds.RUMBLE, 1.2F, 0.6F);
        GearServerController.broadcast(player);
    }

    /** A key code from the user's client (network/C2SBajrang): one more key hit, or the run's end with {@code hits} hit. */
    public static void keys(ServerPlayer player, boolean end, int hits) {
        Run run = RUNS.get(player.m_20148_());
        if (run == null || run.release >= 0) {
            return;
        }
        long t = now(player) - run.begun;
        if (t < BajrangClock.KEYS_FROM - 10) {
            return;
        }
        int n = Math.max(0, Math.min(BajrangClock.KEYS, hits));
        if (end) {
            throwIt(player, run, n);
            return;
        }
        if (n <= run.hits) {
            return;
        }
        run.hits = n;
        Vec3 fist = fist(run, t);
        send(player, run, BajrangClock.HIT, fist, 0.0F, 0.0F, n, 0.0F, 0);
        // the drums of liberation on every key, heard by everyone else (the user's own client plays its own at once)
        SoundEvent drum = com.hexhaki.piece.PieceSounds.event(GearSounds.DRUM);
        if (drum != null) {
            player.m_9236_().m_6263_(player, fist.f_82479_, fist.f_82480_, fist.f_82481_, drum, SoundSource.PLAYERS, 1.4F, 0.8F + 0.04F * n);
        }
        ConquerorAura.mixed(player, fist, 4.0 + path(run, t), 2 + n / 3, -2.0, false, 1.0 + 0.1 * n);
    }

    static double path(Run run, long t) {
        return run.path.radius(t, run.hits) * 0.7;
    }

    static Vec3 fist(Run run, double t) {
        double[] c = new double[3];
        run.path.fist(t, run.path.radius(t, run.hits), c);
        return new Vec3(c[0], c[1], c[2]);
    }

    /** The run over with {@code hits} hit: the fist on its way. */
    static void throwIt(ServerPlayer player, Run run, int hits) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long now = now(player);
        long t = now - run.begun;
        BajrangPath p = run.path;
        double top = p.y + BajrangClock.HEIGHT;
        double ground = ground(level, player, p.landX(hits), top, p.landZ(hits), p.y);
        p.thrown(t, hits, ground);
        run.hits = p.hits;
        run.release = t;
        run.slam = t + BajrangClock.windup(p.power);
        run.landed = t + BajrangClock.strikes(p.power, p.drop);
        run.over = t + BajrangClock.after(p.power, p.drop);
        GearData.longValue(player, "lockUntil", run.begun + run.over + 5);
        boolean perfect = BajrangClock.perfect(p.power);
        Vec3 fist = fist(run, t);
        send(player, run, BajrangClock.THROWN, new Vec3(p.landX(), ground, p.landZ()), (float) p.drop, (float) t, run.hits,
            (float) BajrangClock.size(run.hits, p.power), (int) (run.over - t));
        try {
            GearServerController.setCooldown(player, "bajrang", BajrangClock.COOLDOWN);
        } catch (RuntimeException failure) {
            // a cooldown that cannot be set never stops the move
        }
        if (perfect) {
            HakiServerController.animate(player, "bajrang_gather", 4);
            sound(player, fist, GearSounds.DRUM_BIG, 2.2F, 0.8F);
            sound(player, fist, IronSounds.CHARGE, 2.0F, 0.5F);
            ConquerorAura.mixed(player, fist, 18.0, 6, -4.0, false, 2.4);
        } else {
            sound(player, fist, IronSounds.IRON, 1.2F, 0.8F);
        }
    }

    /** The ground's height under the shoulder, from the top of the leap down (water's surface counts); where it began if none. */
    static double ground(ServerLevel level, ServerPlayer player, double x, double top, double z, double fallback) {
        Vec3 from = new Vec3(x, top, z);
        BlockHitResult hit = level.m_45547_(new ClipContext(from, from.m_82520_(0, -(BajrangClock.HEIGHT + 64.0), 0), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.ANY, player));
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_().f_82480_ : fallback;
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
        Run run = RUNS.get(player.m_20148_());
        if (run == null) {
            return;
        }
        if (!player.m_6084_() || player.m_20159_() || !GearData.hasFruit(player)) {
            forget(player);
            return;
        }
        try {
            step(player, run);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the Bajrang Gun stopped", failure);
            forget(player);
        }
    }

    static void step(ServerPlayer player, Run run) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long t = now(player) - run.begun;
        BajrangPath p = run.path;
        player.f_19789_ = 0.0F;
        Vec3 start = new Vec3(p.x, p.y, p.z);
        if (t == BajrangClock.CROUCH) {
            // the leap: the ground cracked under the feet, a burst of rocks, the air torn
            IronFist.debris(player, start, 7.0, 0.9, 14);
            Impact.quake(level, start, 30.0, 0.5F, 10);
            sound(player, start, IronSounds.DASH, 1.6F, 0.6F);
            sound(player, start, IronSounds.SMASH, 1.2F, 0.7F);
        }
        if (t == BajrangClock.TOP) {
            HakiServerController.animate(player, "bajrang_hold", 4);
            sound(player, fist(run, t), ModSounds.GEAR5_BAJRANG_CHARGE.get(), 2.0F, 0.9F);
        }
        if (run.release < 0) {
            if (t > BajrangClock.TOP && (t - BajrangClock.TOP) % 8 == 0) {
                // the Conqueror's lightning crackling round the fist, and the pressure of it on everyone below
                Vec3 fist = fist(run, t);
                double r = p.radius(t, run.hits);
                ConquerorAura.mixed(player, fist, 3.0 + r * 0.8, 2 + run.hits / 3, -r, false, 1.0 + 0.12 * run.hits);
                if ((t - BajrangClock.TOP) % 16 == 0) {
                    Vec3 below = new Vec3(p.shoulderX(), p.y, p.shoulderZ());
                    for (LivingEntity body : ItoMoves.foes(player, below, 30.0)) {
                        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 18, 1 + run.hits / 4, false, false, false));
                    }
                }
            }
            if (t >= BajrangClock.KEYS_MOST) {
                throwIt(player, run, run.hits); // the keys never ended: it goes by itself
            }
            return;
        }
        if (t == run.slam) {
            HakiServerController.animate(player, "bajrang_slam", 4);
            sound(player, fist(run, t), ModSounds.GEAR5_BAJRANG_SLAM.get(), 2.4F, 0.8F);
            sound(player, fist(run, t), IronSounds.HEAVY, 2.0F, 0.6F);
        }
        if (t == run.slam + BajrangClock.TURN) {
            // the arm pointing straight down: the fist starts to sink, a deep rumble under it
            sound(player, fist(run, t), IronSounds.RUMBLE, 2.2F, 0.5F);
        }
        if (t == run.landed) {
            blast(player, run, level);
        }
        if (t > run.landed && t <= run.landed + BajrangClock.spread(p.power) + 3 && (t - run.landed) % 3 == 0) {
            wave(player, run, level, t - run.landed);
        }
        if (t == run.landed + BajrangClock.hang(p.power)) {
            HakiServerController.animate(player, "bajrang_down", 4);
        }
        if (t >= run.over) {
            finish(player, run);
        }
    }

    /** Where the fist lands: the sounds, the shaking, the crater, the Conqueror's lightning out of the blast. */
    static void blast(ServerPlayer player, Run run, ServerLevel level) {
        BajrangPath p = run.path;
        boolean perfect = BajrangClock.perfect(p.power);
        double r = BajrangClock.size(run.hits, p.power);
        double reach = BajrangClock.blast(r, p.power);
        Vec3 at = new Vec3(p.landX(), p.ground, p.landZ());
        sound(player, at, ModSounds.GEAR5_BAJRANG_IMPACT.get(), 3.0F, perfect ? 0.8F : 1.0F);
        sound(player, at, IronSounds.BOOM, (float) (1.6 + 1.6 * p.power), perfect ? 0.5F : 0.7F);
        sound(player, at, IronSounds.RUMBLE, (float) (1.2 + 2.0 * p.power), 0.45F);
        sound(player, at, IronSounds.SMASH, 2.0F, 0.5F);
        Impact.quake(level, at, 160.0 * (0.35 + 0.65 * p.power), (float) (0.4 + 0.6 * p.power), perfect ? 40 : 16);
        crater(player, level, at, r, p.power);
        try {
            GearServerController.award(player, perfect ? 45 : 25);
        } catch (RuntimeException failure) {
            // the fruit's experience is never a reason to stop the blast
        }
        // the Conqueror's lightning thrown outward from the blast (visual only)
        ConquerorAura.exploded(player, level, at.m_82520_(0, 2.0, 0), Math.min(12.0, reach * 0.4));
        ConquerorAura.mixed(player, at.m_82520_(0, r * 0.6, 0), Math.min(40.0, reach * 0.9), perfect ? 14 : 7, -r * 0.6, false, perfect ? 2.6 : 1.6);
        IronFist.debris(player, at, reach * 0.6, 1.0 + reach * 0.015, perfect ? 24 : 12);
    }

    /** The blast reaching out to {@code age} ticks after the landing: everyone it has reached struck once, the ships in it struck. */
    static void wave(ServerPlayer player, Run run, ServerLevel level, long age) {
        BajrangPath p = run.path;
        boolean perfect = BajrangClock.perfect(p.power);
        double r = BajrangClock.size(run.hits, p.power);
        double reach = BajrangClock.blast(r, p.power);
        double radius = reach * Math.min(1.0, (age + 3.0) / BajrangClock.spread(p.power));
        Vec3 at = new Vec3(p.landX(), p.ground, p.landZ());
        ShipStrikes.sphere(player, at, radius, (float) (com.hexhaki.piece.fleet.ShipBlows.ULTIMATE_BLOW * (perfect ? 1.0 : p.power)));
        float gear = 1.0F;
        try {
            gear = GearServerController.punchDamage(player, 1.0F) * GearServerController.dawnPower(player);
        } catch (RuntimeException failure) {
            // the original's scaling missing: the move's own damage
        }
        for (LivingEntity body : ItoMoves.foes(player, at, radius + 2.0)) {
            if (body == player || !run.struck.add(body.m_19879_())) {
                continue;
            }
            Vec3 away = body.m_20182_().m_82546_(at);
            double d = away.m_82553_();
            double fall = Math.max(0.0, 1.0 - d / reach);
            Vec3 out = (d < 1.0E-3 ? new Vec3(0, 1, 0) : away.m_82490_(1.0 / d)).m_82490_((1.6 + 2.6 * fall) * (0.5 + 0.5 * p.power))
                .m_82520_(0, (0.8 + 0.9 * fall) * (0.5 + 0.5 * p.power), 0);
            float damage = (float) (BajrangClock.damage(p.power, fall) * gear);
            if (LucciMoves.hit(player, body, damage, out, Hit.Weight.HEAVY)) {
                HakiFalls.knockDown(level, body, (int) ((40 + 60 * fall) * (perfect ? 1.0 : 0.5)), false);
            }
        }
        if (age % 9 == 0) {
            double a = age * 0.9 + FireMesh.rand(run.seed, (int) age) * 6.0;
            Vec3 bolt = at.m_82520_(Math.cos(a) * radius * 0.6, 3.0 + radius * 0.2, Math.sin(a) * radius * 0.6);
            ConquerorAura.mixed(player, bolt, 10.0 + radius * 0.2, perfect ? 5 : 3, -(3.0 + radius * 0.2), false, 2.0);
        }
    }

    /** The crater torn out under the fist, deepest in its middle, ragged at its edge, grown back later; the ground round it broken. */
    static void crater(ServerPlayer player, ServerLevel level, Vec3 at, double r, double power) {
        boolean perfect = BajrangClock.perfect(power);
        double crater = BajrangClock.crater(r, power);
        double deep = BajrangClock.depth(r, power);
        double reach = BajrangClock.blast(r, power);
        double speed = reach / BajrangClock.spread(power);
        int cx = (int) Math.floor(at.f_82479_);
        int cy = (int) Math.floor(at.f_82480_ - 0.01);
        int cz = (int) Math.floor(at.f_82481_);
        List<int[]> cells = new ArrayList<>();
        int n = (int) crater + 2;
        for (int x = -n; x <= n; x++) {
            for (int z = -n; z <= n; z++) {
                double d = Math.sqrt(x * x + z * z);
                double edge = crater * (0.85 + 0.3 * Craters.noise(cx + x, 0, cz + z));
                if (d > edge) {
                    continue;
                }
                double depth = deep * (0.75 + 0.5 * Craters.noise(cx + x, 3, cz + z)) * Math.sqrt(Math.max(0.0, 1.0 - (d / edge) * (d / edge)));
                int order = (int) (d / speed);
                for (int y = -(int) Math.round(depth); y <= (perfect ? 5 : 3); y++) {
                    cells.add(new int[] {cx + x, cy + y, cz + z, order});
                }
            }
        }
        int scatter = perfect ? 400 : 60;
        for (int k = 0; k < scatter; k++) {
            double a = 2 * Math.PI * FireMesh.rand(cx + k, 1);
            double d = crater + (reach - crater) * Math.sqrt(FireMesh.rand(cz + k, 2));
            int x = cx + (int) Math.round(Math.cos(a) * d);
            int z = cz + (int) Math.round(Math.sin(a) * d);
            if (FireMesh.rand(k, 9) > (d < reach * 0.6 ? 1.0 : 0.35)) {
                continue;
            }
            int order = (int) (d / speed);
            for (int y = -1; y <= 3; y++) {
                cells.add(new int[] {x, cy + y, z, order});
            }
        }
        IronFist.dig(level, player, cells, 1.0, Craters.REPAIR + 600);
    }

    /** The move's end: the air and the original's moves given back, the user standing again. */
    static void finish(ServerPlayer player, Run run) {
        RUNS.remove(player.m_20148_());
        fly(player, run, false);
        SAFE.put(player.m_20148_(), now(player) + SAFE_AFTER);
        GearData.longValue(player, "lockUntil", 0L);
        HakiServerController.animate(player, GearData.flag(player, "gear5") ? "gear5_stance" : "__clear__", 4);
        GearServerController.broadcast(player);
    }

    /** Cut short (death, a log out, another world, the fruit lost): its scene ended on every screen, the user let down gently. */
    public static void forget(ServerPlayer player) {
        Run run = RUNS.remove(player.m_20148_());
        if (run == null) {
            return;
        }
        send(player, run, BajrangClock.CUT, player.m_20182_(), 0.0F, 0.0F, 0, 0.0F, 0);
        fly(player, run, false);
        GearData.longValue(player, "lockUntil", 0L);
        if (player.m_6084_()) {
            SAFE.put(player.m_20148_(), now(player) + SAFE_AFTER);
            HakiServerController.animate(player, GearData.flag(player, "gear5") ? "gear5_stance" : "__clear__", 4);
            if (!player.m_20096_()) {
                player.m_7292_(new MobEffectInstance(MobEffects.f_19591_, 200, 0, false, false, true));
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

    /** Lets the user hang in the air while the move carries them (so no server kicks a floating fighter), or gives it back. */
    static void fly(ServerPlayer player, Run run, boolean on) {
        Abilities abilities = player.m_150110_();
        if (on) {
            run.mayfly = abilities.f_35936_;
            abilities.f_35936_ = true;
            abilities.f_35935_ = false;
        } else {
            boolean creative = player.m_7500_() || player.m_5833_();
            abilities.f_35936_ = creative || run.mayfly;
            if (!abilities.f_35936_) {
                abilities.f_35935_ = false;
            }
        }
        player.m_6885_();
    }

    /**
     * The move's effect phase to everyone near (network/S2CUoFx kind {@link BajrangClock#FX}, read by client/bajrang/BajrangFx): BEGUN at
     * the feet, ({@code ax}, {@code az}) the facing; HIT at the fist, {@code hits} hit; THROWN at the ground struck under the shoulder,
     * {@code ax} the dive's drop, {@code az} the run's end (ticks after the start), {@code size} the fist's radius as it lands; CUT.
     */
    static void send(ServerPlayer player, Run run, int phase, Vec3 at, float ax, float az, int hits, float size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(BajrangClock.FX, run.seed, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, ax, 0.0F, az,
            phase, hits, 0.0F, size, ticks));
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        sound(player, at, com.hexhaki.piece.PieceSounds.event(name), volume, pitch);
    }

    static void sound(ServerPlayer player, Vec3 at, SoundEvent event, float volume, float pitch) {
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }
}
