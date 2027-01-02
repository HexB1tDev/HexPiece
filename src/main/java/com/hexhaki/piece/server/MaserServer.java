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
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.soru.SoruSounds;
import com.hexhaki.piece.sword.KatanaItem;
import com.hexhaki.piece.sword.NapoleonItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 5.3.6, M: Maser Cannon (soru/MaserRules): the three special homies' ultimate. Three souls; Napoleon called into the
 * hand as for Ikoku Sovereignty (wherever he is; the item never moves: client/soru/IkokuFx draws him), held forward in both hands
 * (soru_maser); Prometheus enraged and Zeus his black thundercloud gather round his blade (client/soru/SoruFx), its flames and its
 * deep-purple lightning winding round it as it charges ({@link MaserRules#CHARGE} ticks, the feet planted); then the beam pours from his
 * point onto what the look is on for {@link MaserRules#FIRE} ticks (its aim following the look, slowly): every foe along it hurt and set alight
 * every few ticks (it pierces them all), a great explosion where it first strikes (the Conqueror's lightning thrown out of it, POINT
 * ONE: UoMoves.explode), a crater, and smaller blasts where it keeps striking. Then the homies are calm and home at once, and Napoleon goes
 * back to what he was. Clients: S2CUoFx {@link SoruMoves#MASER} (client/soru/MaserFx).
 */
final class MaserServer {
    private static int serial;

    private MaserServer() {
    }

    /** The move under way (SoruMoves.State.move): since when, where Napoleon was, its id; the beam's aim and where it strikes. */
    static final class Maser {
        final long born;
        final int from;
        final int id;
        float yaw;
        float pitch;
        double reach;
        double near;
        boolean fired;
        boolean struck;
        boolean calmed;
        boolean down;

        Maser(long born, int from, int id) {
            this.born = born;
            this.from = from;
            this.id = id;
        }
    }

    /** M pressed (SoruMoves.press). */
    static void press(ServerPlayer player) {
        SoruMoves.State s = SoruMoves.state(player);
        if (!SoruMoves.free(player, s) || s.ride != null || player.m_20159_() || NapoleonServer.turning(player)
            || SwordServer.fighting(player) || !ItoMoves.ready(player, SoruKit.MASER)) {
            return; // a move under way is never interrupted
        }
        int slot = NapoleonServer.find(player);
        if (slot < 0) {
            NapoleonServer.say(player, "Napoleon is not at hand: X calls him");
            return;
        }
        ItemStack napoleon = player.m_150109_().m_8020_(slot);
        ItemStack held = player.m_21205_();
        int form = NapoleonItem.form(napoleon);
        int from;
        if (held == napoleon) {
            from = form == NapoleonRules.BLADE ? IkokuRules.FROM_BLADE : IkokuRules.FROM_HELD;
        } else {
            if (KatanaItem.of(held) != null) {
                NapoleonServer.say(player, "Another blade is in the hand");
                return;
            }
            from = slot == 39 && form == NapoleonRules.HAT ? IkokuRules.FROM_HEAD : IkokuRules.FROM_PACK;
        }
        if (!SoruRules.affords(SoruMoves.souls(player), MaserRules.SOULS)) {
            return;
        }
        if (!SoruMoves.pay(player, MaserRules.SOULS)) {
            return;
        }
        long now = SoruMoves.now(player);
        int id = ++serial & 0x3FFFFFFF;
        Maser move = new Maser(now, from, id);
        move.yaw = player.m_146908_();
        move.pitch = player.m_146909_();
        SoruMoves.begin(player, s, move);
        ItoMoves.cool(player, SoruKit.MASER, MaserRules.COOL);
        SoruMoves.rage(player, s, true, true);
        SoruMoves.rage(player, s, false, true);
        ItoMoves.animate(player, "soru_maser");
        SoruMoves.fx(player, SoruMoves.MASER, id, player.m_20182_(), new Vec3(NapoleonItem.dye(napoleon), 0.0, 0.0), SoruMoves.MASER_START,
            from, MaserRules.end(from));
        // the charge gathering (the dragon's own), the moment's one sound
        ItoMoves.sound(player, player.m_146892_(), UoSounds.CHARGE_BUILD, 2.0F, 0.85F);
    }

    /** Where Napoleon's blade held forward is ({@code u} 0 his guard, 1 his point): as soru_maser holds him, along the body's facing. */
    static Vec3 blade(ServerPlayer player, double u) {
        Vec3 eye = player.m_146892_();
        double[] out = new double[3];
        MaserRules.blade(eye.f_82479_, eye.f_82480_, eye.f_82481_, player.f_20883_, u, out);
        return new Vec3(out[0], out[1], out[2]);
    }

    static Vec3 way(Maser move) {
        double y = Math.toRadians(move.yaw);
        double p = Math.toRadians(move.pitch);
        return new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
    }

    /** One tick of the move. */
    static void tick(ServerPlayer player, SoruMoves.State s, Maser move, long now) {
        long t = now - move.born;
        if (move.from == IkokuRules.FROM_BLADE) {
            ItemStack held = player.m_21205_();
            if (!(NapoleonItem.is(held) && NapoleonItem.form(held) == NapoleonRules.BLADE)) {
                cut(player, s, move);
                return;
            }
        }
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        int fireEnd = MaserRules.CHARGE + MaserRules.FIRE;
        if (t < MaserRules.CHARGE) {
            // 5.3.7: aimed freely while it charges (the beam leaves where the look is at the let-go; then the look is held there:
            // client/dragon/AimLock)
            move.yaw = player.m_146908_();
            move.pitch = player.m_146909_();
        }
        if (t < fireEnd) {
            // planted while it charges and pours
            Vec3 v = player.m_20184_();
            player.m_20256_(new Vec3(v.f_82479_ * 0.25, Math.min(v.f_82480_, 0.0), v.f_82481_ * 0.25));
            player.f_19864_ = true;
        }
        if (t >= MaserRules.CHARGE && t < fireEnd) {
            pour(player, level, move, t - MaserRules.CHARGE);
        }
        if (!move.calmed && t >= fireEnd) {
            // Prometheus and Zeus go back to their usual models and places at once
            move.calmed = true;
            SoruMoves.rage(player, s, true, false);
            SoruMoves.rage(player, s, false, false);
            SoruMoves.fx(player, SoruMoves.MASER, move.id, blade(player, 1.0), way(move), SoruMoves.MASER_DONE, 0, 0);
        }
        if (!move.down && move.from != IkokuRules.FROM_BLADE && t >= MaserRules.BACK) {
            move.down = true;
            FruitUtil.animate(player, "__clear__", IkokuRules.ARM_DOWN);
            ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_SHEATHE, 0.9F, 1.1F);
        }
        if (t >= MaserRules.end(move.from)) {
            s.move = null;
            if (!move.down) {
                FruitUtil.animate(player, "__clear__", 1);
            }
            if (move.from == IkokuRules.FROM_HEAD) {
                ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_ON, 0.8F, 1.0F);
            }
        }
    }

    /** One tick of the beam, {@code f} ticks after it left. */
    static void pour(ServerPlayer player, ServerLevel level, Maser move, long f) {
        // its aim on the look (held by the client from the let-go: client/dragon/AimLock), met within a tick or two of the let-go
        move.yaw = (float) MaserRules.follow(move.yaw, player.m_146908_());
        move.pitch = (float) Math.max(-89.0, Math.min(89.0, MaserRules.follow(move.pitch, player.m_146909_())));
        // out of his very point onto what the look is on: the first foe on it, else the first block (his point is over the head and to the side, so a
        // beam along the look itself would pass by what is aimed at)
        Vec3 eye = player.m_146892_();
        Vec3 look = way(move);
        BlockHitResult seen = Hulls.clip(level, eye, eye.m_82549_(look.m_82490_(MaserRules.RANGE)), player);
        double meet = seen.m_6662_() == HitResult.Type.BLOCK ? seen.m_82450_().m_82554_(eye) : MaserRules.RANGE;
        Vec3 sight = eye.m_82549_(look.m_82490_(meet));
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(eye, sight).m_82400_(1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            java.util.Optional<Vec3> on = body.m_20191_().m_82400_(MaserRules.ON).m_82371_(eye, sight);
            if (on.isPresent()) {
                meet = Math.min(meet, Math.max(MaserRules.NEAREST, on.get().m_82554_(eye)));
            }
        }
        move.near = MaserRules.near(f == 0 ? Double.NaN : move.near, meet);
        Vec3 from = blade(player, 1.0);
        Vec3 dir = look;
        if (Hulls.clip(level, eye, from, player).m_6662_() == HitResult.Type.BLOCK) {
            from = eye; // his point in a low ceiling or a wall beside him: struck from the eye, so it never ends over his own head
        } else {
            dir = eye.m_82549_(look.m_82490_(1.0 / move.near)).m_82546_(from).m_82541_();
        }
        BlockHitResult hit = Hulls.clip(level, from, from.m_82549_(dir.m_82490_(MaserRules.RANGE)), player);
        boolean block = hit.m_6662_() == HitResult.Type.BLOCK;
        move.reach = block ? hit.m_82450_().m_82554_(from) : MaserRules.RANGE;
        double front = MaserRules.front(f + 1, move.reach);
        Vec3 end = from.m_82549_(dir.m_82490_(front));
        if (f == 0) {
            move.fired = true;
            ItoMoves.sound(player, from, UoSounds.BEAM, 3.0F, 0.7F);
            com.hexhaki.fx.Impact.quake(level, player.m_20182_(), 20.0, 0.5F, MaserRules.FIRE);
        }
        if (f % 2 == 0) {
            // every client draws it from the point it is told, along the way it is told, as far as it strikes
            SoruMoves.fx(player, SoruMoves.MASER, move.id, from, dir, SoruMoves.MASER_BEAM, move.reach, (int) f);
        }
        if (f % MaserRules.HURT_EVERY == 0) {
            // it pierces: everyone along it, hurt and set alight
            AABB box = UoMoves.box(from, end).m_82400_(MaserRules.REACH + 1.0);
            ShipStrikes.line(player, from, end, MaserRules.REACH, MaserRules.HURT); // 5.4.0: through every hull on it
            for (LivingEntity body : level.m_6443_(LivingEntity.class, box,
                e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
                Vec3 at = StyleCombat.middle(body);
                double along = Math.max(0.0, Math.min(front, at.m_82546_(from).m_82526_(dir)));
                if (at.m_82554_(from.m_82549_(dir.m_82490_(along))) <= MaserRules.REACH + body.m_20205_() * 0.5) {
                    if (MaguMoves.hurt(player, body, MaserRules.HURT)) {
                        body.m_20254_(MaserRules.BURN);
                    }
                }
            }
        }
        if (front >= move.reach - 1.0E-6) {
            if (!move.struck) {
                move.struck = true;
                // the impact: a great explosion where it first strikes (the Conqueror's lightning thrown out of it: POINT ONE)
                UoMoves.explode(player, level, end, dir, MaserRules.IMPACT, MaserRules.IMPACT_HURT, 4, MaserRules.IMPACT_KNOCK);
                if (block && PieceConfig.get(PieceConfig.TERRAIN, true)) {
                    Craters.open(level, player, end, MaserRules.IMPACT * 0.55);
                }
                com.hexhaki.fx.Impact.quake(level, end, MaserRules.IMPACT * 4.0 + 16.0, 0.8F, 24);
                SoruMoves.fx(player, SoruMoves.MASER, move.id, end, dir, SoruMoves.MASER_IMPACT, MaserRules.IMPACT, 0);
                ItoMoves.sound(player, end, UoSounds.BLAST, 4.0F, 0.85F);
            } else if (f % MaserRules.SPLASH_EVERY == 0) {
                UoMoves.explode(player, level, end, dir, MaserRules.SPLASH, MaserRules.SPLASH_HURT, 3, 0.8);
                SoruMoves.fx(player, SoruMoves.MASER, move.id, end, dir, SoruMoves.MASER_IMPACT, MaserRules.SPLASH, 0);
            }
        }
    }

    /** Broken off (his blade put away, death, the powers off): the homies calm at once, every client stops drawing it. */
    static void cut(ServerPlayer player, SoruMoves.State s, Maser move) {
        s.move = null;
        SoruMoves.rage(player, s, true, false);
        SoruMoves.rage(player, s, false, false);
        FruitUtil.animate(player, "__clear__", 2);
        forgotten(player, move);
    }

    /** SoruMoves.forget: the move dropped with everything else. */
    static void forgotten(ServerPlayer player, Maser move) {
        SoruMoves.fx(player, SoruMoves.MASER, move.id, player.m_20182_(), Vec3.f_82478_, SoruMoves.MASER_END, move.from, 0);
    }
}
