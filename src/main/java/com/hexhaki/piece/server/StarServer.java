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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.cosy.CosyBlanket;
import com.hexhaki.piece.cosy.CosyLines;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.C2SStars;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CCosyWord;
import com.hexhaki.piece.network.S2COwnStars;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.stars.OwnStars;
import com.hexhaki.piece.stars.StarFigure;
import com.hexhaki.piece.stars.StarGame;
import com.hexhaki.piece.stars.StarLines;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Watching the stars with one's partner, asked for in the talk's romance page or by the partner: on a clear night, a quilt on level ground
 * under the open sky or on the open deck of a ship at anchor. They lie there as in bed ({@link CosyServer} runs it, every touch and every
 * word of it), and over them goes the night's own game ({@link StarGame}): figures to draw from star to star, one of their own to draw and
 * name, falling stars to wish on. Nothing hunts them meanwhile. It ends when the player gets up, at dawn, in rain, and when anything hurts
 * or moves either of them.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class StarServer {
    /** How far off the quilt may be spread (blocks; up and down), and how far the player may be moved before it is over. */
    static final int REACH = 5;
    static final int REACH_UP = 2;
    static final double MOVED = 1.6;
    /** How late the word of a wish may come (ticks); how long after any word a falling star is worth one. */
    static final int SLACK = 12;
    static final int QUIET = 60;
    /** What hunts either of them so near is dealt with first (blocks). */
    static final double HUNTED = 20.0;
    /** Luck from a wish, once a day (ticks); the trust a whole night brings, once a day. */
    static final int LUCKY = 20 * 60 * 8;
    static final int REGARD = 6;
    /** What warms the evening beside every touch: a figure drawn, their own named, a wish. */
    static final double FIGURE = 7.0;
    static final double NAMED = 12.0;
    static final double WISHED = 6.0;
    /** The quilt they lie under. */
    static final int COVER = 0xB0384A;
    private static final String NIGHT = "Stargazed";
    private static final String WISH = "Wished";
    private static final String STARS = "Stars";
    /** Words of the bed that make no sense under the open sky. */
    private static final Pattern INDOORS = Pattern.compile("(?i)\\b(beds?|sheets?|mattress|ceiling|candle|lamp|roof|door|asleep|sleep\\w*|morning|dreams?)\\b");

    private StarServer() {
    }

    // ------------------------------------------------------------------------------------------------------ whether, and where

    /** Why there are no stars to be seen from where {@code player} is (a word of stars/StarLines); null: there are. */
    private static String hidden(ServerPlayer player, ServerLevel level) {
        if (level.m_46472_() != Level.f_46428_) {
            return "nosky";
        }
        if (!StarGame.dark(level.m_46468_())) {
            return "noday";
        }
        if (level.m_46471_()) {
            return "clouds";
        }
        BlockPos at = player.m_20183_();
        return Loaded.height(level, Heightmap.Types.MOTION_BLOCKING, at.m_123341_(), at.m_123343_()) > at.m_123342_() + 1
            || Decks.deckTop(level, player.m_20185_(), player.m_20189_()) > player.m_20186_() + 1.5 ? "roof" : null;
    }

    /** Whether {@code player} could lie down under the stars here and now (a partner asks for it only then: server/LongingServer). */
    static boolean near(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level) || hidden(player, level) != null) {
            return false;
        }
        FleetShip ship = Decks.aboard(player);
        return ship != null ? FleetServer.moored(ship) && deck(player, level, ship) != null : ground(player, level) != null;
    }

    /** Level ground for a quilt near {@code player}, two blocks by two of it free, the sky before it as open as can be had; null for none. */
    private static CosyBed ground(ServerPlayer player, ServerLevel level) {
        BlockPos from = player.m_20183_();
        double a = Math.toRadians(player.m_146908_());
        double least = Double.MAX_VALUE;
        CosyBed best = null;
        for (int y = -REACH_UP; y <= REACH_UP; y++) {
            for (int x = -REACH; x <= REACH; x++) {
                for (int z = -REACH; z <= REACH; z++) {
                    double off = x * x + 6.0 * y * y + z * z;
                    if (off >= least) {
                        continue;
                    }
                    BlockPos pos = from.m_7918_(x, y, z);
                    double snow = free(level, pos);
                    if (snow < 0.0) {
                        continue;
                    }
                    for (int way = 0; way < 4; way++) {
                        // from the feet to the head; the look is the other way, best where the player looks already
                        int dx = way == 0 ? 1 : way == 1 ? -1 : 0;
                        int dz = way == 2 ? 1 : way == 3 ? -1 : 0;
                        double worth = off + 2.0 * (1.0 + (-dx * -Math.sin(a) + -dz * Math.cos(a)) * -1.0);
                        if (worth >= least) {
                            continue;
                        }
                        int[] right = CosyBed.right(dx, dz);
                        double one = free(level, pos.m_7918_(right[0], 0, right[1]));
                        double two = free(level, pos.m_7918_(-dx, 0, -dz));
                        double three = free(level, pos.m_7918_(right[0] - dx, 0, right[1] - dz));
                        if (one < 0.0 || two < 0.0 || three < 0.0) {
                            continue;
                        }
                        worth += walls(level, pos, -dx, -dz);
                        if (worth < least) {
                            least = worth;
                            best = CosyBed.ground(pos.m_123341_(), pos.m_123342_() + Math.max(Math.max(snow, one), Math.max(two, three)) + CosyBlanket.THICK, pos.m_123343_(),
                                dx, dz, COVER);
                        }
                    }
                }
            }
        }
        return best;
    }

    /** How deep the snow lies at {@code pos} where the quilt can lie there: firm level ground, nothing growing on it, the open sky; else -1. */
    private static double free(ServerLevel level, BlockPos pos) {
        if (!Loaded.at(level, pos)) {
            return -1.0;
        }
        BlockPos under = pos.m_7918_(0, -1, 0);
        BlockState here = level.m_8055_(pos);
        boolean snow = here.m_60734_() == Blocks.f_50125_ && here.m_60812_(level, pos).m_83281_();
        if (!snow && !here.m_60795_() || !level.m_8055_(under).m_60783_(level, under, Direction.UP) || !level.m_8055_(pos.m_7918_(0, 1, 0)).m_60795_()
            || Loaded.height(level, Heightmap.Types.MOTION_BLOCKING, pos.m_123341_(), pos.m_123343_()) > pos.m_123342_() + 1) {
            return -1.0;
        }
        return snow ? 0.125 : 0.0;
    }

    /** What the hills, trees and houses before {@code pos} take of the sky, for a look along ({@code dx}, {@code dz}): the more, the worse. */
    private static double walls(ServerLevel level, BlockPos pos, int dx, int dz) {
        double worst = 0.0;
        for (int side = -1; side <= 1; side++) {
            for (int off = 3; off <= 18; off += 3) {
                int x = pos.m_123341_() + dx * off - dz * side * off * 2 / 3;
                int z = pos.m_123343_() + dz * off + dx * side * off * 2 / 3;
                if (Loaded.at(level, new BlockPos(x, pos.m_123342_(), z))) {
                    double up = Math.toDegrees(Math.atan2(Loaded.height(level, Heightmap.Types.MOTION_BLOCKING, x, z) - pos.m_123342_() - 0.3, off));
                    worst += Math.max(0.0, up - 26.0) * 0.12;
                }
            }
        }
        return worst;
    }

    /** Room for a quilt on {@code ship}'s open deck near {@code player}, in her own frame; null for none. */
    private static CosyBed deck(ServerPlayer player, ServerLevel level, FleetShip ship) {
        double[] l = new double[3];
        ship.frame.toLocal(player.m_20185_(), player.m_20186_(), player.m_20189_(), l);
        double least = Double.MAX_VALUE;
        CosyBed best = null;
        double[] p = new double[3];
        for (int i = -5; i <= 5; i++) {
            for (int j = -5; j <= 5; j++) {
                double off = (i * i + j * j) * 0.25;
                for (int way = 0; way < 8 && off < least; way++) {
                    // (the middle of the quilt where the player stands, not the pillows)
                    CosyBed bed = new CosyBed(l[0] + i * 0.5, l[1], l[2] + j * 0.5, way * 45.0, 1.0, COVER);
                    double[][] at = new double[15][];
                    for (int k = 0; k < at.length; k++) {
                        bed.place(-1.05 + 1.05 * (k % 3), 0.0, 1.0 - 0.5 * (k / 3), p);
                        at[k] = new double[] {p[0], p[2]};
                    }
                    double floor = Decks.open(level, ship, at, l[1]);
                    if (!Double.isNaN(floor)) {
                        bed.place(0.0, 0.0, 0.58, p);
                        least = off;
                        best = new CosyBed(p[0], floor + CosyBlanket.THICK, p[2], bed.facing(), 1.0, COVER);
                    }
                }
            }
        }
        return best;
    }

    /** Whether anything near hunts either of the two. */
    private static boolean hunted(ServerLevel level, ServerPlayer player, LivingEntity npc) {
        AABB box = player.m_20191_().m_82400_(HUNTED);
        for (Mob mob : level.m_45976_(Mob.class, box)) {
            if (mob.m_6084_() && mob.m_5448_() != null && (mob.m_5448_() == player || mob.m_5448_() == npc)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ down, and up again

    /** The two of them lie down under the stars; null once they do, else what the partner has to say about it (stars/StarLines' word). */
    public static String start(ServerPlayer player, LivingEntity npc) {
        if (!(npc instanceof Mob mob) || !(player.m_9236_() instanceof ServerLevel level) || !npc.m_6084_() || FamilyServer.stage(player, npc) < FamilyServer.PARTNER
            || CarryServer.carrying(player) || CarryServer.taken(player) || RomanceActs.held(player) || DanceServer.dancing(player) || DanceServer.dances(npc)
            || StareServer.staring(player) || DuoServer.busy(player) || StareServer.stares(npc) || DuoServer.with(npc)
            || CosyServer.lies(npc) || npc.f_20916_ > 0 || npc instanceof SeaFighter fighter && fighter.fighting() || Transformed.zoan(player)) {
            return "notnow";
        }
        String hidden = hidden(player, level);
        if (hidden != null) {
            return hidden;
        }
        if (hunted(level, player, npc)) {
            return "notnow";
        }
        FleetShip ship = Decks.aboard(player);
        if (ship != null && !FleetServer.moored(ship)) {
            return "sailing";
        }
        CosyBed frame = ship != null ? deck(player, level, ship) : ground(player, level);
        if (frame == null) {
            return "noroom";
        }
        long now = level.m_46467_();
        FleetShip theirs = Decks.aboard(mob);
        if (theirs != null) {
            FleetServer.rises(mob, theirs);
        }
        if (mob.m_5803_()) {
            mob.m_5796_();
        }
        mob.m_8127_();
        Bedtime.ends(npc);
        RomanceActs.end(npc, player, now);
        if (ship == null) {
            // onto the quilt: from its middle they get up again
            double[] at = new double[3];
            frame.place(0.0, 0.0, -0.55, at);
            player.m_6021_(at[0], at[1] - CosyBlanket.THICK + 0.01, at[2]);
        }
        OwnStars own = own(player, npc);
        CosyServer.Evening e = new CosyServer.Evening(player.m_20148_(), npc, ship == null ? -1 : ship.m_19879_(), 0, 0, null, null, frame, now,
            new StarGame((int) (now * 31L) ^ npc.m_20148_().hashCode(), own.there()), player.m_20182_());
        e.own = own;
        CosyServer.begins(e, player);
        RomanceActs.gesture(npc, Gesture.CARRIED, now); // (beside the player: nobody pushes them)
        CosyServer.tell(e, player, now);
        say(e, player, npc, "arrive", null, now);
        LongingServer.teach(player, "stars", "Hold the first key and look from star to star to draw what they show you.");
        return null;
    }

    /** Still there this tick? null: yes; else why it is over ("": no word for it). The partner is kept beside the player meanwhile. */
    static String over(CosyServer.Evening e, ServerPlayer player, Mob mob, ServerLevel level, long now) {
        if (CarryServer.engaged(player)) {
            return "";
        }
        if (e.ship >= 0) {
            FleetShip ship = Decks.ship(level, e.ship);
            if (ship == null || !ship.solid() || Decks.aboard(player) != ship) {
                return "";
            }
            if (!FleetServer.moored(ship)) {
                return "sailing";
            }
        } else if (player.m_20182_().m_82557_(e.from) > MOVED * MOVED) {
            return "";
        }
        if (level.m_46471_()) {
            return "rain";
        }
        if (!StarGame.dark(level.m_46468_())) {
            return "dawn";
        }
        mob.m_21573_().m_26573_();
        mob.m_6034_(player.m_20185_(), player.m_20186_(), player.m_20189_());
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        if ((now - e.began) % (Gesture.CARRIED.ticks / 2) == Gesture.CARRIED.ticks / 2 - 1) {
            RomanceActs.gesture(mob, Gesture.CARRIED, now); // (it never runs out)
        }
        return null;
    }

    /** It is over: the partner on their feet before the player. */
    static void rises(ServerPlayer player, Mob npc) {
        RomanceActs.gesture(npc, Gesture.NONE, npc.m_9236_().m_46467_());
        if (player != null) {
            CarryServer.place(player, npc);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the night

    static void tick(CosyServer.Evening e, ServerPlayer player, LivingEntity npc, long now) {
        e.stars.tick();
        came(e, player, npc, now);
    }

    /** A word out of nowhere, where nothing else is going on. */
    static void idle(CosyServer.Evening e, ServerPlayer player, LivingEntity npc, long now) {
        StarGame.Phase phase = e.stars.phase();
        if (now - e.spoke > QUIET * 3 && (phase == StarGame.Phase.FREE || phase == StarGame.Phase.TRACE || phase == StarGame.Phase.DRAW)) {
            say(e, player, npc, "idle", null, now);
        }
    }

    /** What has come of it: a word, a sound, a reward. */
    private static void came(CosyServer.Evening e, ServerPlayer player, LivingEntity npc, long now) {
        StarGame g = e.stars;
        for (StarGame.Event what : g.events()) {
            switch (what) {
                case SHOW -> say(e, player, npc, "show", g.figure(), now);
                case STUCK -> say(e, player, npc, "stuck", g.figure(), now);
                case HELPED -> say(e, player, npc, "helped", g.figure(), now);
                case TRACED -> {
                    e.game.warms(FIGURE);
                    LongingServer.eases(player, npc, Longing.EVENING / 8);
                    say(e, player, npc, g.figure().word(), g.figure(), now);
                }
                case DRAW -> say(e, player, npc, "draw", null, now);
                case NAMED -> {
                    e.game.warms(NAMED);
                    LongingServer.eases(player, npc, Longing.EVENING / 4);
                    LoveTunes.play(npc, LoveSounds.Tune.HEART);
                    say(e, player, npc, "named", null, now);
                }
                case REMEMBER -> {
                    e.game.warms(NAMED / 2.0);
                    say(e, player, npc, "remember", null, now);
                }
                case FALLS -> {
                    if (now - e.spoke > QUIET) {
                        say(e, player, npc, "falls", null, now);
                    }
                }
                case WISHED -> {
                    e.game.warms(WISHED);
                    LoveTunes.play(npc, LoveSounds.Tune.WARM);
                    say(e, player, npc, "wished", null, now);
                    if (today(player, WISH)) {
                        player.m_7292_(new MobEffectInstance(MobEffects.f_19621_, LUCKY, 0, false, false, true));
                    }
                }
                case SHOWER -> say(e, player, npc, "shower", null, now);
                case FREE -> {
                    say(e, player, npc, "free", null, now);
                    LongingServer.eases(player, npc, Longing.EVENING / 3);
                    if (today(player, NIGHT)) {
                        Hearts.regard(player, npc, REGARD);
                    }
                }
                default -> {
                }
            }
            CosyServer.tell(e, player, now);
        }
    }

    /** Whether it is the first time today for {@code what}; from now on it is not. */
    private static boolean today(ServerPlayer player, String what) {
        CompoundTag mine = FamilyServer.family(player);
        long day = SeaTalkServer.day(player);
        if (mine.m_128441_(what) && mine.m_128454_(what) == day) {
            return false;
        }
        mine.m_128356_(what, day);
        return true;
    }

    /** The player's hand in the sky (network/C2SStars). */
    public static void key(ServerPlayer player, int what, int value, byte[] path) {
        CosyServer.Evening e = CosyServer.evening(player);
        if (e == null || e.stars == null || !(player.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(e.npc) instanceof LivingEntity npc)) {
            return;
        }
        long now = level.m_46467_();
        boolean done = switch (what) {
            case C2SStars.TRACE -> e.stars.trace(value);
            case C2SStars.DRAWN -> {
                if (!e.stars.drawn(path)) {
                    yield false;
                }
                e.own = new OwnStars(StarLines.get().pick("name", RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), "", 0), e.stars.seed(), path);
                keep(player, npc, e.own);
                yield true;
            }
            case C2SStars.WISH -> e.stars.wish(value, SLACK);
            case C2SStars.ANOTHER -> e.stars.another();
            case C2SStars.LOOK -> {
                if (now - e.spoke > QUIET * 2) {
                    say(e, player, npc, "look", null, now);
                }
                yield false;
            }
            default -> false;
        };
        came(e, player, npc, now);
        if (done || what == C2SStars.TRACE || what == C2SStars.DRAWN) {
            CosyServer.tell(e, player, now); // (what was not so is put right on the player's own screen too)
        }
    }

    // ------------------------------------------------------------------------------------------------------ their own

    /** The figure {@code player} drew with {@code npc}, or none. */
    private static OwnStars own(ServerPlayer player, LivingEntity npc) {
        CompoundTag kept = FamilyServer.family(player).m_128469_(STARS);
        return kept.m_128461_("Of").equals(npc.m_20148_().toString()) ? read(kept) : OwnStars.NONE;
    }

    private static OwnStars read(CompoundTag kept) {
        return OwnStars.read(kept.m_128461_("Name"), kept.m_128451_("Seed"), kept.m_128461_("Path"));
    }

    private static void keep(ServerPlayer player, LivingEntity npc, OwnStars own) {
        CompoundTag kept = new CompoundTag();
        kept.m_128359_("Of", npc.m_20148_().toString());
        kept.m_128359_("Name", own.name());
        kept.m_128405_("Seed", own.seed());
        kept.m_128359_("Path", own.written());
        FamilyServer.family(player).m_128365_(STARS, kept);
        PieceNetwork.sendTo(player, S2COwnStars.of(own));
    }

    @SubscribeEvent
    public static void came(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PieceNetwork.sendTo(player, S2COwnStars.of(read(FamilyServer.family(player).m_128469_(STARS))));
        }
    }

    // ------------------------------------------------------------------------------------------------------ what is said

    /** One of {@code word}'s lines ({@code figure}: the one it is about, or null). */
    static String line(LivingEntity npc, ServerPlayer player, String word, StarFigure figure) {
        String line = StarLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
        return figure == null ? line : StarLines.about(line, figure.title, figure.stars.length);
    }

    /** One of the bed's own lines (cosy/CosyLines) for a touch or a word, one that makes sense out here. */
    static String cosy(LivingEntity npc, ServerPlayer player, String word) {
        for (int i = 0; i < 8; i++) {
            String line = CosyLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
            if (!INDOORS.matcher(line).find()) {
                return line;
            }
        }
        return "";
    }

    private static void say(CosyServer.Evening e, ServerPlayer player, LivingEntity npc, String word, StarFigure figure, long now) {
        String said = line(npc, player, word, figure);
        if (figure == null && e.own.there()) {
            said = StarLines.about(said, e.own.name(), e.own.path().length);
        }
        e.spoke = now;
        PieceNetwork.sendTo(player, new S2CCosyWord(-1, said));
    }

    /** Nothing sets out after two who watch the stars, and neither of them after anything. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void starsHunted(LivingChangeTargetEvent event) {
        if (event.getNewTarget() != null && (CosyServer.outdoors(event.getNewTarget()) || CosyServer.outdoors(event.getEntity()))) {
            event.setCanceled(true);
        }
    }
}
