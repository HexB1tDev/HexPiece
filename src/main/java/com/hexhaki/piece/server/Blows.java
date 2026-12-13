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
import com.hexhaki.piece.network.S2CBlow;
import com.hexhaki.piece.style.BlowFeel;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.Motion;
import com.hexhaki.piece.style.StyleMove;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 6.0.6: how the fighting styles' blows are felt (style/BlowFeel), on the server: every client near is told of a blow that landed
 * (S2CBlow: the striker's clip held on contact, the struck body thrown back), a finisher knocks a body of a person's size off its
 * feet (Knockdowns: the rag doll), and a blow is stepped into so the limb meets the body.
 */
public final class Blows {
    /** Bodies taller or wider than this (blocks) are never knocked off their feet: a sea king or a giant only reels. */
    static final double KNOCK_TALLEST = 2.6;
    static final double KNOCK_WIDEST = 1.2;

    private Blows() {
    }

    /** {@code target} felt a blow of {@code weight} from {@code user}, driven along {@code way} and thrown along {@code launch}. */
    public static void felt(LivingEntity user, LivingEntity target, Hit.Weight weight, Vec3 way, Vec3 launch) {
        double dx = way.f_82479_;
        double dz = way.f_82481_;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4) {
            dx = target.m_20185_() - user.m_20185_();
            dz = target.m_20189_() - user.m_20189_();
            length = Math.max(1.0E-4, Math.sqrt(dx * dx + dz * dz));
        }
        PieceNetwork.around(target, new S2CBlow(user.m_19879_(), target.m_19879_(), weight.ordinal(), (float) (dx / length),
            (float) (dz / length)));
        if (BlowFeel.knocksDown(weight) && target.m_20206_() <= KNOCK_TALLEST && target.m_20205_() <= KNOCK_WIDEST
            && !Knockdowns.down(target)) {
            Knockdowns.knocked(target, launch, BlowFeel.hold(weight));
        }
    }

    /**
     * {@code move}'s blow {@code hit} is {@link BlowFeel#CLOSE_LEAD} ticks off: the nearest foe in its reach and arc, if the limb would
     * fall short of it, is closed on (the user carried towards it to meet it on the beat). A move that carries the user itself (a dash,
     * a leap), a blow all round and a shot are left alone. True if the user was carried.
     */
    public static boolean close(LivingEntity user, StyleMove move, Hit hit, Predicate<LivingEntity> foe) {
        if (hit.line() || hit.arc() >= 180.0 || move.motion().kind() == Motion.Kind.DASH || move.motion().kind() == Motion.Kind.LEAP) {
            return false;
        }
        int ticks = Math.max(1, Math.min(BlowFeel.CLOSE_LEAD, hit.tick() - 1));
        return close(user, hit.reach(), hit.arc(), foe, FightSounds.limb(move), ticks);
    }

    /** The same for any blow: {@code reach} and {@code arc} (degrees each side) find the foe, {@code ticks} until it lands. */
    public static boolean close(LivingEntity user, double reach, double arc, Predicate<LivingEntity> foe, FightSounds.Limb limb, int ticks) {
        List<LivingEntity> found = StyleCombat.arc(user, reach, arc, foe);
        LivingEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity other : found) {
            double d = flat(user, other);
            if (d < best) {
                best = d;
                nearest = other;
            }
        }
        if (nearest == null) {
            return false;
        }
        double contact = BlowFeel.contact(limb, nearest.m_20205_() * 0.5);
        double speed = BlowFeel.closing(best, contact, ticks, user.m_20096_());
        if (speed <= 0.0) {
            return false;
        }
        double tx = nearest.m_20185_() - user.m_20185_();
        double tz = nearest.m_20189_() - user.m_20189_();
        double length = Math.max(1.0E-4, Math.sqrt(tx * tx + tz * tz));
        Vec3 now = user.m_20184_();
        StyleCombat.push(user, new Vec3(tx / length * speed, now.f_82480_, tz / length * speed));
        user.f_19789_ = 0.0F;
        return true;
    }

    /** The user stepped into a blow stops at it (the rest of its slide taken off as the blow lands). */
    public static void stop(LivingEntity user) {
        Vec3 now = user.m_20184_();
        StyleCombat.push(user, new Vec3(now.f_82479_ * 0.15, now.f_82480_, now.f_82481_ * 0.15));
    }

    static double flat(LivingEntity a, LivingEntity b) {
        double dx = b.m_20185_() - a.m_20185_();
        double dz = b.m_20189_() - a.m_20189_();
        return Math.sqrt(dx * dx + dz * dz);
    }
}
