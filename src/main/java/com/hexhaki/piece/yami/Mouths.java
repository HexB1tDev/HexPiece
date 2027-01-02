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
package com.hexhaki.piece.yami;

import com.hexhaki.piece.network.S2CUoFx;
import java.util.Arrays;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The open vortices of the darkness, as every other power meets them. Whatever flies or burns along a line asks where a wall ends it
 * (fleet/Hulls): a foe's open vortex ends it there as well, however big it is, and what would have burst there is swallowed
 * (server/YamiSeal). Kept on both sides, each for its own worlds: the server's for what a power does, a client's for how far it is seen to
 * reach. A mouth nobody opens anew is shut a moment later.
 */
public final class Mouths {
    /** How long a mouth stays open without being opened anew (ticks). */
    private static final int STAYS = 2;
    private static final Mouth[] NONE = {};

    /** One open vortex: whose, where, which way it looks, and whose powers it draws in. */
    public record Mouth(Level level, int owner, Vec3 at, Vec3 look, long until, Predicate<Entity> foe) {
    }

    private static volatile Mouth[] open = NONE;

    private Mouths() {
    }

    /** {@code owner}'s is open at {@code at} this tick. */
    public static synchronized void open(Level level, int owner, Vec3 at, Vec3 look, Predicate<Entity> foe) {
        Mouth[] kept = without(level, owner);
        Mouth[] now = Arrays.copyOf(kept, kept.length + 1);
        now[kept.length] = new Mouth(level, owner, at, look, level.m_46467_() + STAYS, foe);
        open = now;
    }

    public static synchronized void shut(Level level, int owner) {
        if (open.length > 0) {
            open = without(level, owner);
        }
    }

    /** All of one side's. */
    public static synchronized void clear(boolean client) {
        open = Arrays.stream(open).filter(m -> m.level.f_46443_ != client).toArray(Mouth[]::new);
    }

    private static Mouth[] without(Level level, int owner) {
        return Arrays.stream(open).filter(m -> m.level != level || m.owner != owner && m.until >= level.m_46467_()).toArray(Mouth[]::new);
    }

    /** Where on its way from {@code a} to {@code b} something of {@code user}'s goes into a foe's vortex, or null. */
    public static Vec3 meets(Level level, Entity user, Vec3 a, Vec3 b) {
        if (open.length == 0 || user == null) {
            return null;
        }
        double first = 2.0;
        for (Mouth m : open) {
            if (draws(m, level, user)) {
                double t = YamiClock.drawnIn(b.f_82479_ - a.f_82479_, b.f_82480_ - a.f_82480_, b.f_82481_ - a.f_82481_, m.at.f_82479_ - a.f_82479_,
                    m.at.f_82480_ - a.f_82480_, m.at.f_82481_ - a.f_82481_, m.look.f_82479_, m.look.f_82480_, m.look.f_82481_);
                first = t >= 0.0 && t < first ? t : first;
            }
        }
        return first > 1.0 ? null : a.m_82549_(b.m_82546_(a).m_82490_(first));
    }

    /** The foe's vortex that swallows whatever of {@code user}'s bursts at {@code at}, or null. */
    public static Mouth round(Level level, Entity user, Vec3 at) {
        if (open.length == 0 || user == null) {
            return null;
        }
        for (Mouth m : open) {
            Vec3 off = at.m_82546_(m.at);
            if (draws(m, level, user) && off.m_82553_() <= YamiClock.DRAWN_IN + 0.5 && off.m_82526_(m.look) >= -YamiClock.MOUTH) {
                return m;
            }
        }
        return null;
    }

    private static boolean draws(Mouth m, Level level, Entity user) {
        return m.level == level && m.owner != user.m_19879_() && m.until >= level.m_46467_() && m.foe.test(user);
    }

    /** An effect of {@code by}'s as it is told to the clients: what bursts in a foe's vortex is hardly seen, all of it drawn in. */
    public static Object told(Entity by, Object message) {
        if (open.length == 0 || !(message instanceof S2CUoFx m) || m.user() != by.m_19879_() || m.kind() == S2CUoFx.FIRE_BEAM
            || round(by.m_9236_(), by, new Vec3(m.x(), m.y(), m.z())) == null) {
            return message;
        }
        return new S2CUoFx(m.kind(), m.id(), m.user(), m.x(), m.y(), m.z(), m.ax(), m.ay(), m.az(), m.bx(), m.by(), m.bz(), m.size() * 0.25F, m.ticks());
    }
}
