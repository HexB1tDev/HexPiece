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

import com.hexhaki.piece.Check;
import com.hexhaki.piece.ui.SeaTalkView;
import com.hexhaki.piece.ui.UiCanvas;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Conversations that go somewhere (npc/Dialogue): every one read, every condition, name and promise in them known, every branch with an end,
 * enough of them for everybody, the gravest thing brought up first, and every page of them fitting the screen at its smallest.
 */
public final class DialogueTests {
    /** What {@code when} can ask for besides npc/HeartTalk's own words. */
    static final Set<String> MORE = Set.of("friend", "bounty", "woman", "man", "wish.first", "wish.again", "wish.late", "wish.open");
    /** What must be so for a line to hold a name. */
    static final Map<String, String> NEEDS = Map.of("child", "kid", "baby", "baby", "other", "others", "ship", "ship", "island", "island", "far", "far", "bounty", "bounty");

    public static void main(String[] args) throws Exception {
        List<Dialogue.Scene> all = Dialogue.read().all(); // (says what is wrong, and where; the game itself goes without)
        int nodes = 0;
        int answers = 0;
        for (Dialogue.Scene scene : all) {
            whole(scene);
            for (Dialogue.Node node : scene.nodes()) {
                nodes++;
                answers += node.answers().size();
            }
        }
        Check.that(WRONG.isEmpty(), WRONG.size() + ":\n" + String.join("\n", WRONG));
        Check.that(Dialogue.get().all().size() == all.size(), "the game reads them all");
        Check.that(new HashSet<>(all.stream().map(Dialogue.Scene::id).toList()).size() == all.size(), "an id is one conversation's");
        Check.that(all.size() >= 120 && nodes >= 800 && answers >= 600, "plenty to talk about: " + all.size() + ", " + nodes + ", " + answers);
        everybody();
        creeds();
        theirs();
        fits(all);
        pages();
        System.out.println("DialogueTests: " + all.size() + " conversations, " + nodes + " things said, " + answers + " answers, all well");
    }

    /** Everything wrong with the texts, told at once. */
    static final List<String> WRONG = new ArrayList<>();

    static void sound(boolean holds, String what) {
        if (!holds) {
            WRONG.add(what);
        }
    }

    static void whole(Dialogue.Scene scene) {
        String what = scene.id();
        for (String term : scene.when()) {
            String bare = term.startsWith("!") ? term.substring(1) : term;
            boolean known = bare.contains(">=") ? Dialogue.COUNTS.contains(bare.substring(0, bare.indexOf('>'))) && Integer.parseInt(bare.substring(bare.indexOf('=') + 1)) > 0
                : bare.contains(".") && !MORE.contains(bare) ? Set.of("gave", "broke", "kept").contains(bare.substring(0, bare.indexOf('.'))) && Dialogue.PROMISES.contains(bare.substring(bare.indexOf('.') + 1))
                : HeartTalk.KNOWN.contains(bare) || MORE.contains(bare) || Dialogue.way(bare);
            sound(known, what + ": when? " + term);
        }
        for (String name : Dialogue.names(scene)) {
            sound(HeartTalk.NAMES.contains(name) || Dialogue.COUNTS.contains(name), what + ": a name nobody knows: " + name);
            sound(!NEEDS.containsKey(name) || scene.when().contains(NEEDS.get(name)), what + ": {" + name + "} only when there is one");
            sound(!Dialogue.COUNTS.contains(name) || scene.counts().contains(name), what + ": {" + name + "} only when it is counted");
        }
        sound(!scene.subject().isEmpty() && scene.subject().length() <= 36, what + ": a subject");
        if (scene.theirs()) {
            sound(scene.when().stream().anyMatch(t -> t.contains(">=") || t.startsWith("broke.") || t.startsWith("kept.") || t.startsWith("wish.")), what + ": they bring it up because of something");
            sound(!scene.first().answers().isEmpty(), what + ": something to answer");
        } else {
            text(scene.ask(), 64, what + " ask");
        }
        for (Dialogue.Node node : scene.nodes()) {
            text(node.text(), 250, what);
            sound(node.text().chars().filter(c -> c == '*').count() % 2 == 0, what + ": what is only done stands between two marks: " + node.text());
            sound(node.answers().isEmpty() || node.answers().size() >= 1 && node.answers().size() <= SeaTalk.Choice.ANSWERS, what + ": " + node.answers().size()
                + " answers to \"" + node.text() + "\"");
            Set<String> own = new HashSet<>();
            for (Dialogue.Answer answer : node.answers()) {
                text(answer.text(), 96, what + " answer");
                sound(own.add(answer.text()), what + ": two answers alike");
                sound(answer.said(1) != null && answer.said(0) != null && answer.said(-1) != null, what + ": something comes back to \"" + answer.text() + "\"");
                sound(answer.promise() == null || Dialogue.PROMISES.contains(answer.promise()), what + ": a promise");
            }
        }
    }

    static void text(String text, int most, String what) {
        sound(text.length() >= 2 && text.length() <= most, what + ": " + text.length() + " letters: " + text);
        sound(text.chars().allMatch(c -> c >= 32 && c < 127) && !text.contains("  "), what + ": plain letters: " + text);
        String low = text.toLowerCase(Locale.ROOT);
        for (String word : new String[] {"ghoul", "kagune", "shanks", "minecraft", "npc", "player "}) {
            sound(!low.replace("{player}", "").contains(word), what + ": nothing from outside the world (" + word + ")");
        }
    }

    /** With nothing special about the day there is enough for every temper of every kind to talk about, and another thing once those are told. */
    static void everybody() {
        for (Dialogue.Who who : Dialogue.Who.values()) {
            SeaTalk.Speaker speaker = switch (who) {
                case CHILD -> SeaTalk.Speaker.CHILD;
                case PIRATE -> SeaTalk.Speaker.PIRATE;
                case MARINE -> SeaTalk.Speaker.MARINE;
                default -> SeaTalk.Speaker.CIVILIAN;
            };
            for (int seed = 0; seed < 200; seed++) {
                SeaTalk.Temper temper = SeaTalk.Temper.of(speaker, seed * 7919);
                Dialogue.Life life = life(Set.of());
                List<Dialogue.Scene> today = Dialogue.get().subjects(who, temper, life, List.of(), seed, 6);
                Check.that(today.size() >= 4, who + " " + temper + ": enough to talk about: " + today.size());
                Check.that(today.equals(Dialogue.get().subjects(who, temper, life, List.of(), seed, 6)), "the same all day");
                List<String> told = new ArrayList<>(List.of(today.get(0).id()));
                List<Dialogue.Scene> then = Dialogue.get().subjects(who, temper, life, told, seed, 6);
                Check.that(!then.get(0).id().equals(told.get(0)) && (then.size() < 6 || then.indexOf(today.get(0)) != 0), "what was told makes room");
                Check.that(Dialogue.get().theirs(who, temper, life, List.of()) == null, who + ": nothing to say about a quiet life");
            }
        }
    }

    static void creeds() {
        Set<Dialogue.Word> believed = new HashSet<>();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (int seed = 0; seed < 500; seed += 17) {
                Dialogue.Creed creed = Dialogue.Creed.of(temper, seed);
                Check.that(creed.most().ideal() && creed.likes().ideal() && creed.minds().ideal() && Set.of(creed.most(), creed.likes(), creed.minds()).size() == 3,
                    temper + ": three ideals");
                Check.that(creed.fit(creed.most()) == 2 && creed.fit(creed.likes()) == 1 && creed.fit(creed.minds()) == -1 && creed.fit(Dialogue.Word.SWEET) == 0, "how each sits with them");
                believed.add(creed.most());
            }
        }
        Check.that(believed.size() == Dialogue.Word.IDEALS, "every ideal is somebody's: " + believed);
    }

    /** A life of which {@code so} is true, nothing done in it. */
    static Dialogue.Life life(Set<String> so) {
        HeartTalk.Facts facts = new HeartTalk.Facts();
        for (String name : List.of("player", "pet", "looks", "spouse", "self", "she", "parent", "title")) {
            facts.name(name, name);
        }
        for (String one : so) {
            facts.is(one, true);
            for (Map.Entry<String, String> need : NEEDS.entrySet()) {
                if (need.getValue().equals(one)) {
                    facts.name(need.getKey(), need.getKey());
                }
            }
        }
        Dialogue.Life life = new Dialogue.Life(facts);
        for (String count : Dialogue.COUNTS) {
            life.count(count, 0);
        }
        return life;
    }

    static void theirs() {
        SeaTalk.Temper kind = SeaTalk.Temper.KIND;
        Dialogue all = Dialogue.get();
        for (String promise : Dialogue.PROMISES) {
            Dialogue.Life life = life(Set.of("married", "gave." + promise, "broke." + promise));
            for (String count : Dialogue.COUNTS) {
                life.count(count, 50);
            }
            Dialogue.Scene scene = all.theirs(Dialogue.Who.PARTNER, kind, life, List.of());
            Check.that(scene != null && scene.when().contains("broke." + promise), "a broken word comes before anything else: " + promise);
        }
        Dialogue.Life life = life(Set.of("married", "pirate"));
        life.count("blood", 40).count("folk", 1).count("gifts", 9);
        Dialogue.Scene first = all.theirs(Dialogue.Who.PARTNER, kind, life, List.of());
        Check.that(first.counts().contains("folk"), "somebody who never fought before the fighters: " + first.id());
        Dialogue.Scene next = all.theirs(Dialogue.Who.PARTNER, kind, life, List.of(first.id()));
        Check.that(next != null && !next.id().equals(first.id()), "not the same thing twice");
        for (Dialogue.Who who : List.of(Dialogue.Who.PARTNER, Dialogue.Who.CHILD, Dialogue.Who.CREW, Dialogue.Who.FOLK)) {
            Dialogue.Life killed = life(Set.of("friend"));
            killed.count("folk", 3).count("blood", 30);
            Check.that(all.theirs(who, kind, killed, List.of()) != null, who + ": has something to say about it");
        }
        Check.that(Dialogue.words(3).equals("three") && Dialogue.words(42).equals("forty-two") && Dialogue.words(250).equals("over two hundred"), "numbers as they are said");
        String held = HeartTalk.fill("{Folk} of them. {folk}.", life(Set.of()).count("folk", 5).facts);
        Check.that(held.equals("Five of them. Five."), "a number starts a sentence with a capital: " + held);
    }

    /** Draws nothing: only the letters' widths (the font's, near enough: never under it). */
    static final class Ruler implements UiCanvas {
        @Override
        public void fill(int x0, int y0, int x1, int y1, int argb) {
        }

        @Override
        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        }

        @Override
        public void text(String text, int x, int y, int argb, boolean shadow) {
        }

        @Override
        public int width(String text) {
            int w = 0;
            for (char c : text.toCharArray()) {
                w += "il.,'!:;|".indexOf(c) >= 0 ? 3 : "It[]() ".indexOf(c) >= 0 ? 4 : "fk\"<>".indexOf(c) >= 0 ? 5 : 6;
            }
            return w;
        }

        @Override
        public void face(int x, int y, int size) {
        }

        @Override
        public void push() {
        }

        @Override
        public void translate(float x, float y) {
        }

        @Override
        public void scale(float factor) {
        }

        @Override
        public void pop() {
        }
    }

    /** The way to a conversation, and its answers: the page of subjects, the choices' numbers, the number keys. */
    static void pages() {
        SeaTalk.Context c = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Mira", 26, SeaTalk.Trade.INNKEEPER, com.hexhaki.piece.Faction.PIRATE,
            78, false, false, true, true, 0, false, false, true, new SeaTalk.Family(true, 2, false, false, -1.0, false, null));
        SeaTalk.Page page = SeaTalk.talk(c, List.of("One?", "Two?", "Three?"));
        Check.that(page.choices().subList(0, 3).equals(List.of(SeaTalk.Choice.ASK_1, SeaTalk.Choice.ASK_2, SeaTalk.Choice.ASK_3)) && page.label(1).equals("Two?")
            && page.choices().containsAll(List.of(SeaTalk.Choice.HEART, SeaTalk.Choice.CHAT, SeaTalk.Choice.BACK, SeaTalk.Choice.LEAVE)), "what there is to talk about: " + page);
        for (SeaTalk.Choice choice : SeaTalk.Choice.values()) {
            Check.that((choice.ask() >= 0) == choice.name().startsWith("ASK_") && (choice.answer() >= 0) == choice.name().startsWith("ANSWER_"), choice + ": which it is");
            Check.that(choice.ask() < SeaTalk.Choice.ASKS && choice.answer() < SeaTalk.Choice.ANSWERS, choice + ": there is room for it");
        }
        SeaTalkView.Model model = new SeaTalkView.Model("Mira", "", "", 2, 0, false, true, "", "", List.of("a", "Back.", "b", "Farewell."),
            List.of(SeaTalkView.Kind.WORD, SeaTalkView.Kind.BACK, SeaTalkView.Kind.ASK, SeaTalkView.Kind.LEAVE));
        Check.that(model.numbered(0) == 0 && model.numbered(1) == 2 && model.numbered(2) == -1 && model.back() == 1, "a number key picks what stands beside it");
        Check.that(SeaTalkView.plain("*smiles* Yes.").equals("smiles Yes."), "what is only done is told by its colour");
    }

    /** Every page of every conversation, at the smallest screens the game is played on: every answer in sight, none on another, none on the box. */
    static void fits(List<Dialogue.Scene> all) {
        HeartTalk.Facts facts = new HeartTalk.Facts();
        for (String name : HeartTalk.NAMES) {
            facts.name(name, name.equals("bounty") ? "1,250,000,000" : name.equals("title") ? "Supernova of the Seas" : "Bartholomea");
        }
        for (String count : Dialogue.COUNTS) {
            facts.name(count, "over two hundred");
        }
        Ruler ruler = new Ruler();
        for (int[] size : new int[][] {{427, 240}, {480, 270}, {640, 360}, {960, 540}}) {
            for (Dialogue.Scene scene : all) {
                for (Dialogue.Node node : scene.nodes()) {
                    List<String> labels = new ArrayList<>();
                    List<SeaTalkView.Kind> kinds = new ArrayList<>();
                    int[] stands = new int[node.answers().size()];
                    for (int i = 0; i < stands.length; i++) {
                        labels.add(HeartTalk.fill(node.answers().get(i).text(), facts));
                        kinds.add(SeaTalkView.Kind.WORD);
                        stands[i] = node.answers().get(i).word().ordinal();
                    }
                    labels.add("Farewell.");
                    kinds.add(SeaTalkView.Kind.LEAVE);
                    SeaTalkView.Model model = new SeaTalkView.Model("Bartholomea", "Innkeeper", "Cheerful", 2, 50, false, true, "YOUR SPOUSE",
                        HeartTalk.fill(node.text(), facts), scene.subject(), node.mood().ordinal(), 0, labels, kinds, stands);
                    Map<String, int[]> hits = new HashMap<>(SeaTalkView.draw(ruler, size[0], size[1], model, -1, -1, 4.0, SeaTalkView.Motion.still(50)));
                    Check.that(hits.size() == labels.size(), scene.id() + ": every answer can be picked");
                    List<int[]> boxes = new ArrayList<>(hits.values());
                    for (int i = 0; i < boxes.size(); i++) {
                        int[] a = boxes.get(i);
                        Check.that(a[0] >= 0 && a[1] >= 0 && a[2] <= size[0] && a[3] <= size[1], scene.id() + ": in sight at " + size[0] + "x" + size[1] + ": \"" + node.text() + "\"");
                        for (int k = i + 1; k < boxes.size(); k++) {
                            int[] b = boxes.get(k);
                            Check.that(a[2] <= b[0] || b[2] <= a[0] || a[3] <= b[1] || b[3] <= a[1], scene.id() + ": no answer on another");
                        }
                    }
                }
            }
        }
    }
}
