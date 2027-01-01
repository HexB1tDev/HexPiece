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
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.magu.MaguSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.WarlordRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The stars a great foe calls down from the second depth of the Dread on (legend/Dread): every so often one or more over each player who
 * fights it, the first where they stand, the rest about them. Each is seen coming for {@link WarlordRules#FALL} ticks (the warlords' own
 * meteor, in the colour of the depth: client/npc/WarlordFx), so it can be left; whoever is still there when it lands is hurt and thrown.
 * No block is broken.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Dreadfall {
    private static final Map<UUID, Long> NEXT = WorldMemory.of(new HashMap<>());
    private static final List<Star> FALLING = WorldMemory.of(new ArrayList<>());

    /** The least time between a clash of its caller's and its next stars (ticks). */
    private static final long AFTER_CLASH = 80L;

    private record Star(LivingEntity by, ServerLevel level, Vec3 at, long lands, double radius, float damage) {
    }

    private Dreadfall() {
    }

    /** Asked once a second by a great foe that fights, of everyone within {@code reach} of it. */
    public static void watch(LivingEntity by, int depth, ServerLevel level, double reach) {
        int every = Dread.fallEvery(depth);
        if (every <= 0) {
            return;
        }
        long now = level.m_46467_();
        Long next = NEXT.get(by.m_20148_());
        if (next == null || next - now > every) {
            NEXT.put(by.m_20148_(), now + every); // its first come a while after the fight begins (or the clock was set back)
            return;
        }
        if (ConquerorClash.busy(by)) {
            NEXT.put(by.m_20148_(), Math.max(next, now + AFTER_CLASH)); // none while its own will is against another's, nor right after
            return;
        }
        if (now < next) {
            return;
        }
        List<ServerPlayer> on = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (fights(p) && p.m_20280_(by) < reach * reach) {
                on.add(p);
            }
        }
        if (on.isEmpty()) {
            return;
        }
        NEXT.put(by.m_20148_(), now + every);
        RandomSource r = level.m_213780_();
        PieceSounds.play(by, IronSounds.RUMBLE, 2.4F, 0.4F);
        for (ServerPlayer p : on) {
            for (int i = 0; i < Dread.fallStars(depth); i++) {
                double a = r.m_188500_() * Math.PI * 2.0;
                double off = i == 0 ? 0.0 : 3.0 + r.m_188500_() * 7.0;
                call(by, depth, level, ground(level, p, Math.cos(a) * off, Math.sin(a) * off), now, i * WarlordRules.BETWEEN, r);
            }
        }
    }

    /** Whether a star may come down on {@code p}: at the game, and in no clash (nobody's blow reaches the two of a clash). */
    private static boolean fights(ServerPlayer p) {
        return p.m_6084_() && !p.m_7500_() && !p.m_5833_() && !ConquerorClash.busy(p);
    }

    /** Where a star comes down (x, z) from {@code p}: the ground there, or the height they stand at (a deck, the sea). */
    private static Vec3 ground(ServerLevel level, ServerPlayer p, double x, double z) {
        Vec3 at = new Vec3(p.m_20185_() + x, Math.max(p.m_20186_(), level.m_5736_()), p.m_20189_() + z);
        Vec3 g = ItoMoves.ground(level, at, 2.0, 5.0);
        return g != null && g.f_82480_ >= level.m_5736_() - 1.0 ? g : at;
    }

    private static void call(LivingEntity by, int depth, ServerLevel level, Vec3 at, long now, int waits, RandomSource r) {
        double from = r.m_188500_() * Math.PI * 2.0;
        double might = by instanceof com.hexhaki.piece.world.Seas.Born born ? born.might() : 1.0; // laid on every blow of its own already
        FALLING.add(new Star(by, level, at, now + waits + WarlordRules.FALL, WarlordRules.CRATER, (float) (Dread.fallBlow(depth) / might)));
        PieceNetwork.around(by, new S2CUoFx(WarlordMoves.METEOR, Dread.colour(depth), by.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            (float) (Math.cos(from) * WarlordMoves.ASIDE), (float) WarlordMoves.HIGH, (float) (Math.sin(from) * WarlordMoves.ASIDE), 0.0F, 0.0F, 0.0F,
            (float) WarlordRules.CRATER, waits));
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FALLING.isEmpty() || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        List<Star> landing = new ArrayList<>();
        for (Iterator<Star> it = FALLING.iterator(); it.hasNext();) {
            Star s = it.next();
            if (s.level == level && (now >= s.lands || s.lands - now > 400L)) {
                it.remove();
                if (now >= s.lands && s.by.m_6084_()) {
                    landing.add(s);
                }
            }
        }
        for (Star s : landing) {
            lands(s, level);
        }
    }

    private static void lands(Star s, ServerLevel level) {
        PieceSounds.playAt(s.by, s.at.f_82479_, s.at.f_82480_, s.at.f_82481_, MaguSounds.BOOM, 2.2F, 0.6F);
        BossServer.shake(level, s.at.f_82479_, s.at.f_82480_, s.at.f_82481_, 1.6, 12, 26.0);
        for (ServerPlayer p : List.copyOf(level.m_6907_())) {
            double d = Math.hypot(p.m_20185_() - s.at.f_82479_, p.m_20189_() - s.at.f_82481_);
            if (!fights(p) || d > s.radius + p.m_20205_() * 0.5 || Math.abs(p.m_20186_() - s.at.f_82480_) > s.radius) {
                continue;
            }
            double left = 1.0 - 0.55 * Math.min(1.0, d / s.radius);
            p.f_19802_ = 0;
            if (p.m_6469_(s.by.m_269291_().m_269333_(s.by), (float) (s.damage * left))) {
                Vec3 out = d < 0.05 ? new Vec3(0.0, 0.0, 1.0) : new Vec3((p.m_20185_() - s.at.f_82479_) / d, 0.0, (p.m_20189_() - s.at.f_82481_) / d);
                p.m_20256_(p.m_20184_().m_82549_(out.m_82490_(0.5 + 0.5 * left).m_82520_(0.0, 0.5, 0.0)));
                p.f_19864_ = true;
            }
        }
    }
}
