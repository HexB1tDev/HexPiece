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

import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.Like;
import com.hexhaki.piece.npc.SeaRomance;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.WantLines;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A partner who misses the player (family/Longing): how much is kept with the player's family, and eased by whatever love they are shown.
 * What they ask for when they come over (server/RomanceActs brings them) is given here on a right click. And what they like (npc/Like): told
 * one thing at a time, twice as welcome as a gift, and asked about in "How well do I know you?".
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LongingServer {
    /** In the player's family: how much they are missed, what is craved (a {@link Like}'s name). */
    private static final String NEED = "Need";
    private static final String CRAVES = "Craves";
    /** How often each hint was told, and how often it is. */
    private static final String TAUGHT = "Taught.";
    private static final int TEACH = 3;
    /** On the partner, with what they remember of the player: which of their likes they have told, the day of the last quiz, the trust asking brought today. */
    private static final String KNOWS = "Knows";
    private static final String QUIZ = "QuizDay";
    private static final String ASK_DAY = "AskDay";
    private static final String ASK_GOT = "AskGot";

    /** A quiz under way: with whom, what is asked, the answers offered now, how far in, how many right. */
    static final class Quiz {
        final UUID npc;
        final List<Like> asked;
        List<String> offered = List.of();
        int at;
        int right;

        Quiz(UUID npc, List<Like> asked) {
            this.npc = npc;
            this.asked = asked;
        }
    }

    private static final Map<UUID, Quiz> QUIZZES = WorldMemory.of(new HashMap<>());
    /** What each player was asked for last. */
    private static final Map<UUID, Longing.Ask> LAST = WorldMemory.of(new HashMap<>());

    private LongingServer() {
    }

    // ------------------------------------------------------------------------------------------------------ how much

    static int need(ServerPlayer player) {
        return Longing.clamp(FamilyServer.family(player).m_128451_(NEED));
    }

    private static void need(ServerPlayer player, int need) {
        FamilyServer.family(player).m_128405_(NEED, Longing.clamp(need));
    }

    /** A look at the two of them together with nothing going on: missed a little more; true if it is felt more from now on. */
    static boolean grows(ServerPlayer player, LivingEntity partner) {
        int before = need(player);
        need(player, before + (int) Math.round(Longing.GROWS * Longing.clingy(RomanceActs.temper(partner))));
        return Longing.level(need(player)) > Longing.level(before);
    }

    /** {@code player} showed {@code npc} some love: if it is their partner, they miss them less. */
    static void eases(ServerPlayer player, LivingEntity npc, int by) {
        if (player != null && npc != null && by > 0 && FamilyServer.stage(player, npc) > 0) {
            need(player, need(player) - by);
        }
    }

    // ------------------------------------------------------------------------------------------------------ asking

    static String line(LivingEntity npc, ServerPlayer player, String word, String thing, long days) {
        String line = WantLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), days);
        return WantLines.about(line, thing);
    }

    private static void say(LivingEntity npc, ServerPlayer player, String word, String thing) {
        NpcBarks.quiet(npc);
        Bubbles.say(npc, line(npc, player, word, thing, 0));
    }

    /** {@code partner} asks {@code player} for something: comes over for it, or says what they crave. */
    static void asks(ServerPlayer player, Mob partner, boolean night) {
        CompoundTag mine = FamilyServer.family(player);
        CompoundTag bond = SeaTalkServer.talks(partner).m_128469_(player.m_20148_().toString());
        long day = SeaTalkServer.day(player);
        boolean date = !(mine.m_128441_("Dated") && mine.m_128454_("Dated") == day);
        boolean gift = !(bond.m_128441_("Gift") && bond.m_128451_("Gift") == (int) day) || !mine.m_128461_(CRAVES).isEmpty();
        boolean bed = night && FamilyServer.stage(player, partner) == FamilyServer.MARRIED && CosyServer.near(player, partner);
        Longing.Ask ask = Longing.pick(need(player), date, bed, gift, DanceServer.room(player), StarServer.near(player), StareServer.room(player), LAST.get(player.m_20148_()), player.m_217043_().m_188501_());
        LAST.put(player.m_20148_(), ask);
        if (ask == Longing.Ask.CRAVE) {
            String still = mine.m_128461_(CRAVES);
            Like like = still.equals(Like.FOOD.name()) || still.isEmpty() && player.m_217043_().m_188503_(2) == 0 ? Like.FOOD : Like.FLOWER;
            mine.m_128359_(CRAVES, like.name());
            knows(player, partner, like);
            Hearts.glance(partner, player);
            say(partner, player, ask.word(), like.of(seed(partner)));
            return;
        }
        RomanceActs.asks(player, partner, ask, ask.word());
    }

    /** The player is back after a while: {@code partner} comes running, arms open. */
    static void welcomes(ServerPlayer player, Mob partner) {
        LAST.put(player.m_20148_(), Longing.Ask.HUG);
        RomanceActs.asks(player, partner, Longing.Ask.HUG, "welcome");
    }

    /** They stand before the player and say it. */
    static void asked(ServerPlayer player, LivingEntity npc, Longing.Ask ask, String word) {
        say(npc, player, word, "");
        teach(player, ask.name(), "Right click " + ask.hint);
    }

    /** What answers {@code what}, told the first few times only: the chat is no place for it every time. */
    static void teach(ServerPlayer player, String what, String text) {
        teach(player, Say.Look.LOVE, what, text);
    }

    static void teach(ServerPlayer player, Say.Look look, String what, String text) {
        CompoundTag mine = FamilyServer.family(player);
        int told = mine.m_128451_(TAUGHT + what);
        if (told < TEACH) {
            mine.m_128405_(TAUGHT + what, told + 1);
            Say.hint(player, look, text);
        }
    }

    /** Whether {@code id} is just what {@code npc}, the player's partner, craves. */
    static boolean craves(ServerPlayer player, LivingEntity npc, String id) {
        Like like = Like.favourite(seed(npc), id);
        return like != null && like.name().equals(FamilyServer.family(player).m_128461_(CRAVES));
    }

    /** The player answered: what they asked for, given (a hug and a kiss are server/RomanceActs' own). */
    static void granted(ServerPlayer player, LivingEntity npc, Longing.Ask ask) {
        thanks(player, npc);
        eases(player, npc, ask.eases);
        long now = npc.m_9236_().m_46467_();
        switch (ask) {
            case WORDS -> {
                Bubbles.say(npc, SeaRomance.loved(RomanceActs.temper(npc), npc.m_217043_().m_188503_(1 << 20)));
                RomanceActs.gesture(npc, Gesture.KISSED, now);
                LoveTunes.play(npc, LoveSounds.Tune.GRANTED);
            }
            case TALK -> {
                SeaTalk.Context c = SeaTalkServer.context(player, npc);
                if (c != null) {
                    HeartServer.heard(player, npc, c, SeaTalk.Choice.HEART_ANY);
                }
            }
            case DATE -> Bubbles.say(npc, Hearts.ask(player, npc));
            case BED -> {
                String word = CosyServer.start(player, npc);
                if (word != null) {
                    Bubbles.say(npc, CosyServer.line(npc, player, word));
                }
            }
            case DANCE -> {
                String word = DanceServer.start(player, npc);
                if (word != null) {
                    Bubbles.say(npc, DanceServer.line(npc, player, word));
                }
            }
            case STARS -> {
                String word = StarServer.start(player, npc);
                if (word != null) {
                    Bubbles.say(npc, StarServer.line(npc, player, word, null));
                }
            }
            case CLOSE -> RomanceActs.near(player, npc);
            case STARE -> {
                String word = StareServer.start(player, npc);
                if (word != null) {
                    Bubbles.say(npc, StareServer.line(npc, player, word));
                }
            }
            default -> {
            }
        }
    }

    /** Answered: a little trust, so much a day. */
    static void thanks(ServerPlayer player, LivingEntity npc) {
        CompoundTag talks = SeaTalkServer.talks(npc);
        String key = player.m_20148_().toString();
        if (!talks.m_128441_(key)) {
            return;
        }
        CompoundTag bond = talks.m_128469_(key);
        int day = (int) SeaTalkServer.day(player);
        int got = bond.m_128441_(ASK_DAY) && bond.m_128451_(ASK_DAY) == day ? bond.m_128451_(ASK_GOT) : 0;
        if (got < Longing.A_DAY) {
            bond.m_128405_(ASK_DAY, day);
            bond.m_128405_(ASK_GOT, got + 1);
            talks.m_128365_(key, bond);
            Hearts.regard(player, npc, 1);
        }
    }

    /** Nobody answered: they mind a little and say so; true if they fold their arms over it (missing the player badly). */
    static boolean missed(ServerPlayer player, LivingEntity npc) {
        say(npc, player, "aww", "");
        return Longing.level(need(player)) >= 2;
    }

    // ------------------------------------------------------------------------------------------------------ what they like

    static int seed(LivingEntity npc) {
        return npc.m_20148_().hashCode();
    }

    private static void knows(ServerPlayer player, LivingEntity npc, Like like) {
        CompoundTag talks = SeaTalkServer.talks(npc);
        String key = player.m_20148_().toString();
        if (talks.m_128441_(key)) {
            CompoundTag bond = talks.m_128469_(key);
            bond.m_128405_(KNOWS, bond.m_128451_(KNOWS) | 1 << like.ordinal());
            talks.m_128365_(key, bond);
        }
    }

    /**
     * {@code id} given to {@code npc}, the player's partner: how many times over it counts (2: their favourite, 3: just what they craved, 1:
     * anything else), and what they say to it.
     */
    static int given(ServerPlayer player, LivingEntity npc, String id) {
        eases(player, npc, Longing.GIVEN);
        Like like = Like.favourite(seed(npc), id);
        if (like == null) {
            return 1;
        }
        CompoundTag mine = FamilyServer.family(player);
        boolean craved = like.name().equals(mine.m_128461_(CRAVES));
        if (craved) {
            mine.m_128473_(CRAVES);
        }
        knows(player, npc, like);
        say(npc, player, craved ? "craved" : "fav", like.of(seed(npc)));
        RomanceActs.gesture(npc, Gesture.KISSED, npc.m_9236_().m_46467_());
        return craved ? 3 : 2;
    }

    /** "What do you like?": one thing they have not told yet; with all of them told, that. */
    static void likes(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        int known = SeaTalkServer.talks(npc).m_128469_(player.m_20148_().toString()).m_128451_(KNOWS);
        List<Like> left = new ArrayList<>();
        for (Like like : Like.values()) {
            if ((known & 1 << like.ordinal()) == 0) {
                left.add(like);
            }
        }
        String said;
        if (left.isEmpty()) {
            said = line(npc, player, "likes_all", "", 0);
        } else {
            Like like = left.get(npc.m_217043_().m_188503_(left.size()));
            knows(player, npc, like);
            said = line(npc, player, like.word(), like.of(seed(npc)), 0);
        }
        SeaTalk.Page page = SeaTalk.aboutUs(c);
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(said, page.choices(), page.labels()), SeaTalkServer.Mode.ABOUT_US);
    }

    /** "How well do I know you?": five questions about them, once a day for the trust it brings. */
    static void quiz(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        CompoundTag bond = SeaTalkServer.talks(npc).m_128469_(player.m_20148_().toString());
        if (bond.m_128441_(QUIZ) && bond.m_128451_(QUIZ) == (int) SeaTalkServer.day(player)) {
            SeaTalk.Page page = SeaTalk.aboutUs(c);
            SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line(npc, player, "quiz_done", "", 0), page.choices(), page.labels()), SeaTalkServer.Mode.ABOUT_US);
            return;
        }
        Quiz quiz = new Quiz(npc.m_20148_(), Like.asked(npc.m_217043_().m_188503_(1 << 30)));
        QUIZZES.put(player.m_20148_(), quiz);
        ask(player, npc, c, quiz, line(npc, player, "quiz_begin", "", 0));
    }

    private static void ask(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, Quiz quiz, String said) {
        Like like = quiz.asked.get(quiz.at);
        quiz.offered = like.options(seed(npc), npc.m_217043_().m_188503_(1 << 30));
        List<SeaTalk.Choice> choices = new ArrayList<>(List.of(SeaTalk.Choice.SAY_1, SeaTalk.Choice.SAY_2, SeaTalk.Choice.SAY_3, SeaTalk.Choice.LEAVE));
        List<String> labels = new ArrayList<>();
        for (String one : quiz.offered) {
            labels.add(Character.toUpperCase(one.charAt(0)) + one.substring(1));
        }
        labels.add("");
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(said + " " + like.question, choices, labels), SeaTalkServer.Mode.QUIZ);
    }

    /** The player's answer {@code said} (0 to 2) to the question asked. */
    static void answered(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, int said) {
        Quiz quiz = QUIZZES.get(player.m_20148_());
        if (quiz == null || !quiz.npc.equals(npc.m_20148_()) || said >= quiz.offered.size()) {
            SeaTalkServer.close(player, npc);
            return;
        }
        Like like = quiz.asked.get(quiz.at);
        String theirs = like.of(seed(npc));
        boolean right = quiz.offered.get(said).equals(theirs);
        knows(player, npc, like);
        quiz.right += right ? 1 : 0;
        quiz.at++;
        LoveTunes.play(npc, right ? LoveSounds.Tune.GRANTED : LoveSounds.Tune.POUT);
        String word = line(npc, player, right ? "quiz_right" : "quiz_wrong", theirs, 0);
        if (quiz.at < quiz.asked.size()) {
            ask(player, npc, c, quiz, word);
            return;
        }
        QUIZZES.remove(player.m_20148_());
        CompoundTag talks = SeaTalkServer.talks(npc);
        CompoundTag bond = talks.m_128469_(player.m_20148_().toString());
        bond.m_128405_(QUIZ, (int) SeaTalkServer.day(player));
        talks.m_128365_(player.m_20148_().toString(), bond);
        boolean all = quiz.right == quiz.asked.size();
        Hearts.regard(player, npc, all ? 8 : quiz.right >= 3 ? 4 : 1);
        eases(player, npc, Longing.TALKED + 300 * quiz.right);
        if (all) {
            RomanceActs.gesture(npc, Gesture.KISSED, npc.m_9236_().m_46467_());
        }
        List<SeaTalk.Choice> choices = List.of(SeaTalk.Choice.KISS, SeaTalk.Choice.US_LIKES, SeaTalk.Choice.BACK, SeaTalk.Choice.LEAVE);
        SeaTalk.Context after = SeaTalkServer.context(player, npc);
        SeaTalkServer.send(player, npc, after == null ? c : after, new SeaTalk.Page(word + " " + line(npc, player, all ? "quiz_top" : quiz.right >= 3 ? "quiz_mid" : "quiz_low",
            WantLines.score(quiz.right), 0), choices, List.of()), SeaTalkServer.Mode.ABOUT_US);
    }

    @SubscribeEvent
    public static void longingLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        QUIZZES.remove(event.getEntity().m_20148_());
        LAST.remove(event.getEntity().m_20148_());
    }
}
