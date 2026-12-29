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

import com.hexhaki.piece.family.ChildRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A player's child, born of a player and their partner (server/FamilyServer): a daughter or a son in one of its kind's skins
 * (textures/piece/npc/child_<look>.png, 0 to 5 daughters, 6 to 11 sons), its name, its parents. It grows up over sixteen Minecraft days
 * ({@link ChildRules.Age}). A baby sits where it was put, babbles, and is carried about in its parent's arms (server/CarryServer); nothing
 * harms it. A toddler waddles after them. Older, it follows its parent or waits where it was told, talks with them (its own lines,
 * npc/SeaTalk), and learns what they teach it, a lesson a day each ({@link ChildRules.Lesson}). At night it sleeps in a single bed of its
 * own (server/ChildBeds, fleet/DeckHome). Grown, it fights beside its parent with what it learned: whoever strikes them or it, a blow as
 * hard as its fighting and its Haki ({@link ChildRules#damage}). Younger, it runs from a blow. It never goes away when no one is near.
 */
public class Child extends PathfinderMob implements Acts {
    static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.m_135353_(Child.class, EntityDataSerializers.f_135028_);
    /** How old it is, in hundredths of a day (its size on every client). */
    static final EntityDataAccessor<Integer> GROWTH = SynchedEntityData.m_135353_(Child.class, EntityDataSerializers.f_135028_);
    /** What it does with its body (a {@link Gesture}'s ordinal) and since when (game ticks mod 2^30). */
    static final EntityDataAccessor<Integer> GESTURE = SynchedEntityData.m_135353_(Child.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> GESTURE_START = SynchedEntityData.m_135353_(Child.class, EntityDataSerializers.f_135028_);
    /** Whose power it stands looking at (null: no one's). */
    private LivingEntity marvels;
    public static final String SAVED = "HexPieceChild";
    /** On a child whose days are counted by the ages as they are now ({@link ChildRules#renewed}). */
    private static final String AGES = "Ages";
    /** How many looks: the first half daughters'. */
    public static final int LOOKS = 12;
    static final double HEALTH = 20.0;
    public static final double SPEED = 0.3;
    /** How far it goes for one who struck its parent, how close it strikes, how often (ticks). */
    static final double DEFEND = 20.0;
    static final double REACH = 2.4;
    static final int SWING = 18;
    /** So near somebody a baby holds up its arms (blocks). */
    static final double REACHES = 2.3;

    /** When it looks for its way again. */
    private final PathPace pace = new PathPace();
    private boolean ready;
    private long nextWander;
    private long nextBlow;
    private long talkUntil = -1;
    private LivingEntity talkWith;
    /** What frightens it, and what it does about it. */
    private com.hexhaki.piece.server.Fear fear;
    private ServerPlayer parentSeen;
    private ChildRules.Age grownTo;
    /** What its box was last made for (its growth and its look). */
    private int boxed = -1;
    /** Every client: a baby's arms up to its parent, now and a tick before (0 to 1). */
    private float reach;
    private float reachWas;
    private long nap = -1;

    public Child(EntityType<? extends Child> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, HEALTH)
            .m_22268_(Attributes.f_22279_, SPEED)
            .m_22268_(Attributes.f_22277_, 32.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(LOOK, 0);
        this.f_19804_.m_135372_(GROWTH, 0);
        this.f_19804_.m_135372_(GESTURE, 0);
        this.f_19804_.m_135372_(GESTURE_START, 0);
    }

    @Override
    public Gesture gesture() {
        return Gesture.byOrdinal(this.f_19804_.m_135370_(GESTURE));
    }

    /** In its parent's arms (server/CarryServer) it is not pushed, and pushes no one: whoever holds it is not moved on by it. */
    @Override
    public boolean m_6094_() {
        if (com.hexhaki.piece.server.Kin.alone(this)) {
            return false; // nobody shoves the family of whoever is away
        }
        return !this.held() && super.m_6094_();
    }

    @Override
    protected void m_6138_() {
        if (!this.held()) {
            super.m_6138_();
        }
    }

    private boolean held() {
        return this.gesture() == Gesture.CARRIED; // (known to every player's game: each moves its own player)
    }

    /** A baby coos, a toddler giggles, now and then, awake; older, it has words. */
    @Override
    protected net.minecraft.sounds.SoundEvent m_7515_() {
        return this.m_5803_() || this.age().talks() && this.age().walks() ? null
            : com.hexhaki.piece.PieceSounds.event(this.age().walks() ? com.hexhaki.piece.cosy.LoveSounds.LAUGH : com.hexhaki.piece.cosy.LoveSounds.COO);
    }

    @Override
    public int m_8100_() {
        return 220;
    }

    @Override
    protected float m_6121_() {
        return 0.5F;
    }

    /** The look and the clicks of whoever holds it go past it. */
    @Override
    public boolean m_6087_() {
        return !this.held() && super.m_6087_();
    }

    @Override
    public int gestureStart() {
        return this.f_19804_.m_135370_(GESTURE_START);
    }

    @Override
    public void act(Gesture gesture, long now) {
        if (gesture != Gesture.NONE && gesture != Gesture.CARRIED && !this.age().walks()) {
            return; // (a baby sits, or is held)
        }
        if (DeckBrush.held(gesture)) {
            this.marvels = null; // at work, it looks at that
        }
        this.f_19804_.m_135381_(GESTURE, gesture.ordinal());
        this.f_19804_.m_135381_(GESTURE_START, (int) (now & 0x3FFFFFFF));
    }

    /** {@code gesture} at {@code at}, a power seen (server/PowerTalk): it stands and looks for as long as that lasts. */
    public void marvel(LivingEntity at, Gesture gesture, long now) {
        if (this.fear().on() || this.gesture() != Gesture.NONE) {
            return;
        }
        this.marvels = at;
        this.act(gesture, now);
    }

    /** Whether such a gesture holds it now; one that is over is dropped. */
    private boolean marvelling(long now) {
        Gesture shown = this.gesture();
        if (this.marvels == null || shown == Gesture.NONE || shown.together()) {
            return false;
        }
        if (shown.over((now - this.gestureStart()) & 0x3FFFFFFF) || !this.marvels.m_6084_()) {
            this.act(Gesture.NONE, now);
            this.marvels = null;
            return false;
        }
        this.m_21573_().m_26573_();
        this.m_21563_().m_24960_(this.marvels, 30.0F, 30.0F);
        return true;
    }

    @Override
    protected void m_8099_() {
        this.f_21345_.m_25352_(0, new FloatGoal(this));
        if (this.m_21573_() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation legs) {
            legs.m_26477_(true); // it opens a door on its way, and shuts it behind it
            this.f_21345_.m_25352_(1, new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true));
        }
        this.f_21345_.m_25352_(7, new Glances.AtPlayer(this));
        this.f_21345_.m_25352_(8, new Glances.About(this));
    }

    // ------------------------------------------------------------------------------------------------------ who it is

    public int look() {
        return this.f_19804_.m_135370_(LOOK);
    }

    public static boolean female(int look) {
        return Math.floorMod(look, LOOKS) < LOOKS / 2;
    }

    public boolean female() {
        return female(this.look());
    }

    /** Its age in days, as every client knows it (its size). */
    public double days() {
        return this.f_19804_.m_135370_(GROWTH) / 100.0;
    }

    public ChildRules.Age age() {
        return ChildRules.age((long) Math.floor(this.days()));
    }

    public int seed() {
        return this.m_20148_().hashCode();
    }

    CompoundTag saved() {
        CompoundTag data = this.getPersistentData();
        if (!data.m_128441_(SAVED)) {
            data.m_128365_(SAVED, new CompoundTag());
        }
        return data.m_128469_(SAVED);
    }

    public String given() {
        return this.saved().m_128461_("Given");
    }

    /** The UUID of its parent who plays (as text), their name, whether they are its mother; its other parent's name. */
    public String parent() {
        return this.saved().m_128461_("Parent");
    }

    public String parentName() {
        return this.saved().m_128461_("ParentName");
    }

    public boolean parentFemale() {
        return this.saved().m_128471_("ParentFemale");
    }

    public String otherParent() {
        return this.saved().m_128461_("Other");
    }

    public boolean following() {
        return this.saved().m_128471_("Following");
    }

    public void follow(boolean follow) {
        this.saved().m_128379_("Following", follow);
        if (follow) {
            com.hexhaki.piece.server.Homefront.follows(this);
        }
    }

    /** The bed it sleeps in ({x, y, z} of its head end), or null (server/ChildBeds). */
    public int[] bed() {
        CompoundTag s = this.saved();
        return s.m_128471_("Bed") ? new int[] {s.m_128451_("BedX"), s.m_128451_("BedY"), s.m_128451_("BedZ")} : null;
    }

    public void bed(int[] at) {
        CompoundTag s = this.saved();
        s.m_128379_("Bed", at != null);
        if (at != null) {
            s.m_128405_("BedX", at[0]);
            s.m_128405_("BedY", at[1]);
            s.m_128405_("BedZ", at[2]);
        }
    }

    /** Put to bed by day: it sleeps till {@code until} (game ticks). */
    public void nap(long until) {
        this.nap = until;
    }

    public boolean napping(long now) {
        return now < this.nap;
    }

    // ------------------------------------------------------------------------------------------------------ its body

    /** A little one's box is a little one's: as tall as it stands, or sits. */
    @Override
    public net.minecraft.world.entity.EntityDimensions m_6972_(net.minecraft.world.entity.Pose pose) {
        if (pose == net.minecraft.world.entity.Pose.SLEEPING) {
            return super.m_6972_(pose);
        }
        double days = this.days();
        float limbs = ChildRules.limbs(days);
        float tall = ChildRules.height(days) * Stature.height(this.female());
        if (!this.age().walks()) {
            tall -= (float) (com.hexhaki.piece.family.ChildPose.seat(limbs) * ChildRules.size(days) * Stature.height(this.female()));
        }
        return net.minecraft.world.entity.EntityDimensions.m_20395_(0.30F + 0.30F * limbs, tall);
    }

    @Override
    public void m_8119_() {
        int box = this.f_19804_.m_135370_(GROWTH) * LOOKS + this.look();
        if (box != this.boxed) {
            this.boxed = box;
            this.m_6210_();
        }
        super.m_8119_();
        if (this.m_9236_().f_46443_ && !this.age().walks()) {
            boolean near = false;
            for (Player player : this.m_9236_().m_45976_(Player.class, this.m_20191_().m_82400_(REACHES))) {
                near |= !player.m_5833_() && player.m_20280_(this) < REACHES * REACHES;
            }
            this.reachWas = this.reach;
            this.reach += ((near ? 1.0F : 0.0F) - this.reach) * 0.16F;
        }
    }

    /** How far a baby has its arms up to be lifted, somebody close by (0 to 1). */
    public float reaching(float partial) {
        return this.reachWas + (this.reach - this.reachWas) * partial;
    }

    /** One held low in its parent's arms is drawn although its own place is out of their sight. */
    @Override
    public net.minecraft.world.phys.AABB m_6921_() {
        return this.age().carried() ? this.m_20191_().m_82400_(1.6) : this.m_20191_();
    }

    /** What each lesson has come to (0 to 100, in Lesson order). */
    public int[] lessons() {
        int[] out = new int[ChildRules.Lesson.values().length];
        for (int i = 0; i < out.length; i++) {
            out[i] = this.saved().m_128451_("Lesson" + i);
        }
        return out;
    }

    /** Which lessons it was taught on day {@code day} (bits). */
    public int taught(int day) {
        return this.saved().m_128451_("TaughtDay") == day ? this.saved().m_128451_("Taught") : 0;
    }

    /** Its fright (server/Fear): of its own temper, made when it is first asked for (its id is its own by then). */
    public com.hexhaki.piece.server.Fear fear() {
        if (this.fear == null) {
            this.fear = new com.hexhaki.piece.server.Fear(this, SeaTalk.Temper.of(SeaTalk.Speaker.CHILD, this.m_20148_().hashCode()));
        }
        return this.fear;
    }

    /** It runs from {@code from} (a sea king near, a blow): to a house near by, and hides there a while. */
    public void run(LivingEntity from, long now) {
        if (com.hexhaki.piece.server.ShipFamily.stands(this) || !this.age().walks() || com.hexhaki.piece.server.CarryServer.carried(this)) {
            return;
        }
        if (this.m_5803_()) {
            this.m_5796_();
        }
        this.talkWith = null;
        this.marvels = null;
        this.fear().hear(from, com.hexhaki.piece.mind.Fright.BLOWS, null, false, now);
    }

    /** 4.7.7: whether it is running now (server/NpcBarks: a running child says nothing). */
    public boolean running() {
        return this.fear != null && this.fear.on() || com.hexhaki.piece.server.Bonds.on(this);
    }

    /** 4.2.6: every lesson mastered at once (the Love Kibble from its parent). */
    public void master() {
        CompoundTag s = this.saved();
        for (int i = 0; i < ChildRules.Lesson.values().length; i++) {
            s.m_128405_("Lesson" + i, ChildRules.MOST);
        }
    }

    /** Taught lesson {@code index} on day {@code day}: a step further. */
    public void teach(int index, int day) {
        CompoundTag s = this.saved();
        int bits = this.taught(day) | 1 << index;
        s.m_128405_("TaughtDay", day);
        s.m_128405_("Taught", bits);
        s.m_128405_("Lesson" + index, Math.min(ChildRules.MOST, s.m_128451_("Lesson" + index) + ChildRules.STEP));
    }

    /**
     * Born at {@code born} (game ticks) of the player of UUID {@code parent} (as text; their name, whether they are its mother) and
     * {@code other} (its other parent's name).
     */
    public void born(int look, String given, String parent, String parentName, boolean parentFemale, String other, long born) {
        CompoundTag s = this.saved();
        s.m_128405_("Look", Math.floorMod(look, LOOKS));
        s.m_128359_("Given", given);
        s.m_128359_("Parent", parent);
        s.m_128359_("ParentName", parentName);
        s.m_128379_("ParentFemale", parentFemale);
        s.m_128359_("Other", other);
        s.m_128356_("Born", born);
        s.m_128379_("Following", true);
        s.m_128379_(AGES, true);
        this.ready = false;
    }

    void restore(long now) {
        CompoundTag s = this.saved();
        if (!s.m_128441_("Born")) {
            s.m_128356_("Born", now);
            s.m_128405_("Look", this.m_217043_().m_188503_(LOOKS));
            s.m_128359_("Given", SeaNames.given(this.seed(), female(s.m_128451_("Look"))));
            s.m_128379_(AGES, true);
        }
        if (!s.m_128471_(AGES)) {
            // from before there were babies: as grown now as it was then, and at home where it lives
            s.m_128379_(AGES, true);
            double days = Math.max(0L, now - s.m_128454_("Born")) / 24000.0;
            s.m_128356_("Born", now - (long) (ChildRules.renewed(days) * 24000.0));
            if (!com.hexhaki.piece.server.ShipFamily.homeOf(this).isEmpty()) {
                this.follow(false);
            }
        }
        this.f_19804_.m_135381_(LOOK, s.m_128451_("Look"));
        this.m_6593_(Component.m_237113_(this.given()));
        this.grow(now);
        this.ready = true;
    }

    /** Its age told to every client (its size), from the day it was born. */
    void grow(long now) {
        long born = this.saved().m_128454_("Born");
        int growth = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, (now - born) * 100L / 24000L));
        if (growth != this.f_19804_.m_135370_(GROWTH)) {
            this.f_19804_.m_135381_(GROWTH, growth);
        }
    }

    /** Whether it stands talking with a player at {@code now}. */
    public boolean inTalk(long now) {
        return this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_();
    }

    public void talking(LivingEntity with, long until) {
        this.talkWith = with;
        this.talkUntil = until;
    }

    /** {@code who} walks away or closes the screen: it is free again, unless it stands with somebody else by now. */
    public void letGo(LivingEntity who) {
        if (this.talkWith == who) {
            this.talking(null, -1);
        }
    }

    /** Its parent who plays, if it can see them (in this world). */
    public ServerPlayer parentSeen(ServerLevel level, long now) {
        String parent = this.parent();
        if (parent.isEmpty()) {
            return null;
        }
        if (this.parentSeen == null || PathPace.beat(now, this, 40) || !this.parentSeen.m_6084_()) {
            this.parentSeen = null;
            for (ServerPlayer player : level.m_6907_()) {
                if (parent.equals(player.m_20148_().toString())) {
                    this.parentSeen = player;
                }
            }
        }
        return this.parentSeen;
    }

    // ------------------------------------------------------------------------------------------------------ what it does

    @Override
    protected void m_8024_() {
        if (!(this.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        if (!this.ready) {
            this.restore(now);
        }
        if (PathPace.beat(now, this, 40)) {
            com.hexhaki.piece.server.FamilyServer.keep(this.saved(), "Born", level, now); // a night slept through is a day older too
            this.grow(now);
            com.hexhaki.piece.server.ShipFamily.brush(this, now);
        }
        if (PathPace.beat(now, this, 100)) {
            com.hexhaki.piece.server.Homefront.beat(this, level, now);
        }
        ServerPlayer parent = this.parentSeen(level, now);
        ChildRules.Age age = this.age();
        if (this.grownTo != null && age != this.grownTo && parent != null) {
            // it grew up a stage: its parent is told
            com.hexhaki.piece.server.Say.to(parent, com.hexhaki.piece.server.Say.Look.FAMILY, this.given(), switch (age) {
                case BABY, TODDLER -> "on two feet, all by " + (this.female() ? "her" : "him") + "self";
                case CHILD -> "not so little any more, and full of questions";
                case TEEN -> "a teenager now, old enough to learn Haki";
                default -> "all grown up, and ready to fight alongside the family";
            });
        }
        this.grownTo = age;
        if (com.hexhaki.piece.server.CarryServer.carried(this)) {
            this.m_21573_().m_26573_();
            this.fear().calm(now);
            return; // in its parent's arms
        }
        if (com.hexhaki.piece.server.Homefront.goes(this, level, now)) {
            this.talkWith = null; // on its way home
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.HoldupServer.drives(this, level, now)) {
            this.talkWith = null; // its parent points a gun at it, and it shoots back with two fingers
            return;
        }
        if (com.hexhaki.piece.server.HakiAwe.drives(this, level, now)) {
            this.marvels = null; // a Conqueror's Haki: its parent's, or a stranger's
            return;
        }
        if (age.walks() && com.hexhaki.piece.server.Ashore.shelters(this, level, now)) {
            this.talkWith = null; // out of a guardian's hall, by the stair
            this.marvels = null;
            return;
        }
        LivingEntity foe = this.foe(parent);
        if (foe != null) {
            this.fear().calm(now);
            this.defend(foe, now);
            return;
        }
        if (age.walks() && com.hexhaki.piece.server.Bonds.drives(this, level, now)) {
            this.talkWith = null; // behind its parent
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.Homefront.rallies(this, level, now)) {
            this.marvels = null; // the island is hot for its parent: behind them
            return;
        }
        if (age.walks() && this.fear().drives(level, now)) {
            this.talkWith = null;
            return;
        }
        if (com.hexhaki.piece.server.ChildBeds.tick(this, parent, level, now)) {
            return; // asleep, or on the way to its bed
        }
        if (!age.walks()) {
            this.m_21573_().m_26573_();
            if (this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_()) {
                this.m_21563_().m_24960_(this.talkWith, 30.0F, 30.0F);
            }
            return; // it stays exactly where it was put
        }
        if (this.marvelling(now) || com.hexhaki.piece.server.DialogueServer.comes(this, level, now)) {
            return;
        }
        if (this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_()) {
            this.m_21573_().m_26573_();
            this.m_21563_().m_24960_(this.talkWith, 30.0F, 30.0F);
            return;
        }
        this.talkWith = null;
        if (parent != null && this.following()) {
            if (!com.hexhaki.piece.server.Ashore.walks(this, parent, level, now)) {
                Heels.step(this, this.pace, parent, now);
            }
            return;
        }
        if (now >= this.nextWander && this.m_21573_().m_26571_()) {
            // waiting where it was told: it plays about the spot
            this.nextWander = now + 80 + this.m_217043_().m_188503_(140);
            double angle = this.m_217043_().m_188500_() * Math.PI * 2;
            double reach = 2 + this.m_217043_().m_188500_() * 4;
            double[] about = com.hexhaki.piece.server.Homefront.waits(this);
            if (about == null) {
                about = new double[] {this.m_20185_(), this.m_20186_(), this.m_20189_()};
            }
            this.m_21573_().m_26519_(about[0] + Math.cos(angle) * reach, about[1], about[2] + Math.sin(angle) * reach, 0.8);
        }
    }

    /** Grown and taught to fight: whoever struck it or its parent, near enough (never its parent, never a player in creative). */
    LivingEntity foe(ServerPlayer parent) {
        if (this.blow() <= 0.0F) {
            return null;
        }
        LivingEntity[] tried = {this.m_21188_(), parent == null ? null : parent.m_21188_(),
            com.hexhaki.piece.server.Bonds.foe(parent, this, DEFEND)}; // (the last: whatever is after any of the family)
        for (LivingEntity other : tried) {
            if (other != null && other != this && other != parent && other.m_6084_() && !other.m_5833_()
                && !(other instanceof Player player && player.m_7500_()) && !(other instanceof Child)
                && other.m_20280_(this) < DEFEND * DEFEND) {
                return other;
            }
        }
        return null;
    }

    /** How hard it strikes (damage), from what it learned; 0 if it cannot fight yet. */
    public float blow() {
        int[] lessons = this.lessons();
        return ChildRules.damage(this.age(), lessons[ChildRules.Lesson.FIGHTING.ordinal()], lessons[ChildRules.Lesson.HAKI.ordinal()]);
    }

    void defend(LivingEntity foe, long now) {
        if (this.m_5803_()) {
            this.m_5796_();
        }
        this.m_21563_().m_24960_(foe, 30.0F, 30.0F);
        double distance = Math.sqrt(foe.m_20280_(this));
        if (distance > REACH) {
            this.pace.chase(this, foe, 1.35, now, 5);
            return;
        }
        this.m_21573_().m_26573_();
        if (now >= this.nextBlow) {
            this.nextBlow = now + SWING;
            this.m_21011_(InteractionHand.MAIN_HAND, true);
            DamageSource source = this.m_269291_().m_269333_(this);
            foe.m_6469_(source, this.blow());
        }
    }

    /** Struck: too young to fight, it runs from whoever struck it. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if ((!this.age().walks() || com.hexhaki.piece.server.CarryServer.carried(this))
            && !source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return false; // nothing harms a baby, nor a little one held
        }
        boolean hurt = super.m_6469_(source, com.hexhaki.piece.server.ShipFamily.spared(this, source, amount));
        if (hurt) {
            com.hexhaki.piece.server.Homefront.struck(this);
        }
        if (hurt && this.blow() <= 0.0F && source.m_7639_() instanceof LivingEntity attacker && attacker != this && this.m_9236_() != null) {
            this.run(attacker, this.m_9236_().m_46467_());
        }
        return hurt;
    }

    /** A child never goes when no one is near. */
    @Override
    public boolean m_6785_(double distanceSqr) {
        return false;
    }
}
