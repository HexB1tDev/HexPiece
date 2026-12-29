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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * A townsperson: a fisher, a merchant, a sailor, a shipwright, an innkeeper, a farmer, a dockhand or a doctor ({@link CivilianRules}: its
 * look is dressed for its trade), a man or a woman, with a temper of its own ({@link SeaTalk}). It wanders and looks at whoever passes,
 * stops to talk (server/SeaTalkServer), and runs from fights: from whoever strikes it, and from any pirate or marine fighting near it. It
 * never fights.
 */
public class Civilian extends PathfinderMob implements Wed, Bathes {
    /** 1: it has no trade (any more), and goes in clothes of its own. */
    static final EntityDataAccessor<Integer> PLAIN = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    /** The player it is married to ({@link Wed}). */
    static final EntityDataAccessor<String> WED = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135030_);
    /** 4.7.3: its gesture as every client sees it (a kiss, a hug: server/RomanceActs), and since when (game ticks mod 2^30). */
    static final EntityDataAccessor<Integer> GESTURE = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    /** Whose power it stands looking at (null: no one's). */
    private LivingEntity marvels;
    static final EntityDataAccessor<Integer> GESTURE_START = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    /** The swimwear it has on ({@link Swim#outfit}), 0: its own clothes. */
    static final EntityDataAccessor<Integer> SWIMWEAR = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    /** The jewels it wears (jewel/Wear.pack). */
    static final EntityDataAccessor<Integer> JEWELS = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    /** A gun of its own (its kind + 1, 0: none) with what is wrong with how it stands over it (aim/Lesson.Fault's bits from the 8th on). */
    static final EntityDataAccessor<Integer> GUN = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    /** What it does with it (aim/Holding), and when it last fired it (game ticks mod 2^30, -1: never). */
    static final EntityDataAccessor<Integer> HELD = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SHOT = SynchedEntityData.m_135353_(Civilian.class, EntityDataSerializers.f_135028_);
    public static final String SAVED = "HexPieceCivilian";

    /** Where it lives ({x, y, z}: server/Towns), or null for one passing through. */
    private int[] home;
    /** Passing through: the way it is on, and until when. */
    private double wayX;
    private double wayZ;
    private long wayUntil = -1;
    /** When it looks for its way again. */
    private final PathPace pace = new PathPace();
    private boolean ready;
    private long nextWander;
    /** What frightens it, and what it does about it. */
    private com.hexhaki.piece.server.Fear fear;
    private long talkUntil = -1;
    private LivingEntity talkWith;
    /** 5.4.9 (a robbery: npc/Robbery): the robber it has put its fists up to, and until when; the Marine it runs to fetch, for whom. */
    private LivingEntity brawlWith;
    private long brawlUntil = -1;
    private long nextPunch;
    private SeaFighter fetchMarine;
    private LivingEntity fetchFor;
    private long fetchUntil = -1;

    public Civilian(EntityType<? extends Civilian> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, CivilianRules.HEALTH)
            .m_22268_(Attributes.f_22279_, CivilianRules.SPEED)
            .m_22268_(Attributes.f_22277_, 24.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(LOOK, 0);
        this.f_19804_.m_135372_(PLAIN, 0);
        this.f_19804_.m_135372_(WED, "");
        this.f_19804_.m_135372_(GESTURE, 0);
        this.f_19804_.m_135372_(GESTURE_START, 0);
        this.f_19804_.m_135372_(SWIMWEAR, 0);
        this.f_19804_.m_135372_(JEWELS, 0);
        this.f_19804_.m_135372_(GUN, 0);
        this.f_19804_.m_135372_(HELD, com.hexhaki.piece.aim.Holding.AWAY);
        this.f_19804_.m_135372_(SHOT, -1);
    }

    /** The gun it was given (server/AimServer), or null. */
    public com.hexhaki.piece.gun.Gun gun() {
        int gun = this.f_19804_.m_135370_(GUN) & 255;
        return gun <= 0 ? null : com.hexhaki.piece.gun.Gun.byOrdinal(gun - 1);
    }

    public void gun(com.hexhaki.piece.gun.Gun gun) {
        this.f_19804_.m_135381_(GUN, gun == null ? 0 : gun.ordinal() + 1);
        this.f_19804_.m_135381_(HELD, com.hexhaki.piece.aim.Holding.AWAY);
    }

    /** What is wrong with how it stands (aim/Lesson.Fault's bits). */
    public int stance() {
        return this.f_19804_.m_135370_(GUN) >> 8;
    }

    public void stance(int faults) {
        this.f_19804_.m_135381_(GUN, this.f_19804_.m_135370_(GUN) & 255 | faults << 8);
    }

    /** What it does with its gun (aim/Holding). */
    public int held() {
        return this.f_19804_.m_135370_(HELD);
    }

    public void holding(int held) {
        this.f_19804_.m_135381_(HELD, held);
    }

    /** When it last fired (game ticks mod 2^30, -1: never). */
    public int shotAt() {
        return this.f_19804_.m_135370_(SHOT);
    }

    public void shot(long now) {
        this.f_19804_.m_135381_(SHOT, (int) (now & 0x3FFFFFFF));
    }

    /** Its gesture (NONE: none), and since when (game ticks mod 2^30). */
    @Override
    public Gesture gesture() {
        return Gesture.byOrdinal(this.f_19804_.m_135370_(GESTURE));
    }

    @Override
    public int gestureStart() {
        return this.f_19804_.m_135370_(GESTURE_START);
    }

    @Override
    public int swimwear() {
        return this.f_19804_.m_135370_(SWIMWEAR);
    }

    @Override
    public void swimwear(int outfit) {
        this.f_19804_.m_135381_(SWIMWEAR, outfit);
    }

    @Override
    public int jewels() {
        return this.f_19804_.m_135370_(JEWELS);
    }

    @Override
    public void jewels(int packed) {
        this.f_19804_.m_135381_(JEWELS, packed);
    }

    /** In a kiss or a hug it is not pushed, and pushes no one: the two stand closer than bodies do. */
    @Override
    public boolean m_6094_() {
        if (com.hexhaki.piece.server.Kin.alone(this)) {
            return false; // nobody shoves the family of whoever is away
        }
        return !this.gesture().together() && super.m_6094_();
    }

    /** In a player's arms (server/CarryServer) it is in nobody's way: the look and the clicks go past it. */
    @Override
    public boolean m_6087_() {
        return this.gesture() != Gesture.CARRIED && super.m_6087_();
    }

    @Override
    protected void m_6138_() {
        if (!this.gesture().together()) {
            super.m_6138_();
        }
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
    public void act(Gesture gesture, long now) {
        if (DeckBrush.held(gesture)) {
            this.marvels = null; // at work, it looks at that
        }
        this.f_19804_.m_135381_(GESTURE, gesture.ordinal());
        this.f_19804_.m_135381_(GESTURE_START, (int) (now & 0x3FFFFFFF));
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

    public int look() {
        return this.f_19804_.m_135370_(LOOK);
    }

    public boolean female() {
        return CivilianRules.female(this.look());
    }

    /** The look its box was made for (each their own: {@link Build}). */
    private int sized = -1;

    @Override
    public void m_8119_() {
        if (this.look() != this.sized) {
            this.sized = this.look();
            this.m_6210_();
        }
        super.m_8119_();
    }

    @Override
    public EntityDimensions m_6972_(Pose pose) {
        return super.m_6972_(pose).m_20388_(Build.of(this.m_20148_(), this.female()).box());
    }

    @Override
    public String wedTo() {
        return this.f_19804_.m_135370_(WED);
    }

    /** Married, the name tag has the name alone, the player's over it; their trade is given up ({@link #plain}). A dealer's and a jeweler's have it alone too. */
    @Override
    public void wed(String player) {
        this.f_19804_.m_135381_(WED, player);
        boolean dealer = this.trade() == SeaTalk.Trade.DEALER || this.trade() == SeaTalk.Trade.JEWELER;
        this.m_6593_(Component.m_237113_(player.isEmpty() && !dealer ? this.title() : SeaNames.given(this.seed(), this.female())));
        com.hexhaki.piece.server.Vigors.set(this, !player.isEmpty());
        this.m_20340_(dealer); // seen across the square, the title over it (client/npc/WedTag)
        com.hexhaki.piece.server.JewelGifts.restored(this);
    }

    @Override
    public double born() {
        return CivilianRules.HEALTH;
    }

    /** Whether it has no trade: born without one, given up, or married; it goes in clothes of its own then. */
    public boolean plain() {
        return !this.wedTo().isEmpty() || this.f_19804_.m_135370_(PLAIN) == 1;
    }

    public SeaTalk.Trade trade() {
        return this.plain() ? SeaTalk.Trade.TOWNSFOLK : CivilianRules.trade(this.look());
    }

    /** The look its town counts it by: one with no trade is a cook's place taken by nobody (town/Town). */
    public int townLook() {
        return this.plain() ? CivilianRules.plainLook(this.female()) : this.look();
    }

    /** Whether its town has heard that it married and gave its place up (server/Towns). */
    public boolean released;

    /** Its temper and its name's seed (from its UUID: the same every time). */
    public int seed() {
        return this.m_20148_().hashCode();
    }

    /** Its name and trade as its name tag has them ("Tomas the Shipwright"; the name alone with no trade). */
    public String title() {
        String given = SeaNames.given(this.seed(), this.female());
        return this.trade() == SeaTalk.Trade.TOWNSFOLK ? given : given + " the " + this.trade().title;
    }

    public void setup(int look) {
        // one with a partner keeps the look they were met in
        boolean taken = !com.hexhaki.piece.server.FamilyServer.partnerOf(this).isEmpty();
        CompoundTag before = this.getPersistentData().m_128469_(SAVED);
        this.f_19804_.m_135381_(LOOK, taken || before.m_128471_("Dressed") ? Math.floorMod(look, CivilianRules.LOOKS.length) : this.dressed(look, before));
        this.wed(com.hexhaki.piece.server.FamilyServer.spouse(this));
        CompoundTag saved = new CompoundTag();
        saved.m_128405_("Look", this.look());
        saved.m_128379_("Plain", this.f_19804_.m_135370_(PLAIN) == 1);
        saved.m_128379_("Met", true);
        saved.m_128379_("Dressed", true);
        this.getPersistentData().m_128365_(SAVED, saved);
        this.ready = true;
    }

    /**
     * The look they go by from now on: one met before this kept theirs by who they were, and keeps it unless somebody near has it too; anybody
     * else takes one that nobody near has ({@link CivilianRules#fresh}).
     */
    private int dressed(int look, CompoundTag before) {
        java.util.Set<Integer> worn = new java.util.HashSet<>();
        for (Civilian other : this.m_9236_().m_45976_(Civilian.class, this.m_20191_().m_82377_(CivilianRules.VILLAGE, 32.0, CivilianRules.VILLAGE))) {
            if (other != this && other.ready) {
                worn.add(other.look());
            }
        }
        int own = CivilianRules.own(look, this.seed());
        return before.m_128471_("Met") && !worn.contains(own) ? own : CivilianRules.fresh(look, this.seed(), worn::contains);
    }

    void restore() {
        CompoundTag data = this.getPersistentData();
        CompoundTag saved = data.m_128469_(SAVED);
        int look = data.m_128441_(SAVED) ? saved.m_128451_("Look") : this.m_217043_().m_188503_(CivilianRules.ORDINARY);
        // met for the first time: a village has more people than trades
        boolean met = saved.m_128471_("Met");
        boolean plain = met ? saved.m_128471_("Plain") : com.hexhaki.piece.server.FamilyServer.couple(this).m_128461_("Partner").isEmpty()
            && CivilianRules.plain(CivilianRules.trade(look), this.seed());
        this.f_19804_.m_135381_(PLAIN, plain ? 1 : 0);
        if (plain && !met && CivilianRules.female(look)) {
            look = CivilianRules.plainLook(true); // (one of the townswomen with no trade, not a cook in her own clothes)
        }
        this.setup(look);
        com.hexhaki.piece.server.AimServer.restored(this);
    }

    /** Whether it stands talking with a player at {@code now}. */
    public boolean inTalk(long now) {
        return this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_();
    }

    /** Talking with {@code with} until {@code until}: it stands and faces them. */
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

    /** On one told to follow their partner who plays: whose side they keep by (a player's id); where they were told to wait. */
    private static final String FOLLOWS = "HexPieceFollows";
    private static final String WAITS = com.hexhaki.piece.server.Homefront.WAITS;

    /** The id of the player whose side they keep by, "" none. */
    public String follows() {
        return this.getPersistentData().m_128461_(FOLLOWS);
    }

    public boolean following() {
        return !this.follows().isEmpty();
    }

    /** By the side of the player of id {@code player} from now on; "": no longer, they stay about where they are. */
    public void follow(String player) {
        CompoundTag data = this.getPersistentData();
        if (player.isEmpty()) {
            if (data.m_128441_(FOLLOWS)) {
                data.m_128473_(FOLLOWS);
                CompoundTag at = new CompoundTag();
                at.m_128405_("X", this.m_20183_().m_123341_());
                at.m_128405_("Y", this.m_20183_().m_123342_());
                at.m_128405_("Z", this.m_20183_().m_123343_());
                data.m_128365_(WAITS, at);
            }
            return;
        }
        data.m_128359_(FOLLOWS, player);
        com.hexhaki.piece.server.Homefront.follows(this);
        data.m_128379_("HexPieceStays", true);
        this.nextWander = 0L;
    }

    /** After the player they keep by; false if there is none about (one no longer their partner is let go). */
    private boolean heels(ServerLevel level, long now) {
        String player = this.follows();
        if (player.isEmpty()) {
            return false;
        }
        if (PathPace.beat(now, this, 40) && !com.hexhaki.piece.server.FamilyServer.partnerOf(this).equals(player)) {
            this.follow("");
            return false;
        }
        if (!(level.m_46003_(java.util.UUID.fromString(player)) instanceof ServerPlayer leads) || !leads.m_6084_() || leads.m_5833_()) {
            return false;
        }
        if (!com.hexhaki.piece.server.Ashore.walks(this, leads, level, now)) {
            Heels.step(this, this.pace, leads, now);
        }
        return true;
    }

    /** Where it lives ({x, y, z}), or null. */
    public int[] home() {
        return this.home;
    }

    public void home(int[] at) {
        this.home = at;
    }

    /** Passing through: on its way to (x, z) until {@code until}. */
    public void travel(double x, double z, long until) {
        this.wayX = x;
        this.wayZ = z;
        this.wayUntil = until;
    }

    /** Its fright (server/Fear): of its own temper, made when it is first asked for (its id is its own by then). */
    public com.hexhaki.piece.server.Fear fear() {
        if (this.fear == null) {
            this.fear = new com.hexhaki.piece.server.Fear(this, SeaTalk.Temper.of(SeaTalk.Speaker.CIVILIAN, this.seed()));
        }
        return this.fear;
    }

    /** It stops running (the Love Kibble). */
    public void calm() {
        this.fear().calm(this.m_9236_().m_46467_());
    }

    /** 5.4.9: it puts up its fists to {@code robber} (npc/Robbery.FIGHT) for a while. */
    public void brawl(LivingEntity robber, long now) {
        this.brawlWith = robber;
        this.brawlUntil = now + CivilianRules.BRAWL_TICKS;
        this.talkWith = null;
        this.calm();
    }

    /** It runs to {@code marine} to report {@code robber} (npc/Robbery.FETCH), or whoever it saw kill (server/Minds). */
    public void fetch(SeaFighter marine, LivingEntity robber, long now) {
        this.fetchMarine = marine;
        this.fetchFor = robber;
        this.fetchUntil = now + CivilianRules.FETCH_TICKS;
        this.talkWith = null;
        this.calm();
    }

    /**
     * 5.4.9: its brawl or its run for a Marine this tick (true: it is busy with it). Brawling, it goes at the robber and punches within
     * reach; it stops when the time is up, the robber is gone or far, and runs once hurt badly. Fetching, it runs to the Marine; there it
     * reports the robber over its head, the Marine answers and goes after them, and it runs from the robber.
     */
    private boolean busy(ServerLevel level, long now) {
        if (this.fear().doomed(now)) {
            this.brawlWith = null; // under a Buster Call no robber matters
            this.fetchMarine = null;
            this.fetchFor = null;
            return false;
        }
        if (this.brawlWith != null) {
            LivingEntity foe = this.brawlWith;
            if (now >= this.brawlUntil || !foe.m_6084_() || foe.m_9236_() != level || this.m_20280_(foe) > 24.0 * 24.0) {
                this.brawlWith = null;
                this.run(foe, now);
                return false;
            }
            this.m_21563_().m_24960_(foe, 30.0F, 30.0F);
            this.pace.chase(this, foe, CivilianRules.RUN_SPEED * 0.85, now, 10);
            if (now >= this.nextPunch && this.m_20280_(foe) <= CivilianRules.PUNCH_REACH * CivilianRules.PUNCH_REACH) {
                this.nextPunch = now + CivilianRules.PUNCH_EVERY;
                this.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND);
                foe.m_6469_(this.m_269291_().m_269333_(this), CivilianRules.PUNCH);
            }
            return true;
        }
        if (this.fetchMarine != null) {
            SeaFighter marine = this.fetchMarine;
            LivingEntity robber = this.fetchFor;
            if (now >= this.fetchUntil || !marine.m_6084_() || marine.m_9236_() != level || robber == null || !robber.m_6084_()) {
                this.fetchMarine = null;
                this.fetchFor = null;
                if (robber != null && robber.m_6084_()) {
                    this.run(robber, now);
                }
                return false;
            }
            if (this.m_20280_(marine) <= CivilianRules.FETCH_REACH * CivilianRules.FETCH_REACH) {
                this.fetchMarine = null;
                this.fetchFor = null;
                com.hexhaki.piece.server.Bubbles.say(this, Robbery.report(this.seed() + (int) now));
                com.hexhaki.piece.server.Bubbles.say(marine, Robbery.marineAnswer(this.seed() + (int) (now / 7)));
                if (robber instanceof ServerPlayer holds && com.hexhaki.piece.server.HoldupServer.called(marine, holds, now)) {
                    this.talkWith = null; // somebody is held up: it goes to see
                } else if (robber instanceof ServerPlayer player) {
                    marine.grudge(player, now + CivilianRules.MARINE_GRUDGE);
                } else {
                    marine.feud(robber, now + CivilianRules.MARINE_GRUDGE);
                }
                this.fear().hear(robber, com.hexhaki.piece.mind.Fright.BLOWS, null, false, now + 40); // (its breath back first)
                return false;
            }
            this.pace.chase(this, marine, CivilianRules.RUN_SPEED, now, 10);
            return true;
        }
        return false;
    }

    /** Runs from {@code from} (a robbery, raiders, a blow): to a house near by, and hides there a while. */
    public void run(LivingEntity from, long now) {
        this.fear().hear(from, com.hexhaki.piece.mind.Fright.BLOWS, null, false, now);
        this.talkWith = null;
    }

    /** Gets out of {@code from}'s way (an insult that scared it): off a little, and an eye on them from there. */
    public void shy(LivingEntity from, long now) {
        this.fear().hear(from, com.hexhaki.piece.mind.Fright.NOISE, null, false, now);
        this.talkWith = null;
    }

    @Override
    protected void m_8024_() {
        if (!(this.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (!this.ready) {
            this.restore();
        }
        long now = level.m_46467_();
        if (PathPace.beat(now, this, 20)) {
            com.hexhaki.piece.server.FamilyServer.npcTick(this, level, now); // carrying, at her time, she gives birth
            com.hexhaki.piece.server.Vigors.tick(this, now);
            com.hexhaki.piece.server.ShipFamily.brush(this, now);
        }
        if (PathPace.beat(now, this, 100)) {
            com.hexhaki.piece.server.SeaShipsServer.crewCheck(this, level);
            com.hexhaki.piece.server.Towns.beat(this, level, now);
            com.hexhaki.piece.server.Homefront.beat(this, level, now);
        }
        com.hexhaki.piece.server.SunServer.watch(this, now);
        com.hexhaki.piece.server.Bedtime.watch(this, now);
        com.hexhaki.piece.server.JewelGifts.watch(this, now);
        if (com.hexhaki.piece.server.Homefront.goes(this, level, now)) {
            this.talkWith = null; // on its way home, as fast as it can
            this.marvels = null;
            return;
        }
        if (this.busy(level, now)) {
            return; // 5.4.9: its fists up to a robber, or running for a Marine
        }
        if (com.hexhaki.piece.server.HoldupServer.drives(this, level, now)) {
            this.talkWith = null; // a gun on it, or a stone in its hand for whoever has one on somebody
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.HakiAwe.drives(this, level, now)) {
            this.marvels = null; // a Conqueror's Haki has gone through it
            return;
        }
        if (com.hexhaki.piece.server.Ashore.shelters(this, level, now)) {
            this.talkWith = null; // out of a guardian's hall, by the stair
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.Bonds.drives(this, level, now)) {
            this.talkWith = null; // something is after their player: behind them, or by their shoulder
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.AimServer.drives(this, level, now)) {
            this.talkWith = null; // learning to shoot, or alone with whatever struck it and a gun in its hand
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.Homefront.rallies(this, level, now)) {
            this.marvels = null; // the island is hot for its player: at their shoulder
            return;
        }
        if (this.fear().drives(level, now)) {
            this.talkWith = null; // running, hiding, at the door to look, or on the way out again
            this.marvels = null;
            return;
        }
        if (com.hexhaki.piece.server.RomanceActs.tick(this, level, now)) {
            return; // 4.7.3: a kiss or a hug asked for
        }
        if (com.hexhaki.piece.server.Hearts.walks(this, level, now)) {
            return; // on a date with their player
        }
        if (com.hexhaki.piece.server.Bedtime.tick(this, level, now)) {
            return; // to bed, and waiting up for their player there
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
        if (com.hexhaki.piece.server.ChoreServer.drives(this, level, now)) {
            return; // at something their player has asked for
        }
        if (this.heels(level, now)) {
            return; // by their player's side
        }
        if (com.hexhaki.piece.server.SunServer.tick(this, level, now)) {
            return; // on the beach
        }
        if (now < this.wayUntil && this.home == null) {
            double dx = this.wayX - this.m_20185_();
            double dz = this.wayZ - this.m_20189_();
            double l = Math.sqrt(dx * dx + dz * dz);
            if (l < 5.0) {
                this.wayUntil = -1;
            } else if (PathPace.beat(now, this, 20) && this.m_21573_().m_26571_()) {
                double leg = Math.min(l, 16.0);
                this.m_21573_().m_26519_(this.m_20185_() + dx / l * leg, this.m_20186_(), this.m_20189_() + dz / l * leg, 0.8);
            }
            return;
        }
        if (now >= this.nextWander && this.m_21573_().m_26571_()) {
            boolean night = !level.m_46461_();
            this.nextWander = now + (night ? 260 : 100) + this.m_217043_().m_188503_(160);
            if (this.getPersistentData().m_128441_(WAITS)) {
                CompoundTag at = this.getPersistentData().m_128469_(WAITS); // told to wait: about that spot
                this.m_21573_().m_26519_(at.m_128451_("X") + 0.5 + this.m_217043_().m_188500_() * 6.0 - 3.0, at.m_128451_("Y"),
                    at.m_128451_("Z") + 0.5 + this.m_217043_().m_188500_() * 6.0 - 3.0, 0.7);
                return;
            }
            if (this.home != null) {
                double[] to = com.hexhaki.piece.town.Town.stroll(this.m_20185_() - this.home[0] - 0.5, this.m_20189_() - this.home[2] - 0.5,
                    com.hexhaki.piece.town.Town.about(this.trade(), night), this.m_217043_().m_188500_(), this.m_217043_().m_188500_());
                this.m_21573_().m_26519_(this.home[0] + 0.5 + to[0], this.m_20186_(), this.home[2] + 0.5 + to[1], 0.7);
                return;
            }
            double angle = this.m_217043_().m_188500_() * Math.PI * 2;
            double reach = 3 + this.m_217043_().m_188500_() * 6;
            this.m_21573_().m_26519_(this.m_20185_() + Math.cos(angle) * reach, this.m_20186_(), this.m_20189_() + Math.sin(angle) * reach, 0.7);
        }
    }

    /** 4.7.2: turns to look at {@code other} a moment (a famous player passing: server/NpcBarks). */
    public void glance(LivingEntity other) {
        if (!this.fear().on()) {
            this.m_21563_().m_24960_(other, 30.0F, 30.0F);
        }
    }

    /** Whether it is running or hiding now. */
    public boolean running() {
        return this.fear != null && this.fear.on() || com.hexhaki.piece.server.Bonds.on(this);
    }

    /** Struck, it runs from whoever struck it. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        boolean hurt = super.m_6469_(source, com.hexhaki.piece.server.ShipFamily.spared(this, source, amount));
        if (hurt) {
            com.hexhaki.piece.server.Homefront.struck(this);
        }
        if (hurt && source.m_7639_() instanceof LivingEntity attacker && attacker != this && this.m_9236_() != null) {
            if (attacker == this.brawlWith && this.m_21223_() > this.m_21233_() * CivilianRules.BRAWL_HURT) {
                return hurt; // 5.4.9: its fists up, it takes a blow and fights on
            }
            if (this.fear().stands(attacker)) {
                return hurt; // he stands before somebody weaker: he takes it, and stays
            }
            this.brawlWith = null;
            this.run(attacker, this.m_9236_().m_46467_());
            if (this.m_6084_()) {
                com.hexhaki.piece.server.NpcBarks.event(this, "hurt", 0.7); // 4.7.2: struck
            }
        }
        return hurt;
    }

    /** A passer-by goes when no one is near; a village's own stay, and a ship's passengers go with their ship alone. */
    @Override
    public boolean m_6785_(double distanceSqr) {
        return !this.getPersistentData().m_128471_("HexPieceStays") && !this.getPersistentData().m_128441_(com.hexhaki.piece.server.SeaShipsServer.CREW);
    }

    /** A passenger of one of the sea's own ships is never saved, as the ship is not: they are gone together, never left behind at sea. */
    @Override
    public boolean m_142391_() {
        return !com.hexhaki.piece.server.SeaShipsServer.sails(this) && super.m_142391_();
    }
}
