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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Heart to heart: what a player and the one they love talk about ({@code assets/hexhaki/talk/heart/}, one file a {@link Topic}, one
 * conversation a line: {@code when | what they say | an answer > what they say to it | another > ... | a third > ...}). The three answers are
 * always a sweet one, a teasing one and a bold one, and every temper has the one it loves best ({@link #favourite}). {@code when} is what
 * must be so (a comma between; of several voices any one), {@code *} for always; a name in braces is filled in with the player's own life
 * ({@link Facts}), and a conversation whose names are not known (no child, no ship, no other player about) is not begun. Pure, read once.
 */
public final class HeartTalk {
    /** What it is about, and how the player asks for it. */
    public enum Topic {
        FLIRT("Flirt with me."), CUTE("Tell me something silly."), LOVING("Just us."), DREAMS("What do you dream of?"), WORK("How was the day?"),
        BOUNTY("About what I'm worth..."), TITLES("About my name out there..."), PLACES("The places we've seen."), VILLAGE("Life in the village."),
        SHIP("Our ship."), KIDS("The little ones."), OTHERS("About my friends..."),
        /** Two who are not together yet. */
        NEW("");

        public final String asked;

        Topic(String asked) {
            this.asked = asked;
        }

        public String file() {
            return "/assets/hexhaki/talk/heart/" + this.name().toLowerCase(Locale.ROOT) + ".txt";
        }
    }

    /** The voices, each of two tempers or three. */
    public static final Set<String> VOICES = Set.of("warm", "shy", "gruff", "sly", "loud");
    /** Everything else {@code when} can ask for. */
    public static final Set<String> KNOWN = Set.of("married", "dating", "aboard", "ashore", "night", "rain", "pirate", "marine", "drifter", "low", "known",
        "feared", "legend", "kid", "kids", "nokid", "baby", "bearing", "awaiting", "others", "ship", "far", "island", "npcpirate", "npcmarine", "fisher", "merchant",
        "sailor", "shipwright", "innkeeper", "farmer", "dockhand", "doctor", "cook", "noble", "mayor", "traveler", "townsfolk", "dealer");
    /** Every name a line can hold. */
    public static final Set<String> NAMES = Set.of("player", "bounty", "title", "ship", "island", "far", "child", "baby", "other", "days", "pet", "looks", "spouse",
        "self", "she", "parent");

    /** One conversation: its number (its first words', the same from one version to the next), what it is about, when it can be had, what they say, the answers, and what they say to each. */
    public record Talk(int id, Topic topic, Set<String> when, String opens, String[] says, String[] answers) {
        /** Every name its lines hold. */
        public Set<String> names() {
            Set<String> out = new HashSet<>();
            held(this.opens, out);
            for (int i = 0; i < this.says.length; i++) {
                held(this.says[i], out);
                held(this.answers[i], out);
            }
            return out;
        }
    }

    /** The player's life as they know it: what is so now, and the names (none for what there is not). */
    public static final class Facts {
        public final Set<String> so = new HashSet<>();
        public final Map<String, String> names = new HashMap<>();

        public Facts is(String what, boolean so) {
            if (so) {
                this.so.add(what);
            }
            return this;
        }

        public Facts name(String of, String name) {
            if (name != null && !name.isEmpty()) {
                this.names.put(of, name);
            }
            return this;
        }
    }

    private static HeartTalk loaded;
    private final List<Talk> all;
    private final Map<Integer, Talk> byId = new HashMap<>();

    HeartTalk(List<Talk> all) {
        this.all = all;
        for (Talk talk : all) {
            this.byId.put(talk.id(), talk);
        }
    }

    public List<Talk> all() {
        return this.all;
    }

    public Talk get(int id) {
        return this.byId.get(id);
    }

    // ------------------------------------------------------------------------------------------------------ reading

    static Talk line(Topic topic, String line) throws IOException {
        String[] parts = line.split("\\|");
        if (parts.length != 5) {
            throw new IOException("five parts, not " + parts.length);
        }
        String[] says = new String[3];
        String[] answers = new String[3];
        for (int i = 0; i < 3; i++) {
            String[] two = parts[2 + i].split(">");
            if (two.length != 2) {
                throw new IOException("answer " + (i + 1) + ": words > words");
            }
            says[i] = two[0].strip();
            answers[i] = two[1].strip();
        }
        String when = parts[0].strip();
        String opens = parts[1].strip();
        return new Talk(opens.hashCode(), topic, when.equals("*") ? Set.of() : new HashSet<>(Arrays.asList(when.split(","))), opens, says, answers);
    }

    static HeartTalk read() throws IOException {
        List<Talk> out = new ArrayList<>();
        for (Topic topic : Topic.values()) {
            try (InputStream stream = HeartTalk.class.getResourceAsStream(topic.file())) {
                if (stream == null) {
                    throw new IOException(topic.file() + " is not there");
                }
                BufferedReader in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                String raw;
                int number = 0;
                while ((raw = in.readLine()) != null) {
                    number++;
                    String line = raw.strip();
                    if (!line.isEmpty() && !line.startsWith("#")) {
                        try {
                            out.add(line(topic, line));
                        } catch (IOException bad) {
                            throw new IOException(topic.file() + " line " + number + ": " + bad.getMessage());
                        }
                    }
                }
            }
        }
        return new HeartTalk(out);
    }

    /** The conversations from the jar (none if they cannot be read). */
    public static synchronized HeartTalk get() {
        if (loaded == null) {
            try {
                loaded = read();
            } catch (IOException failure) {
                loaded = new HeartTalk(List.of());
            }
        }
        return loaded;
    }

    // ------------------------------------------------------------------------------------------------------ who says what

    /** How {@code temper} talks. */
    public static String voice(SeaTalk.Temper temper) {
        return switch (temper) {
            case TIMID, DUTIFUL -> "shy";
            case GRUFF, STERN -> "gruff";
            case CUNNING, SHREWD -> "sly";
            case ROWDY, CHATTY -> "loud";
            default -> "warm";
        };
    }

    /** Which answer {@code temper} loves best: 0 the sweet one, 1 the teasing one, 2 the bold one. */
    public static int favourite(SeaTalk.Temper temper) {
        return switch (voice(temper)) {
            case "sly", "loud" -> temper == SeaTalk.Temper.CUNNING || temper == SeaTalk.Temper.ROWDY ? 2 : 1;
            case "gruff" -> temper == SeaTalk.Temper.GRUFF ? 1 : 2;
            default -> 0;
        };
    }

    /** What {@code temper} calls the one they love. */
    public static String pet(SeaTalk.Temper temper) {
        return switch (voice(temper)) {
            case "shy" -> "dearest";
            case "gruff" -> "fool";
            case "sly" -> "darling";
            case "loud" -> "sunshine";
            default -> "love";
        };
    }

    /** What an answer does to their trust: the one they love best more. */
    public static int regard(SeaTalk.Temper temper, int answer) {
        return favourite(temper) == answer ? 3 : 1;
    }

    // ------------------------------------------------------------------------------------------------------ which one

    /** Whether {@code talk} can be had with somebody of {@code voice} as things are. */
    public static boolean fits(Talk talk, String voice, Facts facts) {
        boolean voices = false;
        boolean own = false;
        for (String what : talk.when()) {
            if (VOICES.contains(what)) {
                voices = true;
                own |= what.equals(voice);
            } else if (!facts.so.contains(what)) {
                return false;
            }
        }
        return (!voices || own) && facts.names.keySet().containsAll(talk.names());
    }

    /** Every conversation about {@code topic} (null: about anything but {@link Topic#NEW}) there can be now. */
    public List<Talk> about(Topic topic, String voice, Facts facts) {
        List<Talk> out = new ArrayList<>();
        for (Talk talk : this.all) {
            if ((topic == null ? talk.topic() != Topic.NEW : talk.topic() == topic) && fits(talk, voice, facts)) {
                out.add(talk);
            }
        }
        return out;
    }

    /**
     * One about {@code topic} for now, none of {@code told} while there are others (else the one told longest ago: {@code told} is in the
     * order they were told); what belongs to the moment or the voice comes up twice as often as what fits always. Null if there is none.
     */
    public Talk pick(Topic topic, String voice, Facts facts, Collection<Integer> told, Random random) {
        List<Talk> can = this.about(topic, voice, facts);
        if (can.isEmpty()) {
            return null;
        }
        List<Talk> from = new ArrayList<>();
        for (Talk talk : can) {
            if (!told.contains(talk.id())) {
                from.add(talk);
                if (!talk.when().isEmpty()) {
                    from.add(talk);
                }
            }
        }
        if (!from.isEmpty()) {
            return from.get(random.nextInt(from.size()));
        }
        for (int id : told) {
            for (Talk talk : can) {
                if (talk.id() == id) {
                    return talk;
                }
            }
        }
        return can.get(0);
    }

    // ------------------------------------------------------------------------------------------------------ the names

    /** Adds every name {@code text} holds to {@code out}. */
    private static void held(String text, Set<String> out) {
        for (int at = text.indexOf('{'); at >= 0; at = text.indexOf('{', at + 1)) {
            int end = text.indexOf('}', at);
            if (end < 0) {
                return;
            }
            out.add(text.substring(at + 1, end).toLowerCase(Locale.ROOT));
        }
    }

    /** {@code text} with its names filled in: {@code {pet}} as it is, {@code {Pet}} with a capital, {@code {PET}} shouted. */
    public static String fill(String text, Facts facts) {
        StringBuilder out = new StringBuilder();
        int from = 0;
        for (int at = text.indexOf('{'); at >= 0; at = text.indexOf('{', from)) {
            int end = text.indexOf('}', at);
            if (end < 0) {
                break;
            }
            out.append(text, from, at);
            String key = text.substring(at + 1, end);
            String name = facts.names.getOrDefault(key.toLowerCase(Locale.ROOT), "");
            if (!name.isEmpty()) {
                boolean starts = out.isEmpty() || out.toString().stripTrailing().matches("(?s).*[.!?]");
                name = key.length() > 1 && key.equals(key.toUpperCase(Locale.ROOT)) ? name.toUpperCase(Locale.ROOT)
                    : Character.isUpperCase(key.charAt(0)) || starts ? name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1) : name;
            }
            out.append(name);
            from = end + 1;
        }
        return out.append(text.substring(from)).toString();
    }
}
