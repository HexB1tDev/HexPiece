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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A player's child (HexGhoul's ChildNpc made HexPiece's), born of a player and their partner (server/FamilyServer): a daughter or a son in
 * one of its kind's skins (textures/piece/npc/child_<look>.png, 0 to 5 daughters, 6 to 11 sons, HexGhoul's own), its name, its parents. It
 * grows up over eight Minecraft days ({@link ChildRules.Age}: a toddler, a child, a teen, grown; drawn bigger as it does), follows its
 * parent or waits where it was told, talks with them (its own lines, npc/SeaTalk), and learns what they teach it, a lesson a day each
 * ({@link ChildRules.Lesson}). Grown, it fights beside its parent with what it learned: whoever strikes them or it, a blow as hard as its
 * fighting and its Haki ({@link ChildRules#damage}). Younger, it runs from a blow. It never goes away when no one is near.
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
    static final String SAVED = "HexPieceChild";
    /** How many looks: the first half daughters'. */
    public static final int LOOKS = 12;
    static final double HEALTH = 20.0;
    static final double SPEED = 0.3;
    /** How far it goes for one who struck its parent, how close it strikes, how often (ticks). */
    static final double DEFEND = 20.0;
    static final double REACH = 2.4;
    static final int SWING = 18;
    static final int RUN_TICKS = 80;

    /** When it looks for its way again. */
    private final PathPace pace = new PathPace();
    private boolean ready;
    private long nextWander;
    private long nextBlow;
    private long talkUntil = -1;
    private LivingEntity talkWith;
    private long runUntil = -1;
    private LivingEntity runFrom;
    private ServerPlayer parentSeen;
    private ChildRules.Age grownTo;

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

    @Override
    public int gestureStart() {
        return this.f_19804_.m_135370_(GESTURE_START);
    }

    @Override
    public void act(Gesture gesture, long now) {
        if (DeckBrush.held(gesture)) {
            this.marvels = null; // at work, it looks at that
        }
        this.f_19804_.m_135381_(GESTURE, gesture.ordinal());
        this.f_19804_.m_135381_(GESTURE_START, (int) (now & 0x3FFFFFFF));
    }

    /** {@code gesture} at {@code at}, a power seen (server/PowerTalk): it stands and looks for as long as that lasts. */
    public void marvel(LivingEntity at, Gesture gesture, long now) {
        if (this.runFrom != null || this.gesture() != Gesture.NONE) {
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
        this.f_21345_.m_25352_(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.f_21345_.m_25352_(8, new RandomLookAroundGoal(this));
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

    /** 4.2.8: it runs from {@code from} for a while (a sea king, the Lord of the Coast, near). */
    public void run(LivingEntity from, long now) {
        if (com.hexhaki.piece.server.ShipFamily.stands(this)) {
            return;
        }
        this.runFrom = from;
        this.runUntil = now + 100;
        this.talkWith = null;
        if (this.marvels != null) {
            this.act(Gesture.NONE, now);
            this.marvels = null;
        }
    }

    /** 4.7.7: whether it is running now (server/NpcBarks: a running child says nothing). */
    public boolean running() {
        return this.runFrom != null;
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
        this.ready = false;
    }

    void restore(long now) {
        CompoundTag s = this.saved();
        if (!s.m_128441_("Born")) {
            s.m_128356_("Born", now);
            s.m_128405_("Look", this.m_217043_().m_188503_(LOOKS));
            s.m_128359_("Given", SeaNames.given(this.seed(), female(s.m_128451_("Look"))));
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
        ServerPlayer parent = this.parentSeen(level, now);
        ChildRules.Age age = this.age();
        if (this.grownTo != null && age != this.grownTo && parent != null) {
            // it grew up a stage: its parent is told
            com.hexhaki.piece.server.Say.to(parent, com.hexhaki.piece.server.Say.Look.FAMILY, this.given(), switch (age) {
                case CHILD -> "walking and talking already";
                case TEEN -> "a teenager now, old enough to learn Haki";
                default -> "all grown up, and ready to fight alongside the family";
            });
        }
        this.grownTo = age;
        if (this.runFrom != null && now < this.runUntil && this.runFrom.m_6084_()) {
            if (PathPace.beat(now, this, 10)) {
                double dx = this.m_20185_() - this.runFrom.m_20185_();
                double dz = this.m_20189_() - this.runFrom.m_20189_();
                double l = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                this.m_21573_().m_26519_(this.m_20185_() + dx / l * 8.0, this.m_20186_(), this.m_20189_() + dz / l * 8.0, 1.3);
            }
            return;
        }
        this.runFrom = null;
        LivingEntity foe = this.foe(parent);
        if (foe != null) {
            this.defend(foe, now);
            return;
        }
        if (this.marvelling(now)) {
            return;
        }
        if (this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_()) {
            this.m_21573_().m_26573_();
            this.m_21563_().m_24960_(this.talkWith, 30.0F, 30.0F);
            return;
        }
        this.talkWith = null;
        if (parent != null && this.following() && com.hexhaki.piece.server.ShipFamily.homeOf(this).isEmpty()) {
            double distance = Math.sqrt(parent.m_20280_(this));
            if (distance > ChildRules.CATCH_UP) {
                this.m_6021_(parent.m_20185_() + (this.m_217043_().m_188500_() - 0.5) * 2.0, parent.m_20186_(),
                    parent.m_20189_() + (this.m_217043_().m_188500_() - 0.5) * 2.0);
                this.m_21573_().m_26573_();
            } else if (distance > ChildRules.NEAR) {
                this.pace.chase(this, parent, distance > 8.0 ? 1.3 : 1.0, now, 10);
            } else {
                this.m_21573_().m_26573_();
            }
            return;
        }
        if (now >= this.nextWander && this.m_21573_().m_26571_()) {
            // waiting where it was told: it plays about the spot
            this.nextWander = now + 80 + this.m_217043_().m_188503_(140);
            double angle = this.m_217043_().m_188500_() * Math.PI * 2;
            double reach = 2 + this.m_217043_().m_188500_() * 4;
            this.m_21573_().m_26519_(this.m_20185_() + Math.cos(angle) * reach, this.m_20186_(), this.m_20189_() + Math.sin(angle) * reach, 0.8);
        }
    }

    /** Grown and taught to fight: whoever struck it or its parent, near enough (never its parent, never a player in creative). */
    LivingEntity foe(ServerPlayer parent) {
        if (this.blow() <= 0.0F) {
            return null;
        }
        LivingEntity[] tried = {this.m_21188_(), parent == null ? null : parent.m_21188_()};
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
        boolean hurt = super.m_6469_(source, com.hexhaki.piece.server.ShipFamily.spared(this, source, amount));
        if (hurt && this.blow() <= 0.0F && source.m_7639_() instanceof LivingEntity attacker && attacker != this && this.m_9236_() != null) {
            this.runFrom = attacker;
            this.runUntil = this.m_9236_().m_46467_() + RUN_TICKS;
            this.talkWith = null;
        }
        return hurt;
    }

    /** A child never goes when no one is near. */
    @Override
    public boolean m_6785_(double distanceSqr) {
        return false;
    }
}
