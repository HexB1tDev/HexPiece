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

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.ironfist.IronSounds;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Bodies thrown by a Conqueror's release (server/ConquerorRelease; haki/ReleaseRules has the numbers): as the front reaches each it is
 * thrown straight back off its feet, hard, in a low arc, slides and lies still. It goes through nothing and breaks nothing: a wall, a tree or
 * a ship's side stops it with a thud, unhurt. (The two of a clash
 * crash into it: server/Crashes.)
 *
 * <p>The original's stun takes every bit of a felled body's speed off it each tick, so a throw is carried out here, once a tick after
 * everything else: a mob is moved ({@code Entity.move}, which stops at blocks and at a ship's hull as walking does), a player, whose own game
 * moves them, is told their speed again each tick.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Hurls {
    private static final Map<Integer, Hurl> HURLS = WorldMemory.of(new HashMap<>());
    /** The original's own push of a full release's bodies (its tags on the body), which this throw is in place of. */
    private static final String[] BLAST = {"HexHakiConquerorBlastMotionStart", "HexHakiConquerorBlastMotionUntil"};
    /** What a stunned mob sinks each tick by the original's stun, made up for while it is in the air. */
    private static final double SINKS = 0.08;
    /** Stopped by a wall once it comes less than this share of its way in a tick. */
    private static final double STOPPED = 0.3;
    /** A thrown body that hits a wall slower than this makes no sound of it. */
    private static final double THUD = 0.45;

    static final class Hurl {
        final LivingEntity body;
        final ServerLevel level;
        final double ux;
        final double uz;
        final long at;
        final int stun;
        double along;
        double up;
        int flown;
        double lastX;
        double lastZ;

        Hurl(LivingEntity body, ServerLevel level, double ux, double uz, double force, long at, int stun) {
            this.body = body;
            this.level = level;
            this.ux = ux;
            this.uz = uz;
            this.at = at;
            this.stun = stun;
            this.along = ReleaseRules.speed(force);
            this.up = ReleaseRules.lift(force);
        }
    }

    private Hurls() {
    }

    /**
     * {@code body} thrown along ({@code ux}, {@code uz}) (one long) in {@code wait} ticks, {@code force} hard (0 to 1), felled for {@code stun}
     * ticks if it is not down by then. A boss, a rider and anybody in a clash of wills are left where they are.
     */
    static void hurl(ServerLevel level, LivingEntity body, double ux, double uz, double force, int wait, int stun) {
        if (BossGuard.immovable(body) || Kin.shielded(body)) {
            return;
        }
        CompoundTag data = body.getPersistentData();
        for (String tag : BLAST) {
            data.m_128473_(tag);
        }
        // whatever push it was given with the release is taken back: nobody moves before the front is there
        body.m_20256_(new Vec3(0.0, Math.min(0.0, body.m_20184_().f_82480_), 0.0));
        body.f_19864_ = true;
        HURLS.put(body.m_19879_(), new Hurl(body, level, ux, uz, force, level.m_46467_() + wait, stun));
    }

    /** Whether {@code body} is in the air of a throw (its rise is the throw's own: HakiFalls). */
    static boolean flying(LivingEntity body) {
        Hurl h = HURLS.get(body.m_19879_());
        return h != null && h.flown > 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HURLS.isEmpty()) {
            return;
        }
        for (Iterator<Hurl> it = HURLS.values().iterator(); it.hasNext(); ) {
            Hurl h = it.next();
            boolean over;
            try {
                over = fly(h);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "Hurls.tick");
                over = true; // a throw never stops the game
            }
            if (over) {
                it.remove();
            }
        }
    }

    /** One tick of a throw; true once it is over. */
    private static boolean fly(Hurl h) {
        LivingEntity body = h.body;
        long now = h.level.m_46467_();
        if (body.m_213877_() || !body.m_6084_() || body.m_9236_() != h.level || now < h.at - 200L) {
            return true;
        }
        if (now < h.at) {
            return false;
        }
        if (body.m_20159_() || ConquerorClash.busy(body)) {
            return true; // riding (it goes with what it rides) or in a clash: not thrown
        }
        ConquerorClash.spare(body, ConquerorClash.SPARE_AFTER);
        double x = body.m_20185_();
        double z = body.m_20189_();
        boolean first = h.flown == 0;
        if (first && !HakiFalls.down(body)) {
            HakiFalls.knockDown(h.level, body, h.stun, false);
        }
        boolean stopped;
        if (body instanceof ServerPlayer) {
            // their own game moves them: how far they came since the last tick tells of a wall
            double came = (x - h.lastX) * h.ux + (z - h.lastZ) * h.uz;
            stopped = h.flown > 2 && came < h.along * STOPPED
                && !h.level.m_45756_(body, body.m_20191_().m_82386_(h.ux * 0.4, 0.1, h.uz * 0.4));
            if (!stopped) {
                body.m_20256_(new Vec3(h.ux * h.along, h.up, h.uz * h.along));
                body.f_19864_ = true;
            }
        } else {
            boolean air = !first && !body.m_20096_();
            body.m_20256_(Vec3.f_82478_);
            body.m_6478_(MoverType.SELF, new Vec3(h.ux * h.along, h.up + (air ? SINKS : 0.0), h.uz * h.along));
            double came = (body.m_20185_() - x) * h.ux + (body.m_20189_() - z) * h.uz;
            stopped = body.f_19862_ && came < h.along * STOPPED;
        }
        h.lastX = x;
        h.lastZ = z;
        h.flown++;
        if (stopped) {
            Crashes.against(h.level, body, h.ux, h.uz);
            if (h.along > THUD) {
                thud(h);
            }
            rest(h);
            return true;
        }
        boolean ground = !first && h.up <= 0.0 && body.m_20096_();
        h.along *= ground ? ReleaseRules.GROUND : ReleaseRules.AIR;
        h.up = ground ? -SINKS : ReleaseRules.falls(h.up);
        if (h.along <= ReleaseRules.STOPS || h.flown > ReleaseRules.MOST) {
            rest(h);
            return true;
        }
        return false;
    }

    /** It goes no further along: whatever height it is at, it falls from there. */
    private static void rest(Hurl h) {
        h.body.m_20256_(new Vec3(0.0, Math.min(0.0, h.up), 0.0));
        h.body.f_19864_ = true;
    }

    /** Against a wall: chips and dust of what it hit, and a thud; the wall stands. */
    private static void thud(Hurl h) {
        LivingEntity body = h.body;
        double reach = body.m_20205_() * 0.5 + 0.35;
        double x = body.m_20185_() + h.ux * reach;
        double z = body.m_20189_() + h.uz * reach;
        double y = body.m_20186_() + body.m_20206_() * 0.5;
        for (double share : new double[] {0.5, 0.15, 0.9}) {
            double high = body.m_20186_() + body.m_20206_() * share;
            BlockState wall = h.level.m_8055_(new BlockPos((int) Math.floor(x), (int) Math.floor(high), (int) Math.floor(z)));
            if (!wall.m_60795_()) {
                h.level.m_8767_(new BlockParticleOption(ParticleTypes.f_123794_, wall), x - h.ux * 0.3, high, z - h.uz * 0.3, 26, 0.25, 0.4, 0.25, 0.12);
                y = high;
                break;
            }
        }
        h.level.m_8767_(ParticleTypes.f_123759_, x - h.ux * 0.4, y, z - h.uz * 0.4, 8, 0.25, 0.35, 0.25, 0.03);
        float loud = (float) Math.min(1.0, 0.35 + 0.25 * h.along);
        PieceSounds.playAt(body, x, y, z, IronSounds.SLAM, loud, 0.95F);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        HURLS.clear();
    }
}
