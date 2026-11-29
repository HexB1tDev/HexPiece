package com.hexhaki.piece.npc;

import com.hexhaki.piece.Faction;
import java.util.ArrayList;
import java.util.List;

/**
 * 4.1.9 (the owner: "copy the system of dialog from HexGhoul, make it ours, remove every ghoul dialog and add marine/pirate specific
 * dialog"): talking with a pirate, a marine or a civilian (pure, tested). HexGhoul's system made HexPiece's: a conversation is pages,
 * what the NPC says and what the player can answer ({@link Choice}); what it says depends on who it is ({@link Speaker}, its rank or its
 * trade), its temper (each its own voice), how it stands with the player ({@link SeaBonds}) and the flag the player sails under; every
 * answer is a {@link Reply}: its words, what it does to the NPC's trust, and what the server does then ({@link Effect}). The other side's
 * fighters never talk to a player (they fight); a fighter of the player's own side can be asked to sail with them.
 */
public final class SeaTalk {
    /** Who is talking. */
    public enum Speaker {
        PIRATE, MARINE, CIVILIAN
    }

    /** Its temper: each speaker has its own three (a civilian five), each its own voice. */
    public enum Temper {
        ROWDY(Speaker.PIRATE, "Rowdy"), CUNNING(Speaker.PIRATE, "Cunning"), LOYAL(Speaker.PIRATE, "Loyal"),
        DUTIFUL(Speaker.MARINE, "Dutiful"), STERN(Speaker.MARINE, "Stern"), EASY(Speaker.MARINE, "Easygoing"),
        KIND(Speaker.CIVILIAN, "Kind"), TIMID(Speaker.CIVILIAN, "Timid"), GRUFF(Speaker.CIVILIAN, "Gruff"), CHATTY(Speaker.CIVILIAN, "Chatty"),
        SHREWD(Speaker.CIVILIAN, "Shrewd");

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
        BACK("Something else."),
        KIND_WORD("Stay safe out there."),
        INVITE("Come with me."),
        FOLLOW("Follow me."),
        STAY("Hold here."),
        PART("Go your own way."),
        INSULT("Get out of my sight."),
        LEAVE("Farewell.");

        private final String text;

        Choice(String text) {
            this.text = text;
        }

        public String text() {
            return this.text;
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
        NONE, TOPICS, BACK, ALLY, FOLLOW, STAY, PART, ANGER, FLEE, CLOSE
    }

    /**
     * Everything a page depends on: who is talking (its speaker, temper, rank 0 to 2 for a fighter, a woman or not, its given name, its
     * seed, its trade for a civilian), the flag the player sails under, its trust in them, whether it sails with them (and follows), and
     * what has been said: today's talk, its name asked, the topics it has told them about (bits), today's news, today's kind word; room for
     * another to sail with them.
     */
    public record Context(Speaker speaker, Temper temper, int rank, boolean female, String given, int seed, Trade trade, Faction player,
                          int regard, boolean ally, boolean following, boolean chattedToday, boolean asked, int learned, boolean newsToday,
                          boolean kindToday, boolean allyRoom) {
        public boolean sameSide() {
            return this.speaker == Speaker.PIRATE && this.player == Faction.PIRATE || this.speaker == Speaker.MARINE
                && this.player == Faction.MARINE;
        }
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
        DOCKHAND("Dockhand"), DOCTOR("Doctor");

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
        if (regard <= SeaBonds.ENEMY) {
            return false;
        }
        return speaker == Speaker.CIVILIAN || !(speaker == Speaker.PIRATE && player == Faction.MARINE
            || speaker == Speaker.MARINE && player == Faction.PIRATE);
    }

    /** Its title on the talk: "Pirate Officer", "Marine Captain", a civilian's trade. */
    public static String title(Context c) {
        return switch (c.speaker()) {
            case PIRATE -> SeaRules.TITLES[0][Math.max(0, Math.min(2, c.rank()))];
            case MARINE -> SeaRules.TITLES[1][Math.max(0, Math.min(2, c.rank()))];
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
        for (int i = 0; i < asked.length; i++) {
            choices.add(Choice.topic(i));
        }
        choices.add(Choice.BACK);
        choices.add(Choice.LEAVE);
        return new Page(pick(TOPICS_OPENED, c.seed() + c.regard()), choices, labels(c, choices));
    }

    /** The answers it allows now on the first page. */
    public static List<Choice> choices(Context c) {
        List<Choice> out = new ArrayList<>();
        out.add(Choice.WHO);
        out.add(Choice.CHAT);
        out.add(Choice.NEWS);
        if (c.speaker() == Speaker.CIVILIAN) {
            out.add(Choice.KIND_WORD);
        }
        if (c.speaker() != Speaker.CIVILIAN && c.sameSide()) {
            if (c.ally()) {
                out.add(c.following() ? Choice.STAY : Choice.FOLLOW);
                out.add(Choice.PART);
            } else if (c.regard() >= SeaBonds.FRIENDLY) {
                out.add(Choice.INVITE);
            }
        }
        if (!c.ally()) {
            out.add(Choice.INSULT);
        }
        out.add(Choice.LEAVE);
        return out;
    }

    /** The words on each answer (a topic's question, the invitation in the speaker's own terms). */
    static List<String> labels(Context c, List<Choice> choices) {
        List<String> out = new ArrayList<>();
        String[] topics = topicLabels(c.speaker());
        for (Choice choice : choices) {
            int topic = choice.topic();
            if (topic >= 0) {
                out.add(topics[Math.min(topic, topics.length - 1)]);
            } else if (choice == Choice.INVITE) {
                out.add(c.speaker() == Speaker.PIRATE ? "Sail with me. Join my crew." : "Fall in. Patrol with me.");
            } else if (choice == Choice.INSULT && c.player() == Faction.PIRATE && c.speaker() == Speaker.CIVILIAN) {
                out.add("Hand over your valuables.");
            } else {
                out.add("");
            }
        }
        return out;
    }

    /** What it says back to {@code choice}. */
    public static Reply answer(Context c, Choice choice) {
        int topic = choice.topic();
        if (topic >= 0) {
            boolean known = (c.learned() & 1 << topic) != 0;
            return new Reply(topic(c, topic), known ? 0 : SeaBonds.TOPIC, Effect.NONE);
        }
        return switch (choice) {
            case WHO -> new Reply(who(c), c.asked() ? 0 : SeaBonds.WHO, Effect.NONE);
            case CHAT -> c.chattedToday() ? new Reply(pick(TALKED_OUT, c.seed()), 0, Effect.TOPICS)
                : new Reply(pick(TOPICS_OPENED, c.seed() + c.regard()), SeaBonds.CHAT, Effect.TOPICS);
            case NEWS -> new Reply(news(c), c.newsToday() ? 0 : SeaBonds.NEWS, Effect.NONE);
            case BACK -> new Reply(pick(BACK_TO, c.seed() + c.regard()), 0, Effect.BACK);
            case KIND_WORD -> kindWord(c);
            case INVITE -> invite(c);
            case FOLLOW -> c.ally() ? new Reply(follow(c), 0, Effect.FOLLOW) : new Reply("Follow you where?", 0, Effect.NONE);
            case STAY -> c.ally() ? new Reply(stay(c), 0, Effect.STAY) : new Reply("I stand where I please.", 0, Effect.NONE);
            case PART -> c.ally() ? new Reply(part(c), 0, Effect.PART) : new Reply("We were never together.", 0, Effect.NONE);
            case INSULT -> insult(c);
            case LEAVE -> new Reply("", 0, Effect.CLOSE);
            default -> new Reply("", 0, Effect.CLOSE);
        };
    }

    // ---------------------------------------------------------------- its voice

    static String greeting(Context c) {
        SeaBonds.Band band = SeaBonds.band(c.regard());
        int seed = c.seed();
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
                String trade = c.trade() == null ? "I live here" : "I'm the " + c.trade().title.toLowerCase(java.util.Locale.ROOT) + " around here";
                yield switch (c.temper()) {
                    case TIMID -> "I'm " + given + ". " + trade + ". N-nobody important.";
                    case GRUFF -> given + ". " + trade + ". That's all you need to know.";
                    case CHATTY -> "I'm " + given + "! " + trade + ", have been for years, and before that my mother, and before her...";
                    case SHREWD -> given + ". " + trade + ", and the best prices on this island, if anyone asks.";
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
            default -> new String[] {"What do you do here?", "What do you think of pirates?", "And the Marines?", "Seen anything strange?",
                "What do you dream of?", "Heard any gossip?"};
        };
    }

    static String topic(Context c, int topic) {
        int roll = c.seed() * 7 + topic * 13 + c.regard();
        return switch (c.speaker()) {
            case PIRATE -> pirateTopic(c, topic, roll);
            case MARINE -> marineTopic(c, topic, roll);
            default -> civilianTopic(c, topic, roll);
        };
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
        Trade trade = c.trade() == null ? Trade.FISHER : c.trade();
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
            default -> pick(new String[] {"I patch up whoever comes through the door. Pirate or Marine, blood's the same colour.",
                "I'm the only doctor for three islands. Try not to need me."}, roll);
        };
    }

    static String news(Context c) {
        int roll = c.seed() + c.regard() * 3;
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

    static Reply kindWord(Context c) {
        if (c.kindToday()) {
            return new Reply("You've already been so kind today.", 0, Effect.NONE);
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
        if (c.regard() < SeaBonds.FRIEND) {
            return new Reply(c.speaker() == Speaker.PIRATE ? "Sail with you? We've barely shared a drink. Earn it first."
                : "I appreciate the offer, but I don't know you well enough yet.", 0, Effect.NONE);
        }
        if (!c.allyRoom()) {
            return new Reply(c.speaker() == Speaker.PIRATE ? "Your ship's crowded enough already, Captain." : "You've got enough men under you already.", 0,
                Effect.NONE);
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

    /** What it says as the topics' page opens. */
    static final String[] TOPICS_OPENED = {"Sure. What do you want to know?", "Talk? Alright. Ask away.", "Oh? What about?",
        "I've got time. What's on your mind?", "Go on, then. Ask me anything."};
    static final String[] TALKED_OUT = {"We've talked plenty today, but go on. Ask.", "Again? Alright, alright. What is it?"};
    static final String[] BACK_TO = {"Something else, then?", "What else?", "Anything else on your mind?"};

    static String pick(String[] lines, int seed) {
        return lines[Math.floorMod(seed, lines.length)];
    }
}
