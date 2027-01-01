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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.Loaded;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 4.9.5 (the modular fleet): one ship of the fleet, one entity for her whole life (the Vermilion Wyrm or the G-8 Breakwater,
 * the pack's GeckoLib models, drawn by client/fleet/FleetRenderer). Her solids are her type's (fleet/ShipType), in her own frame
 * ({@link #frame}: her origin amidships at the waterline and her heading); people walk on them with Minecraft's own movement
 * (fleet/Decks, through the mixins), never riding her. The server sails her ({@link ShipMotion}, from whoever is at her helm) and
 * carries everyone aboard (their place in her frame kept, turned with her); players say where they stand on her (network/C2SFleetMove)
 * and are put there. Her stations (the helm, then her guns) are the only places one rides her: standing at the wheel or a gun.
 * Clients play her from what the server tells every tick (network/S2CFleet, fleet/FleetPlayback).
 */
public final class FleetShip extends Entity implements GeoAnimatable {
    /** How far her people are told and drawn (blocks). */
    static final double SEEN = 320.0;
    /** A gun's reload after a shot (ticks: its fire clip and its reload clip, 0.45 + 1.8 seconds). */
    public static final int RELOAD = 45;
    /** How fast a gun slews to where its gunner looks (degrees a tick). */
    static final float SLEW = 6.0F;
    /** The shot's speed out of the muzzle (blocks a tick). */
    public static final double SHOT_SPEED = 2.6;
    /** A mob chasing someone across her decks, at its own walking speed; strolling about them, slower, now and then. */
    static final double CHASE_SPEED = 1.0;
    static final double STROLL_SPEED = 0.6;
    static final int STROLL_LEAST = 80;
    static final int STROLL_MORE = 240;
    static final float STROLL_CHANCE = 0.6F;
    static final int STROLL_LINKS = 28;
    /**
     * Her sinking: the pack's sink clip (12 seconds: her drawing heels and goes 165 pixels down), then she keeps going down (blocks a
     * tick) until her keel is on the sea floor, and lies there, a wreck (debris on the sea floor, as the old ships went down).
     */
    public static final int SINK_TICKS = 240;
    static final double SINK_DIVE = 0.2;
    /** Below this (world y) there is no floor for her: she is gone. */
    static final double WORLD_FLOOR = -60.0;
    /** A blow this hard sinking her blows her up (an explosion of radius 5 or more at her hull); her bursts' span, gap and power. */
    static final float BLOWN_UP = 50.0F;
    static final int BURST_SPAN = 200;
    static final int BURST_GAP = 24;
    static final float BURST_POWER = 2.2F;
    /**
     * 5.4.3 (sea exploration: a sunk ship leaves provisions, chests floating in the water): this many ticks into her going down, a ship of the sea's own throws her chests of provisions up over her sides
     * (fleet/CrateLoot, fleet/FloatingCrate); they splash down beside her and float. (A player's own ship sends her stores up in a floating
     * chest once she lies on the sea floor instead: {@link #salvage}.)
     */
    static final int CRATES_AT = 30;

    public final String typeId;
    /** Her type fitted with what is installed (ShipTypes.fitted; 5.0.4): her collision, beds and guns are what she carries. */
    public ShipType type;
    /**
     * 5.0.4 (the fleet pack's design: ships start bare; the shipwright's hammer fits them, client/fleet/ShipyardScreen): her rig (the catalog's),
     * the outfit slots installed, her fitting choices (slot to choice: the figurehead, ...), her owner (who launched her; null: anyone),
     * synced to every client as one tag (OUTFIT), saved with her.
     */
    public String rig = "working";
    /** 5.5.4: the hull shell she wears (ShipType.Shell: the standard, or one of the hull collection's, set at a shipwright's dock). */
    public String shell = ShipType.STANDARD_SHELL;
    public final java.util.Set<String> installed = new java.util.TreeSet<>();
    /** 1.8.8: where her guns stand that are not at their slots' own places (fleet/GunPlaces: slot to place); saved and synced in her outfit. */
    public final java.util.Map<String, GunPlaces.Place> gunPlaces = new java.util.TreeMap<>();
    public final java.util.Map<String, String> options = new java.util.TreeMap<>();
    public java.util.UUID owner;
    /**
     * 5.0.5: her look (fleet/ShipLook): her paint (a colour for each paint group of her type, ShipLook.ORIGINAL for her own), her flag
     * (32 x 16 cells) and her name ("": her hull's). Saved and synced with her outfit. 7.1.8: the flag is her own; while her owner sails
     * with a crew that has a banner she flies that ({@link #crewFlag}), and her own again once they part.
     */
    public int[] paint = new int[0];
    public byte[] flag = ShipLook.blankFlag();
    public String name = "";
    /** Each of her sails' own colour and whether her banner shows on it (fleet/SailPaint), and what the menu tries on them (null: hers). */
    public int[] sailPaint = new int[0];
    public int[] previewSails;
    /** On the client: the look the hammer's menu is trying on her while it is open (null: her own). */
    public int[] previewPaint;
    /** 5.1.3: her livery (ShipLook.STANDARD or 1, the pack's alternate atlas) and her sail cloth (ShipLook.HERALDIC or PLAIN). */
    public int livery;
    public int sails;
    public byte[] previewFlag;
    /**
     * 5.2.6: her figurehead: one of the fleet's carvings (fleet/Figureheads) worn in place of her own ("": her own), saved and synced
     * with her outfit, carried to her next hull on a trade-up; and on the client the carving the hammer's menu is trying on her (null:
     * none tried, "" her own tried).
     */
    public String figurehead = "";
    public String previewFigurehead;
    static final net.minecraft.network.syncher.EntityDataAccessor<CompoundTag> OUTFIT =
        net.minecraft.network.syncher.SynchedEntityData.m_135353_(FleetShip.class, net.minecraft.network.syncher.EntityDataSerializers.f_135042_);
    private CompoundTag outfitShown;
    /** The ancient cannons set into her guns (ancient/AncientFit), by their guns' keys (Gunnery.key); told to every client, saved with her. */
    public final java.util.TreeMap<String, com.hexhaki.piece.ancient.AncientFit> ancients = new java.util.TreeMap<>();
    static final net.minecraft.network.syncher.EntityDataAccessor<String> ANCIENTS =
        net.minecraft.network.syncher.SynchedEntityData.m_135353_(FleetShip.class, net.minecraft.network.syncher.EntityDataSerializers.f_135030_);
    private String ancientsShown = "";
    /** What throws her across the sea (blocks a tick; server/ShipStrikes.shove): it dies away by itself. Never saved. */
    private double thrownX;
    private double thrownZ;
    /** How much of it is left after a tick, the fastest it ever is, and what an anchor leaves of it. */
    static final double THROWN_LEFT = 0.94;
    static final double THROWN = 0.8;
    static final double THROWN_ANCHORED = 0.4;
    /**
     * 5.2.1 (the chart table's self-updating journey map): her journey (fleet/Chart: her track and the land seen
     * from her, kept and drawn on the server) and the chart drawn of it, sent to every client (CHART: its inks, Chart.pack) and laid on
     * her chart tables (client/fleet/Furnishing, ChartTextures).
     */
    public final Chart chart = new Chart();
    static final net.minecraft.network.syncher.EntityDataAccessor<CompoundTag> CHART =
        net.minecraft.network.syncher.SynchedEntityData.m_135353_(FleetShip.class, net.minecraft.network.syncher.EntityDataSerializers.f_135042_);
    private int chartAge;
    private int chartDrawnAt = -1000;
    private boolean chartChanged = true;
    private double surveyedX = Double.NaN;
    private double surveyedZ;
    private double chartDrawnX = Double.NaN;
    private double chartDrawnZ;
    /** Where she is now (server: after this tick's way; client: as played) and a tick ago. */
    public final Frame frame = new Frame();
    public final Frame before = new Frame();
    public final ShipMotion motion = new ShipMotion();
    private DeckMover.Hull hull;
    private AnimatableInstanceCache cache;
    /** Her stations: 0 the helm, then each gun in her type's order; who stands at each (entity id), -1 none. */
    public int[] stationRider;
    /** Each gun's traverse and elevation (degrees) and ticks until it may fire again. */
    public float[] gunYaw;
    public float[] gunPitch;
    public int[] gunReload;
    /** 5.1.8: the cannonballs loaded in each gun (fleet/Gunnery: one a barrel), saved with her by the gun's socket (the server's). */
    public int[] gunLoad;
    /** The server: guns fired this tick (told with her state). */
    public final List<Integer> shots = new ArrayList<>();
    /** The server: everyone she carries (not players: they say so themselves), kept from her tick for her state. */
    public final List<Entity> aboard = new ArrayList<>();
    /** The server: the helm's keys a tick ago (sails are set a step a press). */
    private boolean wasAhead;
    private boolean wasAstern;
    /** Ticks she has been in the world (her rocking's and her flags' clock). */
    public int age;
    /** Her hull's strength left and its whole. */
    public float health;
    /** 5.5.4: her hull shell's (an armoured icebreaker is stronger; her damage kept as a share when it changes). */
    public float maxHealth;
    /** Ticks she has been sinking (0 afloat). From the first, no one stands on her or is dry in her: she floods. */
    public int sinkTicks;
    /** Where her waterline was when she began to go down (her dive's start). */
    public double sinkFromY;
    /** She lies on the sea floor, a wreck (no one stands on her or is hit by her: the sea's). */
    public boolean wreck;
    /** Her last blow was a really destructive one: she blows up as she goes. */
    public boolean blownUp;
    /**
     * 5.3.8 (sea exploration: the ships that spawn on their own are never a player's to take): one of the sea's own ships
     * (server/SeaShipsServer). No player ever
     * takes her helm or her guns, opens her chests, sleeps in her beds, mends her or fits her out; she sails herself
     * ({@link #autopilot}); she goes with her crew once no player has been near her a while ({@link #naturalTick}), and is never saved
     * ({@link #m_142391_}: the world letting go of her waters, she is gone). Saved and synced with her outfit.
     */
    public boolean natural;
    /** 5.5.1: what she is if she is the sea's own (SeaShips.HUNTING, PASSING, CIVILIAN; never saved, as she is not). */
    public int seaKind = SeaShips.HUNTING;
    /**
     * Phase 6 (the timed world events, server/WorldEvents): the number of the event she is one of (-1: none), and whether she is
     * held where she lies (a sinking ship to rescue, a merchant at anchor: her sails in, her anchor down, no course of her own). Never
     * saved: the sea's own ships never are.
     */
    public long event = -1L;
    public boolean adrift;
    /** One of the two of a Buster Call (server/BusterServer): she stays while it lasts, however far off everyone is. */
    public boolean called;
    /** A warship bringing Marines ashore (server/LandingServer): she keeps the heading she was given, and her sails are set for her. */
    private boolean piloted;
    /** Her gangway (landing/Gangway), as every client draws it: its numbers, whether it is out, and since when (game ticks); empty: none. */
    static final net.minecraft.network.syncher.EntityDataAccessor<CompoundTag> GANGWAY =
        net.minecraft.network.syncher.SynchedEntityData.m_135353_(FleetShip.class, net.minecraft.network.syncher.EntityDataSerializers.f_135042_);
    /** How her doors stand (fleet/DoorKeeper), in one word. */
    static final net.minecraft.network.syncher.EntityDataAccessor<String> DOORS =
        net.minecraft.network.syncher.SynchedEntityData.m_135353_(FleetShip.class, net.minecraft.network.syncher.EntityDataSerializers.f_135030_);
    final DoorKeeper doors = new DoorKeeper(this);
    private CompoundTag gangwaySeen;
    private com.hexhaki.piece.landing.Gangway gangway;
    /** 5.3.8: the sea's own ship: her crew still to come aboard (once her walking graph is ready), and her crew aboard (their UUIDs). */
    public int crewWanted;
    /** How many of them she sails with in all. */
    public int crewAll;
    public final List<java.util.UUID> crew = new ArrayList<>();
    /** 5.3.8: ticks with no player within SeaShips.GONE of her; her course (Minecraft's yaw, radians; NaN: none yet) and until when. */
    private int alone;
    private double course = Double.NaN;
    private int courseUntil;
    private boolean headed;
    /**
     * 5.3.9 (the sea exploration's item 4, "pirates usually fight marines"): the sea's own ship's foe (its entity id; -1: none), taken
     * by server/SeaShipsServer.hostile or by a ball of hers (the ship that fired it: {@link #provokedBy}); her gun crews' aim spread for
     * the shot each gun has coming (degrees).
     */
    public int foe = -1;
    private int provokedBy = -1;
    /**
     * 5.4.2 (fleet/CrewPosts: "if you kill the driver, the ship should stop ... if you kill the entire crew, I think the ship should go
     * down"; "they have to physically go to the cannon, mount it, and use it to shoot and reload"): the sea's own ship's crew at their
     * posts, the server's, never saved: each sailor's post (a station: 0 her helm, a gun's; none: absent), her helmsman, her officers,
     * whether her crew has come aboard, and when she last had a foe (her age).
     */
    public final java.util.Map<java.util.UUID, Integer> posts = new java.util.HashMap<>();
    public java.util.UUID helmsman;
    public final java.util.Set<java.util.UUID> officers = new java.util.HashSet<>();
    public boolean mustered;
    private int foeSeenAt = Integer.MIN_VALUE / 2;
    private float[] spreadYaw = new float[0];
    private float[] spreadPitch = new float[0];
    /** The server: hits her hull took this tick (told with her state, her damage pulse). */
    public int hits;
    /** 5.7.8, the server: her state as last told (server/FleetServer.fleetTick: one unchanged and empty is told less often). */
    public FleetPlayback.State told;
    /** 5.4.1: when a blow or a ball last struck her, and when a plank last went into her (game ticks; fleet/Mending: under fire). */
    public long hitAt = Long.MIN_VALUE;
    /** The game time a gun of hers last fired (the server; never saved). */
    private long firedAt = Long.MIN_VALUE;
    public long mendAt = Long.MIN_VALUE;
    /** 5.4.0, the server: each user's last blow on her (server/ShipStrikes: fleet/ShipBlows.GAP), by her age. Never saved. */
    private final java.util.Map<java.util.UUID, Struck> struckAt = new java.util.HashMap<>();

    /** A user's blow on her: when, and what it has taken in all within its GAP. */
    private record Struck(long at, float amount) {
    }
    /** The client: her age when her hull was last hit (the damage clip's start). */
    public double hurtAt = -1000.0;

    // the client
    /** Her states as told, played behind (client). */
    public final FleetPlayback playback = new FleetPlayback();
    /** The client's view of her: how far her sails are set and her anchor down (0..1, eased), her rudder, each gun's last shot. */
    public float sailShown;
    public float sailShownO;
    public float anchorShown = 1.0F;
    public float anchorShownO = 1.0F;
    public float rudderShown;
    public float rudderShownO;
    public double[] gunFiredAt;
    /** How far each gun's barrel is drawn run back (blocks; client/fleet/FleetModel, as it poses her). */
    public double[] gunSlid;
    public float[] gunYawO;
    public float[] gunPitchO;
    /** The renderer's partial tick for this frame (client/fleet/FleetRenderer sets it before drawing). */
    public float renderPartial;
    /** Her speed as last told (blocks a tick), for her rocking. */
    public float speedShown;
    /**
     * 5.2.4: her hull's bone as last drawn (fleet/ShipPose.HULL: her sway, her damage pulse, her sinking; client/fleet/FleetModel sets
     * it): her furniture and what is drawn on her floors go with it (ShipPose.swayed).
     */
    public final double[] hullShown = {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0};

    public FleetShip(EntityType<? extends FleetShip> entityType, Level level, String typeId) {
        super(entityType, level);
        this.typeId = typeId;
        this.type = ShipTypes.get(typeId);
        this.gunArrays(null);
        this.f_19811_ = true; // noCulling: she is far bigger than her box
        this.maxHealth = this.type.hullStrength;
        this.paint = ShipLook.originalPaint(this.type);
        this.sailPaint = SailPaint.blank(this.type);
        this.health = this.maxHealth;
        // 5.2.4 (no furniture is placed for the player: every piece is set by hand): she comes with no furniture
        // set; her joiner's bench and cast iron stove are her buyer's to set (FleetShip.starterFurniture)
        this.refit();
    }

    /** Her gun arrays for her type's guns, each gun's own kept from {@code was} (the type she had) where it is still hers. */
    private void gunArrays(ShipType was) {
        int guns = this.type.guns.size();
        java.util.List<Seats.Seat> seats = this.type.seats();
        int[] rider = new int[1 + guns + seats.size()];
        float[] yaw = new float[guns];
        float[] pitch = new float[guns];
        int[] reload = new int[guns];
        int[] load = new int[guns];
        double[] fired = new double[guns];
        float[] yawO = new float[guns];
        float[] pitchO = new float[guns];
        java.util.Arrays.fill(rider, -1);
        java.util.Arrays.fill(fired, -1000.0);
        if (was != null) {
            rider[0] = this.stationRider[0];
            for (int g = 0; g < guns; g++) {
                int o = gunOf(was, this.type.guns.get(g));
                if (o >= 0) {
                    rider[1 + g] = this.stationRider[1 + o];
                    yaw[g] = this.gunYaw[o];
                    pitch[g] = this.gunPitch[o];
                    reload[g] = this.gunReload[o];
                    load[g] = this.gunLoad[o];
                    fired[g] = this.gunFiredAt[o];
                    yawO[g] = this.gunYawO[o];
                    pitchO[g] = this.gunPitchO[o];
                }
            }
            // 5.1.9: a sitter keeps the seat she had (by its name) while it is still hers
            java.util.List<Seats.Seat> had = was.seats();
            for (int j = 0; j < seats.size(); j++) {
                int o = seatIndex(had, seats.get(j).name());
                int at = 1 + was.guns.size() + o;
                if (o >= 0 && at < this.stationRider.length) {
                    rider[1 + guns + j] = this.stationRider[at];
                }
            }
        }
        this.stationRider = rider;
        this.gunYaw = yaw;
        this.gunPitch = pitch;
        this.gunReload = reload;
        this.gunLoad = load;
        this.gunFiredAt = fired;
        this.gunSlid = new double[guns];
        this.gunYawO = yawO;
        this.gunPitchO = pitchO;
    }

    /**
     * 5.0.4: her installed cargo chests' contents, by socket (Shipwright.CHEST_SLOTS each, a Minecraft chest's), saved with her; 5.1.5:
     * her furniture's (chests, lockers, trunks, toolboxes, bookshelves: fleet/Dockyard.Piece.rows), by its place.
     */
    public final java.util.Map<String, Locker> chests = new java.util.TreeMap<>();
    /** What her decorations gave today, by their place (fleet/Decor.mark; a coat stand's: 1 while an outfit hangs there). In her outfit. */
    public final java.util.Map<String, Integer> marks = new java.util.TreeMap<>();
    /** The outfits hung on her coat stands, by their place (four slots, helmet to boots); the server's, saved with her. */
    public final java.util.Map<String, Locker> outfits = new java.util.TreeMap<>();
    /** 5.1.5: her furniture (place to piece, fleet/Dockyard) and her stoves alight, saved and synced with her outfit. */
    public final java.util.Map<String, String> furniture = new java.util.TreeMap<>();
    public final java.util.Set<String> lit = new java.util.TreeSet<>();
    /** 5.2.0: her lamps put out (a lamp is alight unless it is here), saved and synced with her outfit. */
    public final java.util.Set<String> dark = new java.util.TreeSet<>();
    /** 5.1.5: her stoves' and brewing tables' work (the server), by place, saved with her. */
    public final java.util.Map<String, Stove> stoves = new java.util.TreeMap<>();
    public final java.util.Map<String, Still> stills = new java.util.TreeMap<>();
    /**
     * 5.1.5: what her refit to the fleet's cabin collection could not set in her rooms (her old berths and cargo chests, their
     * contents), given once to her owner as soon as they are aboard her (saved with her until then).
     */
    public final java.util.List<net.minecraft.world.item.ItemStack> recovered = new ArrayList<>();
    private final java.util.Random furnitureRandom = new java.util.Random();

    /** An installed cargo chest's contents (made empty the first time), or null if that chest is not hers. */
    public Locker chest(String socket) {
        ShipType.Slot slot = this.type.bare.slot(socket);
        if (slot == null || !slot.kind().startsWith("cargo") || !this.installed.contains(socket)) {
            return null;
        }
        return this.chests.computeIfAbsent(socket, s -> new Locker(Shipwright.CHEST_SLOTS));
    }

    /** 5.1.5: her rooms (fleet/Dockyard), or null. */
    /** 5.2.0: what changes whenever her outfit as last shown on this client does (client/fleet/ShipLights: her lights laid again). */
    public Object outfitStamp() {
        return this.outfitShown;
    }

    public Dockyard.Rooms rooms() {
        return Dockyard.rooms(this.type.bare.id, this.shell); // 5.5.4: on her hull shell's grid
    }

    /**
     * 5.2.4: what a new ship's buyer is given to set anywhere aboard her (the menu crafts, the player places): her joiner's
     * bench (a crafting bench) and cast iron stove (a furnace), into their inventory (what does not fit at their feet).
     */
    public static void starterFurniture(net.minecraft.world.entity.player.Player to) {
        for (String piece : new String[] {Dockyard.BENCH, Dockyard.STOVE}) {
            net.minecraft.world.item.Item item = com.hexhaki.piece.PieceItems.furniture(piece);
            if (item != null) {
                net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(item, 1);
                if (!to.m_150109_().m_36054_(stack)) {
                    to.m_36176_(stack, false);
                }
            }
        }
    }

    /**
     * 5.2.4: her piece at {@code from} moved to {@code to} (turned in place: its socket is where it stands), with what it holds (its
     * slots, a stove's fire and work, a brew, a lamp put out) and what stands on it, moved on top of it.
     */
    public void rekey(String from, String to) {
        if (from.equals(to) || !this.furniture.containsKey(from)) {
            return;
        }
        java.util.List<String> moving = new ArrayList<>(Dockyard.onTop(this.furniture, from));
        moving.add(0, from);
        for (String was : moving) {
            String now = to + was.substring(from.length());
            this.furniture.put(now, this.furniture.remove(was));
            Locker box = this.chests.remove(was);
            if (box != null) {
                box.near = null;
                this.chests.put(now, box);
            }
            Stove st = this.stoves.remove(was);
            if (st != null) {
                st.items.near = null;
                this.stoves.put(now, st);
            }
            Still still = this.stills.remove(was);
            if (still != null) {
                still.items.near = null;
                this.stills.put(now, still);
            }
            if (this.lit.remove(was)) {
                this.lit.add(now);
            }
            if (this.dark.remove(was)) {
                this.dark.add(now);
            }
            Integer mark = this.marks.remove(was);
            if (mark != null) {
                this.marks.put(now, mark);
            }
            Locker worn = this.outfits.remove(was);
            if (worn != null) {
                this.outfits.put(now, worn);
            }
        }
    }

    /** 5.1.5: the slots of her piece at {@code socket} if it holds things (made empty the first time), else null. */
    public Locker locker(String socket) {
        Dockyard.Piece p = Dockyard.piece(this.furniture.get(socket));
        if (p == null || p.rows() == 0) {
            return null;
        }
        Locker box = this.chests.get(socket);
        if (box == null || box.m_6643_() != p.rows() * 9) {
            Locker made = new Locker(p.rows() * 9);
            if (box != null) {
                // 5.1.9 (a stores crate climbed: its slots grow, its things kept): a menu still open on the old one closes, and no click
                // reaches it (Minecraft asks the menu's stillValid first)
                box.near = null;
                for (int i = 0; i < Math.min(box.m_6643_(), made.m_6643_()); i++) {
                    made.m_6836_(i, box.m_8020_(i));
                }
                // 5.4.9: never lost: what no longer fits a smaller one is kept for her owner, handed to them aboard (recovered)
                for (int i = made.m_6643_(); i < box.m_6643_(); i++) {
                    if (!box.m_8020_(i).m_41619_()) {
                        this.recovered.add(box.m_8020_(i));
                    }
                }
            }
            box = made;
            this.chests.put(socket, box);
        }
        return box;
    }

    /** What hangs on her coat stand at {@code socket} (helmet, chestplate, leggings, boots), or null if none stands there. */
    public Locker outfit(String socket) {
        return Decor.of(this.furniture.get(socket)) == Decor.COAT ? this.outfits.computeIfAbsent(socket, k -> new Locker(4)) : null;
    }

    /** The mark of her decoration at {@code socket} (fleet/Decor), 0 for none. */
    public int mark(String socket) {
        Integer mark = this.marks.get(socket);
        return mark == null ? 0 : mark;
    }

    /** The server: her decoration at {@code socket} marked, and everyone told. */
    public void mark(String socket, int mark) {
        if (mark == 0) {
            this.marks.remove(socket);
        } else {
            this.marks.put(socket, mark);
        }
        this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
    }

    /** 5.1.5: her stove at {@code socket} (its fire out the first time), or null if no stove stands there. */
    public Stove stove(String socket) {
        Dockyard.Piece p = Dockyard.piece(this.furniture.get(socket));
        if (p == null || !p.stove()) {
            return null;
        }
        Stove st = this.stoves.get(socket);
        if (st == null || !st.behavior.equals(p.behavior())) {
            st = new Stove(p.behavior());
            this.stoves.put(socket, st);
        }
        return st;
    }

    /** 5.1.5: her brewing table at {@code socket}, or null. */
    public Still still(String socket) {
        Dockyard.Piece p = Dockyard.piece(this.furniture.get(socket));
        if (p == null || !Dockyard.BREWING.equals(p.behavior())) {
            return null;
        }
        return this.stills.computeIfAbsent(socket, k -> new Still());
    }

    /**
     * 5.1.5: what her piece at {@code socket} holds taken out of her (its slots, a stove's or a brewing table's), its menus closed: into
     * {@code to}'s inventory (null: kept in {@code into}), what does not fit dropped at their feet.
     */
    public void empty(String socket, net.minecraft.world.entity.player.Player to, java.util.List<net.minecraft.world.item.ItemStack> into) {
        java.util.List<net.minecraft.world.SimpleContainer> boxes = new ArrayList<>();
        Locker box = this.chests.remove(socket);
        if (box != null) {
            boxes.add(box);
        }
        Stove st = this.stoves.remove(socket);
        if (st != null) {
            boxes.add(st.items);
        }
        Still still = this.stills.remove(socket);
        if (still != null) {
            boxes.add(still.items);
        }
        Locker worn = this.outfits.remove(socket);
        if (worn != null) {
            boxes.add(worn);
        }
        this.lit.remove(socket);
        this.dark.remove(socket);
        this.doors.gone(socket);
        this.marks.remove(socket);
        for (net.minecraft.world.SimpleContainer b : boxes) {
            if (b instanceof Locker l) {
                l.near = null; // a menu on it closes
            }
            for (int i = 0; i < b.m_6643_(); i++) {
                net.minecraft.world.item.ItemStack stack = b.m_8020_(i);
                if (stack.m_41619_()) {
                    continue;
                }
                b.m_6836_(i, net.minecraft.world.item.ItemStack.f_41583_);
                if (to == null) {
                    into.add(stack);
                } else if (!to.m_150109_().m_36054_(stack)) {
                    to.m_36176_(stack, false);
                }
            }
        }
    }

    /** A chest taken off: its contents into {@code to}'s inventory, what does not fit dropped at their feet. */
    public void dropChest(String socket, net.minecraft.world.entity.player.Player to) {
        this.empty(socket, to, null);
    }

    /** A chest kept through a trade up: its contents taken from {@code from}'s. */
    public void takeChest(String socket, FleetShip from) {
        Locker box = from.chests.remove(socket);
        if (box != null) {
            this.chests.put(socket, box);
        }
    }

    /** 5.1.6: a piece moved through a trade up: what it holds (its slots, a stove's fire and work, a brew) taken from {@code from}'s. */
    public void takeFurniture(String socket, FleetShip from, String was) {
        Locker box = from.chests.remove(was);
        if (box != null) {
            box.near = null; // a menu on it closes
            this.chests.put(socket, box);
        }
        Stove st = from.stoves.remove(was);
        if (st != null) {
            st.items.near = null;
            this.stoves.put(socket, st);
            if (st.lit()) {
                this.lit.add(socket);
            }
        }
        Still still = from.stills.remove(was);
        if (still != null) {
            still.items.near = null;
            this.stills.put(socket, still);
        }
        from.lit.remove(was);
        if (from.dark.remove(was)) {
            this.dark.add(socket); // a lamp put out stays out
        }
        Integer mark = from.marks.remove(was);
        if (mark != null) {
            this.marks.put(socket, mark);
        }
        Locker worn = from.outfits.remove(was);
        if (worn != null) {
            this.outfits.put(socket, worn);
        }
    }

    /**
     * 5.2.0: her lamp at {@code socket} lit, or put out if alight (the server; every client told with her outfit); whether it is alight
     * now. Nothing (false) where no lamp stands.
     */
    public boolean toggleLamp(String socket) {
        Dockyard.Piece lamp = Dockyard.piece(this.furniture.get(socket));
        if (lamp == null || !Dockyard.LAMP.equals(lamp.behavior())) {
            return false;
        }
        boolean alight = !this.dark.remove(socket);
        if (alight) {
            this.dark.add(socket);
        }
        this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
        return !alight;
    }

    /** 5.1.5: whether anyone sleeps in her bed at {@code socket}. */
    public boolean sleepingIn(String socket) {
        java.util.List<ShipType.Point> beds = this.type.beds();
        for (Entity e : this.aboard) {
            if (e instanceof net.minecraft.world.entity.player.Player p && p.m_5803_()) {
                DeckState st = Decks.state(p);
                if (st.bedShip == this.m_19879_() && st.bedIndex >= 0 && st.bedIndex < beds.size() && Dockyard.bedAt(beds.get(st.bedIndex).name()).equals(socket)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether anyone is asleep aboard her (her berths are numbered as fitted: none are fitted or taken off meanwhile). */
    public boolean sleeping(String socket) {
        for (Entity e : this.aboard) {
            if (e instanceof net.minecraft.world.entity.player.Player p && p.m_5803_() && Decks.state(p).bedShip == this.m_19879_()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 5.1.5: her furniture's work this tick (the server): each stove's fire and cooking (the experience of what is taken from it given
     * out beside it; her look told when one is lit or goes out), each brewing table's brew, and what her refit could not place given
     * to her owner once they are aboard her.
     */
    void furnitureTick(ServerLevel level) {
        boolean changed = false;
        if (this.age % 20 == 11) {
            this.cookSpeed = 1.0; // 5.5.7: her captain's Expertise works her stoves faster (the progression system)
            net.minecraft.server.level.ServerPlayer captain = this.owner == null ? null : level.m_7654_().m_6846_().m_11259_(this.owner);
            if (captain != null) {
                this.cookSpeed = com.hexhaki.piece.progress.ProgressRules.workSpeed(
                    com.hexhaki.piece.server.ProgressServer.points(captain, com.hexhaki.piece.progress.Attribute.EXPERTISE));
            }
            if (level.m_46467_() < this.stokedTill) {
                this.cookSpeed *= Decor.HOTTER;
            }
            this.tendTrees(level);
        }
        for (java.util.Map.Entry<String, String> e : this.furniture.entrySet()) {
            String socket = e.getKey();
            Stove st = this.stove(socket);
            if (st != null) {
                st.speed = this.cookSpeed;
                st.tick(level);
                changed |= st.lit() ? this.lit.add(socket) : this.lit.remove(socket);
                int xp = st.taken(this.furnitureRandom);
                if (xp > 0) {
                    double[] w = this.pieceWorld(socket);
                    if (w != null) {
                        net.minecraft.world.entity.ExperienceOrb.m_147082_(level, new Vec3(w[0], w[1] + 0.5, w[2]), xp);
                    }
                }
                continue;
            }
            Still still = this.still(socket);
            if (still != null) {
                still.tick();
            }
        }
        if (changed) {
            this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
        }
        if (!this.recovered.isEmpty() && this.owner != null && this.age % 20 == 0) {
            net.minecraft.world.entity.player.Player p = level.m_46003_(this.owner);
            if (p != null && Decks.aboard(p) == this) {
                for (net.minecraft.world.item.ItemStack stack : this.recovered) {
                    if (!p.m_150109_().m_36054_(stack)) {
                        p.m_36176_(stack, false);
                    }
                }
                this.recovered.clear();
                if (p instanceof ServerPlayer owner) {
                    com.hexhaki.piece.server.Say.to(owner, com.hexhaki.piece.server.Say.SEA, this.type.name,
                        "what found no place aboard is in the pack");
                }
            }
        }
    }

    /** Until when her bellows feed her stoves (the world's ticks). */
    private long stokedTill = Long.MIN_VALUE;

    /** Her stoves fed by the bellows till {@code till}; false if she has none. */
    public boolean stoked(long till) {
        for (String socket : this.furniture.keySet()) {
            if (this.stove(socket) != null) {
                this.stokedTill = till;
                return true;
            }
        }
        return false;
    }

    /** What her people picked off her trees and carry about her, till it is handed over or put away (fleet/Harvest); saved with {@link #recovered}. */
    public final java.util.Map<java.util.UUID, java.util.List<net.minecraft.world.item.ItemStack>> picked = new java.util.HashMap<>();
    /** The world's day time and its ticks as her trees were last looked after, and how far the days fell behind since her marks were set right. */
    private long treesDay = Long.MIN_VALUE;
    private long treesAt;
    private long treesBehind;

    /** Once a second (the server): a tree new to her is planted, a clock that stood still or went back is made up for, fruit nobody carries any more put away. */
    private void tendTrees(ServerLevel level) {
        long day = level.m_46468_();
        long now = level.m_46467_();
        if (this.treesDay != Long.MIN_VALUE) {
            this.treesBehind += Orchard.behind(this.treesDay, day, Math.max(0L, Math.min(200L, now - this.treesAt)));
        }
        this.treesDay = day;
        this.treesAt = now;
        boolean right = this.treesBehind >= Orchard.BEHIND;
        boolean changed = false;
        for (java.util.Map.Entry<String, String> e : this.furniture.entrySet()) {
            if (Orchard.fruit(e.getValue()) == null) {
                continue;
            }
            Integer mark = this.marks.get(e.getKey());
            if (mark == null || right) {
                this.marks.put(e.getKey(), mark == null ? Orchard.plant(day) : Orchard.catchUp(mark, this.treesBehind));
                changed = true;
            }
        }
        if (right) {
            this.treesBehind = 0L;
        }
        if (changed) {
            this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
        }
        Harvest.lost(this, level);
    }

    /** 5.1.5: her piece at {@code socket}'s middle in the world now, or null if none stands there. */
    public double[] pieceWorld(String socket) {
        Dockyard.Rooms rooms = this.rooms();
        Dockyard.Piece p = Dockyard.piece(this.furniture.get(socket));
        Dockyard.Socket s = rooms == null ? null : rooms.socket(this.furniture, socket);
        if (p == null || s == null) {
            return null;
        }
        double[] m = Dockyard.middle(s, p);
        double[] w = new double[3];
        this.frame.toWorld(m[0], m[1], m[2], w);
        return w;
    }

    /** 5.0.4: her outfit as one tag (OUTFIT, saved with her): her rig, installed slots, fitting choices and owner. */
    public CompoundTag outfitTag() {
        CompoundTag tag = new CompoundTag();
        tag.m_128359_("rig", this.rig);
        tag.m_128359_("shell", this.shell); // 5.5.4
        tag.m_128359_("installed", String.join(",", this.installed));
        tag.m_128359_("guns", GunPlaces.pack(this.gunPlaces)); // 1.8.8
        StringBuilder chosen = new StringBuilder();
        for (java.util.Map.Entry<String, String> e : this.options.entrySet()) {
            chosen.append(chosen.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(e.getValue());
        }
        tag.m_128359_("options", chosen.toString());
        tag.m_128359_("owner", this.owner == null ? "" : this.owner.toString());
        tag.m_128385_("paint", this.paint);
        tag.m_128385_("sailpaint", this.sailPaint);
        tag.m_128385_("flag", packFlag(this.flag));
        tag.m_128359_("name", this.name);
        tag.m_128405_("kin", this.kin); // 1.8.9
        tag.m_128359_("crew", this.crewName); // 5.5.5: her owner's crew's name (server/CrewServer), shown over her hull bar
        if (this.crewFlag != null) {
            tag.m_128385_("crewflag", packFlag(this.crewFlag)); // 7.1.8: and its banner, flown in place of her own flag
        }
        tag.m_128405_("livery", this.livery);
        tag.m_128405_("sails", this.sails);
        // 5.1.5: her furniture and her stoves alight
        StringBuilder placed = new StringBuilder();
        for (java.util.Map.Entry<String, String> e : this.furniture.entrySet()) {
            placed.append(placed.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(e.getValue());
        }
        tag.m_128359_("furniture", placed.toString());
        tag.m_128405_("furniture_v", FURNITURE_VERSION);
        tag.m_128359_("lit", String.join(",", this.lit));
        tag.m_128359_("dark", String.join(",", this.dark)); // 5.2.0
        tag.m_128359_("doors", this.doors.word());
        StringBuilder used = new StringBuilder();
        for (java.util.Map.Entry<String, Integer> e : this.marks.entrySet()) {
            used.append(used.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(e.getValue());
        }
        tag.m_128359_("marks", used.toString()); // what her decorations gave today (fleet/Decor)
        tag.m_128359_("figurehead", this.figurehead); // 5.2.6
        tag.m_128379_("natural", this.natural); // 5.3.8
        return tag;
    }

    /**
     * 5.1.5: her outfit's furniture as written (1: the fleet's cabin collection; 2, 5.1.9: her middle floor made over; 3, 5.2.4: on her
     * grid, each piece where it stands). An outfit with none is from before it.
     */
    static final int FURNITURE_VERSION = 3;

    /** Her furniture as her outfit writes it ("socket=piece;..."). */
    static java.util.Map<String, String> furnitureOf(String written) {
        java.util.Map<String, String> out = new java.util.TreeMap<>();
        for (String pair : written.split(";")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                out.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
        return out;
    }

    /** Her flag's cells (0..16) four to an int, for her tag. */
    public static int[] packFlag(byte[] flag) {
        int[] out = new int[(flag.length + 3) / 4];
        for (int i = 0; i < flag.length; i++) {
            out[i / 4] |= (flag[i] & 0xFF) << (8 * (i % 4));
        }
        return out;
    }

    public static byte[] unpackFlag(int[] packed) {
        byte[] flag = ShipLook.blankFlag();
        if (packed.length * 4 >= flag.length) {
            for (int i = 0; i < flag.length; i++) {
                flag[i] = (byte) (packed[i / 4] >> (8 * (i % 4)));
            }
        }
        return flag;
    }

    /** Her name as shown: the one her captain gave her, or her hull's. */
    public String shownName() {
        return this.name.isEmpty() ? this.type.bare.name : this.name;
    }

    /** 5.5.7: how many times as fast her stoves cook (her captain's Expertise, looked at each second; never saved). */
    double cookSpeed = 1.0;

    /** 5.5.5: her owner's crew's name ("" for none: no owner, or one in no crew), stamped by the server and synced in her outfit. */
    public String crewName = "";
    /** How often the server looks again at her owner's crew (ticks; server/CrewServer also stamps her at once on a change). */
    static final int CREW_EVERY = 40;

    /** 7.1.8: her owner's crew's banner (null: no crew, or one with none yet), stamped with {@link #crewName} and synced as it is. */
    public byte[] crewFlag;

    /** 7.1.8: the flag she flies: her crew's banner, else her own. */
    public byte[] flownFlag() {
        return this.crewFlag != null ? this.crewFlag : this.flag;
    }

    /** 5.5.5, the server: her owner's crew's name and banner as {@code name} and {@code banner}, sent to every client if they changed. */
    public void crewStamp(String name, byte[] banner) {
        String clean = name == null ? "" : name;
        if (!clean.equals(this.crewName) || !java.util.Arrays.equals(banner, this.crewFlag)) {
            this.crewName = clean;
            this.crewFlag = banner == null ? null : banner.clone();
            this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
        }
    }

    /** 1.8.9: what her owner's family is to her (family/HomeShip: NONE, HERS, ELSEWHERE), looked at by the server and synced in her outfit. */
    public int kin;

    /** The server: {@link #kin} as it is now, sent to every client if it changed. */
    public void kinStamp(int now) {
        if (now != this.kin) {
            this.kin = now;
            this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
        }
    }

    /** 5.5.5: her name as her hull bar shows it: with her owner's crew's after it. */
    public String barName() {
        return this.crewName.isEmpty() ? this.shownName() : this.shownName() + " - " + this.crewName;
    }

    /** 5.5.4: the hull shape the shipwright's menu tries on her (the client's, while its Shape tab is open; null: her own). */
    public String previewShell;

    /** 1.8.7: the hull the shipwright's menu tries her as (the client's, client/fleet/DesignTrial; null: her own). */
    public String previewDesign;

    /** 5.5.4: the bones of the hull shape drawn now: the menu's trial while it is open, else the one she wears. */
    public java.util.List<String> drawnShellBones() {
        ShipType.Shell trial = this.previewShell == null ? null : this.type.bare.shell(this.previewShell);
        return trial != null ? trial.bones() : this.type.worn().bones();
    }

    /** Her paint and flag as drawn now: the menu's trial on the client while it is open, else her own. */
    public int[] drawnPaint() {
        return this.previewPaint != null ? this.previewPaint : this.paint;
    }

    public int[] drawnSails() {
        return this.previewSails != null ? this.previewSails : this.sailPaint;
    }

    public byte[] drawnFlag() {
        return this.previewFlag != null ? this.previewFlag : this.flownFlag();
    }

    /** 5.2.6: her figurehead as drawn now: the menu's trial on the client while it is open, else hers ("": her own). */
    public String drawnFigurehead() {
        return this.previewFigurehead != null ? this.previewFigurehead : this.figurehead;
    }

    /** 5.0.4: her outfit from {@link #outfitTag} (unknown slots, rigs and choices left out): her type fitted to it. */
    public void outfit(CompoundTag tag) {
        String rigId = tag.m_128461_("rig");
        this.rig = this.type.bare.rig(rigId) != null ? rigId : "working";
        // 5.5.4: her hull shell (not one of hers: the standard)
        String shellId = tag.m_128461_("shell");
        ShipType standard = ShipTypes.get(this.typeId);
        this.shell = standard != null && standard.shell(shellId) != null ? shellId : ShipType.STANDARD_SHELL;
        this.installed.clear();
        for (String socket : tag.m_128461_("installed").split(",")) {
            if (!socket.isEmpty() && this.type.bare.slot(socket) != null) {
                this.installed.add(socket);
            }
        }
        // 1.8.8: her guns where her captain set them; one of them on a deck that is no longer hers: all at their homes, clear of each other
        this.gunPlaces.clear();
        java.util.Map<String, GunPlaces.Place> set = GunPlaces.unpack(tag.m_128461_("guns"));
        java.util.Map<String, GunPlaces.Place> stand = GunPlaces.valid(ShipTypes.shelled(this.type, this.shell), this.installed, set);
        if (stand.size() == set.size()) {
            this.gunPlaces.putAll(stand);
        }
        this.options.clear();
        for (String pair : tag.m_128461_("options").split(";")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String slot = pair.substring(0, eq);
                String choice = pair.substring(eq + 1);
                java.util.Map<String, java.util.List<String>> choices = this.type.bare.optionBones.get(slot);
                if (choices != null && choices.containsKey(choice)) {
                    this.options.put(slot, choice);
                }
            }
        }
        // 5.0.5: her look, what is not well formed for her type left as built
        int[] paint = tag.m_128441_("paint") ? tag.m_128465_("paint") : new int[0];
        byte[] flag = tag.m_128441_("flag") ? unpackFlag(tag.m_128465_("flag")) : ShipLook.blankFlag();
        ShipType bare = this.type.bare;
        this.paint = paint.length == bare.paintGroups.size() && ShipLook.valid(bare, paint, ShipLook.blankFlag()) ? paint : ShipLook.originalPaint(bare);
        this.flag = ShipLook.valid(bare, this.paint, flag) ? flag : ShipLook.blankFlag();
        this.name = ShipLook.cleanName(tag.m_128461_("name"));
        this.crewName = com.hexhaki.piece.crew.CrewRules.cleanName(tag.m_128461_("crew"));
        this.kin = tag.m_128451_("kin");
        byte[] banner = tag.m_128441_("crewflag") ? unpackFlag(tag.m_128465_("crewflag")) : null;
        this.crewFlag = banner != null && ShipLook.valid(bare, this.paint, banner) ? banner : null;
        // 5.1.3: her livery and sail cloth, as built where not hers to have
        int livery = tag.m_128451_("livery");
        int sails = tag.m_128451_("sails");
        this.livery = ShipLook.validCloth(bare, livery, ShipLook.HERALDIC) ? livery : ShipLook.STANDARD;
        this.sails = ShipLook.validCloth(bare, ShipLook.STANDARD, sails) ? sails : ShipLook.HERALDIC;
        // each sail's own colour; before there were any, the one her plain sails were painted in together
        if (tag.m_128441_("sailpaint")) {
            int[] each = tag.m_128465_("sailpaint");
            this.sailPaint = SailPaint.valid(bare, each) ? each : SailPaint.blank(bare);
        } else {
            this.sailPaint = SailPaint.fromPaint(bare, this.paint, this.flownFlag(), this.sails);
        }
        int together = SailPaint.group(bare);
        if (together >= 0) {
            this.paint[together] = ShipLook.ORIGINAL;
        }
        String who = tag.m_128461_("owner");
        try {
            this.owner = who.isEmpty() ? null : java.util.UUID.fromString(who);
        } catch (IllegalArgumentException bad) {
            this.owner = null;
        }
        // 5.1.5: her furniture where it may stand (the full review, 5.7.2: no outfit from before her grid is left to set on it)
        if (tag.m_128441_("furniture_v")) {
            this.furniture.clear();
            this.furniture.putAll(tag.m_128451_("furniture_v") >= 3 ? Dockyard.valid(this.rooms(), furnitureOf(tag.m_128461_("furniture")))
                : java.util.Map.of());
        }
        // 5.2.6: her carving, if it is one of the catalogue's (one written before it, or one no longer there: her own)
        String carving = tag.m_128461_("figurehead");
        this.figurehead = Figureheads.get(carving) != null ? carving : "";
        this.natural = tag.m_128471_("natural"); // 5.3.8
        this.lit.clear();
        for (String socket : tag.m_128461_("lit").split(",")) {
            if (this.furniture.containsKey(socket)) {
                this.lit.add(socket);
            }
        }
        this.marks.clear();
        for (java.util.Map.Entry<String, String> e : furnitureOf(tag.m_128461_("marks")).entrySet()) {
            if (this.furniture.containsKey(e.getKey())) {
                try {
                    this.marks.put(e.getKey(), Integer.valueOf(e.getValue()));
                } catch (NumberFormatException bad) {
                    // not a mark: as good as new
                }
            }
        }
        // 5.2.0: her lamps put out (one written before 5.2.0 has none: every lamp alight)
        this.dark.clear();
        for (String socket : tag.m_128461_("dark").split(",")) {
            Dockyard.Piece lamp = Dockyard.piece(this.furniture.get(socket));
            if (lamp != null && Dockyard.LAMP.equals(lamp.behavior())) {
                this.dark.add(socket);
            }
        }
        if (!this.m_9236_().f_46443_) {
            this.doors.read(tag.m_128461_("doors")); // (a client hears of them by themselves: DOORS)
            this.tellDoors(this.doors.word());
        }
        this.refit();
    }

    /**
     * 5.0.4: her type fitted to what she has installed now (ShipTypes.fitted): her collision and walking paths, her beds and her guns
     * (a gun's aim, reload and gunner kept where it is still hers; a gunner at a gun taken off goes back to her deck). On the server her
     * outfit is sent to every client (OUTFIT).
     */
    public void refit() {
        ShipType was = this.type;
        // 5.5.4: in her hull shell (its solids, its hull's strength: her damage kept as a share of it)
        ShipType now = ShipTypes.fitted(ShipTypes.shelled(this.type, this.shell), this.installed, this.furniture, this.gunPlaces);
        if (now.hullStrength != this.maxHealth && now.hullStrength > 0) {
            float share = this.maxHealth > 0 ? this.health / this.maxHealth : 1.0F;
            this.maxHealth = now.hullStrength;
            this.health = Math.max(0.0F, Math.min(this.maxHealth, share * this.maxHealth));
        }
        if (now != was) {
            if (!this.m_9236_().f_46443_) {
                for (int i = 1; i < this.stationRider.length; i++) {
                    if (this.stationRider[i] >= 0 && !kept(was, now, i)) {
                        Entity rider = this.m_9236_().m_6815_(this.stationRider[i]);
                        if (rider != null) {
                            rider.m_8127_();
                        }
                        this.stationRider[i] = -1;
                    }
                }
            }
            this.type = now;
            this.gunArrays(was);
            if (this.hull != null) {
                this.hull = new DeckMover.Hull(this.type, this.frame, this.m_19879_());
            }
            if (!this.m_9236_().f_46443_) {
                this.settleAboard(was, now); // 5.8.2: the mobs where her new planks go set clear on them (players: by their own game)
            }
        }
        // 5.0.4: her rig's handling (the topsail: more sail, a heavier mast, a little slower to turn)
        ShipType.Rig rig = this.type.rig(this.rig);
        this.motion.rig(rig == null ? null : rig.factors());
        ShipType.Shell worn = this.type.worn(); // 5.5.4: and her hull shell's (a clipper quicker, an icebreaker slower, ...)
        this.motion.shell(worn.speed(), worn.turn());
        if (!this.m_9236_().f_46443_) {
            this.f_19804_.m_135381_(OUTFIT, this.outfitTag());
        }
    }

    /**
     * 5.8.2: the mobs aboard her whose place her change from {@code was} to {@code now} takes (fleet/Refit.inTheWay: inside her new planks,
     * or her deck gone from under them) set clear on her new planks (Refit.place). A player sets themselves, the tick their game draws
     * her new hull (client/fleet/FleetClient.settleLocal): the server takes their word for their place on her.
     */
    void settleAboard(ShipType was, ShipType now) {
        DeckSolver solver = new DeckSolver();
        double[] l = new double[3];
        double[] to = new double[3];
        double[] w = new double[3];
        for (Entity e : new ArrayList<>(this.aboard)) {
            if (e instanceof Player || e.m_20159_() || !e.m_6084_()) {
                continue;
            }
            this.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            double half = e.m_20205_() * 0.5;
            if (!Refit.inTheWay(solver, was, now, l[0], l[1], l[2], half, e.m_20206_())) {
                continue;
            }
            Refit.place(solver, now, l[0], l[1], l[2], half, e.m_20206_(), to);
            this.frame.toWorld(to[0], to[1], to[2], w);
            e.m_6034_(w[0], w[1], w[2]);
            e.m_20334_(0.0, 0.0, 0.0);
            e.f_19789_ = 0.0F;
            Decks.state(e).navPath = null;
        }
    }

    /**
     * 5.8.2: whoever (aboard her, or any player by her) her solids changing to {@code now} would leave inside them or over the sea
     * (fleet/Refit.inTheWay), or null: a fitting is not set where someone stands (server/ShipyardServer.place), as a piece of furniture
     * is not (server/FurnitureServer.standing).
     */
    public Entity inTheWay(ShipType now) {
        List<Entity> near = new ArrayList<>(this.aboard);
        if (this.m_9236_() instanceof ServerLevel level) {
            AABB about = this.box(this.frame, 1.0);
            for (ServerPlayer p : level.m_6907_()) {
                if (!near.contains(p) && p.m_20191_().m_82381_(about)) {
                    near.add(p);
                }
            }
        }
        DeckSolver solver = new DeckSolver();
        double[] l = new double[3];
        for (Entity e : near) {
            if (e.m_20159_() || !e.m_6084_()) {
                continue;
            }
            this.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            if (Refit.inTheWay(solver, this.type, now, l[0], l[1], l[2], e.m_20205_() * 0.5, e.m_20206_())) {
                return e;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------------ her frame

    /** In her level with her frame set (her solids count from then on). */
    public boolean ready() {
        return this.hull != null;
    }

    /** Her solids count (her decks held, her hold dry, her hull hit): afloat; sinking, she hands everyone over to the sea. */
    /** Whether she is going down (her hull gone, or her crew all dead). */
    public boolean sinking() {
        return this.sinkTicks > 0;
    }

    public boolean solid() {
        return this.hull != null && this.sinkTicks == 0;
    }

    /**
     * The server: her hull takes a hit ({@code by} the one who fired, for the record): her damage pulse, and at nothing left she begins
     * to sink (everyone at her stations let go, her way lost, her decks and hold no longer hers to stand on or keep dry).
     */
    public void damage(float amount, Entity by) {
        this.damage(amount, by, true);
    }

    /**
     * As above; {@code loud}: her timbers' crack is heard (a ball's, an explosion's). 5.4.0: a fruit's, a blade's or the Haki's blow
     * (server/ShipStrikes) is quiet: the move's own sound is the moment's one (THE SOUND RULE), her shudder shows it.
     */
    public void damage(float amount, Entity by, boolean loud) {
        if (this.m_9236_().f_46443_ || this.sinkTicks > 0 || amount <= 0.0F || immortal()) {
            return;
        }
        if (com.hexhaki.piece.server.CrewServer.spares(this, by)) {
            return; // 5.5.5: her owner's or a crewmate's ball or blow never harms her (6.0.9: it passes through her: CrewServer.passes)
        }
        com.hexhaki.piece.server.WorldEvents.shipHit(this, by, amount); // phase 6: an event's ship, its hand's points
        this.health = Math.max(0.0F, this.health - amount);
        this.hits++;
        this.hitAt = this.m_9236_().m_46467_();
        if (loud) {
            FleetSounds.hit(this);
        }
        if (this.health <= 0.0F) {
            com.hexhaki.piece.server.ProgressServer.sunk(this, by); // the progression system: XP for a ship sunk
            com.hexhaki.piece.server.ShipFamily.sunk(this);
            this.sinkTicks = 1;
            com.hexhaki.piece.server.Wreck.sunk(this); // 5.6.7: her crew wrecked: no word, no swimming
            com.hexhaki.piece.server.WorldEvents.shipSunk(this, by); // phase 6: one of an event's ships gone down
            // a really destructive blow (a dragon's, the Gura fruit's): she blows up as she goes
            this.blownUp = amount >= BLOWN_UP;
            this.sinkFromY = this.frame.y;
            com.hexhaki.piece.server.AncientServer.sunk(this, (ServerLevel) this.m_9236_());
            this.m_20153_();
            this.motion.sails = 0;
            this.motion.anchored = false;
            java.util.Arrays.fill(this.stationRider, -1);
            FleetSounds.sinking(this);
        }
    }

    /**
     * 5.4.8 (a player's ship is their base, kept safe while they are away): a player's ship whose owner is not on the server takes no
     * harm of any kind (no ball, blow, beast, lightning, whirlpool or foundering), so it is never lost while they are away; with no
     * player aboard she is also held where she lies ({@link #held}, 6.0.9).
     */
    public boolean immortal() {
        if (this.owner == null || !(this.m_9236_() instanceof net.minecraft.server.level.ServerLevel level)) {
            return false;
        }
        return level.m_7654_().m_6846_().m_11259_(this.owner) == null;
    }

    /**
     * 6.0.9: whether she is held where she lies: a player's ship whose owner is not on the server ({@link #immortal}) with no player
     * aboard her (on her deck by their word, or at one of her stations). Nothing moves her then, no whirlpool, no wind in her sails.
     */
    boolean held(ServerLevel level) {
        if (this.owner == null || this.natural || !this.immortal()) {
            return false;
        }
        for (Entity e : this.aboard) {
            if (e instanceof ServerPlayer) {
                return false;
            }
        }
        for (int id : this.stationRider) {
            if (id >= 0 && level.m_6815_(id) instanceof ServerPlayer) {
                return false;
            }
        }
        return true;
    }

    public DeckMover.Hull hull() {
        return this.hull;
    }

    private DeckMover.Hull planked;
    private ShipType plankedOf;
    private com.hexhaki.piece.landing.Gangway plankedBy;

    /** Her hull as whoever walks meets it: her doors as they stand, and her gangway with it while it is down (ShipType.planked). */
    public DeckMover.Hull walked() {
        com.hexhaki.piece.landing.Gangway g = this.gangwayDown(0.0) < 1.0 ? null : this.gangway();
        ShipType met = this.met();
        if (g == null && met == this.type) {
            return this.hull;
        }
        if (this.planked == null || this.plankedOf != met || this.plankedBy != g) {
            this.plankedOf = met;
            this.plankedBy = g;
            this.planked = new DeckMover.Hull(g == null ? met : ShipType.planked(met, g), this.frame, this.m_19879_());
        }
        return this.planked;
    }

    /** Her type with her doors as they stand (fleet/DoorKeeper): a shut one is a wall to feet, hands, eyes and shots. */
    public ShipType met() {
        if (this.m_9236_().f_46443_) {
            this.doors.hear(this.f_19804_.m_135370_(DOORS), this.m_9236_().m_46467_());
        }
        return this.doors.type();
    }

    /** How her door at {@code socket} stands: {@link Doors#SHUT}, {@link Doors#AFT} or {@link Doors#FORE}. */
    public int doorSide(String socket) {
        return this.doors.side(socket);
    }

    /** How far it is open as it is drawn at game time {@code now} (degrees; below 0 toward her bow). */
    public double doorAngle(String socket, double now) {
        this.met(); // (heard of first)
        return this.doors.angle(socket, now);
    }

    /** Her door at {@code socket} opened or shut for {@code who} (the server): null, or why not. */
    public String useDoor(ServerLevel level, String socket, LivingEntity who) {
        return this.doors.use(level, socket, who);
    }

    /** Whether anybody stands in her door frame at {@code socket} (no frame of hers: nobody does). */
    public boolean inDoorway(String socket) {
        Doors.Frame f = Doors.frame(this.rooms(), socket);
        return f != null && this.doors.blocked(f);
    }

    /** What stood in her door frame at {@code socket} forgotten. */
    public void unhung(String socket) {
        if (Dockyard.kind(socket) == Dockyard.DOOR) {
            this.doors.gone(socket);
        }
    }

    void tellDoors(String word) {
        this.f_19804_.m_135381_(DOORS, word);
    }

    /** How much further than her own reach something of hers may be met: her gangway's foot. */
    double gangwayReach() {
        com.hexhaki.piece.landing.Gangway g = this.gangwayDown(0.0) < 1.0 ? null : this.gangway();
        return g == null ? 0.0 : Math.max(0.0, Math.hypot(g.footX, Math.abs(g.footZ) + 1.0) - this.radius());
    }

    /** Her reach from her origin across (blocks): her widest corner. */
    public double radius() {
        double x = Math.max(Math.abs(this.type.minX), Math.abs(this.type.maxX));
        double z = Math.max(Math.abs(this.type.minZ), Math.abs(this.type.maxZ));
        return Math.sqrt(x * x + z * z);
    }

    /** Whether a box comes within {@code reach} of her (by her bounding circle and height). */
    public boolean near(AABB box, double reach) {
        double r = radius() + reach;
        double cx = Math.max(box.f_82288_, Math.min(this.frame.x, box.f_82291_)) - this.frame.x;
        double cz = Math.max(box.f_82290_, Math.min(this.frame.z, box.f_82293_)) - this.frame.z;
        return cx * cx + cz * cz <= r * r && box.f_82292_ >= this.frame.y + this.type.minY - reach
            && box.f_82289_ <= this.frame.y + this.type.maxY + 3.0 + reach;
    }

    /** The world box about her at a frame (her circle's square, keel to mast tops), widened by {@code more}. */
    public AABB box(Frame f, double more) {
        double r = radius() + more;
        return new AABB(f.x - r, f.y + this.type.minY - more, f.z - r, f.x + r, f.y + this.type.maxY + 3.0 + more, f.z + r);
    }

    /** Her heading in Minecraft's degrees. */
    public float yawDegrees() {
        return (float) Math.toDegrees(this.frame.yaw);
    }

    /** Puts her at a frame (spawned, loaded): her entity there too, a tick ago the same. */
    public void place(double x, double y, double z, double yaw) {
        this.frame.set(x, y, z, yaw);
        this.before.set(this.frame);
        this.m_6034_(x, y, z);
        this.m_146922_((float) Math.toDegrees(yaw));
        this.f_19854_ = x;
        this.f_19855_ = y;
        this.f_19856_ = z;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (this.hull == null) {
            if (this.frame.x == 0.0 && this.frame.y == 0.0 && this.frame.z == 0.0) {
                place(this.m_20185_(), this.m_20186_(), this.m_20189_(), Math.toRadians(this.m_146908_()));
            }
            this.hull = new DeckMover.Hull(this.type, this.frame, this.m_19879_());
        }
        this.successorTo = null; // in the world: the old hull goes this very tick
        Decks.add(this);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        Decks.remove(this);
    }

    // ------------------------------------------------------------------------------------------------------------ stations

    /** How many stations she has (the helm, her guns, 5.1.9: her seats). */
    public int stations() {
        return this.stationRider.length;
    }

    /** 5.1.9: whether station {@code station} is one of her guns (1 to her guns' count). */
    public boolean isGun(int station) {
        return station >= 1 && station <= this.type.guns.size() && station < this.stationRider.length;
    }

    /** 5.1.9: whether station {@code station} is one of her seats (after her guns). */
    public boolean isSeat(int station) {
        return this.seat(station) != null;
    }

    /** 5.1.9: the seat at station {@code station}, or null (the helm, a gun, none). */
    public Seats.Seat seat(int station) {
        int i = station - 1 - this.type.guns.size();
        java.util.List<Seats.Seat> seats = this.type.seats();
        return i >= 0 && i < seats.size() && station < this.stationRider.length ? seats.get(i) : null;
    }

    /** 5.1.9: the station of seat number {@code i} of hers (fleet/Seats: her type's seats() order). */
    public int seatStation(int i) {
        return 1 + this.type.guns.size() + i;
    }

    /** The index of the seat named {@code name} in {@code seats}, -1 none. */
    static int seatIndex(java.util.List<Seats.Seat> seats, String name) {
        for (int i = 0; i < seats.size(); i++) {
            if (seats.get(i).name().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /** The index among {@code type}'s guns of {@code gun}, wherever it stands on her now (its id), or -1. */
    static int gunOf(ShipType type, ShipType.Gun gun) {
        for (int g = 0; g < type.guns.size(); g++) {
            if (type.guns.get(g).id().equals(gun.id())) {
                return g;
            }
        }
        return -1;
    }

    /** Whether station {@code i} of type {@code was} is still a station of type {@code now} (its gun still hers, its seat still free). */
    static boolean kept(ShipType was, ShipType now, int i) {
        int guns = was.guns.size();
        if (i <= guns) {
            return gunOf(now, was.guns.get(i - 1)) >= 0;
        }
        java.util.List<Seats.Seat> had = was.seats();
        return i - 1 - guns < had.size() && seatIndex(now.seats(), had.get(i - 1 - guns).name()) >= 0;
    }

    /**
     * A station's point in her frame (where its rider's feet are): the helm's, a gun's operator's, or (5.1.9) a sitter's on her seat (a
     * point of kind "seat" facing the seat's way).
     */
    public ShipType.Point stationPoint(int station) {
        if (station == 0) {
            return this.type.points.get("helm_control");
        }
        if (this.isGun(station)) {
            return this.type.points.get(this.type.guns.get(station - 1).operator());
        }
        Seats.Seat seat = this.seat(station);
        if (seat == null) {
            return null;
        }
        double[] at = new double[3];
        Seats.sit(seat, at);
        return new ShipType.Point(seat.name(), "seat", seat.socket(), at[0], at[1], at[2], seat.facing());
    }

    /** 5.1.9: where one lets go of station {@code station} (her frame, into out): a seat's floor in front of it, else its point. */
    public boolean leavePoint(int station, double[] out) {
        Seats.Seat seat = this.seat(station);
        if (seat != null) {
            Seats.stand(this.type, seat, out);
            return true;
        }
        ShipType.Point p = this.stationPoint(station);
        if (p == null) {
            return false;
        }
        out[0] = p.x();
        out[1] = p.y() + 0.01;
        out[2] = p.z();
        return true;
    }

    /** The place of the piece {@code rider} sits on, or null if on none. */
    public String seatSocket(Entity rider) {
        Seats.Seat seat = this.seat(this.stationOf(rider));
        return seat == null ? null : seat.socket();
    }

    /** 5.1.9: the way a sitter at seat station {@code station} faces (Minecraft's degrees), her heading carried. */
    public float seatYaw(int station) {
        Seats.Seat seat = this.seat(station);
        return seat == null ? this.yawDegrees() : Seats.wrap((float) (this.yawDegrees() + seat.facing()));
    }

    /**
     * 5.1.9: the server: {@code player} sits at the free seat of her piece at {@code socket} nearest them (a bench seats two); false if
     * none is free.
     */
    public boolean sit(ServerPlayer player, String socket) {
        java.util.List<Seats.Seat> seats = this.type.seats();
        double[] me = new double[3];
        this.frame.toLocal(player.m_20185_(), player.m_20186_(), player.m_20189_(), me);
        int best = -1;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < seats.size(); i++) {
            Seats.Seat s = seats.get(i);
            int station = this.seatStation(i);
            if (!socket.equals(s.socket()) || station >= this.stationRider.length || this.stationRider[station] >= 0) {
                continue;
            }
            double d = (s.x() - me[0]) * (s.x() - me[0]) + (s.z() - me[2]) * (s.z() - me[2]);
            if (d < bestD) {
                bestD = d;
                best = station;
            }
        }
        return best >= 0 && this.takeStation(player, best);
    }

    /** 5.1.9: whether anyone sits on her piece at {@code socket}. */
    public boolean seated(String socket) {
        java.util.List<Seats.Seat> seats = this.type.seats();
        for (int i = 0; i < seats.size(); i++) {
            int station = this.seatStation(i);
            if (socket.equals(seats.get(i).socket()) && station < this.stationRider.length && this.stationRider[station] >= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * 5.1.9: the entity being drawn now (client/fleet/FleetClient's RenderLivingEvent.Pre, -1 after), so {@link #shouldRiderSit} answers
     * for that rider alone: a sitter sits, the helmsman and the gunners stand.
     */
    public static int drawn = -1;

    /** The station an entity stands at, -1 none. */
    public int stationOf(Entity e) {
        int id = e.m_19879_();
        for (int i = 0; i < this.stationRider.length; i++) {
            if (this.stationRider[i] == id) {
                return i;
            }
        }
        return -1;
    }

    /** The server: a player takes a station (she rides her there); false if it is taken or she cannot. */
    public boolean takeStation(ServerPlayer player, int station) {
        if (station < 0 || station >= this.stationRider.length || player.m_20159_() || this.sinkTicks > 0) {
            return false;
        }
        if (!this.natural && this.isGun(station) && this.stationRider[station] >= 0
            && player.m_9236_().m_6815_(this.stationRider[station]) instanceof Mob hand) {
            this.leavePost(hand); // one of her own people at it (fleet/HomeGuns) makes room for a player
            this.stationRider[station] = -1;
        }
        if (this.stationRider[station] >= 0) {
            return false;
        }
        if (this.natural && !this.isSeat(station)) {
            return false; // 5.3.8: never a player's helm or gun on the sea's own ship (a seat is only a seat)
        }
        if (!this.isSeat(station) && !com.hexhaki.piece.server.CrewServer.mayAboard(player, this,
            station == 0 ? com.hexhaki.piece.crew.CrewRules.Right.HELM : com.hexhaki.piece.crew.CrewRules.Right.GUNS)) {
            return false; // 6.0.9: a player's helm and guns are her owner's and her crew's (crew/CrewRules.aboard); a seat is anyone's
        }
        this.stationRider[station] = player.m_19879_();
        DeckState st = Decks.state(player);
        st.saidShip = -1;
        if (!player.m_7998_(this, true)) {
            this.stationRider[station] = -1;
            return false;
        }
        return true;
    }

    @Override
    protected boolean m_7310_(Entity passenger) {
        return this.stationOf(passenger) >= 0;
    }

    @Override
    public boolean shouldRiderSit() {
        int id = drawn;
        if (id < 0) {
            return false;
        }
        for (int i = 0; i < this.stationRider.length; i++) {
            if (this.stationRider[i] == id) {
                return this.isSeat(i);
            }
        }
        return false;
    }

    @Override
    protected void m_19956_(Entity passenger, Entity.MoveFunction move) {
        int station = this.stationOf(passenger);
        if (station < 0) {
            return;
        }
        ShipType.Point p = this.stationPoint(station);
        if (p == null) {
            return;
        }
        double[] w = new double[3];
        this.frame.toWorld(p.x(), p.y(), p.z(), w);
        move.m_20372_(passenger, w[0], w[1], w[2]);
        this.faceSeat(passenger, station);
        if (station == 0 && this.natural && !this.m_9236_().f_46443_ && passenger instanceof Mob helmsman
            && !(helmsman instanceof com.hexhaki.piece.npc.SeaFighter f && f.foeNow() != null
                && f.foeNow().m_20280_(f) < CrewPosts.BOARDER * CrewPosts.BOARDER)) {
            // 5.4.2: the sea's own helmsman looks over her bow as he steers her (her heading, Minecraft's yaw); one at his elbow, he
            // turns on him (his own brain's) and strikes from the wheel. The server's: his turn reaches every client with his rotation
            float yaw = this.yawDegrees();
            helmsman.m_146922_(yaw);
            helmsman.m_5616_(yaw);
            helmsman.f_20883_ = yaw;
        }
    }

    /** 5.1.9: a sitter turned by the mouse: kept looking within Seats.LOOK of the seat's way, as in a boat. */
    @Override
    public void m_7340_(Entity passenger) {
        this.faceSeat(passenger, this.stationOf(passenger));
    }

    /** A sitter's body faces the seat's way; the look is kept within Seats.LOOK of it (a boat's clampRotation). */
    private void faceSeat(Entity passenger, int station) {
        if (!this.isSeat(station)) {
            return;
        }
        float seatYaw = this.seatYaw(station);
        if (passenger instanceof LivingEntity living) {
            living.f_20883_ = seatYaw;
        }
        float yaw = passenger.m_146908_();
        float kept = Seats.clamp(yaw, seatYaw);
        if (kept != yaw) {
            passenger.f_19859_ += kept - yaw;
            passenger.m_146922_(kept);
            passenger.m_5616_(kept);
        }
    }

    /**
     * 5.1.8 (one who leaves a gun is set down behind that gun, not at her helm): the station each rider last let go of. Minecraft takes a rider off (removePassenger, which
     * frees the station) before it asks where to set them down (LivingEntity.stopRiding, then getDismountLocationForPassenger): asked
     * then, the rider had no station any more and was set at the helm.
     */
    private final java.util.Map<Integer, Integer> leftStations = new java.util.HashMap<>();

    @Override
    protected void m_20351_(Entity passenger) {
        super.m_20351_(passenger);
        int station = this.stationOf(passenger);
        if (station >= 0) {
            if (this.leftStations.size() > 64) {
                this.leftStations.clear(); // (the client never asks: nothing to keep there)
            }
            this.leftStations.put(passenger.m_19879_(), station);
            this.stationRider[station] = -1;
            if (passenger instanceof ServerPlayer p) {
                FleetServer.leftStation(this, p, station);
            }
        }
    }

    /**
     * Never "one player's vehicle": Minecraft would take her out of the world with a lone helmsman who logs out, and save her into his
     * own data (a boat's way), with everyone else aboard left in the sea.
     */
    @Override
    public boolean m_146898_() {
        return false;
    }

    /** Let go of a station, one stays on her deck where it was (the station's point), facing as before. */
    @Override
    public Vec3 m_7688_(LivingEntity passenger) {
        int station = this.stationOf(passenger);
        if (station < 0) {
            Integer left = this.leftStations.remove(passenger.m_19879_());
            station = left != null && left < this.stations() ? left : -1;
        }
        double[] l = new double[3];
        if (station < 0 || !this.leavePoint(station, l)) {
            ShipType.Point p = this.type.points.get("helm_control");
            l[0] = p.x();
            l[1] = p.y() + 0.01;
            l[2] = p.z();
        }
        double[] w = new double[3];
        this.frame.toWorld(l[0], l[1], l[2], w);
        return new Vec3(w[0], w[1], w[2]);
    }

    // ------------------------------------------------------------------------------------------------------------ ticking

    @Override
    public void m_8119_() {
        this.age++;
        if (!this.ready()) {
            return;
        }
        if (this.m_9236_().f_46443_) {
            // played by client/fleet/FleetClient at the tick's start; her entity stands at her frame, drawn from her last one
            this.f_19854_ = this.before.x;
            this.f_19855_ = this.before.y;
            this.f_19856_ = this.before.z;
            this.f_19790_ = this.before.x;
            this.f_19791_ = this.before.y;
            this.f_19792_ = this.before.z;
            this.f_19859_ = (float) Math.toDegrees(this.before.yaw);
            return;
        }
        ServerLevel level = (ServerLevel) this.m_9236_();
        if (this.natural && this.naturalTick(level)) {
            return; // 5.3.8: gone (afloat, sinking or a wreck)
        }
        if (this.sinkTicks > 0) {
            if (this.sinkTicks == 1 && this.owner != null) {
                com.hexhaki.piece.server.ShipBerths.forget(this, level); // 5.4.8: gone down: no one is brought back to her
            }
            this.sink(level);
            return;
        }
        if (this.owner != null && this.age % com.hexhaki.piece.server.ShipBerths.NOTE_EVERY == 0) {
            com.hexhaki.piece.server.ShipBerths.note(this, level); // 5.4.8: where she is, for her crew logging back in
        }
        if (this.age % CREW_EVERY == 3) {
            com.hexhaki.piece.server.CrewServer.stamp(this, level); // 5.5.5: her owner's crew, as it is now
        }
        for (int i = 0; i < this.stationRider.length; i++) {
            Entity rider = this.stationRider[i] < 0 ? null : level.m_6815_(this.stationRider[i]);
            if (rider == null || !rider.m_6084_() || rider.m_20202_() != this) {
                this.stationRider[i] = -1;
            }
        }
        if (this.age % 20 == 1 && !this.natural) {
            for (Entity rider : new ArrayList<>(this.m_20197_())) {
                if (rider instanceof Mob && this.stationOf(rider) < 0) {
                    rider.m_8127_(); // saved sitting aboard and loaded with her: her stations are not kept, so on their feet again
                }
            }
        }
        boolean held = this.held(level);
        if (held) {
            // 6.0.9: her owner away and no player aboard her: she lies where she is, at anchor with her sails in (immortal() keeps
            // every harm off her meanwhile); a crewmate who comes aboard may sail her on
            this.motion.sails = 0;
            this.motion.anchored = true;
        }
        this.helm(level);
        this.doors.tick(level);
        this.furnitureTick(level); // 5.1.5: her stoves and brewing tables at work, what is kept for her owner given to them
        this.motion.drag = this.age < this.slowedUntil ? ShipMotion.SLOWED : 1.0;
        this.wind(level);
        this.motion.step(this.steer(level));
        Frame next = new Frame();
        this.motion.advance(this.frame, next);
        if (!held) {
            com.hexhaki.piece.server.Whirlpools.carry(level, this, next); // 6.0.8: a whirlpool she is in carries her round, in and about
            this.thrown(next);
        }
        boolean moving = next.x != this.frame.x || next.z != this.frame.z || next.yaw != this.frame.yaw;
        if (moving && this.type.worn().ice()) {
            this.breakIce(level, next); // 5.5.4: an armoured icebreaker's bow breaks the ice before her
        }
        int ahead = moving ? this.blocked(level, next) : 0;
        if (ahead > 0 && ahead >= this.blocked(level, this.frame)) {
            // aground, or into a dock or another ship: she stops where she is
            this.motion.speed = 0.0;
            this.motion.yawRate = 0.0;
            this.thrownX = 0.0;
            this.thrownZ = 0.0;
            next.set(this.frame);
            moving = false;
        }
        this.before.set(this.frame);
        this.shoved.clear();
        this.carry(level, next, moving);
        this.frame.set(next);
        this.m_6034_(next.x, next.y, next.z);
        this.m_146922_(this.yawDegrees());
        for (Entity e : this.shoved) {
            Decks.shove(e, this); // 5.8.3: whoever her move ran her side into, not aboard her, pushed out of it
        }
        this.shoved.clear();
        // the players aboard by their word, at her new place; the mobs aboard find their way about her decks
        for (Entity e : this.aboard) {
            if (e instanceof ServerPlayer p) {
                this.putSaid(p);
            } else if (e instanceof Mob mob) {
                this.steer(mob, level);
            }
        }
        for (int i = 0; i < this.stationRider.length; i++) {
            // one who lives aboard and sits: whether they get up (fleet/DeckHome); riding her, they are not among those carried
            if (this.stationRider[i] >= 0 && this.isSeat(i) && level.m_6815_(this.stationRider[i]) instanceof Mob sitter) {
                this.steer(sitter, level);
            }
        }
        com.hexhaki.piece.server.ShipFamily.tick(this, level);
        if ((this.age + this.m_19879_()) % DeckLead.FETCH_EVERY == 0) {
            this.fetchPets(level); // 5.9.2
        }
        HomeGuns.tick(this, level);
        this.guns(level);
        com.hexhaki.piece.server.AncientServer.tick(this, level);
        this.chartTick(level);
    }

    /** Whether the trade wind blows where she is, as she last looked (fleet/TradeWind; once a second). Never saved. */
    private boolean windBlows;
    /** How many times as fast it rises, as she last looked: an Eternal Pose at her helm, and she steers for its island. */
    private double windRises = 1.0;

    /** The trade wind in a player's ship's sails this tick: she looks about her once a second under full sail, and it rises or dies. */
    private void wind(ServerLevel level) {
        boolean full = !this.natural && !this.motion.anchored && this.motion.sails == ShipMotion.SAILS_MAX && this.motion.drag >= 1.0;
        if (!full) {
            this.windBlows = false;
        } else if ((this.age + this.m_19879_()) % TradeWind.EVERY == 0) {
            this.windBlows = this.blows(level);
            this.windRises = this.windBlows ? com.hexhaki.piece.server.FindsServer.wind(this, this.frame.x, this.frame.z, Math.toDegrees(this.frame.yaw)) : 1.0;
        }
        this.motion.wind = TradeWind.step(this.motion.wind, this.windBlows, this.motion.sails, this.motion.rudder, this.windRises);
    }

    /** Whether it blows here: the overworld's open sea, no fight and no danger near, and nothing in her way. */
    private boolean blows(ServerLevel level) {
        double x = this.frame.x;
        double z = this.frame.z;
        if (level.m_46472_() != Level.f_46428_ || !TradeWind.open(x, z, level.m_7328_()) || this.threatened()
            || level.m_46467_() < Math.max(this.hitAt, this.firedAt) + TradeWind.FOUGHT) {
            return false;
        }
        for (FleetShip s : Decks.ships(level)) {
            if (s == this || !s.solid() || !s.m_6084_()) {
                continue;
            }
            double d = Math.hypot(s.frame.x - x, s.frame.z - z);
            boolean foe = s.natural ? s.foe == this.m_19879_() || com.hexhaki.piece.server.SeaShipsServer.hostile(s, this)
                : !com.hexhaki.piece.server.CrewServer.passes(s, this.owner);
            if (d < (foe ? TradeWind.FOE : TradeWind.OTHER + this.radius() + s.radius())) {
                return false;
            }
        }
        for (com.hexhaki.piece.npc.SeaBeast b : com.hexhaki.piece.server.SeaBeastServer.about()) {
            if (b.m_9236_() == level && Math.hypot(b.m_20185_() - x, b.m_20189_() - z) < TradeWind.BEAST) {
                return false;
            }
        }
        if (com.hexhaki.piece.server.BossServer.about(level, x, z, TradeWind.FOE)
            || !com.hexhaki.piece.server.Whirlpools.near(level, x, this.frame.y, z, TradeWind.WHIRL).isEmpty()) {
            return false;
        }
        Frame ahead = new Frame();
        for (double d : TradeWind.CLEAR) {
            ahead.set(x - Math.sin(this.frame.yaw) * d, this.frame.y, z + Math.cos(this.frame.yaw) * d, this.frame.yaw);
            if (this.blocked(level, ahead, this.type, LOOKS) > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * 5.2.1: her journey charted (the server, once a second): a point of her track every Chart.STEP blocks; the land within Chart.SEE
     * of her looked at again whenever she has come 4 blocks (or every 20 seconds), only where the world is loaded (one look a cell: the
     * top block's map colour, Chart.kind); her chart drawn again and sent when it changed (at most every 3 seconds) or she has come a
     * pixel of it (at most every 2 seconds).
     */
    void chartTick(ServerLevel level) {
        if (++this.chartAge % 20 != 0 || this.natural && !this.watched()) {
            return; // (a chart is drawn for whoever is aboard to read: the sea's own ships keep none for nobody)
        }
        double x = this.frame.x;
        double z = this.frame.z;
        this.chartChanged |= this.chart.log(x, z);
        if (Double.isNaN(this.surveyedX) || Math.hypot(x - this.surveyedX, z - this.surveyedZ) >= 4.0 || this.chartAge % 400 == 0) {
            this.chartChanged |= this.survey(level, x, z);
            this.surveyedX = x;
            this.surveyedZ = z;
        }
        double pixel = this.chart.frame(x, z)[2];
        boolean drift = Double.isNaN(this.chartDrawnX) || Math.hypot(x - this.chartDrawnX, z - this.chartDrawnZ) >= pixel;
        int since = this.chartAge - this.chartDrawnAt;
        if (this.chartChanged && since >= 60 || drift && since >= 40) {
            CompoundTag drawn = new CompoundTag();
            drawn.m_128385_("inks", Chart.pack(this.chart.draw(x, z)));
            this.f_19804_.m_135381_(CHART, drawn);
            this.chartChanged = false;
            this.chartDrawnAt = this.chartAge;
            this.chartDrawnX = x;
            this.chartDrawnZ = z;
        }
    }

    /** Whether a player is aboard her. */
    private boolean watched() {
        for (Entity e : this.aboard) {
            if (e instanceof ServerPlayer) {
                return true;
            }
        }
        return false;
    }

    /** The land within Chart.SEE of (x, z) looked at, where the world is loaded: true when her chart changed. */
    boolean survey(ServerLevel level, double x, double z) {
        boolean changed = false;
        int r = Chart.SEE / Chart.CELL;
        int cx0 = Math.floorDiv((int) Math.floor(x), Chart.CELL);
        int cz0 = Math.floorDiv((int) Math.floor(z), Chart.CELL);
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dz * dz > r * r) {
                    continue;
                }
                int bx = (cx0 + dx) * Chart.CELL + Chart.CELL / 2;
                int bz = (cz0 + dz) * Chart.CELL + Chart.CELL / 2;
                BlockPos column = new BlockPos(bx, 64, bz); // (Level.isLoaded asks for the chunk: any height within the world)
                if (!Loaded.at(level, column)) {
                    continue; // never loads the world to chart it
                }
                int top = Loaded.height(level, net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, bx, bz) - 1;
                BlockPos at = new BlockPos(bx, top, bz);
                byte kind = Chart.kind(level.m_8055_(at).m_284242_(level, at).f_283805_);
                if (kind >= 0) {
                    changed |= this.chart.see(cx0 + dx, cz0 + dz, kind);
                }
            }
        }
        return changed;
    }

    /** On the client: her chart as the server last sent it (its inks under "inks"), or null. */
    public CompoundTag chartShown() {
        CompoundTag tag = this.f_19804_.m_135370_(CHART);
        return tag == null || !tag.m_128441_("inks") ? null : tag;
    }

    /** Sinking (the server): her way lost, her frame where she went down (the clip sinks her drawing), gone after it. */
    private void sink(ServerLevel level) {
        this.sinkTicks = Math.min(this.sinkTicks + 1, Short.MAX_VALUE);
        this.aboard.clear();
        if (this.natural && this.sinkTicks == CRATES_AT) {
            this.provisions(level); // 5.4.3
        }
        if (this.blownUp) {
            this.chain(level);
        }
        if (this.wreck) {
            if (this.natural && ++this.lain > SeaShips.WRECK_LIES) {
                this.settle();
            }
            return; // she lies on the sea floor
        }
        this.motion.speed *= 0.85;
        this.motion.yawRate *= 0.85;
        if (Math.abs(this.motion.speed) < 1e-3) {
            this.motion.speed = 0.0;
            this.motion.yawRate = 0.0;
        }
        Frame next = new Frame();
        this.motion.advance(this.frame, next);
        if (this.sinkTicks > SINK_TICKS) {
            // the clip is done: down she goes till her keel is on the sea floor, and there she lies, a wreck
            next.y -= SINK_DIVE;
            if (this.blocked(level, next) > 0) {
                next.y += SINK_DIVE;
                this.wreck = true;
                if (!this.natural) {
                    this.salvage(level); // 5.4.3: the sea's own ships leave floating chests instead (provisions)
                }
            }
        }
        this.before.set(this.frame);
        this.frame.set(next);
        this.m_6034_(next.x, next.y, next.z);
        this.m_146922_(this.yawDegrees());
        if (this.sinkTicks % 20 == 0 && this.sinkTicks < SINK_TICKS) {
            FleetSounds.sinking(this);
        }
        if (this.frame.y < WORLD_FLOOR) {
            this.m_146870_(); // no floor under her: gone
        }
    }

    /** How long the wreck of one of the sea's own has lain on the sea floor (ticks; never saved, as she is not). */
    private int lain;

    /** Whether she is a wreck going down into the sea floor. */
    public boolean settling() {
        return this.wreck && this.natural && this.lain > SeaShips.WRECK_LIES;
    }

    /** The wreck of one of the sea's own goes down into the sea floor, and is gone: the sea never fills up with them. */
    private void settle() {
        Frame next = new Frame();
        next.set(this.frame.x, this.frame.y - SeaShips.WRECK_DIVES, this.frame.z, this.frame.yaw);
        this.before.set(this.frame);
        this.frame.set(next);
        this.m_6034_(next.x, next.y, next.z);
        if (this.lain >= SeaShips.WRECK_LIES + SeaShips.WRECK_GOES) {
            this.m_146870_(); // (whoever swam clear of her is their own by now: server/SeaShipsServer.crewCheck)
        }
    }

    /**
     * Blown up (in different spots along her, over about ten seconds, as the old ships did): bursts along her hull as she goes, quicker and quicker, over her first {@link #BURST_SPAN} ticks of sinking.
     */
    private void chain(ServerLevel level) {
        if (this.sinkTicks > BURST_SPAN || this.wreck) {
            return;
        }
        double u = this.sinkTicks / (double) BURST_SPAN;
        int gap = (int) Math.max(3, Math.round(BURST_GAP * (1.0 - u)));
        if (this.sinkTicks % gap != 0) {
            return;
        }
        double[] probes = this.type.probes();
        int k = level.m_213780_().m_188503_(probes.length / 3) * 3;
        double[] w = new double[3];
        this.frame.toWorld(probes[k], Math.max(probes[k + 1], 0.0) + 1.0, probes[k + 2], w);
        level.m_254849_(this, w[0], w[1], w[2], BURST_POWER, Level.ExplosionInteraction.NONE);
    }

    /**
     * A ship of the sea's own going down may throw some of her cargo clear ({@link CrateLoot#crates}): her chests over her sides,
     * alternately to port and starboard along her length (CrateLoot.overSide: from just outside her bulwarks, clear of her), a little up
     * and out, so they splash down beside her and float. Each chest's rank is drawn by her tier and the sea she sank in (world/Seas), and
     * what it holds by its rank and her side (fleet/CrateLoot); a treasure map makes its chest at least of the map's rank.
     */
    private void provisions(ServerLevel level) {
        net.minecraft.util.RandomSource r = level.m_213780_();
        int n = CrateLoot.crates(this.type.tier, r::m_188503_);
        if (n == 0) {
            return; // everything she carried went down with her
        }
        com.hexhaki.piece.world.Seas.Sea sea = com.hexhaki.piece.server.SeasServer.sea(level, this.m_20185_(), this.m_20189_());
        DeckSolver solver = new DeckSolver();
        double[] from = new double[3];
        double[] out = new double[3];
        // now and then one of her chests holds a treasure map (treasure/TreasureRules: the bigger she is, the likelier, the rarer)
        net.minecraft.world.item.ItemStack map = null;
        if (com.hexhaki.piece.treasure.TreasureRules.found(this.type.tier, r::m_188503_)) {
            map = com.hexhaki.piece.server.TreasureServer.draw(level, this.m_20185_(), this.m_20189_(),
                com.hexhaki.piece.treasure.TreasureRules.rank(this.type.tier, sea, r::m_188503_), r);
        }
        int mapIn = map == null ? -1 : r.m_188503_(n);
        int[] ranks = new int[n];
        for (int k = 0; k < n; k++) {
            ranks[k] = CrateLoot.rank(this.type.tier, sea, r::m_188503_);
        }
        if (mapIn >= 0) {
            ranks[mapIn] = Math.max(ranks[mapIn], ((com.hexhaki.piece.treasure.TreasureMapItem) map.m_41720_()).rank);
        }
        int[] hexes = com.hexhaki.piece.hexes.HexRules.cargo(this.type.tier, ranks, r::m_188503_); // her strongbox, shared among them
        for (int k = 0; k < n; k++) {
            double[] at = CrateLoot.overSide(this.type, k, n, solver);
            this.frame.toWorld(at[0], at[1], at[2], from);
            this.frame.toWorld(at[0] + at[3], at[1], at[2], out);
            double push = CrateLoot.OUT + r.m_188500_() * CrateLoot.OUT_MORE;
            java.util.List<net.minecraft.world.item.ItemStack> stacks =
                FloatingCrate.stacks(CrateLoot.roll(ranks[k], this.type.side, r::m_188503_));
            stacks.add(0, com.hexhaki.piece.hexes.HexItem.of(hexes[k]));
            if (k == mapIn) {
                stacks.add(1, map);
            }
            FloatingCrate.throwUp(level, from[0], from[1], from[2], (out[0] - from[0]) * push, CrateLoot.UP + r.m_188500_() * CrateLoot.UP_MORE,
                (out[2] - from[2]) * push, stacks, ranks[k]);
        }
    }

    /**
     * She has come to rest on the sea floor: what is left of her stores (planks, iron, powder, rope, gold) rises from beside her keel in
     * a floating chest (fleet/FloatingCrate), on the same five-minute countdown as every dropped chest ({@link FloatingCrate#LIFE}):
     * claimed by then, or gone with what it holds. It starts at the first open block above the sea floor at her side and floats up.
     */
    private void salvage(ServerLevel level) {
        double[] w = new double[3];
        this.frame.toWorld(this.type.maxX + 1.5, this.type.minY + 0.5, 0.0, w);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        pos.m_122169_(w[0], w[1], w[2]);
        for (int i = 0; i < 48 && Loaded.at(level, pos); i++) {
            BlockState here = level.m_8055_(pos);
            if (here.m_60795_() || here.m_60812_(level, pos).m_83281_()) {
                break;
            }
            pos.m_122178_(pos.m_123341_(), pos.m_123342_() + 1, pos.m_123343_());
        }
        net.minecraft.util.RandomSource r = level.m_213780_();
        boolean marine = "marine".equals(this.type.side);
        String[][] stores = {{"oak_planks", "12", "28"}, {"iron_ingot", marine ? "6" : "3", marine ? "14" : "9"}, {"gunpowder", "4", "12"},
            {"string", "3", "9"}, {"gold_nugget", marine ? "2" : "6", marine ? "8" : "18"}};
        List<String[]> drawn = new ArrayList<>();
        for (String[] store : stores) {
            int least = Integer.parseInt(store[1]);
            int count = least + r.m_188503_(Integer.parseInt(store[2]) - least + 1);
            drawn.add(new String[] {"minecraft:" + store[0], Integer.toString(count)});
        }
        FloatingCrate.throwUp(level, pos.m_123341_() + 0.5, pos.m_123342_() + 0.1, pos.m_123343_() + 0.5, 0.0, 0.05, 0.0,
            FloatingCrate.stacks(drawn), ChestArt.COMMON);
    }

    /** The helm: sails a step a press of ahead or astern (W, S), the anchor is the client's (network/C2SFleet), the rudder below. */
    private void helm(ServerLevel level) {
        Entity e = this.stationRider[0] < 0 ? null : level.m_6815_(this.stationRider[0]);
        boolean ahead = false;
        boolean astern = false;
        if (e instanceof ServerPlayer p) {
            ahead = p.f_20902_ > 0.3F;
            astern = p.f_20902_ < -0.3F;
            if (ahead && !this.wasAhead && this.motion.setSails(1) || astern && !this.wasAstern && this.motion.setSails(-1)) {
                this.motion.anchored &= this.motion.sails == 0;
                FleetSounds.sails(this);
            }
        }
        this.wasAhead = ahead;
        this.wasAstern = astern;
    }

    /** Her helm's word to its helmsman: sails, anchor, speed. */
    public Component status() {
        String sail = this.motion.sails < 0 ? "backed" : this.motion.sails == 0 ? "furled" : "▮".repeat(this.motion.sails)
            + "▯".repeat(ShipMotion.SAILS_MAX - this.motion.sails);
        double knots = Math.abs(this.motion.speed) * 20.0 * 1.944;
        return Component.m_237113_((this.name.isEmpty() ? "" : this.name + "   ") + "Sails " + sail + "   " + (this.motion.anchored ? "Anchored" : "Anchor up") + "   "
            + String.format(java.util.Locale.ROOT, "%.1f knots", knots) + (this.motion.speed < -1e-4 ? " astern" : "")
            + String.format(java.util.Locale.ROOT, "   Hull %d%%", Math.round(100.0F * this.health / this.maxHealth))
            + "   [W/S sails, A/D steer, Space anchor, Shift leave]");
    }

    /** The rudder from the helmsman's side keys (A to port, D to starboard); 5.3.8: the sea's own ship's to her course. */
    private int steer(ServerLevel level) {
        Entity e = this.stationRider[0] < 0 ? null : level.m_6815_(this.stationRider[0]);
        if (e instanceof ServerPlayer p) {
            return p.f_20900_ > 0.3F ? -1 : p.f_20900_ < -0.3F ? 1 : 0;
        }
        return this.natural && this.headed && this.helmManned(level) ? SeaShips.rudder(this.frame.yaw, this.course) : 0; // 5.4.2
    }

    /**
     * 5.3.8: the sea's own ship, each tick on the server: her crew aboard once her walking graph is ready; every second, whether a
     * player is near her (none for SeaShips.GONE_AFTER ticks: she goes, and her crew with her) and her course ({@link #autopilot}).
     * True when she is gone.
     */
    private boolean naturalTick(ServerLevel level) {
        if (this.crewWanted > 0 && this.age % (this.crew.isEmpty() ? 20 : SeaShips.BOARD_EVERY) == (this.crew.isEmpty() ? 7 : 1) && this.solid()) {
            com.hexhaki.piece.server.SeaShipsServer.crew(level, this);
        }
        if (this.age % 20 != 0) {
            return false;
        }
        this.alone = !this.piloted && (!this.called || this.leaves) && com.hexhaki.piece.server.SeaShipsServer.unwatched(level, this.frame.x, this.frame.z) ? this.alone + 20 : 0;
        if (SeaShips.gone(this.alone)) {
            this.vanish(level);
            return true;
        }
        if (this.solid()) {
            if (this.age % SeaBattle.LOOK_EVERY == 0) {
                this.lookForFoe(level);
            }
            if (this.foe >= 0 || this.quarry != null || this.shelling != null) {
                this.foeSeenAt = this.age;
                this.idleFrom = this.age;
            }
            if (this.errand()) {
                this.idleFrom = this.age;
            } else if (!this.leaves && this.age - this.idleFrom >= SeaShips.STAYS) {
                this.leave();
            }
            if (this.crewTick(level)) {
                return false; // 5.4.2: her whole crew dead, she goes down
            }
            if (this.sailsAt >= 0 && this.age >= this.sailsAt) {
                this.sailsAt = -1;
                this.piloted = false;
                this.adrift = false;
                this.leave();
            }
            if (this.adrift) {
                this.motion.sails = 0; // an event's ship held where she lies (server/WorldEvents)
                this.motion.anchored = true;
                return false;
            }
            if (this.piloted) {
                return false;
            }
            this.autopilot(level);
        }
        return false;
    }

    /** She holds {@code yaw} (Minecraft's, radians) from now on, her sails set by whoever sends her (server/LandingServer). */
    public void pilot(double yaw) {
        this.piloted = true;
        this.headed = true;
        this.course = yaw;
    }

    /** Since when (her age) she has had nothing to do here, and whether she is on her way out (SeaShips.STAYS). Never saved. */
    private int idleFrom;
    private boolean leaves;
    private int leftAt;
    /** Her age when the sea was last cleared, and for how long by then the world had not moved her (ticks). */
    private int stillAge = -1;
    private int still;

    /** The sea's own ship has no more to do here: she stands out to sea, away from everybody, and is gone (SeaShips.over). */
    public void leave() {
        if (!this.leaves) {
            this.leaves = true;
            this.leftAt = this.age;
            this.courseUntil = this.age;
        }
    }

    /** For how many ticks she has been on her way out to sea, and off it; -1: she is not. */
    public int leaving() {
        return this.leaves ? this.age - this.leftAt : -1;
    }

    /** Whether something has her here: a landing, a blockade, a bombardment, an event. */
    public boolean errand() {
        return this.piloted || this.beat != null || this.adrift || this.event >= 0 || this.called && !this.leaves;
    }

    /** Whether she fights somebody now. */
    public boolean fights() {
        return this.foe >= 0 || this.quarry != null || this.shelling != null;
    }

    /** Asked once a second (server/SeaShipsServer.clear): for how many ticks now the world has not moved her. */
    public int still() {
        this.still = this.age == this.stillAge ? this.still + 20 : 0;
        this.stillAge = this.age;
        return this.still;
    }

    /** Her errand done: in {@code ticks} (her gangway up by then) she weighs anchor and stands out to sea. */
    public void castOff(int ticks) {
        this.courseUntil = this.age + SeaShips.HOLD_MIN + ticks;
        this.sailsAt = this.age + ticks;
    }

    private int sailsAt = -1;

    // of a blockade (server/BlockadeServer); nothing of it is ever saved, as she is not
    /** The two ends of her beat along the shore (x, z, x, z), null: of no blockade; and which of them she makes for. */
    private double[] beat;
    private boolean beatBack;
    /** Somebody at sea on no ship of theirs whom her guns are laid on, and since when (her age) she has had anybody in sight. */
    private LivingEntity quarry;
    private boolean sighted;
    private int sightedAt;
    private int hailedAt = -1;
    /** The shelling her guns fire in, or null. */
    private com.hexhaki.piece.landing.Shelling shelling;

    /** She sails to and fro between (ax, az) and (bx, bz) while she has no foe. */
    public void beat(double ax, double az, double bx, double bz) {
        this.beat = new double[] {ax, az, bx, bz};
    }

    /** The blockade is lifted: she sails on, a warship on her way. */
    public void lift() {
        this.beat = null;
        this.sighted = false;
        this.quarry = null;
        this.shelling = null;
        this.hailedAt = -1;
        this.seaKind = SeaShips.PASSING;
        this.foe = -1;
        this.leave();
        this.courseUntil = this.age;
    }

    /** Who her guns are laid on at sea (null: nobody); true when she has only now sighted them. */
    public boolean quarry(LivingEntity body, boolean sighted) {
        this.quarry = body;
        this.sighted = sighted;
        if (!sighted) {
            if (this.age - this.sightedAt > com.hexhaki.piece.landing.BlockadeRules.FORGETS) {
                this.hailedAt = -1;
            }
            return false;
        }
        this.sightedAt = this.age;
        if (this.hailedAt >= 0) {
            return false; // hailed a while ago: no second warning
        }
        this.hailedAt = this.age;
        return true;
    }

    /** Whether she is sent for somebody (a landing, a blockade): of players' ships she fights only one who carries them off. */
    public boolean sent() {
        return this.beat != null || this.piloted;
    }

    /** Whether she has somebody at sea in sight. */
    public boolean sights() {
        return this.sighted;
    }

    /** Whether her hail is still in the air: her guns are run out, and silent. */
    private boolean hails() {
        return this.hailedAt >= 0 && this.age - this.hailedAt < com.hexhaki.piece.landing.BlockadeRules.HAILS;
    }

    public void shelling(com.hexhaki.piece.landing.Shelling shelling) {
        this.shelling = shelling;
    }

    /** One of her crew who is alive and aboard her, or null. */
    public Mob hand(ServerLevel level) {
        for (java.util.UUID id : this.crew) {
            if (level.m_8791_(id) instanceof Mob m && m.m_6084_()) {
                return m;
            }
        }
        return null;
    }

    /** Whether she can bring a gun to bear on (x, z): one does, or all she has is in her bow and she is free to turn it there. */
    public boolean turns(double x, double z) {
        return this.bearing(x, z) > 0 || !this.adrift && !this.type.guns.isEmpty() && !SeaBattle.broadside(this.type.guns);
    }

    /** How many of her guns can be trained on (x, z). */
    public int bearing(double x, double z) {
        double[] l = new double[3];
        this.frame.toLocal(x, this.frame.y, z, l);
        int n = 0;
        for (int g = 0; g < this.type.guns.size(); g++) {
            ShipType.Point at = this.stationPoint(g + 1);
            n += at != null && SeaBattle.bears(this.type.guns.get(g), l[0] - at.x(), l[2] - at.z()) ? 1 : 0;
        }
        return n;
    }

    /**
     * Gun {@code g} throws its next shell of {@link #shelling}: laid on the place by {@code gunner}, its barrel raised as far as it goes, one
     * barrel fired with the charge that brings it down there (landing/BlockadeRules.charge).
     */
    private void lob(ServerLevel level, int g, double[] l, double[] aim, Mob gunner) {
        com.hexhaki.piece.landing.Shelling s = this.shelling;
        ShipType.Gun gun = this.type.guns.get(g);
        double[] pos = new double[3];
        double[] dir = new double[3];
        double[] w = new double[3];
        GunAim.muzzle(this.type, gun, gun.muzzles().get(0), Math.toRadians(this.gunYaw[g]), Math.toRadians(this.gunPitch[g]), 0.0, pos, dir);
        this.frame.toWorld(pos[0], pos[1], pos[2], w);
        double across = Math.hypot(s.x - w[0], s.z - w[2]);
        if (!s.beyond && !com.hexhaki.piece.landing.BlockadeRules.reaches(across)) {
            return;
        }
        double rise = Math.tan(Math.toRadians(com.hexhaki.piece.landing.BlockadeRules.LOB)) * across;
        this.frame.vecToLocal(s.x - w[0], rise, s.z - w[2], l);
        if (!SeaBattle.bears(gun, l[0], l[2])) {
            return;
        }
        float facing = (float) Math.toDegrees(Math.atan2(-(s.x - gunner.m_20185_()), s.z - gunner.m_20189_()));
        gunner.m_146922_(facing);
        gunner.f_20883_ = facing;
        gunner.m_21563_().m_24946_(s.x, s.y + across * 0.4, s.z);
        GunAim.aim(gun, l[0], l[1], l[2], aim);
        this.gunYaw[g] += Math.max(-SLEW, Math.min(SLEW, (float) aim[0] - this.gunYaw[g]));
        this.gunPitch[g] += Math.max(-SLEW, Math.min(SLEW, (float) aim[1] - this.gunPitch[g]));
        if (this.gunReload[g] > 0 || !s.open(level.m_46467_()) || Math.abs(aim[0] - this.gunYaw[g]) > SeaBattle.LAID
            || Math.abs(aim[1] - this.gunPitch[g]) > SeaBattle.LAID) {
            return;
        }
        double a = Math.toRadians(com.hexhaki.piece.landing.BlockadeRules.LOB);
        if (s.beyond) {
            // over the horizon: along the gun's own bearing, seen to climb, and where it comes down is server/BusterServer's
            this.frame.vecToWorld(dir[0], dir[1], dir[2], pos);
            double flat = Math.max(1.0E-6, Math.hypot(pos[0], pos[2]));
            double speed = com.hexhaki.piece.buster.BusterRules.CHARGE;
            FleetShot sent = new FleetShot(com.hexhaki.piece.PieceEntities.FLEET_SHOT.get(), level);
            sent.launch(null, this, w[0], w[1], w[2], pos[0] / flat * Math.cos(a) * speed, Math.sin(a) * speed, pos[2] / flat * Math.cos(a) * speed);
            sent.climbs(com.hexhaki.piece.buster.BusterRules.CLIMBS);
            level.m_7967_(sent);
            FleetSounds.cannon(level, w[0], w[1], w[2]);
            FleetSounds.smoke(level, w[0], w[1], w[2], pos[0], pos[1], pos[2]);
            this.gunReload[g] = com.hexhaki.piece.buster.BusterRules.RELOAD + level.m_213780_().m_188503_(6);
            this.shots.add(g);
            return;
        }
        double[] to = s.next(level.m_213780_().m_188500_(), level.m_213780_().m_188500_());
        double dx = to[0] - w[0];
        double dz = to[1] - w[2];
        double far = Math.hypot(dx, dz);
        double speed = com.hexhaki.piece.landing.BlockadeRules.charge(far, s.y - w[1]);
        if (Double.isNaN(speed)) {
            return;
        }
        FleetShot shot = new FleetShot(com.hexhaki.piece.PieceEntities.FLEET_SHOT.get(), level);
        shot.launch(null, this, w[0], w[1], w[2], dx / far * Math.cos(a) * speed, Math.sin(a) * speed, dz / far * Math.cos(a) * speed);
        shot.lobbed(to[0], s.y, to[1], SeaBattle.flight(far, com.hexhaki.piece.landing.BlockadeRules.LOB, speed));
        level.m_7967_(shot);
        s.fires();
        FleetSounds.cannon(level, w[0], w[1], w[2]);
        this.frame.vecToWorld(dir[0], dir[1], dir[2], pos);
        FleetSounds.smoke(level, w[0], w[1], w[2], pos[0], pos[1], pos[2]);
        this.gunReload[g] = SeaBattle.RELOAD;
        this.shots.add(g);
    }

    /** Her gangway put out over her side, or taken in; every client sees it swing. */
    public void gangway(com.hexhaki.piece.landing.Gangway gangway, boolean out) {
        CompoundTag tag = new CompoundTag();
        double[] n = gangway.pack();
        for (int i = 0; i < n.length; i++) {
            tag.m_128347_("n" + i, n[i]);
        }
        tag.m_128379_("out", out);
        tag.m_128356_("at", this.m_9236_().m_46467_());
        this.f_19804_.m_135381_(GANGWAY, tag);
    }

    /** Her gangway as it was last put out or taken in, or null. */
    public com.hexhaki.piece.landing.Gangway gangway() {
        CompoundTag tag = this.f_19804_.m_135370_(GANGWAY);
        if (tag != this.gangwaySeen) {
            this.gangwaySeen = tag;
            double[] n = new double[8];
            for (int i = 0; i < n.length; i++) {
                n[i] = tag.m_128459_("n" + i);
            }
            this.gangway = tag.m_128441_("at") ? com.hexhaki.piece.landing.Gangway.unpack(n) : null;
        }
        return this.gangway;
    }

    /** How far down it is now (0 up against her side, 1 on the ground; -1: stowed, none to be seen). */
    public double gangwayDown(double partial) {
        CompoundTag tag = this.f_19804_.m_135370_(GANGWAY);
        if (!tag.m_128441_("at")) {
            return -1.0;
        }
        double ticks = this.m_9236_().m_46467_() - tag.m_128454_("at") + partial;
        if (tag.m_128471_("out")) {
            return com.hexhaki.piece.landing.Gangway.down(ticks);
        }
        return ticks >= com.hexhaki.piece.landing.Gangway.LOWERS ? -1.0 : 1.0 - Math.max(0.0, ticks) / com.hexhaki.piece.landing.Gangway.LOWERS;
    }

    /** 5.4.2: her helmsman alive and at her helm (the sea's own ship sails only so: fleet/CrewPosts). */
    public boolean helmManned(ServerLevel level) {
        if (this.seaKind == SeaShips.CIVILIAN) {
            return true; // 5.5.1: a passenger ship sails on: her townsfolk are no crew of the sea's (fleet/CrewPosts)
        }
        if (this.helmsman == null || this.stationRider.length == 0 || this.stationRider[0] < 0) {
            return false;
        }
        Entity e = level.m_6815_(this.stationRider[0]);
        return e instanceof LivingEntity at && at.m_6084_() && this.helmsman.equals(at.m_20148_()) && !com.hexhaki.piece.server.HakiFalls.helpless(at);
    }

    /**
     * 5.4.2: her crew at their posts, each second (fleet/CrewPosts): her whole crew dead, she goes down (true); else her guns dealt to
     * her deckhands while she is at quarters (a foe in sight, and a while after), her gunners stood down after it. Her helmsman's post
     * is her helm for good: knocked off it, he walks back to it (her deck's steering: {@link #toPost}).
     */
    private boolean crewTick(ServerLevel level) {
        if (!this.mustered || this.seaKind == SeaShips.CIVILIAN) {
            return false;
        }
        List<Mob> alive = new ArrayList<>();
        for (java.util.UUID id : this.crew) {
            if (level.m_8791_(id) instanceof Mob m && m.m_6084_()) {
                alive.add(m);
            }
        }
        if (CrewPosts.founders(this.mustered, alive.size())) {
            this.founder();
            return true;
        }
        boolean quarters = CrewPosts.atQuarters(this.age - this.foeSeenAt);
        if (!quarters) {
            this.relieve(alive);
        }
        if (!quarters || this.age % CrewPosts.DEAL_EVERY == 0) {
            this.dealGuns(level, alive, quarters);
        }
        return false;
    }

    /** Her helmsman dead and the fight over: the next of her hands who can takes her helm, so that she never lies adrift for good. */
    private void relieve(List<Mob> alive) {
        Mob next = null;
        for (Mob m : alive) {
            if (m.m_20148_().equals(this.helmsman)) {
                return;
            }
            if (!com.hexhaki.piece.server.HakiFalls.helpless(m) && (m.m_20202_() == this || Decks.aboard(m) == this)
                && (next == null || this.officers.contains(next.m_20148_()) && !this.officers.contains(m.m_20148_()))) {
                next = m;
            }
        }
        if (next != null) {
            this.leavePost(next);
            this.officers.remove(next.m_20148_());
            this.helmsman = next.m_20148_();
        }
    }

    /**
     * 5.4.2: her guns dealt to her deckhands (fleet/CrewPosts.deal): those that bear on her foe first, each deckhand sent to his (he walks
     * there and mans it: {@link #toPost}), one at a gun dealt to another leaving it; a deckhand with a boarder at his elbow leaves his
     * gun to fight him; one overboard has no post. Not at quarters: every gunner leaves his gun.
     */
    private void dealGuns(ServerLevel level, List<Mob> alive, boolean quarters) {
        int guns = this.type.guns.size();
        List<Mob> hands = new ArrayList<>();
        for (Mob m : alive) {
            java.util.UUID id = m.m_20148_();
            if (id.equals(this.helmsman) || this.officers.contains(id)) {
                continue;
            }
            boolean riding = m.m_20202_() == this;
            if (this.boarderNear(m) != null || !riding && Decks.aboard(m) != this || com.hexhaki.piece.server.HakiFalls.helpless(m)) {
                this.leavePost(m); // fighting a boarder, overboard, or down and stunned
                continue;
            }
            hands.add(m);
        }
        if (!quarters || guns == 0) {
            for (Mob m : hands) {
                this.leavePost(m);
            }
            return;
        }
        boolean[] bears = new boolean[guns];
        FleetShip f = this.foeShip(level);
        double[] l = new double[3];
        if (f != null) {
            this.frame.toLocal(f.frame.x, f.frame.y, f.frame.z, l);
            this.bears(bears, l);
        } else if (this.quarry != null) {
            this.frame.toLocal(this.quarry.m_20185_(), this.quarry.m_20186_(), this.quarry.m_20189_(), l);
            this.bears(bears, l);
        } else if (this.shelling != null) {
            this.frame.toLocal(this.shelling.x, this.shelling.y, this.shelling.z, l);
            this.bears(bears, l);
        }
        int[] holding = new int[hands.size()];
        double[][] way = new double[hands.size()][guns];
        for (int k = 0; k < hands.size(); k++) {
            Mob m = hands.get(k);
            Integer post = this.posts.get(m.m_20148_());
            holding[k] = post != null && this.isGun(post) ? post - 1 : CrewPosts.NONE;
            this.frame.toLocal(m.m_20185_(), m.m_20186_(), m.m_20189_(), l);
            for (int g = 0; g < guns; g++) {
                ShipType.Point at = this.stationPoint(g + 1);
                way[k][g] = at == null ? Double.MAX_VALUE : Math.hypot(at.x() - l[0], at.z() - l[2]);
            }
        }
        int[] dealt = CrewPosts.deal(bears, holding, way);
        for (int k = 0; k < hands.size(); k++) {
            Mob m = hands.get(k);
            if (dealt[k] == holding[k]) {
                continue;
            }
            this.leavePost(m);
            if (dealt[k] >= 0) {
                this.posts.put(m.m_20148_(), dealt[k] + 1);
            }
        }
    }

    /** Which of her guns can be trained on {@code l} (her frame). */
    private void bears(boolean[] bears, double[] l) {
        for (int g = 0; g < bears.length; g++) {
            ShipType.Point at = this.stationPoint(g + 1);
            bears[g] = at != null && SeaBattle.bears(this.type.guns.get(g), l[0] - at.x(), l[2] - at.z());
        }
    }

    /** 5.4.2: one of her crew off his post (off the gun he mans, if he does), with none. */
    void leavePost(Mob m) {
        this.posts.remove(m.m_20148_());
        if (m.m_20202_() == this) {
            m.m_8127_();
        }
    }

    /** 5.4.2: the foe one of her crew fights, if it is aboard her and at his elbow (fleet/CrewPosts.BOARDER), else null. */
    LivingEntity boarderNear(Mob m) {
        LivingEntity foe = m instanceof com.hexhaki.piece.npc.SeaFighter fighter ? fighter.foeNow() : m.m_5448_();
        if (foe == null || !foe.m_6084_() || foe.m_20280_(m) > CrewPosts.BOARDER * CrewPosts.BOARDER) {
            return null;
        }
        boolean aboard = Decks.aboard(foe) == this || foe instanceof Player && Decks.state(foe).saidShip == this.m_19879_();
        return aboard ? foe : null;
    }

    /** On a player's ship: the enemy her people see about her now (fleet/HomeGuns; a ship or a creature, null none), and her age then. */
    Entity homeFoe;
    int homeFoeAt = -1;
    /** Whether there is a fight on her own decks. */
    boolean boarded;

    /** Whether one of a player's ship's people is at a gun of hers, or on the way to it (fleet/HomeGuns). */
    public boolean atGuns(Mob mob) {
        return this.posts.containsKey(mob.m_20148_());
    }

    /** Whether her people have an enemy in sight, or aboard. */
    public boolean threatened() {
        return this.boarded || this.homeFoe != null && this.homeFoe.m_6084_();
    }

    /**
     * One of her crew mans his post (her helm, a gun), on a player's ship one of the people who live aboard a gun dealt to them: rides her
     * there as a player at it does; false if he cannot now.
     */
    public boolean takePost(Mob mob, int station) {
        if (!this.natural && !this.isGun(station) || station < 0 || station >= this.stationRider.length || this.isSeat(station) || this.stationRider[station] >= 0
            || mob.m_20159_() || this.sinkTicks > 0 || com.hexhaki.piece.server.HakiFalls.helpless(mob)) {
            return false;
        }
        this.stationRider[station] = mob.m_19879_();
        if (!mob.m_7998_(this, true)) {
            this.stationRider[station] = -1;
            return false;
        }
        return true;
    }

    /** One who lives aboard sits down at her seat station {@code station}; false if it is taken or they cannot. */
    boolean seatOne(Mob mob, int station) {
        if (!this.vacant(station) || mob.m_20159_() || com.hexhaki.piece.server.HakiFalls.helpless(mob)) {
            return false;
        }
        this.stationRider[station] = mob.m_19879_();
        if (!mob.m_7998_(this, true)) {
            this.stationRider[station] = -1;
            return false;
        }
        return true;
    }

    /** Whether {@code station} is a seat of hers with no one on it. */
    boolean vacant(int station) {
        return this.sinkTicks == 0 && station >= 0 && station < this.stationRider.length && this.isSeat(station) && this.stationRider[station] < 0;
    }

    /** {@code mob} up from the bed or the seat of hers it is in. */
    public void rise(Mob mob) {
        DeckHome.up(this, mob, Decks.state(mob));
    }

    /** Whether her decks can be walked yet (her walking graph is built). */
    public boolean walkable() {
        return this.solid() && DeckNav.of(this.type) != null;
    }

    /** {@code mob} set down on her deck by her helm, or beside it where there is room; nothing while her graph is being built. */
    public void bringAboard(Mob mob) {
        DeckNav nav = DeckNav.of(this.type);
        ShipType.Point helm = this.stationPoint(0);
        if (nav == null || helm == null || !this.solid()) {
            return;
        }
        int spot = nav.beside(helm.x(), helm.y(), helm.z(), new java.util.Random(mob.m_217043_().m_188505_()));
        if (spot < 0) {
            spot = nav.nearest(helm.x(), helm.y(), helm.z(), 3.0);
        }
        if (spot < 0) {
            return;
        }
        double[] w = new double[3];
        this.frame.toWorld(nav.nx[spot], nav.ny[spot] + 0.001, nav.nz[spot], w);
        mob.m_7678_(w[0], w[1], w[2], mob.m_146908_(), 0.0F);
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        mob.m_21573_().m_26573_();
        DeckState st = Decks.state(mob);
        st.aboard = this.m_19879_();
        st.navPath = null;
        st.navLead = DeckLead.NONE;
        st.home = null;
    }

    /**
     * 5.4.2: her whole crew dead (fleet/CrewPosts.founders: a ship whose whole crew is killed goes down): with no
     * one to work her pumps or sail her, she founders: she sinks as a ship whose hull is gone does.
     */
    void founder() {
        if (this.m_9236_().f_46443_ || this.sinkTicks > 0 || immortal()) {
            return;
        }
        this.health = 0.0F;
        com.hexhaki.piece.server.ShipFamily.sunk(this);
        this.sinkTicks = 1;
        com.hexhaki.piece.server.WorldEvents.shipSunk(this, null); // phase 6: an event's ship foundered
        this.blownUp = false;
        this.sinkFromY = this.frame.y;
        com.hexhaki.piece.server.AncientServer.sunk(this, (ServerLevel) this.m_9236_());
        this.m_20153_();
        this.motion.sails = 0;
        this.motion.anchored = false;
        java.util.Arrays.fill(this.stationRider, -1);
        FleetSounds.sinking(this);
    }

    /**
     * 5.3.9: her foe kept while it is afloat, within SeaBattle.LOSE and still hers to fight (her side's foe, or the ship that fired on
     * her); else the nearest such ship within SeaBattle.SIGHT, or none.
     */
    private void lookForFoe(ServerLevel level) {
        if (this.seaKind == SeaShips.CIVILIAN) {
            this.foe = -1; // 5.5.1: a passenger ship flees no one and fights no one
            return;
        }
        FleetShip f = this.foeShip(level);
        if (f != null && (Math.hypot(f.frame.x - this.frame.x, f.frame.z - this.frame.z) > SeaBattle.LOSE
            || f.m_19879_() != this.provokedBy && !com.hexhaki.piece.server.SeaShipsServer.hostile(this, f))) {
            f = null;
        }
        if (f == null) {
            this.foe = -1;
            this.provokedBy = -1;
            double best = SeaBattle.SIGHT;
            for (FleetShip s : Decks.ships(level)) {
                if (s == this || !s.solid() || !s.m_6084_()) {
                    continue;
                }
                double d = Math.hypot(s.frame.x - this.frame.x, s.frame.z - this.frame.z);
                if (d < best && com.hexhaki.piece.server.SeaShipsServer.hostile(this, s)) {
                    best = d;
                    this.foe = s.m_19879_();
                }
            }
        }
    }

    /** 5.3.9: her foe, afloat and in the world, or null. */
    public FleetShip foeShip(ServerLevel level) {
        if (this.foe < 0) {
            return null;
        }
        if (level.m_6815_(this.foe) instanceof FleetShip f && f != this && f.m_6084_() && f.solid()) {
            return f;
        }
        this.foe = -1;
        return null;
    }

    /** Until when (her age) the Slow fruit's photons hold her back. Never saved. */
    private long slowedUntil;

    /** The server: she barely makes way for {@code ticks} from now (ShipStrikes.slow). */
    public void slow(int ticks) {
        this.slowedUntil = Math.max(this.slowedUntil, this.age + ticks);
    }

    /**
     * How much of a blow of {@code user}'s taking {@code amount} counts on her now (fleet/ShipBlows.counted: once every GAP ticks a user,
     * a harder one within it for what it is harder by); noted.
     */
    public float struck(java.util.UUID user, float amount) {
        long now = this.age;
        Struck last = this.struckAt.get(user);
        long at = last == null ? Long.MIN_VALUE : last.at();
        float counted = ShipBlows.counted(at, last == null ? 0.0F : last.amount(), now, amount);
        if (counted <= 0.0F) {
            return 0.0F;
        }
        if (this.struckAt.size() > 32) {
            this.struckAt.values().removeIf(t -> now - t.at() >= ShipBlows.GAP || t.at() > now);
        }
        this.struckAt.put(user, new Struck(ShipBlows.counts(at, now) ? now : at, amount));
        return counted;
    }

    /** 5.4.0: whether a ball of {@code radius} along a world segment from a to b meets her hull (ShipType.hullMet, sampled along it). */
    public boolean metBy(double ax, double ay, double az, double bx, double by, double bz, double radius) {
        return this.firstMet(ax, ay, az, bx, by, bz, radius, false) >= 0.0;
    }

    /** 5.4.0: as {@link #metBy}; {@code deckOnly}: a blow of someone standing on her, meeting only her deck and under (ShipType.hullMet). */
    public boolean metBy(double ax, double ay, double az, double bx, double by, double bz, double radius, boolean deckOnly) {
        return this.firstMet(ax, ay, az, bx, by, bz, radius, deckOnly) >= 0.0;
    }

    /**
     * How far along a world segment from a to b (0..1) a ball of {@code radius} first meets her, or -1: her hull (ShipType.hullMet)
     * or her castles, cabins and masts over it; {@code deckOnly}: only her deck and what is under it (a fight between her cabins is no
     * blow at her).
     */
    public double firstMet(double ax, double ay, double az, double bx, double by, double bz, double radius, boolean deckOnly) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        int n = ShipBlows.samples(Math.sqrt(dx * dx + dy * dy + dz * dz), radius);
        double[] l = new double[3];
        double hull = -1.0;
        for (int i = 0; i < n; i++) {
            double u = n == 1 ? 0.0 : (double) i / (n - 1);
            this.frame.toLocal(ax + dx * u, ay + dy * u, az + dz * u, l);
            if (this.type.hullMet(l[0], l[1], l[2], radius, deckOnly)) {
                hull = u;
                break;
            }
        }
        double upper = deckOnly ? -1.0 : this.upperMet(ax, ay, az, bx, by, bz, radius);
        return hull < 0.0 || upper >= 0.0 && upper < hull ? upper : hull;
    }

    /** How far along a world segment (0..1) a ball of {@code radius} first meets her castles, cabins or masts (ShipType.upperMet), or -1. */
    public double upperMet(double ax, double ay, double az, double bx, double by, double bz, double radius) {
        double[] a = new double[3];
        double[] b = new double[3];
        this.frame.toLocal(ax, ay, az, a);
        this.frame.toLocal(bx, by, bz, b);
        return this.met().upperMet(a[0], a[1], a[2], b[0], b[1], b[2], radius);
    }

    /** 5.3.9: one of the sea's own ships struck by a ball of {@code by}'s: with no foe yet, {@code by} is hers (she fights back). */
    public void provoke(Entity by) {
        if (!this.natural || !(by instanceof FleetShip ship) || ship == this || this.foe >= 0 || !ship.solid()) {
            return;
        }
        this.foe = ship.m_19879_();
        this.provokedBy = ship.m_19879_();
    }

    /** The sea's own ship: {@code mob} is of her crew no longer (a player won them over): no post, no gun, not counted among her hands. */
    public void signOff(Mob mob) {
        this.crew.remove(mob.m_20148_());
        this.officers.remove(mob.m_20148_());
        if (mob.m_20148_().equals(this.helmsman)) {
            this.helmsman = null;
        }
        this.leavePost(mob);
        this.posts.remove(mob.m_20148_());
    }

    /** 5.3.8: the sea's own ship gone from the world, with every one of her crew still in it. */
    public void vanish(ServerLevel level) {
        for (java.util.UUID id : this.crew) {
            Entity e = level.m_8791_(id);
            if (e != null && com.hexhaki.piece.server.SeaShipsServer.sails(e)) {
                e.m_146870_(); // never one a player has won over
            }
        }
        this.crew.clear();
        this.m_146870_();
    }

    /**
     * 5.3.8: the sea's own ship sails herself: her sails at SeaShips.CRUISE, her course held a while, then a new one within SeaShips.VEER
     * of it; land, shallows, the world's edge or another hull SeaShips.LOOK ahead of her bow on it, she turns to the nearest course that
     * is clear (and heaves to if none is). No player ever at her helm.
     */
    private void autopilot(ServerLevel level) {
        if (!this.helmManned(level)) {
            // 5.4.2: no one at her helm (her helmsman dead, or knocked off it): her sails come in, she drifts to a stop
            if (this.motion.sails != 0) {
                this.motion.setSails(-this.motion.sails); // (quietly: his fall is the moment's sound, THE SOUND RULE)
            }
            return;
        }
        java.util.Random r = new java.util.Random(this.m_20148_().getLeastSignificantBits() ^ this.age);
        FleetShip f = this.foeShip(level);
        int cruise = SeaShips.CRUISE;
        if (f != null) {
            // 5.3.9: at war: closing on her foe, then her broadside laid on her, or bow-on runs with only a bow gun (fleet/SeaBattle);
            // after it, her last course a while
            double room = this.radius() + f.radius();
            double d = Math.hypot(f.frame.x - this.frame.x, f.frame.z - this.frame.z);
            double bearing = SeaBattle.bearing(this.frame.x, this.frame.z, f.frame.x, f.frame.z);
            boolean broadside = SeaBattle.broadside(this.type.guns);
            this.course = SeaBattle.course(this.frame.yaw, bearing, d, room, broadside);
            this.courseUntil = this.age + SeaShips.HOLD_MIN;
            this.headed = true;
            cruise = SeaBattle.sails(this.frame.yaw, bearing, d, room, broadside);
        } else if (this.quarry != null) {
            // somebody at sea with no ship of their own: across their way out, her broadside on them
            double d = Math.hypot(this.quarry.m_20185_() - this.frame.x, this.quarry.m_20189_() - this.frame.z);
            double bearing = SeaBattle.bearing(this.frame.x, this.frame.z, this.quarry.m_20185_(), this.quarry.m_20189_());
            boolean broadside = SeaBattle.broadside(this.type.guns);
            this.course = SeaBattle.course(this.frame.yaw, bearing, d, this.radius(), broadside);
            this.courseUntil = this.age + SeaShips.HOLD_MIN;
            this.headed = true;
            cruise = SeaBattle.sails(this.frame.yaw, bearing, d, this.radius(), broadside);
        } else if (this.beat != null && this.shelling != null && !SeaBattle.broadside(this.type.guns)) {
            // only a gun in her bow: she turns it on the place, and heaves to once it bears
            this.course = com.hexhaki.piece.landing.BlockadeRules.course(this.frame.x, this.frame.z, this.shelling.x, this.shelling.z);
            this.courseUntil = this.age + SeaShips.HOLD_MIN;
            this.headed = true;
            cruise = this.bearing(this.shelling.x, this.shelling.z) > 0 ? 0 : 1;
        } else if (this.beat != null) {
            int end = this.beatBack ? 2 : 0;
            if (Math.hypot(this.beat[end] - this.frame.x, this.beat[end + 1] - this.frame.z) < com.hexhaki.piece.landing.BlockadeRules.TURNS) {
                this.beatBack = !this.beatBack;
                end = 2 - end;
            }
            double far = Math.hypot(this.beat[end] - this.frame.x, this.beat[end + 1] - this.frame.z);
            this.course = com.hexhaki.piece.landing.BlockadeRules.course(this.frame.x, this.frame.z, this.beat[end], this.beat[end + 1]);
            this.courseUntil = this.age + SeaShips.HOLD_MIN;
            this.headed = true;
            cruise = this.shelling != null && this.bearing(this.shelling.x, this.shelling.z) > 0 ? 0 // hove to: her broadside bears
                : far > com.hexhaki.piece.landing.BlockadeRules.BEAT * 2.5 ? SeaShips.CRUISE : 1;
        } else if (this.leaves && (!this.headed || this.age >= this.courseUntil)) {
            Player from = null;
            double near = SeaShips.AROUND;
            for (ServerPlayer p : level.m_6907_()) {
                double off = Math.hypot(p.m_20185_() - this.frame.x, p.m_20189_() - this.frame.z);
                if (off < near && !p.m_5833_()) {
                    near = off;
                    from = p;
                }
            }
            this.course = from == null ? this.headed ? this.course : this.frame.yaw
                : com.hexhaki.piece.landing.BlockadeRules.course(from.m_20185_(), from.m_20189_(), this.frame.x, this.frame.z);
            this.courseUntil = this.age + SeaShips.HOLD_MIN;
            this.headed = true;
        } else if (!this.headed || this.age >= this.courseUntil) {
            this.course = this.headed ? this.course + Math.toRadians((r.nextDouble() * 2.0 - 1.0) * SeaShips.VEER) : this.frame.yaw;
            this.courseUntil = this.age + SeaShips.HOLD_MIN + r.nextInt(SeaShips.HOLD_MAX - SeaShips.HOLD_MIN + 1);
            this.headed = true;
        }
        boolean clear = this.clearAhead(level, this.course);
        if (!clear) {
            this.beatBack ^= this.beat != null && f == null && this.quarry == null && this.age % 100 < 20; // that way is closed: back again
            for (double turn : SeaShips.TURNS) {
                double c = this.frame.yaw + Math.toRadians(turn);
                if (this.clearAhead(level, c)) {
                    this.course = c;
                    this.courseUntil = this.age + SeaShips.HOLD_MIN;
                    clear = true;
                    break;
                }
            }
        }
        int want = clear ? cruise : 0;
        if (this.motion.sails != want) {
            this.motion.setSails(want - this.motion.sails);
            this.motion.anchored = false;
        }
    }

    /** 5.3.8: whether the sea is clear for her SeaShips.LOOK blocks along {@code heading}, and half of it (6.0.8: and of whirlpools). */
    private boolean clearAhead(ServerLevel level, double heading) {
        Frame ahead = new Frame();
        for (double d : new double[] {SeaShips.LOOK * 0.5, SeaShips.LOOK}) {
            ahead.set(this.frame.x - Math.sin(heading) * d, this.frame.y, this.frame.z + Math.cos(heading) * d, heading);
            if (this.blocked(level, ahead, this.type, LOOKS) > 0) {
                return false;
            }
        }
        // 6.0.8: never into a whirlpool (one she is already in: only out of it)
        double far = SeaShips.LOOK + this.radius();
        return !com.hexhaki.piece.server.Whirlpools.across(level, this.frame.x, this.frame.z, this.frame.x - Math.sin(heading) * far,
            this.frame.z + Math.cos(heading) * far, this.frame.y, this.radius() + 4.0);
    }

    /**
     * 5.3.8: the sea's own ship is never saved: when the world lets go of her waters (every player far beyond them, or gone from the
     * game) she goes with them (the sea's own ships despawn; players' own ships never do).
     */
    @Override
    public boolean m_142391_() {
        return !this.natural && super.m_142391_();
    }

    /** The anchor let go or weighed (the helmsman's jump key, network/C2SFleet). */
    public void toggleAnchor() {
        this.motion.anchored = !this.motion.anchored;
        if (this.motion.anchored) {
            this.motion.sails = Math.min(this.motion.sails, 0);
        }
        FleetSounds.anchor(this);
    }

    /**
     * 5.5.4 (the hull collection's "Armored icebreaker"): the ice (ice, packed, blue and frosted ice) where her hull's probes are at
     * {@code f}, and a little ahead of her, broken into the sea (Minecraft's own breaking: its sound and shards).
     */
    void breakIce(ServerLevel level, Frame f) {
        double[] probes = this.type.probes();
        double[] w = new double[3];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        double ahead = Math.signum(this.motion.speed) * ICE_AHEAD;
        for (int i = 0; i < probes.length; i += 3) {
            for (double reach : new double[] {0.0, ahead}) {
                f.toWorld(probes[i], probes[i + 1], probes[i + 2] - reach, w);
                pos.m_122169_(w[0], w[1], w[2]);
                if (!Loaded.at(level, pos)) {
                    continue;
                }
                BlockState state = level.m_8055_(pos);
                if (isIce(state.m_60734_())) {
                    level.m_46796_(2001, pos, net.minecraft.world.level.block.Block.m_49956_(state));
                    level.m_7731_(pos, net.minecraft.world.level.block.Blocks.f_49990_.m_49966_(), 3);
                }
            }
        }
    }

    /** blocks: how far before her bow an icebreaker breaks the ice (her probes moved forward by it). */
    static final double ICE_AHEAD = 1.0;

    /** Ice, packed ice, blue ice, frosted ice. */
    static boolean isIce(net.minecraft.world.level.block.Block block) {
        return block == net.minecraft.world.level.block.Blocks.f_50126_ || block == net.minecraft.world.level.block.Blocks.f_50354_
            || block == net.minecraft.world.level.block.Blocks.f_50568_ || block == net.minecraft.world.level.block.Blocks.f_50449_;
    }

    /** The ship whose place she takes, still lying where she is laid (a trade up, a conversion): never in her way (null: none). */
    private FleetShip successorTo;

    /** She is laid where {@code old} lies, to take that ship's place in the world. */
    public void takesPlaceOf(FleetShip old) {
        this.successorTo = old;
        this.place(old.m_20185_(), old.m_20186_(), old.m_20189_(), old.frame.yaw);
    }

    /** How many of her hull's probes are in the world's solid blocks (or unloaded ground) at a frame. */
    public int blocked(Level level, Frame f) {
        return this.blocked(level, f, this.type);
    }

    /** 5.5.4: how many of {@code type}'s hull probes (her in another hull shape) are in the world's solid blocks at a frame. */
    public int blocked(Level level, Frame f, ShipType type) {
        return this.blocked(level, f, type, 1);
    }

    /** Of her probes, every how many she looks ahead with: she looks far along seven courses at once, and again a second later. */
    private static final int LOOKS = 4;

    private int blocked(Level level, Frame f, ShipType type, int every) {
        double[] probes = type.probes();
        double[] w = new double[3];
        int hits = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < probes.length; i += 3 * every) {
            f.toWorld(probes[i], probes[i + 1], probes[i + 2], w);
            pos.m_122169_(w[0], w[1], w[2]);
            if (!Loaded.at(level, pos)) {
                hits++;
                continue;
            }
            BlockState state = level.m_8055_(pos);
            if (!state.m_60795_() && !state.m_60812_(level, pos).m_83281_()) {
                hits++;
            }
        }
        for (FleetShip other : Decks.ships(level)) {
            if (other != this && other != this.successorTo && other.solid() && this.overlaps(other, f)) {
                hits += 1000;
            }
        }
        return hits;
    }

    /** Whether her hull at a frame meets another ship's (her probes inside the other's outline). */
    boolean overlaps(FleetShip other, Frame f) {
        double dx = f.x - other.frame.x;
        double dz = f.z - other.frame.z;
        double reach = this.radius() + other.radius();
        if (dx * dx + dz * dz > reach * reach) {
            return false;
        }
        double[] probes = this.type.probes();
        double[] w = new double[3];
        double[] l = new double[3];
        for (int i = 0; i < probes.length; i += 3) {
            f.toWorld(probes[i], probes[i + 1], probes[i + 2], w);
            other.frame.toLocal(w[0], w[1], w[2], l);
            if (other.type.inside(l[0], l[1], l[2], 0.0)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Everyone aboard her carried from her frame to {@code next} (their place in her frame kept, turned with her, their way turned too);
     * who came aboard has her deck's way taken off theirs, who left gets it back; a body her hull runs into (not aboard: a swimmer at her
     * bow) is pushed along by her. Players are left to their word (put after her move, {@link #putSaid}).
     */
    private void carry(ServerLevel level, Frame next, boolean moving) {
        this.aboard.clear();
        double turn = Math.toDegrees(next.yaw - this.frame.yaw);
        double[] s = new double[3];
        double[] w = new double[3];
        for (Entity e : level.m_45933_(this, this.box(this.frame, 3.0))) {
            if (Decks.skip(e)) {
                continue;
            }
            DeckState st = Decks.state(e);
            if (e instanceof Player) {
                if (st.saidShip == this.m_19879_()) {
                    this.aboard.add(e);
                }
                continue;
            }
            FleetShip on = Decks.aboard(e);
            if (on == this) {
                if (st.aboard != this.m_19879_()) {
                    this.deckWay(e, next, s, w);
                    Vec3 v = e.m_20184_();
                    e.m_20334_(v.f_82479_ - w[0], v.f_82480_, v.f_82481_ - w[2]);
                }
                st.aboard = this.m_19879_();
                this.aboard.add(e);
                if (moving) {
                    this.carryOne(e, next, turn, s, w);
                }
            } else {
                if (st.aboard == this.m_19879_()) {
                    this.deckWay(e, next, s, w);
                    Vec3 v = e.m_20184_();
                    e.m_20334_(v.f_82479_ + w[0], v.f_82480_, v.f_82481_ + w[2]);
                    st.aboard = -1;
                }
                if (moving && on == null && this.inHull(e, next)) {
                    this.carryOne(e, next, turn, s, w);
                } else if (moving && e instanceof LivingEntity) {
                    this.shoved.add(e); // 5.8.3: out of her solids once she has moved, if her move ran into it (Decks.shove)
                }
            }
        }
    }

    /** The places at her side against a foe off her decks, and the walking graph they were chosen on. */
    private final Rail rail = new Rail();
    private DeckNav railOf;

    /** 5.8.3: the bodies near her not aboard her nor carried by her, this tick: pushed out of her solids once she has moved. */
    private final List<Entity> shoved = new ArrayList<>();

    /**
     * A mob aboard her (the server, after her move): Minecraft's own pathfinder sees only the sea under her decks and is kept off it
     * (mixin/PathNavigationMixin), so she walks it herself over her own walking graph (fleet/DeckNav): after its target when that is
     * aboard her too (within reach its own attack goal strikes); 5.9.2: to a place of its own at her side against a foe off her decks (on
     * the next ship's, on a quay, in the sea: a gun or a blade reaches across from there; a few at a time, fleet/Rail); a pet with its owner aboard her, after them about
     * her decks, set down beside them where no walk of hers leads there (fleet/DeckLead); else now and then a short stroll about her
     * decks (not a pet told to sit). While her graph is still being built, straight at its target.
     */
    private void steer(Mob mob, ServerLevel level) {
        if (com.hexhaki.piece.server.HakiFalls.helpless(mob)) {
            return; // down and stunned: it goes nowhere on its own
        }
        if (!(mob instanceof PathfinderMob) || !(mob.m_21573_() instanceof GroundPathNavigation)
            || mob.m_20159_() && (mob.m_20202_() != this || !this.isSeat(this.stationOf(mob)))) {
            return;
        }
        if (mob instanceof com.hexhaki.piece.npc.SeaFighter drilled && drilled.drill() != com.hexhaki.piece.npc.SeaFighter.FREE) {
            return; // standing to on her deck, or on the way over her gangway (server/LandingServer)
        }
        DeckState st = Decks.state(mob);
        long now = level.m_46467_();
        LivingEntity target = mob.m_5448_();
        if (target == null && mob instanceof com.hexhaki.piece.npc.SeaFighter fighter) {
            target = fighter.foeNow(); // 5.4.2: a sea fighter's foe is its own (its brain's), not the target goals keep
        }
        if (target != null && !target.m_6084_()) {
            target = null;
        }
        boolean chasing = target != null && (target instanceof Player
            ? Decks.state(target).saidShip == this.m_19879_() || Decks.aboard(target) == this
            : Decks.aboard(target) == this);
        DeckNav nav = DeckNav.of(this.type);
        if (st.navPath != null && st.navOf != nav) {
            st.navPath = null; // 5.8.2: planned on another graph (hers before a refit, or another ship's): planned again on this one
        }
        double[] l = new double[3];
        this.frame.toLocal(mob.m_20185_(), mob.m_20186_(), mob.m_20189_(), l);
        if (this.natural && this.helmsman != null && this.helmsman.equals(mob.m_20148_())) {
            // 5.4.2: her helmsman knocked off her helm makes back for it, whoever is aboard (he never leaves it to fight)
            st.navLead = DeckLead.NONE;
            if (this.toPost(mob, st, nav, l, 0, now)) {
                return;
            }
            chasing = false;
            target = null;
        }
        Integer post = chasing ? null : this.posts.get(mob.m_20148_());
        boolean sitting = mob instanceof TamableAnimal pet && pet.m_21827_();
        boolean side = !chasing && post == null && !sitting && target != null
            && DeckLead.toSide(false, Math.sqrt(mob.m_20280_(target)));
        Player owner = chasing || side || post != null || sitting || target != null ? null : this.ownerAboard(mob);
        double[] o = new double[3];
        if (owner != null) {
            this.frame.toLocal(owner.m_20185_(), owner.m_20186_(), owner.m_20189_(), o);
            if (!DeckLead.follows(st.navLead == DeckLead.OWNER, Math.hypot(o[0] - l[0], o[2] - l[2]), o[1] - l[1])) {
                owner = null; // by them (or not yet far enough off to set out)
            }
        }
        int home = this.natural || chasing || side || post != null ? DeckHome.FREE : DeckHome.steer(this, mob, st, nav, l, level, now);
        if (home == DeckHome.HOLD) {
            return; // doing what it came to do: asleep, sitting, at the rail, with someone
        }
        if (home == DeckHome.WALK) {
            owner = null;
        } else if (chasing || side) {
            double reach = mob.m_20205_() * 2.0 + target.m_20205_() * 0.5 + 0.25;
            mob.m_21563_().m_24960_(target, 30.0F, 30.0F);
            if (mob.m_20280_(target) <= reach * reach) {
                st.navPath = null;
                return; // its own attack goal strikes (across the gap, from her side)
            }
            if (nav == null) {
                if (chasing) {
                    mob.m_21566_().m_6849_(target.m_20185_(), target.m_20186_(), target.m_20189_(), CHASE_SPEED);
                }
                return;
            }
            double[] g = new double[3];
            this.frame.toLocal(target.m_20185_(), target.m_20186_(), target.m_20189_(), g);
            if (chasing) {
                int goal = nav.nearest(g[0], g[1], g[2], 1.5);
                if (DeckLead.replan(st.navLead == DeckLead.ABOARD, st.navPath != null, st.navFailed, goal == st.navGoal, now - st.navPlanned)
                    && com.hexhaki.piece.server.Minds.chase(0, now)) {
                    this.plan(nav, st, mob, l, goal, DeckLead.ABOARD, now);
                }
            } else if ((st.navLead != DeckLead.SIDE || now - st.navPlanned >= DeckLead.SIDE_PLAN + (mob.m_19879_() & 7))
                && com.hexhaki.piece.server.Minds.chase(0, now)) {
                // (a crew that sighted their foe together look again a tick or few apart; each to a place of his own, fleet/Rail)
                if (this.railOf != nav) {
                    this.railOf = nav;
                    this.rail.clear();
                }
                int from = nav.nearest(l[0], l[1], l[2], 1.0);
                int goal = this.rail.place(nav, mob.m_19879_(), from, g[0], g[1], g[2], now);
                if (goal < 0 || Rail.there(nav, goal, l[0], l[1], l[2])) {
                    st.navPath = null; // at his place, or her side is manned: he stands and watches them
                    st.navLead = DeckLead.SIDE;
                    st.navPlanned = now;
                } else if (st.navLead == DeckLead.SIDE && st.navPath != null && goal == st.navGoal) {
                    st.navPlanned = now; // on the way there: he walks on
                } else {
                    this.plan(nav, st, mob, l, goal, DeckLead.SIDE, now);
                }
            }
            st.navSpeed = CHASE_SPEED;
        } else if (owner != null) {
            DeckHome.look(mob, owner.m_20185_(), owner.m_20188_(), owner.m_20189_());
            if (nav == null) {
                return;
            }
            int goal = nav.nearest(o[0], o[1], o[2], 1.5);
            if (DeckLead.replan(st.navLead == DeckLead.OWNER, st.navPath != null, st.navFailed, goal == st.navGoal, now - st.navPlanned)) {
                this.plan(nav, st, mob, l, goal, DeckLead.OWNER, now);
                if (st.navPath == null && DeckLead.fetched(true, false, false, Math.sqrt(mob.m_20280_(owner)))) {
                    this.besideOwner(mob, owner, nav, level); // no walk of hers leads to them: set down beside them, as the game does
                    return;
                }
            }
            st.navSpeed = DeckLead.FOLLOW_SPEED;
        } else {
            if (st.navLead != DeckLead.NONE) {
                st.navPath = null;
                st.navLead = DeckLead.NONE;
            }
            if (post != null && this.toPost(mob, st, nav, l, post, now)) {
                return; // 5.4.2: at his post, or making straight for it
            }
            if (nav != null && st.navPath == null && !sitting && post == null && now >= st.strollAt) {
                st.strollAt = now + STROLL_LEAST + level.m_213780_().m_188503_(STROLL_MORE);
                if (level.m_213780_().m_188501_() < STROLL_CHANCE) {
                    int from = nav.nearest(l[0], l[1], l[2], 1.0);
                    int to = nav.stroll(from, STROLL_LINKS, new java.util.Random(level.m_213780_().m_188505_()));
                    this.plan(nav, st, mob, l, to, DeckLead.NONE, now);
                    st.navSpeed = STROLL_SPEED;
                }
            }
        }
        if (nav == null || st.navPath == null) {
            return;
        }
        int[] path = st.navPath;
        st.navIndex = nav.follow(path, st.navIndex, l[0], l[1], l[2]);
        int end = path[path.length - 1];
        double ex = nav.nx[end] - l[0];
        double ez = nav.nz[end] - l[2];
        if (st.navIndex >= path.length - 1 && ex * ex + ez * ez <= DeckNav.REACHED * DeckNav.REACHED) {
            st.navPath = null; // there
            return;
        }
        // stuck (pushed, held by something new): plan again from where it stands
        double moved = (l[0] - st.navLastX) * (l[0] - st.navLastX) + (l[2] - st.navLastZ) * (l[2] - st.navLastZ);
        if (now - st.navMovedAt >= 20) {
            if (moved < 0.05 * 0.05) {
                st.navPath = null;
                st.navStuck++;
                return;
            }
            st.navMovedAt = now;
            st.navLastX = l[0];
            st.navLastZ = l[2];
        }
        if (this.doors.comes(level, mob, nav, path, st.navIndex, l)) {
            // a shut door it has no hands for: it waits there, and one that keeps by somebody is set down beside them as from anywhere it cannot walk
            st.navPath = null;
            st.navFailed = true;
            if (owner != null && DeckLead.fetched(true, false, false, Math.sqrt(mob.m_20280_(owner)))) {
                this.besideOwner(mob, owner, nav, level);
            }
            return;
        }
        int aim = nav.aim(path, st.navIndex, l[0], l[1], l[2]);
        double[] w = new double[3];
        this.frame.toWorld(nav.nx[aim], nav.ny[aim], nav.nz[aim], w);
        mob.m_21566_().m_6849_(w[0], w[1], w[2], st.navSpeed);
    }

    /**
     * 5.9.2: whether a pet keeps by this player (the game's own following of an owner, FollowOwnerGoal, and when it stays put): tame and
     * theirs, alive, not told to sit, not on a lead, riding nothing, with no foe of its own, and a walker (a flier finds its own way).
     */
    static boolean keepsBy(Mob mob, Player owner) {
        if (mob instanceof com.hexhaki.piece.npc.Child child) {
            return child.following() && child.parent().equals(owner.m_20148_().toString());
        }
        if (mob instanceof com.hexhaki.piece.npc.SeaFighter fighter) {
            return fighter.following() && fighter.leader().equals(owner.m_20148_().toString());
        }
        if (mob instanceof com.hexhaki.piece.npc.Civilian civilian) {
            return civilian.follows().equals(owner.m_20148_().toString());
        }
        if (!(mob instanceof TamableAnimal pet) || !pet.m_21824_() || pet.m_21827_() || pet.m_21523_() || pet.m_20159_() || !pet.m_6084_()
            || !(pet.m_21573_() instanceof GroundPathNavigation)) {
            return false;
        }
        LivingEntity foe = pet.m_5448_();
        if (foe != null && foe.m_6084_()) {
            return false;
        }
        java.util.UUID id = pet.m_21805_();
        return id != null && id.equals(owner.m_20148_());
    }

    /** 5.9.2: the player aboard her (by their word) a pet keeps by ({@link #keepsBy}), or null. */
    private Player ownerAboard(Mob mob) {
        for (Entity e : this.aboard) {
            if (e instanceof ServerPlayer p && p.m_6084_() && !p.m_5833_() && keepsBy(mob, p)) {
                return p;
            }
        }
        return null;
    }

    /**
     * 5.9.2 (the server, every DeckLead.FETCH_EVERY of her ticks): the pets of the players aboard her that keep by them and are not aboard
     * her (ashore, on another ship: DeckLead.FETCH off or more; in the sea, overboard: FETCH_SWIMMING), set down beside them on her decks.
     * The game's own following would walk them only into the sea under her, and its teleport to an owner looks for world blocks, which
     * her deck is not.
     */
    private void fetchPets(ServerLevel level) {
        DeckNav nav = null;
        for (Entity e : this.aboard) {
            if (!(e instanceof ServerPlayer owner) || !owner.m_6084_() || owner.m_5833_()) {
                continue;
            }
            for (TamableAnimal pet : level.m_45976_(TamableAnimal.class, owner.m_20191_().m_82400_(DeckLead.FETCH_LOOK))) {
                if (!keepsBy(pet, owner) || !DeckLead.fetched(false, false, pet.m_20069_(), Math.sqrt(pet.m_20280_(owner))) || Decks.aboard(pet) == this) {
                    continue;
                }
                if (nav == null) {
                    nav = DeckNav.of(this.type);
                    if (nav == null) {
                        return; // her graph still being built: next time
                    }
                }
                this.besideOwner(pet, owner, nav, level);
            }
        }
    }

    /**
     * 5.9.2: a pet set down beside its owner on her decks (fleet/DeckNav.beside: on their level, on their side of any wall, with a walk to
     * them), facing them, still on her deck (aboard her from now: her deck's way is its own, nothing taken off it).
     */
    private void besideOwner(Mob pet, Player owner, DeckNav nav, ServerLevel level) {
        double[] o = new double[3];
        this.frame.toLocal(owner.m_20185_(), owner.m_20186_(), owner.m_20189_(), o);
        int spot = nav.beside(o[0], o[1], o[2], new java.util.Random(level.m_213780_().m_188505_()));
        if (spot < 0) {
            return; // they stand on no spot of her decks (in the air, on her rail): next time
        }
        double[] w = new double[3];
        this.frame.toWorld(nav.nx[spot], nav.ny[spot] + 0.001, nav.nz[spot], w);
        float yaw = (float) Math.toDegrees(Math.atan2(-(owner.m_20185_() - w[0]), owner.m_20189_() - w[2]));
        pet.m_7678_(w[0], w[1], w[2], yaw, 0.0F);
        pet.m_5616_(yaw);
        pet.m_20334_(0.0, 0.0, 0.0);
        pet.m_21573_().m_26573_();
        DeckState st = Decks.state(pet);
        st.aboard = this.m_19879_();
        st.navPath = null;
        st.navLead = DeckLead.NONE;
    }

    /** 5.4.2: how fast her crew make for their posts. */
    static final double POST_SPEED = 0.9;
    /** 5.4.2: within this of his post's point (blocks, across her deck) a sailor walks straight to it, off her graph. */
    static final double POST_NEAR = 2.5;

    /**
     * 5.4.2: one of her crew on his way to his post ({@code post}: her helm, a gun): at it, he mans it (true); near it, he walks straight
     * to it (true); else his way over her graph planned (false: it is followed as any walk is).
     */
    private boolean toPost(Mob mob, DeckState st, DeckNav nav, double[] l, int post, long now) {
        ShipType.Point p = this.stationPoint(post);
        if (p == null) {
            this.posts.remove(mob.m_20148_());
            return false;
        }
        double dx = p.x() - l[0];
        double dz = p.z() - l[2];
        double across = Math.sqrt(dx * dx + dz * dz);
        if (across <= CrewPosts.TAKE && Math.abs(p.y() - l[1]) < 1.6) {
            st.navPath = null;
            this.takePost(mob, post); // (one at it already: he waits by it)
            return true;
        }
        if (nav == null || across <= POST_NEAR) {
            st.navPath = null;
            double[] w = new double[3];
            this.frame.toWorld(p.x(), p.y(), p.z(), w);
            mob.m_21566_().m_6849_(w[0], w[1], w[2], POST_SPEED);
            return true;
        }
        int goal = nav.nearest(p.x(), p.y(), p.z(), 2.0);
        if (goal < 0) {
            return false;
        }
        boolean hopeless = st.navPath == null && st.navFailed && st.navGoal == goal && now - st.navPlanned < DeckLead.REPLAN_LEAST;
        if (!hopeless && (st.navPath == null || st.navGoal != goal || now - st.navPlanned >= DeckLead.REPLAN_MOST)) {
            this.plan(nav, st, mob, l, goal, DeckLead.NONE, now);
            st.navSpeed = POST_SPEED;
        }
        return false;
    }

    /** A path over her graph for a mob from where it stands (her frame) to a node, or none. */
    void plan(DeckNav nav, DeckState st, Mob mob, double[] l, int goal, int lead, long now) {
        int from = nav.nearest(l[0], l[1], l[2], 1.0);
        com.hexhaki.piece.server.Minds.searches(true);
        st.navPath = from < 0 || goal < 0 ? null : nav.path(from, goal);
        com.hexhaki.piece.server.Minds.searches(false);
        st.navFailed = st.navPath == null;
        st.navOf = nav;
        st.navIndex = 0;
        if (st.navGoal != goal) {
            st.navStuck = 0;
        }
        st.navGoal = goal;
        st.navPlanned = now;
        st.navLead = lead;
        st.navMovedAt = now;
        st.navLastX = l[0];
        st.navLastZ = l[2];
    }

    /** Her deck's way at an entity over this tick (into w). */
    private void deckWay(Entity e, Frame next, double[] s, double[] w) {
        Aboard.deckVelocity(this.frame, next, e.m_20185_(), e.m_20186_(), e.m_20189_(), s, w);
    }

    /** Whether an entity's middle would be inside her hull at a frame (she runs into it). */
    private boolean inHull(Entity e, Frame f) {
        double[] l = new double[3];
        AABB b = e.m_20191_();
        f.toLocal((b.f_82288_ + b.f_82291_) * 0.5, (b.f_82289_ + b.f_82292_) * 0.5, (b.f_82290_ + b.f_82293_) * 0.5, l);
        return this.type.inside(l[0], l[1], l[2], 0.0);
    }

    /** One entity carried from her frame to {@code next}. */
    private void carryOne(Entity e, Frame next, double turn, double[] s, double[] w) {
        Frame.carry(this.frame, next, e.m_20185_(), e.m_20186_(), e.m_20189_(), s, w);
        e.m_6034_(w[0], w[1], w[2]);
        float t = (float) turn;
        if (t != 0.0F) {
            e.m_146922_(e.m_146908_() + t);
            e.f_19859_ += t;
            if (e instanceof LivingEntity l) {
                l.f_20883_ += t;
                l.f_20884_ += t;
                l.f_20885_ += t;
                l.f_20886_ += t;
            }
            Vec3 v = e.m_20184_();
            this.frame.vecToLocal(v.f_82479_, v.f_82480_, v.f_82481_, s);
            next.vecToWorld(s[0], s[1], s[2], w);
            e.m_20334_(w[0], w[1], w[2]);
        }
    }

    /** A player put where her word says she stands on her (her frame now). */
    void putSaid(ServerPlayer p) {
        DeckState st = Decks.state(p);
        if (st.saidShip != this.m_19879_() || p.m_20159_()) {
            return;
        }
        double[] w = new double[3];
        this.frame.toWorld(st.saidX, st.saidY, st.saidZ, w);
        p.m_6034_(w[0], w[1], w[2]);
        if (st.bedShip == this.m_19879_() && p.m_5803_() && st.bedIndex < this.type.beds().size()) {
            // asleep in her bed: lying along it as she turns (Beds.bodyYaw)
            float yaw = Beds.bodyYaw(this.yawDegrees(), this.type.beds().get(st.bedIndex));
            p.m_146922_(yaw);
            p.m_5616_(yaw);
            p.f_20883_ = yaw;
            return;
        }
        p.m_146922_(st.saidYaw + this.yawDegrees());
    }

    /**
     * The guns: each manned one slews to where its gunner looks; reloads count down. 5.4.2: the sea's own ship's guns are laid and fired
     * only by her gunners at them (fleet/CrewPosts: "They shouldn't be firing by themselves"), her gunner's arm working the reload.
     */
    private void guns(ServerLevel level) {
        double[] l = new double[3];
        double[] aim = new double[2];
        FleetShip f = this.natural ? this.foeShip(level) : null;
        for (int g = 0; g < this.gunYaw.length; g++) {
            if (this.gunReload[g] > 0) {
                this.gunReload[g]--;
            }
            Entity e = this.stationRider[g + 1] < 0 ? null : level.m_6815_(this.stationRider[g + 1]);
            if (e == null) {
                continue; // no one at it: silent
            }
            if (e instanceof Mob hand && com.hexhaki.piece.server.HakiFalls.helpless(hand)) {
                continue; // nor does one who is down lay or fire it
            }
            if (!this.natural && e instanceof Mob hand) {
                HomeGuns.work(this, level, g, hand, l, aim);
                if (CrewPosts.stroke(this.gunReload[g])) {
                    hand.m_21011_(net.minecraft.world.InteractionHand.MAIN_HAND, false);
                }
                continue;
            }
            if (this.natural && e instanceof Mob gunner) {
                if (f != null && this.beat != null && this.hails()) {
                    if (this.gunReload[g] < 20) {
                        this.gunReload[g] = 20; // hailed first: the guns run out, no shot yet
                    }
                    this.layOn(level, g, f, l, aim, gunner);
                } else if (f != null) {
                    this.layOn(level, g, f, l, aim, gunner); // 5.3.9, 5.4.2: by her gunner at it
                } else if (this.quarry != null && this.quarry.m_6084_()) {
                    if (this.hails() && this.gunReload[g] < 20) {
                        this.gunReload[g] = 20;
                    }
                    Vec3 way = this.quarry.m_20184_();
                    this.layAt(level, g, new double[] {this.quarry.m_20185_(), this.quarry.m_20186_() + 0.4, this.quarry.m_20189_()}, way.f_82479_
                        - (this.frame.x - this.before.x), way.f_82481_ - (this.frame.z - this.before.z), this.radius(), l, aim, gunner);
                } else if (this.shelling != null) {
                    this.lob(level, g, l, aim, gunner);
                }
                if (CrewPosts.stroke(this.gunReload[g])) {
                    gunner.m_21011_(net.minecraft.world.InteractionHand.MAIN_HAND, false); // sponge, ram (no sound: the gun's clip has it)
                }
                continue;
            }
            Vec3 look = e.m_20154_();
            this.frame.vecToLocal(look.f_82479_, look.f_82480_, look.f_82481_, l);
            GunAim.aim(this.type.guns.get(g), l[0], l[1], l[2], aim);
            float slew = this.slew(g, level.m_46467_());
            this.gunYaw[g] += Math.max(-slew, Math.min(slew, (float) aim[0] - this.gunYaw[g]));
            this.gunPitch[g] += Math.max(-slew, Math.min(slew, (float) aim[1] - this.gunPitch[g]));
        }
    }

    /** How fast gun {@code g} swings after its gunner's look (degrees a tick): a beam that is alight holds it back, so it sweeps, never whips. */
    private float slew(int g, long now) {
        com.hexhaki.piece.ancient.AncientFit on = this.ancients.isEmpty() ? null : this.ancients.get(Gunnery.key(this.type.guns.get(g)));
        return on != null && on.working(now) && on.into(now) >= on.gun.gather ? SLEW * 0.2F : SLEW;
    }

    /** Whether gun {@code g} carries an ancient cannon: only a player's own hand fires it, and no ball goes into it. */
    public boolean ancient(int g) {
        return !this.ancients.isEmpty() && this.ancients.containsKey(Gunnery.key(this.type.guns.get(g)));
    }

    /** Her ancient cannons as they are now, to every client. */
    public void tellAncients() {
        this.f_19804_.m_135381_(ANCIENTS, com.hexhaki.piece.ancient.AncientFit.pack(this.ancients));
    }

    /** She has fired: the trade wind leaves her sails a while. */
    public void fired(ServerLevel level) {
        this.firedAt = level.m_46467_();
    }

    /** Gun {@code g} kicks back on every client as after a shot. */
    public void kick(int g) {
        this.shots.add(g);
    }

    /** She is thrown along ({@code x}, {@code z}), {@code power} as hard (1: some thirteen blocks, at anchor under half of it). */
    public void shove(double x, double z, double power) {
        double l = Math.hypot(x, z);
        if (l < 1.0E-3 || this.immortal()) {
            return;
        }
        double k = THROWN * Math.min(1.0, power) * (this.motion.anchored ? THROWN_ANCHORED : 1.0) / l;
        this.thrownX = x * k;
        this.thrownZ = z * k;
    }

    private void thrown(Frame next) {
        if (this.thrownX == 0.0 && this.thrownZ == 0.0) {
            return;
        }
        next.x += this.thrownX;
        next.z += this.thrownZ;
        this.thrownX *= THROWN_LEFT;
        this.thrownZ *= THROWN_LEFT;
        if (Math.hypot(this.thrownX, this.thrownZ) < 0.01) {
            this.thrownX = 0.0;
            this.thrownZ = 0.0;
        }
    }

    /** 5.1.8: her gun at {@code socket} (its Gunnery.key: an outfit socket), or -1. */
    public int gunAt(String socket) {
        for (int g = 0; g < this.type.guns.size(); g++) {
            if (socket.equals(Gunnery.key(this.type.guns.get(g)))) {
                return g;
            }
        }
        return -1;
    }

    /** 5.1.8: the balls loaded in the gun at {@code socket} taken out of it (it comes off her): how many. */
    public int unload(String socket) {
        int g = this.gunAt(socket);
        if (g < 0) {
            return 0;
        }
        int n = this.gunLoad[g];
        this.gunLoad[g] = 0;
        return n;
    }

    /** 5.1.8: her guns loaded as {@code from}'s at the same sockets were (a trade up: her guns go across with what is in them). */
    public void loadsFrom(FleetShip from) {
        for (String key : new ArrayList<>(from.ancients.keySet())) {
            int at = this.gunAt(key);
            if (at >= 0 && com.hexhaki.piece.ancient.AncientMount.takes(this.type, this.type.guns.get(at))) {
                this.ancients.put(key, from.ancients.remove(key));
            }
        }
        this.tellAncients();
        for (int g = 0; g < this.type.guns.size(); g++) {
            int o = from.gunAt(Gunnery.key(this.type.guns.get(g)));
            if (o >= 0) {
                this.gunLoad[g] = Math.min(Gunnery.capacity(this.type.guns.get(g)), from.gunLoad[o]);
            }
        }
    }

    /**
     * The server: gun {@code g} fires if loaded: a shot out of each of its muzzles (fleet/FleetShot) along its bore as it is laid now,
     * with her deck's way, the boom heard far, smoke at the muzzles; with Ryou and the Conqueror's Haki, the Conqueror's lightning out of
     * the muzzle (POINT ONE).
     */
    public void fire(ServerPlayer gunner, int g) {
        if (g < 0 || g >= this.gunYaw.length || this.gunReload[g] > 0) {
            return;
        }
        if (com.hexhaki.piece.server.AncientServer.fire(gunner, this, g)) {
            return;
        }
        ServerLevel level = (ServerLevel) this.m_9236_();
        ShipType.Gun gun = this.type.guns.get(g);
        // 5.1.8: only what is loaded fires (fleet/Gunnery), the middle barrel first; in creative every barrel, nothing spent
        boolean creative = gunner.m_150110_().f_35937_;
        int firing = Gunnery.firing(this.gunLoad[g], gun.muzzles().size(), creative);
        if (firing == 0) {
            ShipType.Point at = this.stationPoint(g + 1);
            double[] c = new double[3];
            this.frame.toWorld(at.x(), at.y() + 1.0, at.z(), c);
            FleetSounds.at(level, c[0], c[1], c[2], FleetSounds.DRY, 1.0F, 1.0F);
            this.gunReload[g] = Gunnery.LOAD_TICKS * 2; // one click, not a rattle while the attack key is held
            return;
        }
        this.volley(level, g, firing, gunner);
        this.gunLoad[g] = Gunnery.afterShot(this.gunLoad[g], firing, creative);
    }

    /**
     * 5.3.9: gun {@code g} of the sea's own ship laid on her foe by its crew (fleet/SeaBattle): her foe within reach of it and of its
     * swing, aimed where her foe will be when the ball comes (the ball's own flight; her foe's way and hers), each shot with its own
     * spread; fired once laid and its reload done, every barrel, never short of balls. 5.4.2: only by {@code gunner}, her sailor at it,
     * who looks down it at her foe.
     */
    void layOn(ServerLevel level, int g, FleetShip f, double[] l, double[] aim, Mob gunner) {
        double[] at = {f.frame.x, f.frame.y + Math.min(1.5, Math.max(0.5, f.type.deckY * 0.5)), f.frame.z};
        // her foe's way less her own (her deck's way goes with the ball), over the ball's flight
        this.layAt(level, g, at, (f.frame.x - f.before.x) - (this.frame.x - this.before.x), (f.frame.z - f.before.z) - (this.frame.z - this.before.z),
            this.radius() + f.radius(), l, aim, gunner);
    }

    /**
     * Gun {@code g} laid by {@code gunner} on {@code at} (the world), which goes ({@code vx}, {@code vz}) a tick as her deck sees it, within
     * reach {@code room} past the two of them ({@link SeaBattle#inRange}), and fired once it is.
     */
    void layAt(ServerLevel level, int g, double[] at, double vx, double vz, double room, double[] l, double[] aim, Mob gunner) {
        if (this.spreadYaw.length != this.gunYaw.length) {
            this.spreadYaw = new float[this.gunYaw.length];
            this.spreadPitch = new float[this.gunYaw.length];
        }
        ShipType.Gun gun = this.type.guns.get(g);
        double[] pos = new double[3];
        double[] dir = new double[3];
        double[] w = new double[3];
        GunAim.muzzle(this.type, gun, gun.muzzles().get(0), Math.toRadians(this.gunYaw[g]), Math.toRadians(this.gunPitch[g]), 0.0, pos, dir);
        this.frame.toWorld(pos[0], pos[1], pos[2], w);
        double tx = at[0];
        double ty = at[1];
        double tz = at[2];
        if (!SeaBattle.inRange(Math.hypot(tx - this.frame.x, tz - this.frame.z), room)) {
            return;
        }
        double el = SeaBattle.elevation(Math.hypot(tx - w[0], tz - w[2]), ty - w[1], SHOT_SPEED);
        if (Double.isNaN(el)) {
            return;
        }
        int t = SeaBattle.flight(Math.hypot(tx - w[0], tz - w[2]), el, SHOT_SPEED);
        tx += vx * t;
        tz += vz * t;
        double across = Math.hypot(tx - w[0], tz - w[2]);
        el = SeaBattle.elevation(across, ty - w[1], SHOT_SPEED);
        if (Double.isNaN(el)) {
            return;
        }
        this.frame.vecToLocal(tx - w[0], Math.tan(Math.toRadians(el)) * across, tz - w[2], l);
        if (!SeaBattle.bears(gun, l[0], l[2])) {
            return;
        }
        // 5.4.2: her gunner squares up behind his gun and looks down it at her foe
        float facing = (float) Math.toDegrees(Math.atan2(-(tx - gunner.m_20185_()), tz - gunner.m_20189_()));
        gunner.m_146922_(facing);
        gunner.f_20883_ = facing;
        gunner.m_21563_().m_24946_(tx, ty, tz);
        GunAim.aim(gun, l[0], l[1], l[2], aim);
        if (Math.abs(aim[1] - el) > 0.5) {
            return; // it cannot be raised or lowered that far
        }
        float yaw = (float) aim[0] + this.spreadYaw[g];
        float pitch = (float) aim[1] + this.spreadPitch[g];
        this.gunYaw[g] += Math.max(-SLEW, Math.min(SLEW, yaw - this.gunYaw[g]));
        this.gunPitch[g] += Math.max(-SLEW, Math.min(SLEW, pitch - this.gunPitch[g]));
        if (this.gunReload[g] == 0 && Math.abs(yaw - this.gunYaw[g]) < SeaBattle.LAID && Math.abs(pitch - this.gunPitch[g]) < SeaBattle.LAID) {
            int firing = this.natural ? gun.muzzles().size() : Gunnery.firing(this.gunLoad[g], gun.muzzles().size(), false);
            if (firing == 0) {
                return;
            }
            this.volley(level, g, firing, null);
            if (!this.natural) {
                this.gunLoad[g] = Gunnery.afterShot(this.gunLoad[g], firing, false);
            }
            this.gunReload[g] = SeaBattle.RELOAD;
            java.util.Random r = new java.util.Random(this.m_20148_().getMostSignificantBits() ^ ((long) this.age << 8) ^ g);
            this.spreadYaw[g] = (float) (r.nextGaussian() * SeaBattle.SPREAD_YAW);
            this.spreadPitch[g] = (float) (r.nextGaussian() * SeaBattle.SPREAD_PITCH);
        }
    }

    /**
     * Gun {@code g} fires {@code firing} of its barrels as it is laid now (a shot out of each muzzle, fleet/FleetShot, with her deck's
     * way, the boom heard far, smoke at the muzzles; a gunner's Ryou and Conqueror's Haki throw the Conqueror's lightning out of each,
     * POINT ONE): {@code gunner} null for the sea's own gun crews (5.3.9).
     */
    private void volley(ServerLevel level, int g, int firing, ServerPlayer gunner) {
        this.firedAt = level.m_46467_();
        ShipType.Gun gun = this.type.guns.get(g);
        double alpha = Math.toRadians(this.gunYaw[g]);
        double beta = Math.toRadians(this.gunPitch[g]);
        double[] pos = new double[3];
        double[] dir = new double[3];
        double[] w = new double[3];
        double[] d = new double[3];
        double[] s = new double[3];
        Frame ahead = new Frame();
        this.motion.advance(this.frame, ahead);
        double[][] places = new double[gun.muzzles().size()][];
        for (int i = 0; i < places.length; i++) {
            GunAim.muzzle(this.type, gun, gun.muzzles().get(i), alpha, beta, 0.0, pos, dir);
            places[i] = pos.clone();
        }
        int[] order = Gunnery.order(places);
        for (int k = 0; k < firing; k++) {
            String muzzle = gun.muzzles().get(order[k]);
            GunAim.muzzle(this.type, gun, muzzle, alpha, beta, 0.0, pos, dir);
            this.frame.toWorld(pos[0], pos[1], pos[2], w);
            this.frame.vecToWorld(dir[0], dir[1], dir[2], d);
            Aboard.deckVelocity(this.frame, ahead, w[0], w[1], w[2], s, pos);
            FleetShot shot = new FleetShot(com.hexhaki.piece.PieceEntities.FLEET_SHOT.get(), level);
            shot.launch(gunner, this, w[0], w[1], w[2], d[0] * SHOT_SPEED + pos[0], d[1] * SHOT_SPEED, d[2] * SHOT_SPEED + pos[2]);
            if (gunner == null && !this.natural) {
                shot.crewed(this.owner);
            }
            if (this.sent()) {
                shot.spares();
            }
            level.m_7967_(shot);
            FleetSounds.cannon(level, w[0], w[1], w[2]);
            FleetSounds.smoke(level, w[0], w[1], w[2], d[0], d[1], d[2]);
            if (gunner != null) {
                com.hexhaki.piece.server.ConquerorAura.mixed(gunner, new Vec3(w[0], w[1], w[2]), 1.4, 5, -0.5);
            }
        }
        this.gunReload[g] = RELOAD;
        this.shots.add(g);
    }

    // ------------------------------------------------------------------------------------------------------------ the client

    /**
     * The client's tick (client/fleet/FleetClient, at the tick's start): her clock runs on and she is put where it says; her helm, guns
     * and sails eased toward what was told.
     */
    /** 5.1.4: her wake's least way (blocks a tick) and the way at which her bow throws spray. */
    static final double WAKE_FROM = 0.03;
    static final double SPRAY_FROM = 0.16;

    /**
     * 5.1.4 (water astern as she sails: bubbles and splashes): her wake on
     * this client as she makes way: foam on the surface astern across her stern (Minecraft's fishing wake), bubbles just under it and
     * droplets thrown up, more the faster she goes; under way fast, spray off both bows. Her frame's waterline (y 0) is the sea's surface.
     */
    void wake() {
        double way = Math.abs(this.speedShown);
        if (way < WAKE_FROM || this.sinkTicks > 0 || this.wreck || this.hull == null) {
            return;
        }
        net.minecraft.util.RandomSource r = this.m_9236_().m_213780_();
        ShipType t = this.type;
        double[] w = new double[3];
        // astern (going astern, her bow is where the wake is)
        double z = this.speedShown >= 0.0 ? t.maxZ - 0.4 : t.minZ + 0.4;
        double half = Math.max(0.4, t.halfWidth(z, 0.0));
        int n = 1 + (int) Math.min(4.0, way * 12.0);
        for (int i = 0; i < n; i++) {
            double x = (r.m_188500_() * 2.0 - 1.0) * half * 0.9;
            this.frame.toWorld(x, 0.05, z + r.m_188500_() * 0.6, w);
            this.m_9236_().m_7106_(ParticleTypes.f_123816_, w[0], w[1], w[2], 0.0, 0.0, 0.0);
            this.frame.toWorld(x, -0.35, z, w);
            this.m_9236_().m_7106_(ParticleTypes.f_123795_, w[0], w[1], w[2], 0.0, 0.04, 0.0);
            if (r.m_188501_() < 0.5) {
                this.frame.toWorld(x, 0.1, z, w);
                this.m_9236_().m_7106_(ParticleTypes.f_123769_, w[0], w[1], w[2], 0.0, 0.1, 0.0);
            }
        }
        // spray off her bows
        if (way >= SPRAY_FROM) {
            double bz = this.speedShown >= 0.0 ? t.minZ + 1.2 : t.maxZ - 1.2;
            double bh = Math.max(0.3, t.halfWidth(bz, 0.0));
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 2; i++) {
                    this.frame.toWorld(side * (bh + 0.1), 0.1, bz + r.m_188500_(), w);
                    this.m_9236_().m_7106_(ParticleTypes.f_123769_, w[0], w[1], w[2], 0.0, 0.15, 0.0);
                }
            }
        }
    }

    /** 5.8.2: her type before this client tick's (her outfit as the server sent it may refit her): client/fleet/FleetClient.settleLocal. */
    public ShipType typeBefore;

    public void clientTick() {
        this.typeBefore = this.type;
        // 5.0.4: her outfit as the server last sent it (OUTFIT): her type refitted when it changes
        CompoundTag shown = this.f_19804_.m_135370_(OUTFIT);
        if (shown != this.outfitShown) {
            this.outfitShown = shown;
            if (shown.m_128441_("rig")) {
                this.outfit(shown);
            }
        }
        String fits = this.f_19804_.m_135370_(ANCIENTS);
        if (!fits.equals(this.ancientsShown)) {
            this.ancientsShown = fits;
            this.ancients.clear();
            this.ancients.putAll(com.hexhaki.piece.ancient.AncientFit.unpack(fits));
        }
        if (!this.ready() || !this.playback.advance()) {
            return;
        }
        this.before.set(this.frame);
        double t = this.playback.clock;
        this.playback.frame(t, this.frame);
        Frame.unwind(this.before, this.frame); // 5.8.1: first seen, her entity's heading (one turn at most) onto the server's: never a spin
        this.m_6034_(this.frame.x, this.frame.y, this.frame.z);
        this.m_146922_(this.yawDegrees());
        FleetPlayback.State st = this.playback.at(t);
        if (st == null) {
            return;
        }
        System.arraycopy(st.stations(), 0, this.stationRider, 0, Math.min(st.stations().length, this.stationRider.length));
        this.motion.sails = st.sails();
        this.motion.anchored = st.anchored();
        this.speedShown = st.speed();
        this.sailShownO = this.sailShown;
        this.anchorShownO = this.anchorShown;
        this.rudderShownO = this.rudderShown;
        float sailTo = st.sails() > 0 ? 1.0F : 0.0F;
        this.sailShown += Math.max(-1.0F / 54.0F, Math.min(1.0F / 54.0F, sailTo - this.sailShown));
        float anchorTo = st.anchored() ? 1.0F : 0.0F;
        this.anchorShown += Math.max(-1.0F / 60.0F, Math.min(1.0F / 60.0F, anchorTo - this.anchorShown));
        this.rudderShown = st.rudder();
        for (int g = 0; g < this.gunYaw.length; g++) {
            this.gunYawO[g] = this.gunYaw[g];
            this.gunPitchO[g] = this.gunPitch[g];
            if (g < st.gunYaw().length) {
                this.gunYaw[g] = st.gunYaw()[g];
                this.gunPitch[g] = st.gunPitch()[g];
            }
        }
        this.health = st.hull() * this.maxHealth;
        this.sinkTicks = st.sinking() > 0 ? st.sinking() + (int) Math.max(0.0, Math.floor(t) - st.tick()) : 0;
        this.wake();
        if (this.playback.hits(t - 1.0, t) > 0) {
            this.hurtAt = this.age;
        }
        for (int g : this.playback.shots(t - 1.0, t)) {
            if (g >= 0 && g < this.gunFiredAt.length) {
                this.gunFiredAt[g] = this.age;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Minecraft's

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(OUTFIT, new CompoundTag()); // 5.0.4: her outfit (outfitTag), set on the server
        this.f_19804_.m_135372_(ANCIENTS, "");
        this.f_19804_.m_135372_(CHART, new CompoundTag()); // 5.2.1: her chart's inks (chartTick), set on the server
        this.f_19804_.m_135372_(GANGWAY, new CompoundTag());
        this.f_19804_.m_135372_(DOORS, "");
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < SEEN * SEEN;
    }

    /** Minecraft's own position updates are not used: she is played from her own states (network/S2CFleet). */
    @Override
    public void m_6453_(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
    }

    @Override
    public boolean m_6087_() {
        return false;
    }

    @Override
    public boolean m_5829_() {
        return false;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    public boolean m_6469_(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public AABB m_6921_() {
        return this.box(this.frame, 1.0 + this.gangwayReach());
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        tag.m_128347_("fleet_yaw", this.frame.yaw);
        tag.m_128405_("fleet_sails", this.motion.sails);
        tag.m_128379_("fleet_anchored", this.motion.anchored);
        tag.m_128347_("fleet_speed", this.motion.speed);
        tag.m_128350_("fleet_health", this.health);
        tag.m_128350_("fleet_hull", this.maxHealth);
        tag.m_128405_("fleet_sinking", this.sinkTicks);
        tag.m_128347_("fleet_sink_from", this.sinkFromY);
        tag.m_128379_("fleet_wreck", this.wreck);
        tag.m_128365_("fleet_outfit", this.outfitTag());
        if (this.natural) {
            // 5.3.8: the sea's own ship's crew (to come, and aboard)
            tag.m_128405_("fleet_crew_wanted", this.crewWanted);
            StringBuilder ids = new StringBuilder();
            for (java.util.UUID id : this.crew) {
                ids.append(ids.length() == 0 ? "" : ",").append(id);
            }
            tag.m_128359_("fleet_crew", ids.toString());
        }
        CompoundTag boxes = new CompoundTag();
        for (java.util.Map.Entry<String, Locker> e : this.chests.entrySet()) {
            boxes.m_128365_(e.getKey(), saveBox(e.getValue()));
        }
        tag.m_128365_("fleet_chests", boxes);
        CompoundTag worn = new CompoundTag();
        for (java.util.Map.Entry<String, Locker> e : this.outfits.entrySet()) {
            worn.m_128365_(e.getKey(), saveBox(e.getValue()));
        }
        tag.m_128365_("fleet_outfits", worn);
        // 5.1.5: her stoves and brewing tables, and what is kept for her owner
        CompoundTag fires = new CompoundTag();
        for (java.util.Map.Entry<String, Stove> e : this.stoves.entrySet()) {
            fires.m_128365_(e.getKey(), e.getValue().save());
        }
        tag.m_128365_("fleet_stoves", fires);
        CompoundTag brews = new CompoundTag();
        for (java.util.Map.Entry<String, Still> e : this.stills.entrySet()) {
            brews.m_128365_(e.getKey(), e.getValue().save());
        }
        tag.m_128365_("fleet_stills", brews);
        // 5.1.8: what is loaded in her guns, by the gun's socket
        CompoundTag loads = new CompoundTag();
        for (int g = 0; g < this.type.guns.size(); g++) {
            if (this.gunLoad[g] > 0) {
                loads.m_128405_(Gunnery.key(this.type.guns.get(g)), this.gunLoad[g]);
            }
        }
        tag.m_128365_("fleet_gun_loads", loads);
        tag.m_128359_("fleet_ancients", com.hexhaki.piece.ancient.AncientFit.pack(this.ancients));
        java.util.List<net.minecraft.world.item.ItemStack> back = new ArrayList<>(this.recovered);
        this.picked.values().forEach(back::addAll); // (whoever carries it now may not be there when she is loaded again)
        if (!back.isEmpty()) {
            net.minecraft.world.SimpleContainer kept = new net.minecraft.world.SimpleContainer(back.size());
            for (int i = 0; i < back.size(); i++) {
                kept.m_6836_(i, back.get(i));
            }
            tag.m_128365_("fleet_recovered", saveBox(kept));
            tag.m_128405_("fleet_recovered_n", back.size());
        }
        tag.m_128365_("fleet_chart", chartTag(this.chart)); // 5.2.1
    }

    /**
     * She again, not in the world yet: all that is saved of her, under her own id (server/Voyage: she is taken far off as a save and a load
     * would take her). Null if she cannot be made.
     */
    public FleetShip again(ServerLevel level) {
        net.minecraftforge.registries.RegistryObject<EntityType<FleetShip>> kind = com.hexhaki.piece.PieceEntities.FLEET.get(this.type.bare.id);
        FleetShip next = kind == null ? null : kind.get().m_20615_(level);
        if (next == null) {
            return null;
        }
        CompoundTag tag = new CompoundTag();
        this.m_7380_(tag);
        next.m_7378_(tag);
        next.m_20084_(this.m_20148_());
        return next;
    }

    /** 5.2.1: her journey as saved (and carried across a trade-up): her track, its lines' starts, her land and its kinds. */
    public static CompoundTag chartTag(Chart chart) {
        CompoundTag t = new CompoundTag();
        t.m_128385_("track", chart.track());
        t.m_128385_("starts", chart.lineStarts());
        t.m_128385_("land", chart.landCells());
        byte[] kinds = chart.landKinds();
        t.m_128385_("kinds", Chart.pack(kinds));
        t.m_128405_("kinds_n", kinds.length);
        return t;
    }

    /** 5.2.1: her journey read back from {@link #chartTag}. */
    public static void loadChart(Chart chart, CompoundTag t) {
        int n = Math.max(0, Math.min(Chart.MOST_CELLS, t.m_128451_("kinds_n")));
        chart.load(t.m_128465_("track"), t.m_128465_("starts"), t.m_128465_("land"), Chart.unpack(t.m_128465_("kinds"), n));
    }

    /** 5.1.5: a container's things as a tag (Minecraft's own form: ContainerHelper), and back. */
    static CompoundTag saveBox(net.minecraft.world.SimpleContainer box) {
        net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> items =
            net.minecraft.core.NonNullList.m_122780_(box.m_6643_(), net.minecraft.world.item.ItemStack.f_41583_);
        java.util.List<net.minecraft.world.item.ItemStack> list = items;
        for (int i = 0; i < list.size(); i++) {
            list.set(i, box.m_8020_(i));
        }
        return net.minecraft.world.ContainerHelper.m_18973_(new CompoundTag(), items);
    }

    static void loadBox(CompoundTag tag, net.minecraft.world.SimpleContainer box) {
        net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> items =
            net.minecraft.core.NonNullList.m_122780_(box.m_6643_(), net.minecraft.world.item.ItemStack.f_41583_);
        net.minecraft.world.ContainerHelper.m_18980_(tag, items);
        java.util.List<net.minecraft.world.item.ItemStack> list = items;
        for (int i = 0; i < list.size(); i++) {
            box.m_6836_(i, list.get(i));
        }
    }

    /**
     * Her damage as saved, as a share of her whole hull: of the strength she was saved with ("fleet_hull"), or, from a world saved before
     * it was kept, of the strength her kind had then (ShipTypes.strengthBefore), so a stronger hull never loads as a broken one.
     */
    private float savedHealth(CompoundTag tag) {
        if (!tag.m_128441_("fleet_health")) {
            return this.maxHealth;
        }
        float whole = tag.m_128441_("fleet_hull") ? tag.m_128457_("fleet_hull") : this.maxHealth * ShipTypes.strengthBefore(this.type);
        return whole > 0.0F ? this.maxHealth * Math.max(0.0F, Math.min(1.0F, tag.m_128457_("fleet_health") / whole)) : this.maxHealth;
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.motion.sails = Math.max(ShipMotion.SAILS_MIN, Math.min(ShipMotion.SAILS_MAX, tag.m_128451_("fleet_sails")));
        this.motion.anchored = !tag.m_128441_("fleet_anchored") || tag.m_128471_("fleet_anchored");
        this.motion.speed = Math.max(-0.5, Math.min(0.5, tag.m_128459_("fleet_speed")));
        this.health = this.savedHealth(tag);
        this.sinkTicks = Math.max(0, tag.m_128451_("fleet_sinking"));
        this.sinkFromY = tag.m_128441_("fleet_sink_from") ? tag.m_128459_("fleet_sink_from") : this.m_20186_();
        this.wreck = tag.m_128471_("fleet_wreck");
        CompoundTag outfit = tag.m_128469_("fleet_outfit");
        if (tag.m_128441_("fleet_outfit")) {
            this.outfit(outfit);
            // 5.5.4: her damage as saved, against her hull shell's strength
            this.health = this.savedHealth(tag);
        }
        // 5.3.8: the sea's own ship's crew
        this.crewWanted = Math.max(0, Math.min(32, tag.m_128451_("fleet_crew_wanted")));
        this.crew.clear();
        for (String id : tag.m_128461_("fleet_crew").split(",")) {
            try {
                if (!id.isEmpty()) {
                    this.crew.add(java.util.UUID.fromString(id));
                }
            } catch (IllegalArgumentException bad) {
                // not one
            }
        }
        this.chests.clear();
        CompoundTag boxes = tag.m_128469_("fleet_chests");
        for (String socket : this.installed) {
            net.minecraft.world.SimpleContainer box = this.chest(socket);
            if (box != null && boxes.m_128441_(socket)) {
                loadBox(boxes.m_128469_(socket), box);
            }
        }
        this.outfits.clear();
        // 5.1.5: her furniture's things, her stoves' fires and brews, what is kept for her owner
        for (String socket : this.furniture.keySet()) {
            Locker worn = tag.m_128469_("fleet_outfits").m_128441_(socket) ? this.outfit(socket) : null;
            if (worn != null) {
                loadBox(tag.m_128469_("fleet_outfits").m_128469_(socket), worn);
            }
            Locker box = this.locker(socket);
            if (box != null && boxes.m_128441_(socket)) {
                loadBox(boxes.m_128469_(socket), box);
            }
            Stove st = this.stove(socket);
            if (st != null && tag.m_128469_("fleet_stoves").m_128441_(socket)) {
                st.load(tag.m_128469_("fleet_stoves").m_128469_(socket));
                if (st.lit()) {
                    this.lit.add(socket);
                }
            }
            Still still = this.still(socket);
            if (still != null && tag.m_128469_("fleet_stills").m_128441_(socket)) {
                still.load(tag.m_128469_("fleet_stills").m_128469_(socket));
            }
        }
        this.recovered.clear();
        int kept = Math.max(0, Math.min(4096, tag.m_128451_("fleet_recovered_n")));
        if (kept > 0) {
            net.minecraft.world.SimpleContainer box = new net.minecraft.world.SimpleContainer(kept);
            loadBox(tag.m_128469_("fleet_recovered"), box);
            for (int i = 0; i < kept; i++) {
                if (!box.m_8020_(i).m_41619_()) {
                    this.recovered.add(box.m_8020_(i));
                }
            }
        }
        CompoundTag loads = tag.m_128469_("fleet_gun_loads");
        for (int g = 0; g < this.type.guns.size(); g++) {
            ShipType.Gun gun = this.type.guns.get(g);
            this.gunLoad[g] = Math.max(0, Math.min(Gunnery.capacity(gun), loads.m_128451_(Gunnery.key(gun))));
        }
        this.ancients.clear();
        this.ancients.putAll(com.hexhaki.piece.ancient.AncientFit.unpack(tag.m_128461_("fleet_ancients")));
        this.tellAncients();
        if (tag.m_128441_("fleet_chart")) {
            loadChart(this.chart, tag.m_128469_("fleet_chart")); // 5.2.1
            this.chartChanged = true;
        }
        double yaw = tag.m_128441_("fleet_yaw") ? tag.m_128459_("fleet_yaw") : Math.toRadians(this.m_146908_());
        place(this.m_20185_(), this.m_20186_(), this.m_20189_(), yaw);
    }

    // ------------------------------------------------------------------------------------------------------------ GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: her clips are laid on her bones by hand from her state (client/fleet/FleetModel, fleet/ShipClips)
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        if (this.cache == null) {
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }
        return this.cache;
    }

    @Override
    public double getTick(Object object) {
        // with the frame's share of a tick: GeckoLib lays her bones again only when this changes (her guns and helm move every frame)
        return this.f_19797_ + this.renderPartial;
    }
}
