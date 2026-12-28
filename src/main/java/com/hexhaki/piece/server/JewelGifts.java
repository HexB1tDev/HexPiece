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
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.jewel.Habit;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.JewelLines;
import com.hexhaki.piece.npc.Like;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.WantLines;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Jewels for the one a player loves: put into their hands, they gasp, put it on, show it, and come for a hug or a kiss (played out by
 * server/RomanceActs). They wear it with whatever else they have on, a swimsuit too, as often as they like or were asked to
 * ({@link Habit}), take everything off for the night, and look at it now and then when the player is by. The very items are kept on them ({@link #SAVED}), handed back for the asking
 * ({@link #asked}), and lie where they fall. A town's jeweler wears a few pieces of the shop's as well ({@link #shop}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class JewelGifts {
    /** On whoever was given one: the items by their places, what of them is on, how they like to wear them, whether there was ever one. */
    static final String SAVED = "HexPieceJewels";
    /** What of them is on now (Wear.pack), how they wear them (jewel/Habit), and the day of theirs they last were given one. */
    private static final String SHOWN = "Shown";
    private static final String HABIT = "Habit";
    private static final String DAY = "Day";
    /** The day a piece was last asked back, and those borrowed from them and not yet returned (by name). */
    private static final String ASKED = "Asked";
    private static final String LENT = "Lent";
    private static final String HAD = "Had";
    /** How far into putting it on the piece is seen (ticks: npc/GesturePose has the hands there by then). */
    static final int SEEN = 13;
    /** One given at night is worn for so long before it comes off with the rest (ticks). */
    static final int EVENING = 1200;
    /** How near the player is when they say something of it (blocks), and how often, one second in so many, they look at one they wear. */
    static final double NEAR = 8.0;
    static final int ADMIRES = 420;

    /** When what they were just given shows on them; when it was given. */
    private static final Map<UUID, Long> FRESH = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> GIVEN = WorldMemory.of(new HashMap<>());

    /** Asked for one back: whom, and the places the answers stand for. */
    private record Talk(int npc, List<String> acts) {
    }

    private static final Map<UUID, Talk> TALKS = WorldMemory.of(new HashMap<>());

    private JewelGifts() {
    }

    private static CompoundTag saved(LivingEntity npc) {
        return npc.getPersistentData().m_128469_(SAVED);
    }

    private static void save(LivingEntity npc, CompoundTag saved) {
        npc.getPersistentData().m_128365_(SAVED, saved);
    }

    /** What they have on shown on them; a jeweler's own pieces are where the player gave none. */
    private static void shows(LivingEntity npc, CompoundTag saved) {
        ((Bathes) npc).jewels(over(own(npc), saved.m_128451_(SHOWN)));
    }

    /** What they would have on now of what {@code saved} holds: their habit's, nothing abed, all of it for a while after one was given. */
    private static int wants(LivingEntity npc, CompoundTag saved) {
        int all = JewelServer.packed(saved);
        if (all == 0 || abed(npc)) {
            return 0;
        }
        if (Math.abs(npc.m_9236_().m_46467_() - GIVEN.getOrDefault(npc.m_20148_(), Long.MIN_VALUE / 2)) <= EVENING) {
            return all;
        }
        return Habit.byOrdinal(saved.m_128451_(HABIT)).worn(all, npc.m_9236_().m_46468_(), npc.m_20148_().hashCode(), saved.m_128454_(DAY));
    }

    private static boolean abed(LivingEntity npc) {
        return npc.m_5803_() || ((Bathes) npc).gesture().abed() || CosyServer.lies(npc);
    }

    /** {@code saved} changed: kept, with what is on them now by it, and shown. */
    private static void changed(LivingEntity npc, CompoundTag saved) {
        saved.m_128405_(SHOWN, wants(npc, saved));
        save(npc, saved);
        shows(npc, saved);
    }

    /** As they come into the world (npc/Civilian, npc/SeaFighter), and as a trade is taken up or given up. */
    public static void restored(LivingEntity npc) {
        if (npc.getPersistentData().m_128441_(SAVED) || npc instanceof Civilian) {
            shows(npc, saved(npc));
        }
    }

    /** What a jeweler wears of the shop's (Wear.pack), never the player's to ask for nor to be found on them; nobody else has any. */
    private static int own(LivingEntity npc) {
        return npc instanceof Civilian c && c.trade() == SeaTalk.Trade.JEWELER ? shop(c.seed(), c.female()) : 0;
    }

    private static final Jewel[] SHOP_EARS = {Jewel.PEARL_EARRINGS, Jewel.GOLD_HOOPS, Jewel.EMERALD_EARRING};
    private static final Jewel[] SHOP_HERS = {Jewel.EMERALD_DROP_NECKLACE, Jewel.PEARL_SHELL_NECKLACE, Jewel.MOON_NECKLACE, Jewel.SAPPHIRE_COLLAR};
    private static final Jewel[] SHOP_HIS = {Jewel.GOLD_LINK_CHAIN, Jewel.SUN_MEDALLION, Jewel.CORSAIR_NECKLACE};
    private static final Jewel[] SHOP_HANDS = {Jewel.ANCHOR_SIGNET, Jewel.EMERALD_RING, Jewel.SAPPHIRE_RING, Jewel.GOLD_BAND};

    /** The pieces of the jeweler born with {@code seed}: a necklace and a ring, hers with earrings and a bangle. */
    static int shop(int seed, boolean female) {
        int s = seed ^ seed >>> 15;
        Jewel[] worn = new Jewel[Wear.PLACES];
        worn[Wear.NECK.ordinal()] = one(female ? SHOP_HERS : SHOP_HIS, s);
        worn[Wear.RIGHT_HAND.ordinal()] = one(SHOP_HANDS, s >> 4);
        if (female) {
            worn[Wear.EARS.ordinal()] = one(SHOP_EARS, s >> 8);
            worn[Wear.WRIST.ordinal()] = Jewel.RUBY_BANGLE;
        }
        return Wear.pack(worn);
    }

    private static Jewel one(Jewel[] of, int roll) {
        return of[Math.floorMod(roll, of.length)];
    }

    /** {@code given} over {@code own}, place by place. */
    static int over(int own, int given) {
        Jewel[] worn = new Jewel[Wear.PLACES];
        for (Wear place : Wear.values()) {
            Jewel one = Wear.at(given, place);
            worn[place.ordinal()] = one == null ? Wear.at(own, place) : one;
        }
        return Wear.pack(worn);
    }

    private static String line(LivingEntity npc, ServerPlayer player, String word, Jewel jewel) {
        String line = JewelLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
        return WantLines.about(line, jewel == null ? "" : jewel.label);
    }

    private static void says(LivingEntity npc, ServerPlayer player, String word, Jewel jewel) {
        String line = line(npc, player, word, jewel);
        if (!line.isEmpty()) {
            NpcBarks.quiet(npc);
            Bubbles.say(npc, line);
        }
    }

    /** How they show off a piece in {@code place}. */
    static Gesture shown(Wear place) {
        return switch (place) {
            case HEAD -> Gesture.WEAR_CROWN;
            case EARS -> Gesture.WEAR_EARRINGS;
            case NECK -> Gesture.WEAR_NECKLACE;
            case WRIST, RIGHT_HAND -> Gesture.WEAR_RIGHT;
            case LEFT_HAND -> Gesture.WEAR_LEFT;
        };
    }

    /** A right click on one's partner with a piece to wear in hand: theirs. False: it was none, or is not for them. */
    static boolean given(ServerPlayer player, LivingEntity npc) {
        ItemStack held = player.m_21205_();
        Jewel jewel = JewelServer.jewel(held);
        if (Wear.of(jewel) == null || !(npc instanceof Bathes body) || npc instanceof Child || FamilyServer.stage(player, npc) <= 0) {
            return false;
        }
        CompoundTag talks = SeaTalkServer.talks(npc);
        String key = player.m_20148_().toString();
        if (!talks.m_128441_(key) || npc instanceof SeaFighter fighter && fighter.fighting()) {
            return false; // never talked with yet: a talk first
        }
        if (npc.m_5803_() || RomanceActs.holds(npc) || npc.f_20916_ > 0) {
            return true; // asleep, or busy with something for two: not now
        }
        if (body.gesture().abed()) {
            says(npc, player, "bed", jewel);
            return true;
        }
        CompoundTag saved = saved(npc);
        Wear place = JewelServer.goes(saved, jewel);
        if (place == null) {
            says(npc, player, "same", jewel);
            return true;
        }
        long now = npc.m_9236_().m_46467_();
        boolean first = !saved.m_128471_(HAD);
        ItemStack old = JewelServer.put(saved, place, held);
        if (!player.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        saved.m_128379_(HAD, true);
        saved.m_128356_(DAY, Habit.day(npc.m_9236_().m_46468_(), npc.m_20148_().hashCode()));
        CompoundTag lent = saved.m_128469_(LENT);
        boolean home = lent.m_128441_(jewel.name()); // borrowed from them, and brought back
        lent.m_128473_(jewel.name());
        saved.m_128365_(LENT, lent);
        save(npc, saved);
        WorkshopServer.give(player, old);
        FRESH.put(npc.m_20148_(), now + Gesture.GASP.ticks + SEEN);
        GIVEN.put(npc.m_20148_(), now);
        String favourite = Like.COLOUR.of(LongingServer.seed(npc));
        boolean dear = jewel.rank.ordinal() >= com.hexhaki.piece.FruitRanks.Rank.LEGENDARY.ordinal() || JewelLines.colour(jewel).equals(favourite);
        if (home) {
            LongingServer.eases(player, npc, Longing.GIVEN); // (theirs already: no gift)
        } else {
            counts(player, npc, talks, key, dear);
        }
        String forgiven = Hearts.madeUp(player, npc);
        if (forgiven.isEmpty()) {
            says(npc, player, "gasp", jewel);
        } else {
            Bubbles.say(npc, forgiven);
        }
        LoveTunes.play(npc, LoveSounds.Tune.GIFT);
        String word = home ? "lent" : JewelLines.word(jewel, place, first, favourite, body.swimwear() != 0, !old.m_41619_(), npc.m_217043_().m_188503_(1 << 20));
        boolean kiss = dear || first || npc.m_217043_().m_188503_(2) == 0;
        RomanceActs.plays(player, npc, List.of(
            new RomanceActs.Step(Gesture.GASP, () -> { }),
            new RomanceActs.Step(shown(place), () -> says(npc, player, word, jewel)),
            new RomanceActs.Step(dear ? Gesture.SWOON : Gesture.CHEER, () -> hearts(npc, dear ? 14 : 7)),
            new RomanceActs.Step(null, () -> {
                LoveTunes.play(npc, dear ? LoveSounds.Tune.FULL : LoveSounds.Tune.GRANTED);
                RomanceActs.thanks(player, npc, kiss ? Longing.Ask.KISS : Longing.Ask.HUG, () -> says(npc, player, "thanks", jewel));
            })));
        return true;
    }

    /** What it does to the trust and the quests: once a day, with every other gift ({@link SeaTalkServer#gift}). */
    private static void counts(ServerPlayer player, LivingEntity npc, CompoundTag talks, String key, boolean dear) {
        LongingServer.eases(player, npc, Longing.GIVEN);
        CompoundTag bond = talks.m_128469_(key);
        int day = (int) SeaTalkServer.day(player);
        if (bond.m_128441_("Gift") && bond.m_128451_("Gift") == day) {
            return;
        }
        bond.m_128405_("Gift", day);
        talks.m_128365_(key, bond);
        Hearts.regard(player, npc, SeaTalkServer.GIFT_REGARD * (dear ? 2 : 1));
        Quests.post(player, com.hexhaki.piece.quest.Deed.FAMILY_GIFT, "partner:jewel", 1);
    }

    private static void hearts(LivingEntity npc, int many) {
        if (npc.m_9236_() instanceof ServerLevel level) {
            level.m_8767_(ParticleTypes.f_123750_, npc.m_20185_(), npc.m_20186_() + npc.m_20206_() + 0.15, npc.m_20189_(), many, 0.4, 0.3, 0.4, 0.02);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the day and the night

    /** First in each tick of their brain: what was just given shown, all of it off for the night and on again after it, a look at it now and then. */
    public static <T extends Mob & Bathes> void watch(T mob, long now) {
        if (!FRESH.isEmpty()) {
            Long at = FRESH.get(mob.m_20148_());
            if (at != null && (now >= at || at - now > 400)) {
                FRESH.remove(mob.m_20148_());
                changed(mob, saved(mob));
                JewelServer.clinks(mob, Jewel.DIAMOND_SOLITAIRE);
                hearts(mob, 5);
            }
        }
        if (!PathPace.beat(now, mob, 20) || !mob.getPersistentData().m_128441_(SAVED) || !(mob.m_9236_() instanceof ServerLevel level) || FRESH.containsKey(mob.m_20148_())) {
            return;
        }
        CompoundTag saved = saved(mob);
        boolean busy = RomanceActs.holds(mob) || Hearts.out(mob) || ShipFamily.talking(mob, now) || mob.gesture() != Gesture.NONE;
        int on = saved.m_128451_(SHOWN);
        int wants = wants(mob, saved);
        if (on != wants) {
            boolean lies = abed(mob);
            if (lies || !busy) {
                changed(mob, saved);
                // a word of it as they all go on or come off, and none about a piece more or less
                ServerPlayer player = lies || on != 0 && wants != 0 ? null : by(mob, level);
                if (player != null) {
                    JewelServer.clinks(mob, null);
                    boolean night = ShipLife.night(level.m_46468_(), mob.m_20148_().hashCode(), false);
                    if (wants != 0 || night) {
                        says(mob, player, night ? "off" : "back_on", null);
                    }
                }
            }
            return;
        }
        if (on == 0 || busy || mob.m_217043_().m_188503_(ADMIRES) != 0) {
            return;
        }
        ServerPlayer player = by(mob, level);
        if (player == null || mob.f_20916_ > 0 || mob.m_20159_() || mob instanceof SeaFighter fighter && fighter.fighting() || !Minds.take(MindBudget.Cost.VOICE, now)) {
            return;
        }
        List<Wear> worn = new ArrayList<>(List.of(Wear.values()));
        worn.removeIf(w -> Wear.at(on, w) == null);
        Wear place = worn.get(mob.m_217043_().m_188503_(worn.size()));
        says(mob, player, JewelLines.admires(place), Wear.at(on, place));
        mob.act(shown(place), now);
    }

    /** Their own player, near enough to be spoken to; null: not there. */
    private static ServerPlayer by(Mob mob, ServerLevel level) {
        String partner = FamilyServer.partnerOf(mob);
        return !partner.isEmpty() && level.m_46003_(UUID.fromString(partner)) instanceof ServerPlayer player && player.m_6084_() && !player.m_5833_()
            && player.m_20280_(mob) < NEAR * NEAR ? player : null;
    }

    private static List<Wear> places(CompoundTag saved) {
        List<Wear> out = new ArrayList<>();
        for (Wear place : Wear.values()) {
            if (!JewelServer.at(saved, place).m_41619_()) {
                out.add(place);
            }
        }
        return out;
    }

    /** Whoever wears some leaves it where they fall. */
    @SubscribeEvent
    public static void jewelsFallen(LivingDeathEvent event) {
        LivingEntity body = event.getEntity();
        if (body instanceof Bathes worn && body.m_9236_() instanceof ServerLevel && body.getPersistentData().m_128441_(SAVED)) {
            CompoundTag saved = saved(body);
            for (Wear place : Wear.values()) {
                ItemStack old = JewelServer.take(saved, place);
                if (!old.m_41619_()) {
                    body.m_19983_(old);
                }
            }
            save(body, saved);
            worn.jewels(0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------- the talk

    /** The answers there are: how they wear them, all of them borrowed, one of them back. */
    private static final String BORROW = "borrow";
    private static final String MORE = "more";
    private static final String LESS = "less";
    private static final String ANY = "any";
    private static final String ONE = "one";
    private static final Map<String, String> SAID = Map.of(BORROW, "Can I please borrow your jewels?", MORE, "Please wear jewels more often.", LESS, "Please wear fewer jewels.",
        ANY, "Wear whatever you want!", ONE, "May I have one of them back?");

    /** The player asks about what they are wearing: how often they do, or for the jewels back; with none given yet, how to give one. */
    static void asked(ServerPlayer player, LivingEntity npc, SeaTalk.Context c) {
        if (!(npc instanceof Bathes) || !c.family().partner()) {
            SeaTalkServer.close(player, npc);
            return;
        }
        List<Wear> places = places(saved(npc));
        List<String> acts = places.isEmpty() ? List.of() : places.size() == 1 ? List.of(BORROW, MORE, LESS, ANY) : List.of(BORROW, MORE, LESS, ANY, ONE);
        TALKS.put(player.m_20148_(), new Talk(npc.m_19879_(), acts));
        page(player, npc, c, line(npc, player, places.isEmpty() ? "none" : "wearing", null), Dialogue.Mood.AMUSED, acts.stream().map(SAID::get).toList());
    }

    /** Whether an answer of {@code player}'s to {@code npc} is to this (server/SeaTalkServer). */
    static boolean talks(ServerPlayer player, LivingEntity npc) {
        Talk going = TALKS.get(player.m_20148_());
        return going != null && going.npc == npc.m_19879_();
    }

    /** The talk is over, or about something else. */
    static void silent(ServerPlayer player) {
        TALKS.remove(player.m_20148_());
    }

    /** The player's {@code at}-th answer. */
    static void heard(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, int at) {
        Talk going = TALKS.remove(player.m_20148_());
        if (going == null || at >= going.acts.size() || !(npc instanceof Bathes) || !c.family().partner()) {
            SeaTalkServer.close(player, npc);
            return;
        }
        CompoundTag saved = saved(npc);
        String act = going.acts.get(at);
        switch (act) {
            case MORE, LESS, ANY -> {
                saved.m_128405_(HABIT, (act.equals(MORE) ? Habit.MORE : act.equals(LESS) ? Habit.LESS : Habit.WHATEVER).ordinal());
                saved.m_128356_(DAY, Long.MIN_VALUE); // (from now on, not from tomorrow)
                GIVEN.remove(npc.m_20148_());
                changed(npc, saved);
                JewelServer.clinks(npc, null);
                page(player, npc, c, line(npc, player, act, null), act.equals(LESS) ? Dialogue.Mood.THINKING : Dialogue.Mood.GLAD, List.of());
            }
            case ONE -> {
                List<String> acts = new ArrayList<>();
                List<String> labels = new ArrayList<>();
                for (Wear place : places(saved)) {
                    acts.add(place.name());
                    labels.add("The " + JewelServer.jewel(JewelServer.at(saved, place)).label + ", please.");
                }
                TALKS.put(player.m_20148_(), new Talk(npc.m_19879_(), acts));
                page(player, npc, c, line(npc, player, "ask", null), Dialogue.Mood.TENDER, labels);
            }
            case BORROW -> back(player, npc, c, saved, places(saved), true);
            default -> {
                Wear place = Wear.named(act);
                long day = SeaTalkServer.day(player);
                // one a day is a favour; the next one the same day is as good as all of them
                boolean cross = saved.m_128441_(ASKED) && saved.m_128454_(ASKED) == day;
                saved.m_128356_(ASKED, day);
                back(player, npc, c, saved, place == null ? List.of() : List.of(place), cross);
            }
        }
    }

    /** What {@code places} hold, into the player's hands; {@code cross}: they mind it, until it is made up or the jewels come home. */
    private static void back(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, CompoundTag saved, List<Wear> places, boolean cross) {
        Jewel last = null;
        CompoundTag lent = saved.m_128469_(LENT);
        for (Wear place : places) {
            ItemStack old = JewelServer.take(saved, place);
            if (!old.m_41619_()) {
                last = JewelServer.jewel(old);
                lent.m_128379_(last.name(), true);
                WorkshopServer.give(player, old);
            }
        }
        saved.m_128365_(LENT, lent);
        FRESH.remove(npc.m_20148_());
        changed(npc, saved);
        if (last == null) {
            SeaTalkServer.close(player, npc);
            return;
        }
        JewelServer.clinks(npc, null);
        if (cross) {
            Hearts.crosses(npc, Hearts.OVER_JEWELS);
            Hearts.regard(player, npc, -Hearts.HURT);
        }
        page(player, npc, c, line(npc, player, cross ? "borrow" : "returned", last), cross ? Dialogue.Mood.ANGRY : Dialogue.Mood.TENDER, List.of());
    }

    private static void page(ServerPlayer player, LivingEntity npc, SeaTalk.Context c, String line, Dialogue.Mood mood, List<String> labels) {
        List<SeaTalk.Choice> choices = new ArrayList<>();
        List<String> all = new ArrayList<>(labels);
        for (int i = 0; i < labels.size(); i++) {
            choices.add(SeaTalk.Choice.values()[SeaTalk.Choice.ANSWER_1.ordinal() + i]);
        }
        choices.add(SeaTalk.Choice.LEAVE);
        all.add("");
        SeaTalkServer.send(player, npc, c, new SeaTalk.Page(line, choices, all), SeaTalkServer.Mode.SCENE, new SeaTalkServer.Tone("What they are wearing", mood.ordinal(), new int[labels.size()]));
    }
}
