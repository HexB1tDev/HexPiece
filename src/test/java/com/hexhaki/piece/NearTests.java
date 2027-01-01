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
package com.hexhaki.piece;

import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.NearGame;
import com.hexhaki.piece.npc.NearLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.NearHudView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * Hand in hand with a partner (npc/NearGame, NearLines, server/RomanceActs, client/npc/NearFx, ui/NearHudView): every key does something
 * of its own, warmth comes of variety and of what they love and wish for, it ends in a kiss of theirs, nobody is held for ever, one scene
 * goes over into the next without a jump, and there are words for all of it in every temper.
 */
public final class NearTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private NearTests() {
    }

    public static void main(String[] args) throws Exception {
        keys();
        warmth();
        wishes();
        left();
        fades();
        lines();
        wiring();
        Check.done("NearTests");
    }

    static void keys() throws Exception {
        Set<Kiss> seen = new HashSet<>();
        Set<String> texts = new HashSet<>();
        for (Kiss[] row : NearGame.KEYS) {
            Check.that(row.length == 7 && row[6] == null, "six things to do and the key for the rest");
            for (int i = 0; i < 6; i++) {
                Check.that(seen.add(row[i]) && NearGame.offers(row[i]) && !row[i].holding() && row[i] != Kiss.LIPS && row[i] != Kiss.LETGO, row[i] + ": once, and something to do");
                Check.that(texts.add(NearHudView.text(row[i], 0)) && NearHudView.text(row[i], 0).length() <= 11 && !NearHudView.text(row[i], 0).equals("Kiss"), row[i] + ": named");
            }
        }
        for (Kiss kiss : Kiss.values()) {
            Check.that(seen.contains(kiss) || kiss.holding() || kiss == Kiss.LIPS || kiss == Kiss.LETGO || kiss == Kiss.HAND || kiss.refused(),
                kiss + ": there is a key for it (the kiss on the hand is a greeting, the talk's own; one turned down is nobody's to ask for)");
        }
        Check.that(!NearGame.offers(Kiss.LIPS) && !NearGame.offers(Kiss.HOLD), "the lips are the sneak key's");
        var sheet = ImageIO.read(Path.of("src/main/resources/assets/hexhaki/textures/piece/cosy/near.png").toFile());
        Check.that(sheet.getWidth() == 128 && sheet.getHeight() == 32, "the sheet of pictures");
        for (int i = 0; i < 14; i++) {
            int drawn = 0;
            for (int p = 0; p < 256; p++) {
                drawn += sheet.getRGB(i % 8 * 16 + p % 16, i / 8 * 16 + p / 16) >>> 24 > 128 ? 1 : 0;
            }
            Check.that(drawn > 50, "a picture for patch " + i);
        }
        for (int who = -40; who < 400; who++) {
            Kiss[] loves = NearGame.loves(who * 77_777);
            Check.that(loves[0] != loves[1] && NearGame.offers(loves[0]) && NearGame.offers(loves[1]), "two things each of them loves best");
        }
        Map<Kiss, Integer> count = new EnumMap<>(Kiss.class);
        for (int who = 0; who < 4_000; who++) {
            count.merge(NearGame.loves(who * 31_337 + 5)[0], 1, Integer::sum);
        }
        Check.that(count.size() == 12 && count.values().stream().allMatch(n -> n > 120), "all of them somebody's favourite: " + count);
    }

    static void warmth() {
        NearGame same = new NearGame(5, 1L);
        NearGame varied = new NearGame(5, 1L);
        List<Kiss> all = NearGame.all();
        Kiss dull = all.stream().filter(k -> !same.loves(k)).findFirst().orElseThrow();
        int many = 0;
        for (int i = 0; i < 6; i++) {
            Check.that(same.did(dull) == NearGame.Event.NONE, "nothing special about it");
            varied.did(all.get(i));
        }
        Check.that(varied.warmth() > same.warmth() * 1.8, "something else each time warms far more: " + varied.warmth() + " to " + same.warmth());
        NearGame game = new NearGame(5, 2L);
        Check.that(!game.full(), "not before it is so");
        while (!game.full()) {
            game.did(all.get(many++ % all.size()));
            Check.that(many < 20, "it comes to a kiss of theirs");
        }
        Check.that(many >= 5 && many <= 10, "in five to ten touches: " + many);
        Check.that(game.warmth() > 0.0 && game.warmth() < 0.6 && !game.full() && game.fulls() == 1, "and begins again part of the way");
        Check.that(game.eased() * Longing.CLOSE < Longing.EVENING, "a whole evening is worth more");
        NearGame loved = new NearGame(9, 3L);
        Kiss best = NearGame.loves(9)[0];
        Check.that(loved.did(best) == NearGame.Event.LOVED && loved.did(best) == NearGame.Event.NONE, "loved; and said so once in a row");
        double before = loved.warmth();
        loved.did(Kiss.LIPS);
        Check.that(loved.warmth() > before, "a kiss of the player's counts");
    }

    static void wishes() {
        int granted = 0;
        int lapsed = 0;
        for (int seed = 0; seed < 60; seed++) {
            NearGame game = new NearGame(seed * 991, seed);
            for (int t = 0; t < 1_500; t++) {
                NearGame.Event event = game.tick();
                if (event == NearGame.Event.WISH) {
                    Kiss wish = game.wish();
                    Check.that(wish != null && NearGame.offers(wish), "they wish for something there is a key for");
                    if (seed % 2 == 0) {
                        double before = game.warmth();
                        boolean brim = before > 0.75;
                        Check.that(game.did(wish) == NearGame.Event.GRANTED && game.wish() == null && (brim || game.warmth() - before > 0.2), "granted: worth the most");
                        granted++;
                        game.full();
                    } else {
                        int waited = 0;
                        while (game.wish() == wish && waited++ < 1_000) {
                            if (game.tick() == NearGame.Event.OWN) {
                                Check.that(NearGame.offers(game.own()), "something of their own");
                            }
                        }
                        Check.that(waited > 200 && waited < 1_000, "a wish does not last for ever");
                        lapsed++;
                    }
                }
            }
        }
        Check.that(granted > 60 && lapsed > 30, "wishes come: " + granted + ", " + lapsed);
    }

    /** With nobody at the keys they do a few things themselves, never the same twice running, and let go. */
    static void left() {
        for (int seed = 0; seed < 40; seed++) {
            NearGame game = new NearGame(seed, seed);
            int own = 0;
            int ticks = 0;
            Kiss last = null;
            while (true) {
                NearGame.Event event = game.tick();
                ticks++;
                if (event == NearGame.Event.ENOUGH) {
                    break;
                }
                if (event == NearGame.Event.OWN) {
                    Kiss next = game.own();
                    Check.that(next != last && NearGame.offers(next), "something else each time");
                    game.theirs(next);
                    last = next;
                    own++;
                }
                Check.that(ticks < 2_000, "nobody is held for ever");
            }
            Check.that(own == 3 && ticks >= NearGame.WAITS * 4, "three things of their own, then they let go");
        }
    }

    /** Every scene goes over into any other in a few ticks, part by part, never round the long way. */
    static void fades() {
        for (Kiss from : Kiss.values()) {
            for (Kiss to : Kiss.values()) {
                float[][] last = GesturePose.pose(from.gesture, from.near() ? from.ticks() : Math.min(from.ticks(), 90), true);
                float[][] before = null;
                for (float t = 0.0F; t <= GesturePose.CROSS + 1; t += 0.5F) {
                    float[][] next = GesturePose.pose(to.gesture, t, true);
                    float[][] now = t < GesturePose.CROSS ? GesturePose.cross(last, next, t) : next;
                    for (int part = 0; before != null && part < GesturePose.PARTS; part++) {
                        for (int c = 0; c < 6; c++) {
                            double a = before[part][c] * before[part][GesturePose.WEIGHT];
                            double b = now[part][c] * now[part][GesturePose.WEIGHT];
                            double step = c < 3 ? Math.abs(b - a) : Math.abs(Math.IEEEremainder(b - a, 360.0));
                            Check.that(step < (c < 3 ? 1.6 : 62.0), from + " to " + to + " at " + t + ": part " + part + " channel " + c + " jumps by " + step);
                        }
                    }
                    before = now;
                }
            }
        }
        for (Kiss kiss : Kiss.values()) {
            Check.that(kiss.gesture.near() == kiss.near(), kiss + ": near alike");
        }
        Check.that(Gesture.HOLD.stays() && Gesture.TWIRL.stays() && !Gesture.LETGO.stays(), "the pose holds until the next; let go, it is over");
    }

    static void lines() {
        HeartLines lines = NearLines.get();
        Set<String> known = new HashSet<>(NearLines.words());
        Check.that(known.size() == 27 && lines.lines().size() > 280, "words for all of it: " + lines.lines().size());
        Set<String> tempers = new HashSet<>();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            tempers.add(temper.name().toLowerCase(java.util.Locale.ROOT));
            for (String word : known) {
                Check.that(lines.find(word, temper.name()).size() >= 3, word + " " + temper + ": enough to say");
                for (int roll = 0; roll < 60; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "Hex", 0);
                    Check.that(!line.isEmpty() && line.length() <= 118 && line.indexOf('{') < 0, word + " " + temper + ": " + line);
                }
            }
        }
        Set<String> texts = new HashSet<>();
        for (HeartLines.Line line : lines.lines()) {
            Check.that(known.contains(line.word()) && tempers.containsAll(line.tempers()) && texts.add(line.text()), "known, and said once: " + line);
        }
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void wiring() throws Exception {
        String acts = source("server/RomanceActs.java");
        Check.that(acts.contains("act.stage != Stage.SCENE && act.near == null"), "no power for as long as the hands are held");
        Check.that(acts.contains("NearGame.offers(Kiss.byOrdinal(value))"), "the server takes no key it has not offered");
        Check.that(acts.contains("act.near != null && !act.told"), "a partner gone from the world leaves nobody's screen in the scene");
        Check.that(source("client/npc/KissFx.java").contains("own.parted < 0 || own.near"), "the sneak key held on after a kiss crouches nobody");
        Check.that(source("network/C2SCosy.java").contains("RomanceActs.key("), "the keys reach it");
        Check.that(source("server/SeaTalkServer.java").contains("case NEAR ->") && source("server/LongingServer.java").contains("case CLOSE -> RomanceActs.near("),
            "asked for in the talk, or by the partner");
        Check.that(source("client/dragon/UoFx.java").contains("Kiss.NEWS"), "the server's word reaches the screen");
        String fx = source("client/npc/KissFx.java");
        Check.that(fx.contains("NearFx.OVERLAY") && fx.contains("NearFx.tick("), "its own patches in place of the bars");
        Check.that(source("client/npc/GestureModel.java").contains("GestureFade.of(") && source("client/npc/SeaFighterRenderer.java").contains("GestureFade.of("),
            "townsfolk and fighters alike go over from one to the next");
    }
}
