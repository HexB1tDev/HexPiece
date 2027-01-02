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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.progress.MoveBook;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.Mouths;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Yami Yami no Mi's keys and the moves of its hands: Black Vortex (Z) and what follows a catch ({@link Grip}), Sink (V) and
 * the awakening (M); the ground's are {@link YamiHole}, the Hoard's {@link YamiFall}, the ball's {@link YamiBall}, the Black World's
 * {@link YamiWorld}. Every catch, pull and blow is worked out here on the server's ticks (yami/YamiClock has the times), and told to the
 * clients in small messages (S2CUoFx 1100 to 1139) which client/yami/YamiFx draws.
 *
 * <p>A key let go within {@link YamiClock#TAP} ticks is a tap, longer it is held. Everything swallowed feeds the Hoard.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class YamiMoves {
    static final float RIP_DAMAGE = 4.0F;
    static final float CHEW_DAMAGE = 2.0F;
    static final float PUNCH_DAMAGE = 16.0F;
    static final float SLAM_DAMAGE = 8.0F;
    static final float CRUSH_DAMAGE = 9.0F;
    static final float KICK_DAMAGE = 14.0F;
    static final float RISE_DAMAGE = 9.0F;
    static final float WAKE_DAMAGE = 12.0F;
    static final int NONE = -1;
    /** What each move asks for (its full rest: progress/MoveBook). */
    private static final int ASKED = 200;

    /** One eater's state. */
    static final class State {
        final Hoard hoard = new Hoard();
        double told = -1.0;
        long busyUntil;
        /** The key down that taps and holds differently, which move it is, since when, and whether it has been held long enough to be held. */
        int key = NONE;
        FruitMove down;
        long since;
        boolean holding;
        Grip grip;
        long vortexSince = -1;
        /** Since when somebody has been at the vortex' mouth. */
        long caughtSince = -1;
        YamiHole.Spread spread;
        /** The pit they have open. */
        YamiHole.Pit pit;
        long callSince = -1;
        long underSince = -1;
        boolean warp;
        /** Whether the vortex has had anything since the key went down, and when it last had whose. */
        boolean drank;
        final Map<Integer, Long> had = new HashMap<>();
        YamiBall.Ball ball;
        long awakeUntil = -1;
        YamiWorld.World world;
        /** A move of the darkness and the stolen tremor together under way. */
        TremorMoves.Act act;
        /** The way down after a scene up in the air. */
        TremorMoves.Borne borne;
        /** A blow of this fruit's own being dealt: it is not mistaken for one of the eater's hands. */
        int striking;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private YamiMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static int seed() {
        return ++seeds;
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, 0.0F, 0.0F, 0.0F, (float) size, ticks));
    }

    static void fx(ServerPlayer player, int kind, int ticks) {
        fx(player, kind, 0, player.m_20182_(), Vec3.f_82478_, 0.0, ticks);
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        SoundEvent event = com.hexhaki.piece.PieceSounds.event(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    static void animate(ServerPlayer player, String name) {
        HakiServerController.animate(player, name, 1);
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        UoMoves.live(new UoMoves.Later((ServerLevel) player.m_9236_(), now(player) + Math.max(0, ticks), () -> {
            if (player.m_6084_()) {
                action.run();
            }
        }));
    }

    /** {@code move} rests from now: half as long while the dark is awake. */
    static void cool(ServerPlayer player, FruitMove move) {
        MoveRests.start(player, move, ASKED);
        if (awake(player) && move != YamiKit.AWAKEN) {
            MoveRests.brief(player, move, (int) Math.round(MoveBook.rest(move, ASKED) * YamiClock.AWAKE_REST));
        }
        FruitServer.sync(player);
    }

    /** It came to nothing: a short wait, not its rest. */
    static void missed(ServerPlayer player, FruitMove move, int ticks) {
        MoveRests.brief(player, move, ticks);
        FruitServer.sync(player);
    }

    static boolean eater(ServerPlayer player) {
        return FruitData.owns(player) && FruitData.fruit(player) == Fruit.YAMI;
    }

    static boolean awake(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && s.awakeUntil > now(player);
    }

    static float might(ServerPlayer player, double damage) {
        return (float) (awake(player) ? damage * YamiClock.AWAKE_MIGHT : damage);
    }

    static double wide(ServerPlayer player, double size) {
        return awake(player) ? size * YamiClock.AWAKE_WIDE : size;
    }

    static boolean busy(State s, long now) {
        return s.key != NONE || s.grip != null || s.vortexSince >= 0 || s.spread != null || s.callSince >= 0 || s.underSince >= 0
            || s.ball != null && s.ball.inHands() || s.world != null || s.act != null || now < s.busyUntil;
    }

    // ------------------------------------------------------------------------------------------------------ where things are

    /** Before the right palm, out along the look. */
    static Vec3 palm(ServerPlayer player) {
        return MeraMoves.fist(player);
    }

    /** The vortex's mouth. */
    static Vec3 mouth(ServerPlayer player) {
        return player.m_146892_().m_82549_(player.m_20154_().m_82490_(YamiClock.MOUTH)).m_82520_(0.0, -0.15, 0.0);
    }

    static Vec3 middle(LivingEntity body) {
        return StyleCombat.middle(body);
    }

    // ------------------------------------------------------------------------------------------------------ what it does to a body

    /** Whether {@code body} can be held at all: no boss, no crewmate, nothing far bigger than a man. */
    static boolean holdable(ServerPlayer player, LivingEntity body) {
        return !BossGuard.immovable(body) && !CrewServer.mates(player, body) && body.m_20205_() <= 3.0F && body.m_20206_() <= 4.5F;
    }

    /** A blow of the darkness: the fruit gone first, so it lands on anybody. */
    static boolean strike(ServerPlayer player, LivingEntity body, double damage, Vec3 thrown, boolean heavy) {
        YamiSeal.seal(player, body, 20);
        State s = state(player);
        s.striking++;
        try {
            if (thrown != null) {
                return PikaMoves.hit(player, body, might(player, damage), thrown, heavy);
            }
            body.f_19802_ = 0;
            return body.m_6469_(StyleCombat.of(player), might(player, damage));
        } finally {
            s.striking--;
        }
    }

    /** Darkness bursting at {@code at}: everyone in it without their fruit, struck and thrown, the Conqueror's lightning out of it. */
    static void burst(ServerPlayer player, Vec3 at, Vec3 way, double radius, double damage, double knock, boolean seen) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        for (LivingEntity body : PikaMoves.foes(player, at, radius)) {
            YamiSeal.seal(player, body, 20);
        }
        State s = state(player);
        s.striking++;
        try {
            UoMoves.explode(player, level, at, way, radius, might(player, damage), 0, knock);
        } finally {
            s.striking--;
        }
        if (seen) {
            fx(player, YamiClock.BURST, seed(), at, way, radius, 0);
            sound(player, at, YamiSounds.BURST, (float) Math.min(3.0, 0.8 + radius * 0.25), (float) Math.max(0.8, 1.15 - radius * 0.04));
        }
    }

    /** Any way at all, no longer than {@code most} along each axis. */
    static Vec3 any(ServerPlayer player, double most) {
        net.minecraft.util.RandomSource random = player.m_217043_();
        return new Vec3((random.m_188500_() * 2.0 - 1.0) * most, (random.m_188500_() * 2.0 - 1.0) * most, (random.m_188500_() * 2.0 - 1.0) * most);
    }

    static void feed(ServerPlayer player, double worth) {
        if (worth > 0.0) {
            state(player).hoard.feed(worth);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int ability) {
        boolean tremor = Tremor.has(player);
        FruitMove move = tremor ? YamiKit.both(ability) : YamiKit.pressed(ability);
        if (move == null || player.m_20159_() || com.hexhaki.piece.FruitSea.taken(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (TremorMoves.owns(move)) {
            TremorMoves.press(player, s, move, ability, now);
            return;
        }
        if (s.act != null) {
            return;
        }
        if (s.grip != null && (s.key == NONE || s.down == YamiKit.VORTEX && move != YamiKit.VORTEX) && s.grip.follow(move, now)) {
            return;
        }
        if (move == YamiKit.SINGULARITY && s.ball != null && s.ball.sooner()) {
            return;
        }
        if (move == YamiKit.AWAKEN && s.world != null) {
            s.world.sooner();
            return;
        }
        if (busy(s, now) || !MoveRests.ready(player, move)) {
            return;
        }
        if (move == YamiKit.SINGULARITY) {
            YamiBall.press(player, s, List.of());
        } else if (move == YamiKit.AWAKEN) {
            if (awake(player)) {
                YamiWorld.open(player, s);
            } else if (s.hoard.full()) {
                awaken(player, s, now);
            } else {
                Say.hint(player, Say.Look.EVENT, "The Hoard holds " + (int) s.hoard.held() + " of 100: swallow more to wake the dark");
            }
        } else {
            s.key = ability;
            s.down = move;
            s.since = now;
            s.holding = false;
            s.drank = false;
            if (move == YamiKit.VORTEX) {
                s.had.clear();
                animate(player, "yami_reach");
                sound(player, palm(player), YamiSounds.CALL, 0.9F, 1.08F);
            } else if (move == YamiKit.SINK) {
                sink(player, s, now);
            }
        }
    }

    static void release(ServerPlayer player, int ability) {
        State s = STATES.get(player.m_20148_());
        if (s != null) {
            TremorMoves.release(s, ability);
        }
        if (s == null || s.key != ability || ability == NONE) {
            return;
        }
        FruitMove move = s.down;
        boolean held = s.holding;
        s.key = NONE;
        s.holding = false;
        long now = now(player);
        if (move == YamiKit.VORTEX) {
            if (held) { // let go of before its time it takes nobody, and whoever hangs from the hand is free
                shut(player, s, false);
                if (s.grip != null) {
                    s.grip.open();
                }
            } else {
                rip(player, s);
            }
        } else if (move == YamiKit.HOLE) {
            if (held) {
                YamiHole.shut(s);
            } else {
                YamiHole.aimed(player);
            }
        } else if (move == YamiKit.LIBERATION) {
            if (held) {
                YamiFall.fall(player, s);
            } else {
                YamiFall.torrent(player, s, false);
            }
        } else if (move == YamiKit.SINK && s.underSince >= 0) {
            if (held) {
                rise(player, s);
            } else {
                s.warp = true;
                if (now - s.underSince >= YamiClock.SINKS) {
                    warp(player, s);
                }
            }
        }
    }

    /** The use button, which is the stolen tremor's: down ({@code down}) or up. */
    static void use(ServerPlayer player, boolean down) {
        if (!down) {
            State s = STATES.get(player.m_20148_());
            if (s != null) {
                TremorMoves.release(s, TremorMoves.USE);
            }
        } else if (Tremor.has(player) && !player.m_20159_() && !com.hexhaki.piece.FruitSea.taken(player)) {
            TremorMoves.press(player, state(player), YamiKit.BLACK_QUAKE, TremorMoves.USE, now(player));
        }
    }

    /** A key still down after a tap's time: its held move begins. */
    private static void held(ServerPlayer player, State s, long now) {
        s.holding = true;
        FruitMove move = s.down;
        if (move == YamiKit.VORTEX) {
            open(player, s, now);
        } else if (move == YamiKit.HOLE) {
            YamiHole.spread(player, s);
        } else if (move == YamiKit.LIBERATION) {
            YamiFall.call(player, s, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Z: Black Vortex

    /** Tapped: an arm of it takes the one aimed at and rips them in. */
    private static void rip(ServerPlayer player, State s) {
        LivingEntity body = PikaMoves.aimed(player, YamiClock.REACH, 0.05);
        animate(player, "yami_rip");
        sound(player, palm(player), YamiSounds.REACH, 1.2F, 1.0F);
        ConquerorAura.mixed(player, palm(player), 1.4, 4, -1.0, true);
        if (body != null && holdable(player, body) && CrowdControl.allow(body, player, YamiClock.GRIP)) {
            cool(player, YamiKit.VORTEX);
            strike(player, body, RIP_DAMAGE, null, false);
            take(player, s, List.of(body), false);
            return;
        }
        s.busyUntil = now(player) + 7;
        Mouths.shut(player.m_9236_(), player.m_19879_());
        Vec3 at = body != null ? middle(body) : PikaMoves.point(player, 18.0);
        fx(player, YamiClock.HOLD, 0, palm(player), at, 0.0, 9);
        if (body != null) {
            // too great to be moved: it bites into them, and their powers are gone all the same
            cool(player, YamiKit.VORTEX);
            YamiSeal.seal(player, body, YamiClock.SEAL);
            strike(player, body, CRUSH_DAMAGE, null, true);
            feed(player, Hoard.BODY * 0.5);
        } else if (s.drank) {
            cool(player, YamiKit.VORTEX);
        } else {
            missed(player, YamiKit.VORTEX, 20);
        }
    }

    /** {@code bodies} in the darkness' grip, the first of them by the neck ({@code here}: already in the hand, not still on their way). */
    static void take(ServerPlayer player, State s, List<LivingEntity> bodies, boolean here) {
        long now = now(player);
        for (LivingEntity body : bodies) {
            YamiSeal.seal(player, body, YamiClock.SEAL + YamiClock.GRIP_HELD);
            Clashes.stagger(body, now, 12);
            fx(player, YamiClock.HOLD, body.m_19879_(), palm(player), middle(body), 1.0, YamiClock.GRIP_HELD + 40);
        }
        feed(player, Hoard.BODY * bodies.size());
        s.grip = new Grip(player, s, bodies, here);
        UoMoves.live(s.grip);
    }

    /** Held: the vortex opens before the palm. */
    private static void open(ServerPlayer player, State s, long now) {
        s.vortexSince = now;
        s.caughtSince = -1;
        animate(player, "yami_vortex");
        fx(player, YamiClock.VORTEX, YamiClock.OPEN);
        sound(player, mouth(player), YamiSounds.VORTEX, 1.6F, 1.0F);
        ConquerorAura.mixed(player, mouth(player), 2.4, 6, -1.0);
    }

    /** Whether powers go down the vortex now: from the moment the key is down until it has shut. */
    static boolean drinks(State s) {
        return s.vortexSince >= 0 || s.key != NONE && !s.holding && s.down == YamiKit.VORTEX;
    }

    /**
     * {@code by}'s power, {@code radius} wide and about to do {@code damage}, goes down the vortex from where it was met; whoever sent it
     * is without their fruit for it, near enough. One that goes on and on (a beam) is swallowed again every few ticks.
     */
    static void drink(ServerPlayer player, Entity by, Vec3 from, double radius, double damage) {
        State s = state(player);
        long now = now(player);
        Long last = s.had.get(by.m_19879_());
        if (last != null && now - last < YamiClock.SWALLOWS) {
            return;
        }
        s.had.put(by.m_19879_(), now);
        s.drank = true;
        feed(player, last == null ? Hoard.blow(damage) : Hoard.SHOT);
        Vec3 mouth = mouth(player);
        double heap = YamiClock.heap(radius, damage);
        fx(player, YamiClock.GULP, 0, from, mouth, heap, 0);
        sound(player, mouth, YamiSounds.GULP, (float) (1.0 + 0.4 * heap), (float) (1.2 - 0.12 * heap));
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), mouth, 1.5 + heap);
        if (by instanceof LivingEntity body && body.m_9236_() == player.m_9236_() && FruitUtil.foe(player, body)
            && middle(body).m_82554_(mouth) <= wide(player, YamiClock.DRAWS)) {
            YamiSeal.seal(player, body, 24);
        }
    }

    /** One tick of it: everyone ahead drawn to its mouth, those in it chewed. */
    private static void draw(ServerPlayer player, State s, long now) {
        long age = now - s.vortexSince;
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 mouth = mouth(player);
        double reach = wide(player, YamiClock.DRAWS);
        double cos = Math.cos(Math.toRadians(YamiClock.WIDE));
        int left = 32;
        boolean coming = false;
        for (LivingEntity body : PikaMoves.foes(player, eye.m_82549_(look.m_82490_(reach * 0.5)), reach * 0.62)) {
            Vec3 middle = middle(body);
            Vec3 rel = middle.m_82546_(eye);
            double far = rel.m_82553_();
            Vec3 to = mouth.m_82546_(middle);
            double off = to.m_82553_();
            if (off > 3.0 && (far > reach || rel.m_82526_(look) < cos * far) || !PikaMoves.seen(player, eye, middle) || left-- <= 0) {
                continue;
            }
            YamiSeal.seal(player, body, 24);
            if (off <= 2.2 + body.m_20205_() * 0.5) {
                if (age % 8 == 0) {
                    strike(player, body, CHEW_DAMAGE, null, false);
                }
                feed(player, Hoard.SINKING);
                if (s.caughtSince < 0 && holdable(player, body)) {
                    s.caughtSince = now;
                }
            } else if (off < 13.0) {
                coming = true;
            }
            if (off > 0.4 && !CrewServer.mates(player, body)) {
                Vec3 pull = to.m_82490_(YamiClock.draws(off) / off);
                JikiMoves.push(body, off > 2.0 ? pull.m_82520_(0.0, 0.06, 0.0) : pull.m_82490_(0.7));
                body.f_19789_ = 0.0F;
            }
        }
        if (age % YamiSounds.DRAWS == YamiSounds.DRAWS / 2) {
            sound(player, mouth, YamiSounds.DRAW, 1.2F, 0.97F + 0.03F * (age / YamiSounds.DRAWS % 3));
            ShipStrikes.ahead(player, 8.0, YamiClock.WIDE, might(player, 6.0));
        }
        long caught = s.caughtSince < 0 ? -1 : now - s.caughtSince;
        if (age >= YamiClock.OPEN || caught >= (coming ? YamiClock.CAUGHT_MOST : YamiClock.CAUGHT)) {
            shut(player, s, true);
        }
    }

    /**
     * It shuts. Held until there is somebody in its mouth it {@code takes} them: the nearest has the hand round their neck now, for as long as
     * the key stays down. Let go of sooner it takes nobody: whoever was on their way is free.
     */
    private static void shut(ServerPlayer player, State s, boolean takes) {
        if (s.vortexSince < 0) {
            return;
        }
        s.vortexSince = -1;
        Mouths.shut(player.m_9236_(), player.m_19879_());
        Vec3 mouth = mouth(player);
        List<LivingEntity> in = new ArrayList<>();
        for (LivingEntity body : takes ? PikaMoves.foes(player, mouth, 3.4) : List.<LivingEntity>of()) {
            if (holdable(player, body)) {
                in.add(body);
            }
        }
        in.sort(Comparator.comparingDouble(body -> middle(body).m_82554_(mouth)));
        in.removeIf(body -> !CrowdControl.allow(body, player, YamiClock.GRIP));
        if (in.size() > YamiClock.MOST_HELD) {
            in = new ArrayList<>(in.subList(0, YamiClock.MOST_HELD));
        }
        fx(player, YamiClock.VORTEX_OFF, 0, mouth, player.m_20154_(), in.isEmpty() ? 0.0 : 1.0, 0);
        sound(player, mouth, YamiSounds.SHUT, 1.5F, 1.0F);
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), mouth, 2.2);
        cool(player, YamiKit.VORTEX);
        if (in.isEmpty()) {
            s.key = NONE;
            s.holding = false;
            animate(player, "yami_close");
            s.busyUntil = now(player) + 5;
            return;
        }
        for (LivingEntity body : in) {
            strike(player, body, RIP_DAMAGE, null, false);
        }
        take(player, s, in, true);
    }

    /** Where the feet of {@code body} are as it hangs by the neck from {@code player}'s right hand, {@code high} over the ground they stand on. */
    static Vec3 hangs(ServerPlayer player, LivingEntity body, double high) {
        Vec3 ahead = flat(player);
        Vec3 at = player.m_20182_().m_82549_(ahead.m_82490_(YamiClock.ARM + Math.max(0.0, body.m_20205_() - 0.6) * 0.5))
            .m_82549_(MeraMoves.side(ahead).m_82490_(YamiClock.SIDE)); // before the shoulder of the arm that holds them
        return new Vec3(at.f_82479_, player.m_20186_() + Math.max(0.0, high - YamiClock.NECK * body.m_20206_()), at.f_82481_);
    }

    /**
     * Whoever the darkness has in its grip: on their way in, then the first of them lifted off the ground by the neck and hanging from the
     * hand, the rest close round, all of them out of their senses. Held as long as they can be they are kicked in the chest; the key let go
     * of sooner, or pressed again after a tap, the hand opens and they are free ({@link #open}); another key uses them otherwise
     * ({@link #follow}).
     */
    static final class Grip implements UoMoves.Live {
        final ServerPlayer player;
        final State s;
        final ServerLevel level;
        final List<LivingEntity> bodies;
        final long born;
        boolean near;
        long caught;
        long until;
        /** Let go of: the hand opens as soon as they have hung there long enough to be seen. */
        boolean going;
        long kicking = -1;
        boolean over;

        Grip(ServerPlayer player, State s, List<LivingEntity> bodies, boolean here) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.bodies = new ArrayList<>(bodies);
            this.born = this.level.m_46467_();
            if (here) {
                this.arrive(this.born);
            }
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public ServerPlayer user() {
            return this.player;
        }

        private void arrive(long now) {
            this.near = true;
            this.caught = now;
            this.until = now + (this.s.key != NONE ? YamiClock.GRIP_HELD : YamiClock.GRIP);
            animate(this.player, "yami_grip");
            sound(this.player, palm(this.player), YamiSounds.CATCH, 1.3F, 1.0F);
            ConquerorAura.mixed(this.player, palm(this.player), 1.8, 5, -1.0, true);
            for (int i = 0; i < this.bodies.size(); i++) {
                LivingEntity body = this.bodies.get(i);
                fx(this.player, YamiClock.NECKED, body.m_19879_(), body.m_20182_(), Vec3.f_82478_, i == 0 ? 1.0 : 0.0, YamiClock.GRIP_HELD + 20);
                if (body instanceof ServerPlayer held) {
                    animate(held, "yami_choked");
                }
            }
        }

        @Override
        public boolean tick(long now) {
            if (this.over) {
                return true;
            }
            this.bodies.removeIf(body -> {
                boolean gone = !body.m_6084_() || body.m_213877_() || body.m_9236_() != this.level;
                if (gone) {
                    fx(this.player, YamiClock.LOOSE, body.m_19879_(), middle(body), Vec3.f_82478_, 0.0, 0);
                }
                return gone;
            });
            if (this.bodies.isEmpty() || !this.player.m_6084_() || this.player.m_213877_() || this.player.m_9236_() != this.level) {
                this.loose();
                return true;
            }
            double most = 0.0;
            for (int i = 0; i < this.bodies.size(); i++) {
                LivingEntity body = this.bodies.get(i);
                Vec3 want = this.place(i, now);
                Vec3 to = want.m_82546_(body.m_20182_());
                double off = to.m_82553_();
                most = Math.max(most, off);
                boolean there = off <= YamiClock.RIP;
                PhoenixMoves.place(body, there ? want : body.m_20182_().m_82549_(to.m_82490_(YamiClock.RIP / off)), there ? Vec3.f_82478_ : to.m_82490_(0.6 / off));
                this.stun(body, now);
            }
            if (!this.near && (most <= YamiClock.RIP || now - this.born > 17)) {
                this.arrive(now);
            }
            if (this.near && this.going && this.kicking < 0 && now - this.caught >= YamiClock.GRIP_LEAST) {
                this.loose();
                this.s.busyUntil = now + 5;
                animate(this.player, "yami_close");
                return true;
            }
            if (this.near && this.kicking < 0 && now >= this.until) {
                this.kicking = now;
                animate(this.player, "yami_kick");
                sound(this.player, palm(this.player), YamiSounds.REACH, 0.8F, 1.2F);
            }
            if (this.kicking >= 0 && now - this.kicking >= YamiClock.KICKS) {
                this.kick();
                return true;
            }
            return false;
        }

        /** Nothing left in them: no step, no blow, no key, no aim; a mob hangs with its face to whoever holds it. */
        private void stun(LivingEntity body, long now) {
            Pins.pin(body, now + 3);
            if (now % 8 == 0) {
                Clashes.stagger(body, now, 12);
            }
            if (body instanceof ServerPlayer held) {
                held.m_5810_();
                PieceNetwork.sendTo(held, new com.hexhaki.piece.network.S2CLock(-4));
            } else if (this.near) {
                Vec3 to = this.player.m_20182_().m_82546_(body.m_20182_());
                float yaw = (float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_));
                body.m_146922_(yaw);
                body.f_20883_ = yaw;
                body.m_5616_(yaw);
                body.m_146926_(0.0F);
            }
        }

        /** Where the feet of the {@code i}th are: the first hangs by the neck from the hand, the rest close round and behind. */
        private Vec3 place(int i, long now) {
            LivingEntity body = this.bodies.get(i);
            if (i == 0) {
                return hangs(this.player, body, this.kicking >= 0 ? YamiClock.lowered(now - this.kicking) : YamiClock.neck(this.near ? now - this.caught : 0.0));
            }
            Vec3 ahead = flat(this.player);
            int pair = (i + 1) / 2;
            double out = YamiClock.ARM + Math.max(0.0, body.m_20205_() - 0.6) * 0.5;
            Vec3 at = this.player.m_20182_().m_82549_(ahead.m_82490_(out)).m_82549_(MeraMoves.side(ahead).m_82490_((i % 2 == 0 ? -1.05 : 1.05) * pair)).m_82549_(ahead.m_82490_(0.7 * pair));
            return new Vec3(at.f_82479_, this.player.m_20186_() + 0.35, at.f_82481_);
        }

        /** The next key, with them in the grip; true when it meant something to it. */
        boolean follow(FruitMove move, long now) {
            if (!this.near || this.over || this.kicking >= 0) {
                return true; // still on their way in, or already on their way out: nothing else meanwhile
            }
            if (move == YamiKit.VORTEX) {
                this.open();
            } else if (move == YamiKit.HOLE) {
                this.slam();
            } else if (move == YamiKit.SINGULARITY) {
                if (!MoveRests.ready(this.player, move) || this.s.ball != null) {
                    return true;
                }
                List<LivingEntity> in = List.copyOf(this.bodies);
                this.let();
                YamiBall.press(this.player, this.s, in);
            } else if (move == YamiKit.LIBERATION) {
                if (MoveRests.ready(this.player, move)) {
                    this.loose();
                    YamiFall.torrent(this.player, this.s, true);
                }
            } else if (move == YamiKit.SINK && MoveRests.ready(this.player, move)) {
                this.loose();
                return false; // let go of, and gone
            }
            return true;
        }

        /** The hand opens: as soon as they have been seen hanging there they are free, with nothing more done to them. Too late once the kick is drawn up. */
        void open() {
            this.going = true;
        }

        /** Out of the grip without a word: what comes next has them. */
        private void let() {
            this.over = true;
            this.s.grip = null;
            if (this.s.key != NONE && this.s.down == YamiKit.VORTEX) {
                this.s.key = NONE;
                this.s.holding = false;
            }
            for (LivingEntity body : this.bodies) {
                Pins.unpin(body);
                if (this.near && body instanceof ServerPlayer held && held.m_6084_()) {
                    animate(held, "yami_freed");
                }
                fx(this.player, YamiClock.LOOSE, body.m_19879_(), middle(body), Vec3.f_82478_, 0.0, 0);
            }
        }

        void loose() {
            if (!this.over) {
                this.let();
            }
        }

        /** A fist through them. */
        void punch() {
            Vec3 look = this.player.m_20154_();
            Vec3 at = middle(this.bodies.get(0));
            this.let();
            this.s.busyUntil = now(this.player) + 7;
            animate(this.player, "yami_punch");
            burst(this.player, at, look, 3.3, PUNCH_DAMAGE, 2.5, true);
            sound(this.player, at, YamiSounds.CRUSH, 1.5F, 1.0F);
            Impact.quake(this.level, at, 18.0, 0.7F, 9);
        }

        /** Driven into the ground ahead, which opens under them. */
        private void slam() {
            Vec3 ahead = this.player.m_20182_().m_82549_(flat(this.player).m_82490_(3.0));
            Vec3 ground = ItoMoves.ground(this.level, ahead, 2.0, 12.0);
            Vec3 at = ground != null ? ground : ahead;
            List<LivingEntity> in = List.copyOf(this.bodies);
            this.let();
            this.s.busyUntil = now(this.player) + 9;
            animate(this.player, "yami_slam");
            for (int i = 0; i < in.size(); i++) {
                LivingEntity body = in.get(i);
                double a = i * 2.4;
                double out = i == 0 ? 0.0 : 0.9;
                PhoenixMoves.place(body, at.m_82520_(Math.cos(a) * out, 0.1, Math.sin(a) * out), new Vec3(0.0, -1.2, 0.0));
                strike(this.player, body, SLAM_DAMAGE, new Vec3(0.0, -1.2, 0.0), true);
            }
            Impact.quake(this.level, at, 18.0, 0.8F, 10);
            YamiHole.pit(this.player, at);
        }

        /**
         * The foot in their chest: the dark driven out of their back, and they are off, tumbling, straight and then falling, through what
         * is thin enough to break; whoever stands right behind them has the blow as well.
         */
        private void kick() {
            List<LivingEntity> in = List.copyOf(this.bodies);
            LivingEntity first = in.get(0);
            Vec3 look = this.player.m_20154_();
            Vec3 ahead = flat(this.player);
            Vec3 way = ahead.m_82520_(0.0, Math.max(0.14, Math.min(0.6, look.f_82480_ + 0.2)), 0.0).m_82541_();
            Vec3 chest = middle(first);
            this.let();
            this.s.busyUntil = now(this.player) + 8;
            sound(this.player, chest, YamiSounds.KICK, 1.7F, 1.0F);
            Impact.quake(this.level, chest, 20.0, 0.9F, 10);
            ConquerorAura.exploded(this.player, this.level, chest, 2.4);
            strike(this.player, first, KICK_DAMAGE, null, true);
            if (first.m_6084_()) {
                Vec3 off = way.m_82490_(YamiClock.KICK_SPEED);
                Knockdowns.knocked(first, off, 0, true);
                PikaMoves.Launch launch = new PikaMoves.Launch(this.level, this.player, first, way, YamiClock.KICK_SPEED);
                launch.straight = YamiClock.KICK_LINE;
                launch.tumbling = true;
                launch.stopped = (by, at) -> burst(by, at, way.m_82490_(-1.0), 2.6, SLAM_DAMAGE, 0.6, true);
                UoMoves.live(launch);
                fx(this.player, YamiClock.KICKED, first.m_19879_(), chest, off, 1.0, YamiClock.KICK_TRAIL);
            } else {
                fx(this.player, YamiClock.KICKED, 0, chest, way.m_82490_(YamiClock.KICK_SPEED), 1.0, 1);
            }
            for (int i = 1; i < in.size(); i++) {
                LivingEntity body = in.get(i);
                Vec3 out = new Vec3(body.m_20185_() - this.player.m_20185_(), 0.0, body.m_20189_() - this.player.m_20189_());
                out = (out.m_82556_() < 1.0E-6 ? ahead : out.m_82541_()).m_82490_(1.6).m_82520_(0.0, 0.45, 0.0);
                if (strike(this.player, body, CRUSH_DAMAGE, out, true) && body.m_6084_()) {
                    Knockdowns.knocked(body, out, 0, true);
                }
            }
            for (LivingEntity body : PikaMoves.foes(this.player, chest.m_82549_(way.m_82490_(2.4)), 2.4)) {
                if (!in.contains(body)) {
                    strike(this.player, body, SLAM_DAMAGE, way.m_82490_(1.5), true);
                }
            }
        }
    }

    /** Ahead of {@code player}, along the ground. */
    static Vec3 flat(ServerPlayer player) {
        double yaw = Math.toRadians(player.m_146908_());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    // ------------------------------------------------------------------------------------------------------ V: Sink

    /** Down into it: nobody can touch what is not there. */
    private static void sink(ServerPlayer player, State s, long now) {
        s.underSince = now;
        s.warp = false;
        animate(player, "yami_sink");
        fx(player, YamiClock.UNDER, YamiClock.UNDER_MOST);
        sound(player, player.m_20182_(), YamiSounds.SINK, 1.0F, 1.0F);
        ConquerorAura.mixed(player, player.m_20182_().m_82520_(0.0, 0.6, 0.0), 1.4, 4, 0.6);
    }

    private static void under(ServerPlayer player, State s, long now) {
        long age = now - s.underSince;
        player.f_19789_ = 0.0F;
        if (age >= YamiClock.SINKS) {
            player.m_7292_(new MobEffectInstance(MobEffects.f_19609_, 6, 0, false, false, false));
            player.m_7292_(new MobEffectInstance(MobEffects.f_19596_, 6, 5, false, false, false));
        }
        if (age % 8 == 2) {
            for (Mob mob : player.m_9236_().m_6443_(Mob.class, player.m_20191_().m_82400_(24.0), mob -> mob.m_5448_() == player)) {
                mob.m_6710_(null); // they have lost sight of whom they were after
            }
        }
        if (s.warp && age >= YamiClock.SINKS) {
            warp(player, s);
        } else if (age >= YamiClock.UNDER_MOST) {
            s.key = NONE;
            s.holding = false;
            rise(player, s);
        }
    }

    /** Up where the eye looks: behind whoever is there, or on the ground it meets. */
    private static void warp(ServerPlayer player, State s) {
        Vec3 look = player.m_20154_();
        LivingEntity body = PikaMoves.aimed(player, YamiClock.SINK_RANGE, 0.03);
        Vec3 to;
        if (body != null) {
            Vec3 past = body.m_20182_().m_82546_(player.m_20182_());
            past = new Vec3(past.f_82479_, 0.0, past.f_82481_);
            past = past.m_82556_() < 1.0E-6 ? look : past.m_82541_();
            to = PikaMoves.room(player, body.m_20182_(), body.m_20182_().m_82549_(past.m_82490_(1.5 + body.m_20205_() * 0.5)));
        } else {
            Vec3 at = PikaMoves.point(player, YamiClock.SINK_RANGE);
            Vec3 ground = ItoMoves.ground((ServerLevel) player.m_9236_(), at.m_82546_(look.m_82490_(0.4)), 1.0, 4.0);
            to = MeraMoves.room(player, ground != null ? ground : at.m_82520_(0.0, -0.9, 0.0), look);
        }
        if (to != null) {
            player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
            if (body != null) {
                // turned to face them as it comes up
                double dx = body.m_20185_() - to.f_82479_;
                double dz = body.m_20189_() - to.f_82481_;
                float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                player.f_8906_.m_9774_(to.f_82479_, to.f_82480_, to.f_82481_, yaw, 0.0F);
            }
        }
        rise(player, s);
    }

    /** Out of the ground again, in a burst of it. */
    private static void rise(ServerPlayer player, State s) {
        surface(player, s);
        cool(player, YamiKit.SINK);
        s.busyUntil = now(player) + 5;
        animate(player, "yami_rise");
        sound(player, player.m_20182_(), YamiSounds.RISE, 1.3F, 1.0F);
        burst(player, player.m_20182_().m_82520_(0.0, 0.6, 0.0), new Vec3(0.0, 1.0, 0.0), wide(player, YamiClock.RISE_SIZE), RISE_DAMAGE, 1.3, false);
    }

    private static void surface(ServerPlayer player, State s) {
        s.underSince = -1;
        s.warp = false;
        player.m_21195_(MobEffects.f_19609_);
        player.m_21195_(MobEffects.f_19596_);
        player.f_19789_ = 0.0F;
        fx(player, YamiClock.RISE, 0, player.m_20182_(), Vec3.f_82478_, YamiClock.RISE_SIZE, 0);
    }

    // ------------------------------------------------------------------------------------------------------ N: The Dark Awakens

    private static void awaken(ServerPlayer player, State s, long now) {
        s.awakeUntil = now + YamiClock.AWAKE_FOR;
        s.busyUntil = now + YamiClock.AWAKENS;
        s.hoard.spend(true);
        animate(player, "yami_awaken");
        fx(player, YamiClock.AWAKE, YamiClock.AWAKE_FOR);
        sound(player, player.m_20182_(), YamiSounds.AWAKEN, 3.0F, 1.0F);
        MoveRests.start(player, YamiKit.AWAKEN, ASKED);
        MoveRests.brief(player, YamiKit.AWAKEN, 60);
        FruitServer.sync(player);
        later(player, 15, () -> {
            player.m_5634_(12.0F);
            Impact.quake((ServerLevel) player.m_9236_(), player.m_20182_(), 32.0, 0.9F, 16);
            burst(player, player.m_20182_().m_82520_(0.0, 1.0, 0.0), new Vec3(0.0, 1.0, 0.0), 7.5, WAKE_DAMAGE, 2.2, true);
        });
    }

    /** The awakening is over (its time up, or its fist closed): it rests. */
    static void sleep(ServerPlayer player, State s) {
        if (s.awakeUntil < 0) {
            return;
        }
        s.awakeUntil = -1;
        fx(player, YamiClock.AWAKE_OFF, 0);
        cool(player, YamiKit.AWAKEN);
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (s.key != NONE && !s.holding && now - s.since >= YamiClock.TAP) {
            held(player, s, now);
        }
        if (drinks(s)) {
            Vec3 mouth = mouth(player);
            Mouths.open(player.m_9236_(), player.m_19879_(), mouth, player.m_20154_(), by -> FruitUtil.foe(player, by));
            double worth = YamiSeal.swallow(player, mouth, YamiClock.MOUTH_SIZE + 0.8, YamiClock.DRAWN_IN, 14.0);
            s.drank |= worth > 0.0;
            feed(player, worth);
        }
        if (s.vortexSince >= 0) {
            draw(player, s, now);
        }
        TremorMoves.tick(s, now);
        if (s.callSince >= 0) {
            YamiFall.calling(player, s, now);
        }
        if (s.underSince >= 0) {
            under(player, s, now);
        }
        if (s.awakeUntil >= 0) {
            s.hoard.feed(0.04);
            if (now >= s.awakeUntil && s.world == null) {
                sleep(player, s);
            }
        }
        if (Math.abs(s.hoard.held() - s.told) >= 2.5 || now % 40 == Math.floorMod(player.m_19879_(), 40)) {
            mood(player);
        }
    }

    /** What everybody near is told of {@code player} now and then: what the Hoard holds, whether the dark is awake, whether the tremor is theirs. */
    static void mood(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        s.told = s.hoard.held();
        fx(player, YamiClock.MOOD, Tremor.has(player) ? 1 : 0, player.m_20182_(), Vec3.f_82478_, s.told, s.awakeUntil < 0 ? 0 : (int) Math.max(0, s.awakeUntil - now));
    }

    /** Whatever is under way ends where it is (the sea, powers off, a stun, another's darkness); the Hoard and the awakening stay. */
    static void end(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        s.key = NONE;
        s.holding = false;
        if (s.act != null) {
            TremorMoves.Act act = s.act;
            s.act = null;
            act.drop();
        }
        if (s.grip != null) {
            s.grip.loose();
        }
        if (s.vortexSince >= 0) {
            s.vortexSince = -1;
            s.caughtSince = -1;
            fx(player, YamiClock.VORTEX_OFF, 0, mouth(player), player.m_20154_(), 0.0, 0);
        }
        if (s.spread != null) {
            YamiHole.shut(s);
        }
        if (s.callSince >= 0) {
            s.callSince = -1;
            fx(player, YamiClock.CALL_OFF, 0);
        }
        if (s.underSince >= 0) {
            surface(player, s);
        }
        Mouths.shut(player.m_9236_(), player.m_19879_());
        if (s.ball != null && (s.ball.inHands() || com.hexhaki.piece.FruitSea.taken(player))) {
            s.ball.drop();
        }
        if (s.world != null) {
            s.world.drop();
        }
    }

    static void forget(ServerPlayer player) {
        end(player);
        State s = STATES.remove(player.m_20148_());
        if (s != null && s.awakeUntil >= 0) {
            fx(player, YamiClock.AWAKE_OFF, 0);
        }
    }

    static void clear() {
        STATES.clear();
        Mouths.clear(false);
    }

    // ------------------------------------------------------------------------------------------------------ blows

    /**
     * A blow about to land: on somebody who is under, it finds nobody; on one whose vortex is open, from ahead, it is swallowed; and by the eater on whom they hold, it is
     * the fist through them.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void darkStruck(LivingAttackEvent event) {
        if (STATES.isEmpty() || event.isCanceled()) {
            return;
        }
        if (event.getSource().m_7639_() instanceof ServerPlayer by) {
            State s = STATES.get(by.m_20148_());
            if (s != null && s.grip != null && s.striking == 0 && s.grip.near && !s.grip.over && s.grip.bodies.contains(event.getEntity())
                && event.getSource().m_7640_() == by) {
                event.setCanceled(true);
                if (s.grip.kicking < 0) {
                    s.grip.punch();
                }
                return;
            }
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.underSince >= 0) {
            event.setCanceled(true);
        } else if (drinks(s) && event.getSource().m_7639_() != null && event.getSource().m_7639_() != player && event.getAmount() > 0.0F) {
            Entity by = event.getSource().m_7640_() != null ? event.getSource().m_7640_() : event.getSource().m_7639_();
            Vec3 from = by.m_20182_().m_82520_(0.0, by.m_20206_() * 0.5, 0.0);
            if (from.m_82546_(player.m_146892_()).m_82526_(player.m_20154_()) >= 0.0) {
                event.setCanceled(true);
                drink(player, event.getSource().m_7639_(), from, 0.0, event.getAmount());
            }
        }
    }

    /** Darkness draws blows in as it draws in all else: every one of them lands on its eater a fifth harder. */
    @SubscribeEvent
    public static void drawnIn(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().m_7639_() != null && event.getSource().m_7639_() != player && eater(player)) {
            event.setAmount(event.getAmount() * YamiKit.DRAWN_IN);
        }
    }

    /** Nobody strikes from under the ground. */
    @SubscribeEvent
    public static void darkStrikes(AttackEntityEvent event) {
        if (!STATES.isEmpty() && event.getEntity() instanceof ServerPlayer player) {
            State s = STATES.get(player.m_20148_());
            if (s != null && s.underSince >= 0) {
                event.setCanceled(true);
            }
        }
    }
}
