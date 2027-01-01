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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.Check;
import com.hexhaki.piece.duo.DuoCues;
import com.hexhaki.piece.duo.DuoMove;
import com.hexhaki.piece.fleet.DecorCues.Cue;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.Kiss;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What love sounds like (cosy/LoveSounds): every sound there, soft, on the tick it belongs to, never a clatter of them. */
public final class LoveSoundsTests {
    private static final Set<String> HEARD = new HashSet<>();
    private static int cues;

    private LoveSoundsTests() {
    }

    public static void main(String[] args) throws Exception {
        listed();
        takes();
        kisses();
        abed();
        arms();
        tunes();
        for (String name : LoveSounds.ALL) {
            Check.that(HEARD.contains(name) || name.equals(LoveSounds.COVERS) || name.equals(LoveSounds.COO), name + " is heard somewhere");
        }
        System.out.println("LoveSoundsTests: " + cues + " cues, all well");
    }

    /** One sound: the mod's own, soft, in a pitch the game can play, in a man's voice too. */
    private static int sound(Cue cue, String of) {
        if (cue == null) {
            return 0;
        }
        cues++;
        Check.that(cue.loud() > 0.1F && cue.loud() <= (List.of(LoveSounds.SHOVE, LoveSounds.SLAP).contains(cue.sound()) ? 0.9F : 0.55F), of + ": soft: " + cue);
        Check.that(cue.pitch() >= 0.5F && cue.pitch() <= 2.0F, of + ": a pitch the game can play: " + cue);
        if (cue.sound().startsWith("piece.")) {
            Check.that(List.of(LoveSounds.ALL).contains(cue.sound()), of + ": one of its own: " + cue);
            HEARD.add(cue.sound());
        }
        Cue his = LoveSounds.voiced(cue, false);
        Check.that(his.pitch() <= cue.pitch() && his.pitch() >= 0.5F && LoveSounds.voiced(cue, true) == cue, of + ": in a man's voice, too: " + his);
        Check.that(his.sound().equals(cue.sound().equals(LoveSounds.GIGGLE) ? LoveSounds.CHUCKLE : cue.sound()) && his.tick() == cue.tick()
            && his.loud() == cue.loud(), of + ": a man chuckles, as softly and on the same tick: " + his);
        if (his.sound().equals(LoveSounds.CHUCKLE)) {
            HEARD.add(LoveSounds.CHUCKLE);
        }
        return 1;
    }

    /** Lips, laughs and babies have takes of their own, never the same one alone, each short enough for its moment. */
    private static void takes() throws Exception {
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String[] of : new String[][] {{LoveSounds.LIPS, "lips"}, {LoveSounds.SMACK, "smack"}, {LoveSounds.GIGGLE, "giggle"}, {LoveSounds.CHUCKLE, "chuckle"},
            {LoveSounds.COO, "coo"}, {LoveSounds.LAUGH, "laugh"}}) {
            int from = sounds.indexOf("\"" + of[0] + "\": {");
            String entry = sounds.substring(from, sounds.indexOf("]", from));
            int takes = 0;
            for (int n = 1; entry.contains("\"hexhaki:piece/love/" + of[1] + "_" + n + "\""); n++, takes++) {
                Path file = Path.of("src/main/resources/assets/hexhaki/sounds/piece/love/" + of[1] + "_" + n + ".ogg");
                Check.that(Files.size(file) > 3_000 && Files.size(file) < 40_000, "its take: " + file);
            }
            Check.that(takes >= 3 && !entry.contains("minecraft:"), of[0] + ": takes of its own: " + takes);
        }
    }

    /** Every event has its sounds and its words. */
    private static void listed() throws Exception {
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String words = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String name : LoveSounds.ALL) {
            Check.that(sounds.contains("\"" + name + "\": {"), name + " in sounds.json");
            Check.that(words.contains("\"subtitles.hexhaki." + name + "\""), name + " has its words");
        }
    }

    private static void kisses() {
        for (Kiss kiss : Kiss.values()) {
            List<Cue> all = LoveSounds.of(kiss);
            int last = -1;
            for (Cue cue : all) {
                sound(cue, kiss.name());
                Check.that(cue.tick() >= last && cue.tick() < kiss.ticks(), kiss + ": in order, within it: " + all);
                last = cue.tick();
            }
            Check.that(all.isEmpty() == (kiss == Kiss.HOLD || kiss == Kiss.LETGO), kiss + ": something to hear of it");
            boolean lips = List.of(Kiss.LIPS, Kiss.CHEEK, Kiss.BROW, Kiss.HAND, Kiss.DIP, Kiss.LIFT).contains(kiss);
            Check.that(lips == all.stream().anyMatch(cue -> cue.sound().equals(LoveSounds.LIPS) && cue.tick() == kiss.touch), kiss + ": lips are heard as they meet");
            Check.that((lips && kiss != Kiss.LIPS) == all.stream().anyMatch(cue -> cue.sound().equals(LoveSounds.SMACK) && cue.tick() == kiss.apart), kiss + ": and as they part");
            Check.that(kiss == Kiss.LIPS || LoveSounds.again(kiss, 60) == null, kiss + ": only a kiss that is held goes on");
        }
        sound(LoveSounds.parted(), "parted");
        int close = 0;
        int before = -100;
        for (int t = 0; t < 400; t++) {
            Cue cue = LoveSounds.again(Kiss.LIPS, t);
            if (cue != null) {
                sound(cue, "a long kiss");
                Check.that(t > Kiss.LIPS.touch, "nothing goes on before it began");
                close += t - before < 4 ? 1 : 0;
                before = t;
            }
        }
        Check.that(close == 0 && before > 360, "a long kiss is heard to its end, a sound at a time: " + close + " " + before);
        for (DuoMove move : DuoMove.values()) {
            DuoCues.of(move).stream().filter(cue -> cue.sound().startsWith("piece.")).forEach(cue -> sound(cue, move.name()));
            for (int t = 0; t < 200; t++) {
                Cue on = DuoCues.again(move, t);
                sound(on == null || !on.sound().startsWith("piece.") ? null : on, move.name());
            }
            Check.that((DuoCues.let(move) != null) == (move == DuoMove.KISS), move + ": only a kiss ends in a sound");
        }
    }

    private static void abed() {
        for (CosyScene.Act act : CosyScene.Act.values()) {
            int heard = 0;
            for (int t = 0; t < (act.most > 0 ? act.most : 300); t++) {
                heard += sound(LoveSounds.abed(act, t), act.name());
            }
            Check.that(heard > 0 == (act != CosyScene.Act.NONE), act + ": something to hear of it: " + heard);
            Check.that(LoveSounds.let(act, 4) == null, act + ": a kiss let go before the lips met is silent");
        }
        sound(LoveSounds.let(CosyScene.Act.KISS, 40), "let go");
        List<Float> lullaby = new ArrayList<>();
        for (int t = 0; t < CosyScene.Act.HUM.most; t++) {
            Cue note = LoveSounds.abed(CosyScene.Act.HUM, t);
            if (note != null) {
                Check.that(note.sound().equals(LoveSounds.HUM), "a lullaby is hummed");
                lullaby.add(note.pitch());
            }
        }
        Check.that(lullaby.size() >= 24 && lullaby.get(0).equals(lullaby.get(lullaby.size() - 1)), "a whole lullaby, ending where it began: " + lullaby.size() + " notes");
    }

    private static void arms() {
        for (boolean little : new boolean[] {false, true}) {
            int up = 0;
            int kiss = 0;
            int down = 0;
            for (int t = 0; t < 200; t++) {
                up += sound(LoveSounds.carried(little, t, -1, -1), "up");
                kiss += t > CarryScene.KISS ? 0 : sound(LoveSounds.carried(little, 100, -1, t), "a kiss");
                down += t > 20 ? 0 : sound(LoveSounds.carried(little, 100, t, -1), "down");
            }
            Check.that(up >= 1 && up <= 2 && kiss == 2 && down == 1, "up, a kiss, down: " + up + " " + kiss + " " + down);
        }
    }

    private static void tunes() {
        for (LoveSounds.Tune tune : LoveSounds.Tune.values()) {
            List<Cue> all = tune.cues();
            all.forEach(cue -> sound(cue, tune.name()));
            Check.that(all.size() >= 2 && all.get(0).tick() == 0 && all.get(all.size() - 1).tick() <= 20, tune + ": a moment long");
        }
        for (Dialogue.Mood mood : Dialogue.Mood.values()) {
            Check.that((LoveSounds.mood(mood) == null) == (mood == Dialogue.Mood.CALM), mood + ": a tune of its own");
        }
    }
}
