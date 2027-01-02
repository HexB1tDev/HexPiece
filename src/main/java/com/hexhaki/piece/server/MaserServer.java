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
 * M, Maser Cannon (soru/MaserRules): the three special homies' ultimate. Three souls; Napoleon called into the hand as for Ikoku Sovereignty (wherever
 * he is; the item never moves: client/soru/IkokuFx draws him) and pointed straight ahead, level, in both hands (soru_maser); Prometheus and Zeus, both
 * enraged, float on either side of his blade and blast their fire and lightning into it, the feet planted; then the beam leaves the front of his blade: a
 * needle that is there at once, as far as it goes, and a moment later swells into a beam that hurts and burns everyone along it, tears out the land in
 * its way, blows up where it strikes and bores on through it, and dies in the greatest blast of all. Its aim is the look's as it leaves and never turns
 * again; whoever fires it can neither move nor look about until it is over (client/dragon/AimLock). Then the homies are calm and home at once, and
 * Napoleon goes back to what he was. Clients: S2CUoFx {@link SoruMoves#MASER} (client/soru/MaserFx).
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
        /** The front of his blade and the beam's way from it, as it swells fixed for good; how far it strikes, and how far out the land is torn. */
        Vec3 origin;
        Vec3 way;
        double reach;
        double torn = MaserRules.TEAR_FROM;
        boolean pricked;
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

    /** Where Napoleon's blade held out is ({@code u} 0 its foot, 1 the front of its curve): as soru_maser holds him, along the look. */
    static Vec3 blade(ServerPlayer player, double u) {
        Vec3 eye = player.m_146892_();
        double[] out = new double[3];
        MaserRules.blade(eye.f_82479_, eye.f_82480_, eye.f_82481_, player.m_146908_(), u, out);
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
            // aimed freely while it charges: the beam leaves where the look is at the let-go
            move.yaw = player.m_146908_();
            move.pitch = player.m_146909_();
            voices(player, move, (int) t);
        }
        if (t < fireEnd) {
            // planted while it charges, held where it is while it pours, his blade along the look
            Vec3 v = player.m_20184_();
            player.m_20256_(t < MaserRules.CHARGE ? new Vec3(0.0, Math.min(v.f_82480_, 0.0), 0.0) : Vec3.f_82478_);
            player.f_19864_ = true;
            player.f_20883_ = player.f_20885_;
        }
        if (t >= MaserRules.CHARGE && t < fireEnd) {
            pour(player, level, move, (int) (t - MaserRules.CHARGE));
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

    /** What is heard as the two blast him: Prometheus's fire, Zeus's lightning. */
    static void voices(ServerPlayer player, Maser move, int t) {
        Vec3 at = blade(player, 0.5);
        if (t == MaserRules.GATHER + 2) {
            ItoMoves.sound(player, at, SoruSounds.NAPOLEON_GROWL, 1.6F, 0.8F);
        }
        if (t == MaserRules.POURED) {
            ItoMoves.sound(player, at, UoSounds.FLAME_START, 2.0F, 1.0F);
            ItoMoves.sound(player, at, SoruSounds.BLITZ, 1.6F, 1.1F);
        }
        if (t > MaserRules.POURED && t < MaserRules.BREATH) {
            if ((t - MaserRules.POURED) % 7 == 0) {
                ItoMoves.sound(player, at, SoruSounds.BOLT, 1.2F, 0.9F + 0.6F * (float) MaserRules.charge(t));
            }
            if ((t - MaserRules.POURED) % 12 == 4) {
                ItoMoves.sound(player, at, SoruSounds.BEAM_LOOP, 2.0F, 0.9F + 0.5F * (float) MaserRules.charge(t));
            }
        }
    }

    /** The needle's aim: off the front of his blade onto what the look is on, the first foe on it, else the first block. */
    static void aim(ServerPlayer player, ServerLevel level, Maser move) {
        // the client holds the look from the let-go; the server has it a few ticks later
        move.yaw = (float) MaserRules.follow(move.yaw, player.m_146908_());
        move.pitch = (float) Math.max(-89.0, Math.min(89.0, MaserRules.follow(move.pitch, player.m_146909_())));
        Vec3 eye = player.m_146892_();
        Vec3 look = way(move);
        BlockHitResult seen = Hulls.clip(level, eye, eye.m_82549_(look.m_82490_(MaserRules.RANGE)), player);
        double meet = seen.m_6662_() == HitResult.Type.BLOCK ? seen.m_82450_().m_82554_(eye) : MaserRules.RANGE;
        Vec3 sight = eye.m_82549_(look.m_82490_(meet));
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(eye, sight).m_82400_(1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            java.util.Optional<Vec3> on = body.m_20191_().m_82400_(MaserRules.ON).m_82371_(eye, sight);
            if (on.isPresent()) {
                meet = Math.min(meet, on.get().m_82554_(eye));
            }
        }
        move.origin = blade(player, 1.0);
        move.way = look;
        if (Hulls.clip(level, eye, move.origin, player).m_6662_() == HitResult.Type.BLOCK) {
            move.origin = eye; // his blade in a wall: struck from the eye
        } else {
            move.way = eye.m_82549_(look.m_82490_(Math.max(MaserRules.NEAREST, meet))).m_82546_(move.origin).m_82541_();
        }
    }

    /** One tick of the beam, {@code f} ticks after it left. */
    static void pour(ServerPlayer player, ServerLevel level, Maser move, int f) {
        if (!MaserRules.swollen(f) || move.origin == null) {
            aim(player, level, move);
        }
        boolean swollen = MaserRules.swollen(f);
        Vec3 from = move.origin;
        Vec3 dir = move.way;
        Vec3 far = com.hexhaki.piece.Loaded.reach(level, from, from.m_82549_(dir.m_82490_(MaserRules.RANGE)));
        BlockHitResult hit = Hulls.clip(level, from, far, player);
        boolean block = hit.m_6662_() == HitResult.Type.BLOCK;
        move.reach = Math.max(0.5, (block ? hit.m_82450_() : far).m_82554_(from));
        double front = MaserRules.front(swollen ? f - MaserRules.NEEDLE + 1 : f + 1, move.reach);
        double seen = MaserRules.front(f + 1, move.reach);
        Vec3 end = from.m_82549_(dir.m_82490_(front));
        if (f == 0) {
            // the needle
            ItoMoves.sound(player, from, SoruSounds.BOLT, 3.0F, 1.9F);
            ItoMoves.sound(player, from, SoruSounds.NAPOLEON_SNAP, 2.0F, 1.5F);
        }
        if (f == MaserRules.NEEDLE) {
            // it swells
            ItoMoves.sound(player, from, UoSounds.BLAST, 4.0F, 1.0F);
            ItoMoves.sound(player, from, UoSounds.BEAM, 4.0F, 0.7F);
            ItoMoves.sound(player, from, SoruSounds.BLITZ, 3.0F, 0.7F);
            com.hexhaki.fx.Impact.quake(level, player.m_20182_(), 40.0, 0.9F, MaserRules.FIRE - MaserRules.NEEDLE);
        }
        if (f % 2 == 0 || f == MaserRules.NEEDLE) {
            // every client draws it from the point it is told, along the way it is told, as far as it strikes
            SoruMoves.fx(player, SoruMoves.MASER, move.id, from, dir, SoruMoves.MASER_BEAM, move.reach, f);
        }
        if (f % MaserRules.HURT_EVERY == (swollen ? MaserRules.NEEDLE % MaserRules.HURT_EVERY : 0)) {
            hurt(player, level, from, dir, swollen ? front : seen, f, swollen);
        }
        boolean terrain = PieceConfig.get(PieceConfig.TERRAIN, true);
        if (!swollen) {
            if (!move.pricked && block && seen >= move.reach - 1.0E-6) {
                move.pricked = true;
                SoruMoves.fx(player, SoruMoves.MASER, move.id, from.m_82549_(dir.m_82490_(seen)), dir, SoruMoves.MASER_IMPACT, 1.2, 0);
            }
            return;
        }
        if (terrain) {
            tear(player, level, move, front);
        }
        if (!block || front < move.reach - 1.0E-6) {
            return; // on its way, or out over nothing
        }
        if (!move.struck) {
            // where it first strikes swollen (the Conqueror's lightning thrown out of every blast: UoMoves.explode)
            move.struck = true;
            blast(player, level, move, end, MaserRules.IMPACT, MaserRules.IMPACT_HURT, 6, MaserRules.IMPACT_KNOCK);
            if (terrain) {
                Craters.open(level, player, end, MaserRules.IMPACT * 0.6);
            }
            com.hexhaki.fx.Impact.quake(level, end, MaserRules.IMPACT * 4.0 + 20.0, 1.0F, 24);
            ItoMoves.sound(player, end, UoSounds.BLAST, 4.0F, 0.85F);
        } else if (f == MaserRules.FIRE - 1) {
            // the last and greatest
            blast(player, level, move, end, MaserRules.LAST, MaserRules.LAST_HURT, 8, MaserRules.LAST_KNOCK);
            if (terrain) {
                Craters.open(level, player, end, MaserRules.LAST * 0.75);
            }
            com.hexhaki.fx.Impact.quake(level, end, MaserRules.LAST * 4.0 + 24.0, 1.0F, 34);
            ItoMoves.sound(player, end, UoSounds.BLAST, 5.0F, 0.65F);
        } else {
            if (terrain && f % MaserRules.BORE_EVERY == 0) {
                Craters.open(level, player, end.m_82549_(dir.m_82490_(MaserRules.BORE_IN)), MaserRules.BORE);
            }
            if (f % MaserRules.SPLASH_EVERY == 0) {
                blast(player, level, move, end, MaserRules.SPLASH, MaserRules.SPLASH_HURT, 4, 1.0);
            }
        }
    }

    private static void blast(ServerPlayer player, ServerLevel level, Maser move, Vec3 at, double radius, float damage, int fire, double knock) {
        UoMoves.explode(player, level, at, move.way, radius, damage, fire, knock);
        SoruMoves.fx(player, SoruMoves.MASER, move.id, at, move.way, SoruMoves.MASER_IMPACT, radius, 0);
    }

    /** Everyone along it as far as {@code front}, hurt and set alight: it pierces them all. */
    private static void hurt(ServerPlayer player, ServerLevel level, Vec3 from, Vec3 dir, double front, int f, boolean swollen) {
        Vec3 end = from.m_82549_(dir.m_82490_(front));
        double widest = swollen ? MaserRules.REACH : MaserRules.PRICK;
        float damage = swollen ? MaserRules.HURT : MaserRules.PRICK_HURT;
        ShipStrikes.line(player, from, end, widest, damage); // through every hull on it
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(from, end).m_82400_(widest + 1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            Vec3 at = StyleCombat.middle(body);
            double along = Math.max(0.0, Math.min(front, at.m_82546_(from).m_82526_(dir)));
            double wide = swollen ? Math.max(1.0, Math.min(widest, MaserRules.radius(MaserRules.NEEDLE + 12.0, along) + 0.2)) : widest;
            if (at.m_82554_(from.m_82549_(dir.m_82490_(along))) <= wide + body.m_20205_() * 0.5 && MaguMoves.hurt(player, body, damage)) {
                body.m_20254_(MaserRules.BURN);
            }
        }
    }

    /** The land it passes through torn out of its way, as far as it has run ({@code front}). */
    private static void tear(ServerPlayer player, ServerLevel level, Maser move, double front) {
        for (int k = 0; k < MaserRules.TEAR_MOST && move.torn < Math.min(front, move.reach); k++) {
            Vec3 at = move.origin.m_82549_(move.way.m_82490_(move.torn));
            double wide = Math.min(MaserRules.TEAR, MaserRules.radius(MaserRules.NEEDLE + 12.0, move.torn));
            if (land(level, at, wide)) {
                Craters.open(level, player, at, wide);
            }
            move.torn += MaserRules.TEAR_STEP;
        }
    }

    /** Whether there is land within {@code wide} of {@code at}, under, over or beside it. */
    private static boolean land(ServerLevel level, Vec3 at, double wide) {
        double w = wide * 0.85;
        for (double[] o : new double[][] {{0, -w, 0}, {0, 0, 0}, {w, 0, 0}, {-w, 0, 0}, {0, 0, w}, {0, 0, -w}, {0, w, 0}}) {
            net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.m_274561_(at.f_82479_ + o[0], at.f_82480_ + o[1], at.f_82481_ + o[2]);
            if (com.hexhaki.piece.Loaded.at(level, pos) && !level.m_8055_(pos).m_60795_()) {
                return true;
            }
        }
        return false;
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
