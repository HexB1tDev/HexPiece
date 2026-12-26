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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.haki.ConquerorSparks;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.ConquerorAura;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 2.9.1: the Conqueror's lightning off its user, as every client near sees it (server/ConquerorAura sends it as S2CUoFx kinds from
 * {@link ConquerorAura#SPARKS}; client/dragon/UoFx hands them here): arcs off the body as they move, a burst off a blade as it is drawn.
 */
public final class ConquerorSparksClient {
    /** 4.8.6: how high the bolts shot into the sky reach (blocks) and how far out they lean at most. */
    static final double SKY_HIGH = 42.0;
    static final double SKY_LEAN = 9.0;

    private ConquerorSparksClient() {
    }

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        if (m.kind() == com.hexhaki.piece.server.PoseGuard.POSE_OVER) {
            com.hexhaki.piece.client.PieceHooks.poseOver(level.m_6815_(m.user()));
            return;
        }
        if (m.kind() == ConquerorAura.CHARGE || m.kind() == ConquerorAura.CHARGE_END) {
            if (m.kind() == ConquerorAura.CHARGE_END) {
                com.hexhaki.piece.client.PieceHooks.chargeOver(level.m_6815_(m.user()));
            }
            ReleaseFx.charge(m); // the ground answering it
            ConquerorChargeSound.accept(m.kind(), m.user()); // 2.9.5: the charge's sound, held while G is
            return;
        }
        Entity user = level.m_6815_(m.user());
        try {
            switch (m.kind()) {
                case ConquerorAura.SPARKS -> {
                    if (user == null) {
                        return;
                    }
                    Vec3 feet = user.m_20182_();
                    // 3.9.5 (the owner: "when holding literally anything with Ryou + Conqueror's haki the lightning around the body gets
                    // transfered to that item"): off the held item (a drawn blade or mace along its own line), else off the body
                    Vec3[] held = user instanceof net.minecraft.world.entity.player.Player player ? HeldLine.of(player) : null;
                    if (held != null) {
                        double[] base = {held[0].f_82479_ - feet.f_82479_, held[0].f_82480_ - feet.f_82480_, held[0].f_82481_ - feet.f_82481_};
                        double[] tip = {held[1].f_82479_ - feet.f_82479_, held[1].f_82480_ - feet.f_82480_, held[1].f_82481_ - feet.f_82481_};
                        HakiBolts.sparks(level, user, feet.f_82479_, feet.f_82480_, feet.f_82481_,
                            ConquerorSparks.blade(base, tip, 2 + (int) m.size(), 0.0, m.ticks()), 0.0, m.size() >= 5 ? 0.25F : 0.0F);
                        return;
                    }
                    HakiBolts.sparks(level, user, feet.f_82479_, feet.f_82480_, feet.f_82481_,
                        ConquerorSparks.body((int) m.size(), user.m_20206_(), user.m_20205_(), m.ticks()), 0.0, m.size() >= 5 ? 0.25F : 0.0F);
                }
                case ConquerorAura.BLADE -> {
                    // x, y, z the hand; a the blade's way; size its length; ticks the seed
                    Vec3 hand = new Vec3(m.x(), m.y(), m.z());
                    Vec3 feet = user != null ? user.m_20182_() : hand.m_82520_(0, -1.2, 0);
                    double[] base = {hand.f_82479_ - feet.f_82479_, hand.f_82480_ - feet.f_82480_, hand.f_82481_ - feet.f_82481_};
                    double[] tip = {base[0] + m.ax() * m.size(), base[1] + m.ay() * m.size(), base[2] + m.az() * m.size()};
                    HakiBolts.sparks(level, user, feet.f_82479_, feet.f_82480_, feet.f_82481_, ConquerorSparks.blade(base, tip, 11, 0.0, m.ticks()), 1.1,
                        0.9F);
                }
                case ConquerorAura.MIXED -> {
                    // 3.1.2: the Conqueror's lightning mixed into a Gura quake at a point (silent: the quake has its own sounds)
                    // 3.1.4: no flash of its own (a white orb in the air, the owner's screenshot), and on the fist where it is drawn when
                    // it gathers there
                    double x = m.x();
                    double y = m.y();
                    double z = m.z();
                    if (m.bz() > 0.0F && user instanceof net.minecraft.world.entity.player.Player player) {
                        Vec3 fist = com.hexhaki.piece.client.gura.GuraFx.fist(player, 1.0F);
                        x = fist.f_82479_;
                        y = fist.f_82480_;
                        z = fist.f_82481_;
                    }
                    // 3.1.8 (the owner: "It should be the same size like as the one in Conquer"): the release's own bolts out of it
                    // (ConquerorStorm.blast); ax carries how thick (3.1.6, the Gura ultimate's "thick lightning": the release's thickest)
                    // (the crackle round a charging fist, bz, two thirds as big: it bursts every few ticks next to the eye)
                    double size = m.ax() >= 2.0F ? 1.35 : m.bz() > 0.0F ? 0.65 : 1.0;
                    HakiBolts.sparks(level, user, x, y, z, com.hexhaki.piece.haki.ConquerorStorm.blast(m.size(), Math.max(2, Math.min(14, m.id())),
                        m.bx(), m.ticks(), size), 0.0, 0.0F);
                }
                case ConquerorAura.SKY -> {
                    // 4.8.6: Thunder Bagua's crash: the release's bolts shot up from the point into the sky, leaning out a little each
                    java.util.Random r = new java.util.Random(m.ticks());
                    int n = Math.max(1, Math.min(10, m.id()));
                    java.util.List<com.hexhaki.piece.haki.Bolt> bolts = new java.util.ArrayList<>();
                    for (int k = 0; k < n; k++) {
                        double a = r.nextDouble() * 2.0 * Math.PI;
                        double out = 2.0 + r.nextDouble() * SKY_LEAN;
                        double up = SKY_HIGH * (0.7 + 0.3 * r.nextDouble());
                        bolts.addAll(com.hexhaki.piece.haki.ConquerorStorm.strike(new double[3],
                            new double[] {Math.cos(a) * out, up, Math.sin(a) * out}, Math.max(0.5, m.size()), k * 0.6F, r.nextLong()));
                    }
                    HakiBolts.sparks(level, user, m.x(), m.y(), m.z(), bolts, 0.0, 0.0F);
                }
                case ConquerorAura.GUST -> GustFx.add(level, m); // G tapped: wind, no lightning
                case ConquerorAura.GUST_MET -> GustFx.met(level, m); // two of them against each other
                case ConquerorAura.GUST_STRUCK -> GustFx.struck(level, m); // and whoever it takes
                case ConquerorAura.BURST -> ReleaseFx.burst(level, user, m); // a held release goes off
                default -> {
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorSparksClient.accept");
            // lightning never stops the game
        }
    }
}
