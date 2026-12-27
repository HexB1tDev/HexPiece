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
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Conversations that go somewhere ({@code assets/hexhaki/talk/scenes/}): somebody says a thing, the player answers with one of a few, each
 * standing for something (an ideal: justice, freedom, power, mercy, family, fortune; or a tone), and what comes back depends on it and on
 * what the one talking believes in themselves ({@link Creed}); then they ask on. One scene:
 *
 * <pre>
 * === id | when | subject | how the player brings it up (nothing: they bring it up themselves, because of something the player did)
 * > (mood) what they say
 * * word | an answer
 *   > (mood) what they say to it          (in place of it, "&gt;+" from one who believes in it too, "&gt;-" from one who minds it)
 *   ** word | an answer to that
 *      > (mood) ...
 * </pre>
 *
 * {@code when} is what must be so (npc/HeartTalk's own words, "!" before one for what must not be), counts of what the player did since they last
 * spoke of it ({@code blood>=12}), and promises ({@code broke.blood}, {@code kept.blood}). After an answer's word may stand {@code +3}, {@code -4}
 * (the trust it brings, in place of what it would), {@code promise=blood} (the player gives their word) and {@code wish=yes} or {@code wish=no}
 * (what the player says to a spouse who wishes for a child: family/BabyWish, whose own terms {@code when} may ask for). Pure, read once.
 */
public final class Dialogue {
    /** Whose conversations they are. */
    public enum Who {
        PARTNER, CHILD,
        /** A fighter who sails with the player. */
        CREW, FOLK, PIRATE, MARINE;

        public String file() {
            return "/assets/hexhaki/talk/scenes/" + this.name().toLowerCase(Locale.ROOT) + ".txt";
        }
    }

    /** What an answer stands for: the six ideals first, then the tones. */
    public enum Word {
        JUSTICE("Justice"), FREEDOM("Freedom"), POWER("Power"), MERCY("Mercy"), FAMILY("Family"), FORTUNE("Fortune"),
        SWEET(""), TEASE(""), HONEST(""), COLD(""), PLAIN("");

        /** Its name on the answer ("" for a tone). */
        public final String label;

        Word(String label) {
            this.label = label;
        }

        public boolean ideal() {
            return !this.label.isEmpty();
        }

        public static final int IDEALS = 6;

        public static Word byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
        }
    }

    /** How they say it: their face beside the words, and their body (server/DialogueServer). */
    public enum Mood {
        CALM, GLAD, TENDER, SHY, AMUSED, PROUD, THINKING, WORRIED, SAD, HURT, ANGRY, AFRAID;

        public static Mood byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : CALM;
        }
    }

    /** What the player can give their word on: to stop killing, to leave townsfolk be, to rob nobody, to come home alive, to come home at all. */
    public static final Set<String> PROMISES = Set.of("blood", "folk", "rob", "safe", "home");
    /** What is counted of a player's deeds (server/DialogueServer). */
    public static final Set<String> COUNTS = Set.of("blood", "folk", "marines", "pirates", "players", "sunk", "robbed", "deaths", "ranks", "isles", "feats",
        "treasure", "away", "together", "gifts", "beasts");

    /** No trust of its own given on an answer: what its word does to them. */
    static final int OWN = Integer.MIN_VALUE;

    /**
     * One answer: what it stands for, the trust given on it, the word given with it (null: none), what it says to the wish for a child (1 yes,
     * -1 no, 0 nothing), what comes back.
     */
    public record Answer(Word word, int regard, String promise, int wish, String text, Node reply, Node with, Node against) {
        /** What comes back from one to whom its word is {@code fit} (above 0: they believe in it, below: they mind it). */
        public Node said(int fit) {
            return fit > 0 && this.with != null ? this.with : fit < 0 && this.against != null ? this.against : this.reply != null ? this.reply
                : this.with != null ? this.with : this.against;
        }

        /** The trust it brings from one to whom its word is {@code fit}. */
        public int trust(SeaTalk.Temper temper, int fit) {
            if (this.regard != OWN) {
                return this.regard;
            }
            return switch (this.word) {
                case SWEET, HONEST -> 2;
                case TEASE -> HeartTalk.voice(temper).equals("sly") || HeartTalk.voice(temper).equals("loud") ? 2 : 1;
                case COLD -> -3;
                case PLAIN -> 0;
                default -> fit >= 2 ? 4 : fit == 1 ? 2 : fit < 0 ? -3 : 0;
            };
        }
    }

    /** What they say, and what can be answered (nothing: it ends there). */
    public record Node(Mood mood, String text, List<Answer> answers) {
    }

    /** One conversation. */
    public record Scene(String id, Who who, Set<String> when, String subject, String ask, Node first) {
        /** Whether they bring it up themselves. */
        public boolean theirs() {
            return this.ask.isEmpty();
        }

        /** The counts it is about: what its {@code when} asks for. */
        public Set<String> counts() {
            Set<String> out = new HashSet<>();
            for (String term : this.when) {
                String of = term.contains(">=") ? term.substring(0, term.indexOf('>')) : "";
                if (!of.isEmpty()) {
                    out.add(of);
                }
            }
            return out;
        }

        /** Every node of it, the first one first. */
        public List<Node> nodes() {
            List<Node> out = new ArrayList<>();
            walk(this.first, out);
            return out;
        }

        private static void walk(Node node, List<Node> out) {
            if (node == null || out.contains(node)) {
                return;
            }
            out.add(node);
            for (Answer answer : node.answers()) {
                walk(answer.reply(), out);
                walk(answer.with(), out);
                walk(answer.against(), out);
            }
        }
    }

    /** The player's life as the one talking knows it: npc/HeartTalk's facts, and what was counted. */
    public static final class Life {
        public final HeartTalk.Facts facts;
        public final Map<String, Integer> counts = new HashMap<>();

        public Life(HeartTalk.Facts facts) {
            this.facts = facts;
        }

        /** {@code n} of {@code what}, said in words where a line holds its name. */
        public Life count(String what, int n) {
            this.counts.put(what, n);
            this.facts.name(what, words(n));
            return this;
        }
    }

    /** What somebody believes in: one ideal above all, another they warm to, one they cannot stand. */
    public record Creed(Word most, Word likes, Word minds) {
        public static Creed of(SeaTalk.Temper temper, int seed) {
            Word[] w = switch (temper) {
                case ROWDY -> new Word[] {Word.FREEDOM, Word.POWER, Word.JUSTICE};
                case CUNNING -> new Word[] {Word.FORTUNE, Word.POWER, Word.JUSTICE};
                case LOYAL -> new Word[] {Word.FAMILY, Word.FREEDOM, Word.FORTUNE};
                case DUTIFUL -> new Word[] {Word.JUSTICE, Word.MERCY, Word.POWER};
                case STERN -> new Word[] {Word.JUSTICE, Word.POWER, Word.FREEDOM};
                case EASY -> new Word[] {Word.MERCY, Word.FREEDOM, Word.POWER};
                case KIND -> new Word[] {Word.MERCY, Word.FAMILY, Word.POWER};
                case TIMID -> new Word[] {Word.FAMILY, Word.MERCY, Word.POWER};
                case GRUFF -> new Word[] {Word.FREEDOM, Word.FAMILY, Word.FORTUNE};
                case CHATTY -> new Word[] {Word.FREEDOM, Word.MERCY, Word.POWER};
                case SHREWD -> new Word[] {Word.FORTUNE, Word.JUSTICE, Word.FREEDOM};
                case CHEERFUL -> new Word[] {Word.FAMILY, Word.JUSTICE, Word.POWER};
                case SHY -> new Word[] {Word.FAMILY, Word.MERCY, Word.POWER};
                case CHEEKY -> new Word[] {Word.FREEDOM, Word.FAMILY, Word.FORTUNE};
            };
            // one in three the other way about
            return Math.floorMod(seed >> 5, 3) == 0 ? new Creed(w[1], w[0], w[2]) : new Creed(w[0], w[1], w[2]);
        }

        /** What {@code word} is to them: 2 what they believe in above all, 1 what they warm to, -1 what they cannot stand, 0 neither. */
        public int fit(Word word) {
            return word == this.most ? 2 : word == this.likes ? 1 : word == this.minds ? -1 : 0;
        }
    }

    private static Dialogue loaded;
    private final List<Scene> all;
    private final Map<String, Scene> byId = new HashMap<>();

    Dialogue(List<Scene> all) {
        this.all = all;
        for (Scene scene : all) {
            this.byId.put(scene.id(), scene);
        }
    }

    public List<Scene> all() {
        return this.all;
    }

    public Scene get(String id) {
        return this.byId.get(id);
    }

    // ------------------------------------------------------------------------------------------------------ reading

    /** A node as it is read, its answers still coming. */
    private static final class Open {
        Mood mood = Mood.CALM;
        String text = "";
        final List<Draft> answers = new ArrayList<>();

        Node node() throws IOException {
            List<Answer> out = new ArrayList<>();
            for (Draft draft : List.copyOf(this.answers)) {
                out.add(draft.answer());
            }
            return new Node(this.mood, this.text, List.copyOf(out));
        }
    }

    private static final class Draft {
        Word word;
        int regard = OWN;
        String promise;
        int wish;
        String text;
        Open reply;
        Open with;
        Open against;
        /** The answers to whatever comes back. */
        final List<Draft> answers = new ArrayList<>();

        Answer answer() throws IOException {
            for (Open open : new Open[] {this.reply, this.with, this.against}) {
                if (open != null) {
                    open.answers.clear(); // (whatever comes back is answered the same: this is asked once for each of them)
                    open.answers.addAll(this.answers);
                }
            }
            if (this.reply == null && (this.with == null || this.against == null)) {
                throw new IOException("nothing comes back to \"" + this.text + "\"");
            }
            return new Answer(this.word, this.regard, this.promise, this.wish, this.text, this.reply == null ? null : this.reply.node(),
                this.with == null ? null : this.with.node(), this.against == null ? null : this.against.node());
        }
    }

    private static Open said(String line) throws IOException {
        Open open = new Open();
        String text = line.strip();
        if (text.startsWith("(") && text.contains(")")) {
            String mood = text.substring(1, text.indexOf(')')).toUpperCase(Locale.ROOT);
            try {
                open.mood = Mood.valueOf(mood);
            } catch (IllegalArgumentException unknown) {
                throw new IOException("no mood \"" + mood + "\"");
            }
            text = text.substring(text.indexOf(')') + 1).strip();
        }
        if (text.isEmpty()) {
            throw new IOException("nothing is said");
        }
        open.text = text;
        return open;
    }

    private static Draft answer(String line) throws IOException {
        int bar = line.indexOf('|');
        if (bar < 0) {
            throw new IOException("word | answer");
        }
        Draft draft = new Draft();
        for (String part : line.substring(0, bar).strip().split("\\s+")) {
            if (part.startsWith("promise=")) {
                draft.promise = part.substring(8);
                if (!PROMISES.contains(draft.promise)) {
                    throw new IOException("no promise \"" + draft.promise + "\"");
                }
            } else if (part.startsWith("wish=")) {
                draft.wish = switch (part.substring(5)) {
                    case "yes" -> 1;
                    case "no" -> -1;
                    default -> throw new IOException("wish=yes or wish=no");
                };
            } else if (part.startsWith("+") || part.startsWith("-")) {
                draft.regard = Integer.parseInt(part);
            } else {
                try {
                    draft.word = Word.valueOf(part.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException unknown) {
                    throw new IOException("no word \"" + part + "\"");
                }
            }
        }
        draft.text = line.substring(bar + 1).strip();
        if (draft.word == null || draft.text.isEmpty()) {
            throw new IOException("word | answer");
        }
        return draft;
    }

    /** The scenes of {@code who} in {@code in}. */
    static List<Scene> read(Who who, BufferedReader in) throws IOException {
        List<Scene> out = new ArrayList<>();
        String[] head = null;
        Open first = null;
        List<Draft> under = new ArrayList<>();
        int number = 0;
        String raw;
        try {
            while ((raw = in.readLine()) != null) {
                number++;
                String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("===")) {
                    if (head != null) {
                        out.add(scene(who, head, first));
                    }
                    head = line.substring(3).split("\\|", -1);
                    if (head.length != 4) {
                        throw new IOException("=== id | when | subject | ask");
                    }
                    first = null;
                    under.clear();
                } else if (line.startsWith(">")) {
                    char side = line.length() > 1 ? line.charAt(1) : ' ';
                    Open open = said(line.substring(side == '+' || side == '-' ? 2 : 1));
                    if (under.isEmpty()) {
                        first = open;
                    } else {
                        Draft last = under.get(under.size() - 1);
                        if (side == '+') {
                            last.with = open;
                        } else if (side == '-') {
                            last.against = open;
                        } else {
                            last.reply = open;
                        }
                    }
                } else if (line.startsWith("*")) {
                    int depth = 0;
                    while (depth < line.length() && line.charAt(depth) == '*') {
                        depth++;
                    }
                    if (first == null || depth > under.size() + 1) {
                        throw new IOException("an answer to nothing");
                    }
                    Draft draft = answer(line.substring(depth));
                    while (under.size() >= depth) {
                        under.remove(under.size() - 1);
                    }
                    (under.isEmpty() ? first.answers : under.get(under.size() - 1).answers).add(draft);
                    under.add(draft);
                } else {
                    throw new IOException("not a line of a scene");
                }
            }
            if (head != null) {
                out.add(scene(who, head, first));
            }
        } catch (IOException | RuntimeException bad) {
            throw new IOException(who.file() + " line " + number + ": " + bad.getMessage());
        }
        return out;
    }

    private static Scene scene(Who who, String[] head, Open first) throws IOException {
        if (first == null) {
            throw new IOException("a scene with nothing said");
        }
        String when = head[1].strip();
        Set<String> terms = new HashSet<>();
        if (!when.equals("*")) {
            for (String term : when.split(",")) {
                terms.add(term.strip());
            }
        }
        return new Scene(head[0].strip(), who, Set.copyOf(terms), head[2].strip(), head[3].strip(), first.node());
    }

    static Dialogue read() throws IOException {
        List<Scene> out = new ArrayList<>();
        for (Who who : Who.values()) {
            try (InputStream stream = Dialogue.class.getResourceAsStream(who.file())) {
                if (stream == null) {
                    throw new IOException(who.file() + " is not there");
                }
                out.addAll(read(who, new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))));
            }
        }
        return new Dialogue(out);
    }

    /** The conversations from the jar (none if they cannot be read). */
    public static synchronized Dialogue get() {
        if (loaded == null) {
            try {
                loaded = read();
            } catch (IOException failure) {
                loaded = new Dialogue(List.of());
            }
        }
        return loaded;
    }

    // ------------------------------------------------------------------------------------------------------ which ones

    /** Whether {@code term} is about how somebody is: a voice (npc/HeartTalk) or a temper of its own. */
    static boolean way(String term) {
        if (HeartTalk.VOICES.contains(term)) {
            return true;
        }
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.name().toLowerCase(Locale.ROOT).equals(term)) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code scene} can be had with somebody of {@code temper} as things are. */
    public static boolean fits(Scene scene, SeaTalk.Temper temper, Life life) {
        boolean voices = false;
        boolean own = false;
        for (String term : scene.when()) {
            if (way(term)) {
                voices = true;
                own |= term.equals(HeartTalk.voice(temper)) || term.equals(temper.name().toLowerCase(Locale.ROOT));
            } else if (!holds(term, life)) {
                return false;
            }
        }
        if (voices && !own) {
            return false;
        }
        for (String name : names(scene)) {
            if (!life.facts.names.containsKey(name)) {
                return false;
            }
        }
        return true;
    }

    private static boolean holds(String term, Life life) {
        if (term.contains(">=")) {
            int at = term.indexOf(">=");
            return life.counts.getOrDefault(term.substring(0, at), 0) >= Integer.parseInt(term.substring(at + 2));
        }
        return term.startsWith("!") ? !life.facts.so.contains(term.substring(1)) : life.facts.so.contains(term);
    }

    /** Every name {@code scene}'s lines hold. */
    public static Set<String> names(Scene scene) {
        Set<String> out = new HashSet<>();
        for (Node node : scene.nodes()) {
            held(node.text(), out);
            for (Answer answer : node.answers()) {
                held(answer.text(), out);
            }
        }
        held(scene.ask(), out);
        return out;
    }

    private static void held(String text, Set<String> out) {
        for (int at = text.indexOf('{'); at >= 0; at = text.indexOf('{', at + 1)) {
            int end = text.indexOf('}', at);
            if (end < 0) {
                return;
            }
            out.add(text.substring(at + 1, end).toLowerCase(Locale.ROOT));
        }
    }

    /**
     * What there is to talk about with one of {@code who} now, if the player brings it up: at most {@code most}, none of {@code told} while there
     * are others (then those told longest ago: {@code told} is in the order they were told), the same ones all day ({@code day}).
     */
    public List<Scene> subjects(Who who, SeaTalk.Temper temper, Life life, Collection<String> told, int day, int most) {
        List<Scene> fresh = new ArrayList<>();
        Map<String, Scene> had = new LinkedHashMap<>();
        for (Scene scene : this.all) {
            if (scene.who() == who && !scene.theirs() && fits(scene, temper, life)) {
                if (told.contains(scene.id())) {
                    had.put(scene.id(), scene);
                } else {
                    fresh.add(scene);
                }
            }
        }
        // (what belongs to the moment before what fits always, then the day's own order)
        fresh.sort((a, b) -> a.when().isEmpty() != b.when().isEmpty() ? a.when().isEmpty() ? 1 : -1
            : Integer.compare(shuffled(a.id(), day), shuffled(b.id(), day)));
        // no more than half of them the moment's while there are others
        List<Scene> out = new ArrayList<>();
        int moments = 0;
        for (Scene scene : fresh) {
            if (out.size() < most && (scene.when().isEmpty() || moments < (most + 1) / 2)) {
                out.add(scene);
                moments += scene.when().isEmpty() ? 0 : 1;
            }
        }
        for (Scene scene : fresh) {
            if (out.size() < most && !out.contains(scene)) {
                out.add(scene);
            }
        }
        for (String id : told) {
            if (out.size() < most && had.containsKey(id)) {
                out.add(had.get(id));
            }
        }
        return out;
    }

    private static int shuffled(String id, int day) {
        int h = (id.hashCode() + day * 0x5BD1E995) * 0x9E3779B1;
        return h ^ h >>> 15;
    }

    /** What one of {@code who} has to bring up themselves now, none of {@code told}: the one that asks for the most, null if there is nothing. */
    public Scene theirs(Who who, SeaTalk.Temper temper, Life life, Collection<String> told) {
        Scene best = null;
        int most = Integer.MIN_VALUE;
        for (Scene scene : this.all) {
            if (scene.who() == who && scene.theirs() && !told.contains(scene.id()) && fits(scene, temper, life)) {
                // broken promises first, then a yes that nothing came of, then the graver count
                int weight = 0;
                for (String term : scene.when()) {
                    weight += term.startsWith("broke.") ? 50_000 : term.equals("wish.late") ? 40_000 : term.startsWith("wish.") ? 15_000 : term.startsWith("kept.") ? 20_000 : term.contains(">=")
                        ? 1000 * severity(term.substring(0, term.indexOf('>'))) + Math.min(999, Integer.parseInt(term.substring(term.indexOf('=') + 1))) : 3;
                }
                if (weight > most) {
                    most = weight;
                    best = scene;
                }
            }
        }
        return best;
    }

    /** What weighs more on somebody's mind. */
    private static int severity(String count) {
        return switch (count) {
            case "deaths" -> 9;
            case "folk" -> 8;
            case "robbed" -> 6;
            case "blood", "marines", "pirates", "players" -> 5;
            case "feats" -> 4;
            case "ranks", "isles" -> 3;
            default -> 1;
        };
    }

    // ------------------------------------------------------------------------------------------------------ numbers

    private static final String[] SMALL = {"no", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen",
        "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"};
    private static final String[] TENS = {"", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"};

    /** {@code n} as it is said ("twenty-three"; past a hundred, "over two hundred"). */
    public static String words(int n) {
        if (n < 20) {
            return SMALL[Math.max(0, n)];
        }
        if (n < 100) {
            return TENS[n / 10] + (n % 10 == 0 ? "" : "-" + SMALL[n % 10]);
        }
        return n < 200 ? "over a hundred" : n < 1000 ? "over " + SMALL[n / 100] + " hundred" : "over a thousand";
    }
}
