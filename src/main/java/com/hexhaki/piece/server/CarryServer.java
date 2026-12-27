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

import com.hexhaki.data.HakiData;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.cosy.CarryLines;
import com.hexhaki.piece.cosy.CarryScene;
import com.hexhaki.piece.family.ChildLines;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.network.C2SCarry;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CCarry;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The player's partner carried in the arms: sneak and right click sweeps them up, every time, wherever they are (standing, sitting, in bed),
 * and sets them down again. The player walks, runs and jumps meanwhile, a little slower, but their hands are full: nothing is hit, dug, used or
 * thrown, and every power is off ({@link Powers}; {@link #carrying} for its keys) but the Conqueror's Haki, its gust and its release, which take
 * no hands ({@link #wills}): whoever they hold presses close while it gathers and has something to say of it ({@link #willed}). A right click at nothing in particular gets a kiss on the
 * cheek, one at a bed takes a spouse there (server/CosyServer). It ends by itself when either is hurt, and when the player swims under,
 * glides, rides, sleeps or goes to another world. Where they are is the player's own place, kept tick for tick; how the two of them look is
 * drawn by client/cosy/CarryFx (S2CCarry).
 *
 * <p>A player's own baby or toddler is picked up and held the same way, sitting on their arm (cosy/CradleScene): a right click rocks it, one
 * at a bed tucks it in there to sleep. It weighs next to nothing.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CarryServer {
    /** Everyone near is told how it stands at least so often (ticks). */
    static final int KEYFRAME = 20;
    /** Between two words out of nowhere (ticks, at least and up to as much again); after any word, before the next that can wait. */
    static final int IDLE = 1100;
    static final int QUIET = 160;
    /** From one kiss to the next (ticks). */
    static final int BETWEEN = CarryScene.KISS + 14;
    /** So long until being carried, or a kiss of it, means as much to them again (ticks). */
    static final int MEANS = 20 * 90;
    /** Running so long, they have something to say about it (ticks); so far down, too (blocks). */
    static final int RUN = 50;
    static final float FALL = 3.5F;
    /** The Conqueror's Haki gathering so long is more than a tap of it (ticks); after a word of it, the next only so much later. */
    static final int GATHER = 12;
    static final int WORDS_APART = 500;
    /** So long after somebody is picked up the player hears that their Conqueror's Haki still answers (ticks). */
    static final int HINT = 150;
    /** How much deeper the ground may be where they are set down (blocks). */
    static final double STEP = 1.3;
    /** How much slower they walk with somebody in their arms (a share of their pace). */
    static final double SLOWER = 0.28;
    static final double SLOWER_LITTLE = 0.08;
    private static final UUID WEIGHT = UUID.fromString("6b0b2f0e-5b1b-4c8c-9a55-2f1d7c1e4a90");
    /** What the first time each day is worth to them (their trust). */
    static final int REGARD = 3;
    /** In a player's own data while their powers are held off: put right at their next login if the game stopped in the middle of it. */
    private static final String HELD = "HexPieceCarries";
    private static final String DAY = "Carried";
    private static final String CHARGING = "conquerorCharging";

    /** One of them in the other's arms. */
    static final class Carry {
        final UUID player;
        final UUID partner;
        final int npc;
        final int seed;
        final long began;
        /** Whether it is the player's little one. */
        final boolean little;
        long gone = -1;
        long kissed = -1000;
        long told;
        long spoke;
        long idle;
        int run;
        boolean ran;
        boolean fell;
        /** What the player's Conqueror's Haki is doing (CarryScene.CALM, GATHERS, GUST, BURST), since when, and when it was last spoken of. */
        int will = CarryScene.CALM;
        long willSince;
        long awed = -100_000;
        /** What is said of it once it has sunk in, and when (-1: nothing). */
        String says;
        long saysAt = -1;

        Carry(UUID player, LivingEntity npc, long now) {
            this.player = player;
            this.partner = npc.m_20148_();
            this.npc = npc.m_19879_();
            this.seed = this.partner.hashCode();
            this.began = now;
            this.little = npc instanceof Child;
            this.spoke = now;
            this.idle = now + IDLE;
        }
    }

    private static final Map<UUID, Carry> CARRIES = WorldMemory.of(new HashMap<>());
    /** Those carried, each with the same. */
    private static final Map<UUID, Carry> CARRIED = WorldMemory.of(new HashMap<>());
    /** The players whose arms are full, for any thread to ask. */
    private static final Set<UUID> FULL = WorldMemory.of(ConcurrentHashMap.newKeySet());
    /** When it last meant something to each partner: being carried, a kiss of it. */
    private static final Map<UUID, Long> MEANT = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> KISSED = WorldMemory.of(new HashMap<>());

    private CarryServer() {
    }

    /** Whether {@code player} has somebody in their arms: none of their powers' keys is heard (network/PieceNetwork.power). */
    public static boolean carrying(Player player) {
        return player != null && FULL.contains(player.m_20148_());
    }

    /** Whether {@code player}, somebody in their arms, has their Conqueror's Haki at hand: only what was on before, or was switched on since. */
    public static boolean wills(Player player) {
        return carrying(player) && player.getPersistentData().m_128471_(HELD);
    }

    /** R held with somebody in the arms: the Conqueror's Haki answers or it does not, and so do the powers once they are set down. */
    public static void powers(ServerPlayer player, boolean off) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null || off != wills(player)) {
            return;
        }
        if (off) {
            player.getPersistentData().m_128473_(HELD);
            calms(player);
        } else {
            player.getPersistentData().m_128379_(HELD, true);
        }
        tell(c, player, player.m_9236_().m_46467_());
    }

    /** A charge under way let go of without a release. */
    private static void calms(ServerPlayer player) {
        if (HakiData.flag(player, CHARGING)) {
            HakiData.flag(player, CHARGING, false);
            HakiData.integer(player, "conquerorCharge", 0);
            HakiData.integer(player, "conquerorChargeTicks", 0);
            HakiServerController.sync(player);
        }
    }

    /** Whether {@code npc} is in a player's arms: nothing else moves it. */
    public static boolean carried(LivingEntity npc) {
        return !CARRIED.isEmpty() && CARRIED.containsKey(npc.m_20148_());
    }

    /** First in each tick of its brain: true while it is carried; one that was let go of without a word of it (another world) is itself again. */
    static boolean drives(LivingEntity npc, long now) {
        if (carried(npc)) {
            return true;
        }
        if (shown(npc) == Gesture.CARRIED) {
            RomanceActs.gesture(npc, Gesture.NONE, now);
        }
        return false;
    }

    private static Gesture shown(LivingEntity npc) {
        return npc instanceof SeaFighter fighter ? fighter.gesture() : npc instanceof Civilian civilian ? civilian.gesture() : Gesture.NONE;
    }

    // ------------------------------------------------------------------------------------------------------ up, and down again

    /** {@code player} uses {@code npc}: sneaking, their partner is picked up; false for anyone else, or if they do not sneak. */
    static boolean asks(ServerPlayer player, LivingEntity npc) {
        if (npc instanceof Child child) {
            if (!player.m_6144_() || !child.age().carried() || !child.parent().equals(player.m_20148_().toString())) {
                return false;
            }
            if (!carrying(player)) {
                start(player, child);
            }
            return true;
        }
        if (!player.m_6144_() || !(npc instanceof SeaFighter) && !(npc instanceof Civilian) || FamilyServer.stage(player, npc) < FamilyServer.PARTNER) {
            return false;
        }
        if (carrying(player)) {
            return true;
        }
        if (!start(player, npc)) {
            Bubbles.say(npc, line(npc, player, "notnow"));
        }
        return true;
    }

    /** The player's arms or body are taken by something else. */
    static boolean taken(ServerPlayer player) {
        return engaged(player) || CosyServer.abed(player);
    }

    /** ... by anything but a scene for the two of them (server/CosyServer). */
    static boolean engaged(ServerPlayer player) {
        return player.m_20159_() || player.m_5803_() || player.m_21255_() || player.m_6069_() || player.m_204029_(FluidTags.f_13131_) || player.m_5833_()
            || player.f_20916_ > 0 || HakiFalls.down(player) || ConquerorClash.busy(player) || RomanceActs.busy(player) || Rage.grieving(player) || NikaAwakening.on(player);
    }

    /** {@code player} sweeps {@code npc} up; false if it cannot be now. */
    public static boolean start(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Mob mob) || !(player.m_9236_() instanceof ServerLevel level) || !npc.m_6084_() || carrying(player) || carried(npc) || taken(player)
            || RomanceActs.held(player) || DanceServer.dancing(player) || DanceServer.dances(npc)
            || StareServer.staring(player) || DuoServer.busy(player) || StareServer.stares(npc) || DuoServer.with(npc) || CosyServer.lies(npc) || npc.f_20916_ > 0 || npc instanceof SeaFighter fighter && fighter.fighting()
            || Transformed.zoan(player)) {
            return false;
        }
        long now = level.m_46467_();
        // up from wherever they are: a bed, a seat, a towel, on the way to the player for a kiss
        FleetShip ship = Decks.aboard(mob);
        if (ship != null) {
            FleetServer.rises(mob, ship);
        }
        if (mob.m_5803_()) {
            mob.m_5796_();
        }
        mob.m_8127_();
        Bedtime.ends(npc);
        RomanceActs.end(npc, player, now);
        Carry c = new Carry(player.m_20148_(), npc, now);
        CARRIES.put(c.player, c);
        CARRIED.put(c.partner, c);
        FULL.add(c.player);
        if (!Powers.off(player)) {
            player.getPersistentData().m_128379_(HELD, true);
            Powers.set(player, true);
        }
        AttributeInstance pace = player.m_21051_(Attributes.f_22279_);
        if (pace != null && pace.m_22111_(WEIGHT) == null) {
            pace.m_22118_(new AttributeModifier(WEIGHT, "HexPiece carrying", c.little ? -SLOWER_LITTLE : -SLOWER, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        player.setForcedPose(Pose.STANDING); // (the sneak key only slows them: nobody crouches with somebody in their arms)
        RomanceActs.gesture(npc, Gesture.CARRIED, now);
        tell(c, player, now);
        Bubbles.say(npc, line(npc, player, "up"));
        if (c.little) {
            ((Child) npc).nap(-1L);
            LongingServer.teach(player, "cradle", "Right click to rock your little one, or at a bed to tuck them in. Sneak and right click to set them down.");
            return true;
        }
        means(MEANT, c, player, npc, Longing.Ask.HUG.eases, now);
        CompoundTag mine = FamilyServer.family(player);
        long day = SeaTalkServer.day(player);
        if (!mine.m_128441_(DAY) || mine.m_128454_(DAY) != day) {
            mine.m_128356_(DAY, day);
            Hearts.regard(player, npc, REGARD);
        }
        LongingServer.teach(player, "carry", "Right click for a kiss, sneak and right click to set them down.");
        return true;
    }

    /** It eases their longing, once in a while. */
    private static void means(Map<UUID, Long> last, Carry c, ServerPlayer player, LivingEntity npc, int by, long now) {
        Long at = last.get(c.partner);
        if (at == null || now - at >= MEANS) {
            last.put(c.partner, now);
            LongingServer.eases(player, npc, by);
        }
    }

    /** Over, however it came to be: the arms and the powers the player's own again, the partner on their feet where they are. */
    private static void end(Carry c, ServerPlayer player, LivingEntity npc) {
        CARRIES.remove(c.player, c);
        CARRIED.remove(c.partner, c);
        FULL.remove(c.player);
        if (npc != null && shown(npc) == Gesture.CARRIED) {
            RomanceActs.gesture(npc, Gesture.NONE, npc.m_9236_().m_46467_());
        }
        if (player != null) {
            free(player); // (before the word of it: with their powers off and nobody in the arms a held key would be let go of)
            PieceNetwork.around(player, S2CCarry.over(player.m_19879_(), c.npc));
            player.setForcedPose(null);
            AttributeInstance pace = player.m_21051_(Attributes.f_22279_);
            if (pace != null) {
                pace.m_22120_(WEIGHT);
            }
            if (HakiData.flag(player, CHARGING)) {
                ConquerorRelease.animate(player, com.hexhaki.piece.haki.WillClips.CHARGE, 6); // it goes on gathering, with both hands free
            }
        }
    }

    /** The powers it held off given back. */
    private static void free(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.m_128471_(HELD)) {
            data.m_128473_(HELD);
            Powers.back(player);
        }
    }

    /** Onto the ground in front of {@code player}, as far as there is room and ground there; else at their own feet. */
    static void place(ServerPlayer player, Mob mob) {
        place(player, mob, false);
    }

    /** ... or {@code behind} them. */
    static void place(ServerPlayer player, Mob mob, boolean behind) {
        double a = Math.toRadians(player.m_146908_() + (behind ? 180.0F : 0.0F));
        Vec3 own = player.m_20182_();
        mob.m_6034_(own.f_82479_, own.f_82480_, own.f_82481_);
        mob.m_6478_(MoverType.SELF, new Vec3(-Math.sin(a) * CarryScene.BEFORE, 0.0, Math.cos(a) * CarryScene.BEFORE));
        Vec3 there = mob.m_20182_();
        mob.m_6478_(MoverType.SELF, new Vec3(0.0, -STEP, 0.0));
        if (mob.m_20186_() < there.f_82480_ - STEP + 0.01) {
            mob.m_6034_(own.f_82479_, own.f_82480_, own.f_82481_); // nothing to stand on there
        }
        face(mob, player.m_146908_() + (behind ? 0.0F : 180.0F));
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
    }

    private static void face(Mob mob, float yaw) {
        mob.m_146922_(yaw);
        mob.f_20883_ = yaw;
        mob.f_20885_ = yaw;
    }

    // ------------------------------------------------------------------------------------------------------ meanwhile

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || CARRIES.isEmpty() || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null) {
            return;
        }
        Mob mob = level.m_6815_(c.npc) instanceof Mob body && body.m_20148_().equals(c.partner) ? body : null;
        if (mob == null || !mob.m_6084_() || !player.m_6084_()) {
            end(c, player, mob);
            return;
        }
        long now = level.m_46467_();
        if (c.gone >= 0) {
            // on the way down: they are where they will stand already, the eye sees them get there
            mob.m_21573_().m_26573_();
            mob.m_20334_(0.0, Math.min(0.0, mob.m_20184_().f_82480_), 0.0);
            if (now - c.gone >= CarryScene.DOWN || taken(player) || mob.f_20916_ > 0 || HakiFalls.down(mob)) {
                end(c, player, mob);
            }
            return;
        }
        if (taken(player) || mob.f_20916_ > 0 || HakiFalls.down(mob)) {
            place(player, mob);
            end(c, player, mob);
            return;
        }
        mob.m_21573_().m_26573_();
        mob.m_6034_(player.m_20185_(), player.m_20186_(), player.m_20189_());
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        face(mob, player.m_146908_());
        if ((now - c.began) % (Gesture.CARRIED.ticks / 2) == 0) {
            RomanceActs.gesture(mob, Gesture.CARRIED, now); // (it never runs out)
        }
        if (now - c.began == HINT && wills(player) && HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.CONQUEROR)) {
            LongingServer.teach(player, "carryhaki", "Your Conqueror's Haki needs no hands: tap or hold its key to keep them safe.");
        }
        gathers(c, player, mob, now);
        speaks(c, player, mob, now);
        if (now - c.told >= KEYFRAME) {
            tell(c, player, now);
        }
    }

    /** The player's Conqueror's Haki as whoever is in their arms feels it: held longer than a tap, it gathers; let out, it is over after a while. */
    private static void gathers(Carry c, ServerPlayer player, Mob mob, long now) {
        boolean charging = HakiData.flag(player, CHARGING);
        int will = c.will;
        if (charging && HakiData.integer(player, "conquerorChargeTicks") >= GATHER) {
            will = CarryScene.GATHERS;
        } else if (!charging && (will == CarryScene.GATHERS || will != CarryScene.CALM && now - c.willSince >= CarryScene.AFTER)) {
            will = CarryScene.CALM;
        }
        if (will != c.will) {
            wills(c, player, will, now);
            if (will == CarryScene.GATHERS && now - c.awed > WORDS_APART) {
                c.says = "gather";
                c.saysAt = now + 6;
            }
        }
        if (c.saysAt >= 0 && now >= c.saysAt) {
            if (now - c.saysAt > QUIET) {
                c.saysAt = -1;
            } else if (Minds.take(MindBudget.Cost.VOICE, now)) {
                c.saysAt = -1;
                c.spoke = now;
                c.idle = now + IDLE + mob.m_217043_().m_188503_(IDLE);
                Bubbles.say(mob, line(mob, player, c.says));
            }
        }
    }

    private static void wills(Carry c, ServerPlayer player, int will, long now) {
        c.will = will;
        c.willSince = now;
        tell(c, player, now);
    }

    /** {@code player}'s Conqueror's Haki goes out over {@code radius} ({@code tapped}: its gust) with somebody in their arms (server/ConquerorRelease). */
    static void willed(ServerPlayer player, double radius, boolean tapped) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null || c.gone >= 0 || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        wills(c, player, tapped ? CarryScene.GUST : CarryScene.BURST, now);
        c.saysAt = -1;
        if (now - c.awed <= WORDS_APART) {
            return; // (one word of it is enough for a while)
        }
        c.awed = now;
        c.says = tapped ? "gust" : ConquerorRelease.taken(player, level, radius).stream().anyMatch(CarryServer::threat) ? "felled" : "burst";
        c.saysAt = now + (tapped ? 26 : 44);
    }

    /** Whether {@code body} on the ground is worth a word: a fighter, a monster, another player; not somebody's cow. */
    private static boolean threat(LivingEntity body) {
        return body instanceof SeaFighter || body instanceof Player || body instanceof net.minecraft.world.entity.monster.Enemy;
    }

    /** Whoever is in {@code player}'s arms on their feet behind them, at once: a clash of wills begins (server/ConquerorClash). */
    static void shelters(ServerPlayer player) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c != null) {
            Mob mob = player.m_9236_().m_6815_(c.npc) instanceof Mob body && body.m_6084_() ? body : null;
            if (mob != null) {
                place(player, mob, true);
            }
            end(c, player, mob);
        }
    }

    /** A word of the running, of a long way down, or out of nowhere, now and then. */
    private static void speaks(Carry c, ServerPlayer player, Mob mob, long now) {
        c.run = player.m_20142_() ? c.run + 1 : 0;
        String word = null;
        if (!c.fell && player.f_19789_ > FALL) {
            c.fell = true;
            word = "fall";
        } else if (now - c.spoke <= QUIET) {
            return;
        } else if (!c.ran && c.run > RUN) {
            c.ran = true;
            word = "run";
        } else if (now >= c.idle) {
            word = "idle";
        }
        if (word != null) {
            c.spoke = now;
            c.idle = now + IDLE + mob.m_217043_().m_188503_(IDLE);
            Bubbles.say(mob, line(mob, player, word));
        }
    }

    private static void tell(Carry c, ServerPlayer player, long now) {
        c.told = now;
        PieceNetwork.around(player, new S2CCarry(player.m_19879_(), c.npc, true, (int) (now - c.began), c.gone < 0 ? -1 : (int) (now - c.gone),
            now - c.kissed < CarryScene.KISS ? (int) (now - c.kissed) : -1, c.seed, c.will, (int) Math.min(100_000, now - c.willSince), wills(player)));
    }

    static String line(LivingEntity npc, ServerPlayer player, String word) {
        if (npc instanceof Child child) {
            return ChildLines.of(child.age(), switch (word) {
                case "up" -> ChildLines.When.HELD;
                case "kiss", "run" -> ChildLines.When.ROCKED;
                case "fall" -> ChildLines.When.SCARED;
                case "gather", "gust", "burst", "felled" -> ChildLines.When.MIGHTY;
                case "down" -> ChildLines.When.DOWN;
                default -> ChildLines.When.IDLE;
            }, npc.m_217043_().m_188503_(1 << 20), child.parentFemale() ? "Mom" : "Dad");
        }
        return CarryLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
    }

    // ------------------------------------------------------------------------------------------------------ what the player does

    /** The player's own word (network/C2SCarry). */
    public static void key(ServerPlayer player, int what) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null || c.gone >= 0 || !(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(c.npc) instanceof Mob mob)) {
            return;
        }
        long now = level.m_46467_();
        if (now - c.began < CarryScene.UP) {
            return; // (the click that swept them up, or one right after it)
        }
        if (what == C2SCarry.DOWN) {
            c.gone = now;
            place(player, mob);
            tell(c, player, now);
            if (now - c.spoke > QUIET / 2) {
                Bubbles.say(mob, line(mob, player, "down"));
            }
        } else if (what == C2SCarry.KISS && now - c.kissed >= BETWEEN) {
            c.kissed = now;
            tell(c, player, now);
            if (!c.little) {
                means(KISSED, c, player, mob, Longing.Ask.KISS.eases, now);
            }
            if (now - c.spoke > QUIET) {
                c.spoke = now;
                Bubbles.say(mob, line(mob, player, "kiss"));
            }
        }
    }

    /** ... the bed of blocks at {@code pos}. */
    static boolean toBed(ServerPlayer player, BlockPos pos) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null || !c.little) {
            return toBed(player);
        }
        if (c.gone < 0 && player.m_9236_() instanceof ServerLevel level && level.m_6815_(c.npc) instanceof Child child) {
            end(c, player, child);
            if (!ChildBeds.tuck(child, level, pos, level.m_46467_())) {
                place(player, child);
            }
        }
        return true;
    }

    /** ... bed {@code bed} of {@code ship}. */
    static boolean toBed(ServerPlayer player, FleetShip ship, int bed) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null || !c.little) {
            return toBed(player);
        }
        if (c.gone < 0 && player.m_9236_() instanceof ServerLevel level && level.m_6815_(c.npc) instanceof Child child) {
            end(c, player, child);
            place(player, child);
            if (FleetServer.tucks(ship, child, bed)) {
                child.nap(level.m_46467_() + ChildBeds.NAP);
                ChildBeds.says(child, ChildLines.When.SLEEPY);
            } else if (!FleetServer.moored(ship)) {
                ShipBeds.tell(player, "Nobody sleeps on a ship under way: drop the anchor first");
            }
        }
        return true;
    }

    /** {@code player} uses a bed with somebody in their arms: their spouse is taken to it. True if the click was for that. */
    private static boolean toBed(ServerPlayer player) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null) {
            return false;
        }
        if (c.gone >= 0 || !(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(c.npc) instanceof Mob mob)
            || FamilyServer.stage(player, mob) != FamilyServer.MARRIED) {
            return true;
        }
        place(player, mob);
        end(c, player, mob);
        String word = CosyServer.start(player, mob);
        if (word != null) {
            Bubbles.say(mob, CosyServer.line(mob, player, word));
        }
        return true;
    }

    /** Both hands are full: blocks are still opened, pulled and pressed (an elbow does), but nothing that is held is used on them. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void uses(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !carrying(player)) {
            return;
        }
        event.setUseItem(Event.Result.DENY);
        if (event.getHand() == InteractionHand.MAIN_HAND && player.m_9236_().m_8055_(event.getPos()).m_60734_() instanceof BedBlock
            && toBed(player, event.getPos())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void uses(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void digs(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hits(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && carrying(player)) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the world's comings and goings

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            lets(player);
        }
    }

    @SubscribeEvent
    public static void came(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            free(player);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        for (Carry c : new ArrayList<>(CARRIES.values())) {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(c.player);
            if (player != null) {
                lets(player);
            }
        }
        CARRIES.clear();
        CARRIED.clear();
        FULL.clear();
    }

    /** Set down at once, wherever it is. */
    private static void lets(ServerPlayer player) {
        Carry c = CARRIES.get(player.m_20148_());
        if (c == null) {
            return;
        }
        Entity body = player.m_9236_().m_6815_(c.npc);
        if (body instanceof Mob mob && c.gone < 0) {
            place(player, mob);
        }
        end(c, player, body instanceof Mob mob ? mob : null);
    }
}
