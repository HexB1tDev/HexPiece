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

import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorScenes;
import com.hexhaki.piece.yami.YamiSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The theft of the tremor. An eater of the Gura Gura no Mi killed by the eater of the Yami Yami no Mi does not fall yet: both stand before one
 * another, a cloth goes over them, and when it comes off the thief has both powers and the other dies ({@link TremorScenes} has the beats).
 * Neither can be touched while it lasts, both are held where they are, and everybody near sees it (client/yami/TremorFilm). A death by the
 * void or by an operator's word is one; whoever leaves in the middle of it ends it: the robbed one dies there, the thief goes with nothing.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TremorTheft {
    /** How far from the one they killed the thief may be. */
    private static final double FROM = 72.0;

    private static final class Run {
        final ServerLevel level;
        final ServerPlayer thief;
        final LivingEntity robbed;
        /** What they died of; null: played on an operator's word, and whoever is robbed there came for it. */
        final DamageSource source;
        final long start;
        final float yaw;
        Vec3 at;
        boolean taken;

        Run(ServerLevel level, ServerPlayer thief, LivingEntity robbed, DamageSource source, Vec3 at, float yaw) {
            this.level = level;
            this.thief = thief;
            this.robbed = robbed;
            this.source = source;
            this.start = level.m_46467_();
            this.at = at;
            this.yaw = yaw;
        }

        Vec3 stands(double far) {
            double[] out = new double[3];
            TremorScenes.turned(this.yaw, 0.0, 0.0, far, out);
            return this.at.m_82520_(out[0], out[1], out[2]);
        }
    }

    private static final List<Run> RUNS = WorldMemory.of(new ArrayList<>());

    private TremorTheft() {
    }

    private static Run of(LivingEntity body) {
        for (Run run : RUNS) {
            if (run.thief == body || run.robbed == body) {
                return run;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ the death that waits

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void robbedDies(LivingDeathEvent event) {
        LivingEntity body = event.getEntity();
        Run run = RUNS.isEmpty() ? null : of(body);
        boolean certain = event.getSource().m_269533_(DamageTypeTags.f_268738_);
        if (run != null) {
            if (certain || run.taken && body == run.robbed) {
                return;
            }
            event.setCanceled(true);
            body.m_21153_(1.0F);
            return;
        }
        if (certain || !(body instanceof ServerPlayer robbed) || !FruitData.owns(robbed) || FruitData.fruit(robbed) != Fruit.GURA) {
            return;
        }
        ServerPlayer thief = killer(robbed, event.getSource());
        if (thief == null || thief == robbed || !YamiMoves.eater(thief) || Tremor.has(thief) || !thief.m_6084_() || thief.m_5833_() || TremorGuard.on(thief)
            || thief.m_9236_() != robbed.m_9236_() || thief.m_20182_().m_82554_(robbed.m_20182_()) > FROM) {
            return;
        }
        if (begin(thief, robbed, event.getSource())) {
            event.setCanceled(true);
        }
    }

    /** Who killed {@code body}: whose blow it was, else whoever they were last fighting. */
    private static ServerPlayer killer(LivingEntity body, DamageSource source) {
        if (source.m_7639_() instanceof ServerPlayer by) {
            return by;
        }
        return source.m_7639_() == null && body.m_21188_() instanceof ServerPlayer by ? by : null;
    }

    /** The scene of it on {@code robbed} now; false where there is no ground for it. */
    private static boolean begin(ServerPlayer thief, LivingEntity robbed, DamageSource source) {
        ServerLevel level = (ServerLevel) robbed.m_9236_();
        Vec3 ground = ItoMoves.ground(level, robbed.m_20182_(), 1.2, 48.0);
        if (ground == null) {
            return false;
        }
        Vec3 to = thief.m_20182_().m_82546_(robbed.m_20182_());
        double wants = Math.hypot(to.f_82479_, to.f_82481_) < 0.2 ? robbed.m_146908_() : Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_));
        Run run = new Run(level, thief, robbed, source, ground, (float) room(level, thief, ground, wants));
        clear(thief);
        if (robbed instanceof ServerPlayer player) {
            clear(player);
        } else if (robbed instanceof Mob mob) {
            mob.m_6710_(null);
            mob.m_8127_();
        }
        robbed.m_20095_();
        robbed.m_21153_(source == null ? robbed.m_21223_() : 1.0F);
        RUNS.add(run);
        hold(run, 0);
        YamiMoves.animate(thief, "yami_theft");
        if (robbed instanceof ServerPlayer player) {
            YamiMoves.animate(player, "yami_robbed");
        }
        PieceNetwork.around(thief, message(run, TremorClock.THEFT));
        for (Mob mob : level.m_45976_(Mob.class, robbed.m_20191_().m_82400_(32.0))) {
            if ((mob.m_5448_() == robbed || mob.m_5448_() == thief) && !BossGuard.immovable(mob)) {
                mob.m_6710_(null);
            }
        }
        return true;
    }

    /** Which way {@code robbed} faces there: as near to {@code wants} as there is room for somebody before them. */
    private static double room(ServerLevel level, ServerPlayer thief, Vec3 at, double wants) {
        for (int i = 0; i < 8; i++) {
            double yaw = wants + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 45.0;
            double[] out = new double[3];
            TremorScenes.turned(yaw, 0.0, 0.0, TremorScenes.STANDS, out);
            if (level.m_45756_(thief, thief.m_20191_().m_82386_(at.f_82479_ + out[0] - thief.m_20185_(), at.f_82480_ + 0.05 - thief.m_20186_(),
                at.f_82481_ + out[2] - thief.m_20189_()))) {
                return yaw;
            }
        }
        return wants;
    }

    /** Whatever {@code player} was at is over. */
    private static void clear(ServerPlayer player) {
        FruitServer.kit(player).cancel(player);
        GearServerController.cancelAll(player);
        HakiFalls.lift((ServerLevel) player.m_9236_(), player);
        Knockdowns.lift(player);
        player.m_8127_();
        player.m_6915_();
        player.m_5810_();
        player.m_20095_();
    }

    private static S2CUoFx message(Run run, int kind) {
        double[] way = new double[3];
        TremorScenes.turned(run.yaw, 0.0, 0.0, 1.0, way);
        return new S2CUoFx(kind, run.robbed.m_19879_(), run.thief.m_19879_(), run.at.f_82479_, run.at.f_82480_, run.at.f_82481_, (float) way[0], 0.0F, (float) way[2], run.yaw, 0.0F,
            0.0F, 0.0F, (int) Math.max(0L, run.level.m_46467_() - run.start));
    }

    // ------------------------------------------------------------------------------------------------------ the scene

    @SubscribeEvent
    public static void theftTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || RUNS.isEmpty() || !(event.level instanceof ServerLevel level)) {
            return;
        }
        for (Run run : List.copyOf(RUNS)) {
            if (run.level != level) {
                continue;
            }
            int t = (int) (level.m_46467_() - run.start);
            boolean gone = !run.thief.m_6084_() || run.thief.m_213877_() || run.thief.m_9236_() != level;
            if (gone || !run.taken && (run.robbed.m_213877_() || run.robbed.m_9236_() != level || !run.robbed.m_6084_()) || t < 0 || t > TremorScenes.OVER + 40) {
                cut(run, gone);
                continue;
            }
            try {
                step(run, t);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "TremorTheft.step");
                cut(run, false);
            }
        }
    }

    private static void hold(Run run, int t) {
        int ticks = TremorScenes.OVER - t + 2;
        TremorGuard.hold(run.thief, 4, true);
        Pins.pin(run.thief, run.level.m_46467_() + Math.min(4, ticks));
        if (Decks.onShip(run.robbed)) {
            run.at = run.robbed.m_20182_(); // a deck carries both of them
        } else if (!run.taken) {
            put(run.robbed, run.at, run.yaw);
        }
        if (!run.taken) {
            TremorGuard.hold(run.robbed, 4, true);
            Pins.pin(run.robbed, run.level.m_46467_() + 4);
            if (run.robbed instanceof ServerPlayer robbed) {
                TremorGuard.still(robbed);
            }
        }
        put(run.thief, run.stands(TremorScenes.STANDS), run.yaw);
        TremorGuard.still(run.thief);
    }

    /** {@code body} at {@code at} and turned to {@code yaw}, if it is not. */
    private static void put(LivingEntity body, Vec3 at, float yaw) {
        if (body.m_20182_().m_82557_(at) > 0.04) {
            if (body instanceof ServerPlayer player) {
                player.f_8906_.m_9774_(at.f_82479_, at.f_82480_ + 0.02, at.f_82481_, yaw, 0.0F);
            } else {
                body.m_6021_(at.f_82479_, at.f_82480_ + 0.02, at.f_82481_);
            }
        }
        if (!(body instanceof ServerPlayer)) {
            body.m_146922_(yaw);
            body.f_20883_ = yaw;
            body.m_5616_(yaw);
            body.m_20256_(Vec3.f_82478_);
        }
        body.f_19789_ = 0.0F;
    }

    private static void step(Run run, int t) {
        hold(run, t);
        Vec3 middle = run.stands(0.5).m_82520_(0.0, 1.0, 0.0);
        if (t == 1) {
            YamiMoves.sound(run.thief, middle, YamiSounds.RISE, 1.6F, 0.8F);
        } else if (t == TremorScenes.THROW) {
            YamiMoves.sound(run.thief, middle, YamiSounds.CLOTH, 2.0F, 1.0F);
        } else if (t == TremorScenes.OFF) {
            YamiMoves.sound(run.thief, middle, YamiSounds.CLOTH_OFF, 2.6F, 1.0F);
            YamiMoves.sound(run.thief, middle, YamiSounds.BOTH, 4.0F, 1.0F);
            Impact.quake(run.level, middle, 48.0, 1.4F, 18);
            ConquerorAura.exploded(run.thief, run.level, middle, 6.0);
        } else if (t == TremorScenes.LAUGH) {
            YamiMoves.sound(run.thief, middle, YamiSounds.LAUGH, 2.6F, 1.0F);
        } else if (t == TremorScenes.DIES && !run.taken) {
            taken(run);
        }
        for (int i = 0; i < TremorScenes.BEATS.length; i++) {
            if (t == TremorScenes.BEATS[i]) {
                YamiMoves.sound(run.thief, middle, YamiSounds.CLOTH_HIT, 1.5F + 0.5F * i, 1.05F - 0.08F * i);
                Impact.quake(run.level, middle, 26.0, 0.35F + 0.2F * i, 9);
            }
        }
        if (t >= TremorScenes.OVER) {
            RUNS.remove(run);
            TremorGuard.free(run.thief);
            Pins.unpin(run.thief);
            PieceNetwork.around(run.thief, message(run, TremorClock.THEFT_OFF));
        }
    }

    /** The tremor is the thief's, and whoever had it dies. */
    private static void taken(Run run) {
        run.taken = true;
        FruitLedger ledger = TreasureServer.ledger(run.level);
        if (run.robbed instanceof ServerPlayer robbed && FruitData.fruit(robbed) == Fruit.GURA) {
            FruitServer.removeFruit(robbed);
            ledger.lost(Tremor.FRUIT, robbed.m_20148_());
            ledger.eaten(Tremor.FRUIT, run.thief.m_20148_());
        } else {
            ledger.claim(Tremor.FRUIT, run.thief.m_20148_());
        }
        Tremor.take(run.thief);
        Say.to(run.thief, Say.Look.FRUIT, "The Tremor is yours", "Right click, C, N and M are the quake's from now on");
        dies(run);
    }

    /** Whoever was robbed falls, by whoever killed them. */
    private static void dies(Run run) {
        TremorGuard.free(run.robbed);
        Pins.unpin(run.robbed);
        if (!run.robbed.m_6084_()) {
            return;
        }
        run.robbed.m_21153_(0.0F);
        if (run.source != null) { // (whoever only came for the scene falls and is gone: nobody killed them, nobody is wanted for it)
            run.robbed.m_6667_(run.source);
        }
    }

    /** Ended before its time: {@code gone} the thief, with nothing; else whoever was robbed, and the tremor is the thief's all the same. */
    private static void cut(Run run, boolean gone) {
        RUNS.remove(run);
        if (!run.taken) {
            if (gone) {
                run.taken = true;
                dies(run);
            } else {
                taken(run);
            }
        }
        TremorGuard.free(run.thief);
        Pins.unpin(run.thief);
        PieceNetwork.around(run.thief, message(run, TremorClock.THEFT_OFF));
    }

    @SubscribeEvent
    public static void theftLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !RUNS.isEmpty()) {
            Run run = of(player);
            if (run != null) {
                cut(run, run.thief == player);
            }
        }
    }

    /** Whoever comes to see the thief in the middle of it sees it as far in as it is. */
    @SubscribeEvent
    public static void theftSeen(PlayerEvent.StartTracking event) {
        if (!RUNS.isEmpty() && event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            for (Run run : RUNS) {
                if (run.thief == target) {
                    PieceNetwork.sendTo(viewer, message(run, TremorClock.THEFT));
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ an operator's word

    /** The scene played now by {@code thief}, on one of the townsfolk who comes for it and stands before them; false: there is no ground or no room for it. */
    static boolean show(ServerPlayer thief) {
        ServerLevel level = (ServerLevel) thief.m_9236_();
        if (of(thief) != null || TremorGuard.on(thief) || Decks.onShip(thief)) {
            return false;
        }
        Civilian one = PieceEntities.CIVILIAN.get().m_20615_(level);
        if (one == null) {
            return false;
        }
        one.setup(thief.m_217043_().m_188503_(CivilianRules.ORDINARY));
        for (int i = 0; i < 8; i++) { // before them, else as near to that as there is room
            double yaw = thief.m_146908_() + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 45.0;
            double[] out = new double[3];
            TremorScenes.turned(yaw, 0.0, 0.0, TremorScenes.STANDS, out);
            Vec3 at = ItoMoves.ground(level, thief.m_20182_().m_82520_(out[0], 0.0, out[2]), 1.2, 3.0);
            if (at == null) {
                continue;
            }
            one.m_7678_(at.f_82479_, at.f_82480_ + 0.02, at.f_82481_, (float) yaw + 180.0F, 0.0F);
            if (level.m_45786_(one)) {
                level.m_7967_(one);
                Borrowed.mind(one); // (they stand there for the scene, and do nothing else)
                if (begin(thief, one, null)) {
                    return true;
                }
                one.m_146870_();
                return false;
            }
        }
        return false;
    }
}
