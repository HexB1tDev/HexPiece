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

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.OwnerSounds;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.soru.ConquestMesh;
import com.hexhaki.piece.soru.ConquestRules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Conquest of the Sea: Napoleon's right click let go with Armament Haki, Ryou and the Conqueror's Haki awakened (SwordServer.release).
 * 5.3.4 made it a tornado rolling along the flat look into an explosion. 5.3.7 (the owner: "you can't aim it ... it's always going
 * forward instead of where the player is looking ... it's getting smaller and small ... instead of being like a big vortex ... I think
 * it's a drill move. I think it should just like go through everything that it touches and then self repair afterwards ... it should come
 * from the right where the sword is ... whatever is like caught in it is gonna continuously take damage"; and "It's not playing the sound
 * I sent you"): the owner's own let-go recording is played the moment it is let go ({@link #begin}: the release's message comes between
 * ticks, so the swing's tick 0 was never ticked and the recording never played); the swing (sword_conquest, the feet planted) lets the
 * vortex go at {@link ConquestRules#LAUNCH} from over the right shoulder, aimed at the crosshair (the point {@link ConquestRules#AIM}
 * blocks down the look, pitch and all); its point bores on {@link ConquestRules#REACH} blocks through every block (server/Scars: torn out
 * as it passes, nothing dropped, protected and claimed blocks left, the world's mobGriefing obeyed, all grown back
 * {@link ConquestRules#REPAIR} ticks after it is gone), its body one long vortex back to the blade; whoever it catches anywhere along it
 * is pulled in, spun round it and carried on to its point, hurt every {@link ConquestRules#HURT_EVERY} ticks; it spins there, then
 * unwinds into its point and lets them go. No explosion. The Conqueror's lightning crackles all along it (every client, the player's
 * will's colour) and off its point as it unwinds. Its cooldown is the Haki slash's. Clients: S2CUoFx {@link SoruMoves#CONQUEST}
 * (client/soru/ConquestFx, soru/ConquestMesh).
 */
final class ConquestServer {
    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
    private static int serial;

    private ConquestServer() {
    }

    /** Let go: the owner's own recording at once (its sounds.json volume a quarter, sent up to 4 times as loud: heard as far as Thunder
     *  Bagua), the move's one sound for all of its 5.6 seconds. */
    static void begin(ServerPlayer player) {
        Vec3 at = player.m_20182_().m_82520_(0.0, 1.2, 0.0);
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, OwnerSounds.CONQUEST, 4.0F, 1.0F);
    }

    /** One tick of the swing ({@code tick} from the let-go, from 1): the feet planted, the vortex let go at its tick. */
    static void swing(ServerPlayer player, SwordServer.State state, int tick) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (tick <= ConquestRules.LAUNCH + 6) {
            // planted: a great swing, not a dash
            Vec3 v = player.m_20184_();
            player.m_20256_(new Vec3(v.f_82479_ * 0.3, Math.min(0.0, v.f_82480_), v.f_82481_ * 0.3));
            player.f_19864_ = true;
        }
        if (tick == ConquestRules.LAUNCH) {
            launch(player, level, state);
        }
    }

    static void launch(ServerPlayer player, ServerLevel level, SwordServer.State state) {
        double charge = state.releaseCharge;
        double radius = ConquestRules.radius(charge);
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 right = look.m_82537_(UP);
        if (right.m_82553_() < 1.0E-4) {
            right = StyleCombat.facing(player).m_82537_(UP); // straight up or down: the right of the way the body faces
        }
        right = right.m_82541_();
        Vec3 from = eye.m_82520_(0.0, ConquestRules.UP, 0.0).m_82549_(right.m_82490_(ConquestRules.RIGHT))
            .m_82549_(look.m_82490_(ConquestRules.AHEAD));
        Vec3 dir = eye.m_82549_(look.m_82490_(ConquestRules.AIM)).m_82546_(from).m_82541_();
        float scale = SwordServer.edge(state) * PieceRules.masteryDamage(SwordServer.mastery(player));
        int id = ++serial & 0x3FFFFFFF;
        UoMoves.live(new Drill(player, level, id, from, dir, radius, charge, scale));
        SoruMoves.fx(player, SoruMoves.CONQUEST, id, from, dir, SoruMoves.CONQUEST_GO, radius, ConquestRules.LIFE);
        // the Conqueror's lightning off the blade as it goes (silent: the let-go's recording is the moment's one sound)
        ConquerorAura.bolts(player, from, 2.5 + charge, 5 + (int) (4 * charge), -1.5, 1.2);
    }

    /** The drill: whose, its id, where it left the blade and its way, its girth, hold, damage scale; whom it holds; let go yet. */
    static final class Drill implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final int id;
        final Vec3 from;
        final Vec3 dir;
        final double radius;
        final double charge;
        final float scale;
        final List<LivingEntity> caught = new ArrayList<>();
        Vec3 bored;
        int age;
        boolean released;

        Drill(ServerPlayer user, ServerLevel level, int id, Vec3 from, Vec3 dir, double radius, double charge, float scale) {
            this.user = user;
            this.level = level;
            this.id = id;
            this.from = from;
            this.dir = dir;
            this.radius = radius;
            this.charge = charge;
            this.scale = scale;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            this.age++;
            if (!this.user.m_6084_() || this.user.m_213877_() || this.user.m_9236_() != this.level) {
                SoruMoves.fx(this.user, SoruMoves.CONQUEST, this.id, this.from, this.dir, SoruMoves.CONQUEST_END, this.radius, 0);
                return true;
            }
            double length = ConquestRules.length(this.age);
            Vec3 point = this.from.m_82549_(this.dir.m_82490_(length));
            if (this.age <= ConquestRules.DRILL) {
                this.bore(point, length);
            }
            if (ConquestRules.unwound(this.age) <= 0.0) {
                this.drag(point, length);
            } else if (!this.released) {
                this.release(point);
            }
            return this.age >= ConquestRules.LIFE;
        }

        /**
         * Its point bores through every block it reaches (a round tunnel {@link ConquestRules#TUNNEL} of its girth; never round its
         * thrower: not before it is clear of the blade), each grown back {@link ConquestRules#REPAIR} ticks after it is gone.
         */
        void bore(Vec3 point, double length) {
            Vec3 last = this.bored;
            this.bored = point;
            if (length < this.radius + 1.5 || !PieceConfig.get(PieceConfig.TERRAIN, true)
                || !this.level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_)) {
                return;
            }
            Scars scars = Scars.of(this.level);
            double r = this.radius * ConquestRules.TUNNEL;
            long back = ConquestRules.LIFE - this.age + ConquestRules.REPAIR;
            int x0 = (int) Math.floor(point.f_82479_ - r);
            int y0 = (int) Math.floor(point.f_82480_ - r);
            int z0 = (int) Math.floor(point.f_82481_ - r);
            int x1 = (int) Math.floor(point.f_82479_ + r);
            int y1 = (int) Math.floor(point.f_82480_ + r);
            int z1 = (int) Math.floor(point.f_82481_ + r);
            for (int x = x0; x <= x1; x++) {
                for (int y = y0; y <= y1; y++) {
                    for (int z = z0; z <= z1; z++) {
                        double cx = x + 0.5;
                        double cy = y + 0.5;
                        double cz = z + 0.5;
                        if (distSq(cx, cy, cz, point) > r * r || last != null && distSq(cx, cy, cz, last) <= r * r) {
                            continue; // outside it, or bored last tick already
                        }
                        if (!scars.room()) {
                            return;
                        }
                        scars.tear(this.user, new BlockPos(x, y, z), List.of(), back);
                    }
                }
            }
        }

        static double distSq(double x, double y, double z, Vec3 p) {
            double dx = x - p.f_82479_;
            double dy = y - p.f_82480_;
            double dz = z - p.f_82481_;
            return dx * dx + dy * dy + dz * dz;
        }

        /** Every foe it touches, anywhere along it: pulled in, spun round it and carried on to its point, hurt every few ticks. */
        void drag(Vec3 point, double length) {
            AABB box = UoMoves.box(this.from, point).m_82400_(this.radius + 1.5);
            DamageSource source = StyleCombat.of(this.user);
            boolean boring = this.age < ConquestRules.DRILL;
            // 5.4.0: the drill boring through a hull (her blows on it once every fleet/ShipBlows.GAP ticks)
            ShipStrikes.line(this.user, this.from, point, Math.max(1.0, this.radius * ConquestRules.TUNNEL), ConquestRules.hurt(this.charge) * this.scale);
            for (LivingEntity body : this.level.m_6443_(LivingEntity.class, box,
                e -> e != this.user && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(this.user, e))) {
                Vec3 middle = StyleCombat.middle(body);
                double along = middle.m_82546_(this.from).m_82526_(this.dir);
                double half = body.m_20205_() * 0.5;
                if (along < -0.5 || along > length + this.radius * 0.6 + half) {
                    continue; // behind the blade, or clear of its point
                }
                double on = Math.max(0.0, Math.min(length, along));
                Vec3 radial = middle.m_82546_(this.from.m_82549_(this.dir.m_82490_(on)));
                double r = radial.m_82553_();
                double reach = Math.max(ConquestMesh.girth(length - on, length, this.radius, this.age), this.radius * 0.6) + 0.6 + half;
                if (r > reach) {
                    continue;
                }
                if (!this.caught.contains(body)) {
                    this.caught.add(body);
                }
                Vec3 out = r < 1.0E-3 ? UP : radial.m_82490_(1.0 / r);
                Vec3 round = this.dir.m_82537_(out);
                round = round.m_82553_() < 1.0E-6 ? Vec3.f_82478_ : round.m_82541_();
                // to a ring inside it (never crushed onto its axis), round it, and on to just behind its point (riding it as it bores)
                double ring = this.radius * 0.35;
                double toPoint = length - 1.2 - along;
                double carry = Math.max(-0.3, Math.min(ConquestRules.CARRY * ConquestRules.SPEED * 1.5, toPoint * 0.3))
                    + (boring && toPoint < 1.0 ? ConquestRules.SPEED : 0.0);
                Vec3 v = out.m_82490_((ring - r) * ConquestRules.PULL).m_82549_(round.m_82490_(ConquestRules.SPIN))
                    .m_82549_(this.dir.m_82490_(carry));
                double fast = v.m_82553_();
                if (fast > 1.4) {
                    v = v.m_82490_(1.4 / fast);
                }
                body.m_20256_(v);
                body.f_19864_ = true;
                body.f_19789_ = 0.0F;
                if ((this.age + body.m_19879_()) % ConquestRules.HURT_EVERY == 0) {
                    body.f_19802_ = 0;
                    body.m_6469_(source, ConquestRules.hurt(this.charge) * this.scale);
                }
            }
        }

        /** It unwinds into its point: whoever it held flung on along its way, the Conqueror's lightning thrown off its point. */
        void release(Vec3 point) {
            this.released = true;
            for (LivingEntity body : this.caught) {
                if (body.m_6084_() && !body.m_213877_()) {
                    body.m_20334_(this.dir.f_82479_ * 1.1, Math.max(0.35, this.dir.f_82480_ * 1.1 + 0.3), this.dir.f_82481_ * 1.1);
                    body.f_19864_ = true;
                }
            }
            this.caught.clear();
            ConquerorAura.bolts(this.user, point, this.radius * 1.4, 8 + (int) (4 * this.charge), -2.5, 1.3);
        }
    }
}
