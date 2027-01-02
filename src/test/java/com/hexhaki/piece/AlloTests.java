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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.allo.AlloArt;
import com.hexhaki.piece.allo.AlloBodies;
import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.allo.AlloRules;
import com.hexhaki.piece.allo.AlloScene;
import com.hexhaki.piece.allo.AlloSounds;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.server.AlloKit;
import com.hexhaki.piece.server.AlloMoves;
import com.hexhaki.piece.server.AlloServer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The Ryu Ryu no Mi, Model: Allosaurus (X Drake's): its place among the fruits (a Rare Zoan), its kit, keys and unlocks, the move list's
 * numbers, the changes between the forms, the baked models and their clips (read from the jar just built, as the game reads them)
 * with every blow on a beat inside its clip, the travelling moves' paths, its effects finite, gone at the end of their lives and
 * within the draw budget, and its wiring (the bosses' guard at every hold, the Conqueror's lightning out of every burst, the client's
 * own messages and camera).
 */
public final class AlloTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");

    private AlloTests() {
    }

    public static void main(String[] args) throws Exception {
        fruit();
        kit();
        spec();
        forms();
        models();
        beats();
        paths();
        effects();
        ways();
        sounds();
        wiring();
        Check.done("AlloTests");
    }

    /** A Rare Zoan, after the Mera fruit (every saved fruit keeps its id), with its lore, name, item and icon. */
    static void fruit() throws Exception {
        Check.that(Fruit.RYU.ordinal() == Fruit.MERA.ordinal() + 1 && Fruit.RYU.id.equals("ryu") && Fruit.RYU.display.contains("Allosaurus"),
            "the Ryu fruit after the Mera fruit, the enum's own");
        Check.that(FruitRanks.of(Fruit.RYU) == FruitRanks.Rank.RARE, "the Ryu Ryu no Mi is Rare");
        FruitLore.Lore lore = FruitLore.of("RYU");
        Check.that(lore != null && lore.kind().equals("Zoan") && lore.english().contains("Allosaurus")
            && !lore.description().matches("(?i).*\\byou(r)?\\b.*"), "its lore: a Zoan, Model: Allosaurus, never addressing the player");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("static final String[] RYU = {\"ryu\", \"Ryu Ryu no Mi, Model: Allosaurus\"") && patch.contains("MERA, RYU, ")
            && patch.contains("\"MERA\", \"RYU\", ") && patch.contains("false, false, false, true, false, true, false, false};"),
            "added to the original's fruits, not a Logia");
        Check.that(Files.readString(SRC.resolve("HexPiece.java")).contains("Fruit.RYU, com.hexhaki.piece.server.AlloKit::new"), "its kit registered");
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        Check.that(lang.contains("\"item.hexhaki.ryu_ryu_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        Check.that(Files.readString(RES.resolve("models/item/ryu_ryu_no_mi.json")).contains("hexhaki:item/ryu_ryu_no_mi"), "its item model");
        java.awt.image.BufferedImage icon = javax.imageio.ImageIO.read(RES.resolve("textures/item/ryu_ryu_no_mi.png").toFile());
        Check.that(icon != null && icon.getWidth() == 64 && icon.getHeight() == 64, "its icon, HexB1tDev's own 64 x 64 (input/fruit_icons)");
    }

    /** Z, the passive, the bites and the four moves of each form on X, C, V and B, the Ancient Beast on Z held, the ultimate on M. */
    static void kit() {
        Check.that(AlloKit.HUMAN.size() == 4 && AlloKit.HYBRID.size() == 9 && AlloKit.BEASTS.size() == 9 && AlloKit.MOVES.size() == 13,
            "the kit: the human's Z, Z held and M with the passive; each form's own four between the bites and the forms");
        String[] hybrid = {"[Z]", "[Passive]", "[LMB]", "[X]", "[C]", "[V]", "[B]", "[Z] hold", "[M]"};
        for (List<FruitMove> form : List.of(AlloKit.HYBRID, AlloKit.BEASTS)) {
            for (int i = 0; i < hybrid.length; i++) {
                Check.that(form.get(i).key().equals(hybrid[i]), "each form's keys in order: " + form.get(i).name() + " on " + hybrid[i]);
            }
        }
        Check.that(AlloKit.key(com.hexhaki.piece.server.SoruKit.N_SLOT) == -1 && AlloKit.key(com.hexhaki.piece.server.SoruKit.M_SLOT) == 5,
            "N is not the fruit's; M reads off its ability");
        Check.that(AlloKit.BEAST.key().equals("[Z] hold") && AlloKit.BEAST.name().equals("Awakening: Ancient Beast"),
            "the Ancient Beast held on Z, named as the fruit's Awakening");
        for (FruitMove move : AlloKit.MOVES) {
            Check.that(!move.key().contains("[N]"), "no move of the fruit on N: " + move.name());
        }
        for (FruitMove move : AlloKit.MOVES) {
            Check.that(move == AlloKit.BEAST || com.hexhaki.piece.progress.MoveBook.weight(move).price
                < com.hexhaki.piece.progress.MoveBook.weight(AlloKit.BEAST).price, move.name() + " costs less than the Ancient Beast");
        }
        for (FruitMove move : AlloKit.MOVES) {
            if (move.cooldown() != null) {
                Check.that(com.hexhaki.piece.progress.MoveBook.knows(move.cooldown()), "the book of moves has " + move.name());
            }
            Check.that(!move.description().matches("(?i).*\\byou(r)?\\b.*"), "in-game text never addresses the player: " + move.name());
        }
    }

    /** The move list's numbers: cooldowns, the bodies' sizes, the ultimate's length. */
    static void spec() {
        int[][] cools = {{AlloRules.GRASP_COOL, 9}, {AlloRules.WHIP_COOL, 7}, {AlloRules.ROAR_COOL, 14}, {AlloRules.CALIBUR_COOL, 18},
            {AlloRules.EXTINCTION_COOL, 90}};
        for (int[] c : cools) {
            Check.that(c[0] == c[1] * 20, "a cooldown of " + c[1] + " s");
        }
        Check.that(AlloRules.EXTINCTION_MISSED_COOL < AlloRules.EXTINCTION_COOL, "a dodged charge costs a shorter cooldown");
        int length = AlloForm.length(AlloForm.EXTINCTION);
        Check.that(length >= 200 && length <= 240 && AlloForm.length(AlloForm.EXTINCTION_BEAST) == length, "Extinction Event 10 to 12 s: "
            + length);
        Check.that(Math.abs(AlloRules.HYBRID_HEIGHT - 3.8) <= 0.2, "the hybrid about 3.8 blocks tall");
        Check.that(AlloRules.BEAST_HEIGHT > AlloRules.HYBRID_HEIGHT * 1.8 && AlloRules.eye(true) < AlloRules.BEAST_HEIGHT
            && AlloRules.eye(false) < AlloRules.HYBRID_HEIGHT, "the beast far bigger; the eyes inside each body");
        Check.that(AlloRules.ROAR_REACH_CHARGED > AlloRules.ROAR_REACH && AlloRules.BEAST_SWEEP_RADIUS > AlloRules.HYBRID_SWEEP_RADIUS
            && AlloRules.BEAST_GRASP_REACH > AlloRules.HYBRID_GRASP_REACH, "the beast's reach beyond the hybrid's, a charged roar further");
    }

    /** Z tapped and Z held between the forms; the bodies each phase gives. */
    static void forms() throws Exception {
        for (boolean open : new boolean[] {true, false}) {
            Check.that(AlloRules.form(AlloForm.HUMAN, false, open) == AlloRules.TO_HYBRID, "Z tapped from the human: the hybrid");
            Check.that(AlloRules.form(AlloForm.HYBRID, false, open) == AlloRules.TO_HUMAN, "Z tapped from the hybrid: the human");
            Check.that(AlloRules.form(AlloForm.BEAST, false, open) == AlloRules.TO_HUMAN, "Z tapped from the beast: the human");
            Check.that(AlloRules.form(AlloForm.BEAST, true, open) == AlloRules.BACK_TO_HYBRID, "Z held in the beast: back to the hybrid");
            for (int p = AlloForm.SHIFT; p <= AlloForm.EXTINCTION_BEAST; p++) {
                if (p != AlloForm.HYBRID && p != AlloForm.BEAST) {
                    Check.that(AlloRules.form(p, false, open) == AlloRules.STAY && AlloRules.form(p, true, open) == AlloRules.STAY,
                        "never in the middle of a change or a move: " + p);
                }
            }
        }
        Check.that(AlloRules.form(AlloForm.HUMAN, true, true) == AlloRules.THROUGH_TO_BEAST, "Z held from the human: straight to the beast");
        Check.that(AlloRules.form(AlloForm.HYBRID, true, true) == AlloRules.TO_BEAST, "Z held from the hybrid: the beast");
        Check.that(AlloRules.form(AlloForm.HUMAN, true, false) == AlloRules.LOCKED && AlloRules.form(AlloForm.HYBRID, true, false)
            == AlloRules.LOCKED, "Z held before the beast is unlocked: told so, nothing else");
        Check.that(AlloRules.Z_HOLD >= 8 && AlloRules.Z_HOLD <= 16, "a hold is a deliberate press, well under a second: " + AlloRules.Z_HOLD);
        String server = Files.readString(SRC.resolve("server/AlloServer.java"));
        String kit = Files.readString(SRC.resolve("server/AlloKit.java"));
        Check.that(kit.contains("AlloServer.formKey(player, kind == 0)") && server.contains("held(player);")
            && server.contains("z[1] == 0") && server.contains("s.onward = onward"), "Z down and up reach the server; a hold acts once");
        Check.that(server.contains("AlloForm.GROW") && server.indexOf("onward") < server.lastIndexOf("AlloForm.GROW"),
            "from the human, the change runs on into the beast");
        for (int p = AlloForm.SHIFT; p <= AlloForm.EXTINCTION_BEAST; p++) {
            Check.that(AlloForm.length(p) == 0 || AlloForm.next(p) != p, "a change ends in a form: " + p);
            float[] size = AlloBodies.size(p);
            Check.that(size[0] > 0.0F && size[1] > size[2], "a form's body, its eyes inside it: " + p);
        }
        Check.that(AlloBodies.size(AlloForm.HUMAN)[0] == 0.0F, "the human keeps the game's own body");
        Check.that(!AlloForm.big(AlloForm.EXTINCTION) && AlloForm.big(AlloForm.EXTINCTION_BEAST), "the ultimate keeps the body it began in");
        AlloBodies.client(7, AlloForm.BEAST);
        Check.that(AlloBodies.client(7) == AlloForm.BEAST, "a client keeps the form it is told");
        AlloBodies.client(7, AlloForm.HUMAN);
        Check.that(AlloBodies.client(7) == AlloForm.HUMAN, "and lets it go");
    }

    static DragonModel read(String file) {
        DragonModel m = AlloScene.model(file);
        Check.that(m != null, "the model is in the jar (tools/allo_bake.py): " + file);
        return m;
    }

    /** The baked forms: every clip the moves play, as long as AlloForm says; the changes as long as their phases; the stand-in's skin. */
    static void models() {
        DragonModel hybrid = read(AlloScene.HYBRID);
        DragonModel beast = read(AlloScene.BEAST);
        DragonModel shift = read(AlloScene.SHIFT);
        for (int c = 0; c < AlloForm.CLIPS.length; c++) {
            String name = AlloForm.CLIPS[c];
            int h = AlloForm.ticks(c, false);
            int b = AlloForm.ticks(c, true);
            if (h > 0) {
                Check.that(hybrid.clips.containsKey(name) && Math.abs(hybrid.clips.get(name).seconds() * 20.0 - h) <= 1.0,
                    "the hybrid's " + name + " as long as AlloForm says");
            }
            if (b > 0) {
                Check.that(beast.clips.containsKey(name) && Math.abs(beast.clips.get(name).seconds() * 20.0 - b) <= 1.0,
                    "the beast's " + name + " as long as AlloForm says");
            }
        }
        for (int p = 0; p <= AlloForm.EXTINCTION_BEAST; p++) {
            String clip = AlloForm.shiftClip(p);
            if (clip != null) {
                Check.that(shift.clips.containsKey(clip) && Math.abs(shift.clips.get(clip).seconds() * 20.0 - AlloForm.length(p)) <= 1.0,
                    "the change " + clip + " as long as its phase");
            }
        }
        boolean wide = false;
        boolean slim = false;
        for (DragonModel.Part part : shift.parts) {
            wide |= part.name.startsWith("p_skin") && part.name.endsWith("_wide");
            slim |= part.name.startsWith("p_skin") && part.name.endsWith("_slim");
        }
        Check.that(wide && slim, "the stand-in wears the player's skin with either arms");
        Check.that(hybrid.bone("bite_socket") >= 0 && beast.bone("bite_socket") >= 0, "both forms' jaws have their socket");
        DragonPose still = new DragonPose(hybrid);
        AlloForm.pose(hybrid, still, new AlloForm.Motion(), 0.0F);
        float top = 0.0F;
        for (DragonModel.Part part : hybrid.parts) {
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            still.skin(part, pos, nrm);
            for (int v = 0; v < part.vertices(); v++) {
                top = Math.max(top, pos[v * 3 + 1] * AlloForm.SCALE);
            }
        }
        Check.that(top > AlloRules.HYBRID_HEIGHT * 0.6 && top < AlloRules.HYBRID_HEIGHT * 1.3, "the hybrid stands about as tall as its body: "
            + top);
        for (DragonModel m : List.of(hybrid, beast)) {
            String form = m == hybrid ? "the hybrid" : "the beast";
            float[] neck = looked(m, 0.0F, "neck");
            float[] level = looked(m, 0.0F, "bite_socket");
            float[] down = looked(m, 30.0F, "bite_socket");
            float[] up = looked(m, -30.0F, "bite_socket");
            Check.that(level[2] < neck[2] - 0.1F, form + " faces -z in its model: its jaws ahead of its neck");
            Check.that(down[1] < level[1] - 0.05F && up[1] > level[1] + 0.05F, form + "'s head follows the look: the jaws "
                + (down[1] - level[1]) + " looking down, " + (up[1] - level[1]) + " looking up");
        }
    }

    /** A bone's place (model units) standing still with the user looking {@code down} degrees below level. */
    static float[] looked(DragonModel m, float down, String bone) {
        DragonPose pose = new DragonPose(m);
        AlloForm.Motion mo = new AlloForm.Motion();
        mo.look = down;
        AlloForm.pose(m, pose, mo, 0.0F);
        float[] o = new float[3];
        pose.origin(m.bone(bone), o);
        return o;
    }

    /** Every blow on a beat inside its clip, the ultimate's in order inside its length. */
    static void beats() {
        for (int i = 0; i < AlloForm.BITES.length; i++) {
            Check.that(AlloForm.BITES[i] > 0 && AlloForm.BITES[i] < AlloForm.ticks(AlloForm.M1_1 + i, false), "bite " + (i + 1) + " in its clip");
        }
        int[][] in = {{AlloForm.GRAB_AT, AlloForm.X_GRAB}, {AlloForm.THROW_AT, AlloForm.X_THROW}, {AlloForm.SLAM_AT, AlloForm.X_SLAM},
            {AlloForm.SWEEP_AT, AlloForm.C_SWEEP}, {AlloForm.RETURN_AT, AlloForm.C_RETURN}, {AlloForm.ROAR_AT, AlloForm.V_ROAR}};
        for (int[] b : in) {
            Check.that(b[0] > 0 && b[0] < AlloForm.ticks(b[1], false), "the hybrid's " + AlloForm.CLIPS[b[1]] + " strikes inside it");
        }
        for (int at : AlloForm.CALIBUR_AT) {
            Check.that(at < AlloForm.ticks(AlloForm.B_X_CALIBUR, false), "X Calibur's blows inside its clip");
        }
        Check.that(AlloForm.BITE_AT < AlloForm.ticks(AlloForm.X_BITE, true) && AlloForm.DOUBLE_AT[1] < AlloForm.ticks(AlloForm.C_DOUBLE, true)
            && AlloForm.TOSS_AT < AlloForm.ticks(AlloForm.B_TOSS, true), "the beast's blows inside its clips");
        Check.that(AlloForm.SHIFT_ROAR < AlloForm.length(AlloForm.SHIFT) && AlloForm.GROW_ROAR < AlloForm.length(AlloForm.GROW),
            "the changes' roars inside them");
        int[] ex = {AlloForm.EX_RISING, AlloForm.EX_CATCH, AlloForm.EX_RELEASE, AlloForm.EX_LANDING, AlloForm.EX_BEAST, AlloForm.EX_RUSHES[0],
            AlloForm.EX_RUSHES[1], AlloForm.EX_RUSHES[2], AlloForm.EX_SCOOP, AlloForm.EX_TOSS, AlloForm.EX_LEAP, AlloForm.EX_AERIAL,
            AlloForm.EX_IMPACT, AlloForm.EX_ROAR, AlloForm.EX_RETURN};
        for (int i = 1; i < ex.length; i++) {
            Check.that(ex[i] > ex[i - 1], "Extinction Event's beats in order: " + ex[i]);
        }
        Check.that(ex[ex.length - 1] < AlloForm.length(AlloForm.EXTINCTION), "and all inside it");
    }

    /** The travelling moves: X Calibur's dash forward and its turns, Extinction Event's charge reaching its foe at the rising check. */
    static void paths() {
        Check.that(AlloScene.travelTicks(AlloScene.CALIBUR) > AlloForm.CALIBUR_AT[0], "X Calibur's path through its first blow");
        double[] blow = AlloScene.path(AlloScene.CALIBUR, AlloForm.CALIBUR_AT[0]);
        Check.that(blow[0] > 2.0 && blow[0] < 8.0, "X Calibur dashes ahead into its first blow: " + blow[0]);
        for (String clip : new String[] {AlloScene.EXTINCTION, AlloScene.EXTINCTION_BEAST}) {
            Check.that(AlloScene.travelTicks(clip) >= AlloForm.EX_RISING, clip + ": its path through the charge");
            double[] p = AlloScene.path(clip, AlloForm.EX_RISING);
            Check.that(p[0] > 3.0 && Double.isFinite(p[3]), clip + ": the charge carries the body ahead: " + p[0]);
        }
        Check.that(AlloScene.path(null, 10)[0] == 0.0, "a clip that does not travel stays where it is");
        double[] foe = AlloScene.foe(AlloForm.EXTINCTION, AlloForm.EX_TOSS + 4);
        Check.that(foe != null && foe[1] > 2.0, "the foe tossed into the air after the scoop: " + (foe == null ? "none" : foe[1]));
    }

    /** One of each effect at {@code age}, the ground under them {@code h} (null: level with the feet) in the colours {@code g}. */
    static void every(FireMesh.Sink sink, double age, double[] h, int[] g) {
        AlloArt.claw(sink, 0, 2.2, 2, 0, 0, 1, 90, AlloRules.CALIBUR_CLAW, 1.0, age, 1);
        AlloArt.bite(sink, 0, 3, 2, 0, 1, AlloRules.BEAST_JAWS, age, 2);
        AlloArt.sweep(sink, 0, 0, 0, 0, 1, AlloRules.BEAST_SWEEP_RADIUS, AlloRules.TWIN_HEIGHT[0], false, false, 0x7FB238, age, 3);
        AlloArt.sweep(sink, 0, 0, 0, 0, 1, AlloRules.RETURN_REACH, 1.0, true, false, 0x7FB238, age, 4);
        AlloArt.quake(sink, 0, 0, 0, AlloRules.beastRoarRadius(1.0), 1.0, AlloRules.ROAR_SUSTAIN_CHARGED, age, 5, h, g);
        AlloArt.scar(sink, 0, 0, 2, 1.0, AlloRules.CALIBUR_SCAR, 1.0, age, 6, h, h, g);
        AlloArt.crater(sink, 0, 0, 6, AlloRules.CRATER, age, 200, 7, h, g, h, g);
        AlloArt.roar(sink, 0, 3, 2, 0, 0, 1, AlloRules.roarReach(1.0), AlloRules.ROAR_HALF, 1.0, AlloRules.ROAR_SUSTAIN_CHARGED, age, 8);
        AlloArt.howl(sink, 0, 6, 4, 0, 0, 1, 9.0, age, 9);
        AlloArt.slam(sink, 0, 0, 3, AlloRules.BEAST_SLAM_RADIUS, 0.9, age, 10, h, g);
        AlloArt.kick(sink, 0, 0, 0, 6.0, 0x7FB238, age, 12);
        AlloArt.stomp(sink, 0, 0, 0, AlloRules.STOMP, age, 13, h, g);
        AlloArt.impact(sink, 0, 1, 2, 0, 0, 1, 1.4, age, 11);
    }

    /** Every effect's geometry finite, within the draw budget, on the ground where the ground is, and nothing drawn past its life. */
    static void effects() {
        long[] count = {0};
        boolean[] finite = {true};
        double[] low = {0.0};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (int k = 0; k < 4; k++) {
                low[0] = Math.min(low[0], xyz[k * 3 + 1]);
            }
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        FireMesh.quality = 1.0;
        int most = Math.max(Math.max(QuakeArt.WAVE_SLABS, QuakeArt.BLOW_SLABS), Math.max(AlloArt.PIT_POINTS, AlloArt.SCAR_POINTS));
        double[] level = new double[most];
        int[] field = new int[most * 2];
        for (int i = 0; i < most; i++) {
            field[i * 2] = 0x7FB238;
            field[i * 2 + 1] = 0x976D4D;
        }
        long peak = 0;
        double at = 0.0;
        for (double age = 0.0; age <= 200.0; age += 0.5) {
            count[0] = 0;
            every(sink, age, level, field);
            AlloArt.bow(sink, 0, 6, 8, 0, 1, AlloRules.BOW, 1.0, age, 14);
            if (count[0] > peak) {
                peak = count[0];
                at = age;
            }
        }
        Check.that(finite[0], "every effect's geometry finite");
        // all of them at their fullest at once beside the eye: more than any fight draws, the one sorted effect pass holds 200,000
        Check.that(peak > 100 && peak < 40000, "the allosaurus's effects at once within the budget: " + peak + " quads at " + at);
        // each blow alone, whatever its age: no single one is dear
        for (int k = 0; k < 6; k++) {
            long worst = 0;
            for (double age = 0.0; age <= 60.0; age += 0.5) {
                count[0] = 0;
                switch (k) {
                    case 0 -> AlloArt.slam(sink, 0, 0, 3, AlloRules.BEAST_SLAM_RADIUS, 0.9, age, 10, level, field);
                    case 1 -> AlloArt.crater(sink, 0, 0, 6, AlloRules.CRATER, age, 200, 7, level, field, level, field);
                    case 2 -> AlloArt.quake(sink, 0, 0, 0, AlloRules.beastRoarRadius(1.0), 1.0, AlloRules.ROAR_SUSTAIN_CHARGED, age, 5, level, field);
                    case 3 -> AlloArt.scar(sink, 0, 0, 2, 1.0, AlloRules.CALIBUR_SCAR, 1.0, age, 6, level, level, field);
                    case 4 -> AlloArt.roar(sink, 0, 3, 2, 0, 0, 1, 15.0, AlloRules.ROAR_HALF, 1.0, AlloRules.ROAR_SUSTAIN_CHARGED, age, 8);
                    default -> {
                        // the charge: a foot down every few ticks, the wall of air ahead
                        for (int s = 0; s < 4; s++) {
                            AlloArt.stomp(sink, 0, 0, s * 6.0, AlloRules.STOMP, age % AlloRules.STOMP_EVERY + s * AlloRules.STOMP_EVERY, s, level, field);
                        }
                        AlloArt.bow(sink, 0, 6, 8, 0, 1, AlloRules.BOW, 1.0, age, 14);
                    }
                }
                worst = Math.max(worst, count[0]);
            }
            Check.that(worst > 20 && worst < 9000, "blow " + k + " alone within 9,000 quads: " + worst);
        }
        count[0] = 0;
        for (double age : new double[] {-1.0, 400.0}) {
            every(sink, age, level, field);
        }
        AlloArt.claw(sink, 0, 0, 0, 0, 0, 1, 40, 3, 1, AlloArt.CLAW_LIFE + 1, 1);
        AlloArt.bite(sink, 0, 0, 0, 0, 1, 1, AlloArt.BITE_LIFE + 1, 1);
        AlloArt.sweep(sink, 0, 0, 0, 0, 1, 4, 1, false, true, 0x7FB238, AlloArt.SWEEP_LIFE + 1, 1);
        AlloArt.quake(sink, 0, 0, 0, 10, 1, 20, AlloArt.quakeLife(10, 20) + 1, 1, level, field);
        AlloArt.scar(sink, 0, 0, 0, 1, 3, 1, AlloArt.SCAR_LIFE + 1, 1, level, level, field);
        AlloArt.crater(sink, 0, 0, 0, 6, 201, 200, 1, level, field, level, field);
        AlloArt.roar(sink, 0, 0, 0, 0, 0, 1, 12, 35, 1, 20, 20 + AlloArt.WAVE_LIFE + 1, 1);
        AlloArt.howl(sink, 0, 0, 0, 0, 0, 1, 9, AlloArt.HOWL_LIFE + 1, 1);
        AlloArt.slam(sink, 0, 0, 0, 3, 1.0, AlloArt.SLAM_LIFE + 1, 1, level, field);
        AlloArt.kick(sink, 0, 0, 0, 3, 0x7FB238, AlloArt.KICK_LIFE + 1, 1);
        AlloArt.stomp(sink, 0, 0, 0, 3, AlloArt.STOMP_LIFE + 1, 1, level, field);
        AlloArt.impact(sink, 0, 0, 0, 0, 0, 1, 1, AlloArt.IMPACT_LIFE + 1, 1);
        AlloArt.bow(sink, 0, 0, 0, 0, 1, 6, 0.0, 10, 1);
        Check.that(count[0] == 0, "nothing drawn before an effect begins or past its life, nor ahead of a beast that stands: " + count[0]);
        // in the air there is no ground to break: a roar let out there throws up nothing, a sweep raises no dust
        FireMesh.quality = 1.0;
        long[] with = {0};
        for (boolean ground : new boolean[] {true, false}) {
            count[0] = 0;
            AlloArt.quake(sink, 0, 0, 0, 18.0, 1.0, 20, 9.0, 5, ground ? level : new double[0], ground ? field : new int[0]);
            AlloArt.sweep(sink, 0, 0, 0, 0, 1, 9.0, 4.0, false, false, ground ? 0x7FB238 : 0, 5.0, 3);
            Check.that(count[0] > 0 && (ground || count[0] < with[0]), "in the air no ground is thrown up: " + count[0]);
            with[0] = count[0];
        }
        FireMesh.palette(FireMesh.BAND);
    }

    /** The feet of the charge, the fall, the step in and the leap: numbers the moves go by. */
    static void ways() throws Exception {
        for (boolean right : new boolean[] {true, false}) {
            double t = right ? 0.0 : AlloRules.STOMP_EVERY;
            double lowest = 100.0;
            for (int k = 0; k < 2 * AlloRules.STOMP_EVERY; k++) {
                lowest = Math.min(lowest, AlloScene.foot(AlloForm.STAMPEDE, k, right)[1]);
            }
            double[] foot = AlloScene.foot(AlloForm.STAMPEDE, t, right);
            Check.that(foot[1] <= lowest + 0.45, "the charge's " + (right ? "one" : "other") + " foot is down as the ground jumps under it: " + foot[1] + " / " + lowest);
            Check.that(Math.abs(foot[2]) > 0.8 && Math.abs(foot[2]) < 3.0, "each foot beside the body: " + foot[2]);
        }
        Check.that(AlloScene.foot(AlloForm.STAMPEDE, 0, true)[2] * AlloScene.foot(AlloForm.STAMPEDE, 0, false)[2] < 0.0, "one on either side");
        Check.that(AlloRules.falling(-1.0, true) == 0.0 && AlloRules.falling(0.4, false) < 0.0, "a body on the ground does not fall; one in the air does");
        double v = 0.0;
        double fell = 0.0;
        for (int k = 0; k < 20; k++) {
            v = AlloRules.falling(v, false);
            fell -= v;
        }
        Check.near(fell, 14.0, 2.0, "a second off a ledge falls about as far as any body does");
        for (double reach : new double[] {AlloRules.HYBRID_BITE_REACH, AlloRules.BEAST_BITE_REACH}) {
            Check.that(AlloRules.stepIn(reach * 0.5, reach) == 0.0 && AlloRules.stepIn(reach + AlloRules.BITE_STEP + 0.1, reach) == 0.0,
                "a bite steps in on nobody in reach already, nor on one too far");
            double by = AlloRules.stepIn(reach + 1.0, reach);
            Check.that(by > 1.0 && by <= AlloRules.BITE_STEP && reach + 1.0 - by <= reach, "just out of reach is stepped up to: " + by);
        }
        Check.that(AlloRules.aloft(2.0, 2.0, 3.0) && AlloRules.aloft(0.0, 1.0, 3.0), "a foe launched ahead, or overhead, is leapt at");
        Check.that(!AlloRules.aloft(2.0, 2.0, 0.5) && !AlloRules.aloft(-3.0, 3.0, 3.0), "one just hopping, or in the air behind, is not");
        // the launch of the whiplash's return goes high enough, long enough, for the grasp to take it
        double y = 0.0;
        double up = AlloRules.LAUNCH_UP;
        int aloft = 0;
        for (int k = 0; k < 60; k++) {
            y = Math.max(0.0, y + up);
            up = (up - 0.08) * 0.98;
            aloft += y > 1.2 ? 1 : 0;
        }
        Check.that(aloft > AlloForm.GRAB_AT + 8, "launched, it is in the air long enough to be taken out of it: " + aloft + " ticks");
    }

    /** Its own sounds, one a blow, and the ground broken only where there is ground. */
    static void sounds() throws Exception {
        for (String file : new String[] {"server/AlloMoves.java", "server/AlloServer.java"}) {
            String code = Files.readString(SRC.resolve(file));
            Check.that(code.contains("AlloSounds.") && !code.contains("\"piece.") && !code.contains("FightSounds"), "nothing borrowed from another fruit: " + file);
        }
        String moves = Files.readString(SRC.resolve("server/AlloMoves.java"));
        for (String[] event : AlloSounds.EVENTS) {
            String name = event[0];
            String constant = name.substring(name.lastIndexOf('.') + 1).toUpperCase(java.util.Locale.ROOT);
            Check.that(moves.contains("AlloSounds." + constant) || Files.readString(SRC.resolve("server/AlloServer.java")).contains("AlloSounds." + constant),
                "every sound of it is played: " + name);
        }
        Check.that(moves.contains("Vec3 floor = close(player, at);") && moves.contains("return floor == at || at.f_82480_ - floor.f_82480_ > 2.0 ? null : floor;"),
            "a blow in the air breaks no ground");
        Check.that(moves.contains("if (!IronFist.griefing(level)) {") && moves.contains("AlloRules.TRAMPLE"), "trees fall to the charge only where the world lets them");
        Check.that(!moves.contains("Math.min(v.f_82480_, 0.05)") && moves.contains("AlloRules.falling("), "no move holds its user up in the air");
        String art = Files.readString(SRC.resolve("allo/AlloArt.java"));
        Check.that(!art.contains("static void rocks(") && !art.contains("static void cracks("), "no loose rock flying, no lines drawn over the ground");
    }

    /** Where it plugs in: its messages, the bosses' guard, the crowd control, the Conqueror's lightning, server safety, the client. */
    static void wiring() throws Exception {
        String moves = Files.readString(SRC.resolve("server/AlloMoves.java"));
        Check.that(moves.contains("BossGuard.immovable(body)") && moves.contains("CrowdControl.allow(") && moves.contains("CrowdControl.hard("),
            "every hold asks the bosses' guard and the shared crowd control");
        Check.that(moves.contains("ConquerorAura.exploded(") && moves.contains("ItoMoves.lightning("),
            "the Conqueror's lightning with every move, out of every burst");
        Check.that(!moves.contains("AlloRules.HAKI"), "no Haki bonus of its own: server/PvpDamage counts Haki once for every fruit");
        Check.that(!moves.contains("MobEffects."), "no effect laid on a body but through the guarded helpers");
        String server = Files.readString(SRC.resolve("server/AlloServer.java"));
        Check.that(!server.contains("piece.client.") && !moves.contains("piece.client."), "the server names no client class");
        Check.that(Files.readString(SRC.resolve("server/Transformed.java")).contains("AlloServer.out(player)"), "the forms keep fruit mode");
        Check.that(AlloServer.FORM == 830 && AlloServer.FEROCITY == 831 && AlloMoves.CLIP == 832 && AlloMoves.STOMP < 850,
            "its messages within 830 to 849");
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.contains("m.kind() >= 830 && m.kind() < 850") && uo.indexOf("AlloFx.accept") < uo.indexOf("ConquerorSparksClient.accept"),
            "the fruit's messages reach its client before the Conqueror's catch-all");
        String fx = Files.readString(SRC.resolve("client/allo/AlloFx.java"));
        Check.that(fx.contains("DragonCamera.shoulder(") && fx.contains("DragonCamera.shot(") && fx.contains("CameraType.THIRD_PERSON_BACK"),
            "its forms over the shoulder in the third person, Extinction Event filmed clear of the blocks");
        Check.that(fx.contains("m_108560_()") && fx.contains("\"slim\".equals("), "the stand-in in the player's own skin and arms");
        Check.that(fx.contains("formAttack(") && fx.contains("FruitKeys.send(2, 0,") && fx.contains("f_92096_.m_90857_()")
            && fx.contains("biteAsked"), "in a form the attack button always bites, an item in hand or not, once a press");
        String mode = Files.readString(SRC.resolve("client/CombatMode.java"));
        Check.that(mode.contains("AlloFx.selfPhase() != com.hexhaki.piece.allo.AlloForm.HUMAN"), "in its forms the style tab is locked");
        String art = Files.readString(SRC.resolve("allo/AlloArt.java"));
        Check.that(!art.contains("0x000000") && !art.contains("0x16100B"), "no black ink: a hit reads through light, shock and debris");
        String build = Files.readString(Path.of("build.py"));
        Check.that(build.contains("EXPECTED_RYU_SHA256") && build.contains("allo_bake.assets()"), "the pack pinned and baked into the jar");
    }
}
