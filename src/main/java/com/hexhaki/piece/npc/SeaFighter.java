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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.armor.GrandFleet;
import com.hexhaki.piece.server.ProfileServer;
import com.hexhaki.piece.server.StyleCombat;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.Slot;
import com.hexhaki.piece.style.StyleMove;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.server.HakiSlashes;
import com.hexhaki.piece.server.SwordServer;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordCombo;
import com.hexhaki.piece.sword.SwordMove;
import com.hexhaki.piece.sword.SwordRules;
import com.hexhaki.piece.sword.SwordSounds;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A pirate or a marine (its side is its entity type). Grunts, officers and captains ({@link SeaRules}), each with a look (a skin, a man or
 * a woman) and a fighting style of its side. It hunts the other side's fighters and the players who sail under the other flag (and whoever
 * strikes it), and fights with the very moves players do: the same strings, signatures and specials, landed through the same combat ({@link
 * StyleCombat}) and drawn with the same choreography on every client.
 */
public class SeaFighter extends PathfinderMob implements SeaNpc, Wed, Bathes, com.hexhaki.piece.world.Seas.Born, com.hexhaki.piece.haki.Strike.Thrower {
    static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** The player it is married to ({@link Wed}). */
    static final EntityDataAccessor<String> WED = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135030_);
    static final EntityDataAccessor<Integer> STYLE = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** The move under way (its ordinal + 1; 0: none) and the game tick it began (mod 2^30), for every client's pose. */
    static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> MOVE_START = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** 2.1.4: a swordsman's katana (ordinal + 1; 0 none), what its sword is doing (SwordAnims) and since when (mod 2^30). */
    static final EntityDataAccessor<Integer> KATANA = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SWORD = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** 5.6.7: a Marine's gun (ordinal + 1; 0 none: npc/MarineGuns) and when it shouldered it (game ticks mod 2^30; -1 lowered). */
    static final EntityDataAccessor<Integer> GUN = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> AIM_AT = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SWORD_START = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** 2.3.3: what it is doing with its body while idle ({@link Gesture} ordinal) and since when (game ticks mod 2^30). */
    static final EntityDataAccessor<Integer> GESTURE = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> GESTURE_START = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** The swimwear it has on ({@link Swim#outfit}), 0: its own clothes. */
    static final EntityDataAccessor<Integer> SWIMWEAR = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** The jewels it wears (jewel/Wear.pack). */
    static final EntityDataAccessor<Integer> JEWELS = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    /** In the ranks (server/LandingServer), as every client sees it: on its own, at attention, or marching in step. */
    static final EntityDataAccessor<Integer> DRILL = SynchedEntityData.m_135353_(SeaFighter.class, EntityDataSerializers.f_135028_);
    public static final int FREE = 0;
    public static final int STANDS = 1;
    public static final int MARCHES = 2;
    static final String SAVED = "HexPieceFighter";

    private boolean ready;
    private StyleMove move;
    /** The blow it has settled on next, before it throws it (Visual Haki sees it coming: {@link #next}); null: not yet. */
    private StyleMove planned;
    private long moveStart;
    private Slot nextString = Slot.M1_1;
    private long nextAttack;
    private long nextWander;
    private long nextGesture = -1;
    private long gestureStart;
    /** When it looks for its way again. */
    private final PathPace pace = new PathPace();
    LivingEntity foe;
    private final Map<StyleMove, Long> cooldowns = new EnumMap<>(StyleMove.class);
    private final Set<Integer> struck = new HashSet<>();
    // 2.1.4: the swordsman's sword (the same strings, cut windows and swept blade as a player's: SwordCombo, SwordServer.sweep)
    private SwordMove swordMove;
    private long swordStart;
    private SwordMove swordLast;
    private long swordLastEnd = -100000;
    private boolean drawn;
    /** When it began to take a mace off its back (nothing else is done until it is in the hand); -1: not now. */
    private long patrolDrawStart = -1;
    private long sheathingUntil = -1;
    private long idleSince;
    private long chargeStart = -1;
    private int chargeFor;
    private boolean chargeDrew;
    private long releaseStart = -1;
    private double releaseCharge;
    private long slashReady;
    private final java.util.List<Set<Integer>> swordStruck = new java.util.ArrayList<>();
    /** 2.2.9: what has been heard of what its sword is doing (the same beats as a player's: SwordSounds). */
    private final SwordSounds.Cursor swordHeard = new SwordSounds.Cursor();
    private final Set<Integer> releaseStruck = new HashSet<>();
    /** 2.3.6: when its sword's cut was met in a clash (the recoil plays from then; -1 none). */
    private long clashAt = -1;
    /**
     * The one it is talking with and until when (it stands and faces them); the player it sails with (their UUID, "" none;
     * server/SeaTalkServer), whether it follows them, the player it holds a grudge against (an insult it took to heart: it fights them,
     * flag or not) and until when.
     */
    private long talkUntil = -1;
    private LivingEntity talkWith;
    /** 4.2.7: running for its life from (a pirate from an Admiral), until. */
    private LivingEntity runFrom;
    private long runUntil = -1;
    /** 4.2.7: how near an Admiral sends a pirate running (blocks), for how long (ticks), how fast. */
    static final double TERROR = 16.0;
    static final int TERROR_RUN = 100;
    static final double TERROR_SPEED = 1.4;
    private String leader = "";
    private boolean following;
    private ServerPlayer leaderSeen;
    private String grudge = "";
    /** 4.3.0: an island event's quarrel: whom, until. */
    private LivingEntity feud;
    private long feudUntil = -1;
    private long grudgeUntil = -1;
    /**
     * 6.0.7: called in from out of sight (server/Arrivals): the player it hunts ("" none) or the spot it marches to, until when; it
     * walks there and takes them on once it sees them, and so never appears beside them.
     */
    private String huntFor = "";
    private boolean marchTo;
    private double marchX;
    private double marchZ;
    private long marchUntil = -1;
    private long nextMarch;
    /** 6.0.7: how far one leg of a march goes (blocks), how fast it walks, how near a spot it stops. */
    static final double MARCH_LEG = 24.0;
    static final double MARCH_SPEED = 1.1;
    static final double MARCH_THERE = 4.0;
    static final String SAILS = "HexPieceSails";

    public SeaFighter(EntityType<? extends SeaFighter> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, SeaRules.HEALTH[0])
            .m_22268_(Attributes.f_22279_, SeaRules.SPEED[0])
            .m_22268_(Attributes.f_22277_, 32.0)
            .m_22268_(Attributes.f_22278_, 0.15);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(LOOK, 0);
        this.f_19804_.m_135372_(WED, "");
        this.f_19804_.m_135372_(STYLE, FightingStyle.BLACK_LEG.ordinal());
        this.f_19804_.m_135372_(MOVE, 0);
        this.f_19804_.m_135372_(MOVE_START, 0);
        this.f_19804_.m_135372_(KATANA, 0);
        this.f_19804_.m_135372_(SWORD, 0);
        this.f_19804_.m_135372_(SWORD_START, 0);
        this.f_19804_.m_135372_(GUN, 0);
        this.f_19804_.m_135372_(AIM_AT, -1);
        this.f_19804_.m_135372_(GESTURE, 0);
        this.f_19804_.m_135372_(GESTURE_START, 0);
        this.f_19804_.m_135372_(SWIMWEAR, 0);
        this.f_19804_.m_135372_(JEWELS, 0);
        this.f_19804_.m_135372_(DRILL, FREE);
    }

    @Override
    protected void m_8099_() {
        this.f_21345_.m_25352_(0, new FloatGoal(this));
        this.f_21345_.m_25352_(7, new Glances.AtPlayer(this));
        this.f_21345_.m_25352_(8, new Glances.About(this));
    }

    @Override
    public Faction faction() {
        return this.m_6095_() == PieceEntities.MARINE.get() ? Faction.MARINE : Faction.PIRATE;
    }

    @Override
    public int rank() {
        return SeaRules.rankOf(this.look());
    }

    public int look() {
        return this.f_19804_.m_135370_(LOOK);
    }

    public boolean female() {
        return SeaRules.female(this.look());
    }

    public FightingStyle style() {
        return FightingStyle.byOrdinal(this.f_19804_.m_135370_(STYLE));
    }

    /** 2.3.6: MOVE while it recoils from a clash (no move: its recoil, from MOVE_START). */
    public static final int CLASH_MOVE = -1;

    /** 2.3.6: recoiling from a clash, as every client sees it (since {@link #shownStart}). */
    public boolean shownClash() {
        return this.f_19804_.m_135370_(MOVE) == CLASH_MOVE;
    }

    /** The move under way as every client sees it (null: none), and since when (game ticks mod 2^30). */
    public StyleMove shownMove() {
        int ordinal = this.f_19804_.m_135370_(MOVE);
        return ordinal <= 0 ? null : StyleMove.byOrdinal(ordinal - 1);
    }

    public int shownStart() {
        return this.f_19804_.m_135370_(MOVE_START);
    }

    /** 2.1.4: its katana (null: none). */
    /** 2.4.5: blocks its katana's cuts reach past the path's blade (range by sword), 0 with none. */
    static double reach(Katana katana) {
        return katana == null ? 0.0 : katana.reach();
    }

    public Katana katana() {
        int k = this.f_19804_.m_135370_(KATANA);
        return k <= 0 ? null : Katana.byOrdinal(k - 1);
    }

    /** 2.1.4: what its sword is doing (SwordAnims) and since when (game ticks mod 2^30). */
    public int shownSword() {
        return this.f_19804_.m_135370_(SWORD);
    }

    public int shownSwordStart() {
        return this.f_19804_.m_135370_(SWORD_START);
    }

    /** Its gesture as every client sees it (NONE: none), and since when (game ticks mod 2^30). */
    @Override
    public Gesture gesture() {
        return Gesture.byOrdinal(this.f_19804_.m_135370_(GESTURE));
    }

    @Override
    public int gestureStart() {
        return this.f_19804_.m_135370_(GESTURE_START);
    }

    void setGesture(Gesture gesture, long now) {
        this.f_19804_.m_135381_(GESTURE, gesture.ordinal());
        this.f_19804_.m_135381_(GESTURE_START, (int) (now & 0x3FFFFFFF));
        this.gestureStart = now;
    }

    /**
     * With no foe, now and then, standing still, a gesture of its side's ({@link Gesture#pick}); it stands for it (no wandering off
     * mid-gesture) and is gone the moment a foe is found. Otherwise it wanders as before. True if it is standing for a gesture.
     */
    boolean idle(long now) {
        if (this.nextGesture < 0) {
            this.nextGesture = now + Gesture.pause(this.m_217043_().m_188500_());
        }
        Gesture shown = this.gesture();
        if (shown != Gesture.NONE) {
            if (shown.down() || !shown.over(now - this.gestureStart)) { // (one in the sun is server/SunServer's)
                return true;
            }
            this.setGesture(Gesture.NONE, now);
            this.nextGesture = now + Gesture.pause(this.m_217043_().m_188500_());
        }
        if (now >= this.nextGesture && this.m_21573_().m_26571_() && this.shownSword() == com.hexhaki.piece.sword.SwordAnims.NONE
            && this.m_20096_() && !this.m_20069_()) {
            this.setGesture(Gesture.pick(this.faction(), this.rank(), this.m_217043_().m_188500_()), now);
            this.m_21573_().m_26573_();
            return true;
        }
        return false;
    }

    @Override
    public int seed() {
        return this.m_20148_().hashCode();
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

    /** A good look round where it stands, or done with it. */
    public void looksAbout(boolean about) {
        long now = this.m_9236_().m_46467_();
        if (about) {
            this.setGesture(Gesture.LOOKOUT, now);
        } else {
            this.endGesture(now);
        }
    }

    /** {@link #FREE}, {@link #STANDS} or {@link #MARCHES}. */
    public int drill() {
        return this.f_19804_.m_135370_(DRILL);
    }

    public void drill(int drill) {
        if (this.drill() != drill) {
            this.f_19804_.m_135381_(DRILL, drill);
        }
    }

    /** In a kiss or a hug it is not pushed, and pushes no one: the two stand closer than bodies do; nor on a gangway (nothing under it). */
    @Override
    public boolean m_6094_() {
        if (com.hexhaki.piece.server.Kin.alone(this)) {
            return false; // nobody shoves the family of whoever is away
        }
        return !this.gesture().together() && !this.m_20068_() && super.m_6094_();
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

    @Override
    public void act(Gesture gesture, long now) {
        this.setGesture(gesture, now);
        if (gesture == Gesture.NONE) {
            this.nextGesture = now + Gesture.pause(this.m_217043_().m_188500_());
        }
    }

    /** 2.3.3: any gesture dropped at once (a foe found, a move begun). */
    void endGesture(long now) {
        if (this.gesture() != Gesture.NONE) {
            this.setGesture(Gesture.NONE, now);
            this.nextGesture = now + Gesture.pause(this.m_217043_().m_188500_());
        }
    }

    /** How far round nobody else of a crew looks the same as one who joins it (blocks). */
    private static final double CREW = 48.0;

    /**
     * Made what it is: its look (so its rank; another of that rank if one of its side near wears it), its style; its health and speed to its
     * rank; named; kept in its saved data.
     */
    public void setup(int wanted, FightingStyle style) {
        java.util.Set<Integer> worn = new java.util.HashSet<>();
        for (SeaFighter other : this.m_9236_().m_45976_(SeaFighter.class, this.m_20191_().m_82400_(CREW))) {
            if (other != this && other.faction() == this.faction()) {
                worn.add(other.look());
            }
        }
        int look = SeaRules.fresh(wanted, worn::contains);
        this.setup(look, style, style.sword() ? SeaRules.katana(SeaRules.rankOf(look), this.m_217043_().m_188503_(64)) : null);
    }

    /** 4.5.3: its rank in the players' tables (SeaRules.seaRank; -1 before setup). */
    private int seaRank = -1;

    @Override
    public int seaRank() {
        return this.seaRank >= 0 ? this.seaRank : this.rank() * 2;
    }

    /** How far out it was born (world/Seas.far, blocks). */
    private double far;

    /** How many times the health of one born in the world's middle. */
    public double hardy() {
        return com.hexhaki.piece.world.Seas.health(this.far);
    }

    @Override
    public double might() {
        return com.hexhaki.piece.world.Seas.damage(this.far);
    }

    @Override
    public double worth() {
        return com.hexhaki.piece.world.Seas.worth(this.far);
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

    /** Married, the name tag has the name alone, the player's over it; the rank is theirs still. */
    @Override
    public void wed(String player) {
        this.f_19804_.m_135381_(WED, player);
        com.hexhaki.piece.server.Vigors.set(this, !player.isEmpty());
        this.m_6593_(com.hexhaki.piece.chat.Chat.of(player.isEmpty() ? this.title() : SeaNames.given(this.m_20148_().hashCode(), this.female())));
    }

    @Override
    public double born() {
        return SeaRules.health(this.seaRank) * this.hardy();
    }

    /** 4.5.3: its name (its rank). */
    public String title() {
        return SeaRules.seaTitle(this.faction(), this.seaRank());
    }

    public void setup(int look, FightingStyle style, Katana katana) {
        this.setup(look, style, katana, -1);
    }

    /** As above, with its rank ({@code seaRank} -1: rolled within its look's tier, the higher rarer). */
    public void setup(int look, FightingStyle style, Katana katana, int seaRank) {
        int rank = SeaRules.rankOf(look);
        this.seaRank = seaRank >= 0 && SeaRules.tierOf(seaRank) == rank ? seaRank : SeaRules.seaRank(rank, this.m_217043_().m_188500_());
        this.f_19804_.m_135381_(LOOK, look);
        this.f_19804_.m_135381_(STYLE, style.ordinal());
        this.f_19804_.m_135381_(KATANA, katana == null ? 0 : katana.ordinal() + 1);
        // as strong as the sea they were born in made them (world/Seas), wherever they go since
        CompoundTag born = this.getPersistentData().m_128469_(SAVED);
        this.far = born.m_128441_("Far") ? born.m_128459_("Far") : com.hexhaki.piece.server.SeasServer.far(this.m_9236_(), this.m_20185_(),
            this.m_20189_());
        // one who is married comes back into the world with the wounds they left it with
        String spouse = com.hexhaki.piece.server.FamilyServer.spouse(this);
        float whole = spouse.isEmpty() || !this.getPersistentData().m_128441_(SAVED) ? 1.0F : this.m_21223_() / Math.max(1.0F, this.m_21233_());
        this.m_21051_(Attributes.f_22276_).m_22100_(this.born());
        this.m_21051_(Attributes.f_22279_).m_22100_(SeaRules.SPEED[rank]);
        this.m_21153_(this.m_21233_() * whole);
        this.wed(spouse);
        CompoundTag saved = new CompoundTag();
        saved.m_128405_("Look", look);
        saved.m_128347_("Far", this.far);
        saved.m_128405_("Rank", this.seaRank);
        saved.m_128405_("Style", style.code());
        saved.m_128405_("Katana", katana == null ? -1 : katana.ordinal());
        // 5.6.7: a bare-handed Marine may carry a gun (npc/MarineGuns): in its hand, where everyone sees it
        CompoundTag before = this.getPersistentData().m_128469_(SAVED);
        com.hexhaki.piece.gun.Gun gun = this.faction() != Faction.MARINE || style.sword() ? null
            : before.m_128441_("Gun") ? (before.m_128451_("Gun") < 0 ? null : com.hexhaki.piece.gun.Gun.values()[Math.min(before.m_128451_("Gun"),
                com.hexhaki.piece.gun.Gun.values().length - 1)])
            : MarineGuns.gun(rank, this.m_217043_().m_188500_(), this.m_217043_().m_188500_());
        saved.m_128405_("Gun", gun == null ? -1 : gun.ordinal());
        this.f_19804_.m_135381_(GUN, gun == null ? 0 : gun.ordinal() + 1);
        if (gun != null && this.m_6844_(EquipmentSlot.MAINHAND).m_41619_()) {
            this.m_8061_(EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(PieceItems.GUNS.get(gun).get()));
        }
        this.getPersistentData().m_128365_(SAVED, saved);
        // A Marine wears the Navy's issue, the Grand Fleet's Marine Recruit (top, legwear, footwear), whenever its chest is bare (a fresh
        // Marine, or one loaded from a save whose clothing is gone): one it is already dressed in is kept
        if (this.faction() == Faction.MARINE && this.m_6844_(EquipmentSlot.CHEST).m_41619_()) {
            EquipmentSlot[] slots = {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            GrandFleet.Slot[] pieces = {GrandFleet.Slot.CHEST, GrandFleet.Slot.LEGS, GrandFleet.Slot.FEET};
            for (int i = 0; i < slots.length; i++) {
                this.m_8061_(slots[i], PieceItems.stack(new GrandFleet.Piece(GrandFleet.Outfit.MARINE_RECRUIT, pieces[i])));
            }
        }
        this.ready = true;
    }

    /** After a load (or a first tick with nothing set): what it was, from its saved data, or a grunt of a style of its side. */
    void restore() {
        CompoundTag data = this.getPersistentData();
        if (data.m_128441_(SAILS)) {
            CompoundTag sails = data.m_128469_(SAILS);
            this.leader = sails.m_128461_("Leader");
            this.following = sails.m_128471_("Following") && !this.leader.isEmpty();
        }
        com.hexhaki.piece.server.JewelGifts.restored(this);
        if (data.m_128441_(SAVED)) {
            CompoundTag saved = data.m_128469_(SAVED);
            FightingStyle style = FightingStyle.byCode(saved.m_128451_("Style"));
            if (!java.util.Arrays.asList(SeaRules.styles(this.faction())).contains(style)) {
                // 3.5.7: a fighter of a style no longer fought (Fishman Karate gone, Iron Fist being remade) takes another of its side's
                FightingStyle[] styles = SeaRules.styles(this.faction());
                style = styles[this.m_217043_().m_188503_(styles.length)];
            }
            Katana katana = saved.m_128441_("Katana") ? Katana.byOrdinal(saved.m_128451_("Katana")) : null;
            if (style.sword() && (katana == null || !katana.patrol() && this.leader.isEmpty()
                && com.hexhaki.piece.server.FamilyServer.spouse(this).isEmpty())) {
                // the crews carry their own blades (Katana.patrol); whoever is married or sails with a player keeps the one they are known by
                katana = SeaRules.katana(SeaRules.rankOf(saved.m_128451_("Look")), this.m_217043_().m_188503_(64));
            }
            this.setup(saved.m_128451_("Look"), style, katana, saved.m_128441_("Rank") ? saved.m_128451_("Rank") : -1);
        } else {
            FightingStyle[] styles = SeaRules.styles(this.faction());
            this.setup(SeaRules.look(0, this.m_217043_().m_188503_(16)), styles[this.m_217043_().m_188503_(styles.length)]);
        }
    }

    boolean ally(LivingEntity other) {
        if (this.grudged(other)) {
            return false;
        }
        // 4.2.6: the player it sails with is its ally whatever their flag (the Love Kibble: theirs, a Marine sailing with a pirate), and so
        // are the others who sail with them
        if (!this.leader.isEmpty() && (other instanceof ServerPlayer player && this.leader.equals(player.m_20148_().toString())
            || other instanceof SeaFighter fighter && this.leader.equals(fighter.leader))) {
            return true;
        }
        // 4.2.9: a player wanted where they are is no Marine's ally, whatever their flag
        if (this.faction() == Faction.MARINE && other instanceof ServerPlayer wanted && com.hexhaki.piece.server.WantedServer.hunted(wanted)) {
            return false;
        }
        if (other instanceof SeaFighter fighter) {
            return fighter.faction() == this.faction();
        }
        return other instanceof ServerPlayer player && ProfileServer.of(player).faction() == this.faction();
    }

    /**
     * Someone it fights: the other side's fighters, players under the other flag (not in creative; for a Marine, only with a bounty on them or
     * wanted where they are), or whoever it is already after.
     */
    boolean foe(LivingEntity other) {
        if (other == null || other == this || !other.m_6084_() || other.m_5833_() || this.ally(other) || this.dreads(other)) {
            return false;
        }
        if (other instanceof Player player && player.m_7500_()) {
            return false;
        }
        if (other == this.foe || this.grudged(other)) {
            return true;
        }
        // one who put their gun down and left as they were told is left in peace for a while
        if (this.faction() == Faction.MARINE && com.hexhaki.piece.server.HoldupServer.truce(other, this.m_9236_().m_46467_())) {
            return false;
        }
        // Fuku Fuku's Disguise: a grunt or an officer takes no notice of a player in plain clothes (a captain sees through it; a fight
        // already on stays on)
        if (this.rank() < 2 && other instanceof ServerPlayer disguised && com.hexhaki.piece.server.FukuKit.disguised(disguised)) {
            return false;
        }
        // A Marine hunts a player wanted where they are
        if (this.faction() == Faction.MARINE && other instanceof ServerPlayer wanted && com.hexhaki.piece.server.WantedServer.hunted(wanted)) {
            return true;
        }
        if (other instanceof SeaFighter fighter) {
            return fighter.faction() == this.faction().enemy();
        }
        if (!(other instanceof ServerPlayer player)) {
            return false;
        }
        com.hexhaki.piece.PieceProfile profile = ProfileServer.of(player);
        return SeaRules.after(this.faction(), profile.faction(), profile.renown());
    }

    LivingEntity findFoe() {
        LivingEntity hurtBy = this.m_21188_();
        if (hurtBy != null && this.foeOrRevenge(hurtBy) && hurtBy.m_20280_(this) < SeaRules.CHASE * SeaRules.CHASE) {
            return hurtBy;
        }
        // 4.1.9: sailing with a player: whoever strikes them
        ServerPlayer leader = this.leaderSeen;
        if (leader != null && leader.m_6084_()) {
            LivingEntity attacker = leader.m_21188_();
            if (attacker != null && attacker != this && this.foeOrRevenge(attacker) && attacker.m_20280_(this) < SeaRules.CHASE * SeaRules.CHASE) {
                return attacker;
            }
        }
        // and whatever is after them or their family; one who loves a player stands by them just the same
        LivingEntity after = com.hexhaki.piece.server.Bonds.foe(com.hexhaki.piece.server.Bonds.captain(this), this, SeaRules.CHASE);
        if (after != null && this.foeOrRevenge(after)) {
            return after;
        }
        AABB around = this.m_20191_().m_82400_(SeaRules.SIGHT);
        List<LivingEntity> about = this.m_9236_().m_6443_(LivingEntity.class, around, this::foe);
        about.sort(java.util.Comparator.comparingDouble(other -> other.m_20280_(this)));
        long now = this.m_9236_().m_46467_();
        for (int i = 0; i < Math.min(3, about.size()); i++) {
            LivingEntity other = about.get(i);
            // the one it is after already (npc/Wits follows whether it still sees them), one it hears behind it, or one it sees
            if (other == this.foe || other.m_20280_(this) < HEARS * HEARS || com.hexhaki.piece.server.Minds.sees(this, other, false, now)) {
                return other;
            }
        }
        return null;
    }

    /** So near it knows of a foe without seeing them (blocks). */
    static final double HEARS = 4.0;

    boolean foeOrRevenge(LivingEntity other) {
        if (other == null || !other.m_6084_() || other.m_5833_() || this.ally(other) || this.dreads(other)) {
            return false;
        }
        return !(other instanceof Player player && player.m_7500_());
    }

    /** 4.9.0: its own wandering toward (x, y, z). */
    void wander(double x, double y, double z) {
        this.m_21573_().m_26519_(x, y, z, 0.8);
    }

    /** 4.6.5: true while something else drives this fighter this tick (its brain then rests). */
    boolean paused(ServerLevel level, long now) {
        return false;
    }

    /** 4.7.2: turns to {@code other} and does {@code gesture} now (a salute to a great officer: server/NpcBarks). */
    public void greet(LivingEntity other, Gesture gesture) {
        if (this.foe != null || this.move != null || this.m_9236_() == null || this.gesture().down()) {
            return;
        }
        this.face(other);
        this.f_20885_ = this.f_20883_;
        if (gesture != null && gesture != Gesture.NONE) {
            this.setGesture(gesture, this.m_9236_().m_46467_());
        }
    }

    /** 4.7.2: whether it is fighting or running now (no words of greeting then). */
    public boolean busy() {
        return this.foe != null || this.move != null || this.runFrom != null;
    }

    /** How it goes about a fight. */
    private Wits wits;

    private Wits wits() {
        if (this.wits == null) {
            this.wits = new Wits(this);
        }
        return this.wits;
    }

    /** Until when it is one of a squad sent after somebody: it stands more than it would alone. */
    private long sentUntil = -1;

    boolean sent(long now) {
        return now < this.sentUntil;
    }

    /** Whether it stands a fight whatever the odds: a ship's crew at their posts, a landing force, an event's own, those at home aboard. */
    boolean resolved() {
        net.minecraft.nbt.CompoundTag data = this.getPersistentData();
        return data.m_128441_(com.hexhaki.piece.server.SeaShipsServer.CREW) || data.m_128441_(com.hexhaki.piece.server.WorldEvents.TAG)
            || com.hexhaki.piece.server.SiegeServer.foe(this) || com.hexhaki.piece.server.LandingServer.marked(this)
            || com.hexhaki.piece.fleet.Decks.aboard(this) != null;
    }

    /** Whether it runs for its life now. */
    boolean running() {
        return this.runFrom != null;
    }

    /** Whether whoever it was after has nothing more to fear of it: it runs, or has given itself up. */
    public boolean fleeing() {
        return this.runFrom != null || this.wits != null && this.wits.yields();
    }

    public ServerPlayer leaderNow() {
        return this.leaderSeen;
    }

    /** After {@code other}, at most every {@code least} ticks a new way. */
    void near(LivingEntity other, double speed, long now, int least) {
        this.pace.chase(this, other, speed, now, least);
    }

    void near(double x, double y, double z, double speed, long now, int least) {
        this.pace.go(this, x, y, z, speed, now, least);
    }

    /** At its foe {@code distance} off: straight, or round to a side of its own when others go for them too. */
    private void closes(double distance, long now) {
        double speed = this.rank() == 0 ? 1.15 : 1.25;
        double[] side = this.wits().side(this.foe, distance);
        if (side != null) {
            this.pace.go(this, side[0], side[1], side[2], speed, now, 8);
        } else {
            this.pace.chase(this, this.foe, speed, now, 5);
        }
    }

    /** It has lost its foe: it lets them be. */
    void lose(long now) {
        this.foe = null;
        this.endGesture(now);
        this.nextWander = now + 60;
    }

    /** Whether nothing of its own blow is under way. */
    private boolean still() {
        return this.move == null && this.swordMove == null && this.chargeStart < 0 && this.releaseStart < 0 && this.clashAt < 0;
    }

    /** 5.6.7: its gun (null: none). */
    public com.hexhaki.piece.gun.Gun gun() {
        int g = this.f_19804_.m_135370_(GUN);
        return g <= 0 || g > com.hexhaki.piece.gun.Gun.values().length ? null : com.hexhaki.piece.gun.Gun.values()[g - 1];
    }

    /** When it shouldered its gun (game ticks mod 2^30), or -1 while it is lowered. */
    public int aimedAt() {
        return this.f_19804_.m_135370_(AIM_AT);
    }

    private long gunLoaded;

    /**
     * A Marine who sees somebody held up (server/HoldupServer): near enough to be heard and no nearer, its own gun up at whoever does it, and
     * not a shot before theirs; true while it does.
     */
    private boolean wards(long now) {
        com.hexhaki.piece.server.HoldupServer.Guard guard = this.faction() == Faction.MARINE ? com.hexhaki.piece.server.HoldupServer.guard(this, now) : null;
        if (guard == null) {
            int at = this.aimedAt();
            if (at >= 0 && (at & MarineGuns.GUARD) != 0) { // it is up already, should there be a fight now
                boolean fires = this.foe != null && !com.hexhaki.piece.server.HoldupServer.byHand(this.foe, now);
                this.f_19804_.m_135381_(AIM_AT, fires ? (int) (now - MarineGuns.AIM / 2 & 0x3FFFFFFF) : -1);
            }
            return false;
        }
        this.foe = null;
        this.talkWith = null;
        this.wits().forget();
        ServerPlayer player = guard.player();
        double distance = Math.sqrt(player.m_20280_(this));
        if (distance > guard.most()) {
            this.pace.chase(this, player, 1.15, now, 10);
        } else {
            this.m_21573_().m_26573_();
            this.m_21566_().m_24988_(distance < guard.least() ? -0.6F : 0.0F, 0.0F);
        }
        this.face(player);
        if (this.gun() == null) {
            return true;
        }
        if (this.gesture() != Gesture.NONE && this.gesture() != Gesture.ORDER) {
            this.endGesture(now);
        }
        if (this.gesture() == Gesture.NONE && this.aimedAt() < 0) {
            this.f_19804_.m_135381_(AIM_AT, (int) (now & 0x3FFFFFFF) | MarineGuns.GUARD);
            com.hexhaki.piece.PieceSounds.play(this, com.hexhaki.piece.gun.GunSounds.COCK, 0.7F, 1.0F);
        } else if (this.gesture() == Gesture.ORDER) {
            this.f_19804_.m_135381_(AIM_AT, -1);
        }
        return true;
    }

    /**
     * 5.6.7: a Marine's gun at its foe {@code distance} blocks off: in reach and in sight, it holds off (aboard its ship: its post),
     * shoulders the gun, fires one ball at the foe's body a little off true (npc/MarineGuns.spread) and loads again; true while it does.
     * Too near, too far or out of sight: false (its fists, or it closes in).
     */
    boolean gunner(ServerLevel level, long now, double distance) {
        if (com.hexhaki.piece.server.HoldupServer.byHand(this.foe, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return false; // nobody has fired yet: neither does it
        }
        if (com.hexhaki.piece.server.Clashes.staggered(this, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return false; // knocked back by a clash: the gun comes up again once that has passed
        }
        com.hexhaki.piece.gun.Gun gun = this.gun();
        if (distance < MarineGuns.CLOSE || distance > MarineGuns.RANGE || !this.m_142582_(this.foe)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return false;
        }
        boolean aboard = this.getPersistentData().m_128441_(com.hexhaki.piece.server.SeaShipsServer.CREW);
        if (aboard || distance < MarineGuns.HOLD) {
            this.m_21573_().m_26573_();
        } else {
            this.pace.chase(this, this.foe, 1.0, now, 5);
        }
        this.face(this.foe);
        if (now < this.gunLoaded) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return true;
        }
        int at = this.aimedAt();
        int tick = (int) (now & 0x3FFFFFFF);
        if (at < 0) {
            this.f_19804_.m_135381_(AIM_AT, tick);
            com.hexhaki.piece.PieceSounds.play(this, com.hexhaki.piece.gun.GunSounds.COCK, 0.8F, 1.0F);
            return true;
        }
        if (((tick - at) & 0x3FFFFFFF) < MarineGuns.AIM) {
            return true;
        }
        Vec3 body = this.foe.m_20182_().m_82520_(0.0, this.foe.m_20206_() * 0.55, 0.0); // its body, never its head
        Vec3 eye = this.m_146892_();
        Vec3 way = body.m_82546_(eye).m_82541_();
        Vec3 muzzle = eye.m_82549_(way.m_82490_(0.8)).m_82520_(0.0, -0.25, 0.0);
        double off = Math.toRadians(MarineGuns.spread(distance));
        double yaw = Math.atan2(way.f_82481_, way.f_82479_) + (this.m_217043_().m_188500_() - this.m_217043_().m_188500_()) * off;
        double pitch = Math.asin(Math.max(-1.0, Math.min(1.0, way.f_82480_))) + (this.m_217043_().m_188500_() - this.m_217043_().m_188500_()) * off * 0.7;
        Vec3 dir = new Vec3(Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch), Math.sin(yaw) * Math.cos(pitch));
        if (!this.wits().clear(eye, way, distance)) {
            this.wits().steps(now); // one of its own is in the line: a step aside, and it holds its fire
            return true;
        }
        com.hexhaki.piece.server.GunShots.fire(this, gun, muzzle, dir, false);
        com.hexhaki.piece.PieceSounds.play(this, com.hexhaki.piece.gun.GunSounds.SHOT, 1.6F, 1.0F);
        this.f_19804_.m_135381_(AIM_AT, -1);
        this.gunLoaded = now + MarineGuns.reload(gun);
        return true;
    }

    void face(LivingEntity target) {
        double dx = target.m_20185_() - this.m_20185_();
        double dz = target.m_20189_() - this.m_20189_();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        this.m_146922_(yaw);
        this.f_20883_ = yaw;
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
            com.hexhaki.piece.server.SeaShipsServer.crewCheck(this, level); // 5.3.8: a ship's crew whose ship is gone is its own again
            com.hexhaki.piece.server.Homefront.beat(this, level, now);
        }
        com.hexhaki.piece.server.SunServer.watch(this, now);
        com.hexhaki.piece.server.Bedtime.watch(this, now);
        com.hexhaki.piece.server.JewelGifts.watch(this, now);
        if (this.paused(level, now)) {
            return;
        }
        if (com.hexhaki.piece.server.Homefront.goes(this, level, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            this.foe = null; // on its way home
            this.clashed(now, false);
            return;
        }
        if (com.hexhaki.piece.server.HoldupServer.drives(this, level, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return; // held up
        }
        if (com.hexhaki.piece.server.HakiAwe.drives(this, level, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return; // a Conqueror's Haki has gone through it
        }
        if (com.hexhaki.piece.server.LandingServer.drives(this, level, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return; // on its way over a warship's gangway
        }
        if (this.move == null && this.panics(level, now)) {
            this.f_19804_.m_135381_(AIM_AT, -1);
            return; // a Buster Call on the island it is on
        }
        if (this.wards(now)) {
            return; // its gun on somebody who holds one on another
        }
        if (this.foe != null && (!this.foe.m_6084_() || this.foe.m_20280_(this) > SeaRules.CHASE * SeaRules.CHASE || this.ally(this.foe))) {
            if (!this.foe.m_6084_() && this.foe.m_20280_(this) < 24.0 * 24.0) {
                com.hexhaki.piece.server.NpcBarks.event(this, "victory", 0.8); // 4.7.2: its foe down
            }
            this.foe = null;
        }
        if (PathPace.beat(now, this, this.foe == null ? 20 : 10)) {
            com.hexhaki.piece.server.Bonds.sailor(this, now); // its captain warned of what it sees
            LivingEntity found = this.findFoe();
            if (found != null) {
                if (found != this.foe && this.runFrom == null && !this.wits().losing()) {
                    com.hexhaki.piece.server.NpcBarks.event(this, "battle", 0.5); // 4.7.2: its battle cry
                }
                this.foe = found;
            }
        }
        if ((this.foe != null || this.move != null) && !this.gesture().fright() && this.gesture() != Gesture.LOOKOUT) {
            this.endGesture(now);
        }
        if (this.foe == null) {
            this.wits().forget();
        } else if (PathPace.beat(now, this, 20) && !this.wits().losing()) {
            com.hexhaki.piece.server.Minds.fight(this, this.foe, level, now); // those by it get out of its way
            if (this.faction() == Faction.MARINE && this.foe instanceof ServerPlayer seen) {
                com.hexhaki.piece.server.WantedServer.seen(seen, now); // and the others know where they are
            }
        }
        // 4.2.7: a pirate near an Admiral runs for its life
        if (this.move == null && this.terror(level, now)) {
            this.endGesture(now);
            return;
        }
        if (this.foe != null && com.hexhaki.piece.server.ConquerorClash.busy(this.foe)) {
            this.clashed(now, false); // its foe is in a clash with another: it holds its blow and its fire, and watches
            this.f_19804_.m_135381_(AIM_AT, -1);
            this.m_21573_().m_26573_();
            this.m_21563_().m_24960_(this.foe, 30.0F, 30.0F);
            return;
        }
        if (this.foe != null && this.still()) {
            if (this.wits().drives(level, now, this.foe)) {
                this.f_19804_.m_135381_(AIM_AT, -1);
                return; // off a little, back to the others, away, its hands up, or looking for them
            }
            if (this.gesture() != Gesture.NONE && this.gesture() != Gesture.CALL) {
                this.endGesture(now);
            }
        }
        if (this.style().sword()) {
            this.swordBrain(level, now);
            return;
        }
        if (this.move != null) {
            this.tickMove(level, now);
            return;
        }
        if (this.foe == null) {
            if (this.withOthers(level, now)) {
                return;
            }
            if (this.idle(now)) {
                return;
            }
            if (now >= this.nextWander && this.m_21573_().m_26571_()) {
                this.nextWander = now + 80 + this.m_217043_().m_188503_(120);
                double angle = this.m_217043_().m_188500_() * Math.PI * 2;
                double reach = 4 + this.m_217043_().m_188500_() * 7;
                double[] about = this.about();
                this.wander(about[0] + Math.cos(angle) * reach, about[1], about[2] + Math.sin(angle) * reach);
            }
            return;
        }
        this.m_21563_().m_24960_(this.foe, 30.0F, 30.0F);
        double distance = Math.sqrt(this.foe.m_20280_(this));
        if (this.gun() != null && this.gunner(level, now, distance)) {
            return; // 5.6.7: a Marine with a gun shoots from where it stands
        }
        if (distance > SeaRules.STRIKE) {
            this.closes(distance, now);
            return;
        }
        this.m_21573_().m_26573_();
        this.face(this.foe);
        if (now >= this.nextAttack && !com.hexhaki.piece.server.Clashes.staggered(this, now)) {
            StyleMove next = this.comes(now);
            this.planned = null;
            this.begin(next, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ 4.1.9: talk, sailing with a player

    /**
     * With no foe about, what it does with others before anything of its own, whatever it fights with: a kiss or a hug asked for
     * (server/RomanceActs), a date (server/Hearts), a talk (it stands and faces them), a march, following the player it sails with. True
     * while one of them drives it.
     */
    private boolean withOthers(ServerLevel level, long now) {
        if (com.hexhaki.piece.server.RomanceActs.tick(this, level, now) || com.hexhaki.piece.server.Hearts.walks(this, level, now)) {
            return true;
        }
        if (com.hexhaki.piece.server.Bedtime.tick(this, level, now)) {
            return true; // to bed, and waiting up for their player there
        }
        if (this.inTalk(now)) {
            this.m_21573_().m_26573_();
            this.m_21563_().m_24960_(this.talkWith, 30.0F, 30.0F);
            return true;
        }
        this.talkWith = null;
        return com.hexhaki.piece.server.LandingServer.marches(this, level, now) || this.marching(level, now)
            || com.hexhaki.piece.server.ChoreServer.drives(this, level, now)
            || com.hexhaki.piece.server.Homefront.rallies(this, level, now) || this.followLeader(level, now)
            || com.hexhaki.piece.server.SunServer.tick(this, level, now);
    }

    /** What it strolls about: where a player's own was left or told to wait, else where it stands. */
    private double[] about() {
        double[] at = com.hexhaki.piece.server.Homefront.waits(this);
        return at == null ? new double[] {this.m_20185_(), this.m_20186_(), this.m_20189_()} : at;
    }

    /** Whether it stands talking with a player at {@code now}. */
    public boolean inTalk(long now) {
        return this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_();
    }

    /** Talking with {@code with} until {@code until} (game ticks): it stands and faces them. */
    public void talking(LivingEntity with, long until) {
        this.talkWith = with;
        this.talkUntil = until;
        if (with != null && !this.gesture().down()) { // (up from a towel at its own pace: SunServer.watch)
            this.endGesture(until);
        }
    }

    /** {@code who} walks away or closes the screen: it is free again, unless it stands with somebody else by now. */
    public void letGo(LivingEntity who) {
        if (this.talkWith == who) {
            this.talking(null, -1);
        }
    }

    /** The player it sails with ("" none), and whether it follows them now. */
    public String leader() {
        return this.leader;
    }

    public boolean following() {
        return this.following;
    }

    /** Sails with the player of {@code uuid} ("" to part), following them or holding where it stands. */
    public void sail(String uuid, boolean follow) {
        this.leader = uuid == null ? "" : uuid;
        this.following = !this.leader.isEmpty() && follow;
        if (this.following) {
            com.hexhaki.piece.server.Homefront.follows(this);
        }
        this.leaderSeen = null;
        CompoundTag sails = new CompoundTag();
        sails.m_128359_("Leader", this.leader);
        sails.m_128379_("Following", this.following);
        this.getPersistentData().m_128365_(SAILS, sails);
        if (!this.leader.isEmpty()) {
            this.getPersistentData().m_128379_("HexPieceStays", true); // it does not vanish when no one is near any more
        }
    }

    /**
     * A pirate before a player who is an Admiral or the Fleet Admiral (not one it sails with: the Love Kibble's devoted): it never fights
     * them, it runs.
     */
    boolean dreads(LivingEntity other) {
        if (this.faction() != Faction.PIRATE || !(other instanceof ServerPlayer player) || player.m_7500_() || player.m_5833_()
            || this.leader.equals(player.m_20148_().toString())) {
            return false;
        }
        com.hexhaki.piece.PieceProfile profile = ProfileServer.of(player);
        return profile.standing().admiral();
    }

    /** 4.2.7: it runs from {@code from} for its life (TERROR_RUN ticks; again while they are near), fighting no one. */
    public void flee(LivingEntity from, long now) {
        if (com.hexhaki.piece.server.ShipFamily.stands(this)) {
            return;
        }
        if (this.runFrom != from) {
            com.hexhaki.piece.server.NpcBarks.event(this, "flee", 1.0); // 4.7.2: running for its life
        }
        this.runFrom = from;
        this.runUntil = now + TERROR_RUN;
        this.foe = null;
        this.talkWith = null;
    }

    /** A Buster Call over the island it is on (server/BusterServer): from when it knows, and until when. */
    private long doomFrom;
    private long doomUntil;
    private boolean dooming;

    /** It runs for its life from {@code when} on until {@code until}: its own Navy's shells ask nobody's side. */
    public void doom(long until, long when) {
        if (when >= this.doomUntil) {
            this.doomFrom = when;
        }
        this.doomUntil = Math.max(this.doomUntil, until);
    }

    public boolean doomed(long now) {
        return now >= this.doomFrom && now < this.doomUntil;
    }

    /** Its tick under a Buster Call: no fight, no talk, up and down the shore as fast as it can. True while it runs. */
    private boolean panics(ServerLevel level, long now) {
        if (!this.doomed(now) || this.leaderSeen != null || this.m_20159_() || com.hexhaki.piece.fleet.Decks.aboard(this) != null
            || com.hexhaki.piece.server.ShipFamily.stands(this)) {
            if (this.dooming) {
                this.dooming = false;
                this.endGesture(now);
            }
            return false;
        }
        if (this.m_5803_()) {
            this.m_5796_();
        }
        if (!this.dooming) {
            this.dooming = true;
            com.hexhaki.piece.server.NpcBarks.event(this, "buster", 1.0);
        } else if (PathPace.beat(now, this, 60)) {
            com.hexhaki.piece.server.Minds.voice(this, "buster", 0.3, now);
        }
        this.foe = null;
        this.runFrom = null;
        this.talkWith = null;
        Gesture as = this.female() ? Gesture.PANIC : Gesture.NONE; // (a man runs with his arms down)
        if (this.gesture() != as || as != Gesture.NONE && ((now - this.gestureStart()) & 0x3FFFFFFF) > 1150) {
            this.setGesture(as, now);
        }
        if (PathPace.beat(now, this, 10) && (this.m_21573_().m_26571_() || PathPace.beat(now, this, 40))) {
            double a = this.m_217043_().m_188500_() * Math.PI * 2.0;
            double[] to = com.hexhaki.piece.server.Minds.away(this, this.m_20185_() + Math.cos(a) * 6.0, this.m_20189_() + Math.sin(a) * 6.0, 13.0, level);
            if (to != null && com.hexhaki.piece.server.Minds.take(com.hexhaki.piece.mind.MindBudget.Cost.PATH, now)) {
                this.m_21573_().m_26519_(to[0], to[1], to[2], TERROR_SPEED);
            }
        }
        return true;
    }

    /** 4.2.7: an Admiral within TERROR who is not talking with it: it runs. True while it runs. */
    boolean terror(ServerLevel level, long now) {
        if (this.talkWith != null && now < this.talkUntil && this.talkWith.m_6084_()) {
            this.runFrom = null; // caught and spoken to: it stands, shaking, and answers
            return false;
        }
        if (this.faction() == Faction.PIRATE && PathPace.beat(now, this, 10) && (this.talkWith == null || now >= this.talkUntil)) {
            for (ServerPlayer player : level.m_6907_()) {
                if (player.m_20280_(this) < TERROR * TERROR && player.m_6084_() && !player.m_5833_() && this.dreads(player)) {
                    this.flee(player, now);
                    break;
                }
            }
        }
        if (this.runFrom == null || now >= this.runUntil || !this.runFrom.m_6084_()) {
            this.runFrom = null;
            return false;
        }
        if (PathPace.beat(now, this, 10) && !this.dreads(this.runFrom) && this.wits().caught(this.runFrom, now)) {
            this.foe = this.runFrom; // no further: its hands up, or its fists
            this.runFrom = null;
            this.m_21573_().m_26573_();
            return false;
        }
        if (PathPace.beat(now, this, 10)) {
            double[] to = this.m_21573_().m_26571_() || PathPace.beat(now, this, 30)
                ? com.hexhaki.piece.server.Minds.away(this, this.runFrom.m_20185_(), this.runFrom.m_20189_(), 13.0, level) : null;
            if (to != null && com.hexhaki.piece.server.Minds.take(com.hexhaki.piece.mind.MindBudget.Cost.PATH, now)) {
                this.m_21573_().m_26519_(to[0], to[1], to[2], TERROR_SPEED);
            }
        }
        return true;
    }

    /** 4.2.9: whether it is after {@code who} (its foe, or a grudge against them). */
    public boolean hunting(LivingEntity who) {
        return this.foe == who || this.grudged(who) || who instanceof ServerPlayer player && this.called()
            && this.huntFor.equals(player.m_20148_().toString());
    }

    /** 6.0.7: true while it is on its way somewhere (hunting a player down, marching on a spot): it is not to be called again. */
    public boolean called() {
        return this.marchUntil >= 0 && this.m_9236_() != null && this.m_9236_().m_46467_() < this.marchUntil;
    }

    /**
     * 6.0.7: free to be called on (to hunt a wanted player, to play a part in an island's event): alive, sailing with no player, no
     * ship's crew, neither fighting, running nor already on its way, and no event's own.
     */
    public boolean free() {
        return this.m_6084_() && this.leader.isEmpty() && !this.busy() && !this.called() && !com.hexhaki.piece.server.SiegeServer.foe(this)
            && !com.hexhaki.piece.server.LandingServer.marked(this)
            && !this.getPersistentData().m_128441_(com.hexhaki.piece.server.SeaShipsServer.CREW)
            && !this.getPersistentData().m_128441_(com.hexhaki.piece.server.WorldEvents.TAG);
    }

    /** 6.0.7: hunts {@code player} down until {@code until}: it walks toward them from wherever it is and fights them once it sees them. */
    public void hunt(ServerPlayer player, long until) {
        this.huntFor = player.m_20148_().toString();
        this.sentUntil = until;
        this.marchTo = false;
        this.marchUntil = until;
        this.nextMarch = 0;
    }

    /** 6.0.7: marches on (x, z) until {@code until} or until it is there (a raid closing on a town). */
    public void march(double x, double z, long until) {
        this.huntFor = "";
        this.marchTo = true;
        this.marchX = x;
        this.marchZ = z;
        this.marchUntil = until;
        this.nextMarch = 0;
    }

    void endMarch() {
        this.huntFor = "";
        this.marchTo = false;
        this.marchUntil = -1;
    }

    /**
     * 6.0.7: on its way, one leg at a time; true while it walks (and so does nothing else). A hunted player seen within SIGHT becomes its
     * foe (it holds the grudge as long as the hunt was to last); one gone, in creative or watching ends the hunt.
     */
    boolean marching(ServerLevel level, long now) {
        if (this.marchUntil < 0) {
            return false;
        }
        if (now >= this.marchUntil) {
            this.endMarch();
            return false;
        }
        double tx;
        double tz;
        if (!this.huntFor.isEmpty()) {
            ServerPlayer target = null;
            for (ServerPlayer player : level.m_6907_()) {
                if (this.huntFor.equals(player.m_20148_().toString())) {
                    target = player;
                }
            }
            if (target == null || !target.m_6084_() || target.m_5833_() || target.m_7500_()) {
                this.endMarch();
                return false;
            }
            if (target.m_20280_(this) < SeaRules.SIGHT * SeaRules.SIGHT) {
                long until = this.marchUntil;
                this.endMarch();
                this.grudge(target, Math.max(until, now + 600L));
                return false;
            }
            tx = target.m_20185_();
            tz = target.m_20189_();
        } else if (this.marchTo) {
            tx = this.marchX;
            tz = this.marchZ;
        } else {
            this.endMarch();
            return false;
        }
        double dx = tx - this.m_20185_();
        double dz = tz - this.m_20189_();
        double l = Math.sqrt(dx * dx + dz * dz);
        if (this.marchTo && l < MARCH_THERE) {
            this.endMarch();
            return false;
        }
        // a new leg every second, or sooner once the last one is walked (never every tick: a leg with no path ends at once)
        if (now >= this.nextMarch || this.m_21573_().m_26571_() && now >= this.nextMarch - 15) {
            this.nextMarch = now + 20;
            double step = Math.min(l, MARCH_LEG);
            double gx = this.m_20185_() + dx / Math.max(l, 1.0E-6) * step;
            double gz = this.m_20189_() + dz / Math.max(l, 1.0E-6) * step;
            int gy = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(gx), (int) Math.floor(gz));
            this.m_21573_().m_26519_(gx, gy, gz, MARCH_SPEED);
        }
        return true;
    }

    /** 4.2.6: every grudge forgotten, its fight with whoever it fought over (the Love Kibble). */
    public void forgive() {
        this.grudge = "";
        this.grudgeUntil = -1;
        this.foe = null;
    }

    /** Fights {@code player} (flag or not) until {@code until}. */
    public void grudge(ServerPlayer player, long until) {
        this.grudge = player.m_20148_().toString();
        this.grudgeUntil = until;
        this.foe = player;
    }

    boolean grudged(LivingEntity other) {
        if (other != null && other == this.feud && this.m_9236_() != null && this.m_9236_().m_46467_() < this.feudUntil) {
            return true; // 4.3.0: an island event's quarrel (a rival pirate, a townsperson it robs)
        }
        return !this.grudge.isEmpty() && other instanceof ServerPlayer player && this.m_9236_() != null
            && this.m_9236_().m_46467_() < this.grudgeUntil && this.grudge.equals(player.m_20148_().toString());
    }

    /** 4.3.0: it goes after {@code target} (anyone: a rival of its own side, a townsperson) until {@code until}: an island event. */
    public void feud(LivingEntity target, long until) {
        this.feud = target;
        this.feudUntil = until;
        this.foe = target;
    }

    /** 6.0.7: lets {@code other} be: an island event's quarrel with them is over (server/IslandEventServer.spare). */
    public void letBe(LivingEntity other) {
        if (this.feud == other) {
            this.feud = null;
            this.feudUntil = -1;
        }
        if (this.foe == other) {
            this.foe = null;
        }
    }

    /** True while it fights someone (civilians run from it). */
    public boolean fighting() {
        return this.foe != null && !this.wits().yields();
    }

    /** 5.4.2: whom it fights now (null: no one): a ship's crew chase a boarder over her deck (fleet/FleetShip.steer). */
    public LivingEntity foeNow() {
        return this.foe;
    }

    /** The player it sails with, if it can see them (in this world, within reach). */
    ServerPlayer leaderSeen(ServerLevel level, long now) {
        if (this.leader.isEmpty()) {
            return null;
        }
        if (this.leaderSeen == null || PathPace.beat(now, this, 40) || !this.leaderSeen.m_6084_()) {
            this.leaderSeen = null;
            for (ServerPlayer player : level.m_6907_()) {
                if (this.leader.equals(player.m_20148_().toString())) {
                    this.leaderSeen = player;
                }
            }
        }
        return this.leaderSeen;
    }

    /** Following its leader: walks after them (comes to them when far behind); true if it did (and so does nothing else). */
    boolean followLeader(ServerLevel level, long now) {
        ServerPlayer leader = this.leaderSeen(level, now);
        if (leader == null || !this.following) {
            return false;
        }
        if (com.hexhaki.piece.server.FamilyServer.partnerOf(this).equals(this.leader) && com.hexhaki.piece.server.Ashore.walks(this, leader, level, now)) {
            return true; // the player's own partner walks with them
        }
        double distance = Math.sqrt(leader.m_20280_(this));
        if (distance > FOLLOW_CATCH_UP) {
            this.m_6021_(leader.m_20185_() + (this.m_217043_().m_188500_() - 0.5) * 3.0, leader.m_20186_(),
                leader.m_20189_() + (this.m_217043_().m_188500_() - 0.5) * 3.0);
            this.m_21573_().m_26573_();
            return true;
        }
        if (distance > FOLLOW_NEAR) {
            this.pace.chase(this, leader, distance > 10.0 ? 1.25 : 1.0, now, 10);
        } else {
            this.m_21573_().m_26573_();
            if (PathPace.beat(now, this, 20)) {
                this.m_21563_().m_24960_(leader, 20.0F, 20.0F);
            }
        }
        return true;
    }

    /** How near it keeps to its leader, and how far behind it comes straight to them. */
    static final double FOLLOW_NEAR = 4.0;
    static final double FOLLOW_CATCH_UP = 40.0;

    boolean cooled(StyleMove move, long now) {
        Long until = this.cooldowns.get(move);
        return move != null && (until == null || now >= until);
    }

    /** Its next blow of its style: settled on once, by whoever asks first. */
    private StyleMove comes(long now) {
        if (this.planned == null || this.planned.style() != this.style()) {
            this.planned = this.choose(now);
        }
        return this.planned;
    }

    StyleMove choose(long now) {
        FightingStyle style = this.style();
        int rank = this.rank();
        float roll = this.m_217043_().m_188501_();
        StyleMove specialB = StyleMove.of(style, Slot.SPECIAL_B);
        StyleMove specialA = StyleMove.of(style, Slot.SPECIAL_A);
        StyleMove heavy = StyleMove.of(style, Slot.HEAVY);
        if (rank >= 2 && roll < 0.14F && this.cooled(specialB, now)) {
            return specialB;
        }
        if (rank >= 1 && roll < 0.3F && this.cooled(specialA, now)) {
            return specialA;
        }
        if (roll < 0.45F && this.cooled(heavy, now)) {
            return heavy;
        }
        StyleMove blow = StyleMove.of(style, this.nextString);
        this.nextString = StyleMove.nextInString(this.nextString);
        return blow;
    }

    void begin(StyleMove move, long now) {
        if (move == null) {
            return;
        }
        this.move = move;
        this.moveStart = now;
        this.struck.clear();
        if (move.cooldown() > 0) {
            this.cooldowns.put(move, now + move.cooldown() * 2L);
        }
        boolean finisher = move.slot() == Slot.M1_4;
        int pause = this.rank() == 2 ? 2 : this.rank() == 1 ? 4 : 7;
        this.nextAttack = now + (move.slot().string() && !finisher ? move.cancel() + this.m_217043_().m_188503_(pause)
            : move.duration() + 6 + this.m_217043_().m_188503_(10));
        if (finisher) {
            this.nextString = Slot.M1_1;
        }
        this.f_19804_.m_135381_(MOVE, move.ordinal() + 1);
        this.f_19804_.m_135381_(MOVE_START, (int) (now & 0x3FFFFFFF));
    }

    void tickMove(ServerLevel level, long now) {
        int tick = (int) (now - this.moveStart);
        if (tick >= this.move.duration() || !this.m_6084_()) {
            this.move = null;
            this.f_19804_.m_135381_(MOVE, 0);
            return;
        }
        if (this.foe != null) {
            this.face(this.foe);
        }
        StyleCombat.carry(this, this.move, tick);
        int mastery = SeaRules.MASTERY[this.rank()];
        DamageSource source = this.m_269291_().m_269333_(this);
        for (Hit hit : this.move.hits()) {
            if (hit.tick() == tick) {
                if (com.hexhaki.piece.server.Clashes.landing(this, now, this::foe)) {
                    return; // 2.3.6: it met a blow coming back at it (or a blade came through it)
                }
                StyleCombat.land(this, this.move, hit, mastery, this::foe, this.struck, source);
            }
        }
    }

    // --- 2.1.4: the swordsman ---------------------------------------------------------------------------------------------------

    int swordAnim() {
        if (this.patrolDrawStart >= 0) {
            return SwordAnims.DRAW;
        }
        if (this.swordMove != null) {
            return SwordAnims.of(this.swordMove);
        }
        if (this.releaseStart >= 0) {
            return SwordAnims.RELEASE;
        }
        if (this.chargeStart >= 0) {
            return this.chargeDrew ? SwordAnims.CHARGE_DRAW : SwordAnims.CHARGE;
        }
        if (this.clashAt >= 0) {
            return SwordAnims.CLASH;
        }
        if (this.sheathingUntil >= 0) {
            return SwordAnims.SHEATHE;
        }
        return this.drawn ? SwordAnims.GUARD : SwordAnims.NONE;
    }

    long swordAnimStart() {
        if (this.patrolDrawStart >= 0) {
            return this.patrolDrawStart;
        }
        if (this.swordMove != null) {
            return this.swordStart;
        }
        if (this.releaseStart >= 0) {
            return this.releaseStart;
        }
        if (this.chargeStart >= 0) {
            return this.chargeStart;
        }
        if (this.clashAt >= 0) {
            return this.clashAt;
        }
        if (this.sheathingUntil >= 0) {
            return this.sheathingUntil - SwordRules.sheatheTicks(this.katana());
        }
        return this.idleSince;
    }

    void showSword() {
        int anim = this.swordAnim();
        int start = (int) (this.swordAnimStart() & 0x3FFFFFFF);
        if (this.f_19804_.m_135370_(SWORD) != anim) {
            this.f_19804_.m_135381_(SWORD, anim);
        }
        if (this.f_19804_.m_135370_(SWORD_START) != start) {
            this.f_19804_.m_135381_(SWORD_START, start);
        }
    }

    /**
     * The swordsman's fight: the same strings as a player's ({@link SwordCombo}: drawn from the saya into its draw, then the ground
     * string; on the move the moving one), the same cut windows and the blade's swept path ({@code SwordServer.sweep}), the same
     * motions. Officers and captains now and then charge the slash; a captain's flies as a Haki slash (its terrain cut only while the
     * mobGriefing rule allows it). With no foe left the sword goes back in its saya.
     */
    void swordBrain(ServerLevel level, long now) {
        try {
            this.swordStep(level, now);
        } finally {
            this.showSword();
            long start = this.swordAnimStart();
            long clip = start + (now - start) / (this.swordMove == null ? 1 : slow(this.katana(), this.swordMove)); // a mace's beats on its cut's own clock
            for (SwordSounds.Beat beat : this.swordHeard.advance(this.swordAnim(), start, clip, this.katana())) {
                PieceSounds.play(this, beat);
            }
        }
    }

    /** 4.8.8: whether its charged cut flies as the Haki slash: a captain's, off Yoru (the only blade that does it). */
    boolean slashes(Katana katana) {
        return this.rank() >= 2 && katana == Katana.YORU;
    }

    /** How many times slower than a blade's {@code move} is with {@code katana}: a mace's cuts, as a player's without Haki (server/SwordServer). */
    static int slow(Katana katana, SwordMove move) {
        return katana != null && katana.patrolMace() && SwordAnims.slowed(SwordAnims.npcName(SwordAnims.of(move), katana)) ? SwordRules.MACE_SLOW : 1;
    }

    void swordStep(ServerLevel level, long now) {
        Katana katana = this.katana();
        float edge = katana == null ? 1.0F : katana.edge();
        int mastery = SeaRules.MASTERY[this.rank()];
        DamageSource source = this.m_269291_().m_269333_(this);
        if (this.clashAt >= 0 && now - this.clashAt >= SwordAnims.CLASH_TICKS) {
            this.clashAt = -1;
            this.idleSince = now;
        }
        if (this.patrolDrawStart >= 0) {
            if (now - this.patrolDrawStart < SwordRules.drawTicks(katana)) {
                return;
            }
            this.patrolDrawStart = -1;
            this.drawn = true;
            this.idleSince = now;
        }
        if (this.swordMove != null) {
            int slow = slow(katana, this.swordMove);
            int tick = (int) (now - this.swordStart) / slow;
            if (tick >= this.swordMove.duration() || !this.m_6084_()) {
                this.swordLast = this.swordMove;
                this.swordLastEnd = now;
                this.swordMove = null;
                this.idleSince = now;
            } else {
                if (this.foe != null) {
                    this.face(this.foe);
                }
                if ((now - this.swordStart) % slow != 0) {
                    return;
                }
                StyleCombat.carry(this, this.swordMove.motion(), tick);
                if (this.swordMove.cutAt(tick) >= 0 && com.hexhaki.piece.server.Clashes.landing(this, now, this::foe)) {
                    return; // 2.3.6: the cut met a blow coming back at it
                }
                SwordMove.Cut[] cuts = this.swordMove.cuts();
                for (int i = 0; i < cuts.length; i++) {
                    SwordMove.Cut cut = cuts[i];
                    if (tick >= cut.from() && tick <= cut.to()) {
                        // 2.4.5: its katana's own reach, as a player's
                        SwordServer.sweep(this, SwordAnims.npcName(SwordAnims.of(this.swordMove), katana), tick, SwordRules.extend(katana) + reach(katana), this.swordStruck.get(i),
                            cut.damage() * edge * PieceRules.masteryDamage(mastery), cut.weight(), cut.back(), cut.up(), cut.stun(), this::foe,
                            source);
                    }
                }
                return;
            }
        }
        if (this.releaseStart >= 0) {
            int tick = (int) (now - this.releaseStart);
            if (tick >= 15) {
                this.releaseStart = -1;
                this.idleSince = now;
            } else {
                StyleCombat.carry(this, com.hexhaki.piece.style.Motion.lunge(1, 0.45), tick);
                // A captain's charged cut flies as a Haki slash only off Yoru; with any other blade it is the steel cut
                if (this.slashes(katana) && tick == 2) {
                    Vec3 aim = this.foe == null ? StyleCombat.facing(this) : this.foe.m_146892_().m_82546_(this.m_146892_()).m_82541_();
                    double c = this.releaseCharge;
                    HakiSlashes.launch(this, this.m_146892_().m_82549_(aim.m_82490_(0.6)), aim,
                        SwordRules.lerp(SwordRules.SLASH_HEIGHT_MIN, SwordRules.NPC_SLASH_HEIGHT_MAX, c),
                        SwordRules.lerp(SwordRules.SLASH_RANGE_MIN, SwordRules.NPC_SLASH_RANGE_MAX, c), SwordRules.SLASH_SPEED,
                        (float) (SwordRules.lerp(SwordRules.SLASH_DAMAGE_MIN, SwordRules.SLASH_DAMAGE_MAX, c) * edge * 0.75), 0, false,
                        PieceConfig.get(PieceConfig.TERRAIN, true), source, this::foe);
                    PieceSounds.play(this, SwordSounds.SLASH, (float) (0.8 + 0.5 * c), SwordSounds.pitch(katana));
                } else if (!this.slashes(katana) && tick >= 1 && tick <= 3) {
                    if (com.hexhaki.piece.server.Clashes.landing(this, now, this::foe)) {
                        return; // 2.3.6: the charged cut met a blow coming back at it
                    }
                    float damage = (float) SwordRules.lerp(SwordRules.CUT_DAMAGE_MIN, SwordRules.CUT_DAMAGE_MAX, this.releaseCharge) * edge * 0.8F;
                    SwordServer.sweep(this, SwordAnims.npcName(SwordAnims.RELEASE, katana), tick, SwordRules.lerp(SwordRules.CUT_REACH_MIN, SwordRules.CUT_REACH_MAX,
                        this.releaseCharge), this.releaseStruck, damage, Hit.Weight.FINISHER, 1.1, 0.25, 16, this::foe, source);
                }
                return;
            }
        }
        if (this.chargeStart >= 0) {
            if (this.foe != null) {
                this.face(this.foe);
                this.m_21573_().m_26573_();
            }
            if (now - this.chargeStart >= this.chargeFor) {
                this.releaseCharge = SwordRules.charge(now - this.chargeStart, SwordRules.CHARGE_MAX);
                this.chargeStart = -1;
                this.releaseStart = now;
                this.releaseStruck.clear();
            }
            return;
        }
        if (this.sheathingUntil >= 0 && now >= this.sheathingUntil) {
            this.sheathingUntil = -1;
            this.drawn = false;
        }
        if (this.foe == null) {
            if (this.drawn && this.sheathingUntil < 0 && (now - this.idleSince >= 30 || this.inTalk(now)
                || com.hexhaki.piece.server.RomanceActs.holds(this))) {
                this.sheathingUntil = now + SwordRules.sheatheTicks(katana); // the blade put away, at once for a talk or a kiss
            }
            if (this.withOthers(level, now)) {
                return;
            }
            if (!this.drawn && this.idle(now)) {
                return;
            }
            if (now >= this.nextWander && this.m_21573_().m_26571_()) {
                this.nextWander = now + 80 + this.m_217043_().m_188503_(120);
                double angle = this.m_217043_().m_188500_() * Math.PI * 2;
                double reach = 4 + this.m_217043_().m_188500_() * 7;
                double[] about = this.about();
                this.wander(about[0] + Math.cos(angle) * reach, about[1], about[2] + Math.sin(angle) * reach);
            }
            return;
        }
        if (katana != null && katana.patrolMace() && (!this.drawn || this.sheathingUntil >= 0)) {
            this.sheathingUntil = -1;
            this.patrolDrawStart = now;
            return;
        }
        this.m_21563_().m_24960_(this.foe, 30.0F, 30.0F);
        double distance = Math.sqrt(this.foe.m_20280_(this));
        boolean staggered = com.hexhaki.piece.server.Clashes.staggered(this, now) || this.clashAt >= 0;
        boolean charge = !staggered && this.rank() >= 1 && now >= this.slashReady && distance < 9.0 && this.m_217043_().m_188501_() < 0.04F;
        if (charge) {
            this.chargeDrew = !this.drawn || this.sheathingUntil >= 0;
            this.drawn = true;
            this.sheathingUntil = -1;
            this.chargeStart = now;
            this.chargeFor = 14 + this.m_217043_().m_188503_(18);
            this.slashReady = now + 140;
            return;
        }
        if (distance > SeaRules.STRIKE + 0.4) {
            this.closes(distance, now);
            return;
        }
        this.m_21573_().m_26573_();
        this.face(this.foe);
        if (now >= this.nextAttack && !staggered) {
            boolean sheathed = !this.drawn || this.sheathingUntil >= 0;
            Vec3 v = this.m_20184_();
            SwordMove.Branch branch = SwordCombo.branch(this.m_20096_(), Math.sqrt(v.f_82479_ * v.f_82479_ + v.f_82481_ * v.f_82481_));
            SwordMove move = SwordCombo.next(branch, sheathed, this.swordLast, this.swordLastEnd, now);
            this.swordMove = move;
            this.swordStart = now;
            this.drawn = true;
            this.sheathingUntil = -1;
            this.swordStruck.clear();
            for (int i = 0; i < move.cuts().length; i++) {
                this.swordStruck.add(new HashSet<>());
            }
            int pause = this.rank() == 2 ? 1 : this.rank() == 1 ? 3 : 6;
            int slow = slow(katana, move);
            this.nextAttack = now + (move.finisher() ? move.duration() * slow + 8 + this.m_217043_().m_188503_(10)
                : move.cancel() * slow + this.m_217043_().m_188503_(pause + 1));
        }
    }

    /** How far {@code move} with {@code katana} cuts from the middle of its body. */
    private static double cutReach(SwordMove move, Katana katana) {
        SwordMove.Cut[] cuts = move.cuts();
        return com.hexhaki.piece.clash.ClashBlows.bladeReach(SwordAnims.npcName(SwordAnims.of(move), katana), cuts[0].from() - 1, cuts[cuts.length - 1].to(),
            SwordRules.extend(katana) + reach(katana), 2.6) + SwordRules.RADIUS + 0.3;
    }

    /** How far the charged cut reaches, {@code charge} (0 to 1) charged. */
    private static double releaseReach(Katana katana, double charge) {
        return com.hexhaki.piece.clash.ClashBlows.bladeReach(SwordAnims.npcName(SwordAnims.RELEASE, katana), 0, com.hexhaki.piece.clash.ClashBlows.RELEASE_LANDS,
            SwordRules.lerp(SwordRules.CUT_REACH_MIN, SwordRules.CUT_REACH_MAX, charge), 2.6) + SwordRules.RADIUS + 0.3;
    }

    // ------------------------------------------------------------------------------------------------------ what Visual Haki sees of it

    @Override
    public boolean after(LivingEntity who) {
        return who != null && this.foe == who && !this.wits().losing();
    }

    /**
     * Its next blow at {@code at}: what is left of the one under way, or the one it has settled on, begun as soon as its last is over, its
     * pause is up and its foe is within its reach.
     */
    @Override
    public com.hexhaki.piece.haki.Strike next(LivingEntity at, long now, double closing) {
        double distance = Math.sqrt(at.m_20280_(this));
        com.hexhaki.piece.haki.Strike under = this.underWay(now, distance);
        if (under != null || !this.after(at)) {
            return under;
        }
        if (this.style().sword()) {
            return this.nextCut(now, distance, closing);
        }
        if (this.gun() != null && distance >= MarineGuns.CLOSE && distance <= MarineGuns.RANGE) {
            return this.nextShot(now, distance);
        }
        double in = com.hexhaki.piece.haki.Foresight.strikes(distance, SeaRules.STRIKE, closing,
            Math.max(this.nextAttack, this.move == null ? now : this.moveStart + this.move.duration() + 1) - now);
        StyleMove next = in < 0.0 ? null : this.comes(now);
        if (next == null || next.hits().length == 0) {
            return null;
        }
        Hit first = next.hits()[0];
        return new com.hexhaki.piece.haki.Strike(now + (long) Math.ceil(in) + first.tick(), first.reach(), first.line());
    }

    private com.hexhaki.piece.haki.Strike underWay(long now, double distance) {
        if (this.move != null) {
            for (Hit hit : this.move.hits()) {
                if (this.moveStart + hit.tick() >= now) {
                    return new com.hexhaki.piece.haki.Strike(this.moveStart + hit.tick(), hit.reach(), hit.line());
                }
            }
            return null;
        }
        Katana katana = this.katana();
        if (this.swordMove != null) {
            int slow = slow(katana, this.swordMove);
            for (SwordMove.Cut cut : this.swordMove.cuts()) {
                if (this.swordStart + (long) cut.to() * slow >= now) {
                    return com.hexhaki.piece.haki.Strike.blow(Math.max(now, this.swordStart + (long) cut.from() * slow), cutReach(this.swordMove, katana));
                }
            }
            return null;
        }
        long release = this.releaseStart >= 0 ? this.releaseStart : this.chargeStart >= 0 ? this.chargeStart + this.chargeFor : -1;
        if (release < 0 || release + com.hexhaki.piece.clash.ClashBlows.RELEASE_LANDS < now) {
            return null;
        }
        if (this.slashes(katana)) {
            return com.hexhaki.piece.haki.Strike.shot(release + 2 + Math.round(distance / SwordRules.SLASH_SPEED), SwordRules.NPC_SLASH_RANGE_MAX);
        }
        double charge = this.releaseStart >= 0 ? this.releaseCharge : SwordRules.charge(this.chargeFor, SwordRules.CHARGE_MAX);
        return com.hexhaki.piece.haki.Strike.blow(Math.max(now, release + 1), releaseReach(katana, charge));
    }

    private com.hexhaki.piece.haki.Strike nextCut(long now, double distance, double closing) {
        Katana katana = this.katana();
        boolean under = this.swordMove != null;
        long over = under ? this.swordStart + (long) this.swordMove.duration() * slow(katana, this.swordMove) : now;
        double in = com.hexhaki.piece.haki.Foresight.strikes(distance, SeaRules.STRIKE + 0.4, closing, Math.max(this.nextAttack, over) - now);
        if (in < 0.0) {
            return null;
        }
        long starts = now + (long) Math.ceil(in);
        Vec3 v = this.m_20184_();
        SwordMove.Branch branch = SwordCombo.branch(this.m_20096_(), in > 0.0 ? 0.0 : Math.sqrt(v.f_82479_ * v.f_82479_ + v.f_82481_ * v.f_82481_));
        SwordMove next = SwordCombo.next(branch, !this.drawn || this.sheathingUntil >= 0, under ? this.swordMove : this.swordLast,
            under ? over : this.swordLastEnd, starts);
        return com.hexhaki.piece.haki.Strike.blow(starts + (long) next.cuts()[0].from() * slow(katana, next), cutReach(next, katana));
    }

    /** Its gun's next ball: when it is done loading, shouldered and aimed, and has flown the way. */
    private com.hexhaki.piece.haki.Strike nextShot(long now, double distance) {
        int at = this.aimedAt();
        if (at >= 0 && (at & MarineGuns.GUARD) != 0) {
            return null;
        }
        if (at >= 0 && ((int) (now & 0x3FFFFFFF) - at & 0x3FFFFFFF) > MarineGuns.AIM) {
            return com.hexhaki.piece.haki.Strike.shot(com.hexhaki.piece.haki.Strike.UNKNOWN, MarineGuns.RANGE); // somebody is in its line: it holds its fire
        }
        long fires = at >= 0 ? now + MarineGuns.AIM - ((int) (now & 0x3FFFFFFF) - at & 0x3FFFFFFF) : Math.max(now + 1, this.gunLoaded) + MarineGuns.AIM;
        return com.hexhaki.piece.haki.Strike.shot(fires + Math.round(distance / com.hexhaki.piece.gun.GunRules.speed(this.gun(), false)), MarineGuns.RANGE);
    }

    /**
     * 2.3.6: the blow it has on its way {@code now} (a style move's, or its sword's cut or charged cut), as a clash sees it; or null.
     * Sea fighters have no Haki: their bare blows cannot meet a blade.
     */
    public com.hexhaki.piece.clash.ClashRules.Blow blow(long now) {
        int mastery = SeaRules.MASTERY[this.rank()];
        if (this.move != null) {
            com.hexhaki.piece.clash.ClashBlows.Window window = com.hexhaki.piece.clash.ClashBlows.style(this.move, (int) (now - this.moveStart));
            return window == null ? null : window.at(this.moveStart, window.hit() * PieceRules.masteryDamage(mastery), false, 0);
        }
        Katana katana = this.katana();
        float edge = katana == null ? 1.0F : katana.edge();
        if (this.swordMove != null) {
            double reach = cutReach(this.swordMove, katana);
            com.hexhaki.piece.clash.ClashBlows.Window window = com.hexhaki.piece.clash.ClashBlows.sword(this.swordMove,
                (int) (now - this.swordStart) / slow(katana, this.swordMove), reach);
            int k = slow(katana, this.swordMove);
            if (window != null && k > 1) {
                window = new com.hexhaki.piece.clash.ClashBlows.Window(window.began() * k, window.lands() * k, window.reach(), window.hit(), window.kind(), window.shot());
            }
            return window == null ? null : window.at(this.swordStart, window.hit() * edge * PieceRules.masteryDamage(mastery), false, 0);
        }
        if (this.releaseStart >= 0 && !this.slashes(katana)) {
            double reach = releaseReach(katana, this.releaseCharge);
            double damage = SwordRules.lerp(SwordRules.CUT_DAMAGE_MIN, SwordRules.CUT_DAMAGE_MAX, this.releaseCharge) * edge * 0.8;
            com.hexhaki.piece.clash.ClashBlows.Window window = com.hexhaki.piece.clash.ClashBlows.release((int) (now - this.releaseStart),
                reach, damage);
            return window == null ? null : window.at(this.releaseStart, damage, false, 0);
        }
        return null;
    }

    /**
     * 2.3.6: its blow cut off by a clash ({@code server/Clashes}); {@code recoil}: knocked back (its recoil plays, as a player's does),
     * else simply dropped (a blade came through its bare blow).
     */
    public void clashed(long now, boolean recoil) {
        if (this.move != null) {
            this.move = null;
            this.f_19804_.m_135381_(MOVE, recoil ? CLASH_MOVE : 0);
            this.f_19804_.m_135381_(MOVE_START, (int) (now & 0x3FFFFFFF));
        }
        if (this.swordMove != null || this.releaseStart >= 0) {
            if (this.swordMove != null) {
                this.swordLast = this.swordMove;
                this.swordLastEnd = now;
            }
            this.swordMove = null;
            this.releaseStart = -1;
            this.idleSince = now;
            this.clashAt = recoil ? now : -1;
            this.showSword();
        }
        this.dropCharge(now);
        this.nextAttack = Math.max(this.nextAttack, now + 4);
    }

    /** The slash it was charging given up. */
    private void dropCharge(long now) {
        if (this.chargeStart >= 0) {
            this.chargeStart = -1;
            this.idleSince = now;
            this.showSword();
        }
    }

    /** Down and stunned (server/HakiFalls), its blow over ({@link #clashed}): its aim, its gesture and its talk are over too. */
    public void felled(long now) {
        this.dropCharge(now);
        this.f_19804_.m_135381_(AIM_AT, -1);
        this.endGesture(now);
        this.talkWith = null;
        this.wits().forget();
    }

    /** Iron Body takes a fifth of each blow; whoever strikes is hunted. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (this.m_9236_() instanceof ServerLevel && this.move != null && source.m_7639_() instanceof LivingEntity attacker && attacker != this) {
            if (this.move.effect() == StyleMove.Effect.GUARD) {
                amount *= 0.2F;
            }
        }
        boolean hurt = super.m_6469_(source, com.hexhaki.piece.server.ShipFamily.spared(this, source, amount));
        if (hurt) {
            com.hexhaki.piece.server.Homefront.struck(this);
        }
        if (hurt && source.m_7639_() instanceof LivingEntity attacker && attacker != this && this.foeOrRevenge(attacker)) {
            this.foe = attacker;
        }
        if (hurt && this.m_6084_() && source.m_7639_() instanceof LivingEntity attacker && attacker != this) {
            com.hexhaki.piece.server.NpcBarks.event(this, "struck", 0.35); // 4.7.2: struck
            this.wits().struck(this.m_9236_().m_46467_());
        }
        if (hurt && source.m_7639_() instanceof LivingEntity attacker && this.dreads(attacker) && this.m_9236_() != null) {
            this.flee(attacker, this.m_9236_().m_46467_()); // 4.2.7: struck by an Admiral, it runs
        }
        return hurt;
    }

    /**
     * Patrols go when no one is near (as monsters do); one named by hand or spawned by command stays. 5.3.8: one of a sea's own ship's
     * crew goes only with its ship (server/SeaShipsServer).
     */
    @Override
    public boolean m_6785_(double distanceSqr) {
        return !this.getPersistentData().m_128471_("HexPieceStays") && !this.getPersistentData().m_128441_(com.hexhaki.piece.server.SeaShipsServer.CREW);
    }

    /** 5.3.8: one of a sea's own ship's crew is never saved (as its ship is not: they go together). */
    @Override
    public boolean m_142391_() {
        return !com.hexhaki.piece.server.SeaShipsServer.sails(this) && super.m_142391_();
    }
}
