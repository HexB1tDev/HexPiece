package com.hexhaki.piece;

import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * 4.1.9 (the owner: "copy the system of dialog from HexGhoul, make it ours, remove every ghoul dialog and add marine/pirate specific
 * dialog ... new civilian mob"): the talk with pirates, marines and civilians (npc/SeaTalk, SeaBonds, SeaNames, CivilianRules).
 */
public final class TalkTests {
    static final String[] GHOUL = {"ghoul", "kagune", "kakugan", "ccg", "anteiku", "dove", "human flesh", "rc cell"};

    public static void main(String[] args) {
        everyVoice();
        whoTalks();
        crew();
        bands();
        civilians();
        Check.done("TalkTests");
    }

    static SeaTalk.Context context(SeaTalk.Speaker speaker, SeaTalk.Temper temper, Faction player, int regard, boolean ally, int seed) {
        return new SeaTalk.Context(speaker, temper, seed % 3, seed % 2 == 0, SeaNames.given(seed, seed % 2 == 0), seed,
            speaker == SeaTalk.Speaker.CIVILIAN ? SeaTalk.Trade.of(seed) : null, player, regard, ally, ally && seed % 2 == 0, seed % 3 == 0,
            seed % 4 == 0, seed % 64, seed % 5 == 0, seed % 7 == 0, seed % 2 == 1);
    }

    /** Every speaker, temper, flag and trust says something on every page and to every answer it offers, and no ghoul is left in it. */
    static void everyVoice() {
        int checked = 0;
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (Faction player : new Faction[] {Faction.PIRATE, Faction.MARINE, Faction.UNSET}) {
                for (int regard : new int[] {-30, 0, 25, 60}) {
                    for (boolean ally : new boolean[] {false, true}) {
                        for (int seed = 0; seed < 12; seed++) {
                            SeaTalk.Context c = context(temper.speaker, temper, player, regard, ally, seed);
                            SeaTalk.Page open = SeaTalk.open(c);
                            line(open.line(), temper + " greeting");
                            Check.that(open.choices().contains(SeaTalk.Choice.LEAVE), "a page can always be left");
                            Check.that(open.choices().size() <= com.hexhaki.piece.network.S2CSeaTalk.MOST, "a page fits");
                            for (SeaTalk.Choice choice : open.choices()) {
                                SeaTalk.Reply reply = SeaTalk.answer(c, choice);
                                if (choice != SeaTalk.Choice.LEAVE) {
                                    line(reply.line(), temper + " " + choice);
                                }
                                checked++;
                            }
                            SeaTalk.Page topics = SeaTalk.topics(c);
                            Check.that(topics.choices().contains(SeaTalk.Choice.BACK) && topics.choices().contains(SeaTalk.Choice.LEAVE),
                                "the topics' page goes back and out");
                            for (int i = 0; i < topics.choices().size(); i++) {
                                SeaTalk.Choice choice = topics.choices().get(i);
                                Check.that(!topics.label(i).isEmpty(), "every topic has its question");
                                if (choice.topic() >= 0) {
                                    line(SeaTalk.answer(c, choice).line(), temper + " topic " + choice.topic());
                                    checked++;
                                }
                            }
                        }
                    }
                }
            }
        }
        Check.that(checked > 5000, "every voice heard (" + checked + ")");
    }

    static void line(String line, String what) {
        Check.that(line != null && line.length() > 3 && line.length() < 400, what + ": says something");
        String low = line.toLowerCase(Locale.ROOT);
        for (String word : GHOUL) {
            Check.that(!low.contains(word), what + ": no ghoul talk (" + word + ")");
        }
    }

    /** The other side's fighters never talk; one that hates the player never does; civilians talk to anyone. */
    static void whoTalks() {
        Check.that(!SeaTalk.talks(SeaTalk.Speaker.PIRATE, Faction.MARINE, 0), "a pirate never talks to a Marine");
        Check.that(!SeaTalk.talks(SeaTalk.Speaker.MARINE, Faction.PIRATE, 0), "a marine never talks to a pirate");
        Check.that(SeaTalk.talks(SeaTalk.Speaker.PIRATE, Faction.PIRATE, 0) && SeaTalk.talks(SeaTalk.Speaker.MARINE, Faction.MARINE, 0),
            "a fighter talks to its own side");
        Check.that(SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE, 0) && SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.MARINE, 0),
            "a civilian talks to anyone");
        Check.that(!SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.MARINE, SeaBonds.ENEMY), "one that hates the player does not");
        // a first meeting is never "you again": townsfolk meet a pirate as a stranger, a pirate's start is not soured
        Check.that(SeaBonds.start(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE) > SeaBonds.SOURED, "a pirate's first meeting is not soured");
        // pirate- and marine-specific: the same civilian greets a pirate and a Marine differently
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CIVILIAN) {
                String toPirate = SeaTalk.open(context(SeaTalk.Speaker.CIVILIAN, temper, Faction.PIRATE, 0, false, 3)).line();
                String toMarine = SeaTalk.open(context(SeaTalk.Speaker.CIVILIAN, temper, Faction.MARINE, 0, false, 3)).line();
                Check.that(!toPirate.equals(toMarine), temper + ": a pirate and a Marine are greeted differently");
            }
        }
    }

    /** Only a fighter of the player's own side is asked to sail with them, and only once it trusts them as a friend. */
    static void crew() {
        SeaTalk.Context stranger = context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, 5, false, 1);
        Check.that(!SeaTalk.open(stranger).choices().contains(SeaTalk.Choice.INVITE), "no invitation to a stranger");
        SeaTalk.Context friendly = context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, SeaBonds.FRIENDLY, false, 1);
        Check.that(SeaTalk.open(friendly).choices().contains(SeaTalk.Choice.INVITE), "the invitation once friendly");
        Check.that(SeaTalk.answer(friendly, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.NONE, "turned down until a friend");
        SeaTalk.Context friend = context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.LOYAL, Faction.PIRATE, SeaBonds.FRIEND + 5, false, 1);
        Check.that(SeaTalk.answer(friend, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.ALLY, "a friend sails with them");
        SeaTalk.Context full = new SeaTalk.Context(SeaTalk.Speaker.MARINE, SeaTalk.Temper.DUTIFUL, 1, false, "Bram", 1, null, Faction.MARINE,
            SeaBonds.FRIEND + 5, false, false, false, false, 0, false, false, false);
        Check.that(SeaTalk.answer(full, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.NONE, "no room, no new ally");
        SeaTalk.Context civilian = context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, Faction.PIRATE, 90, false, 1);
        Check.that(!SeaTalk.open(civilian).choices().contains(SeaTalk.Choice.INVITE), "a civilian is never asked to fight");
        SeaTalk.Context ally = context(SeaTalk.Speaker.MARINE, SeaTalk.Temper.STERN, Faction.MARINE, 60, true, 2);
        List<SeaTalk.Choice> choices = SeaTalk.open(ally).choices();
        Check.that(choices.contains(SeaTalk.Choice.PART) && (choices.contains(SeaTalk.Choice.FOLLOW) || choices.contains(SeaTalk.Choice.STAY))
            && !choices.contains(SeaTalk.Choice.INSULT), "an ally follows, holds or parts, never insulted");
        Check.that(SeaTalk.answer(ally, SeaTalk.Choice.PART).effect() == SeaTalk.Effect.PART, "parting ends it");
        Check.that(SeaTalk.answer(context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, 0, false, 1), SeaTalk.Choice.INSULT)
            .effect() == SeaTalk.Effect.ANGER, "an insulted rowdy pirate fights");
        Check.that(SeaTalk.answer(context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.TIMID, Faction.PIRATE, 0, false, 1), SeaTalk.Choice.INSULT)
            .effect() == SeaTalk.Effect.FLEE, "a scared civilian runs");
    }

    /** The trust's bands in order, starting points by side, and once-a-day talk not paid twice. */
    static void bands() {
        Check.that(SeaBonds.band(SeaBonds.ENEMY) == SeaBonds.Band.ENEMY && SeaBonds.band(-1) == SeaBonds.Band.COLD
            && SeaBonds.band(0) == SeaBonds.Band.STRANGER && SeaBonds.band(SeaBonds.FRIENDLY) == SeaBonds.Band.FRIENDLY
            && SeaBonds.band(SeaBonds.FRIEND) == SeaBonds.Band.FRIEND, "the bands, enemy to friend");
        Check.that(SeaBonds.clamp(500) == SeaBonds.MOST && SeaBonds.clamp(-500) == SeaBonds.LEAST, "trust kept in range");
        Check.that(SeaBonds.start(SeaTalk.Speaker.PIRATE, Faction.PIRATE) > 0 && SeaBonds.start(SeaTalk.Speaker.MARINE, Faction.PIRATE) == 0,
            "own side trusts a little");
        Check.that(SeaBonds.start(SeaTalk.Speaker.CIVILIAN, Faction.MARINE) > SeaBonds.start(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE),
            "townsfolk trust a Marine more than a pirate");
        SeaTalk.Context today = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Ada", 4, SeaTalk.Trade.FISHER,
            Faction.MARINE, 10, false, false, true, true, 0b111111, true, true, false);
        Check.that(SeaTalk.answer(today, SeaTalk.Choice.WHO).regard() == 0 && SeaTalk.answer(today, SeaTalk.Choice.CHAT).regard() == 0
            && SeaTalk.answer(today, SeaTalk.Choice.NEWS).regard() == 0 && SeaTalk.answer(today, SeaTalk.Choice.KIND_WORD).regard() == 0
            && SeaTalk.answer(today, SeaTalk.Choice.TOPIC_3).regard() == 0, "what was said already is not paid again");
        // a friend is reachable in a few days of talk (own side: name, a chat, every topic, the news)
        int first = SeaBonds.SAME_SIDE + SeaBonds.WHO + SeaBonds.CHAT + 6 * SeaBonds.TOPIC + SeaBonds.NEWS;
        Check.that(first >= SeaBonds.FRIENDLY && first + 2 * (SeaBonds.CHAT + SeaBonds.NEWS) >= SeaBonds.FRIEND, "a friend in a few days");
    }

    /** Townsfolk: their looks dressed for their trades, painted, men and women, names from both lists. */
    static void civilians() {
        boolean men = false;
        boolean women = false;
        java.util.Set<SeaTalk.Trade> trades = java.util.EnumSet.noneOf(SeaTalk.Trade.class);
        for (int look = 0; look < CivilianRules.LOOKS.length; look++) {
            Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + ".png"))
                && Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_closed.png")),
                "every civilian look has its skin and its shut eyes: " + look);
            men |= !CivilianRules.female(look);
            women |= CivilianRules.female(look);
            trades.add(CivilianRules.trade(look));
        }
        Check.that(men && women, "townsmen and townswomen");
        Check.that(trades.size() == SeaTalk.Trade.values().length, "every trade has a look");
        Check.that(!SeaNames.given(1, true).equals(SeaNames.given(1, false)), "women's and men's names");
        Check.that(CivilianRules.FAR > CivilianRules.NEAR && CivilianRules.CROWD > 0, "townsfolk spawn numbers in range");
    }
}
