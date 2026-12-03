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
import net.minecraft.world.level.levelgen.Heightmap;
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
 *       as a snake does: it swims in (the swim's S-wave), slows and coils when it is close (4.2.5; 4.3.2: it strikes as it swims), then lunges (the owner's
 *       lunge, a dash) or bites (the owner's bite): 15 hearts as the jaws close, where the mouth is in the pose; at someone just over
 *       the surface it breaches (the owner's jump).</li>
 *   <li>Every other mob near it swims away from it.</li>
 *   <li>Nothing stuns it (slowness, weakness and the original's forced Conqueror's stun are shrugged off each tick; server/HakiFalls never
 *       knocks it down); a Conqueror's Haki from a releaser of {@link LordRules#SPOOK_MASTERY} mastery or more spooks it ({@link #spook}):
 *       it turns and swims off, diving, and is gone.</li>
 *   <li>Its seed (synced) gives its size (LordRules.SIZE_LEAST to SIZE_MOST times the owner's 18 blocks) and its colours (the owner's
 *       texture or a variant).</li>
 * </ul>
 * One at a time in the world: server/LordServer keeps the one there is and spawns another only when it is gone; alone for a minute (no
 * player within LONELY) it leaves.
 * 4.2.5 (the owner: "The Lords of The Coast are stiff, they barely swim", "they're way too small", "it does not usually come to the
 * surface unless its attacking something bro, also seriously it needs to be super big"): 6 to 9 times the owner's model (109 to 163
 * blocks long); its box round its head, the whole body trailing on the way the head swam (client/npc/LordRenderer, lord/LordTrail); it
 * swims along its own heading at the speed it says (the water's drag made up), turning no tighter than its body allows; roaming it keeps
 * deep (LordRules.under), it comes up only to hunt; close to its prey it stops and coils (COIL_TICKS) before it strikes, its lunge a dash
 * at the prey (up from under them too). 4.4.7 (the owner: "also the lord of the coast is far too big rn"): 3.5 to 5 times (63 to 90
 * blocks long), its box 6 by 4.
 */
public class LordOfTheCoast extends PathfinderMob {
    static final EntityDataAccessor<Integer> SEED = SynchedEntityData.m_135353_(LordOfTheCoast.class, EntityDataSerializers.f_135028_);
    /** The one-shot playing (LordAnims.BITE, LUNGE, JUMP, or -1) and the game tick it began (low bits): every client plays it. */
    static final EntityDataAccessor<Integer> SHOT = SynchedEntityData.m_135353_(LordOfTheCoast.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SHOT_START = SynchedEntityData.m_135353_(LordOfTheCoast.class, EntityDataSerializers.f_135028_);
    static final String SAVED = "HexPieceLordSeed";
    /** 4.2.5: within this far of its prey (blocks, times its size) it coiled to strike; 4.3.2: no more (it strikes as it swims). */
    /** The lunge's dash: from its tick DASH_FROM to the strike, this fast (blocks a tick, times its size). */
    static final int DASH_FROM = 6;
    static final double DASH = 0.45;
    /** The breach: its tick and its leap (blocks a tick up, and ahead). */
    static final int LEAP_AT = 8;
    static final double LEAP_UP = 1.05;
    static final double LEAP_AHEAD = 0.5;
    /** The jump's jaws close on what is over the water at this tick. */
    static final int JUMP_AT = 22;
    /** 4.2.8: the sea's people run from it within this far of its head (it at or near the surface), or this near at any depth. */
    static final double SCARES = 48.0;
    static final double SCARES_CLOSE = 24.0;
    /** No player within this far for LONELY_TICKS: it leaves. */
    static final double LONELY = 192.0;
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
    /** 4.2.5: the motion it swims with (its own: the water's drag made up each tick), the tick it last swam, turning round from land. */
    private Vec3 cruise = Vec3.f_82478_;
    private long lastSwim = -10;
    private boolean turning;

    @SuppressWarnings("this-escape") // 4.9.2: its parts hold their Lord from the start (as the Ender Dragon's): they do nothing with it then
    public LordOfTheCoast(EntityType<? extends LordOfTheCoast> type, Level level) {
        super(type, level);
        this.f_19811_ = true; // drawn whatever its box shows: the body reaches far past it
        // 4.9.2: its body's boxes, made right after it: the ids after its own (as the Ender Dragon's parts), set again with its own (setId)
        this.parts = new LordPart[PARTS];
        for (int i = 0; i < PARTS; i++) {
            this.parts[i] = new LordPart(this, 4.0F, 4.0F);
        }
    }

    /**
     * 4.9.2 (the owner: "the sea beasts hitbox have to be the size of the entire body, also they are not flashing red when hit, which
     * keeps the player guessing"): its body as boxes (LordPart, Forge's multipart parts): {@link #PARTS} of them laid along the way its
     * head swam (lord/LordTrail.back: the same way its body is drawn along), from just behind its head to its tail, each as thick as the
     * body there ({@link #THICK} of its size, thinning to {@link #TAIL_THIN} of that at the tail). A blow anywhere on it hurts it (and
     * it flashes red: client/npc/LordRenderer).
     */
    static final int PARTS = 16;
    static final double THICK = 1.4;
    static final double TAIL_THIN = 0.45;
    final LordPart[] parts;
    private final com.hexhaki.piece.lord.LordTrail way = new com.hexhaki.piece.lord.LordTrail();
    private final double[] at = new double[3];

    @Override
    public void m_20234_(int id) {
        super.m_20234_(id);
        for (int i = 0; i < this.parts.length; i++) {
            this.parts[i].m_20234_(id + i + 1);
        }
    }

    public boolean isMultipartEntity() {
        return true;
    }

    public net.minecraftforge.entity.PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.placeParts();
    }

    /** Its parts laid along its body: from its head back along the way it swam, as thick as the body there. */
    void placeParts() {
        double size = this.size();
        double length = LordRules.LENGTH * size;
        this.way.add(this.m_20185_(), this.m_20186_(), this.m_20189_(), length + 8.0);
        double yaw = Math.toRadians(this.m_146908_());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double thick = THICK * size;
        for (int i = 0; i < this.parts.length; i++) {
            double u = (i + 0.5) / this.parts.length;
            float w = (float) (thick * (1.0 - (1.0 - TAIL_THIN) * u));
            this.parts[i].resize(w, w);
            if (!this.way.back(length * u + LordRules.ANCHOR * 0.5, fx, fz, this.at)) {
                this.at[0] = this.m_20185_() - fx * length * u;
                this.at[1] = this.m_20186_();
                this.at[2] = this.m_20189_() - fz * length * u;
            }
            LordPart part = this.parts[i];
            part.f_19854_ = part.m_20185_();
            part.f_19855_ = part.m_20186_();
            part.f_19856_ = part.m_20189_();
            part.m_6034_(this.at[0], this.at[1] - w * 0.5, this.at[2]);
        }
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
        if (now % 10 == 0) {
            scares(level, now);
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
        double reach = Math.min(LordRules.AVOID_MOST, LordRules.AVOID * size());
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

    /**
     * 4.2.8 (the owner: "I also need like NPCs to be scared of, sea kings"): the sea's people who see it (within SCARES blocks of its head
     * while it is at or near the surface, within SCARES_CLOSE whatever its depth) run from it: pirates and marines leave their fights,
     * townsfolk and children flee inland.
     */
    void scares(ServerLevel level, long now) {
        if (!seen()) {
            return;
        }
        Vec3 head = middle();
        double reach = nearSurface() ? SCARES : SCARES_CLOSE;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, this.m_20191_().m_82400_(reach), b -> b.m_6084_()
            && b.m_20182_().m_82554_(head) < reach)) {
            if (body instanceof SeaFighter fighter) {
                fighter.flee(this, now);
            } else if (body instanceof Civilian civilian) {
                civilian.run(this, now);
            } else if (body instanceof Child child) {
                child.run(this, now);
            }
        }
    }

    /** 4.2.8: whether the sea's people can see it to fear it (alive, not fleeing off itself). */
    boolean seen() {
        return this.m_6084_() && this.fleeUntil < 0;
    }

    /** 4.2.8: whether it is about {@code at} (within SCARES of it, near the surface; within SCARES_CLOSE at any depth): the talk is afraid. */
    public boolean about(Vec3 at) {
        double d = at.m_82554_(middle());
        return seen() && (d < SCARES_CLOSE || d < SCARES * 2.0 && nearSurface());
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

    /**
     * 4.2.5 (the owner: "they barely swim"): swims toward {@code to} at {@code speed} (blocks a tick) as a sea serpent does: on along its
     * own heading, turning toward it no tighter than its long body allows (LordRules.turn), climbing or diving toward it (40 degrees at
     * most); roaming ({@code rise} false) never higher than LordRules.under its size under the surface (the owner: "it does not usually
     * come to the surface unless its attacking something"), hunting up to the surface itself; never down into the sea floor.
     * Its motion is its own (what the water's drag takes is made up each tick), so it swims as fast as it says. It stops where land, or
     * water too shallow for it, is ahead: true then. Out of the water it only turns (it falls as anything does).
     */
    boolean swim(ServerLevel level, Vec3 to, double speed, long now, boolean rise) {
        Vec3 here = middle();
        Vec3 way = to.m_82546_(here);
        double d = way.m_82553_();
        double s = size();
        if (now - this.lastSwim > 2) {
            this.cruise = this.m_20184_(); // from a strike, a breach: on from what it is doing
        }
        this.lastSwim = now;
        face(way, LordRules.turn(speed, s));
        if (!this.m_20069_()) {
            return false;
        }
        // climbing or diving toward it, between the surface and the floor
        double flat = Math.hypot(way.f_82479_, way.f_82481_);
        double pitch = d < 1.0E-3 ? 0.0 : Math.max(-40.0, Math.min(40.0, Math.toDegrees(-Math.atan2(way.f_82480_, Math.max(1.0E-3, flat)))));
        int bx = (int) Math.floor(here.f_82479_);
        int bz = (int) Math.floor(here.f_82481_);
        double ceiling = level.m_6924_(Heightmap.Types.WORLD_SURFACE, bx, bz) - (rise ? 1.0 : LordRules.under(s));
        double floor = level.m_6924_(Heightmap.Types.OCEAN_FLOOR, bx, bz) + LordRules.HEIGHT * 0.5 + 1.5;
        if (here.f_82480_ > ceiling - 1.0 && pitch < 0.0) {
            pitch = here.f_82480_ > ceiling ? 8.0 : 0.0;
        }
        if (here.f_82480_ < floor && pitch > 0.0) {
            pitch = -8.0;
        }
        float tilt = this.m_146909_();
        this.m_146926_(tilt + (float) Math.max(-2.5, Math.min(2.5, pitch - tilt)));
        // on along its heading
        double yaw = Math.toRadians(this.m_146908_());
        double up = Math.toRadians(this.m_146909_());
        Vec3 ahead = new Vec3(-Math.sin(yaw) * Math.cos(up), -Math.sin(up), Math.cos(yaw) * Math.cos(up));
        boolean shore = shore(level, here, ahead, s);
        // 4.3.2: at the shore it slows and turns hard, never stopping dead (a stop curls the long body into its coil)
        if (shore) {
            face(way, LordRules.turn(speed, s) * 2.0F);
        }
        Vec3 want = ahead.m_82490_(Math.min(shore ? speed * 0.35 : speed, Math.max(d * 0.25, LordRules.ROAM * 0.5)));
        if (here.f_82480_ > ceiling && want.f_82480_ > -0.02) {
            want = new Vec3(want.f_82479_, -0.02, want.f_82481_);
        }
        this.cruise = this.cruise.m_82549_(want.m_82546_(this.cruise).m_82490_(0.15));
        this.m_20256_(this.cruise);
        return shore;
    }

    /** Land, or water too shallow for it, ahead of its head on its heading {@code ahead} (6 blocks and two of its sizes on). */
    boolean shore(ServerLevel level, Vec3 here, Vec3 ahead, double s) {
        double reach = 6.0 + 2.0 * s;
        double x = here.f_82479_ + ahead.f_82479_ * reach;
        double z = here.f_82481_ + ahead.f_82481_ * reach;
        if (level.m_6425_(BlockPos.m_274561_(x, here.f_82480_, z)).m_76178_()) {
            return true;
        }
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        return level.m_6924_(Heightmap.Types.WORLD_SURFACE, bx, bz) - level.m_6924_(Heightmap.Types.OCEAN_FLOOR, bx, bz) < LordRules.HEIGHT + 1.0;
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

    /**
     * 4.2.5: roaming: on to a place in open water 40 to 100 blocks off, mostly ahead of it (a long body turns wide), deep: between the
     * sea floor and LordRules.under its size under the surface; land ahead: a place behind it, and it turns round.
     */
    void roam(ServerLevel level, long now) {
        Vec3 here = middle();
        if (this.roamTo == null || now >= this.roamUntil || this.roamTo.m_82554_(here) < 8.0) {
            this.roamTo = place(level, here, false);
            this.roamUntil = now + 300 + this.m_217043_().m_188503_(300);
        }
        if (swim(level, this.roamTo, LordRules.ROAM, now, false) && !this.turning) {
            this.roamTo = place(level, here, true);
            this.roamUntil = now + 300;
            this.turning = true;
        } else if (this.turning && !shore(level, here, aheadLevel(), size())) {
            this.turning = false;
        }
    }

    /** 4.2.5: its head within its box's height (and 3) of the surface: near enough to breach. */
    boolean nearSurface() {
        Vec3 here = middle();
        int surface = this.m_9236_().m_6924_(Heightmap.Types.WORLD_SURFACE, (int) Math.floor(here.f_82479_), (int) Math.floor(here.f_82481_));
        return here.f_82480_ > surface - LordRules.HEIGHT - 3.0;
    }

    /** Its heading, level. */
    Vec3 aheadLevel() {
        double yaw = Math.toRadians(this.m_146908_());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    /** A place in open water to roam to: ahead of it (or behind it, {@code back}), deep enough for it. */
    Vec3 place(ServerLevel level, Vec3 here, boolean back) {
        double heading = Math.toRadians(this.m_146908_());
        for (int tries = 0; tries < 12; tries++) {
            double spread = tries < 8 ? Math.toRadians(100.0) : Math.PI;
            double a = heading + (back ? Math.PI : 0.0) + (this.m_217043_().m_188500_() * 2.0 - 1.0) * spread;
            double r = 40.0 + this.m_217043_().m_188500_() * 60.0;
            double x = here.f_82479_ - Math.sin(a) * r;
            double z = here.f_82481_ + Math.cos(a) * r;
            int bx = (int) Math.floor(x);
            int bz = (int) Math.floor(z);
            int surface = level.m_6924_(Heightmap.Types.WORLD_SURFACE, bx, bz);
            int floor = level.m_6924_(Heightmap.Types.OCEAN_FLOOR, bx, bz);
            if (surface - floor < LordRules.HEIGHT + 6 || level.m_6425_(BlockPos.m_274561_(x, surface - 1.0, z)).m_76178_()) {
                continue;
            }
            double top = surface - LordRules.under(size());
            double bottom = floor + LordRules.HEIGHT * 0.5 + 2.0;
            double y = bottom >= top ? bottom : bottom + this.m_217043_().m_188500_() * (top - bottom);
            return new Vec3(x, y, z);
        }
        return here.m_82549_(aheadLevel().m_82490_(back ? -40.0 : 40.0));
    }

    /** Swims in, slows and coils when close, then strikes: a bite at arm's reach, a lunge from further, a breach at the surface. */
    void hunt(long now) {
        LivingEntity t = this.target;
        double s = size();
        Vec3 aim = t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0);
        Vec3 head = middle();
        double toBody = aim.m_82554_(head);
        // 4.3.2 (the owner: "horrible shit attack animation"): no stopping to coil; it swims at its prey and strikes as it comes: a
        // snap when its jaws are on them, a lunge (a dash) when they are near ahead, a breach at someone just over the water
        if (now >= this.nextStrike) {
            Vec3 bite = mouthAt(LordAnims.BITE, LordRules.BITE_AT);
            if (bite.m_82554_(aim) < LordRules.BITE_REACH * s) {
                begin(LordAnims.BITE, now);
                return;
            }
            boolean over = !t.m_20069_() && this.m_20069_() && nearSurface()
                && !this.m_9236_().m_6425_(BlockPos.m_274561_(aim.f_82479_, aim.f_82480_ - 2.0, aim.f_82481_)).m_76178_();
            if (over && toBody < LordRules.LUNGE_REACH * s * 0.6) {
                begin(LordAnims.JUMP, now); // someone over the water (a boat, the edge): it breaches at them
                return;
            }
            if (toBody < LordRules.LUNGE_REACH * s && ahead(aim, 50.0)) {
                begin(LordAnims.LUNGE, now);
                return;
            }
        }
        if (this.m_9236_() instanceof ServerLevel level) {
            swim(level, aim, LordRules.HUNT, now, true);
        }
    }

    /** 4.3.2: whether {@code at} is within {@code degrees} of the way it faces (level). */
    boolean ahead(Vec3 at, double degrees) {
        Vec3 way = at.m_82546_(middle());
        double flat = Math.hypot(way.f_82479_, way.f_82481_);
        if (flat < 1.0E-3) {
            return true;
        }
        Vec3 facing = aheadLevel();
        double cos = (way.f_82479_ * facing.f_82479_ + way.f_82481_ * facing.f_82481_) / flat;
        return cos >= Math.cos(Math.toRadians(degrees));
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
            // 4.2.5: the dash at its prey (up or down too: it strikes from under them), no further than to them by the strike
            Vec3 way = t != null && t.m_6084_() ? t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0).m_82546_(middle()) : ahead;
            double d = way.m_82553_();
            double go = Math.min(DASH * s, d / Math.max(1, at - age));
            this.m_20256_(d < 1.0E-3 ? Vec3.f_82478_ : way.m_82490_(go / d));
        } else if (this.shot == LordAnims.JUMP && age == LEAP_AT && this.m_20069_()) {
            this.m_20242_(false);
            this.m_20256_(ahead.m_82490_(LEAP_AHEAD * s).m_82520_(0.0, LEAP_UP * Math.pow(s, 0.25), 0.0));
            PieceSounds.play(this, "piece.lord.splash", 3.0F, 1.0F);
        } else if (this.shot != LordAnims.JUMP || this.m_20069_()) {
            // 4.3.2: it swims on as it strikes (it never holds still to strike)
            if (t != null && t.m_6084_()) {
                swim(level, t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0), LordRules.HUNT * 0.8, now, true);
            } else {
                this.m_20256_(v.m_82490_(0.9));
            }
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
        // 4.3.2: as it is drawn striking: swimming, the owner's head and jaw over it, reared as the strike rears it
        this.pose.mix(anims, 1.0, 0.0, 0.0, anim, tick / 20.0, 1.0);
        double[] local = this.pose.place(this.pose.mouth(), size(), 0.0, LordRules.HEIGHT * 0.5);
        local[1] += LordRules.rear(anim, tick) * LordRules.REAR * size();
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
        swim(level, to, LordRules.FLEE, now, false);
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
