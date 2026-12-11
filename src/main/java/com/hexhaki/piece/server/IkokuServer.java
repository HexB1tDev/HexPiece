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

import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.sword.KatanaItem;
import com.hexhaki.piece.sword.NapoleonItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 5.3.5, C: Ikoku Sovereignty (the owner's spec: "Napoleon transforms into his weapon form, and the player performs a powerful forward
 * slash, releasing an enormous travelling shockwave ... Pierces multiple enemies ... Strong wind pressure. Screen shake. Returns Napoleon
 * to his previous state after execution"). Napoleon is called into the right hand wherever he is (off the head, out of the pack, a hat in
 * the hand) and his blade snaps out, or he is already the blade there; the swing (soru_ikoku) lets a great crescent of pressure go at
 * {@link IkokuRules#LAUNCH} that flies along the flat look, cutting through everyone it meets (each once: hurt, thrown along its way) and
 * pushing everyone beside it out of its way, the ground shaking under the swing; then his blade goes back into his crown and he hops back
 * where he was (or, already the blade, stays it). The item never moves: every client draws him so through the move (client/soru/IkokuFx,
 * client/sword/SwordLayer), so nothing can be duplicated or lost by it. With the Conqueror's Haki and Ryou on, the Conqueror's lightning
 * tears off the blade as it goes and along the shockwave as it flies (POINT ONE). Clients: S2CUoFx {@link SoruMoves#IKOKU}.
 */
final class IkokuServer {
    private static int serial;

    private IkokuServer() {
    }

    /** The move under way (SoruMoves.State.move): since when, where Napoleon was, its id; the shockwave gone; the arm let down. */
    static final class Ikoku {
        final long born;
        final int from;
        final int id;
        boolean launched;
        boolean down;

        Ikoku(long born, int from, int id) {
            this.born = born;
            this.from = from;
            this.id = id;
        }
    }

    /** C pressed (SoruMoves.press). */
    static void press(ServerPlayer player) {
        if (!NapoleonServer.eater(player) || !player.m_6084_() || player.m_5833_() || Powers.off(player) || FruitServer.inSea(player)
            || player.m_20159_()) {
            return;
        }
        SoruMoves.State s = SoruMoves.state(player);
        if (s.move != null || s.ride != null || NapoleonServer.turning(player) || SwordServer.fighting(player)
            || !ItoMoves.ready(player, SoruKit.IKOKU)) {
            return; // the owner: "Never interrupt an active Devil Fruit ability"
        }
        int slot = NapoleonServer.find(player);
        if (slot < 0) {
            NapoleonServer.say(player, "Napoleon is not with you: press X to call him");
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
                NapoleonServer.say(player, "Your hand holds another blade");
                return; // never two blades in one hand
            }
            from = slot == 39 && form == NapoleonRules.HAT ? IkokuRules.FROM_HEAD : IkokuRules.FROM_PACK;
        }
        long now = SoruMoves.now(player);
        int id = ++serial & 0x3FFFFFFF;
        Ikoku move = new Ikoku(now, from, id);
        SoruMoves.begin(player, s, move);
        ItoMoves.cool(player, SoruKit.IKOKU, IkokuRules.COOL);
        ItoMoves.animate(player, "soru_ikoku");
        SoruMoves.fx(player, SoruMoves.IKOKU, id, player.m_20182_(), new Vec3(NapoleonItem.dye(napoleon), 0.0, 0.0), SoruMoves.IKOKU_START,
            from, IkokuRules.end(from));
        if (from != IkokuRules.FROM_BLADE) {
            // his snap as his blade shoots out of his crown (the X's own), the moment's one sound until the slash
            ItoMoves.later(player, IkokuRules.FLY + 1, () -> ItoMoves.sound(player, player.m_146892_(),
                com.hexhaki.piece.soru.SoruSounds.NAPOLEON_SNAP, 1.0F, 1.1F));
        }
    }

    /** One tick of the move. */
    static void tick(ServerPlayer player, SoruMoves.State s, Ikoku move, long now) {
        long t = now - move.born;
        if (move.from == IkokuRules.FROM_BLADE) {
            ItemStack held = player.m_21205_();
            if (!(NapoleonItem.is(held) && NapoleonItem.form(held) == NapoleonRules.BLADE)) {
                cut(player, s, move); // his blade put away mid-swing
                return;
            }
        }
        if (t <= IkokuRules.LAUNCH + 4) {
            // planted: a great swing, not a dash
            Vec3 v = player.m_20184_();
            player.m_20256_(new Vec3(v.f_82479_ * 0.4, Math.min(v.f_82480_, 0.0), v.f_82481_ * 0.4));
            player.f_19864_ = true;
        }
        if (!move.launched && t >= IkokuRules.LAUNCH) {
            move.launched = true;
            launch(player, move);
        }
        if (!move.down && move.from != IkokuRules.FROM_BLADE && t >= IkokuRules.BACK) {
            // the slash done and his blade going in (his sheathing, the X's own): the arm comes down as he hops back
            move.down = true;
            FruitUtil.animate(player, "__clear__", IkokuRules.ARM_DOWN);
            ItoMoves.sound(player, player.m_146892_(), com.hexhaki.piece.soru.SoruSounds.NAPOLEON_SHEATHE, 0.9F, 1.1F);
        }
        if (t >= IkokuRules.end(move.from)) {
            s.move = null;
            if (!move.down) {
                FruitUtil.animate(player, "__clear__", 1); // the clip ends on the Kanabo's stance, the stance under it takes over
            }
            if (move.from == IkokuRules.FROM_HEAD) {
                ItoMoves.sound(player, player.m_146892_(), com.hexhaki.piece.soru.SoruSounds.NAPOLEON_ON, 0.8F, 1.0F);
            }
        }
    }

    /** Broken off (his blade put away, death, the powers off): every client stops drawing him in the hand at once. */
    static void cut(ServerPlayer player, SoruMoves.State s, Ikoku move) {
        s.move = null;
        FruitUtil.animate(player, "__clear__", 2);
        SoruMoves.fx(player, SoruMoves.IKOKU, move.id, player.m_20182_(), Vec3.f_82478_, SoruMoves.IKOKU_END, move.from, 0);
    }

    /** SoruMoves.forget: the move dropped with everything else. */
    static void forgotten(ServerPlayer player, Ikoku move) {
        SoruMoves.fx(player, SoruMoves.IKOKU, move.id, player.m_20182_(), Vec3.f_82478_, SoruMoves.IKOKU_END, move.from, 0);
    }

    /** The slash let go: the shockwave, the ground shaking, the sound, the Conqueror's lightning off the blade. */
    static void launch(ServerPlayer player, Ikoku move) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Vec3 look = StyleCombat.facing(player);
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        flat = flat.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.m_82541_();
        Vec3 from = player.m_20182_().m_82520_(0.0, IkokuRules.HEIGHT, 0.0).m_82549_(flat.m_82490_(IkokuRules.AHEAD));
        float damage = ItoMoves.coated(player) ? IkokuRules.HURT * 1.25F : IkokuRules.HURT;
        UoMoves.live(new Wave(player, level, move.id, from, flat, damage));
        SoruMoves.fx(player, SoruMoves.IKOKU, move.id, from, flat, SoruMoves.IKOKU_WAVE, IkokuRules.WIDTH, IkokuRules.LIFE);
        // the owner's own heavy Kanabo swing, deeper: the moment's one sound (his snap was the one before it)
        PieceSounds.playAt(player, from.f_82479_, from.f_82480_, from.f_82481_, com.hexhaki.piece.sword.SwordSounds.MACE_SWING_HEAVY, 3.0F,
            0.72F);
        com.hexhaki.fx.Impact.quake(level, player.m_20182_(), 22.0, 0.55F, 14);
        ConquerorAura.mixed(player, from.m_82549_(flat.m_82490_(-0.6)), 3.0, 6, -1.0, false, 1.1);
    }

    /** Whether the shockwave's middle cannot go on into {@code at}: a block with a body there, or not loaded. */
    static boolean blocked(ServerLevel level, Vec3 at) {
        BlockPos pos = BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_);
        if (!level.m_46749_(pos)) {
            return true;
        }
        BlockState state = level.m_8055_(pos);
        return !state.m_60795_() && !state.m_60812_(level, pos).m_83281_();
    }

    /** The shockwave flying: its middle, its way, whom it has cut; stopped by a wall at (its age then; -1 not). */
    static final class Wave implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final int id;
        final Vec3 dir;
        final Vec3 side;
        final float damage;
        final Set<Integer> cut = new HashSet<>();
        final Set<Integer> blown = new HashSet<>();
        Vec3 middle;
        int age;

        Wave(ServerPlayer user, ServerLevel level, int id, Vec3 middle, Vec3 dir, float damage) {
            this.user = user;
            this.level = level;
            this.id = id;
            this.middle = middle;
            this.dir = dir;
            this.side = new Vec3(-dir.f_82481_, 0.0, dir.f_82479_);
            this.damage = damage;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            this.age++;
            if (!this.user.m_6084_() || this.user.m_213877_() || this.user.m_9236_() != this.level) {
                SoruMoves.fx(this.user, SoruMoves.IKOKU, this.id, this.middle, this.dir, SoruMoves.IKOKU_STOP, 0, 0);
                return true;
            }
            // two half-steps: nothing slips between its ticks
            for (int k = 0; k < 2; k++) {
                Vec3 next = this.middle.m_82549_(this.dir.m_82490_(IkokuRules.SPEED * 0.5));
                if (blocked(this.level, next)) {
                    SoruMoves.fx(this.user, SoruMoves.IKOKU, this.id, this.middle, this.dir, SoruMoves.IKOKU_STOP, 0, 0);
                    ItoMoves.sound(this.user, this.middle, com.hexhaki.piece.dragon.UoSounds.BLAST, 1.2F, 1.4F);
                    return true;
                }
                this.middle = next;
                sweep();
            }
            if (this.age % 3 == 0) {
                // POINT ONE: the Conqueror's lightning crackling along it as it flies (with Ryou and the Conqueror's Haki on)
                ConquerorAura.mixed(this.user, this.middle, IkokuRules.WIDTH * 0.4, 2, -IkokuRules.HEIGHT, false, 0.9);
            }
            return this.age >= IkokuRules.LIFE;
        }

        /** Everyone in its crescent cut (once each) and thrown along; everyone just beside it pushed out of its way. */
        void sweep() {
            double half = IkokuRules.WIDTH * 0.5;
            // 5.4.0: its crescent through each hull it meets, once
            ShipStrikes.wall(this.user, this.middle.m_82549_(this.side.m_82490_(-half)), this.middle.m_82549_(this.side.m_82490_(half)),
                this.middle.f_82480_ - IkokuRules.TALL * 0.5, this.middle.f_82480_ + IkokuRules.TALL * 0.5, IkokuRules.DEPTH * 0.5 + 0.4,
                this.damage, this.cut);
            double reach = half + IkokuRules.WIND + IkokuRules.BOW + IkokuRules.DEPTH;
            double tall = IkokuRules.TALL + 1.0;
            Vec3 m = this.middle;
            AABB box = new AABB(m.f_82479_ - reach, m.f_82480_ - tall, m.f_82481_ - reach, m.f_82479_ + reach, m.f_82480_ + tall,
                m.f_82481_ + reach);
            for (LivingEntity body : this.level.m_6443_(LivingEntity.class, box,
                e -> e != this.user && e.m_6084_() && !e.m_5833_() && com.hexhaki.fruit.FruitUtil.foe(this.user, e))) {
                Vec3 at = StyleCombat.middle(body);
                Vec3 rel = at.m_82546_(this.middle);
                double across = rel.m_82526_(this.side);
                double u = Math.max(-1.0, Math.min(1.0, across / half));
                double along = rel.m_82526_(this.dir) + IkokuRules.bow(u);
                double up = rel.f_82480_;
                double girth = body.m_20205_() * 0.5;
                boolean inside = Math.abs(across) <= half + girth && Math.abs(along) <= IkokuRules.DEPTH * 0.5 + girth + 0.4
                    && Math.abs(up) <= IkokuRules.tall(u) * 0.5 + body.m_20206_() * 0.5;
                if (inside) {
                    if (this.cut.add(body.m_19879_())) {
                        MaguMoves.hurt(this.user, body, this.damage);
                        Vec3 v = body.m_20184_();
                        body.m_20334_(v.f_82479_ * 0.2 + this.dir.f_82479_ * IkokuRules.THROW, IkokuRules.LIFT,
                            v.f_82481_ * 0.2 + this.dir.f_82481_ * IkokuRules.THROW);
                        body.f_19864_ = true;
                        SoruMoves.fx(this.user, SoruMoves.IKOKU, this.id, at, this.dir, SoruMoves.IKOKU_HIT, body.m_20206_(), 0);
                    }
                } else if (Math.abs(along) <= IkokuRules.DEPTH + 1.0 && Math.abs(across) <= half + IkokuRules.WIND
                    && !this.cut.contains(body.m_19879_()) && this.blown.add(body.m_19879_())) {
                    // its wind (once each): out of its way to the side it is on, and along with it a little
                    double out = Math.signum(across == 0.0 ? 1.0 : across) * IkokuRules.WIND_PUSH;
                    body.m_20256_(body.m_20184_().m_82520_(this.side.f_82479_ * out + this.dir.f_82479_ * 0.25, 0.08,
                        this.side.f_82481_ * out + this.dir.f_82481_ * 0.25));
                    body.f_19864_ = true;
                }
            }
        }
    }
}
