package com.hexhaki.piece.npc;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 4.2.4 (the owner: "Add this new mob into our oceans, only 1 spawns at a time name is hexhaki:lordofthecoast, all mobs openly avoid
 * it, fish, squids, guardians, etc, they have 750 HP and each bite deals 15 hearts, they only attack in water or people close to it,
 * they never get stunned but can be spooked by strong conquerors haki and swim off, they are big and thick at least 15 blocks of
 * length, size van vary and colors too"): the Lord of the Coast, the owner's sea king (their model and their five animations:
 * lord/LordModel, LordAnims, LordPose; drawn by client/npc/LordRenderer).
 * <ul>
 *   <li>It swims itself through the water (steering its own motion, as the Itsumade's flight does): roaming, hunting, fleeing; it stops
 *       at the water's edge and never swims up out of it; out of the water it falls as anything does. It never drowns.</li>
 *   <li>It goes after players and the sea's people (pirates, marines, townsfolk, children) within {@link LordRules#FOLLOW} who are in
 *       the water or within {@link LordRules#NEAR_WATER} blocks of it. The owner's bite, lunge and jump strike from the coil, so it hunts
 *       as a snake does: it swims in (the swim's S-wave), slows and coils when it is close ({@link #COIL_AT}), then lunges (the owner's
 *       lunge, a dash) or bites (the owner's bite): 15 hearts as the jaws close, where the mouth is in the pose; at someone just over
 *       the surface it breaches (the owner's jump).</li>
 *   <li>Every other mob near it swims away from it.</li>
 *   <li>Nothing stuns it (slowness, weakness and the original's forced Conqueror's stun are shrugged off each tick; server/HakiFalls never
 *       knocks it down); a Conqueror's Haki from a releaser of {@link LordRules#SPOOK_MASTERY} mastery or more spooks it ({@link #spook}):
 *       it turns and swims off, diving, and is gone.</li>
 *   <li>Its seed (synced) gives its size (1 to 1.5 times the owner's 18 blocks) and its colours (the owner's texture or a variant).</li>
 * </ul>
 * One at a time in the world: server/LordServer keeps the one there is and spawns another only when it is gone; alone for a minute (no
 * player within LONELY) it leaves.
 */
public class LordOfTheCoast extends PathfinderMob {
    static final EntityDataAccessor<Integer> SEED = SynchedEntityData.m_135353_(LordOfTheCoast.class, EntityDataSerializers.f_135028_);
    /** The one-shot playing (LordAnims.BITE, LUNGE, JUMP, or -1) and the game tick it began (low bits): every client plays it. */
    static final EntityDataAccessor<Integer> SHOT = SynchedEntityData.m_135353_(LordOfTheCoast.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SHOT_START = SynchedEntityData.m_135353_(LordOfTheCoast.class, EntityDataSerializers.f_135028_);
    static final String SAVED = "HexPieceLordSeed";
    /** It slows and coils within this far of its prey (blocks, times its size). */
    static final double COIL_AT = 7.0;
    /** The lunge's dash: from its tick DASH_FROM to the strike, this fast (blocks a tick, times its size). */
    static final int DASH_FROM = 6;
    static final double DASH = 0.45;
    /** The breach: its tick and its leap (blocks a tick up, and ahead). */
    static final int LEAP_AT = 8;
    static final double LEAP_UP = 1.05;
    static final double LEAP_AHEAD = 0.5;
    /** The jump's jaws close on what is over the water at this tick. */
    static final int JUMP_AT = 22;
    /** No player within this far for LONELY_TICKS: it leaves. */
    static final double LONELY = 128.0;
    static final int LONELY_TICKS = 1200;
    /** Ashore (out of the water, on the ground) this long: it goes back to the sea. */
    static final int STRANDED = 100;

    private boolean ready;
    private LivingEntity target;
    private int shot = -1;
    private long shotStart;
    private boolean struck;
    private long nextStrike;
    private long nextLook;
    private Vec3 roamTo;
    private long roamUntil;
    private Vec3 fleeFrom;
    private long fleeUntil = -1;
    private long lonelySince = -1;
    private long strandedSince = -1;
    private long nextSound;
    private LordPose pose;

    public LordOfTheCoast(EntityType<? extends LordOfTheCoast> type, Level level) {
        super(type, level);
        this.f_19811_ = true; // drawn whatever its box shows: the body reaches far past it
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, LordRules.HEALTH)
            .m_22268_(Attributes.f_22279_, LordRules.HUNT)
            .m_22268_(Attributes.f_22277_, LordRules.FOLLOW)
            .m_22268_(Attributes.f_22278_, 1.0)
            .m_22268_(Attributes.f_22284_, 6.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(SEED, 0);
        this.f_19804_.m_135372_(SHOT, -1);
        this.f_19804_.m_135372_(SHOT_START, 0);
    }

    // ------------------------------------------------------------------------------------------------------ who it is

    public int seed() {
        return this.f_19804_.m_135370_(SEED);
    }

    public double size() {
        return LordRules.size(seed());
    }

    public int variant() {
        return LordRules.variant(seed());
    }

    /** The one-shot every client plays (LordAnims.BITE, LUNGE, JUMP; -1 none) and when it began (the game tick's low bits). */
    public int shot() {
        return this.f_19804_.m_135370_(SHOT);
    }

    public int shotStart() {
        return this.f_19804_.m_135370_(SHOT_START);
    }

    /** Its seed (server/LordServer gives a new one its own; a saved one keeps its). */
    public void setup(int seed) {
        this.f_19804_.m_135381_(SEED, seed);
        this.getPersistentData().m_128405_(SAVED, seed);
        this.ready = true;
    }

    // ------------------------------------------------------------------------------------------------------ never stunned, never drowned

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        String id = source.m_19385_();
        if ("drown".equals(id) || "inWall".equals(id) || "cramming".equals(id)) {
            return false; // a sea king does not drown, nor choke in the sea floor it brushes
        }
        boolean hurt = super.m_6469_(source, amount);
        if (hurt && this.m_9236_() instanceof ServerLevel level && level.m_46467_() >= this.nextSound) {
            this.nextSound = level.m_46467_() + 12;
            PieceSounds.play(this, "piece.lord.hurt", 2.5F, 1.0F);
        }
        if (hurt && this.fleeUntil < 0 && source.m_7639_() instanceof LivingEntity attacker && attacker != this && wanted(attacker)) {
            this.target = attacker; // whoever strikes it from the water or its edge is its next meal
        }
        return hurt;
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false; // never despawned by distance: server/LordServer and its own loneliness let it go (one at a time)
    }

    /** It shrugs off every stun the game knows: slowness, weakness, and the original's forced Conqueror's stun. */
    void unstunned() {
        this.m_21195_(MobEffects.f_19597_);
        this.m_21195_(MobEffects.f_19613_);
        this.getPersistentData().m_128473_("HexHakiForcedConquerorStunUntil");
    }

    /** A strong Conqueror's Haki from {@code from} spooks it: it turns and swims off, diving, and is gone (LordRules.FLEE_TICKS). */
    public void spook(Vec3 from) {
        if (this.fleeUntil >= 0 || !(this.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        this.fleeFrom = from;
        this.fleeUntil = level.m_46467_() + LordRules.FLEE_TICKS;
        this.target = null;
        end();
        PieceSounds.play(this, "piece.lord.spooked", 3.0F, 1.0F);
    }

    public boolean fleeing() {
        return this.fleeUntil >= 0;
    }

    // ------------------------------------------------------------------------------------------------------ the tick

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        if (!this.ready) {
            setup(this.getPersistentData().m_128441_(SAVED) ? this.getPersistentData().m_128451_(SAVED) : (int) this.m_217043_().m_188505_());
        }
        unstunned();
        this.m_20242_(this.m_20069_());
        if (now % 4 == 0) {
            avoided(level);
        }
        if (now >= this.nextSound && this.m_217043_().m_188501_() < 0.01F) {
            this.nextSound = now + 160;
            PieceSounds.play(this, "piece.lord.ambient", 3.5F, 1.0F);
        }
        if (this.fleeUntil >= 0) {
            flee(level, now);
            return;
        }
        if (lonely(level, now) || stranded(level, now)) {
            return;
        }
        if (this.shot >= 0) {
            strike(level, now);
            return;
        }
        if (now >= this.nextLook) {
            this.nextLook = now + 10;
            if (this.target == null || !wanted(this.target)) {
                this.target = find(level);
            }
        }
        if (this.target != null) {
            hunt(now);
        } else {
            roam(level, now);
        }
    }

    /** Everything else near it swims away from it (the owner: "all mobs openly avoid it, fish, squids, guardians, etc"). */
    void avoided(ServerLevel level) {
        double reach = LordRules.AVOID * size();
        for (Mob mob : level.m_6443_(Mob.class, this.m_20191_().m_82400_(reach), m -> m != this && m.m_6084_() && !(m instanceof LordOfTheCoast))) {
            Vec3 away = mob.m_20182_().m_82546_(this.m_20182_());
            double d = away.m_82553_();
            if (d < 1.0E-3 || d > reach) {
                continue;
            }
            Vec3 push = new Vec3(away.f_82479_ / d, mob.m_20069_() ? away.f_82480_ / d * 0.4 : 0.0, away.f_82481_ / d)
                .m_82490_(LordRules.AVOID_PUSH * (0.5 + 0.5 * (1.0 - d / reach)));
            mob.m_20256_(mob.m_20184_().m_82549_(push));
            float yaw = (float) Math.toDegrees(Math.atan2(-away.f_82479_, away.f_82481_));
            mob.m_146922_(yaw);
            mob.f_20883_ = yaw;
        }
    }

    /** Whether it may go after {@code body}: alive, a player (not creative, not a spectator) or one of the sea's people, near, wet. */
    boolean wanted(LivingEntity body) {
        if (body == null || body == this || !body.m_6084_() || body.m_5833_() || body.m_9236_() != this.m_9236_()) {
            return false;
        }
        if (body instanceof Player player) {
            if (player.m_7500_()) {
                return false; // creative
            }
        } else if (!(body instanceof SeaFighter) && !(body instanceof Civilian) && !(body instanceof Child)) {
            return false;
        }
        return body.m_20280_(this) < LordRules.FOLLOW * LordRules.FOLLOW && near(body);
    }

    /** In the water, or within LordRules.NEAR_WATER blocks of it (the owner: "they only attack in water or people close to it"). */
    boolean near(LivingEntity body) {
        if (body.m_20069_()) {
            return true;
        }
        int r = LordRules.NEAR_WATER;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -r; dy <= 1; dy++) {
                    BlockPos at = BlockPos.m_274561_(body.m_20185_() + dx, body.m_20186_() + dy + 0.1, body.m_20189_() + dz);
                    if (!this.m_9236_().m_6425_(at).m_76178_()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    LivingEntity find(ServerLevel level) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, this.m_20191_().m_82400_(LordRules.FOLLOW), this::wanted)) {
            double d = body.m_20280_(this);
            if (d < bestD) {
                bestD = d;
                best = body;
            }
        }
        return best;
    }

    /** Its middle (the box's), where the posed model's middle is. */
    Vec3 middle() {
        return this.m_20182_().m_82520_(0.0, LordRules.HEIGHT * 0.5, 0.0);
    }

    /** Swims toward {@code to} at {@code speed} (blocks a tick), turning its body that way; never up out of the water nor onto land. */
    void swim(Vec3 to, double speed) {
        Vec3 here = middle();
        Vec3 way = to.m_82546_(here);
        double d = way.m_82553_();
        Vec3 want = d < 1.0E-3 || speed <= 0.0 ? Vec3.f_82478_ : way.m_82490_(Math.min(speed, d * 0.25) / d);
        if (this.m_20069_()) {
            // the water's surface: it does not swim up out of it (a breach is its own move)
            BlockPos above = BlockPos.m_274561_(here.f_82479_, here.f_82480_ + LordRules.HEIGHT * 0.5 + 0.5, here.f_82481_);
            if (want.f_82480_ > 0.0 && this.m_9236_().m_6425_(above).m_76178_()) {
                want = new Vec3(want.f_82479_, 0.0, want.f_82481_);
            }
            // the shore: it stops at the water's edge
            BlockPos ahead = BlockPos.m_274561_(here.f_82479_ + want.f_82479_ * 12.0, here.f_82480_, here.f_82481_ + want.f_82481_ * 12.0);
            if (this.m_9236_().m_6425_(ahead).m_76178_()) {
                want = new Vec3(0.0, Math.min(0.0, want.f_82480_), 0.0);
            }
        }
        Vec3 v = this.m_20184_();
        this.m_20256_(v.m_82549_(want.m_82546_(v).m_82490_(0.12)));
        face(way, 5.0F);
        double flat = Math.hypot(want.f_82479_, want.f_82481_);
        float pitch = flat < 1.0E-3 && Math.abs(want.f_82480_) < 1.0E-3 ? 0.0F
            : (float) Math.toDegrees(-Math.atan2(want.f_82480_, Math.max(1.0E-3, flat))) * 0.6F;
        this.m_146926_(this.m_146909_() + (pitch - this.m_146909_()) * 0.15F);
    }

    /** Turns its body toward {@code way} (level), at most {@code most} degrees this tick. */
    void face(Vec3 way, float most) {
        if (Math.hypot(way.f_82479_, way.f_82481_) < 1.0E-3) {
            return;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_));
        float now = this.m_146908_();
        float turned = now + Math.max(-most, Math.min(most, wrap(yaw - now)));
        this.m_146922_(turned);
        this.f_20883_ = turned;
        this.f_20885_ = turned;
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    void roam(ServerLevel level, long now) {
        if (this.roamTo == null || now >= this.roamUntil || this.roamTo.m_82554_(middle()) < 4.0) {
            // a new place in the water 12 to 32 blocks off, near the depth it is
            double a = this.m_217043_().m_188500_() * Math.PI * 2.0;
            double r = 12.0 + this.m_217043_().m_188500_() * 20.0;
            Vec3 at = middle().m_82520_(Math.cos(a) * r, (this.m_217043_().m_188500_() - 0.6) * 4.0, Math.sin(a) * r);
            boolean water = !level.m_6425_(BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_)).m_76178_();
            this.roamTo = water ? at : middle();
            this.roamUntil = now + 160 + this.m_217043_().m_188503_(160);
        }
        swim(this.roamTo, LordRules.ROAM);
    }

    /** Swims in, slows and coils when close, then strikes: a bite at arm's reach, a lunge from further, a breach at the surface. */
    void hunt(long now) {
        LivingEntity t = this.target;
        double s = size();
        Vec3 aim = t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0);
        double toBody = aim.m_82554_(middle());
        if (now >= this.nextStrike && toBody < COIL_AT * s * 1.2) {
            Vec3 bite = mouthAt(LordAnims.BITE, LordRules.BITE_AT);
            if (bite.m_82554_(aim) < LordRules.BITE_REACH * s) {
                begin(LordAnims.BITE, now);
                return;
            }
            if (!t.m_20069_() && this.m_20069_() && !this.m_9236_().m_6425_(BlockPos.m_274561_(aim.f_82479_, aim.f_82480_ - 2.0, aim.f_82481_)).m_76178_()) {
                begin(LordAnims.JUMP, now); // someone over the water (a boat, the edge): it breaches at them
                return;
            }
            if (toBody < LordRules.LUNGE_REACH * s) {
                begin(LordAnims.LUNGE, now);
                return;
            }
        }
        // close: slow (it coils, the client sees it slow); far: the swim's full speed
        double speed = toBody < COIL_AT * s ? LordRules.ROAM * 0.5 : LordRules.HUNT;
        swim(aim, speed);
    }

    void begin(int anim, long now) {
        this.shot = anim;
        this.shotStart = now;
        this.struck = false;
        this.f_19804_.m_135381_(SHOT, anim);
        this.f_19804_.m_135381_(SHOT_START, (int) (now & 0x3FFFFFFF));
        PieceSounds.play(this, anim == LordAnims.BITE ? "piece.lord.snap" : "piece.lord.roar", 3.0F, 1.0F);
    }

    void end() {
        this.shot = -1;
        this.f_19804_.m_135381_(SHOT, -1);
    }

    void strike(ServerLevel level, long now) {
        int age = (int) (now - this.shotStart);
        int length = this.shot == LordAnims.BITE ? LordRules.BITE_TICKS : this.shot == LordAnims.LUNGE ? LordRules.LUNGE_TICKS : LordRules.JUMP_TICKS;
        int at = this.shot == LordAnims.BITE ? LordRules.BITE_AT : this.shot == LordAnims.LUNGE ? LordRules.LUNGE_AT : JUMP_AT;
        LivingEntity t = this.target;
        Vec3 v = this.m_20184_();
        if (t != null && t.m_6084_()) {
            face(t.m_20182_().m_82546_(this.m_20182_()), 8.0F);
        }
        double s = size();
        Vec3 ahead = new Vec3(-Math.sin(Math.toRadians(this.m_146908_())), 0.0, Math.cos(Math.toRadians(this.m_146908_())));
        if (this.shot == LordAnims.LUNGE && age >= DASH_FROM && age < at) {
            this.m_20256_(ahead.m_82490_(DASH * s).m_82520_(0.0, v.f_82480_ * 0.5, 0.0));
        } else if (this.shot == LordAnims.JUMP && age == LEAP_AT && this.m_20069_()) {
            this.m_20242_(false);
            this.m_20256_(ahead.m_82490_(LEAP_AHEAD * s).m_82520_(0.0, LEAP_UP * Math.sqrt(s), 0.0));
            PieceSounds.play(this, "piece.lord.splash", 3.0F, 1.0F);
        } else if (this.shot != LordAnims.JUMP || this.m_20069_()) {
            this.m_20256_(v.m_82490_(0.8)); // it holds still in the water as it strikes
        }
        if (!this.struck && age >= at) {
            this.struck = true;
            Vec3 mouth = mouthAt(this.shot, at);
            boolean bit = false;
            for (LivingEntity body : level.m_6443_(LivingEntity.class, this.m_20191_().m_82400_(LordRules.LUNGE_REACH * s), this::wanted)) {
                double reach = LordRules.BITE_REACH * s * 0.5 + body.m_20205_();
                if (body.m_20191_().m_82400_(reach).m_82390_(mouth)) {
                    body.m_6469_(this.m_269291_().m_269333_(this), LordRules.BITE);
                    bit = true;
                }
            }
            PieceSounds.playAt(this, mouth.f_82479_, mouth.f_82480_, mouth.f_82481_, bit ? "piece.lord.bite" : "piece.lord.snap", 3.0F, 1.0F);
        }
        if (age >= length) {
            end();
            this.nextStrike = now + LordRules.REST;
        }
    }

    /** Where its jaws are (the world) {@code tick} into the one-shot {@code anim}, as every client draws it. */
    public Vec3 mouthAt(int anim, int tick) {
        LordModel model = LordModel.get();
        LordAnims anims = LordAnims.get();
        if (model == null || anims == null) {
            return middle();
        }
        if (this.pose == null) {
            this.pose = new LordPose(model);
        }
        this.pose.mix(anims, 0.0, 0.0, 0.0, anim, tick / 20.0, 1.0);
        double[] local = this.pose.place(this.pose.mouth(), size(), 0.0, LordRules.HEIGHT * 0.5);
        return world(local);
    }

    /** A point of its own frame (blocks; +Z ahead, +Y up, from its feet) in the world. */
    Vec3 world(double[] local) {
        double yaw = Math.toRadians(this.m_146908_());
        double c = Math.cos(yaw);
        double s = Math.sin(yaw);
        return this.m_20182_().m_82520_(local[0] * c - local[2] * s, local[1], local[0] * s + local[2] * c);
    }

    void flee(ServerLevel level, long now) {
        Vec3 away = middle().m_82546_(this.fleeFrom == null ? middle().m_82520_(1.0, 0.0, 0.0) : this.fleeFrom);
        Vec3 flat = new Vec3(away.f_82479_, 0.0, away.f_82481_);
        double l = flat.m_82553_();
        Vec3 to = middle().m_82549_(l < 1.0E-3 ? new Vec3(20.0, -6.0, 0.0) : flat.m_82490_(20.0 / l).m_82520_(0.0, -6.0, 0.0));
        swim(to, LordRules.FLEE);
        boolean seen = anyone(level, LordRules.GONE);
        if (now >= this.fleeUntil || !seen) {
            com.hexhaki.piece.server.LordServer.gone(this);
            this.m_146870_();
        }
    }

    /** Out of the water on the ground for STRANDED ticks (a breach that landed it ashore): it goes back to the sea (it leaves). */
    boolean stranded(ServerLevel level, long now) {
        if (this.m_20069_() || !this.m_20096_()) {
            this.strandedSince = -1;
            return false;
        }
        if (this.strandedSince < 0) {
            this.strandedSince = now;
        }
        if (now - this.strandedSince > STRANDED) {
            PieceSounds.play(this, "piece.lord.splash", 3.0F, 1.0F);
            com.hexhaki.piece.server.LordServer.gone(this);
            this.m_146870_();
            return true;
        }
        return false;
    }

    /** Any player (not a spectator) within {@code reach} blocks. */
    boolean anyone(ServerLevel level, double reach) {
        return !level.m_6443_(Player.class, this.m_20191_().m_82400_(reach), p -> p.m_6084_() && !p.m_5833_()
            && p.m_20280_(this) < reach * reach).isEmpty();
    }

    /** Alone (no player within LONELY) for LONELY_TICKS: it leaves. True when it is gone. */
    boolean lonely(ServerLevel level, long now) {
        boolean anyone = anyone(level, LONELY);
        if (anyone) {
            this.lonelySince = -1;
            return false;
        }
        if (this.lonelySince < 0) {
            this.lonelySince = now;
        }
        if (now - this.lonelySince > LONELY_TICKS) {
            com.hexhaki.piece.server.LordServer.gone(this);
            this.m_146870_();
            return true;
        }
        return false;
    }
}
