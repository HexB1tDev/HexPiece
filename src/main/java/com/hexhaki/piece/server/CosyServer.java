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

import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.cosy.CosyCovers;
import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.cosy.CosyLines;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.family.Outing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.C2SCosy;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CCosy;
import com.hexhaki.piece.network.S2CCosyWord;
import com.hexhaki.piece.network.S2CStars;
import com.hexhaki.piece.stars.OwnStars;
import com.hexhaki.piece.stars.StarGame;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Going to bed with one's spouse. Asked in the talk's romance page, the two of them lie down in the nearest bed for two (two beds side by
 * side, on land or aboard; aboard a single one will do, they are wide), the spouse on the player's right, and stay there for as long as
 * the player likes: what they do there is a game of the player's keys ({@link CosyGame}), told to everyone near (S2CCosy) and drawn by
 * client/cosy/CosyFx. Nobody has powers in bed: all of them are off meanwhile ({@link Powers}), and no key of any is heard
 * ({@link #abed}). Under the open sky it is the same scene on a quilt on the ground, with the stars over it ({@link StarServer}). It ends when the player gets up, falls asleep and wakes, or when anything hurts either of them or takes the bed away.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CosyServer {
    /** How far off a bed may be (blocks; up and down). */
    static final int REACH = 16;
    static final int REACH_UP = 6;
    /** Between two words out of nowhere (ticks, at least and up to as much again); after any word, before the next that can wait. */
    static final int IDLE = 1200;
    static final int QUIET = 90;
    /** Everyone near is told how it stands at least so often (ticks). */
    static final int KEYFRAME = 20;
    /** An evening to remember: hearts over one's own for so long (ticks), once a day. */
    static final int LOVED = 20 * 60 * 10;
    /** In a player's own data while a scene holds their powers off: put right at their next login if the game stopped in the middle of one. */
    private static final String HELD = "HexPieceAbed";
    private static final String DAY = "Cuddled";
    /** From the blanket down again to the light back on (ticks). */
    private static final int AFTER = 66;

    /** One evening. */
    static final class Evening {
        final UUID player;
        final UUID spouse;
        final int npc;
        final int ship;
        final int bed;
        final int other;
        final BlockPos at;
        final BlockPos by;
        final CosyBed frame;
        final CosyGame game;
        final int seed;
        final long began;
        /** A night under the stars ({@link StarServer}), and where the player stood as it began; null in bed. */
        final StarGame stars;
        final Vec3 from;
        /** The figure the two of them have named (stars/OwnStars). */
        OwnStars own = OwnStars.NONE;
        boolean asleep;
        /** Ticks since they wished for a baby (cosy/CosyCovers); -1: they have not. */
        int covers = -1;
        long told;
        long spoke;
        long idle;
        /** When the light is back and there is something to say about it (0: nothing). */
        long after;
        double warmth;

        Evening(UUID player, LivingEntity spouse, int ship, int bed, int other, BlockPos at, BlockPos by, CosyBed frame, long now) {
            this(player, spouse, ship, bed, other, at, by, frame, now, null, null);
        }

        Evening(UUID player, LivingEntity spouse, int ship, int bed, int other, BlockPos at, BlockPos by, CosyBed frame, long now, StarGame stars, Vec3 from) {
            this.player = player;
            this.spouse = spouse.m_20148_();
            this.npc = spouse.m_19879_();
            this.ship = ship;
            this.bed = bed;
            this.other = other;
            this.at = at;
            this.by = by;
            this.frame = frame;
            this.seed = this.spouse.hashCode();
            this.stars = stars;
            this.from = from;
            this.game = new CosyGame(RomanceActs.temper(spouse), stars == null ? Posture.SPOON : Posture.BACK, now * 31 + this.seed);
            if (stars != null) {
                this.game.calm();
            }
            this.began = now;
            this.idle = now + IDLE;
        }
    }

    private static final Map<UUID, Evening> EVENINGS = WorldMemory.of(new HashMap<>());
    /** The spouses in bed, each with the evening. */
    private static final Map<UUID, Evening> SPOUSES = WorldMemory.of(new HashMap<>());
    /** The players in bed, for any thread to ask. */
    private static final Set<UUID> ABED = WorldMemory.of(ConcurrentHashMap.newKeySet());

    private CosyServer() {
    }

    /** Whether {@code player} is in bed with their spouse: none of their powers' keys is heard. */
    public static boolean abed(Player player) {
        return player != null && ABED.contains(player.m_20148_());
    }

    /** Whether {@code player} lies there awake, night or day (server/RestServer: the night does not go by over it). */
    public static boolean awake(Player player) {
        Evening e = EVENINGS.get(player.m_20148_());
        return e != null && !e.asleep;
    }

    /** Whether {@code npc} lies in bed with its player: nothing else moves it. */
    public static boolean lies(LivingEntity npc) {
        return !SPOUSES.isEmpty() && SPOUSES.containsKey(npc.m_20148_());
    }

    // ------------------------------------------------------------------------------------------------------ to bed, and up again

    /** The ship the player stands or sits aboard, or null. */
    private static FleetShip ship(ServerPlayer player) {
        FleetShip ship = Decks.aboard(player);
        return ship == null && player.m_20202_() instanceof FleetShip seated ? seated : ship;
    }

    /** The evening they would have in the bed the spouse waits in, else in the bed for two nearest them, or null: there is none. */
    private static Evening bed(ServerPlayer player, Mob npc, ServerLevel level, FleetShip ship, long now) {
        if (ship == null) {
            BlockPos[] waits = Bedtime.waitsIn(npc);
            Two two = waits == null ? null : two(level, waits[0], 0, 0);
            if (two == null) {
                two = two(level, player.m_20183_(), REACH, REACH_UP);
            }
            return two == null ? null : new Evening(player.m_20148_(), npc, -1, 0, 0, two.at, two.by, two.frame, now);
        }
        if (!FleetServer.moored(ship)) {
            return null;
        }
        int[] two = FleetServer.bedForTwo(ship, player, npc);
        return two == null ? null : new Evening(player.m_20148_(), npc, ship.m_19879_(), two[0], two[1], null, null, FleetServer.bedFrame(ship, two), now);
    }

    /** Whether there is a bed near for the two of them to go to (the spouse asks for it only where there is: server/LongingServer). */
    static boolean near(ServerPlayer player, Mob npc) {
        return player.m_9236_() instanceof ServerLevel level && bed(player, npc, level, ship(player), level.m_46467_()) != null;
    }

    /** The two of them go to bed; null once they lie there, else what the spouse has to say about it (cosy/CosyLines' word). */
    public static String start(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Mob mob) || !(player.m_9236_() instanceof ServerLevel level) || FamilyServer.stage(player, npc) != FamilyServer.MARRIED) {
            return "nobed";
        }
        if (abed(player) || lies(npc) || DanceServer.dancing(player) || DanceServer.dances(npc)
            || StareServer.staring(player) || DuoServer.busy(player) || StareServer.stares(npc) || DuoServer.with(npc) || player.m_5803_() || npc.m_5803_() || RomanceActs.busy(player) || player.f_20916_ > 0 || npc.f_20916_ > 0
            || Rage.grieving(player) || NikaAwakening.on(player)) {
            return "notnow";
        }
        long now = level.m_46467_();
        FleetShip ship = ship(player);
        if (ship != null && !FleetServer.moored(ship)) {
            return "sailing";
        }
        Evening e = bed(player, mob, level, ship, now);
        if (e == null) {
            return "nobed";
        }
        begins(e, player);
        Bedtime.ends(npc);
        RomanceActs.gesture(npc, com.hexhaki.piece.npc.Gesture.NONE, now);
        if (ship != null) {
            FleetServer.lieWith(player, ship, e.bed);
            ShipBeds.home(player, ship, e.bed);
        } else {
            player.m_8127_();
            player.m_9158_(level.m_46472_(), e.at, player.m_146908_(), false, true); // as any bed one lies down in
            player.m_5802_(e.at);
            ((com.hexhaki.piece.mixin.PlayerAccessor) (Object) player).hexpiece$setSleepCounter(0);
        }
        lay(e, mob, level);
        tell(e, player, now);
        say(e, player, npc, "first", null, now);
        return null;
    }

    /** The evening is theirs from now on: no powers in it. */
    static void begins(Evening e, ServerPlayer player) {
        EVENINGS.put(e.player, e);
        SPOUSES.put(e.spouse, e);
        ABED.add(e.player);
        if (!Powers.off(player)) {
            player.getPersistentData().m_128379_(HELD, true);
            Powers.set(player, true);
        }
    }

    /** {@code player}'s evening, or null. */
    static Evening evening(LivingEntity player) {
        return EVENINGS.get(player.m_20148_());
    }

    /** Whether {@code body} is one of two under the open sky. */
    static boolean outdoors(LivingEntity body) {
        Evening e = EVENINGS.get(body.m_20148_());
        e = e == null ? SPOUSES.get(body.m_20148_()) : e;
        return e != null && e.stars != null;
    }

    /** Two blocks' beds side by side: the head end of the left one (the player's) and of the right one, and the scene's frame in them. */
    record Two(BlockPos at, BlockPos by, CosyBed frame) {
    }

    /** The two beds side by side nearest {@code from}, free both, within {@code reach} blocks ({@code reachUp} up and down); null for none. */
    static Two two(ServerLevel level, BlockPos from, int reach, int reachUp) {
        double least = Double.MAX_VALUE;
        BlockPos at = null;
        int[] head = null;
        for (int y = -reachUp; y <= reachUp; y++) {
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    double off = x * x + 4.0 * y * y + z * z;
                    if (off >= least) {
                        continue;
                    }
                    BlockPos pos = from.m_7918_(x, y, z);
                    int[] way = head(level, pos);
                    if (way == null) {
                        continue;
                    }
                    int[] right = CosyBed.right(way[0], way[1]);
                    int[] other = head(level, pos.m_7918_(right[0], 0, right[1]));
                    if (other != null && other[0] == way[0] && other[1] == way[1]) {
                        least = off;
                        at = pos;
                        head = way;
                    }
                }
            }
        }
        if (at == null) {
            return null;
        }
        int[] right = CosyBed.right(head[0], head[1]);
        net.minecraft.resources.ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(level.m_8055_(at).m_60734_());
        return new Two(at, at.m_7918_(right[0], 0, right[1]),
            CosyBed.blocks(at.m_123341_(), at.m_123342_(), at.m_123343_(), head[0], head[1], CosyBed.quilt(id == null ? "" : id.m_135815_())));
    }

    /** The way the bed at {@code pos} points if its head end is there and nobody is in it, else null. */
    static int[] head(ServerLevel level, BlockPos pos) {
        BlockState state = level.m_8055_(pos);
        if (!(state.m_60734_() instanceof BedBlock) || state.m_61143_(BedBlock.f_49440_) != BedPart.HEAD || state.m_61143_(BedBlock.f_49441_)) {
            return null;
        }
        Direction way = state.m_61143_(HorizontalDirectionalBlock.f_54117_);
        return new int[] {way.m_122429_(), way.m_122431_()};
    }

    /** The spouse kept on their side of the bed; false if it is not there any more. */
    private static boolean lay(Evening e, Mob mob, ServerLevel level) {
        mob.m_21573_().m_26573_();
        if (e.ship >= 0) {
            FleetShip ship = Decks.ship(level, e.ship);
            if (ship == null || !ship.solid() || e.other >= ship.type.beds().size()) {
                return false;
            }
            FleetServer.lies(mob, ship, e.other);
            return true;
        }
        if (!(level.m_8055_(e.by).m_60734_() instanceof BedBlock)) {
            return false;
        }
        if (!mob.m_5803_()) {
            mob.m_5802_(e.by);
        }
        mob.m_20334_(0.0, 0.0, 0.0);
        return true;
    }

    /** The evening over, however it came to be: both on their feet beside the bed, the player's powers their own again. */
    private static void end(Evening e, ServerPlayer player, LivingEntity npc, String word) {
        EVENINGS.remove(e.player, e);
        SPOUSES.remove(e.spouse, e);
        ABED.remove(e.player);
        if (npc != null && e.stars == null) {
            Bedtime.after(npc, npc.m_9236_().m_46467_());
        }
        if (npc instanceof Mob mob && e.stars != null) {
            StarServer.rises(player, mob);
        } else if (npc instanceof Mob mob) {
            FleetShip ship = e.ship >= 0 ? Decks.ship(npc.m_9236_(), e.ship) : null;
            if (ship != null) {
                FleetServer.rises(mob, ship);
            } else if (mob.m_5803_()) {
                mob.m_5796_();
            }
        }
        if (player == null) {
            return;
        }
        PieceNetwork.around(player, S2CCosy.over(player.m_19879_(), e.npc));
        if (player.m_5803_()) {
            player.m_6145_(false, true);
        }
        free(player);
        if (word != null && npc != null && npc.m_6084_()) {
            Bubbles.say(npc, e.stars != null ? StarServer.line(npc, player, word, null) : line(npc, player, word));
        }
    }

    /** The powers a scene held off given back. */
    private static void free(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.m_128471_(HELD)) {
            data.m_128473_(HELD);
            Powers.set(player, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the evening

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || EVENINGS.isEmpty() || !(event.player instanceof ServerPlayer player)
            || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Evening e = EVENINGS.get(player.m_20148_());
        if (e == null) {
            return;
        }
        LivingEntity npc = level.m_6815_(e.npc) instanceof LivingEntity body && body.m_20148_().equals(e.spouse) ? body : null;
        long now = level.m_46467_();
        if (npc == null || !npc.m_6084_() || !player.m_6084_() || player.f_20916_ > 0 || npc.f_20916_ > 0 || RomanceActs.busy(player)) {
            end(e, player, npc, null);
            return;
        }
        if (e.stars != null) {
            String word = StarServer.over(e, player, (Mob) npc, level, now);
            if (word != null) {
                end(e, player, npc, word.isEmpty() ? null : word);
                return;
            }
        } else {
            FleetShip ship = e.ship < 0 ? null : Decks.ship(level, e.ship);
            if (ship != null && !FleetServer.moored(ship)) {
                end(e, player, npc, "sailing"); // somebody has got her under way
                return;
            }
            if (!player.m_5803_()) {
                end(e, player, npc, e.asleep && RestServer.day(level) ? "morning" : "up");
                return;
            }
            if (!lay(e, (Mob) npc, level)) {
                end(e, player, npc, null);
                return;
            }
        }
        if (e.covers >= 0) {
            under(e, player, npc, now);
        } else if (!e.asleep) {
            e.game.tick();
            for (CosyGame.Event what : e.game.events()) {
                came(e, player, npc, what, now);
            }
            if (e.stars != null) {
                StarServer.tick(e, player, npc, now);
            }
            if (e.after > 0L && now >= e.after) {
                e.after = 0L;
                say(e, player, npc, "after", null, now);
            }
            if (now >= e.idle) {
                e.idle = now + IDLE + npc.m_217043_().m_188503_(IDLE);
                if (e.stars != null) {
                    StarServer.idle(e, player, npc, now);
                } else if (now - e.spoke > QUIET * 2 && e.game.want() == null) {
                    say(e, player, npc, npc.m_217043_().m_188503_(3) == 0 ? "in_" + word(e.game.lying()) : "idle", null, now);
                }
            }
        }
        if (now - e.told >= KEYFRAME) {
            tell(e, player, now);
        }
    }

    /** A baby wished for: the answer, the blanket over both of them, the light out, and the two of them in each other's arms again. */
    private static void under(Evening e, ServerPlayer player, LivingEntity npc, long now) {
        e.covers++;
        e.game.passes();
        if (e.covers == CosyCovers.OVER + 14 || e.covers == CosyCovers.OVER + 84) {
            say(e, player, npc, "under", null, now);
        } else if (e.covers == CosyCovers.DONE) {
            if (FamilyServer.canExpect(player, npc)) {
                FamilyServer.expects(player, npc);
            }
        } else if (e.covers >= CosyCovers.DOWN) {
            e.covers = -1;
            e.game.settle(Posture.CHEST);
            e.idle = now + IDLE;
            e.after = now + AFTER;
            tell(e, player, now);
        }
    }

    /** What came of a tick of the game: a word, a sound, a reward. */
    private static void came(Evening e, ServerPlayer player, LivingEntity npc, CosyGame.Event what, long now) {
        tell(e, player, now);
        switch (what) {
            case STROKE -> {
                boolean speaks = now - e.spoke > QUIET && npc.m_217043_().m_188503_(3) == 0;
                say(e, player, npc, speaks ? "hair" : null, what, now);
            }
            case SWEET -> say(e, player, npc, now - e.spoke > QUIET ? "sweet" : null, what, now);
            case WISH -> {
                LoveTunes.play(npc, LoveSounds.Tune.WISH);
                say(e, player, npc, "wish_" + e.game.want().name().toLowerCase(java.util.Locale.ROOT), what, now);
            }
            case GRANTED -> {
                LoveTunes.play(npc, LoveSounds.Tune.GRANTED);
                say(e, player, npc, "granted", what, now);
            }
            case POUT -> {
                LoveTunes.play(npc, LoveSounds.Tune.POUT);
                say(e, player, npc, "pout", what, now);
            }
            case ENOUGH -> say(e, player, npc, "enough", what, now);
            case HEART -> {
                LongingServer.eases(player, npc, com.hexhaki.piece.family.Longing.EVENING / 4);
                LoveTunes.play(npc, LoveSounds.Tune.HEART);
                say(e, player, npc, now - e.spoke > QUIET ? "heart" : null, what, now);
            }
            case FULL -> {
                LongingServer.eases(player, npc, com.hexhaki.piece.family.Longing.EVENING);
                LoveTunes.play(npc, LoveSounds.Tune.FULL);
                say(e, player, npc, "full", what, now);
                CompoundTag mine = FamilyServer.family(player);
                long day = SeaTalkServer.day(player);
                if (!mine.m_128441_(DAY) || mine.m_128454_(DAY) != day) {
                    mine.m_128356_(DAY, day);
                    Hearts.regard(player, npc, Outing.REGARD);
                    player.m_7292_(new MobEffectInstance(MobEffects.f_19617_, LOVED, 1, false, false, true));
                }
            }
        }
    }

    /** A key of the player's. */
    public static void key(ServerPlayer player, int what, int value) {
        Evening e = EVENINGS.get(player.m_20148_());
        if (e == null || !(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(e.npc) instanceof LivingEntity npc)) {
            return;
        }
        long now = level.m_46467_();
        if (what == C2SCosy.UP) {
            end(e, player, npc, "up");
            return;
        }
        if (e.asleep || e.covers >= 0) {
            return;
        }
        boolean changed = false;
        switch (what) {
            case C2SCosy.HOLD -> {
                Act act = Act.byOrdinal(value);
                changed = e.game.begin(act);
                if (changed && act != Act.HAIR && now - e.spoke > QUIET) {
                    say(e, player, npc, word(act), null, now);
                }
            }
            case C2SCosy.LET -> changed = e.game.let();
            case C2SCosy.LIE -> {
                Posture lying = Posture.byOrdinal(value);
                changed = e.game.lie(lying);
                if (changed) {
                    say(e, player, npc, word(lying), null, now);
                }
            }
            case C2SCosy.SAY -> {
                CosyGame.Word word = CosyGame.Word.byOrdinal(value);
                if (word == null) {
                    return;
                }
                if (e.stars != null && (word == CosyGame.Word.SLEEP || word == CosyGame.Word.BABY)) {
                    return; // (at home, in bed)
                }
                if (word == CosyGame.Word.SLEEP) {
                    if (RestServer.day(level)) {
                        return;
                    }
                    say(e, player, npc, "say_sleep", null, now);
                    e.asleep = true;
                    tell(e, player, now);
                    return;
                }
                if (word == CosyGame.Word.BABY) {
                    if (!FamilyServer.canExpect(player, npc) || !e.game.lie(Posture.FACE) && e.game.lying() != Posture.FACE) {
                        return; // (or they are still turning over)
                    }
                    e.game.say(word);
                    e.covers = 0;
                    say(e, player, npc, "say_baby", null, now);
                    tell(e, player, now);
                    return;
                }
                e.game.say(word);
                Act act = word == CosyGame.Word.WHISPER ? Act.WHISPER : word == CosyGame.Word.HUM ? Act.HUM : null;
                if (act != null && e.game.act() == Act.NONE) {
                    e.game.begin(act);
                }
                say(e, player, npc, "say_" + word.name().toLowerCase(java.util.Locale.ROOT), null, now);
                changed = true;
            }
            default -> {
            }
        }
        for (CosyGame.Event came : e.game.events()) {
            came(e, player, npc, came, now);
        }
        if (changed) {
            e.idle = Math.max(e.idle, now + IDLE / 2);
            tell(e, player, now);
        }
    }

    private static String word(Enum<?> what) {
        return what.name().toLowerCase(java.util.Locale.ROOT);
    }

    static String line(LivingEntity npc, ServerPlayer player, String word) {
        return CosyLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
    }

    /** The spouse says one of {@code word}'s lines (null: nothing), and the player's screen hears what came of their touch. */
    private static void say(Evening e, ServerPlayer player, LivingEntity npc, String word, CosyGame.Event what, long now) {
        String said = word == null ? "" : e.stars != null ? StarServer.cosy(npc, player, word) : line(npc, player, word);
        if (!said.isEmpty()) {
            e.spoke = now;
        }
        if (!said.isEmpty() || what != null) {
            PieceNetwork.sendTo(player, new S2CCosyWord(what == null ? -1 : what.ordinal(), said));
        }
    }

    static void tell(Evening e, ServerPlayer player, long now) {
        e.told = now;
        CosyGame g = e.game;
        PieceNetwork.around(player, new S2CCosy(player.m_19879_(), e.npc, e.asleep ? S2CCosy.ASLEEP : S2CCosy.AWAKE, e.ship, e.frame, g.before(), g.lying(), g.since(),
            g.act(), g.age(), g.gone(), (float) (g.warmth() / CosyGame.FULL), e.covers >= 0 ? null : g.want(), g.waited(), e.seed,
            e.stars == null && FamilyServer.canExpect(player, player.m_9236_().m_6815_(e.npc) instanceof LivingEntity npc ? npc : null), e.covers, e.stars != null));
        if (e.stars != null) {
            PieceNetwork.sendTo(player, S2CStars.of(e.stars));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ends of things

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        Evening e = EVENINGS.get(event.getEntity().m_20148_());
        if (e != null && event.getEntity() instanceof ServerPlayer player) {
            end(e, player, player.m_9236_().m_6815_(e.npc) instanceof LivingEntity npc ? npc : null, null);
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
        for (Evening e : new java.util.ArrayList<>(EVENINGS.values())) {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(e.player);
            if (player != null) {
                end(e, player, player.m_9236_().m_6815_(e.npc) instanceof LivingEntity npc ? npc : null, null);
            }
        }
        EVENINGS.clear();
        SPOUSES.clear();
        ABED.clear();
    }
}
