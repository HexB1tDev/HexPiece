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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.NearGame;
import com.hexhaki.piece.npc.NearLines;
import com.hexhaki.piece.npc.RomanceRules;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaRomance;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A kiss or a hug asked for on the talk's romance page (npc/SeaTalk), acted out: the partner walks up to the player, and the two of them play
 * a scene together (npc/Kiss: the partner's half its gesture, the player's a clip of the whole body), brought face to face, held still and
 * filmed on the player's own screen (client/npc/KissFx), its line after. Asked for, it happens by itself once they are together, but for
 * the kiss on the lips: the partner leans in and waits, and it lasts for as long as the player holds the sneak key. One that comes to the
 * player of its own accord (server/Hearts) waits the same way, and a right click answers it too, as it
 * does one that comes to ask for something (server/LongingServer). A blow to either ends it at once; a pirate or a Marine drops it the moment it has a foe, a
 * townsperson when it runs.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RomanceActs {
    enum Stage {
        WALK, WAIT, SCENE, PLAY
    }

    static final class Act {
        final UUID player;
        Kiss kiss;
        long began;
        Stage stage = Stage.WALK;
        long since;
        /** When it last went on (an act whose partner is gone from the world goes on no more). */
        long seen;
        /** Whether the sneak key has been up since it leaned in (one held down from before is no answer). */
        boolean up;
        /** Answered by a right click ({@link #answer}). */
        boolean answered;
        boolean said;
        /** Come of its own accord (server/Hearts): left hanging, it minds nothing. */
        boolean own;
        /** What it has come to ask for (server/LongingServer), and the word it asks with; null: nothing but a kiss. */
        Longing.Ask ask;
        String word;
        /** The way the player faces in the scene, and where the partner stood as it began. */
        float yaw;
        Vec3 from = Vec3.f_82478_;
        Gesture playing = Gesture.NONE;
        /** Hand in hand (npc/NearGame): one thing after another, until they let go; null for a single kiss. What the player's key asked for next. */
        NearGame near;
        Kiss next;
        boolean leaves;
        /** What has come of the scene under way, and whether it is the partner's own idea. */
        NearGame.Event came = NearGame.Event.NONE;
        boolean theirs;
        /** Whether the kiss now ending was held till it was a wild one ({@link Kiss#heat}): there is a word for that. */
        boolean wild;
        /** Whether the first words of it have been said. */
        boolean met;
        /** Whether the player's screen has been told that it is over ({@link #end}). */
        boolean told;
        /** What they play out after what they play now, one after another ({@link #plays}). */
        java.util.ArrayDeque<Step> then;
        /** What they say as they stand there and ask, in place of the usual word (null: that). */
        Runnable says;
        /** A kiss the player leaned in for ({@link #takes}): their word of it in place of the usual one, and what comes of it once it is over (null: nothing). */
        Runnable tells;
        Runnable after;

        Act(UUID player, Kiss kiss, long began) {
            this.player = player;
            this.kiss = kiss;
            this.began = began;
        }
    }

    /** The trust that comes of being hand in hand until they are warm through, once a day. */
    private static final int NEAR_REGARD = 6;
    private static final String NEAR_DAY = "Near";
    static final Map<Integer, Act> ACTS = WorldMemory.of(new HashMap<>());
    /** The players whose bodies a scene holds upright, each with the scene. */
    static final Map<UUID, Act> UPRIGHT = WorldMemory.of(new HashMap<>());

    private RomanceActs() {
    }

    /** {@code npc} comes to {@code player} for {@code kiss} (or the hug). */
    public static void start(ServerPlayer player, LivingEntity npc, Kiss kiss) {
        ACTS.put(npc.m_19879_(), new Act(player.m_20148_(), kiss, npc.m_9236_().m_46467_()));
    }

    /** {@code npc} comes to {@code player} and the two of them take each other's hands: what comes of it is the player's keys' to say. */
    public static void near(ServerPlayer player, LivingEntity npc) {
        Act act = new Act(player.m_20148_(), Kiss.HANDS, npc.m_9236_().m_46467_());
        act.near = new NearGame(npc.m_20148_().hashCode(), npc.m_217043_().m_188505_());
        ACTS.put(npc.m_19879_(), act);
    }

    /** A key of {@code player}'s, hand in hand: what they do next (npc/Kiss's own number), or below 0: they let go. */
    public static void key(ServerPlayer player, int value) {
        Act act = UPRIGHT.get(player.m_20148_());
        if (act == null || act.near == null) {
            return;
        }
        if (value < 0) {
            act.leaves = true;
        } else if (value < Kiss.values().length && NearGame.offers(Kiss.byOrdinal(value))) {
            act.next = Kiss.byOrdinal(value);
        }
    }

    /** {@code npc} comes to {@code player} of its own accord and leans in: a kiss only if the player answers it. */
    static void own(ServerPlayer player, LivingEntity npc) {
        Act act = new Act(player.m_20148_(), Kiss.LIPS, npc.m_9236_().m_46467_());
        act.own = true;
        ACTS.put(npc.m_19879_(), act);
    }

    /**
     * {@code player} has leaned in to {@code npc}, face to face (server/StolenKiss): the scene at once, a kiss on the lips held by the sneak key
     * that began it or one turned down; {@code tells} is their word of it, {@code after} what follows once it was played to its end.
     */
    static boolean takes(ServerPlayer player, LivingEntity npc, Kiss kiss, Runnable tells, Runnable after) {
        long now = npc.m_9236_().m_46467_();
        Act act = new Act(player.m_20148_(), kiss, now);
        act.tells = tells;
        act.after = after;
        ACTS.put(npc.m_19879_(), act);
        together(npc, player, act, now);
        return ACTS.get(npc.m_19879_()) == act;
    }

    /** {@code npc} comes to {@code player} and asks for something, with {@code word}: theirs once the player answers. */
    static void asks(ServerPlayer player, LivingEntity npc, Longing.Ask ask, String word) {
        Act act = new Act(player.m_20148_(), ask == Longing.Ask.HUG ? Kiss.HUG : Kiss.LIPS, npc.m_9236_().m_46467_());
        act.own = true;
        act.ask = ask;
        act.word = word;
        ACTS.put(npc.m_19879_(), act);
    }

    /** One of a few things played out in a row: what it does as it begins, and its gesture (null: only that, and the last). */
    record Step(Gesture gesture, Runnable begins) {
    }

    /** {@code npc} stands before {@code player} and plays {@code steps} out, one after another; struck, or left alone, it stops there. */
    static void plays(ServerPlayer player, LivingEntity npc, java.util.List<Step> steps) {
        long now = npc.m_9236_().m_46467_();
        Act act = new Act(player.m_20148_(), Kiss.LIPS, now);
        act.then = new java.util.ArrayDeque<>(steps);
        ACTS.put(npc.m_19879_(), act);
        next(npc, act, now);
    }

    /** The next of {@code act}'s steps: true if there was one and they are at it. */
    private static boolean next(LivingEntity npc, Act act, long now) {
        Step step = act.then == null ? null : act.then.poll();
        if (step == null) {
            return false;
        }
        if (step.gesture() != null) {
            play(npc, act, step.gesture(), now);
        }
        step.begins().run();
        return step.gesture() != null || ACTS.get(npc.m_19879_()) != act;
    }

    /** {@code npc} comes to {@code player} with the arms open, or leans in, out of thankfulness: {@code says} is its word for it. */
    static void thanks(ServerPlayer player, LivingEntity npc, Longing.Ask ask, Runnable says) {
        asks(player, npc, ask, "");
        ACTS.get(npc.m_19879_()).says = says;
    }

    /** {@code npc} folds its arms at {@code player} and looks away. */
    static void sulks(ServerPlayer player, LivingEntity npc) {
        long now = npc.m_9236_().m_46467_();
        Act act = new Act(player.m_20148_(), Kiss.LIPS, now);
        ACTS.put(npc.m_19879_(), act);
        play(npc, act, Gesture.CROSS, now);
    }

    /** Each tick of its brain: true while a kiss or a hug drives it (it walks, stands, waits, plays it out). */
    public static boolean tick(LivingEntity npc, ServerLevel level, long now) {
        if (CosyServer.lies(npc) || DanceServer.dances(npc) || StareServer.stares(npc) || DuoServer.with(npc) || CarryServer.drives(npc, now)) {
            return true; // in bed with its player (server/CosyServer has it there), dancing with them (server/DanceServer), staring at them (server/StareServer) or in their arms (server/CarryServer)
        }
        Act act = ACTS.get(npc.m_19879_());
        if (act == null) {
            return DialogueServer.comes(npc, level, now); // on the way over to talk
        }
        try {
            ServerPlayer player = Hearts.find(level, act.player);
            if (player == null || !player.m_6084_() || now - act.began > RomanceRules.MOST
                || npc instanceof SeaFighter fighter && fighter.fighting()) {
                end(npc, player, now);
                return false;
            }
            act.seen = now;
            Mob mob = (Mob) npc;
            double distance = Math.sqrt(npc.m_20280_(player));
            if (act.stage != Stage.SCENE) {
                mob.m_21563_().m_24960_(player, 30.0F, 30.0F);
            }
            switch (act.stage) {
                case WALK -> {
                    if (distance > RomanceRules.GIVE_UP) {
                        end(npc, player, now);
                        return false;
                    }
                    if (distance > RomanceRules.NEAR) {
                        if (now % 5 == 0) {
                            Vec3 to = player.m_20182_();
                            mob.m_21573_().m_26519_(to.f_82479_, to.f_82480_, to.f_82481_, 0.9);
                        }
                        return true;
                    }
                    mob.m_21573_().m_26573_();
                    if (!RomanceRules.waits(act.kiss, act.own)) {
                        together(npc, player, act, now);
                        return true;
                    }
                    act.stage = Stage.WAIT;
                    act.since = now;
                    act.up = !act.own || !player.m_6144_(); // (asked for, the key may be down already)
                    if (act.ask != null) {
                        gesture(npc, act.ask.waits, now);
                        if (act.says != null) {
                            act.says.run();
                            LongingServer.teach(player, act.ask.name(), "Right click " + act.ask.hint);
                        } else {
                            LongingServer.asked(player, npc, act.ask, act.word);
                        }
                        return true;
                    }
                    gesture(npc, Gesture.KISS, now);
                    LongingServer.teach(player, "kiss", "Hold sneak to kiss, let go to stop");
                    return true;
                }
                case WAIT -> {
                    mob.m_21573_().m_26573_();
                    if (act.ask != null && act.ask != Longing.Ask.KISS) {
                        return wants(npc, player, act, now, distance);
                    }
                    boolean sneak = player.m_6144_();
                    act.up |= !sneak;
                    switch (RomanceRules.lean(now - act.since, act.answered || sneak && act.up, distance)) {
                        case KISS -> {
                            if (act.ask != null) {
                                LongingServer.thanks(player, npc);
                            }
                            together(npc, player, act, now);
                        }
                        case HANGING -> {
                            if (act.ask != null) {
                                return minds(npc, player, act, now);
                            }
                            Hearts.say(npc, player, "left", 0); // it minds nothing
                            if (!act.own) {
                                play(npc, act, Gesture.CROSS, now); // (asked for, and then not given: arms folded for a moment)
                                return true;
                            }
                            end(npc, player, now);
                            return false;
                        }
                        default -> {
                        }
                    }
                    return true;
                }
                case SCENE -> {
                    mob.m_21573_().m_26573_();
                    long age = now - act.since;
                    if (player.f_20916_ > 0 || npc.f_20916_ > 0 || distance > RomanceRules.AWAY || player.m_20159_() || busy(player)) {
                        end(npc, player, now);
                        return false;
                    }
                    beside(mob, player, act, age);
                    if (act.near != null) {
                        return goesOn(npc, player, act, age, now);
                    }
                    if (act.kiss == Kiss.LIPS) {
                        if (RomanceRules.parts(age, player.m_6144_(), act.answered)) {
                            HakiServerController.animate(player, Kiss.parted(FamilyServer.female(npc)), 4);
                            act.wild = Kiss.heat(age - Kiss.LIPS.touch) > 0.6;
                            tell(Kiss.PART, npc, player, act, Gesture.PARTED.ticks);
                            play(npc, act, Gesture.PARTED, now);
                        }
                    } else {
                        say(npc, player, act, age >= act.kiss.apart + 6);
                        if (age >= act.kiss.ticks()) {
                            end(npc, player, now);
                            return false;
                        }
                    }
                    return true;
                }
                default -> {
                    mob.m_21573_().m_26573_();
                    long age = now - act.since;
                    if (act.playing == Gesture.PARTED) {
                        say(npc, player, act, age >= 26);
                    }
                    if (age < act.playing.ticks && (act.then == null || distance <= RomanceRules.GIVE_UP && npc.f_20916_ <= 0)) {
                        return true;
                    }
                    if (age >= act.playing.ticks && next(npc, act, now)) {
                        return true;
                    }
                    if (act.near != null && player.f_20916_ <= 0 && npc.f_20916_ <= 0 && distance <= RomanceRules.AWAY) {
                        // the kiss is over: hand in hand again, or, warm through with it, one of theirs
                        act.answered = act.near.full();
                        act.came = act.answered ? NearGame.Event.FULL : NearGame.Event.NONE;
                        if (act.answered) {
                            word(npc, player, "full");
                        }
                        turns(npc, player, act, act.answered ? Kiss.LIPS : Kiss.HANDS, now);
                        return true;
                    }
                    end(npc, player, now);
                    return false;
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "RomanceActs.tick");
            ACTS.remove(npc.m_19879_()); // a kiss never stops the game
            return false;
        }
    }

    /** It stands and waits for what it asked for: true while it does. */
    private static boolean wants(LivingEntity npc, ServerPlayer player, Act act, long now, double distance) {
        if (act.answered) {
            if (act.ask == Longing.Ask.HUG) {
                LongingServer.thanks(player, npc);
                together(npc, player, act, now);
                return true;
            }
            end(npc, player, now);
            LongingServer.granted(player, npc, act.ask);
            return false;
        }
        return distance <= RomanceRules.AWAY && now - act.since < Longing.WAITS || minds(npc, player, act, now);
    }

    /** Nobody answered it: a word of that, and its arms folded for a moment if it misses the player badly; true while they are. */
    private static boolean minds(LivingEntity npc, ServerPlayer player, Act act, long now) {
        if (act.says == null && LongingServer.missed(player, npc)) { // (a thank-you left standing minds nothing)
            play(npc, act, Gesture.CROSS, now);
            return true;
        }
        end(npc, player, now);
        return false;
    }

    /** Something else has the player's body: a clash, a knock-down. */
    static boolean busy(ServerPlayer player) {
        return ConquerorClash.busy(player) || HakiFalls.down(player);
    }

    /** The scene for the two of them begins. */
    static void together(LivingEntity npc, ServerPlayer player, Act act, long now) {
        if (player.m_20159_() || busy(player) || UPRIGHT.containsKey(act.player) || CarryServer.carrying(player) || DanceServer.dancing(player) || StareServer.staring(player) || DuoServer.busy(player)) {
            end(npc, player, now);
            return;
        }
        Vec3 way = npc.m_20182_().m_82546_(player.m_20182_());
        act.yaw = way.m_165925_() < 1.0E-4 ? player.m_146908_() : (float) Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_));
        act.from = way;
        act.stage = Stage.SCENE;
        act.since = now;
        // the sneak key holds the kiss: the body stands up straight under it
        player.setForcedPose(Pose.STANDING);
        UPRIGHT.put(act.player, act);
        HakiServerController.animate(player, act.kiss.clip(FamilyServer.female(npc)), 4);
        gesture(npc, act.kiss.gesture, now);
        tell(Kiss.ON, npc, player, act, act.kiss.ticks());
    }

    /** Hand in hand, a tick of it: true while it goes on. */
    private static boolean goesOn(LivingEntity npc, ServerPlayer player, Act act, long age, long now) {
        NearGame game = act.near;
        act.began = now;
        boolean sneak = player.m_6144_();
        act.up |= !sneak;
        if (act.kiss == Kiss.LIPS) {
            if (RomanceRules.parts(age, sneak, act.answered)) {
                HakiServerController.animate(player, Kiss.parted(FamilyServer.female(npc)), 4);
                act.wild = Kiss.heat(age - Kiss.LIPS.touch) > 0.6;
                tell(Kiss.PART, npc, player, act, Gesture.PARTED.ticks);
                play(npc, act, Gesture.PARTED, now);
                act.said = act.came == NearGame.Event.FULL;
            }
            return true;
        }
        if (act.kiss == Kiss.LETGO) {
            if (age >= act.kiss.ticks()) {
                end(npc, player, now);
                return false;
            }
            return true;
        }
        if (!act.kiss.holding()) {
            if (age >= act.kiss.apart + 4 && !act.said) {
                act.said = true;
                speaks(npc, player, act);
            }
            if (age < act.kiss.ticks()) {
                return true;
            }
            if (game.full()) {
                act.answered = true; // (a kiss of theirs: it lasts as one given by a click does)
                act.came = NearGame.Event.FULL;
                word(npc, player, "full");
                LoveTunes.play(npc, LoveSounds.Tune.FULL);
                turns(npc, player, act, Kiss.LIPS, now);
                return true;
            }
        } else if (age < (act.kiss == Kiss.HANDS ? Kiss.TAKEN : 3)) {
            return true; // (the hands not taken yet)
        }
        if (act.leaves) {
            word(npc, player, "let");
            turns(npc, player, act, Kiss.LETGO, now);
            return true;
        }
        if (sneak && act.up) {
            act.up = false;
            act.answered = false;
            act.came = game.did(Kiss.LIPS);
            turns(npc, player, act, Kiss.LIPS, now);
            return true;
        }
        if (act.next != null) {
            Kiss next = act.next;
            act.next = null;
            act.theirs = false;
            act.came = game.did(next);
            turns(npc, player, act, next, now);
            return true;
        }
        if (!act.kiss.holding()) {
            act.came = NearGame.Event.NONE;
            turns(npc, player, act, act.kiss.back(), now);
            return true;
        }
        if (age == Kiss.TAKEN && act.kiss == Kiss.HANDS && !act.met) {
            act.met = true;
            word(npc, player, "start");
        }
        switch (game.tick()) {
            case WISH -> {
                word(npc, player, NearLines.wish(game.wish()));
                act.came = NearGame.Event.WISH;
                tell(Kiss.NEWS, npc, player, act, 0);
            }
            case OWN -> {
                Kiss own = game.own();
                game.theirs(own);
                act.theirs = true;
                act.came = NearGame.Event.OWN;
                turns(npc, player, act, own, now);
            }
            case ENOUGH -> {
                word(npc, player, "idle");
                turns(npc, player, act, Kiss.LETGO, now);
            }
            default -> {
            }
        }
        return true;
    }

    /** From one scene to the next, hand in hand. */
    private static void turns(LivingEntity npc, ServerPlayer player, Act act, Kiss next, long now) {
        act.kiss = next;
        act.stage = Stage.SCENE;
        act.since = now;
        act.said = false;
        act.from = npc.m_20182_().m_82546_(player.m_20182_());
        HakiServerController.animate(player, next.clip(FamilyServer.female(npc)), 4);
        gesture(npc, next.gesture, now);
        tell(Kiss.ON, npc, player, act, next.ticks());
    }

    /** What the partner says of what has just been done. */
    private static void speaks(LivingEntity npc, ServerPlayer player, Act act) {
        int roll = (int) (act.since * 7 ^ npc.m_19879_());
        if (act.came == NearGame.Event.GRANTED || act.came == NearGame.Event.LOVED && (roll & 1) == 0) {
            word(npc, player, act.came == NearGame.Event.GRANTED ? "granted" : "loved");
        } else if (act.theirs) {
            word(npc, player, "own");
        } else if (NearLines.own(act.kiss)) {
            word(npc, player, NearLines.word(act.kiss));
        } else {
            NpcBarks.quiet(npc);
            Bubbles.say(npc, SeaRomance.after(act.kiss, temper(npc), roll));
        }
    }

    private static void word(LivingEntity npc, ServerPlayer player, String word) {
        NpcBarks.quiet(npc);
        Bubbles.say(npc, NearLines.get().pick(word, temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0));
    }

    /** The partner's last step, to its place in front of the player, and facing them from there on. */
    static void beside(Mob mob, ServerPlayer player, Act act, long age) {
        float back = act.yaw + 180.0F;
        mob.m_146922_(back);
        mob.f_20883_ = back;
        mob.f_20885_ = back;
        if (age > Kiss.STEP) {
            return;
        }
        double a = Math.toRadians(act.yaw);
        double k = age / (double) Kiss.STEP;
        double x = act.from.f_82479_ + (-Math.sin(a) * Kiss.FACE - act.from.f_82479_) * k;
        double z = act.from.f_82481_ + (Math.cos(a) * Kiss.FACE - act.from.f_82481_) * k;
        Vec3 by = new Vec3(player.m_20185_() + x - mob.m_20185_(), 0.0, player.m_20189_() + z - mob.m_20189_());
        if (mob.m_9236_().m_45756_(mob, mob.m_20191_().m_82383_(by))) {
            mob.m_6034_(mob.m_20185_() + by.f_82479_, mob.m_20186_(), mob.m_20189_() + by.f_82481_);
        }
    }

    /** What it says of it, once, when it is time. */
    static void say(LivingEntity npc, ServerPlayer player, Act act, boolean time) {
        if (!time || act.said) {
            return;
        }
        act.said = true;
        if (act.tells != null) {
            act.tells.run();
            return;
        }
        if (act.kiss == Kiss.LIPS && act.wild) {
            act.wild = false;
            word(npc, player, "wild");
            return;
        }
        String line = SeaRomance.after(act.kiss, temper(npc), (int) (act.since * 7 ^ npc.m_19879_()));
        Bubbles.say(npc, act.kiss == Kiss.HUG ? line : ShipFamily.kissed(npc, player, line));
    }

    static void tell(int kind, LivingEntity npc, ServerPlayer player, Act act, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, npc.m_19879_(), player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(),
            act.yaw, act.came.ordinal(), act.near == null ? 0.0F : (float) act.near.warmth(), act.kiss.ordinal(), act.near == null ? 0.0F : 1.0F,
            act.near == null || act.near.wish() == null ? 0.0F : act.near.wish().ordinal() + 1.0F, 1.0F, ticks));
    }

    /** The player {@code npc} is on its way to for a kiss or a hug, or null (aboard a ship her own graph walks it there: fleet/DeckHome). */
    public static LivingEntity comesTo(LivingEntity npc) {
        Act act = ACTS.get(npc.m_19879_());
        return act != null && act.stage == Stage.WALK && npc.m_9236_() instanceof ServerLevel level ? Hearts.find(level, act.player) : null;
    }

    /** {@code player} right clicked {@code npc} while it leaned in to them: a kiss; false if it was not waiting for one. */
    public static boolean answer(ServerPlayer player, LivingEntity npc) {
        Act act = ACTS.get(npc.m_19879_());
        if (act == null || act.stage != Stage.WAIT || !act.player.equals(player.m_20148_())) {
            return false;
        }
        act.answered = true;
        return true;
    }

    /** Whether {@code player} is in the middle of a kiss or a hug: no power of theirs is used in one (network/PieceNetwork.power). */
    public static boolean held(net.minecraft.world.entity.player.Player player) {
        return player != null && UPRIGHT.containsKey(player.m_20148_());
    }

    /** Whether it stands with a player for a kiss or a hug now. */
    public static boolean holds(LivingEntity npc) {
        return ACTS.containsKey(npc.m_19879_()) || DialogueServer.coming(npc) || CosyServer.lies(npc) || CarryServer.carried(npc) || DanceServer.dances(npc) || StareServer.stares(npc) || DuoServer.with(npc)
            || AimServer.taught(npc);
    }

    /** It plays {@code gesture} out, then the act is over. */
    static void play(LivingEntity npc, Act act, Gesture gesture, long now) {
        act.stage = Stage.PLAY;
        act.since = now;
        act.playing = gesture;
        gesture(npc, gesture, now);
    }

    /** The act over: any gesture of it dropped, the player's body its own again. */
    static void end(LivingEntity npc, ServerPlayer player, long now) {
        Act act = ACTS.remove(npc.m_19879_());
        if (act == null) {
            return;
        }
        gesture(npc, Gesture.NONE, now);
        if (player == null) {
            return;
        }
        act.told = true;
        boolean whole = act.near != null ? act.stage == Stage.SCENE && act.kiss == Kiss.LETGO && now - act.since >= act.kiss.ticks()
            : act.stage == Stage.PLAY || act.stage == Stage.SCENE && now - act.since >= act.kiss.ticks();
        if (act.near != null) {
            // whatever came of it, however it ended
            LongingServer.eases(player, npc, (int) Math.min(Longing.EVENING, act.near.eased() * Longing.CLOSE));
            if (act.near.fulls() > 0) {
                CompoundTag mine = FamilyServer.family(player);
                long day = SeaTalkServer.day(player);
                if (!mine.m_128441_(NEAR_DAY) || mine.m_128454_(NEAR_DAY) != day) {
                    mine.m_128356_(NEAR_DAY, day);
                    Hearts.regard(player, npc, NEAR_REGARD);
                }
            }
        } else if (whole && (act.stage == Stage.SCENE || act.playing == Gesture.PARTED)) {
            LongingServer.eases(player, npc, act.kiss == Kiss.HUG ? Longing.Ask.HUG.eases : Longing.Ask.KISS.eases); // (one's partner only)
        }
        if ((act.stage == Stage.SCENE || act.near != null && act.stage == Stage.PLAY) && !whole) {
            tell(Kiss.OFF, npc, player, act, 0);
        }
        if ((act.stage == Stage.SCENE || act.playing == Gesture.PARTED) && !busy(player)) {
            if (GearData.flag(player, "gear5")) {
                HakiServerController.animate(player, "gear5_stance", 4);
            } else if (!whole) {
                HakiServerController.animate(player, "__clear__", 4);
            }
        }
        if (whole && act.after != null) {
            act.after.run();
        }
    }

    /** {@code npc} tears itself loose from whoever has it in their arms (a Buster Call: server/Fear). */
    static void loose(LivingEntity npc, ServerLevel level, long now) {
        Act act = ACTS.get(npc.m_19879_());
        if (act != null) {
            end(npc, level.m_7654_().m_6846_().m_11259_(act.player), now);
        }
    }

    static void gesture(LivingEntity npc, Gesture gesture, long now) {
        if (npc instanceof SeaFighter fighter) {
            fighter.act(gesture, now);
        } else if (npc instanceof Civilian civilian) {
            civilian.act(gesture, now);
        }
    }

    /** Its temper, as npc/SeaTalk takes it (its uuid's hash). */
    static SeaTalk.Temper temper(LivingEntity npc) {
        SeaTalk.Speaker who = npc instanceof SeaFighter fighter
            ? fighter.faction() == com.hexhaki.piece.Faction.MARINE ? SeaTalk.Speaker.MARINE : SeaTalk.Speaker.PIRATE
            : SeaTalk.Speaker.CIVILIAN;
        return SeaTalk.Temper.of(who, npc.m_20148_().hashCode());
    }

    /** A body is let go the moment its scene is over, however it ended (the partner gone from the world, too). */
    @SubscribeEvent
    public static void upright(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || UPRIGHT.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Act act = UPRIGHT.get(player.m_20148_());
        if (act != null && (act.stage != Stage.SCENE && act.near == null || !ACTS.containsValue(act) || player.m_9236_().m_46467_() - act.seen > 5)) {
            UPRIGHT.remove(player.m_20148_());
            player.setForcedPose(null);
            if (act.near != null && !act.told) {
                // hand in hand there is no end of its own on the player's screen: the partner gone from the world, it is told so here
                act.told = true;
                ACTS.values().remove(act);
                tell(Kiss.OFF, player, player, act, 0);
                HakiServerController.animate(player, "__clear__", 4);
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        ACTS.clear();
        UPRIGHT.clear();
    }
}
