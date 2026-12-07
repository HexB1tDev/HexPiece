package com.hexhaki.piece.server;

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.OwnerSounds;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.soru.ConquestRules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 5.3.4, Conquest of the Sea (the owner: "the right click of Napoleon upon unlocking Conqueror's Haki and Rio should become Conquest of
 * the Sea, the move that she did with Kaido. Becomes like a horizontal tornado, like that pushes and drags everything along with it and
 * explodes at the end, like a really thick, like mass of energy with lightning of the conquerors like crackling all along it. It's a slow
 * move that is a huge blast, causes knockback and just an explosion at the end"): Napoleon's right click let go with Armament Haki, Ryou
 * and the Conqueror's Haki awakened (SwordServer.release). The swing (sword_conquest, {@link ConquestRules#SWING} ticks, the feet
 * planted) plays the owner's own let-go recording as it starts and lets the tornado go at {@link ConquestRules#LAUNCH}: it rolls along
 * the flat look, slow, dragging every foe it passes into it (pulled to its axis, spun round it, carried along) and hurting them every
 * {@link ConquestRules#HURT_EVERY} ticks, the Conqueror's lightning crackling all along it (drawn by every client, the player's will's
 * colour); at the end of its run, or {@link ConquestRules#GRIND} ticks after a wall stops it, it bursts: a huge explosion with
 * knockback, the Conqueror's lightning thrown outward from it (POINT ONE: UoMoves.explode, ConquerorAura.exploded) and up into the sky,
 * a crater (grown back 30 s later, the world's mobGriefing obeyed) and the owner's explosion. Its cooldown is the Haki slash's.
 * Clients: S2CUoFx {@link SoruMoves#CONQUEST} (client/soru/SoruFx, soru/ConquestMesh).
 */
final class ConquestServer {
    private static int serial;

    private ConquestServer() {
    }

    /** One tick of the swing ({@code tick} from the let-go): the recording at once, the feet planted, the tornado let go at its tick. */
    static void swing(ServerPlayer player, SwordServer.State state, int tick) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Vec3 look = StyleCombat.facing(player);
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        flat = flat.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.m_82541_();
        if (tick == 0) {
            // the owner's own let-go (its sounds.json volume a quarter, sent up to 4 times as loud: heard as far as Thunder Bagua)
            Vec3 at = player.m_20182_().m_82520_(0.0, 1.2, 0.0);
            PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, OwnerSounds.CONQUEST, 4.0F, 1.0F);
        }
        if (tick <= ConquestRules.LAUNCH + 6) {
            // planted: a great swing, not a dash
            Vec3 v = player.m_20184_();
            player.m_20256_(new Vec3(v.f_82479_ * 0.3, Math.min(0.0, v.f_82480_), v.f_82481_ * 0.3));
            player.f_19864_ = true;
        }
        if (tick == ConquestRules.LAUNCH) {
            launch(player, level, state, flat);
        }
    }

    static void launch(ServerPlayer player, ServerLevel level, SwordServer.State state, Vec3 flat) {
        double charge = state.releaseCharge;
        double radius = ConquestRules.radius(charge);
        Vec3 head = player.m_20182_().m_82520_(0.0, ConquestRules.height(radius), 0.0).m_82549_(flat.m_82490_(ConquestRules.AHEAD));
        float scale = SwordServer.edge(state) * PieceRules.masteryDamage(SwordServer.mastery(player));
        int id = ++serial & 0x3FFFFFFF;
        Tornado tornado = new Tornado(player, level, id, head, flat, radius, charge, scale);
        UoMoves.live(tornado);
        SoruMoves.fx(player, SoruMoves.CONQUEST, id, head, flat, SoruMoves.CONQUEST_GO, radius, ConquestRules.LIFE);
        // the Conqueror's lightning off the blade as it goes (the let-go's recording is the moment's one sound)
        ConquerorAura.bolts(player, head.m_82549_(flat.m_82490_(-ConquestRules.AHEAD * 0.6)), 2.5 + charge, 5 + (int) (4 * charge), -1.5, 1.2);
    }

    /** Whether the head cannot go on into {@code at}: a block with a body there. */
    static boolean blocked(ServerLevel level, Vec3 at) {
        BlockPos pos = BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_);
        if (!level.m_46749_(pos)) {
            return true; // never into what is not loaded
        }
        BlockState state = level.m_8055_(pos);
        return !state.m_60795_() && !state.m_60812_(level, pos).m_83281_();
    }

    /** The tornado rolling along: its head, its way, size, hold, damage scale; whom it has caught; stopped by a wall at (age, -1 not). */
    static final class Tornado implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final int id;
        final Vec3 dir;
        final double radius;
        final double charge;
        final float scale;
        final List<LivingEntity> caught = new ArrayList<>();
        Vec3 head;
        int age;
        int stoppedAt = -1;

        Tornado(ServerPlayer user, ServerLevel level, int id, Vec3 head, Vec3 dir, double radius, double charge, float scale) {
            this.user = user;
            this.level = level;
            this.id = id;
            this.head = head;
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
                SoruMoves.fx(this.user, SoruMoves.CONQUEST, this.id, this.head, this.dir, SoruMoves.CONQUEST_END, this.radius, 0);
                return true;
            }
            if (this.stoppedAt < 0) {
                Vec3 next = this.head.m_82549_(this.dir.m_82490_(ConquestRules.SPEED));
                if (blocked(this.level, next.m_82549_(this.dir.m_82490_(this.radius * 0.35)))) {
                    this.stoppedAt = this.age;
                    SoruMoves.fx(this.user, SoruMoves.CONQUEST, this.id, this.head, this.dir, SoruMoves.CONQUEST_STOP, this.radius,
                        ConquestRules.GRIND);
                } else {
                    this.head = next;
                }
            }
            drag();
            if (this.age >= ConquestRules.LIFE || this.stoppedAt >= 0 && this.age - this.stoppedAt >= ConquestRules.GRIND) {
                burst();
                return true;
            }
            return false;
        }

        /** Every foe in it: pulled to its axis, spun round it and carried along, hurt every few ticks. */
        void drag() {
            double length = ConquestRules.LENGTH * this.radius;
            Vec3 tail = this.head.m_82549_(this.dir.m_82490_(-length));
            double reach = this.radius + 1.0;
            AABB box = UoMoves.box(this.head, tail).m_82400_(reach);
            DamageSource source = StyleCombat.of(this.user);
            Vec3 carry = this.dir.m_82490_(this.stoppedAt >= 0 ? 0.0 : ConquestRules.SPEED * ConquestRules.CARRY);
            for (LivingEntity body : this.level.m_6443_(LivingEntity.class, box,
                e -> e != this.user && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(this.user, e))) {
                Vec3 middle = StyleCombat.middle(body);
                Vec3 rel = middle.m_82546_(tail);
                double along = Math.max(0.0, Math.min(length, rel.m_82526_(this.dir)));
                // wide at the head, narrowing to the tail (as it is drawn)
                double girth = this.radius * (0.45 + 0.55 * along / length) + 0.6 + body.m_20205_() * 0.5;
                Vec3 radial = middle.m_82546_(tail.m_82549_(this.dir.m_82490_(along)));
                double r = radial.m_82553_();
                if (r > girth || rel.m_82526_(this.dir) > length + 1.0) {
                    continue;
                }
                if (!this.caught.contains(body)) {
                    this.caught.add(body);
                }
                Vec3 out = r < 1.0E-3 ? new Vec3(0.0, 1.0, 0.0) : radial.m_82490_(1.0 / r);
                Vec3 round = this.dir.m_82537_(out);
                round = round.m_82553_() < 1.0E-6 ? Vec3.f_82478_ : round.m_82541_();
                // to a ring inside it (not crushed onto the axis), round it, along with it
                double ring = this.radius * 0.35;
                Vec3 v = out.m_82490_((ring - r) * ConquestRules.PULL).m_82549_(round.m_82490_(ConquestRules.SPIN)).m_82549_(carry);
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

        /** The burst: the explosion and its knockback, the Conqueror's lightning out of it and up, the crater, the boom. */
        void burst() {
            Vec3 at = this.head;
            double blast = ConquestRules.blast(this.charge);
            // UoMoves.explode throws the Conqueror's lightning outward from the explosion (ConquerorAura.exploded: POINT ONE)
            UoMoves.explode(this.user, this.level, at, this.dir, blast, ConquestRules.blastHurt(this.charge) * this.scale, 0,
                ConquestRules.knock(this.charge));
            ConquerorAura.bolts(this.user, at, blast * 0.9, 12 + (int) (4 * this.charge), -ConquestRules.height(this.radius), 1.4);
            ConquerorAura.sky(this.user, at, 5 + (int) Math.round(3 * this.charge), 1.3);
            for (LivingEntity body : this.caught) {
                // the ones it carried, out of the blast's reach: flung on along its way
                if (body.m_6084_() && StyleCombat.middle(body).m_82554_(at) > blast + body.m_20205_() * 0.5) {
                    body.m_20334_(this.dir.f_82479_ * 1.3, 0.6, this.dir.f_82481_ * 1.3);
                    body.f_19864_ = true;
                }
            }
            if (PieceConfig.get(PieceConfig.TERRAIN, true)) {
                Vec3 ground = MaguMoves.ground(this.level, at, 0.5, 6.0);
                Craters.open(this.level, this.user, ground != null ? ground : at, blast * 0.55);
            }
            com.hexhaki.fx.Impact.quake(this.level, at, blast * 4.0 + 16.0, 0.85F, 28);
            SoruMoves.fx(this.user, SoruMoves.CONQUEST, this.id, at, this.dir, SoruMoves.CONQUEST_BLAST, blast, 0);
            PieceSounds.playAt(this.user, at.f_82479_, at.f_82480_, at.f_82481_, UoSounds.BLAST, 4.0F, 0.8F);
        }
    }
}
