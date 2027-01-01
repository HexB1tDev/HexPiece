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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.npc.WarlordRules.Act;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.server.WarlordMoves;
import com.hexhaki.piece.server.WarlordServer;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A warlord in his stronghold (npc/WarlordRules: who he is and how he fights; server/WarlordMoves carries his blows out; server/WarlordServer
 * brings him and pays those who beat him; client/npc/WarlordRenderer draws him). He stands at the middle of his ground until someone comes
 * near or strikes him, introduces himself, and fights one act at a time, turning to his foe until the moment a blow sets off and never
 * after it, so that it can be seen coming and be left. No move moves, holds or stuns him, and no fall, water or fire hurts him. He goes no
 * farther from his ground than {@link WarlordRules#LEASH}; when no one is left there he goes back to his place and is whole again.
 *
 * <p>He is never saved: the server sets him in his place again as someone comes.
 */
public class Warlord extends PathfinderMob implements com.hexhaki.piece.boss.Vast, com.hexhaki.piece.haki.Strike.Thrower {
    static final EntityDataAccessor<Integer> WHO = SynchedEntityData.m_135353_(Warlord.class, EntityDataSerializers.f_135028_);
    /** What his body does ({@link #CALM}, {@link #RISING}, {@link #STANDING}, or an act's place), and the game tick it began. */
    static final EntityDataAccessor<Integer> ACT = SynchedEntityData.m_135353_(Warlord.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SINCE = SynchedEntityData.m_135353_(Warlord.class, EntityDataSerializers.f_135028_);
    /** What each blow is divided by, in hundredths (BossRules.scale: a creature keeps no more than 1024). */
    static final EntityDataAccessor<Integer> SCALE = SynchedEntityData.m_135353_(Warlord.class, EntityDataSerializers.f_135028_);
    /** How deep a Dread he fights at (legend/Dread; 0: as he always is). */
    static final EntityDataAccessor<Integer> DREAD = SynchedEntityData.m_135353_(Warlord.class, EntityDataSerializers.f_135028_);
    public static final int CALM = -3;
    public static final int RISING = -2;
    public static final int STANDING = -1;
    /** His Conqueror's Haki (npc/WarlordWill): charging it, in a clash, standing over the one he beat, his own will broken. */
    public static final int CHARGING = -4;
    public static final int CLASHING = -5;
    public static final int PROUD = -6;
    public static final int BROKEN = -7;
    /** On his way down from the sky to the island he was sent to (npc/WarlordRules.Who.commanders). */
    public static final int FALLING = -8;
    /** Two fists meeting (server/FistClash): his drawn back; his against the other's; on his way at it; the blow. */
    public static final int FISTED = -9;
    public static final int PRESSING = -10;
    public static final int RUSHING = -11;
    public static final int SWINGING = -12;

    /** How far a commander falls, and how fast (blocks a tick). */
    public static final double DROP = 44.0;
    public static final double DROPS = 1.9;
    /** Game ticks: until when he stands proud or broken, when he may next answer a charge, when he next gathers his own. */
    public long hakiUntil;
    public long hakiNext;
    public long gathersNext;
    /** Until when he does not answer a punch with his own (game tick). */
    public long fistNext;
    static final int CLOCK = 0x3FFFFFFF;
    /** How fast he turns on his foe (degrees a tick), at his ease and in an act. */
    static final float TURNS = 22.0F;
    static final float TURNS_ACT = 11.0F;

    private Vec3 home;
    private float homeYaw;
    private LivingEntity foe;
    private long foeSeen;
    private long nextAct;
    private boolean turned;
    private int last = -1;
    private long[] rested = new long[0];
    private final PathPace pace = new PathPace();
    private final Set<UUID> hurtBy = new HashSet<>();
    /** What each player had of him (treasure/Shares: whoever did a real part of it is paid). */
    private final com.hexhaki.piece.treasure.Shares shares = new com.hexhaki.piece.treasure.Shares();
    /** The act under way, as the server carries it out (server/WarlordMoves). */
    public final WarlordMoves.Play play = new WarlordMoves.Play();
    private int sized = -1;
    /** The island he was sent to (a commander's), and how much harder he hits and stands than his table says. */
    private long island;
    private double might = 1.0;

    public Warlord(EntityType<? extends Warlord> type, Level level) {
        super(type, level);
        this.f_19811_ = true; // his blade and what flies from it reach past his box
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(WHO, 0);
        this.f_19804_.m_135372_(ACT, CALM);
        this.f_19804_.m_135372_(SINCE, 0);
        this.f_19804_.m_135372_(SCALE, 100);
        this.f_19804_.m_135372_(DREAD, 0);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, 100.0)
            .m_22268_(Attributes.f_22279_, 0.3)
            .m_22268_(Attributes.f_22277_, 48.0)
            .m_22268_(Attributes.f_22278_, 1.0);
    }

    public Who who() {
        return Who.values()[Math.floorMod(this.f_19804_.m_135370_(WHO), Who.values().length)];
    }

    /** {@code who}, his ground's middle here and his face to {@code yaw}. */
    public void setup(Who who, float yaw) {
        this.f_19804_.m_135381_(WHO, who.ordinal());
        this.home = this.m_20182_();
        this.homeYaw = yaw;
        this.rested = new long[who.acts().size()];
        this.health(who.health);
        this.m_21051_(Attributes.f_22279_).m_22100_(who.speed);
        this.m_6593_(com.hexhaki.piece.chat.Chat.of(who.label));
        this.look(yaw);
        this.m_6210_();
    }

    /**
     * A commander sent to {@code island}: from the sky over the ground's middle at {@code ground}, {@code might} times his table's
     * strength, down on his fist, then at whoever holds the flag there.
     */
    public void sent(Who who, Vec3 ground, float yaw, long island, double might) {
        this.m_7678_(ground.f_82479_, ground.f_82480_ + DROP, ground.f_82481_, yaw, 0.0F);
        this.setup(who, yaw);
        this.home = ground;
        this.island = island;
        this.might = might;
        this.m_20242_(true);
        this.body(FALLING);
    }

    public long island() {
        return this.island;
    }

    /** How many times his table's damage a blow of his does (his health is set with it: server/SiegeServer). */
    public double might() {
        return this.might;
    }

    /** His health set to {@code health} in all (held at most BossRules.REAL_MOST, every blow divided by the rest), full. */
    public void health(double health) {
        double scale = BossRules.scale(health);
        this.m_21051_(Attributes.f_22276_).m_22100_(health / scale);
        this.m_21153_(this.m_21233_());
        this.f_19804_.m_135381_(SCALE, (int) Math.round(scale * 100.0));
    }

    /** How deep a Dread he fights at: that of whoever he took on. */
    public int dread() {
        return this.f_19804_.m_135370_(DREAD);
    }

    public void dread(int depth) {
        this.f_19804_.m_135381_(DREAD, Dread.clamp(depth));
    }

    private void look(float yaw) {
        this.m_146922_(yaw);
        this.f_20883_ = yaw;
        this.f_20885_ = yaw;
    }

    // ------------------------------------------------------------------------------------------------------ his size

    @Override
    public EntityDimensions m_6972_(Pose pose) {
        return super.m_6972_(pose).m_20388_((float) this.who().size);
    }

    /** He steps over what a man of his size steps over. */
    @Override
    public float m_274421_() {
        return 1.25F;
    }

    // ------------------------------------------------------------------------------------------------------ his health

    @Override
    public double scale() {
        return Math.max(1.0, this.f_19804_.m_135370_(SCALE) / 100.0);
    }

    public double healthShown() {
        return this.m_21223_() * this.scale();
    }

    public double healthMost() {
        return this.m_21233_() * this.scale();
    }

    // ------------------------------------------------------------------------------------------------------ what his body does

    /** {@link #CALM}, {@link #RISING}, {@link #STANDING} or the place of his act (npc/WarlordRules.Who.acts). */
    public int act() {
        return this.f_19804_.m_135370_(ACT);
    }

    /** Ticks since it began. */
    public double actTicks(float partial) {
        return (((int) (this.m_9236_().m_46467_() & CLOCK) - this.f_19804_.m_135370_(SINCE)) & CLOCK) + partial;
    }

    private void body(int act) {
        this.f_19804_.m_135381_(ACT, act);
        this.f_19804_.m_135381_(SINCE, (int) (this.m_9236_().m_46467_() & CLOCK));
    }

    /** Whether he has taken someone on (his bar is up, his theme plays). */
    public boolean fighting() {
        return this.act() != CALM;
    }

    public LivingEntity foe() {
        return this.foe;
    }

    /** Which part of the fight it is. */
    public int phase() {
        return this.turned ? 2 : 1;
    }

    public com.hexhaki.piece.treasure.Shares shares() {
        return this.shares;
    }

    // ------------------------------------------------------------------------------------------------------ his mind

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || this.home == null || !this.m_6084_()) {
            return;
        }
        long now = level.m_46467_();
        if (this.act() == FALLING) {
            this.fall(level, now);
            return;
        }
        if (!this.fighting()) {
            com.hexhaki.piece.server.WarlordHaki.drop(this);
            this.wait(level, now);
            return;
        }
        if (com.hexhaki.piece.server.WarlordHaki.tick(this, level, now)) {
            return; // (and no star is called while it has him: a clash is his will against theirs alone)
        }
        if (this.act() != RISING && PathPace.beat(now, this, 20)) {
            com.hexhaki.piece.server.Dreadfall.watch(this, this.dread(), level, WarlordRules.LEASH);
        }
        if (this.act() == RISING) {
            this.m_21573_().m_26573_();
            this.turnTo(this.foe, TURNS_ACT);
            if (this.actTicks(0.0F) >= WarlordRules.INTRO) {
                this.body(STANDING);
                this.nextAct = now + 6;
                WarlordMoves.risen(this, level);
            }
            return;
        }
        if (this.foe instanceof ServerPlayer p && !p.m_6084_()) {
            this.foe = null;
            WarlordServer.won(this);
        }
        if (PathPace.beat(now, this, 10) || !this.fair(this.foe)) {
            this.seek(level, now);
        }
        if (this.act() >= 0) {
            this.perform(level, now);
            return;
        }
        if (this.foe == null) {
            if (now - this.foeSeen > WarlordRules.FORGETS) {
                this.settle();
            } else {
                this.pace.go(this, this.home.f_82479_, this.home.f_82480_, this.home.f_82481_, 1.0, now, 10);
            }
            return;
        }
        this.turnTo(this.foe, TURNS);
        this.m_21563_().m_24960_(this.foe, 40.0F, 40.0F);
        if (!this.turned && this.m_21223_() < this.m_21233_() * WarlordRules.TURN) {
            this.turned = true;
            this.begin(this.who().turning(), now);
            return;
        }
        if (com.hexhaki.piece.server.ConquerorClash.busy(this.foe)) {
            this.m_21573_().m_26573_(); // his foe's will is against another's: he waits for the end of it
            return;
        }
        double distance = this.away(this.foe);
        if (now >= this.nextAct && (this.m_20096_() || this.m_20069_())) {
            boolean[] ready = new boolean[this.rested.length];
            for (int i = 0; i < ready.length; i++) {
                ready[i] = now >= this.rested[i];
            }
            int next = WarlordRules.choose(this.who(), distance, this.phase(), ready, this.last, this.m_217043_()::m_188500_);
            if (next >= 0) {
                this.begin(next, now);
                return;
            }
        }
        this.close(distance, now);
    }

    /** Down through the air, and onto the ground with everything he has: whoever stands there is thrown clear. */
    private void fall(ServerLevel level, long now) {
        double left = this.m_20186_() - this.home.f_82480_;
        this.m_20256_(Vec3.f_82478_);
        if (left > DROPS) {
            this.m_6034_(this.home.f_82479_, this.m_20186_() - DROPS, this.home.f_82481_);
            return;
        }
        this.m_6034_(this.home.f_82479_, this.home.f_82480_, this.home.f_82481_);
        this.m_20242_(false);
        this.seek(level, now);
        this.foeSeen = now;
        this.body(RISING);
        this.dread(0);
        WarlordMoves.lands(this, level);
        WarlordServer.taken(this, level);
    }

    /** At his place: whole, unmoved, until someone comes near. */
    private void wait(ServerLevel level, long now) {
        if (this.m_20238_(this.home) > 1.0) {
            this.m_7678_(this.home.f_82479_, this.home.f_82480_, this.home.f_82481_, this.homeYaw, 0.0F);
        }
        this.look(this.homeYaw);
        if (now % 10L == 0L) {
            this.m_21153_(this.m_21233_());
            for (ServerPlayer p : level.m_6907_()) {
                if (this.fair(p) && this.away(p) < WarlordRules.WAKES && this.m_142582_(p)) {
                    this.rise(p, level, now);
                    return;
                }
            }
        }
    }

    /** He takes {@code who} on. */
    void rise(LivingEntity who, ServerLevel level, long now) {
        if (this.fighting()) {
            return;
        }
        this.foe = who;
        this.foeSeen = now;
        this.body(RISING);
        this.dread(!this.who().commander() && who instanceof ServerPlayer p ? com.hexhaki.piece.server.LegendServer.depth(p) : 0);
        WarlordServer.taken(this, level);
    }

    /** No one is left to fight: back to his place, whole again. */
    private void settle() {
        if (this.who().commander()) {
            this.foeSeen = this.m_9236_().m_46467_(); // he holds the ground he was sent to: the siege's own clock ends it (server/SiegeServer)
            return;
        }
        this.foe = null;
        this.turned = false;
        this.last = -1;
        this.hurtBy.clear();
        this.shares.clear();
        this.rested = new long[this.rested.length];
        this.play.end();
        this.m_21573_().m_26573_();
        this.dread(0);
        this.health(this.who().health);
        this.m_7678_(this.home.f_82479_, this.home.f_82480_, this.home.f_82481_, this.homeYaw, 0.0F);
        this.body(CALM);
    }

    /** Whether {@code who} can be fought: alive, playing, on his ground or near it. */
    public boolean fair(LivingEntity who) {
        if (who == null || !who.m_6084_() || who.m_9236_() != this.m_9236_()) {
            return false;
        }
        if (who instanceof Player p && (p.m_7500_() || p.m_5833_())) {
            return false;
        }
        return this.home == null || who.m_20238_(this.home) < WarlordRules.LOST * WarlordRules.LOST;
    }

    /** Whether his blows hurt {@code who}: a player at the game, or whoever else fights him. */
    public boolean hurts(LivingEntity who) {
        if (who == null || who == this || !who.m_6084_()) {
            return false;
        }
        if (who instanceof Player p) {
            return !p.m_7500_() && !p.m_5833_() && !com.hexhaki.piece.server.ConquerorClash.busy(p); // (a clash is between its two alone)
        }
        return who == this.foe || this.hurtBy.contains(who.m_20148_()) || who instanceof SeaFighter f && f.foeNow() == this;
    }

    /** The nearest who can be fought; the one he fights now unless another is a good deal nearer. */
    private void seek(ServerLevel level, long now) {
        LivingEntity best = this.fair(this.foe) ? this.foe : null;
        double nearest = best == null ? Double.MAX_VALUE : this.away(best) - 6.0;
        for (ServerPlayer p : level.m_6907_()) {
            if (p != best && this.fair(p) && this.away(p) < nearest) {
                nearest = this.away(p);
                best = p;
            }
        }
        this.foe = best;
        if (best != null) {
            this.foeSeen = now;
        }
    }

    private double away(LivingEntity who) {
        return Math.sqrt(who.m_20280_(this));
    }

    /** Toward his foe, no nearer than his blade needs and no farther from his ground than he goes. */
    private void close(double distance, long now) {
        double near = 1.4 + 1.1 * this.who().size;
        if (distance <= near) {
            this.m_21573_().m_26573_();
        } else if (this.foe.m_20238_(this.home) > WarlordRules.LEASH * WarlordRules.LEASH) {
            if (this.m_20238_(this.home) > 36.0) {
                this.pace.go(this, this.home.f_82479_, this.home.f_82480_, this.home.f_82481_, 1.0, now, 10);
            }
        } else {
            this.pace.chase(this, this.foe, this.turned ? 1.15 : 1.0, now, 5);
        }
    }

    /** His body turned on {@code who}, at most {@code most} degrees. */
    public void turnTo(LivingEntity who, float most) {
        if (who == null) {
            return;
        }
        double dx = who.m_20185_() - this.m_20185_();
        double dz = who.m_20189_() - this.m_20189_();
        if (dx * dx + dz * dz < 0.01) {
            return;
        }
        float want = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float by = (float) Math.IEEEremainder(want - this.m_146908_(), 360.0);
        this.look(this.m_146908_() + Math.max(-most, Math.min(most, by)));
    }

    // ------------------------------------------------------------------------------------------------------ his Conqueror's Haki

    /** Whether his Haki may take him now: on his feet, not in his introduction, not in the middle of a leap. */
    public boolean free() {
        return this.act() == STANDING || this.act() >= 0 && !this.play.aloft();
    }

    /** One of the states of his Haki, from now; what he was doing is let go. */
    public void will(int state) {
        if (state != this.act() && state != 0) {
            this.play.end();
            this.body(state);
        }
    }

    /** On his feet again, his next act no sooner than {@code rest} ticks from now. */
    public void stand(long now, int rest) {
        this.body(STANDING);
        this.nextAct = Math.max(this.nextAct, now + rest);
    }

    // ------------------------------------------------------------------------------------------------------ his acts

    private void begin(int place, long now) {
        Act act = this.who().acts().get(place);
        this.m_21573_().m_26573_();
        this.body(place);
        this.play.begin(act);
        this.last = place;
        this.rested[place] = now + Math.round((Dread.rest(act.rest(), this.dread()) + act.ticks()) * (this.turned ? WarlordRules.HASTE : 1.0));
        if (act.shout() != null) {
            com.hexhaki.piece.server.Bubbles.say(this, act.shout());
        }
    }

    @Override
    public boolean after(LivingEntity who) {
        return this.fighting() && this.act() != BROKEN && this.act() != FALLING && this.hurts(who);
    }

    /** The next blow of the act he is in the middle of (Visual Haki sees it coming). */
    @Override
    public com.hexhaki.piece.haki.Strike next(LivingEntity at, long now, double closing) {
        if (this.act() < 0 || !this.hurts(at)) {
            return null;
        }
        double distance = Math.sqrt(at.m_20280_(this));
        double t = this.actTicks(0.0F);
        double base = 0.0;
        for (WarlordRules.Stroke s : this.who().acts().get(this.act()).strokes()) {
            for (WarlordRules.Blow b : s.blows()) {
                double reach = WarlordRules.reach(this.who(), s, b);
                // a leap strikes as it comes down, a blade as it meets whoever stands before him, a falling star once it is down; anything
                // else from its first moment on
                double from = base + s.when(b.hit() == WarlordRules.Hit.LEAP ? b.to() : b.at());
                if (b.hit() == WarlordRules.Hit.BLADE) {
                    double[] swings = com.hexhaki.piece.server.WarlordMoves.swings(this.who(), s, b);
                    from = base + s.when(b.at() + swings[2]);
                    reach = distance < swings[0] ? 0.01 : swings[1]; // under a giant's blade: it comes, and passes over
                } else if (b.hit() == WarlordRules.Hit.METEORS) {
                    from += WarlordRules.FALL;
                }
                if (reach > 0.0 && Math.max(from, base + s.when(b.to())) >= t) {
                    boolean flies = b.hit() == WarlordRules.Hit.SLASH || b.hit() == WarlordRules.Hit.BALL || b.hit() == WarlordRules.Hit.BEAM;
                    double way = b.hit() == WarlordRules.Hit.SLASH ? distance / (WarlordRules.FLIGHT + b.size() * 0.05)
                        : b.hit() == WarlordRules.Hit.BALL ? distance / com.hexhaki.piece.server.WarlordMoves.THROWN : 0.0;
                    return new com.hexhaki.piece.haki.Strike(now + (long) Math.ceil(Math.max(0.0, from - t) + way), reach, flies);
                }
            }
            base += s.ticks();
        }
        return null;
    }

    private void perform(ServerLevel level, long now) {
        Act act = this.who().acts().get(this.act());
        double t = this.actTicks(0.0F);
        if (this.play.turns(act, t)) {
            this.turnTo(this.foe, TURNS_ACT);
        }
        this.play.tick(this, level, act, t);
        if (t >= act.ticks()) {
            this.play.end();
            this.body(STANDING);
            this.nextAct = now + Math.round(Dread.rest(this.who().pause, this.dread()) * (this.turned ? WarlordRules.HASTE : 1.0));
        }
    }

    // ------------------------------------------------------------------------------------------------------ what reaches him

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        String id = source.m_19385_();
        if ("drown".equals(id) || "inWall".equals(id) || "cramming".equals(id) || "fall".equals(id) || "inFire".equals(id) || "onFire".equals(id)
            || "lava".equals(id)) {
            return false;
        }
        if (!(this.m_9236_() instanceof ServerLevel level) || this.home == null) {
            return super.m_6469_(source, (float) (amount / this.scale()));
        }
        long now = level.m_46467_();
        LivingEntity by = source.m_7639_() instanceof LivingEntity l && l != this ? l : null;
        if (by != null && by.m_20280_(this) > WarlordRules.FAIR * WarlordRules.FAIR) {
            return false;
        }
        if (by != null && !this.fighting() && this.fair(by)) {
            this.rise(by, level, now);
        }
        if (this.act() == RISING || this.act() == FALLING || this.act() == CALM && by != null || com.hexhaki.piece.server.ConquerorClash.busy(this)) {
            return false; // (a clash is between the two alone)
        }
        if (this.act() == BROKEN) {
            amount *= (float) WarlordWill.OPEN;
        }
        if (by != null && this.act() >= 0 && WarlordRules.guarding(this.who().acts().get(this.act()), this.actTicks(0.0F))) {
            amount *= (float) WarlordRules.GLANCE;
            WarlordMoves.glanced(this, level, by);
            if (this.who().answer() >= 0 && this.fair(by)) {
                this.foe = by;
                this.turnTo(by, 180.0F);
                this.begin(this.who().answer(), now);
            }
        }
        if (by instanceof net.minecraft.server.level.ServerPlayer p) {
            this.shares.strikes(p.m_20148_(), p.m_36316_().getName(), this.healthShown());
        }
        boolean hurt = super.m_6469_(source, (float) (amount / this.scale()));
        this.shares.lands(this.healthShown());
        if (hurt && by != null) {
            this.hurtBy.add(by.m_20148_());
            if (this.foe == null && this.fair(by)) {
                this.foe = by;
            }
        }
        return hurt;
    }

    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        if (this.m_9236_() instanceof ServerLevel level) {
            this.play.end();
            com.hexhaki.piece.server.WarlordHaki.drop(this);
            this.shares.lands(0.0);
            WarlordServer.fallen(level, this);
        }
    }

    /** He lies where he fell a while before he is gone. */
    @Override
    protected void m_6153_() {
        this.f_20919_++;
        if (this.f_20919_ >= 60 && !this.m_9236_().f_46443_ && !this.m_213877_()) {
            this.m_142687_(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void m_8119_() {
        int who = this.f_19804_.m_135370_(WHO);
        if (who != this.sized) {
            this.sized = who;
            this.m_6210_();
        }
        super.m_8119_();
        this.m_20095_();
        this.f_19789_ = 0.0F;
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false;
    }

    /** Never saved: the server sets him in his place again as someone comes. */
    @Override
    public boolean m_142391_() {
        return false;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ the bosses' guard (boss/BossGuard)

    @Override
    public void m_20256_(Vec3 motion) {
        if (!BossGuard.refused(this)) {
            super.m_20256_(motion);
        }
    }

    @Override
    public void m_6034_(double x, double y, double z) {
        if (!BossGuard.refused(this)) {
            super.m_6034_(x, y, z);
        }
    }

    @Override
    public void m_7678_(double x, double y, double z, float yaw, float pitch) {
        if (!BossGuard.refused(this)) {
            super.m_7678_(x, y, z, yaw, pitch);
        }
    }

    @Override
    public boolean m_7998_(Entity vehicle, boolean force) {
        return !BossGuard.refused(this) && super.m_7998_(vehicle, force);
    }

    @Override
    public void m_20242_(boolean noGravity) {
        if (!BossGuard.refused(this)) {
            super.m_20242_(noGravity);
        }
    }

    @Override
    public void m_21557_(boolean noAi) {
        if (!BossGuard.refused(this)) {
            super.m_21557_(noAi);
        }
    }

    @Override
    public void m_147240_(double strength, double x, double z) {
        // never knocked back
    }

    @Override
    public boolean m_7301_(MobEffectInstance effect) {
        return !BossGuard.stuns(effect.m_19544_()) && super.m_7301_(effect);
    }
}
