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

    /** 4.2.3: how much further out one's own stare's bolt starts in first person (blocks). */
    public static final double STARE_FIRST_PERSON = 4.0;

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        if (m.kind() == ConquerorAura.CHARGE || m.kind() == ConquerorAura.CHARGE_END) {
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
                case ConquerorAura.STARE -> {
                    // 4.2.3: the Conqueror's stare (G tapped): the release's very bolt from the releaser's eyes (a) to where it lands
                    // (x, y, z), its crackle heard there; the explosion's burst of bolts comes as its own MIXED (server/ConquerorStare)
                    if (user == null) {
                        return;
                    }
                    long seed = ((long) m.ticks() << 31) ^ m.id();
                    double[] from = {m.ax(), m.ay(), m.az()};
                    double[] to = {m.x() - from[0], m.y() - from[1], m.z() - from[2]};
                    Minecraft minecraft = Minecraft.m_91087_();
                    double length = Math.sqrt(to[0] * to[0] + to[1] * to[1] + to[2] * to[2]);
                    if (user == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON
                        && length > 2.0 * STARE_FIRST_PERSON) {
                        // one's own stare seen from the eyes: the bolt's kinks are as big as its length, and its first ones a block or
                        // two from the eye fill the view; it starts further out instead
                        double k = STARE_FIRST_PERSON / length;
                        for (int i = 0; i < 3; i++) {
                            from[i] += to[i] * k;
                            to[i] -= to[i] * k;
                        }
                    }
                    HakiBolts.sparks(level, user, from[0], from[1], from[2], com.hexhaki.piece.haki.ConquerorStorm.between(new double[3], to,
                        Math.max(0.5, m.size()), 0.0F, seed), 0.0, 0.0F);
                    HakiBolts.zap(level, m.x(), m.y(), m.z(), 1.0F);
                }
                default -> {
                }
            }
        } catch (RuntimeException failure) {
            // lightning never stops the game
        }
    }
}
