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
import com.hexhaki.piece.Standing;
import java.util.ArrayList;
import java.util.List;

/**
 * Talking with a pirate, a marine or a civilian (pure, tested). HexGhoul's system made HexPiece's: a conversation is pages, what the NPC
 * says and what the player can answer ({@link Choice}); what it says depends on who it is ({@link Speaker}, its rank or its trade), its
 * temper (each its own voice), how it stands with the player ({@link SeaBonds}) and the flag the player sails under; every answer is a
 * {@link Reply}: its words, what it does to the NPC's trust, and what the server does then ({@link Effect}). The other side's fighters
 * never talk to a player (they fight); a fighter of the player's own side can be asked to sail with them.
 */
public final class SeaTalk {
    /** Who is talking. */
    public enum Speaker {
        PIRATE, MARINE, CIVILIAN,
        /** 4.2.0: the player's own child (npc/Child). */
        CHILD
    }

    /** Its temper: each speaker has its own three (a civilian five), each its own voice. */
    public enum Temper {
        ROWDY(Speaker.PIRATE, "Rowdy"), CUNNING(Speaker.PIRATE, "Cunning"), LOYAL(Speaker.PIRATE, "Loyal"),
        DUTIFUL(Speaker.MARINE, "Dutiful"), STERN(Speaker.MARINE, "Stern"), EASY(Speaker.MARINE, "Easygoing"),
        KIND(Speaker.CIVILIAN, "Kind"), TIMID(Speaker.CIVILIAN, "Timid"), GRUFF(Speaker.CIVILIAN, "Gruff"), CHATTY(Speaker.CIVILIAN, "Chatty"),
        SHREWD(Speaker.CIVILIAN, "Shrewd"),
        // 4.2.0: a child's
        CHEERFUL(Speaker.CHILD, "Cheerful"), SHY(Speaker.CHILD, "Shy"), CHEEKY(Speaker.CHILD, "Cheeky");

        public final Speaker speaker;
        public final String label;

        Temper(Speaker speaker, String label) {
            this.speaker = speaker;
            this.label = label;
        }

        /** The {@code seed}-th temper of {@code speaker}. */
        public static Temper of(Speaker speaker, int seed) {
            List<Temper> own = new ArrayList<>();
            for (Temper temper : values()) {
                if (temper.speaker == speaker) {
                    own.add(temper);
                }
            }
            return own.get(Math.floorMod(seed, own.size()));
        }
    }

    /** What the player can say (sent by ordinal: new ones go at the end). */
    public enum Choice {
        WHO("Who are you?"),
        CHAT("Talk a while."),
        NEWS("Heard any news?"),
        TOPIC_1(""), TOPIC_2(""), TOPIC_3(""), TOPIC_4(""), TOPIC_5(""), TOPIC_6(""),
        BACK("Back."),
        KIND_WORD("Stay safe out there."),
        INVITE("Come with me."),
        FOLLOW("Follow me."),
        STAY("Hold here."),
        PART("Go your own way."),
        INSULT("Get out of my sight."),
        LEAVE("Farewell."),
        // Romance, a family, teaching a child
        COURT("Will you be mine?"),
        PROPOSE("Marry me."),
        TEACH("Let me teach you something."),
        // The page of other things to say
        MORE("Pass the time with me."),
        BRAG("Do you know who I am?"),
        JOKE("Tell me a joke."),
        ADVICE("Any advice for me?"),
        RUMOURS("What do people say about me?"),
        COMPLIMENT("You're alright, you know that?"),
        DRINK("Let's have a drink!"),
        // HexGhoul's romance (npc/SeaRomance)
        FLIRT("You look good today."),
        SWEET("Be sweet. (romance)"),
        LOVE_YOU("I love you."),
        KISS("Kiss me."),
        HUG("Come here. (a hug)"),
        US("Let's talk about us."),
        US_LOVE("What do you love about me?"),
        US_MET("Do you remember when we met?"),
        US_FUTURE("Where do you see us in a year?"),
        US_JEALOUS("Do you ever get jealous?"),
        US_DANGER("What if I were in danger?"),
        US_SWEET("Tell me something sweet."),
        // 5.1.2: a shipwright's counter
        SHIPYARD("Let's talk ships."),
        // A cook's menu
        GALLEY("What's cooking?"),
        // A pirate robs a townsperson (npc/Robbery, server/RobberyServer)
        ROB("Hand over your valuables."),
        /** Living aboard the player's ship (server/ShipFamily): asked to, and to live ashore again. */
        ABOARD("Come live aboard with me."),
        ASHORE("Let's find you a home ashore."),
        /** The family moves to the player's other ship (server/FamilyShip). */
        NEW_SHIP("We're changing ships. This one is home now."),
        /** Which kiss (npc/Kiss, in its order). */
        KISS_LIPS("On the lips."),
        KISS_CHEEK("On my cheek."),
        KISS_BROW("On the forehead."),
        KISS_HAND("On the hand."),
        KISS_DIP("Sweep them off their feet."),
        KISS_LIFT("Lift them up."),
        /** A date, the two of them (server/Hearts). */
        DATE("Let's go out, just us."),
        /** The market (server/MarketServer): with whoever deals in anything. */
        TRADE("Let's trade."),
        /** The island's deed (server/Realm): with its mayor. */
        DEED("Let's talk about the island."),
        /** Heart to heart (npc/HeartTalk, server/HeartServer): what about, a second page of it, the three answers, and another one. */
        HEART("Talk with me a while."),
        HEART_ANY("Whatever's on your mind."),
        HEART_FLIRT(HeartTalk.Topic.FLIRT.asked), HEART_CUTE(HeartTalk.Topic.CUTE.asked), HEART_LOVING(HeartTalk.Topic.LOVING.asked),
        HEART_DREAMS(HeartTalk.Topic.DREAMS.asked), HEART_WORK(HeartTalk.Topic.WORK.asked), HEART_BOUNTY(HeartTalk.Topic.BOUNTY.asked),
        HEART_TITLES(HeartTalk.Topic.TITLES.asked), HEART_PLACES(HeartTalk.Topic.PLACES.asked), HEART_VILLAGE(HeartTalk.Topic.VILLAGE.asked),
        HEART_SHIP(HeartTalk.Topic.SHIP.asked), HEART_KIDS(HeartTalk.Topic.KIDS.asked), HEART_OTHERS(HeartTalk.Topic.OTHERS.asked),
        HEART_MORE("About the life we lead."),
        SAY_1(""), SAY_2(""), SAY_3(""),
        HEART_NEXT("Go on. Another one."),
        /** The two of them, married, lie down together (server/CosyServer). */
        BED("Let's go to bed."),
        /** About the two of them: what the partner likes, and a game of how well the player knows it (server/LongingServer). */
        US_LIKES("What do you like?"),
        US_QUIZ("How well do I know you?"),
        /** A slow dance, here and now (server/DanceServer). */
        DANCE("Dance with me."),
        /** A blanket under the night sky (server/StarServer). */
        STARS("Let's watch the stars."),
        /** Who blinks first, here and now (server/StareServer). */
        STARE("Bet you blink first."),
        /** The player's baby or toddler: a game, a tickle, up into the arms (server/CarryServer). */
        PLAY("Peekaboo!"),
        TICKLE("Tickle, tickle, tickle!"),
        PICK_UP("Come here, up you go."),
        /** Hand in hand, and whatever the player does next (npc/NearGame, server/RomanceActs). */
        CLOSE("Come close to me."),
        /** A conversation that goes somewhere (npc/Dialogue, server/DialogueServer): what to talk about, and the player's answers. */
        TALK("Let's talk."),
        ASK_1(""), ASK_2(""), ASK_3(""), ASK_4(""), ASK_5(""), ASK_6(""),
        ANSWER_1(""), ANSWER_2(""), ANSWER_3(""), ANSWER_4(""), ANSWER_5(""), ANSWER_6(""),
        /** A gun of their own, and learning to shoot it (server/AimServer; its words depend on whether they have one). */
        GUN("I want you to learn to shoot."),
        /** Out of danger (server/Homefront): they run home; the whole family does; and which place that is. */
        GO_HOME("Go home, quick!"),
        ALL_HOME("Everyone, go home!"),
        SET_HOME("This is our home now."),
        /** The partner and the children all at once (server/Ashore): along with the player, or to wait where they are. */
        ALL_COME("Everyone, come with me!"),
        ALL_WAIT("Everyone, wait here."),
        /** What they were given to wear (server/JewelGifts). */
        JEWELS("About what you're wearing..."),
        /** A hand with the day's work, a husband's or wife's (server/ChoreServer). */
        HELP("Could you give me a hand?");

        /** How many subjects a page has room for, and how many answers. */
        public static final int ASKS = 6;
        public static final int ANSWERS = 6;
        /** 4.3.2: the page of other things to say, in its order. */
        public static final Choice[] SOCIAL = {BRAG, JOKE, ADVICE, RUMOURS, COMPLIMENT, DRINK};
        /** 4.7.3: the romance page (HexGhoul's "Be sweet to NAME. (romance)"), and talking about the two of them. */
        public static final Choice[] ROMANCE = {LOVE_YOU, CLOSE, KISS, HEART, DANCE, STARS, STARE, DATE, US};
        /** Heart to heart: the two pages of what to talk about. */
        public static final Choice[] HEARTS = {HEART_ANY, HEART_FLIRT, HEART_CUTE, HEART_LOVING, HEART_DREAMS, HEART_KIDS, HEART_OTHERS, HEART_MORE};
        public static final Choice[] LIFE = {HEART_SHIP, HEART_WORK, HEART_BOUNTY, HEART_TITLES, HEART_PLACES, HEART_VILLAGE};
        /** The page of kisses, as npc/Kiss has them (the page itself has a hug below them). */
        public static final Choice[] KISSES = {KISS_LIPS, KISS_CHEEK, KISS_BROW, KISS_HAND, KISS_DIP, KISS_LIFT};
        public static final Choice[] ABOUT_US = {US_LOVE, US_MET, US_FUTURE, US_JEALOUS, US_DANGER, US_SWEET};

        private final String text;

        Choice(String text) {
            this.text = text;
        }

        public String text() {
            return this.text;
        }

        /** Which kiss it asks for, or null. */
        public Kiss kiss() {
            return this.ordinal() >= KISS_LIPS.ordinal() && this.ordinal() <= KISS_LIFT.ordinal() ? Kiss.byOrdinal(this.ordinal() - KISS_LIPS.ordinal()) : null;
        }

        /** What it asks to talk about, or null. */
        public HeartTalk.Topic heart() {
            return this.ordinal() >= HEART_FLIRT.ordinal() && this.ordinal() <= HEART_OTHERS.ordinal()
                ? HeartTalk.Topic.values()[this.ordinal() - HEART_FLIRT.ordinal()] : null;
        }

        /** Which of a conversation's three answers it is (0 to 2), or -1. */
        public int said() {
            return this.ordinal() >= SAY_1.ordinal() && this.ordinal() <= SAY_3.ordinal() ? this.ordinal() - SAY_1.ordinal() : -1;
        }

        /** Which of a page's subjects it brings up (0 to 5), or -1. */
        public int ask() {
            return this.ordinal() >= ASK_1.ordinal() && this.ordinal() <= ASK_6.ordinal() ? this.ordinal() - ASK_1.ordinal() : -1;
        }

        /** Which of a conversation's answers it is (0 to 5), or -1. */
        public int answer() {
            return this.ordinal() >= ANSWER_1.ordinal() && this.ordinal() <= ANSWER_6.ordinal() ? this.ordinal() - ANSWER_1.ordinal() : -1;
        }

        public static Choice byOrdinal(int ordinal) {
            Choice[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : LEAVE;
        }

        /** The topic this is (0 to 5), or -1. */
        public int topic() {
            return this.ordinal() >= TOPIC_1.ordinal() && this.ordinal() <= TOPIC_6.ordinal() ? this.ordinal() - TOPIC_1.ordinal() : -1;
        }

        public static Choice topic(int index) {
            return values()[TOPIC_1.ordinal() + index];
        }
    }

    /** What the server does after an answer. */
    public enum Effect {
        NONE, TOPICS, BACK, ALLY, FOLLOW, STAY, PART, ANGER, FLEE, CLOSE,
        /** 4.2.0: they become the player's partner; they marry; the night together (a fade; a child conceived); the lessons' page. */
        PARTNER, MARRY, LESSONS,
        /** 4.3.2: the page of other things to say. */
        SOCIAL,
        /** 4.7.3: the romance page; talking about the two of them; a kiss; a hug (the NPC comes to them: server/RomanceActs). */
        ROMANCE, ABOUT_US, KISS, HUG,
        /** 5.1.2: the shipwright's counter opens (server/ShipwrightServer). */
        SHIPYARD,
        /** 5.4.7: the cook's menu opens (server/GalleyServer). */
        GALLEY,
        /** They move aboard the player's ship; they ask to be set down ashore; the whole family moves to the player's other ship. */
        MOVE_IN, MOVE_OUT, MOVE_SHIP,
        /** The page of kisses. */
        KISSES,
        /** The player's little one picked up. */
        PICK_UP,
        /** A date: where to, and off they go. */
        DATE,
        /** The market opens (server/MarketServer). */
        MARKET,
        /** The island's deed is brought out (server/Realm). */
        DEED,
        /** Heart to heart: the pages of it are the server's (server/HeartServer). */
        HEART,
        /** To bed, the two of them (server/CosyServer). */
        BED,
        /** What the partner likes; the game of it (server/LongingServer). */
        LIKES, QUIZ,
        /** The two of them dance (server/DanceServer). */
        DANCE,
        /** The two of them watch the stars (server/StarServer). */
        STARS,
        /** The two of them stare each other down (server/StareServer). */
        STARE,
        /** The two of them hand in hand (server/RomanceActs). */
        NEAR,
        /** A conversation: its pages are the server's (server/DialogueServer). */
        TALK,
        /** They go home, or everybody of the player's does; this is home from now on (server/Homefront). */
        GO_HOME, ALL_HOME, SET_HOME,
        /** All of the player's own come along, or wait (server/Ashore). */
        ALL_COME, ALL_WAIT
    }

    /**
     * Everything a page depends on: who is talking (its speaker, temper, rank 0 to 2 for a fighter, a woman or not, its given name, its
     * seed, its trade for a civilian), the flag the player sails under, its trust in them, whether it sails with them (and follows), and
     * what has been said: today's talk, its name asked, the topics it has told them about (bits), today's news, today's kind word; room for
     * another to sail with them. {@code home}: what there is to say of where they live: 1 to come and live aboard, 2 they do, and with either
     * {@link #GOES}, {@link #HOT}, {@link #HERE} and {@link #WARM}.
     */
    public record Context(Speaker speaker, Temper temper, int rank, boolean female, String given, int seed, Trade trade, Faction player,
                          int regard, boolean ally, boolean following, boolean chattedToday, boolean asked, int learned, boolean newsToday,
                          boolean kindToday, boolean allyRoom, Family family, Standing standing, int home) {
        /** Added to {@code home}: they can go home now; there is danger about; this place can be made the home; the Marines hunt the player here. */
        public static final int GOES = 4;
        public static final int HOT = 8;
        public static final int HERE = 16;
        public static final int WARM = 32;
        /** Added to it as well: there are others of the family near to ask along with them; two and more walk with the player. */
        public static final int COME = 64;
        public static final int WAIT = 128;

        /** Of living aboard: 0 nothing, 1 to come and live aboard, 2 to live ashore again, 3 that or to move to the player's other ship. */
        public int berth() {
            return this.home & 3;
        }

        public boolean goes() {
            return (this.home & GOES) != 0;
        }

        /** Whether there is danger about, and they are the player's own. */
        public boolean hot() {
            return (this.home & HOT) != 0;
        }

        public boolean warm() {
            return (this.home & WARM) != 0;
        }

        /** No ship of the player's near to live on. */
        public Context(Speaker speaker, Temper temper, int rank, boolean female, String given, int seed, Trade trade, Faction player, int regard,
                       boolean ally, boolean following, boolean chattedToday, boolean asked, int learned, boolean newsToday, boolean kindToday,
                       boolean allyRoom, Family family, Standing standing) {
            this(speaker, temper, rank, female, given, seed, trade, player, regard, ally, following, chattedToday, asked, learned, newsToday,
                kindToday, allyRoom, family, standing, 0);
        }

        /** Whether it lives aboard the player's ship. */
        public boolean aboard() {
            return this.berth() >= 2;
        }

        public Context(Speaker speaker, Temper temper, int rank, boolean female, String given, int seed, Trade trade, Faction player, int regard,
                       boolean ally, boolean following, boolean chattedToday, boolean asked, int learned, boolean newsToday, boolean kindToday,
                       boolean allyRoom) {
            this(speaker, temper, rank, female, given, seed, trade, player, regard, ally, following, chattedToday, asked, learned, newsToday,
                kindToday, allyRoom, Family.NONE, Standing.NONE);
        }

        public Context(Speaker speaker, Temper temper, int rank, boolean female, String given, int seed, Trade trade, Faction player, int regard,
                       boolean ally, boolean following, boolean chattedToday, boolean asked, int learned, boolean newsToday, boolean kindToday,
                       boolean allyRoom, Family family) {
            this(speaker, temper, rank, female, given, seed, trade, player, regard, ally, following, chattedToday, asked, learned, newsToday,
                kindToday, allyRoom, family, Standing.NONE);
        }

        /** A pirate before an Admiral. */
        public boolean terrified() {
            return this.speaker == Speaker.PIRATE && this.standing.admiral();
        }

        public boolean sameSide() {
            return this.speaker == Speaker.PIRATE && this.player == Faction.PIRATE || this.speaker == Speaker.MARINE
                && this.player == Faction.MARINE;
        }
    }

    /**
     * 4.2.0: how the player and the one talking stand as a family: a man and a woman ({@code opposite}), courting ({@code stage} 1) or
     * married (2), taken by someone else, the player taken by someone else, the mother (of the two) expecting and how far along (-1 none),
     * the player a woman; for the player's own child ({@link #kid}), what a child needs.
     */
    public record Family(boolean opposite, int stage, boolean taken, boolean playerTaken, double expecting, boolean playerFemale, Kid kid) {
        public static final Family NONE = new Family(false, 0, false, false, -1.0, false, null);

        public boolean partner() {
            return this.stage >= 1;
        }

        public boolean married() {
            return this.stage >= 2;
        }
    }

    /**
     * 4.2.0: the player's own child: how old ({@code age}), what each lesson has come to (0 to 100, in Lesson order), which it was taught
     * today (bits), what it calls the player ("Mom", "Dad"), its other parent's name, the player's fighting style (its fighting lesson).
     */
    public record Kid(com.hexhaki.piece.family.ChildRules.Age age, int[] lessons, int taughtToday, String parentWord, String otherParent,
                      String style) {
    }

    /** A page: what it says, the answers, and the words shown for each (the answer's own when empty). */
    public record Page(String line, List<Choice> choices, List<String> labels) {
        public String label(int i) {
            String label = i < this.labels.size() ? this.labels.get(i) : "";
            return label == null || label.isEmpty() ? this.choices.get(i).text() : label;
        }
    }

    /** What an answer brings: its words, the change in its trust, what happens. */
    public record Reply(String line, int regard, Effect effect) {
    }

    /** A civilian's trade (its title on the talk, what it tells of its work). */
    public enum Trade {
        FISHER("Fisher"), MERCHANT("Merchant"), SAILOR("Sailor"), SHIPWRIGHT("Shipwright"), INNKEEPER("Innkeeper"), FARMER("Farmer"),
        DOCKHAND("Dockhand"), DOCTOR("Doctor"),
        /** 5.4.7: the cook, who sells a day's menu of seafood and the cookbook (cooking/Galley). */
        COOK("Cook"),
        /** The rich of a town, who buy Devil Fruits (market/FruitTrade), and the one who runs it. */
        NOBLE("Noble"), MAYOR("Mayor"),
        /** On the road from island to island, a stall on their back: the one townsperson met away from a village (server/CivilianSpawner). */
        TRAVELER("Traveling Merchant"),
        /** Someone with no trade: most of a town, and whoever gave theirs up to marry. */
        TOWNSFOLK("Townsfolk"),
        /** The one who buys any Devil Fruit, at a price for each rarity (market/FruitTrade); his title stands over his name. */
        DEALER("Devil Fruit Dealer"),
        /** The one who buys jewelry (jewel/Jewel) at the best price, and wears some; the title stands over the name as a dealer's does. */
        JEWELER("Jeweler");

        public final String title;

        Trade(String title) {
            this.title = title;
        }

        public static Trade of(int seed) {
            Trade[] all = values();
            return all[Math.floorMod(seed, all.length)];
        }
    }

    private SeaTalk() {
    }

    /** True if it talks to a player under {@code player}'s flag at all: never the other side's fighters, never one that hates them. */
    public static boolean talks(Speaker speaker, Faction player, int regard) {
        if (speaker == Speaker.CHILD) {
            return true;
        }
        if (regard <= SeaBonds.ENEMY) {
            return false;
        }
        return speaker == Speaker.CIVILIAN || !(speaker == Speaker.PIRATE && player == Faction.MARINE
            || speaker == Speaker.MARINE && player == Faction.PIRATE);
    }

    /** 4.2.7: whether it talks with them now: as {@link #talks(Speaker, Faction, int)}, and a pirate before an Admiral always does (it begs). */
    public static boolean talks(Context c) {
        return c.terrified() || talks(c.speaker(), c.player(), c.regard());
    }

    /**
     * 4.2.7: what it says in {@code situation} (SeaLines.SITUATIONS) to a player who stands where they stand (the player's title, bounty
     * or merit and its own name in it); null when it has nothing of the kind (a child; a context without a standing to the flag).
     */
    static String said(Context c, String situation, int roll) {
        if (c.standing().side() != c.player() || c.speaker() == Speaker.CHILD || c.family().partner()) { // (a partner says no stranger's words)
            return null;
        }
        String speaker = c.speaker() == Speaker.PIRATE ? "pirate" : c.speaker() == Speaker.MARINE ? "marine" : "civilian";
        List<String> found = SeaLines.get().find(speaker, situation, c.standing().band(), c.temper().name());
        return found.isEmpty() ? null : SeaLines.fill(pick(found.toArray(new String[0]), roll), c.standing(), c.given());
    }

    /** 4.2.8: what it says with a sea king about (the Lord of the Coast near and in sight): afraid, whoever it is; null if it has nothing. */
    public static String seaKing(Context c) {
        String speaker = switch (c.speaker()) {
            case PIRATE -> "pirate";
            case MARINE -> "marine";
            case CHILD -> "child";
            default -> "civilian";
        };
        List<String> found = SeaLines.get().find(speaker, "seaking", c.standing().band(), c.temper().name());
        return found.isEmpty() ? null : SeaLines.fill(pick(found.toArray(new String[0]), c.seed() + c.regard()), c.standing(), c.given());
    }

    /**
     * 4.2.7: how much it must trust a player of its side before it sails with them, by their standing: a famous name asks less (a
     * Supernova or a captain FRIENDLY, a Yonko, the King, an Admiral or the Fleet Admiral anyone who does not dislike them).
     */
    static int inviteAt(Context c) {
        if (c.standing().side() != c.player()) {
            return SeaBonds.FRIEND;
        }
        int level = c.standing().level();
        return level >= 4 ? 0 : level >= 2 ? SeaBonds.FRIENDLY : SeaBonds.FRIEND;
    }

    /** Its title on the talk: "Pirate Officer", "Marine Captain", a civilian's trade. */
    public static String title(Context c) {
        return switch (c.speaker()) {
            case PIRATE -> SeaRules.TITLES[0][Math.max(0, Math.min(2, c.rank()))];
            case MARINE -> SeaRules.TITLES[1][Math.max(0, Math.min(2, c.rank()))];
            case CHILD -> "Your " + (c.family().kid() == null ? "" : switch (c.family().kid().age()) {
                case BABY -> "baby ";
                case TODDLER -> "little ";
                case TEEN -> "teenage ";
                case GROWN -> "grown ";
                default -> "";
            }) + (c.female() ? "daughter" : "son");
            default -> c.trade() == null ? "Townsfolk" : c.trade().title;
        };
    }

    /** The first page: its greeting, and the answers. */
    public static Page open(Context c) {
        List<Choice> choices = choices(c);
        return new Page(greeting(c), choices, labels(c, choices));
    }

    /** The topics' page ("Talk a while."): the topics it will talk about, and the way back. */
    public static Page topics(Context c) {
        List<Choice> choices = new ArrayList<>();
        String[] asked = topicLabels(c.speaker());
        if (c.speaker() == Speaker.CHILD) {
            for (int i = 0; i < asked.length; i++) {
                choices.add(Choice.topic(i));
            }
            choices.add(Choice.BACK);
            choices.add(Choice.LEAVE);
            return new Page(pick(new String[] {"Yeah? What do you wanna talk about?", "Okay! Ask me anything!", "Hmm? What is it?"}, c.seed()
                + c.regard()), choices, labels(c, choices));
        }
        for (int i = 0; i < asked.length; i++) {
            choices.add(Choice.topic(i));
        }
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        return new Page(pick(TOPICS_OPENED, c.seed() + c.regard()), choices, labels(c, choices));
    }

    /** Whether {@code trade} buys Devil Fruits (market/FruitTrade). */
    public static boolean fruits(Trade trade) {
        return trade == Trade.NOBLE || trade == Trade.DEALER;
    }

    /** Whether {@code trade} deals in anything: goods (market/Goods), or Devil Fruits. */
    static boolean trades(Trade trade) {
        return fruits(trade) || !com.hexhaki.piece.market.Goods.kinds(trade).isEmpty();
    }

    /** A noble with a fruit just bought. */
    public static String fruitBought(Trade trade, int roll) {
        return pick(trade == Trade.DEALER ? DEALER_BOUGHT : FRUIT_BOUGHT, roll);
    }

    /** The answers it allows now on the first page. */
    public static List<Choice> choices(Context c) {
        List<Choice> out = new ArrayList<>();
        if (c.hot()) {
            // no time for anything else
            if (c.goes()) {
                out.add(Choice.GO_HOME);
                out.add(Choice.ALL_HOME);
            }
            if (c.speaker() == Speaker.CHILD && small(c)) {
                out.add(Choice.PICK_UP);
            }
            if (c.speaker() == Speaker.CHILD ? !small(c) || c.family().kid().age().walks() : c.family().partner() || c.ally()) {
                out.add(c.following() ? Choice.STAY : Choice.FOLLOW);
            }
            out.add(Choice.LEAVE);
            return out;
        }
        if (c.warm() && c.goes()) {
            out.add(Choice.GO_HOME); // before anything else there is to say
            out.add(Choice.ALL_HOME);
        }
        if (c.speaker() == Speaker.CHILD && small(c)) {
            boolean walks = c.family().kid().age().walks();
            out.add(Choice.PICK_UP);
            out.add(Choice.PLAY);
            out.add(Choice.TICKLE);
            if (walks) {
                out.add(Choice.TEACH);
                out.add(c.following() ? Choice.STAY : Choice.FOLLOW);
                together(c, out);
            }
            home(c, out);
            out.add(Choice.LEAVE);
            return out;
        }
        if (c.speaker() == Speaker.CHILD) {
            out.add(Choice.WHO);
            out.add(Choice.TALK);
            out.add(Choice.TEACH);
            out.add(Choice.NEWS);
            out.add(Choice.KIND_WORD);
            out.add(c.following() ? Choice.STAY : Choice.FOLLOW);
            together(c, out);
            home(c, out);
            out.add(Choice.LEAVE);
            return out;
        }
        if (c.terrified()) {
            // 4.2.7: a pirate before an Admiral: it answers whatever it is asked, and runs when told to
            out.add(Choice.WHO);
            out.add(Choice.CHAT);
            out.add(Choice.NEWS);
            out.add(Choice.INSULT);
            out.add(Choice.LEAVE);
            return out;
        }
        if (c.speaker() == Speaker.CIVILIAN && c.trade() == Trade.SHIPWRIGHT) {
            out.add(Choice.SHIPYARD); // 5.1.2: first: what one comes to a shipwright for
        }
        if (c.speaker() == Speaker.CIVILIAN && c.trade() == Trade.COOK) {
            out.add(Choice.GALLEY); // 5.4.7: first: what one comes to a cook for
        }
        if (c.speaker() == Speaker.CIVILIAN && trades(c.trade())) {
            out.add(Choice.TRADE);
        }
        if (c.speaker() == Speaker.CIVILIAN && c.trade() == Trade.MAYOR) {
            out.add(Choice.DEED);
        }
        out.add(Choice.TALK);
        if (!c.asked() && !c.family().partner()) {
            out.add(Choice.WHO); // (once told, it is among the other things to say)
        }
        if (!c.family().partner()) {
            out.add(Choice.NEWS);
        }
        if (c.family().partner() && !c.ally()) {
            out.add(c.following() ? Choice.STAY : Choice.FOLLOW);
            together(c, out);
        }
        if (c.speaker() != Speaker.CIVILIAN && c.sameSide()) {
            if (c.ally()) {
                out.add(c.following() ? Choice.STAY : Choice.FOLLOW);
                out.add(Choice.PART);
            } else if (!c.family().taken() && c.regard() >= Math.min(SeaBonds.FRIENDLY, inviteAt(c))) {
                out.add(Choice.INVITE);
            }
        }
        // 4.2.0: romance, with a man or a woman who can (a townsperson, or a fighter of the player's own side); 7.1.8: with another
        // player's partner or spouse nothing of it is offered, and nothing of it answered (court, propose, romance): a friend at most
        Family f = c.family();
        boolean can = f.opposite() && (c.speaker() == Speaker.CIVILIAN || c.sameSide());
        if (can && !f.taken()) {
            if (!f.partner() && !f.playerTaken() && c.regard() >= SeaBonds.FRIEND) {
                out.add(Choice.COURT);
            } else if (f.stage() == 1) {
                out.add(Choice.PROPOSE);
            }
            // 4.7.3: HexGhoul's romance: flirting with one who could fall for them; a partner's romance page
            if (f.partner()) {
                out.add(Choice.SWEET);
                if (c.speaker() == Speaker.CIVILIAN) {
                    out.add(Choice.GUN);
                }
                out.add(Choice.JEWELS);
                if (f.married()) {
                    out.add(Choice.HELP);
                }
            } else if (!f.playerTaken()) {
                out.add(Choice.FLIRT);
            }
        }
        out.add(Choice.MORE);
        home(c, out);
        if (!c.ally() && !f.partner() && !c.aboard()) {
            if (c.player() == Faction.PIRATE && c.speaker() == Speaker.CIVILIAN) {
                out.add(Choice.ROB); // 5.4.9: its own choice (it was the insult's words for a pirate before a townsperson)
            }
        }
        out.add(Choice.LEAVE);
        return out;
    }

    /** All of the family at once: along with the player, or to wait. */
    private static void together(Context c, List<Choice> out) {
        if ((c.home() & Context.COME) != 0) {
            out.add(Choice.ALL_COME);
        } else if ((c.home() & Context.WAIT) != 0) {
            out.add(Choice.ALL_WAIT);
        }
    }

    /** To live aboard the player's ship, or ashore again (what {@code home} allows: server/ShipFamily.offered). */
    private static void home(Context c, List<Choice> out) {
        if (c.berth() == 1) {
            out.add(Choice.ABOARD);
        } else if (c.aboard()) {
            if (c.berth() == 3) {
                out.add(Choice.NEW_SHIP);
            }
            out.add(Choice.ASHORE);
        }
        if ((c.home() & Context.HERE) != 0) {
            out.add(Choice.SET_HOME);
        }
        if (c.goes() && !c.warm()) {
            out.add(Choice.GO_HOME);
        }
    }

    /** The words on each answer (a topic's question, the invitation in the speaker's own terms). */
    static List<String> labels(Context c, List<Choice> choices) {
        List<String> out = new ArrayList<>();
        String[] topics = topicLabels(c.speaker());
        for (Choice choice : choices) {
            int topic = choice.topic();
            if (topic >= 0) {
                out.add(topics[Math.min(topic, topics.length - 1)]);
            } else if (choice == Choice.DRINK) {
                out.add(c.speaker() == Speaker.PIRATE ? "Let's have a drink!" : c.speaker() == Speaker.MARINE ? "Join me for a drink after your shift?"
                    : "Let me buy you a drink.");
            } else if (choice == Choice.INVITE) {
                out.add(c.speaker() == Speaker.PIRATE ? "Sail with me. Join my crew." : "Fall in. Patrol with me.");
            } else if (choice == Choice.STAY && (c.speaker() == Speaker.CHILD || c.family().partner())) {
                out.add("Stop following me.");
            } else if (choice == Choice.GO_HOME && !c.hot() && !c.warm()) {
                out.add("Go on home, I'll see you there.");
            } else if (choice == Choice.PICK_UP) {
                out.add("Pick " + c.given() + " up.");
            } else if (choice == Choice.PLAY && c.family().kid() != null && c.family().kid().age().walks()) {
                out.add("Let's play!");
            } else if (c.speaker() == Speaker.CHILD && choice == Choice.WHO) {
                out.add("How are you, sweetheart?");
            } else if (c.speaker() == Speaker.CHILD && choice == Choice.KIND_WORD) {
                out.add("I'm proud of you.");
            } else if (c.speaker() == Speaker.CHILD && choice == Choice.NEWS) {
                out.add("What did you do today?");
            } else if (choice == Choice.SWEET) {
                out.add("Be sweet to " + c.given() + ". (romance)"); // 4.7.3: HexGhoul's words
            } else if (choice == Choice.KISS) {
                out.add("Kiss " + c.given() + ".");
            } else if (choice.kiss() != null) {
                out.add(switch (choice.kiss()) {
                    case LIPS -> "Kiss " + c.given() + " on the lips.";
                    case CHEEK -> "Ask for one on the cheek.";
                    case BROW -> "Kiss " + c.given() + "'s forehead.";
                    case HAND -> "Kneel and kiss " + c.given() + "'s hand.";
                    case DIP -> "Dip " + c.given() + " and steal one.";
                    default -> "Lift " + c.given() + " up and spin.";
                });
            } else if (choice == Choice.HUG) {
                out.add("Hug " + c.given() + ".");
            } else if (choice == Choice.CLOSE) {
                out.add("Take " + c.given() + "'s hands.");
            } else {
                out.add("");
            }
        }
        return out;
    }

    /** What it says back to {@code choice}. */
    public static Reply answer(Context c, Choice choice) {
        if (choice == Choice.ABOARD || choice == Choice.ASHORE || choice == Choice.NEW_SHIP) {
            boolean may = choice == Choice.ABOARD ? c.berth() == 1 : choice == Choice.ASHORE ? c.aboard() : c.berth() == 3;
            return new Reply("", 0, !may ? Effect.NONE : choice == Choice.ABOARD ? Effect.MOVE_IN : choice == Choice.ASHORE ? Effect.MOVE_OUT
                : Effect.MOVE_SHIP); // (its words: ShipFamily)
        }
        if (choice == Choice.GO_HOME || choice == Choice.ALL_HOME) {
            return new Reply("", 0, !c.goes() ? Effect.NONE : choice == Choice.GO_HOME ? Effect.GO_HOME : Effect.ALL_HOME); // (their words: Homefront)
        }
        if (choice == Choice.ALL_COME || choice == Choice.ALL_WAIT) {
            boolean may = (c.home() & (choice == Choice.ALL_COME ? Context.COME : Context.WAIT)) != 0;
            return new Reply("", 0, !may ? Effect.NONE : choice == Choice.ALL_COME ? Effect.ALL_COME : Effect.ALL_WAIT); // (their words: Ashore)
        }
        if (choice == Choice.SET_HOME) {
            return new Reply("", 0, (c.home() & Context.HERE) != 0 ? Effect.SET_HOME : Effect.NONE);
        }
        if (c.speaker() == Speaker.CHILD) {
            return childAnswer(c, choice);
        }
        switch (choice) {
            case KISS_LIPS, KISS_CHEEK, KISS_BROW, KISS_HAND, KISS_DIP, KISS_LIFT, FLIRT, SWEET, LOVE_YOU, KISS, HUG, DATE, US, US_LOVE, US_MET, US_FUTURE, US_JEALOUS, US_DANGER, US_SWEET,
                HEART, HEART_ANY, HEART_FLIRT, HEART_CUTE, HEART_LOVING, HEART_DREAMS, HEART_WORK, HEART_BOUNTY, HEART_TITLES, HEART_PLACES, HEART_VILLAGE,
                HEART_SHIP, HEART_KIDS, HEART_OTHERS, HEART_MORE, SAY_1, SAY_2, SAY_3, HEART_NEXT, BED, US_LIKES, US_QUIZ, DANCE, STARS, STARE, CLOSE, GUN, JEWELS, HELP -> {
                return romance(c, choice);
            }
            case COURT -> {
                return court(c);
            }
            case PROPOSE -> {
                return propose(c);
            }
            default -> {
            }
        }
        int topic = choice.topic();
        if (topic >= 0) {
            boolean known = (c.learned() & 1 << topic) != 0;
            return new Reply(topic(c, topic), known ? 0 : SeaBonds.TOPIC, Effect.NONE);
        }
        return switch (choice) {
            case WHO -> new Reply(whoKnown(c), c.asked() ? 0 : SeaBonds.WHO, Effect.NONE);
            case CHAT -> c.chattedToday() ? new Reply(pick(TALKED_OUT, c.seed()), 0, Effect.TOPICS)
                : new Reply(chatOpened(c), SeaBonds.CHAT, Effect.TOPICS);
            case NEWS -> new Reply(news(c), c.newsToday() ? 0 : SeaBonds.NEWS, Effect.NONE);
            case BACK -> new Reply(pick(BACK_TO, c.seed() + c.regard()), 0, Effect.BACK);
            case KIND_WORD -> kindWord(c);
            case INVITE -> invite(c);
            case FOLLOW -> c.family().partner() ? new Reply(pick(PARTNER_FOLLOWS, c.seed() + c.regard()), 0, Effect.FOLLOW) : c.ally() ? new Reply(follow(c), 0, Effect.FOLLOW) : new Reply("Follow you where?", 0, Effect.NONE);
            case STAY -> c.family().partner() ? new Reply(pick(PARTNER_STAYS, c.seed() + c.regard()), 0, Effect.STAY) : c.ally() ? new Reply(stay(c), 0, Effect.STAY) : new Reply("I stand where I please.", 0, Effect.NONE);
            case PART -> c.ally() ? new Reply(part(c), 0, Effect.PART) : new Reply("We were never together.", 0, Effect.NONE);
            case INSULT -> insult(c);
            case MORE -> new Reply(pick(SOCIAL_OPENED, c.seed() + c.regard()), 0, Effect.SOCIAL);
            case TALK, ASK_1, ASK_2, ASK_3, ASK_4, ASK_5, ASK_6, ANSWER_1, ANSWER_2, ANSWER_3, ANSWER_4, ANSWER_5, ANSWER_6 -> new Reply(pick(TALK_OPENED, c.seed()
                + c.regard()), 0, Effect.TALK);
            case BRAG, JOKE, ADVICE, RUMOURS, COMPLIMENT, DRINK -> social(c, choice);
            case LEAVE -> new Reply("", 0, Effect.CLOSE);
            case SHIPYARD -> c.trade() == Trade.SHIPWRIGHT ? new Reply(pick(SHIPYARD_OPENED, c.seed() + c.regard()), 0, Effect.SHIPYARD)
                : new Reply("I'm no shipwright.", 0, Effect.NONE);
            case GALLEY -> c.trade() == Trade.COOK ? new Reply(pick(GALLEY_OPENED, c.seed() + c.regard()), 0, Effect.GALLEY)
                : new Reply("I'm no cook. Ask at the kitchen.", 0, Effect.NONE);
            case DEED -> c.trade() == Trade.MAYOR ? new Reply(pick(DEED_SHOWN, c.seed() + c.regard()), 0, Effect.DEED)
                : new Reply("That's the mayor's business.", 0, Effect.NONE);
            case TRADE -> trades(c.trade()) ? new Reply(pick(c.trade() == Trade.NOBLE ? NOBLE_OPENED : c.trade() == Trade.DEALER ? DEALER_OPENED
                : c.trade() == Trade.TRAVELER ? TRAVELER_OPENED : c.trade() == Trade.JEWELER ? JEWELER_OPENED : MARKET_OPENED, c.seed() + c.regard()), 0,
                Effect.MARKET) : new Reply("I've nothing to trade.", 0, Effect.NONE);
            // 5.4.9: a robbery is the server's (server/RobberyServer: the world decides what comes of it); never answered here
            case ROB -> new Reply("", 0, Effect.CLOSE);
            default -> new Reply("", 0, Effect.CLOSE);
        };
    }

    // ---------------------------------------------------------------- its voice

    static String greeting(Context c) {
        if (c.speaker() == Speaker.CHILD) {
            return childGreeting(c);
        }
        SeaBonds.Band band = SeaBonds.band(c.regard());
        int seed = c.seed();
        String loved = loved(c);
        if (loved != null) {
            return loved;
        }
        // 4.2.7: a pirate before an Admiral: terror, whatever it thought of them
        if (c.terrified()) {
            String begs = said(c, "greet", seed + c.regard());
            if (begs != null) {
                return begs;
            }
        }
        if (c.ally()) {
            return switch (c.speaker()) {
                case PIRATE -> pick(new String[] {"Captain! Where are we headed?", "Still with you. Point me at something worth plundering.",
                    "Say the word and we raise the anchor."}, seed + c.regard());
                case MARINE -> pick(new String[] {"Standing by for orders.", "Still at your side. Where do we patrol next?",
                    "Ready when you are."}, seed + c.regard());
                default -> "Still here.";
            };
        }
        // cold: only once it has soured on them (a pirate starts a little under nothing with townsfolk: still a stranger's greeting)
        if (band == SeaBonds.Band.COLD && c.regard() <= SeaBonds.SOURED) {
            return switch (c.speaker()) {
                case PIRATE -> c.temper() == Temper.CUNNING ? "You again. I haven't forgotten what you said." : "Oi. Make it quick.";
                case MARINE -> c.temper() == Temper.STERN ? "State your business. I have a patrol to run." : "...What is it now?";
                default -> c.temper() == Temper.TIMID ? "Oh. It's you. What do you want?" : "Hmph. You again.";
            };
        }
        if (band == SeaBonds.Band.FRIEND) {
            return switch (c.speaker()) {
                case PIRATE -> pick(new String[] {"Ha! There's my favourite scoundrel! Pull up a barrel!",
                    "If I ever get a ship of my own, you're the first I'd want aboard.", "Good to see you still breathing, friend."}, seed);
                case MARINE -> pick(new String[] {"Good to see you. The whole unit talks about you, you know.",
                    "If the whole Navy had your spine, the seas would be quiet.", "At ease. You're among friends here."}, seed);
                default -> pick(new String[] {"Oh, it's you! Come here, I saved you something.", "My favourite traveller! The town feels safer with you around.",
                    "Back again? I was just thinking about you."}, seed);
            };
        }
        // 4.2.7: who they are, as it sees them: a stranger always, a friendly one every other time
        if (band != SeaBonds.Band.FRIEND && (band != SeaBonds.Band.FRIENDLY || Math.floorMod(seed + c.regard(), 2) == 0)) {
            String known = said(c, "greet", seed * 31 + c.regard());
            if (known != null) {
                return known;
            }
        }
        if (band == SeaBonds.Band.FRIENDLY) {
            return switch (c.speaker()) {
                case PIRATE -> pick(new String[] {"Ahoy again! Brought any rum?", "You're alright, for a land-walker.", "Back for more stories, eh?"}, seed);
                case MARINE -> pick(new String[] {"Good day to you. Everything quiet on your side?", "Ah, you. Glad you're on our side of the line.",
                    "Hope your patrol's been kinder than mine."}, seed);
                default -> pick(new String[] {"Hello again! Lovely weather for sailing.", "Oh, hello! You look well.",
                    "Good to see a friendly face."}, seed);
            };
        }
        // strangers: the flag they sail under first
        return switch (c.speaker()) {
            case PIRATE -> pirateHello(c);
            case MARINE -> marineHello(c);
            default -> civilianHello(c);
        };
    }

    static String pirateHello(Context c) {
        if (c.player() != Faction.PIRATE) {
            return "You don't fly any flag I know. Keep your hands where I can see them.";
        }
        return switch (c.temper()) {
            case ROWDY -> pick(new String[] {"HAH! Another free soul! Drink with me, the night's young!",
                "Ahoy! You've got the look of someone who's robbed a Marine or two. I like you already."}, c.seed());
            case CUNNING -> pick(new String[] {"A fellow pirate. Good. Maybe you're useful. Maybe you're competition.",
                "Hm. You smell like gold. Or trouble. With us it's usually both."}, c.seed());
            default -> pick(new String[] {"Ahoy, mate. Any friend of the sea is a friend of mine.",
                "One of us. Welcome. Nobody touches a pirate while I'm standing."}, c.seed());
        };
    }

    static String marineHello(Context c) {
        if (c.player() != Faction.MARINE) {
            return "Civilian. Keep clear of the patrol route and you'll have no trouble from us.";
        }
        String rank = switch (c.rank()) {
            case 2 -> "Captain";
            case 1 -> "Lieutenant";
            default -> "Private";
        };
        return switch (c.temper()) {
            case STERN -> pick(new String[] {rank + " on patrol. Justice doesn't rest, and neither do I. Report.",
                "A fellow Marine. Good. Pirates have been sighted nearby. Stay sharp."}, c.seed());
            case EASY -> pick(new String[] {"Oh, hey. Another one in the white coat. Quiet day, thankfully.",
                "Yo. If anyone asks, I was patrolling very hard just now."}, c.seed());
            default -> pick(new String[] {"Salute! " + rank + ", reporting. How can I help?",
                "A comrade! The sea is wide, but the Marines stand together."}, c.seed());
        };
    }

    static String civilianHello(Context c) {
        if (c.player() == Faction.PIRATE) {
            return switch (c.temper()) {
                case TIMID -> "P-please, we don't have much! Just... don't burn anything.";
                case GRUFF -> "A pirate. Wonderful. Touch my things and you'll see what a fishing hook does to an eye.";
                case SHREWD -> "A pirate! Well... gold is gold, whoever's pocket it comes from. What are you buying?";
                case CHATTY -> "Ooh, a real pirate! Is it true you lot bury your treasure? Where's yours?";
                default -> "You're a pirate, aren't you? ...You don't look cruel. What can I do for you?";
            };
        }
        if (c.player() == Faction.MARINE) {
            return switch (c.temper()) {
                case TIMID -> "Oh! A Marine. Thank goodness. Is everything alright?";
                case GRUFF -> "Marines. You lot came through last month and took half the harvest in 'taxes'. What now?";
                case SHREWD -> "A Marine! Splendid. Safe roads are good for business. What can I do for the Navy?";
                case CHATTY -> "A Marine! Did you catch any pirates today? Was there a sword fight?";
                default -> "Welcome, officer. It's always a relief to see the white coats around here.";
            };
        }
        return pick(new String[] {"Oh, hello there. Not from around here, are you?", "Welcome, traveller. What brings you to our shore?"}, c.seed());
    }

    /** 4.2.7: its name and who it is, then what it makes of who the player is. */
    static String whoKnown(Context c) {
        if (c.family().partner()) {
            return pick(PARTNER_WHO, c.seed() * 7 + c.regard()).replace("{name}", c.given());
        }
        String them = said(c, "who", c.seed() * 7 + c.regard());
        return them == null ? who(c) : who(c) + " " + them;
    }

    /** 4.2.7: what it says as the topics' page opens: by the player's standing, or as before. */
    static String chatOpened(Context c) {
        String standing = c.terrified() || Math.floorMod(c.seed() + c.regard(), 3) != 0 ? said(c, "chat", c.seed() + c.regard()) : null;
        return standing != null ? standing : pick(TOPICS_OPENED, c.seed() + c.regard());
    }

    static String who(Context c) {
        String given = c.given();
        return switch (c.speaker()) {
            case PIRATE -> switch (c.temper()) {
                case ROWDY -> "Name's " + given + "! Loudest voice on the whole crew, best drinker this side of the Grand Line!";
                case CUNNING -> given + ". I keep the maps, the books and the secrets. Mostly the secrets.";
                default -> given + ". I've sailed with this crew since I could hold a cutlass. They're the only family I've got.";
            };
            case MARINE -> switch (c.temper()) {
                case STERN -> given + ". " + title(c) + ". I enlisted the day pirates burned my village. I have not taken a day off since.";
                case EASY -> given + ". " + title(c) + ", technically. The paperwork says I'm very dedicated.";
                default -> given + ", " + title(c) + ". Sworn to protect the people of the sea, whatever it costs.";
            };
            default -> {
                if (c.trade() == Trade.TRAVELER) {
                    yield switch (c.temper()) {
                        case TIMID -> "I'm " + given + ". I only pass through. P-please don't rob me.";
                        case GRUFF -> given + ". I sell things. Then I leave.";
                        case CHATTY -> "I'm " + given + "! Traveling merchant! I've slept on forty islands and been overcharged on every one!";
                        case SHREWD -> given + ". Traveling merchant. What costs a fortune in town costs a little less out here.";
                        default -> "I'm " + given + ", a traveling merchant. The next village is always just over the hill.";
                    };
                }
                if (c.trade() == Trade.DEALER) {
                    yield switch (c.temper()) {
                        case TIMID -> "I'm " + given + ". I deal in Devil Fruits. N-not so loud, please.";
                        case GRUFF -> given + ". Devil Fruits. I buy them. All of them.";
                        case CHATTY -> "I'm " + given + ", the Devil Fruit Dealer! I've held forty of them and never once licked one!";
                        case SHREWD -> given + ". If it has swirls on it, I know what it is worth to the last Hex.";
                        default -> "I'm " + given + ", the Devil Fruit Dealer. Whatever the sea washes up, I pay for.";
                    };
                }
                if (c.trade() == Trade.JEWELER) {
                    yield switch (c.temper()) {
                        case TIMID -> "I'm " + given + ", the jeweler. P-please don't touch the glass.";
                        case GRUFF -> given + ". Jeweler. Gold, stones, pearls. Show me or move along.";
                        case CHATTY -> "I'm " + given + ", the jeweler! I can tell you which wreck a ruby came from just by looking at it. Try me!";
                        case SHREWD -> given + ", jeweler. I pay better than any merchant on this island, and they know it.";
                        default -> "I'm " + given + ", the town's jeweler. Whatever glitters, I'd love to see it.";
                    };
                }
                boolean plain = c.trade() == null || c.trade() == Trade.TOWNSFOLK;
                String trade = plain ? "I live here" : "I'm the " + c.trade().title.toLowerCase(java.util.Locale.ROOT) + " around here";
                yield switch (c.temper()) {
                    case TIMID -> "I'm " + given + ". " + trade + ". N-nobody important.";
                    case GRUFF -> given + ". " + trade + ". That's all you need to know.";
                    case CHATTY -> "I'm " + given + "! " + trade + ", have been for years, and before that my mother, and before her...";
                    case SHREWD -> given + ". " + trade + (plain ? ", and there is little here I don't hear about."
                        : ", and the best prices on this island, if anyone asks.");
                    default -> "I'm " + given + ". " + trade + ". It's a quiet life, but it's a good one.";
                };
            }
        };
    }

    /** What each speaker will talk about (the topics' page). */
    static String[] topicLabels(Speaker speaker) {
        return switch (speaker) {
            case PIRATE -> new String[] {"What's your crew like?", "Ever seen a Devil Fruit?", "Know where any treasure is?",
                "What do you think of the Marines?", "What's your dream?", "Got a bounty on your head?"};
            case MARINE -> new String[] {"How's the patrol?", "Why did you join the Marines?", "Any pirates around here?",
                "What does justice mean to you?", "Ever fought a Devil Fruit user?", "What do you do when you're off duty?"};
            case CHILD -> new String[] {"What do you want to be when you grow up?", "What's your favourite food?", "Are you scared of anything?",
                "Do you like the sea?", "Who's your best friend?", "Want to hear a story?"};
            default -> new String[] {"What do you do here?", "What do you think of pirates?", "And the Marines?", "Seen anything strange?",
                "What do you dream of?", "Heard any gossip?"};
        };
    }

    static String topic(Context c, int topic) {
        int roll = c.seed() * 7 + topic * 13 + c.regard();
        String told = switch (c.speaker()) {
            case PIRATE -> pirateTopic(c, topic, roll);
            case MARINE -> marineTopic(c, topic, roll);
            case CHILD -> childTopic(c, topic, roll);
            default -> civilianTopic(c, topic, roll);
        };
        // 4.8.0: the answers kept in standing.txt ("lore" + its index) join its own: n of n + 2 times one of them
        String speaker = switch (c.speaker()) {
            case PIRATE -> "pirate";
            case MARINE -> "marine";
            case CHILD -> "child";
            default -> "civilian";
        };
        List<String> lore = SeaLines.get().find(speaker, SeaLines.LORE[Math.max(0, Math.min(5, topic))], c.standing().band(),
            c.temper().name());
        if (!lore.isEmpty() && Math.floorMod(roll * 31 + 7, lore.size() + 2) < lore.size()) {
            told = SeaLines.fill(lore.get(Math.floorMod(roll * 31 + 7, lore.size() + 2)), c.standing(), c.given());
        }
        // 4.2.7: and what it makes of the player on that (every other time; a terrified pirate every time)
        String them = c.terrified() || Math.floorMod(roll, 2) == 0 ? said(c, "topic" + topic, roll * 3 + 1) : null;
        return them == null ? told : told + " " + them;
    }

    static String pirateTopic(Context c, int topic, int roll) {
        Temper t = c.temper();
        return switch (topic) {
            case 0 -> t == Temper.LOYAL ? "Best crew on the sea. We fight together, we eat together, and nobody gets left behind. Ever."
                : t == Temper.CUNNING ? "Loud, greedy and loyal to whoever pays. I'd trust them with my life. Not with my purse."
                : pick(new String[] {"We've got a cook who can't cook, a navigator who gets seasick, and a captain who laughs at storms. Perfect.",
                    "Ha! We fight over everything. Food, gold, the last drop of rum. Then we fight for each other."}, roll);
            case 1 -> pick(new String[] {"Once. Swirls all over it, like someone carved the devil into a melon. Tasted like a boot, I heard.",
                "A man on our last crew ate one and never swam again. Sank like an anchor. Worth it, he said.",
                "They say the sea hates whoever eats one. Me, I'd take the curse for the power."}, roll);
            case 2 -> t == Temper.CUNNING ? "If I knew, would I be standing here talking to you? ...Fine. Look where the gulls won't fly."
                : pick(new String[] {"Every island's got a story about buried gold. Most of them are lies. The good ones are worth the digging.",
                    "There's a wreck off the reef to the east. Nobody's gone down for it. Sea Kings, they say."}, roll);
            case 3 -> t == Temper.ROWDY ? "Marines? Ha! Big coats, small hearts. I've outrun three warships and a Vice Admiral's temper!"
                : pick(new String[] {"Some of them believe in what they do. Those are the dangerous ones.",
                    "They call it justice. Funny how justice always sails toward whoever's got a bounty."}, roll);
            case 4 -> t == Temper.LOYAL ? "To see my captain sail into the New World with all of us still standing beside them."
                : t == Temper.CUNNING ? "A ship of my own, a hold full of gold, and nobody telling me what to do. Is that so much to ask?"
                : "Freedom! No walls, no rules, just the horizon and whatever's past it.";
            default -> c.rank() >= 2 ? "Enough that the Marines put my face on every wall from here to the Red Line. I'm rather proud of the drawing."
                : c.rank() == 1 ? "A modest one. Growing, though. Give it a few more raids."
                : "Not yet. One day they'll print my face on a poster, and my mother will finally be proud.";
        };
    }

    static String marineTopic(Context c, int topic, int roll) {
        Temper t = c.temper();
        return switch (topic) {
            case 0 -> t == Temper.EASY ? "Long. Boring. My feet hurt. So, the usual." : pick(new String[] {
                "Quiet, for now. The quiet days are the ones that worry me.", "Two pirate crews sighted this week. We're stretched thin."}, roll);
            case 1 -> t == Temper.STERN ? "Because someone has to stand between the people and the monsters who sail under black flags."
                : t == Temper.EASY ? "Steady pay, free meals, and a nice coat. The fighting part they mentioned later."
                : "My father was a Marine. He used to say a sailor who keeps the sea safe is worth ten who just sail it.";
            case 2 -> pick(new String[] {"A crew was seen near the cliffs at dawn. If you sail that way, keep your blade close.",
                "Not today. But they always come back. Like the tide.", "There's a bounty posted at the base. If you catch them, the reward is yours."},
                roll);
            case 3 -> t == Temper.STERN ? "Absolute. A crime unpunished is an invitation to the next one."
                : t == Temper.EASY ? "Honestly? Getting everyone home in one piece. Mine included."
                : "Protecting the ones who can't protect themselves. Everything else is paperwork.";
            case 4 -> pick(new String[] {"Once. Fire came off his fists like a forge. I still can't look at a bonfire the same.",
                "Don't let them touch the sea. That's the one rule. Push them in and the fight's yours.",
                "No. And between us, I'm in no hurry to."}, roll);
            default -> t == Temper.EASY ? "Sleep. Then sleep a bit more. Then I eat." : pick(new String[] {"Train. The sea doesn't care if you're tired.",
                "I write home. My little sister thinks I'm an admiral. Don't tell her."}, roll);
        };
    }

    static String civilianTopic(Context c, int topic, int roll) {
        Temper t = c.temper();
        Trade trade = c.trade() == null ? Trade.TOWNSFOLK : c.trade();
        return switch (topic) {
            case 0 -> work(trade, t, roll);
            case 1 -> t == Temper.GRUFF ? "Thieves with flags. Though the honest ones pay better than the tax collectors."
                : t == Temper.TIMID ? "They scare me. Last time they came, we hid in the cellar for two days."
                : t == Temper.CHATTY ? "Some are monsters, sure. But I met one who fixed our roof for a bowl of soup! Strange folk."
                : "Most just want to be free, I think. It's the cruel ones that ruin it for the rest.";
            case 2 -> t == Temper.GRUFF ? "They protect whoever pays the World Government. We're not always on that list."
                : t == Temper.SHREWD ? "Good for business. Pirates don't rob a port with a Marine base."
                : "They keep the worst away. I sleep better when their ship's in the harbour.";
            case 3 -> pick(new String[] {"Something huge swam under the boats last night. The whole harbour went quiet.",
                "Lights on the water past the reef. No ship out there that I know of.",
                "A man came through selling a strange fruit with swirls on it. Wanted a fortune for it!",
                "The gulls have been flying inland for days. Storm coming, or worse."}, roll);
            case 4 -> t == Temper.TIMID ? "A quiet life. Nobody shouting, nobody burning anything. That's all."
                : t == Temper.SHREWD ? "A shop in a big city. Glass windows, a sign with my name, and customers who pay on time."
                : t == Temper.CHATTY ? "To sail all the way across the Grand Line and write a book about it! I've already got the title."
                : "To see what's past the horizon, just once, before I'm old.";
            default -> pick(new String[] {"They say the baker's boy wants to run off and join a pirate crew. His mother's furious.",
                "A Marine and the innkeeper's daughter have been taking walks at sunset. Everyone knows.",
                "The old lighthouse keeper swears he saw a man walking on the water.",
                "Someone's been leaving fish on the doorsteps every morning. Nobody knows who."}, roll);
        };
    }

    static String work(Trade trade, Temper t, int roll) {
        return switch (trade) {
            case FISHER -> t == Temper.GRUFF ? "Fish. Every day. The sea gives, the sea takes, I sell what's left."
                : "I fish the shallows. Some days the nets come up full, some days the Sea Kings eat better than I do.";
            case MERCHANT -> "I buy from the ships, sell to the town. Rice, cloth, rope, rumours. Rumours sell best.";
            case SAILOR -> "I crew whatever ship will have me. Merchants, ferries... I don't ask what's in the hold.";
            case SHIPWRIGHT -> "I build ships. Hulls, masts, figureheads. A good ship is the only thing between you and the deep.";
            case INNKEEPER -> "I run the inn by the docks. Pirates, Marines, merchants, all drink at the same tables. Mostly peacefully.";
            case FARMER -> "Oranges, mostly. Salt air makes them sweeter, my grandmother used to say.";
            case DOCKHAND -> "Loading and unloading. My back's been broken twice and I still carry more than anyone.";
            case COOK -> t == Temper.GRUFF ? "I cook what the boats bring in. Fry it, grill it, roll it in rice. Nobody leaves my kitchen hungry."
                : "I cook! Whatever the fishers haul in, I make it sing. Sushi, chowder, fish and chips... ask me what's on today.";
            case NOBLE -> t == Temper.GRUFF ? "Work? My grandfather worked. I collect."
                : pick(new String[] {"I own a little of everything on this island, and I spend it on what is not on this island.",
                    "I buy Devil Fruits. Not to eat, heavens. To say that I have held one."}, roll);
            case MAYOR -> t == Temper.GRUFF ? "Roofs, wells, quarrels over fences. That's a mayor's day. Every day."
                : pick(new String[] {"I run the town. The deeds, the docks, the taxes, and whoever let the goats out again.",
                    "Every stone here has a paper, and every paper is in my desk. Someone has to keep an island in order."}, roll);
            case TRAVELER -> t == Temper.GRUFF ? "Walk, sell, walk on. The pack gets lighter, the purse gets heavier. That's the job."
                : pick(new String[] {"I buy on one island and sell on the next. My shop is whatever I can carry.",
                    "No stall, no roof, no rent. I go where the roads go and sell what the last town had too much of."}, roll);
            case DEALER -> t == Temper.GRUFF ? "Fruit comes in, Hexes go out, fruit goes back to the sea. Don't ask why."
                : pick(new String[] {"I buy Devil Fruits, any of them. The rarer the fruit, the fatter the purse you leave with.",
                    "Every fruit I buy goes back to the sea. Someone will find it again, and with luck they'll sell it to me again."}, roll);
            case JEWELER -> t == Temper.GRUFF ? "I weigh it, I look at it, I pay for it. The rest is polish."
                : pick(new String[] {"I buy what the sea and the chests give up. Rings, chains, crowns. Every one of them was somebody's best day.",
                    "I clean them, I mend them, and I wear the ones I can't bear to sell."}, roll);
            case TOWNSFOLK -> t == Temper.GRUFF ? "Nothing with a sign over the door. I fix my roof and mind my own."
                : pick(new String[] {"A bit of this, a bit of that. Not everyone needs an apron to be useful.",
                    "I keep a house, I keep a garden, and I keep out of pirates' business."}, roll);
            default -> pick(new String[] {"I patch up whoever comes through the door. Pirate or Marine, blood's the same colour.",
                "I'm the only doctor for three islands. Try not to need me."}, roll);
        };
    }

    static String news(Context c) {
        int roll = c.seed() + c.regard() * 3;
        if (c.family().partner() && Math.floorMod(roll, 3) != 0) {
            return pick(PARTNER_NEWS, roll);
        }
        // 4.2.7: news of the player themselves (two times in five; a terrified pirate spills its crew's secrets every time)
        if (c.terrified() || Math.floorMod(roll, 5) < 2) {
            String standing = said(c, "news", roll);
            if (standing != null) {
                return standing;
            }
        }
        return switch (c.speaker()) {
            case PIRATE -> pick(new String[] {"Word is a Marine warship's sailing this way. Time to drink faster!",
                "A crew from the New World sank three warships in one night. Three!", "They raised the bounties again. Prices of fame, eh?",
                "Someone found a Devil Fruit in a barrel of apples. Sold it before anyone could stop them."}, roll);
            case MARINE -> pick(new String[] {"Headquarters is sending reinforcements to the outer islands.",
                "A notorious crew was spotted two islands over. All units on alert.", "The bounty board's been updated. Some big names on it.",
                "A Marine ship was found adrift. No crew aboard. We're still looking into it."}, roll);
            default -> pick(new String[] {"Ships have been leaving early. People are nervous about something.",
                "The price of fish doubled after the storm.", "They say pirates and Marines clashed near the cape. The sea was red with fire.",
                "A merchant ship came in today with a hold full of exotic spices!"}, roll);
        };
    }

    /** A partner asked who they are, what is new, and told something kind. */
    static final String[] PARTNER_FOLLOWS = {"Lead the way, love. I'm right beside you.", "With you? Anywhere.", "Finally. I was getting tired of missing you.",
        "Hold my hand and I'll follow you off the edge of the map."};
    static final String[] PARTNER_STAYS = {"Alright. I'll be right here. Don't take too long.", "Fine, but you owe me a kiss when you're back.",
        "I'll keep the place warm for you.", "Okay. Be careful out there, love."};
    static final String[] PARTNER_WHO = {"Who am I? I'm {name}. The one who gets to keep you.", "Very funny. {name}. Yours. Remember now?",
        "Did you hit your head? It's me, silly. Come here, let me look at you.", "{name}. Best thing that ever happened to you. You said so yourself.",
        "You know every freckle I have and you're asking my name?", "I'm {name}, and I'm in love with an idiot. It's you. You're the idiot."};
    static final String[] PARTNER_NEWS = {"News? You're back. That's all the news I wanted.", "I missed you. That's not new, but it's true.",
        "Nothing happened all day, and then you walked in.", "I had a dream about you. No, I'm not telling you which kind.",
        "I heard a song today and thought of you, so now it's ours. That's the news.", "I tried to cook. We don't talk about it. Kiss me instead.",
        "Everyone asked where you were. I said \"on the way back to me\". I was right."};
    static final String[] PARTNER_KIND = {"Say that again. Slower.", "You always know what to say. It's very unfair.", "Come here. No, closer. That's better.",
        "Stop it. ...Don't stop it.", "One day I'll get used to that. Not today.", "Careful. Keep talking like that and I'm never letting you leave."};

    static Reply kindWord(Context c) {
        if (c.family().partner()) {
            return new Reply(pick(PARTNER_KIND, c.seed() + c.regard()), c.kindToday() ? 0 : SeaBonds.KIND, Effect.NONE);
        }
        if (c.kindToday()) {
            return new Reply("You've already been so kind today.", 0, Effect.NONE);
        }
        String standing = Math.floorMod(c.seed() + c.regard(), 2) == 0 ? said(c, "kind", c.seed() + c.regard()) : null;
        if (standing != null) {
            return new Reply(standing, SeaBonds.KIND, Effect.NONE);
        }
        String line = switch (c.temper()) {
            case TIMID -> "Th-thank you. You too. Be careful out there.";
            case GRUFF -> "...Hmph. You too, I suppose.";
            case CHATTY -> "Aww! You too! Come back and tell me everything you see!";
            case SHREWD -> "Kind words are free. I like free. Take care.";
            default -> "That's sweet of you. May the sea be gentle with you.";
        };
        return new Reply(line, SeaBonds.KIND, Effect.NONE);
    }

    static Reply invite(Context c) {
        if (c.ally()) {
            return new Reply("I'm already with you.", 0, Effect.NONE);
        }
        if (c.speaker() == Speaker.CIVILIAN || !c.sameSide()) {
            return new Reply("That life isn't for me.", 0, Effect.NONE);
        }
        if (c.family().taken()) {
            return new Reply(pick(SAILS_TAKEN, c.seed() + c.regard()), 0, Effect.NONE); // 7.1.8: another player's: their place is with them
        }
        if (c.regard() < inviteAt(c)) {
            return new Reply(c.speaker() == Speaker.PIRATE ? "Sail with you? We've barely shared a drink. Earn it first."
                : "I appreciate the offer, but I don't know you well enough yet.", 0, Effect.NONE);
        }
        if (!c.allyRoom()) {
            return new Reply(c.speaker() == Speaker.PIRATE ? "Your ship's crowded enough already, Captain." : "You've got enough men under you already.", 0,
                Effect.NONE);
        }
        String standing = said(c, "invite", c.seed() + c.regard());
        if (standing != null) {
            return new Reply(standing, 0, Effect.ALLY);
        }
        return new Reply(switch (c.temper()) {
            case ROWDY -> "HA! Finally! Let's go make some noise!";
            case CUNNING -> "Alright. I'll follow you. For a share, of course.";
            case LOYAL -> "I'd follow you to the bottom of the sea. Lead on, Captain.";
            case STERN -> "Understood. I'll guard your back. Don't make me regret it.";
            case EASY -> "Sure, why not. Walking with you beats standing here.";
            default -> "Reporting for duty. Lead the way.";
        }, 0, Effect.ALLY);
    }

    static String follow(Context c) {
        return c.speaker() == Speaker.PIRATE ? pick(new String[] {"Right behind you, Captain!", "Aye aye!"}, c.seed())
            : pick(new String[] {"Understood. Following.", "On your six."}, c.seed());
    }

    static String stay(Context c) {
        return c.speaker() == Speaker.PIRATE ? "I'll guard the spot. Don't forget me here." : "Holding position.";
    }

    static String part(Context c) {
        return c.speaker() == Speaker.PIRATE ? "...Fair winds, then. You know where to find me." : "Understood. It was an honour.";
    }

    static Reply insult(Context c) {
        // 4.2.7: told off by someone far above it, it goes (a terrified pirate runs; townsfolk before the great run or give way); a
        // small name gets what it always got, every other time in words for who they are
        Reply standing = insultByStanding(c);
        if (standing != null) {
            return standing;
        }
        Reply before = insultAsBefore(c);
        String line = Math.floorMod(c.seed() + c.regard(), 2) == 0 ? said(c, "insult", c.seed() + c.regard()) : null;
        return line == null ? before : new Reply(line, before.regard(), before.effect());
    }

    static Reply insultAsBefore(Context c) {
        int after = SeaBonds.clamp(c.regard() + SeaBonds.INSULT);
        if (c.speaker() == Speaker.CIVILIAN) {
            return switch (c.temper()) {
                case TIMID -> new Reply("I'm going! I'm going!", SeaBonds.INSULT, Effect.FLEE);
                case GRUFF -> new Reply("Big words. Get out of my sight before I lose my temper.", SeaBonds.INSULT, Effect.CLOSE);
                case SHREWD -> new Reply("Rude. And bad for business. Good day.", SeaBonds.INSULT, Effect.CLOSE);
                case CHATTY -> new Reply("Well! I never! Wait until everyone hears about this!", SeaBonds.INSULT, Effect.CLOSE);
                default -> new Reply("...Alright. I hope your day gets better.", SeaBonds.INSULT, Effect.CLOSE);
            };
        }
        if (c.speaker() == Speaker.PIRATE) {
            return switch (c.temper()) {
                case ROWDY -> new Reply("Say that again. I DARE you.", SeaBonds.INSULT, Effect.ANGER);
                case CUNNING -> new Reply("Careful. I remember faces. And I collect debts.", SeaBonds.INSULT, Effect.CLOSE);
                default -> after <= SeaBonds.ENEMY ? new Reply("That's it. Draw your weapon.", SeaBonds.INSULT, Effect.ANGER)
                    : new Reply("Fine. Don't come crying to me when the Marines find you.", SeaBonds.INSULT, Effect.CLOSE);
            };
        }
        return switch (c.temper()) {
            case STERN -> new Reply("Insubordination. You'll answer for that.", SeaBonds.INSULT, after <= SeaBonds.ENEMY ? Effect.ANGER : Effect.CLOSE);
            case EASY -> new Reply("Wow. Okay. I'm telling the Commodore.", SeaBonds.INSULT, Effect.CLOSE);
            default -> new Reply("That's unbecoming of a Marine. Dismissed.", SeaBonds.INSULT, Effect.CLOSE);
        };
    }

    /** 4.2.7: the answer to "Get out of my sight." from someone far above it (null: as before). */
    static Reply insultByStanding(Context c) {
        String line = said(c, "insult", c.seed() + c.regard());
        if (line == null) {
            return null;
        }
        int level = c.standing().level();
        if (c.terrified()) {
            return new Reply(line, SeaBonds.INSULT, Effect.FLEE);
        }
        return switch (c.speaker()) {
            case PIRATE -> level >= 2 && c.player() == Faction.PIRATE ? new Reply(line, SeaBonds.INSULT, Effect.CLOSE) : null;
            case MARINE -> level >= 1 && c.player() == Faction.MARINE ? new Reply(line, SeaBonds.INSULT, Effect.CLOSE) : null;
            default -> {
                if (!c.player().choice() || level < 2) {
                    yield null;
                }
                boolean runs = level >= 4 && c.player() == Faction.PIRATE || c.temper() == Temper.TIMID || c.temper() == Temper.KIND;
                yield new Reply(line, SeaBonds.INSULT, runs ? Effect.FLEE : Effect.CLOSE);
            }
        };
    }

    /** So many answers fit a page: one for each number key. */
    public static final int MOST = 10;

    /**
     * The romance page, HexGhoul's: "I love you.", a kiss, a hug, talking about the two of them; the ring and the family as on the first
     * page; back.
     */
    public static Page romance(Context c) {
        List<Choice> choices = new ArrayList<>(List.of(Choice.ROMANCE));
        Family f = c.family();
        if (f.married()) {
            choices.add(choices.indexOf(Choice.DATE), Choice.BED);
        }
        if (f.stage() == 1) {
            choices.add(Choice.PROPOSE);
        }
        choices.add(Choice.BACK);
        if (choices.size() < MOST) {
            choices.add(Choice.LEAVE); // (where there is no room for it, back leads there)
        }
        return new Page(pick(ROMANCE_OPENED, c.seed() + c.regard()), choices, labels(c, choices));
    }

    /** Which kiss: every one of npc/Kiss, and back to the romance page. */
    public static Page kisses(Context c) {
        List<Choice> choices = new ArrayList<>(List.of(Choice.KISSES));
        choices.add(Choice.HUG);
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        return new Page(SeaRomance.which(c.temper(), c.seed() + c.regard()), choices, labels(c, choices));
    }

    /** 4.7.3: talking about the two of them (HexGhoul's partner's topics), and back to the romance page. */
    public static Page aboutUs(Context c) {
        List<Choice> choices = new ArrayList<>(List.of(Choice.ABOUT_US));
        choices.add(Choice.US_LIKES);
        choices.add(Choice.US_QUIZ);
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        return new Page(pick(US_OPENED, c.seed() + c.regard()), choices, labels(c, choices));
    }

    /** What a partner says when the player wants to talk heart to heart ({@code life}: about the life they lead). */
    public static String heart(Context c, boolean life) {
        return pick(life ? LIFE_OPENED : HEART_OPENED, c.seed() * 31 + c.regard() * 7 + c.learned());
    }

    /** What can follow a conversation: another, what else there is to talk about, a kiss, a hug; one not yet together asked to be. */
    public static Page told(Context c) {
        List<Choice> choices = new ArrayList<>(List.of(Choice.HEART_NEXT));
        if (c.family().partner()) {
            choices.add(Choice.HEART);
            choices.add(Choice.KISS);
            choices.add(Choice.HUG);
        } else if (choices(c).contains(Choice.COURT)) {
            choices.add(Choice.COURT);
        }
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        List<String> labels = labels(c, choices);
        labels.set(0, c.family().partner() ? "" : "Stay a little longer.");
        if (c.family().partner()) {
            labels.set(1, "Change the subject.");
            labels.set(4, "I like talking with you.");
        }
        return new Page("", choices, labels);
    }

    static final String[] HEART_OPENED = {"Just talk? The two of us? I'd love that.", "Sit with me. What shall we talk about?", "Mm. I was hoping you'd ask.",
        "I've been saving things up to tell you.", "You want to talk? With words? Come here, quick, before you change your mind.",
        "Always. What's on your mind?", "I've got all the time in the world for you.", "Yes. Closer. There. Now, go on."};
    static final String[] LIFE_OPENED = {"What a life it is. Where do we start?", "Ask me anything. I was there for most of it.",
        "We've come a long way, haven't we?", "I could talk about it all night. You know I could.", "Go on. I'll tell you how I saw it."};

    /** 4.7.3: what it says to HexGhoul's romance (npc/SeaRomance), in its temper's voice. */
    static Reply romance(Context c, Choice choice) {
        Family f = c.family();
        int roll = c.seed() * 31 + c.regard() * 7 + choice.ordinal() * 13 + Math.floorMod(c.learned(), 97);
        boolean can = f.opposite() && (c.speaker() == Speaker.CIVILIAN || c.sameSide()) && !f.taken();
        if (choice == Choice.FLIRT) {
            if (!can || f.playerTaken()) {
                return new Reply(f.taken() ? pick(FLIRT_TAKEN, roll) : SeaRomance.flirt(c.temper(), c.regard(), false, roll), 0, Effect.NONE);
            }
            return new Reply(SeaRomance.flirt(c.temper(), c.regard(), true, roll), FLIRTED, Effect.NONE);
        }
        if (!f.partner()) {
            // two who are not together yet can talk all the same: an answer, and one more (npc/HeartTalk.Topic.NEW)
            boolean talk = can && !f.playerTaken() && (choice.said() >= 0 || choice == Choice.HEART_NEXT);
            return talk ? new Reply("", 0, Effect.HEART) : new Reply(pick(NOT_YET, roll), 0, Effect.NONE);
        }
        return switch (choice) {
            case HEART, HEART_ANY, HEART_FLIRT, HEART_CUTE, HEART_LOVING, HEART_DREAMS, HEART_WORK, HEART_BOUNTY, HEART_TITLES, HEART_PLACES, HEART_VILLAGE,
                HEART_SHIP, HEART_KIDS, HEART_OTHERS, HEART_MORE, SAY_1, SAY_2, SAY_3, HEART_NEXT -> new Reply("", 0, Effect.HEART);
            case SWEET -> new Reply(pick(ROMANCE_OPENED, roll), 0, Effect.ROMANCE);
            case LOVE_YOU -> new Reply(SeaRomance.loved(c.temper(), roll), 0, Effect.ROMANCE);
            case KISS -> new Reply(SeaRomance.which(c.temper(), roll), 0, Effect.KISSES);
            case KISS_LIPS, KISS_CHEEK, KISS_BROW, KISS_HAND, KISS_DIP, KISS_LIFT -> new Reply("", 0, Effect.KISS);
            case HUG -> new Reply("", 0, Effect.HUG);
            case DATE -> new Reply("", 0, Effect.DATE);
            case BED -> f.married() ? new Reply("", 0, Effect.BED) : new Reply(pick(NOT_YET, roll), 0, Effect.NONE);
            case US_LIKES -> new Reply("", 0, Effect.LIKES);
            case US_QUIZ -> new Reply("", 0, Effect.QUIZ);
            case DANCE -> new Reply("", 0, Effect.DANCE);
            case STARS -> new Reply("", 0, Effect.STARS);
            case STARE -> new Reply("", 0, Effect.STARE);
            case CLOSE -> new Reply("", 0, Effect.NEAR);
            case US -> new Reply(pick(US_OPENED, roll), 0, Effect.ABOUT_US);
            default -> new Reply(SeaRomance.about(c.temper(), SeaRomance.Topic.values()[choice.ordinal() - Choice.US_LOVE.ordinal()], roll),
                0, Effect.ABOUT_US);
        };
    }

    /** 4.7.3: trust a flirt that lands brings (once a day: the server keeps it, as a joke's). */
    public static final int FLIRTED = 3;

    static final String[] ROMANCE_OPENED = {"Mm? What is it, love?", "*smiles* Hi, you.", "Come here. What's on your mind?",
        "You've got that look again. What is it?", "I was just thinking about you. Funny, that.", "Yes? I'm all yours.",
        "*leans against you* Talk to me.", "Hey, you. I missed you."};
    static final String[] US_OPENED = {"Us? I like talking about us.", "Ask me anything. I'll be honest.",
        "*takes your hand* Go on, then.", "About us? You've got my whole attention.", "Mm. Sit with me. Ask away."};
    static final String[] NOT_YET = {"We're not there yet. Slow down.", "Easy. Ask me properly first.",
        "That's for someone I'm with. We're not, yet."};
    static final String[] FLIRT_TAKEN = {"I'm spoken for. Flattered, though.", "Careful. Someone's waiting for me at home.",
        "You're sweet. But my heart's already taken."};
    /** 7.1.8: asked by a player who has a partner already; asked to sail with a player who is not its partner. */
    static final String[] HAS_ANOTHER = {"And the one waiting for you at home? No.", "You've got someone already. Be good to them.",
        "I don't share, and I don't steal. Go home."};
    static final String[] SAILS_TAKEN = {"My place is with someone else. But I'll drink to your voyage.",
        "I'm spoken for, and I sail where they sail. Fair winds, friend.", "Someone's waiting for me. Come by and visit us sometime."};

    /**
     * The page of other things to say (bragging, a joke, advice, what people say about the player, a compliment, a drink), and the way
     * back.
     */
    public static Page social(Context c) {
        List<Choice> choices = new ArrayList<>(List.of(Choice.SOCIAL));
        if (c.speaker() == Speaker.CIVILIAN) {
            choices.add(0, Choice.KIND_WORD);
        }
        if (c.family().partner()) {
            choices.add(Choice.NEWS);
        } else if (c.asked()) {
            choices.add(Choice.WHO);
        }
        if (!c.ally() && !c.family().partner() && !c.aboard()) {
            choices.add(Choice.INSULT);
        }
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        return new Page(pick(SOCIAL_OPENED, c.seed() + c.regard()), choices, labels(c, choices));
    }

    /** What it trusts them more for, once a day (the server keeps the day): a joke shared, a compliment, a drink. */
    public static int socialRegard(Choice choice) {
        return switch (choice) {
            case FLIRT -> FLIRTED; // 4.7.3
            case JOKE -> 2;
            case COMPLIMENT -> SeaBonds.KIND;
            case DRINK -> SeaBonds.CHAT;
            default -> 0;
        };
    }

    /**
     * What there is to talk about today: the player's questions to bring up ({@code asks}, server/DialogueServer), small talk (a partner's is
     * heart to heart), what they do and know, and the way back.
     */
    public static Page talk(Context c, List<String> asks) {
        List<Choice> choices = new ArrayList<>();
        for (int i = 0; i < Math.min(Choice.ASKS, asks.size()); i++) {
            choices.add(Choice.values()[Choice.ASK_1.ordinal() + i]);
        }
        if (c.family().partner()) {
            choices.add(Choice.HEART);
        }
        choices.add(Choice.CHAT);
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        List<String> labels = labels(c, choices);
        for (int i = 0; i < asks.size() && i < Choice.ASKS; i++) {
            labels.set(i, asks.get(i));
        }
        labels.set(choices.indexOf(Choice.CHAT), c.speaker() == Speaker.CHILD ? "Tell me everything." : c.family().partner() ? "Tell me about your day."
            : "Tell me about your life here.");
        String[] opened = c.speaker() == Speaker.CHILD ? CHILD_OPENED : c.family().partner() ? HEART_OPENED : TALK_OPENED;
        return new Page(pick(opened, c.seed() * 7 + c.regard()), choices, labels);
    }

    static final String[] CHILD_OPENED = {"Okay! What about?", "Is it a secret? I'm really good at secrets.", "Talk? Can I stand on one leg while we do it?",
        "Yeah? Is it about the goose?"};
    static final String[] TALK_OPENED = {"Talk? Go on, then. I've got a moment.", "What's on your mind?", "I'm listening.", "You look like you've got a question.",
        "Ask away.", "Alright. What do you want to know?"};

    /** 4.3.2: what it says to one of the page's things: by who it is, its temper and where the player stands. */
    static Reply social(Context c, Choice choice) {
        String situation = choice.name().toLowerCase(java.util.Locale.ROOT);
        int roll = c.seed() * 13 + c.regard() * 7 + choice.ordinal();
        String line = said(c, situation, roll);
        if (line == null || Math.floorMod(roll, 4) == 0) {
            String any = saidAnyone(c, situation, roll);
            line = any != null ? any : line;
        }
        if (line == null) {
            line = pick(SOCIAL_SHRUG, roll);
        }
        return new Reply(line, socialRegard(choice), Effect.NONE);
    }

    /** 4.3.2: its lines for {@code situation} to anyone at all (the file's "*" lines), whoever the player is. */
    static String saidAnyone(Context c, String situation, int roll) {
        if (c.speaker() == Speaker.CHILD) {
            return null;
        }
        String speaker = c.speaker() == Speaker.PIRATE ? "pirate" : c.speaker() == Speaker.MARINE ? "marine" : "civilian";
        List<String> found = new ArrayList<>();
        for (SeaLines.Line line : SeaLines.get().lines()) {
            if (line.speaker().equals(speaker) && line.situation().equals(situation) && line.bands().isEmpty()
                && (line.tempers().isEmpty() || line.tempers().contains(c.temper().name().toLowerCase(java.util.Locale.ROOT)))) {
                found.add(line.text());
            }
        }
        return found.isEmpty() ? null : SeaLines.fill(pick(found.toArray(new String[0]), roll), c.standing(), c.given());
    }

    /** 5.1.2: a shipwright opening the counter. */
    static final String[] SHIPYARD_OPENED = {"A ship of your own? Bring me her parts and I'll put her in the water.",
        "Every captain starts somewhere. Keel first, then the hull. Let me show you.",
        "Good timber, iron, a block of gold or two, and the sea is yours. Have a look."};
    /** 5.4.7: a cook opening the day's menu. */
    static final String[] GALLEY_OPENED = {"Hungry? Here's what's cooking today.", "Fresh off the boats this morning. Have a look.",
        "Sit, eat! Or take it with you, I won't tell.", "Today's menu. Everything caught this morning, I promise."};
    /** 4.3.2: what it says as the page of other things opens, and when it has nothing to say to one of them. */
    static final String[] DEED_SHOWN = {"The deed? It hangs behind my desk. Here, have a look.", "Every stone and every tree of it is written down right here.",
        "Sit down. This is the part of the job I like."};
    static final String[] MARKET_OPENED = {"Buying or selling? Either suits me.", "Have a look. Prices are fair, whatever my neighbour says.",
        "What have you brought me? Or what can I send you off with?", "Straight off the cart. See for yourself.",
        "If the next island makes it, I'm paying well for it.", "Coin first, friendship after. I'm joking. Mostly."};
    static final String[] TRAVELER_OPENED = {"Everything I own is on my back. Have a look.", "I'll be over the next hill by nightfall, so let's deal now.",
        "Carried all the way from the last island. Mind the straps.", "Out here I'm the only shop there is. Lucky I'm an honest one."};
    static final String[] NOBLE_OPENED = {"I collect rarities. Ordinary rarities bore me.", "If it has swirls on it, I am listening.",
        "My cellar holds wine older than this town. What it lacks is fruit.", "Show me something I could not simply order."};
    static final String[] DEALER_OPENED = {"Swirls, stems and all. Put it on the table.", "Common or mythical, I take them all. Let's see it.",
        "No questions about where it came from. Only what it is.", "The rarer it is, the longer I count out the Hexes."};
    static final String[] DEALER_BOUGHT = {"A pleasure. The sea will have it back by nightfall.", "Fine specimen. Your Hexes, counted twice.",
        "Sold! And you can still swim. Everybody wins.", "Back to the waves with it. Bring me the next one."};
    static final String[] JEWELER_OPENED = {"Lay it on the velvet. Gently, please.", "Oh, I do hope that is a ruby in your pocket.",
        "Let me get my lens. Now, what have you found?", "Gold, pearls, stones. I pay better than any merchant, ask around."};
    static final String[] FRUIT_BOUGHT = {"Exquisite! And no, I shan't be taking a bite.", "Marvellous. My guests will talk of nothing else.",
        "Worth every Hex. Do not tell my accountant.", "What a colour! It has already lost its shine for me. To the sea with it, then."};
    static final String[] SOCIAL_OPENED = {"Oh? Like what?", "Sure. What's on your mind?", "Go on, then.", "Something else? I'm listening.",
        "Ha. Alright, what is it?"};
    static final String[] SOCIAL_SHRUG = {"Hm. I don't know what to say to that.", "...Sure.", "If you say so."};

    /** What it says as the topics' page opens. */
    static final String[] TOPICS_OPENED = {"Sure. What do you want to know?", "Talk? Alright. Ask away.", "Oh? What about?",
        "I've got time. What's on your mind?", "Go on, then. Ask me anything."};
    static final String[] TALKED_OUT = {"We've talked plenty today, but go on. Ask.", "Again? Alright, alright. What is it?"};
    static final String[] BACK_TO = {"Something else, then?", "What else?", "Anything else on your mind?"};

    // ---------------------------------------------------------------- 4.2.0: romance, a family

    /** The tag under its name: a child following or waiting, a partner, a spouse, one expecting, another player's; "" for anyone else. */
    public static String tag(Context c) {
        if (c.speaker() == Speaker.CHILD) {
            Kid kid = c.family().kid();
            return kid != null && !kid.age().walks() ? "TOO SMALL TO WALK" : c.following() ? "FOLLOWS YOU" : "WAITS HERE";
        }
        Family f = c.family();
        if (f.married()) {
            return f.expecting() >= 0.0 ? "EXPECTING" : c.female() ? "YOUR WIFE" : "YOUR HUSBAND";
        }
        return f.partner() ? "YOUR PARTNER" : f.taken() ? "SPOKEN FOR" : "";
    }

    /** What a partner or a spouse says first (the mother of the two expecting: how far along); null for anyone else. */
    static String loved(Context c) {
        Family f = c.family();
        if (!f.partner()) {
            return null;
        }
        String word = f.married() ? (c.female() ? "my husband" : "my wife") : "love";
        if (f.married() && f.expecting() >= 0.0) {
            boolean sheIs = !f.playerFemale();
            com.hexhaki.piece.family.Pregnancy.Stage stage = com.hexhaki.piece.family.Pregnancy.stage(f.expecting());
            if (sheIs) {
                return switch (stage) {
                    case EARLY -> "I haven't told anyone else yet... but I can already feel it. Our child.";
                    case ALONG -> "It's starting to show! I keep catching myself smiling at nothing.";
                    default -> "I'm so heavy I can barely walk. Any day now. Stay close to me, okay?";
                };
            }
            return switch (stage) {
                case EARLY -> "How are you feeling? Sit, rest. I'll handle everything.";
                case ALONG -> "You look radiant. I can't stop thinking about our little one.";
                default -> "Any day now. I'm right here, whatever you need.";
            };
        }
        if (f.married()) {
            return pick(new String[] {"There you are, " + word + ". I missed you.", "Welcome home. Sit with me a while?",
                "Every time you come back from the sea, I breathe again."}, c.seed() + c.regard());
        }
        return pick(new String[] {"Hey, you. I was hoping you'd come by.", "There you are. I was just thinking about you.",
            "You came back! Good. Stay a while?"}, c.seed() + c.regard());
    }

    /**
     * 7.1.8: why nothing romantic can begin between the two (null: it can): it is another player's partner or spouse, the player has
     * a partner of their own, or it is no match. Asked again as the answer is given, not only as the choice is offered: of two players
     * talking with one person at once, the second to ask is told of the first.
     */
    static Reply closed(Context c) {
        Family f = c.family();
        int roll = c.seed() * 31 + c.regard() * 7;
        if (f.taken()) {
            return new Reply(pick(FLIRT_TAKEN, roll), 0, Effect.NONE);
        }
        if (f.playerTaken()) {
            return new Reply(pick(HAS_ANOTHER, roll), 0, Effect.NONE);
        }
        if (!f.opposite() || c.speaker() != Speaker.CIVILIAN && !c.sameSide()) {
            return new Reply(SeaRomance.flirt(c.temper(), c.regard(), false, roll), 0, Effect.NONE);
        }
        return null;
    }

    static Reply court(Context c) {
        if (c.family().partner()) {
            return new Reply("I'm already yours, silly.", 0, Effect.NONE);
        }
        Reply no = closed(c);
        if (no != null) {
            return no;
        }
        if (c.regard() < SeaBonds.ROMANCE) {
            return new Reply(switch (c.speaker()) {
                case PIRATE -> "Ha! Bold. I like that. But a pirate's heart isn't won that easily. Keep trying.";
                case MARINE -> "I... that's very flattering. But let's get to know each other a little more first.";
                default -> c.temper() == Temper.TIMID ? "O-oh! I... I don't know what to say. Maybe... give me some time?"
                    : "That's sweet. But we've only just started being friends. Ask me again sometime.";
            }, 0, Effect.NONE);
        }
        return new Reply(switch (c.temper()) {
            case ROWDY -> "HA! Yes! I'll fight anyone who says otherwise!";
            case CUNNING -> "Finally. I was wondering how long you'd take to ask.";
            case LOYAL, DUTIFUL -> "Yes. With all my heart.";
            case STERN -> "...Yes. I don't say it lightly. Don't make me regret it.";
            case EASY -> "Heh. Yeah, okay. I'd like that a lot.";
            case TIMID -> "Y-yes! I mean... yes. I'd love that.";
            case GRUFF -> "...Took you long enough. Yes.";
            case CHATTY -> "YES! Oh, wait until I tell everyone! Is that okay? I'm telling everyone.";
            case SHREWD -> "A fine bargain. Yes, I accept.";
            default -> "Yes. I'd like that very much.";
        }, SeaBonds.PARTNERED, Effect.PARTNER);
    }

    static Reply propose(Context c) {
        if (c.family().married()) {
            return new Reply("We're already married, remember?", 0, Effect.NONE);
        }
        Reply no = closed(c);
        if (no != null) {
            return no;
        }
        if (!c.family().partner()) {
            return new Reply(pick(NOT_YET, c.seed()), 0, Effect.NONE);
        }
        if (c.regard() < SeaBonds.MARRY) {
            return new Reply(pick(new String[] {"Marry? I... let's wait a little longer. I want to be sure.",
                "Not yet. Ask me again when we've weathered a few more storms together."}, c.seed()), 0, Effect.NONE);
        }
        return new Reply(c.speaker() == Speaker.PIRATE ? "Yes! Let's marry under the open sky, with the whole crew drunk and singing!"
            : c.speaker() == Speaker.MARINE ? "Yes. I swear it, as I swore to protect the sea. I'll protect you too."
            : pick(new String[] {"Yes! A thousand times yes!", "Yes. I've been waiting for you to ask."}, c.seed()), SeaBonds.MARRIED, Effect.MARRY);
    }

    // ---------------------------------------------------------------- 4.2.0: a child

    /** Whether it is the player's baby or toddler, who has its own few words (family/ChildLines). */
    static boolean small(Context c) {
        return c.speaker() == Speaker.CHILD && c.family().kid() != null && !c.family().kid().age().talks();
    }

    private static String little(Context c, com.hexhaki.piece.family.ChildLines.When when) {
        return com.hexhaki.piece.family.ChildLines.of(c.family().kid().age(), when, c.seed() * 31 + c.regard() * 7 + when.ordinal(), c.family().kid().parentWord());
    }

    static String childGreeting(Context c) {
        if (small(c)) {
            return little(c, com.hexhaki.piece.family.ChildLines.When.GREET);
        }
        Kid kid = c.family().kid();
        String word = kid == null ? "Hi" : kid.parentWord();
        com.hexhaki.piece.family.ChildRules.Age age = kid == null ? com.hexhaki.piece.family.ChildRules.Age.CHILD : kid.age();
        return switch (age) {
            case CHILD -> switch (c.temper()) {
                case SHY -> word + "... can we stay together today?";
                case CHEEKY -> word + "! Bet you can't catch me! ...Okay, okay, what is it?";
                default -> pick(new String[] {word + "! I missed you! Where did you go?", word + "! Can we go to the beach today?"}, c.seed());
            };
            case TEEN -> switch (c.temper()) {
                case SHY -> "Oh, hey " + word + ". You need something?";
                case CHEEKY -> "Ugh, " + word + ", I was busy. ...Fine, what's up?";
                default -> "Hey " + word + "! I've been practising. Want to see?";
            };
            default -> pick(new String[] {word + ". Good to see you. Where are we sailing next?",
                "Hey, " + word + ". I've got your back, always.", word + "! Ready when you are."}, c.seed());
        };
    }

    static String childTopic(Context c, int topic, int roll) {
        Kid kid = c.family().kid();
        boolean fights = kid != null && kid.lessons()[com.hexhaki.piece.family.ChildRules.Lesson.FIGHTING.ordinal()] >= 60;
        String other = kid == null ? "my other parent" : kid.otherParent();
        return switch (topic) {
            case 0 -> fights ? "A fighter like you! I'm gonna be the strongest on the whole sea!"
                : pick(new String[] {"A captain! With a big ship and a flag with a cat on it.", "A doctor, so nobody gets hurt anymore.",
                    "A Marine! Or a pirate. Or both? Can you be both?"}, roll);
            case 1 -> pick(new String[] {"Meat! Big meat on a bone!", "The fish " + other + " makes. Don't tell anyone, but it's the best.",
                "Oranges! Sweet ones."}, roll);
            case 2 -> c.temper() == Temper.CHEEKY ? "Scared? Me? Never! ...Except of thunder. A little." : pick(new String[] {
                "Sea Kings. They're so big!", "When you go away and don't come back for a long time."}, roll);
            case 3 -> kid != null && kid.lessons()[com.hexhaki.piece.family.ChildRules.Lesson.SWIMMING.ordinal()] >= 60
                ? "I love it! I can swim all the way to the rocks now!" : "It's big and blue and it goes on forever! But I can't swim very well yet.";
            case 4 -> pick(new String[] {"You, silly!", "A seagull. I named him Captain.", "The old fisher by the docks. He tells the best stories."},
                roll);
            default -> pick(new String[] {"Once upon a time, a little pirate found a fruit that tasted like boots... and then they could stretch!",
                "There was a Marine who never slept, and every pirate in the world was scared of her. The end!",
                "A Sea King fell in love with a lighthouse. It's sad but it's my favourite."}, roll);
        };
    }

    static Reply childAnswer(Context c, Choice choice) {
        Kid kid = c.family().kid();
        String word = kid == null ? "Hey" : kid.parentWord();
        int topic = choice.topic();
        if (small(c)) {
            return switch (choice) {
                case PLAY -> new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.PLAY), c.kindToday() ? 0 : SeaBonds.KIND, Effect.NONE);
                case TICKLE -> new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.TICKLE), 0, Effect.NONE);
                case PICK_UP -> new Reply("", 0, Effect.PICK_UP);
                case TEACH -> new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.LESSONS), 0, Effect.LESSONS);
                case FOLLOW -> new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.FOLLOW), 0, Effect.FOLLOW);
                case STAY -> new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.STAY), 0, Effect.STAY);
                case BACK -> new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.GREET), 0, Effect.BACK);
                default -> new Reply("", 0, Effect.CLOSE);
            };
        }
        if (topic >= 0) {
            boolean known = (c.learned() & 1 << topic) != 0;
            return new Reply(topic(c, topic), known ? 0 : SeaBonds.TOPIC, Effect.NONE);
        }
        return switch (choice) {
            case WHO -> new Reply(pick(new String[] {"I'm good! I'm " + c.given() + ", your " + (c.female() ? "daughter" : "son")
                + ", remember? " + (kid == null ? "" : "I miss " + kid.otherParent() + " when we're out here, though."),
                "*hugs you* I'm happy! I'm always happy when you're here.", "Hungry. And a little sleepy. But okay!"}, c.seed() + c.regard()),
                c.asked() ? 0 : SeaBonds.WHO, Effect.NONE);
            case CHAT -> new Reply("Yeah? What do you wanna talk about?", c.chattedToday() ? 0 : SeaBonds.CHAT, Effect.TOPICS);
            case TALK, ASK_1, ASK_2, ASK_3, ASK_4, ASK_5, ASK_6, ANSWER_1, ANSWER_2, ANSWER_3, ANSWER_4, ANSWER_5, ANSWER_6 -> new Reply("Okay! What about?", 0, Effect.TALK);
            case TEACH -> new Reply(pick(new String[] {"Yes! Teach me something cool!", "Okay, I'm listening! What are we learning?",
                "Again? ...Okay, okay, I'm ready."}, c.seed() + c.regard()), 0, Effect.LESSONS);
            case NEWS -> new Reply(pick(new String[] {"I found a shell shaped like a heart! Here, you can have it.",
                "I chased a crab all the way down the beach. It won.", "I helped carry the nets! Well, one net. A small one."},
                c.seed() + c.regard()), c.newsToday() ? 0 : SeaBonds.NEWS, Effect.NONE);
            case KIND_WORD -> new Reply(c.kindToday() ? "*beams* You already said that today!" : "Really? *grins from ear to ear* I'm gonna make you even prouder, " + word + "!",
                c.kindToday() ? 0 : SeaBonds.KIND, Effect.NONE);
            case FOLLOW -> new Reply("Right behind you, " + word + "!", 0, Effect.FOLLOW);
            case STAY -> new Reply("Okay! I'll wait right here. Come back soon!", 0, Effect.STAY);
            case BACK -> new Reply("What else?", 0, Effect.BACK);
            default -> new Reply("", 0, Effect.CLOSE);
        };
    }

    /** The lessons' page: each lesson with how far it has come (or the age it needs), and the way back. */
    public static Page lessons(Context c) {
        Kid kid = c.family().kid();
        List<Choice> choices = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        com.hexhaki.piece.family.ChildRules.Lesson[] all = com.hexhaki.piece.family.ChildRules.Lesson.values();
        for (int i = 0; i < all.length; i++) {
            com.hexhaki.piece.family.ChildRules.Lesson lesson = all[i];
            choices.add(Choice.topic(i));
            String name = lesson == com.hexhaki.piece.family.ChildRules.Lesson.FIGHTING && kid != null && !kid.style().isEmpty()
                ? "Fighting (" + kid.style() + ")" : lesson.label;
            if (kid == null || !com.hexhaki.piece.family.ChildRules.ready(lesson, kid.age())) {
                labels.add(name + "  -  when " + lesson.from.label.toLowerCase(java.util.Locale.ROOT));
            } else {
                int at = kid.lessons()[i];
                labels.add(name + "  -  " + (at >= com.hexhaki.piece.family.ChildRules.MOST ? "mastered" : at + "%"));
            }
        }
        choices.add(Choice.BACK);
        labels.add("");
        choices.add(Choice.LEAVE);
        labels.add("");
        return new Page(small(c) ? little(c, com.hexhaki.piece.family.ChildLines.When.LESSONS) : pick(new String[] {"What are we learning today?", "Teach me, teach me!", "Okay! I'm ready!"}, c.seed() + c.regard()),
            choices, labels);
    }

    /** The answer to teaching lesson {@code index}: its words, and whether it took (the server adds a step to it). */
    public static Reply teach(Context c, int index) {
        Kid kid = c.family().kid();
        com.hexhaki.piece.family.ChildRules.Lesson lesson = com.hexhaki.piece.family.ChildRules.Lesson.values()[Math.max(0,
            Math.min(com.hexhaki.piece.family.ChildRules.Lesson.values().length - 1, index))];
        if (kid == null || !com.hexhaki.piece.family.ChildRules.ready(lesson, kid.age())) {
            return new Reply(small(c) ? little(c, com.hexhaki.piece.family.ChildLines.When.TOO_SMALL) : "I'm too little for that! Wait till I'm " + lesson.from.label.toLowerCase(java.util.Locale.ROOT) + "!", 0, Effect.NONE);
        }
        if ((kid.taughtToday() & 1 << index) != 0) {
            return new Reply(small(c) ? little(c, com.hexhaki.piece.family.ChildLines.When.ENOUGH) : "We already did that today! My head's full. Tomorrow?", 0, Effect.NONE);
        }
        int after = Math.min(com.hexhaki.piece.family.ChildRules.MOST, kid.lessons()[index] + com.hexhaki.piece.family.ChildRules.STEP);
        boolean done = after >= com.hexhaki.piece.family.ChildRules.MOST;
        if (small(c)) {
            return new Reply(little(c, com.hexhaki.piece.family.ChildLines.When.TAUGHT), 2, Effect.NONE);
        }
        String line = switch (lesson) {
            case FIGHTING -> done ? "HYAH! *a perfect strike* I did it! I really did it! I fight just like you!"
                : pick(new String[] {"Like this? Hyah! *wobbles* ...Again!", "Feet apart, fists up... HYAH! Was that better?",
                    "I'm gonna practise this till my arms fall off!"}, c.seed() + after);
            case HAKI -> done ? "I can feel it... like a shell over my skin. It's Haki! I can do it!"
                : pick(new String[] {"I'm trying to feel it... *scrunches face* ...is it working?", "Something tingled! Was that Haki?"}, c.seed() + after);
            case SWIMMING -> done ? "Look, look! I can swim all the way out and back!" : pick(new String[] {"*splashes* Don't let go! Don't let go!",
                "I kicked my legs and I floated! For a second!"}, c.seed() + after);
            case SAILING -> done ? "Clouds from the west, gulls flying low... storm by night. See? I know the sea!"
                : pick(new String[] {"So the wind comes from... there? And the sail goes... this way?", "Red sky at morning... sailors take warning!"},
                    c.seed() + after);
            case MANNERS -> done ? "Thank you very much, sir. Good day to you, madam. *bows perfectly*"
                : pick(new String[] {"Please and thank you. Please and thank you. Got it!", "*bows* Like that? Too low?"}, c.seed() + after);
            default -> done ? "I made the whole dinner by myself! Taste it! ...Is it good?" : pick(new String[] {"I didn't burn it this time! Much.",
                "You stir it like this? Ooh, it smells good!"}, c.seed() + after);
        };
        return new Reply(line, 2, Effect.NONE);
    }

    static String pick(String[] lines, int seed) {
        return lines[Math.floorMod(seed, lines.length)];
    }
}
