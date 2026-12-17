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

import com.hexhaki.piece.beast.BeastBody;
import com.hexhaki.piece.beast.BeastKind;
import com.hexhaki.piece.beast.BeastPose;
import com.hexhaki.piece.beast.BeastRig;
import com.hexhaki.piece.beast.BeastRules;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 5.4.6: the giant sea beasts (the owner: "Delete entirely the old Lord of the coast and add this one", then "heres a bunch of new sea
 * beasts"): the four kinds and the owner's Lord rules kept, their GeckoLib bones as GeckoLib moves them (beast/BeastRig), their clips laid
 * by beast/BeastPose as the pack says (surfacing ending on surface_idle's first frame, death held, the turn leaned into), their bodies as
 * boxes nose to tail and their mouths where the jaws are (beast/BeastBody), the strikes and contacts, and the wiring (npc/SeaBeast,
 * server/SeaBeastServer, the renderer, the sounds and names; the old Lord gone).
 */
public final class BeastTests {
    private BeastTests() {
    }

    public static void main(String[] args) throws Exception {
        kinds();
        rigs();
        clips();
        bodies();
        turned();
        strikes();
        wiring();
        Check.done("BeastTests");
    }

    static void kinds() {
        Check.that(BeastKind.values().length == 4, "four sea beasts");
        BeastKind lord = BeastKind.LORD;
        // the owner (4.2.4): "only 1 spawns at a time name is hexhaki:lordofthecoast ... 750 HP and each bite deals 15 hearts ... they never
        // get stunned but can be spooked by strong conquerors haki"
        Check.that("lordofthecoast".equals(lord.id), "the Lord keeps hexhaki:lordofthecoast");
        Check.that(lord.most == 1, "one Lord at a time");
        Check.near(lord.health, 750.0, 1e-9, "the Lord's 750 HP");
        Check.near(lord.bite, 30.0, 1e-9, "the Lord's bite: 15 hearts");
        Check.that(lord.spooks(600) && !lord.spooks(599), "a strong Conqueror's Haki (600) spooks the Lord, a weaker one does not");
        // Integration.txt: sizes and contacts
        // 5.4.8 (the owner: "I want [sea beasts] to be bigger"): the pack's sizes, times BeastKind.SIZE; and slower ("way slower")
        Check.that(BeastKind.SIZE >= 1.3 && BeastKind.PACE <= 0.6, "bigger (" + BeastKind.SIZE + ") and slower (" + BeastKind.PACE + ")");
        Check.near(lord.length, 34.7 * BeastKind.SIZE, 1e-9, "the Lord is 34.7 blocks, grown");
        Check.near(BeastKind.SEA_COW.length, 23.4 * BeastKind.SIZE, 1e-9, "the Sea Cow is 23.4 blocks, grown");
        Check.near(BeastKind.SEA_LION.length, 23.4 * BeastKind.SIZE, 1e-9, "the Sea Lion is 23.4 blocks, grown");
        Check.near(BeastKind.SEA_ZEBRA.length, 24.6 * BeastKind.SIZE, 1e-9, "the Sea Zebra is 24.6 blocks, grown");
        Check.that(lord.hunt <= 0.5, "the Lord hunts at half a block a tick or less (" + lord.hunt + ")");
        for (BeastKind kind : BeastKind.values()) {
            Check.that(kind.under() > kind.boxHeight() + 2.0, kind + " roams with its back under the surface");
        }
        // 5.4.8: what it gives up when it dies: the owner's foods, fish and dishes, the Lord's twice as many
        java.util.Random dice = new java.util.Random(5);
        java.util.List<String> spoils = com.hexhaki.piece.npc.BeastSpoils.pick(false, 0, dice::nextInt);
        java.util.List<String> lords = com.hexhaki.piece.npc.BeastSpoils.pick(true, 0, n -> n - 1);
        Check.that(spoils.size() >= com.hexhaki.piece.npc.BeastSpoils.FISH + com.hexhaki.piece.npc.BeastSpoils.DISHES,
            "a beast gives up a catch: " + spoils);
        Check.that(lords.size() == 2 * (com.hexhaki.piece.npc.BeastSpoils.FISH + com.hexhaki.piece.npc.BeastSpoils.FISH_MORE
            + com.hexhaki.piece.npc.BeastSpoils.DISHES + com.hexhaki.piece.npc.BeastSpoils.DISHES_MORE), "the Lord twice: " + lords.size());
        for (String id : spoils) {
            com.hexhaki.piece.cooking.Seafood.Food f = com.hexhaki.piece.cooking.Seafood.of(id);
            Check.that(f != null && f.edible() && (f.dish() || f.sea()), "a Sea Living food, a sea cut or a dish: " + id);
        }
        Check.near(lord.biteAt, 0.83, 1e-9, "the Lord's bite lands at 0.83 s");
        Check.near(lord.lungeAt, 1.15, 1e-9, "the Lord's lunge lands at 1.15 s");
        Check.near(BeastKind.SEA_COW.specialAt, 1.33, 1e-9, "the Sea Cow's horn ram lands at 1.33 s");
        Check.near(BeastKind.SEA_LION.biteAt, 0.76, 1e-9, "the Sea Lion's bite at 0.76 s");
        Check.near(BeastKind.SEA_ZEBRA.lungeAt, 0.86, 1e-9, "the Sea Zebra's lunge at 0.86 s");
        for (BeastKind kind : BeastKind.values()) {
            Check.that(BeastKind.of(kind.id) == kind && BeastKind.of(kind.model) == kind, kind + " found by its id and model");
            Check.that(kind.health <= lord.health && kind.bite <= lord.bite, kind + " no stronger than the Lord");
            Check.that(kind.roam < kind.hunt && kind.hunt < kind.flee + 0.3, kind + " roams slower than it hunts");
            Check.that(kind.waterline() > 2.0 && kind.waterline() < kind.boxHeight(), kind + " lies in the water at the surface");
            Check.that(kind.most >= 1 && kind.weight >= 1, kind + " may come");
        }
        Check.that(BeastKind.LORD.roarer && BeastKind.SEA_LION.roarer, "the Lord and the Sea Lion roar from the surface");
        Check.that(BeastKind.SEA_COW.specialStrikes() && BeastKind.SEA_COW.ram, "the Sea Cow's horn ram strikes and throws");
        Check.that(BeastKind.SEA_ZEBRA.specialStrikes() && !BeastKind.SEA_ZEBRA.ram, "the Sea Zebra's head toss strikes and tosses");
    }

    static void rigs() {
        for (BeastKind kind : BeastKind.values()) {
            BeastRig rig = BeastRig.get(kind.model);
            Check.that(rig.size() >= 10, kind + " has its bones: " + rig.size());
            Check.that(rig.index("root") >= 0 && rig.index("chest") >= 0 && rig.index("jaw") >= 0 && rig.index(kind.head) >= 0,
                kind + " has root, chest, jaw and its head bone " + kind.head);
            for (int i = 0; i < rig.size(); i++) {
                Check.that(rig.parent[i] < i, kind + " " + rig.names[i] + ": its parent comes first");
            }
            double[] b = rig.bounds();
            Check.near(b[5] - b[2], kind.length / BeastKind.SIZE, 0.25, kind + " as long as Integration.txt measures it (" + (b[5] - b[2]) + ")");
            double[] mouth = rig.mouth();
            Check.that(mouth[2] < b[2] + kind.length / BeastKind.SIZE * 0.25, kind + " its mouth at the front (toward -Z): " + mouth[2]);
            // at rest (no pose) every bone stays where the geo puts it
            double[][] pose = new double[rig.size()][9];
            for (double[] p : pose) {
                p[6] = 1.0;
                p[7] = 1.0;
                p[8] = 1.0;
            }
            double[][] mats = new double[rig.size()][12];
            rig.solve(pose, mats);
            double[] out = new double[3];
            BeastRig.apply(mats[rig.index("jaw")], mouth[0], mouth[1], mouth[2], out);
            Check.near(out[2], mouth[2], 1e-9, kind + " at rest, nothing moves");
        }
        // GeckoLib's own: a bone turned about its pivot (x mirrored, z kept): the Lord's jaw opened 30 degrees (the clip's +x) drops its tip
        BeastRig rig = BeastRig.get("lord_of_the_coast");
        double[][] pose = rest(rig);
        int jaw = rig.index("jaw");
        pose[jaw][0] = Math.toRadians(-30.0); // the clip's rotation x 30, as BeastPose lays it (GeckoLib mirrors x)
        double[][] mats = new double[rig.size()][12];
        rig.solve(pose, mats);
        double[] tip = new double[3];
        double[] m = rig.mouth();
        BeastRig.apply(mats[jaw], m[0], m[1], m[2] - 2.0, tip);
        Check.that(tip[1] < m[1] - 0.3, "a jaw rotated +x in the clip opens downward: " + tip[1] + " under " + m[1]);
    }

    static double[][] rest(BeastRig rig) {
        double[][] pose = new double[rig.size()][9];
        for (double[] p : pose) {
            p[6] = 1.0;
            p[7] = 1.0;
            p[8] = 1.0;
        }
        return pose;
    }

    static double gap(double[][] a, double[][] b) {
        double most = 0.0;
        for (int i = 0; i < a.length; i++) {
            for (int k = 0; k < 3; k++) {
                most = Math.max(most, Math.abs(a[i][k] - b[i][k]));
                most = Math.max(most, Math.abs(a[i][k + 3] - b[i][k + 3]) / 16.0);
            }
        }
        return most;
    }

    static double[][] copy(double[][] p) {
        double[][] out = new double[p.length][];
        for (int i = 0; i < p.length; i++) {
            out[i] = p[i].clone();
        }
        return out;
    }

    static void clips() {
        for (BeastKind kind : BeastKind.values()) {
            BeastPose pose = BeastPose.of(kind);
            for (String clip : new String[] {"idle_underwater", "swim", "chase", "surface", "surface_idle", "dive", "bite", "lunge", "breach",
                "hurt", "death", "turn_left", "turn_right", kind.special}) {
                Check.that(pose.has(clip) && pose.length(clip) > 0.2, kind + " plays its " + clip);
            }
            Check.near(pose.length("surface"), kind.surface, 0.01, kind + " surfaces in Integration.txt's time");
            Check.that(kind.biteAt < pose.length("bite") && kind.lungeAt < pose.length("lunge"), kind + " its contacts within its clips");
            if (kind.specialStrikes()) {
                Check.that(kind.specialAt < pose.length(kind.special), kind + " its " + kind.special + " lands within its clip");
            }
            // "Surface ends at frame zero of surface_idle": no jump as surfacing gives way to lying at the surface
            BeastPose.State s = new BeastPose.State();
            s.mode = BeastPose.SURFACE;
            s.modeAge = kind.surface - 0.02;
            double[][] before = copy(pose.compute(s));
            s.modeAge = kind.surface + 0.02;
            double[][] after = copy(pose.compute(s));
            Check.that(gap(before, after) < 0.06, kind + " surfacing ends on surface_idle's first frame: " + gap(before, after));
            // swimming: the loops blended with no jump as the pace eases from one to the next
            s = new BeastPose.State();
            s.seconds = 3.0;
            s.pace = 0.99;
            double[][] a = copy(pose.compute(s));
            s.pace = 1.01;
            double[][] b = copy(pose.compute(s));
            Check.that(gap(a, b) < 0.05, kind + " swim and chase blend smoothly: " + gap(a, b));
            // an action fades in from the swimming (no snap at its start)
            s = new BeastPose.State();
            s.seconds = 3.0;
            s.pace = 1.0;
            double[][] swim = copy(pose.compute(s));
            s.action = 0;
            s.actionAge = 0.0;
            Check.that(gap(swim, pose.compute(s)) < 1e-9, kind + " a bite starts from its swimming pose");
            s.actionAge = kind.biteAt;
            double[][] bite = copy(pose.compute(s));
            Check.that(gap(swim, bite) > 0.05, kind + " its bite moves it");
            // death held on its last frame
            s = new BeastPose.State();
            s.deathAge = pose.length("death") + 0.5;
            double[][] dead = copy(pose.compute(s));
            s.deathAge = pose.length("death") + 3.0;
            Check.that(gap(dead, pose.compute(s)) < 1e-9, kind + " its death holds its last frame");
            // a turn leans it, more the harder it turns; none when it goes straight
            s = new BeastPose.State();
            s.seconds = 1.0;
            s.pace = 1.0;
            double[][] straight = copy(pose.compute(s));
            s.turn = 0.4;
            double[][] some = copy(pose.compute(s));
            s.turn = 1.0;
            double[][] hard = copy(pose.compute(s));
            Check.that(gap(straight, some) > 0.01 && gap(straight, hard) > gap(straight, some), kind + " leans into its turns");
            // the hurt flinch passes
            s = new BeastPose.State();
            s.seconds = 1.0;
            s.pace = 1.0;
            s.hurtAge = pose.length("hurt") + 0.01;
            Check.that(gap(straight, pose.compute(s)) < 1e-9, kind + " its flinch passes");
        }
    }

    static void bodies() {
        for (BeastKind kind : BeastKind.values()) {
            BeastPose pose = BeastPose.of(kind);
            BeastRig rig = pose.rig();
            BeastBody body = new BeastBody(rig);
            Check.that(body.bones.length >= 6, kind + " its body is boxes: " + body.bones.length);
            BeastPose.State s = new BeastPose.State();
            s.seconds = 0.5;
            s.pace = 1.0;
            double[][] mats = new double[rig.size()][12];
            rig.solve(pose.compute(s), mats);
            double[][] at = new double[body.bones.length][3];
            body.place(mats, at);
            double front = Double.MAX_VALUE;
            double back = -Double.MAX_VALUE;
            for (int k = 0; k < at.length; k++) {
                front = Math.min(front, at[k][2] - body.width[k] / 2.0);
                back = Math.max(back, at[k][2] + body.width[k] / 2.0);
                Check.that(body.width[k] <= 9.0 && body.height[k] <= 8.0, kind + " " + rig.names[body.bones[k]] + "'s box no bigger than its bone");
            }
            double[] b = rig.bounds();
            Check.that(front <= b[2] + 1.5 && back >= b[5] - 2.5, kind + " its boxes run nose to tail (the owner: \"the size of the entire "
                + "body\"): " + front + ".." + back + " of " + b[2] + ".." + b[5]);
            for (int k = 1; k < at.length; k++) {
                double gapZ = Double.MAX_VALUE;
                for (int j = 0; j < at.length; j++) {
                    if (j != k) {
                        gapZ = Math.min(gapZ, Math.abs(at[k][2] - at[j][2]) - (body.width[k] + body.width[j]) / 2.0);
                    }
                }
                Check.that(gapZ < 0.8, kind + " no gap a sword misses between " + rig.names[body.bones[k]] + " and its neighbours: " + gapZ);
            }
            // the mouth at the bite's contact: in front of the head, closed on what is there
            s.action = 0;
            s.actionAge = kind.biteAt;
            rig.solve(pose.compute(s), mats);
            double[] mouth = new double[3];
            body.mouth(mats, mouth);
            Check.that(mouth[2] < b[2] + kind.length / BeastKind.SIZE * 0.3, kind + " bites with its front: " + mouth[2]);
        }
    }

    static void turned() {
        double[] out = new double[3];
        BeastBody.world(0.0, 0.0, -10.0, 0.0, 0.0, out);
        Check.near(out[2], 10.0, 1e-9, "facing yaw 0 its head (model -Z) is toward +Z (south), as GeckoLib turns it");
        BeastBody.world(0.0, 0.0, -10.0, 90.0, 0.0, out);
        Check.near(out[0], -10.0, 1e-9, "facing yaw 90 its head is toward -X (west)");
        BeastBody.world(0.0, 0.0, -10.0, 0.0, -30.0, out);
        Check.that(out[1] > 4.9, "pitched up (Minecraft's -30) its head rises: " + out[1]);
        Check.that(BeastRules.lean(BeastRules.turn(1.0, 34.7), 34.7) > 0.99, "its hardest turn leans it fully");
        Check.that(BeastRules.turn(0.9, 34.7) < BeastRules.turn(0.9, 23.4), "the longer the body, the wider its turn");
    }

    static void strikes() {
        BeastKind lord = BeastKind.LORD;
        // 5.5.1 (the owner: "They should attack ships"): its strikes bite a ship's hull at its jaws, the ram and toss harder; through
        // FleetShip.damage only (an offline owner's ship is untouched there)
        for (BeastKind k : BeastKind.values()) {
            Check.that(BeastRules.hullBite(k, false) > 0.0F && (k.specialHit == 0.0F || BeastRules.hullBite(k, true) > 0.0F),
                k + ": its bite (and its ram or toss, if it has one: a roar is no blow) hurts a hull");
        }
        try {
            String beast = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/npc/SeaBeast.java"));
            Check.that(beast.contains("ship.damage(BeastRules.hullBite(this.kind, special), this, false)"), "a hull bitten through FleetShip.damage");
        } catch (java.io.IOException failure) {
            Check.that(false, "SeaBeast read: " + failure);
        }
        Check.that(BeastRules.strike(lord, 3.0, true, false, 0.0, 1.0, 0.5) == 0, "jaws on its prey: a bite");
        Check.that(BeastRules.strike(lord, 10.0, true, true, 3.0, 9.0, 0.5) == 2, "prey over the water: a breach");
        Check.that(BeastRules.strike(lord, 10.0, true, false, 0.0, 9.0, 0.5) == 1, "prey ahead within reach: a lunge");
        Check.that(BeastRules.strike(lord, 10.0, false, false, 0.0, 9.0, 0.5) == -1, "prey behind it: it swims round");
        Check.that(BeastRules.strike(lord, 40.0, true, false, 0.0, 39.0, 0.5) == -1, "prey far: it swims on");
        Check.that(BeastRules.strike(BeastKind.SEA_COW, 8.0, true, false, 0.0, 7.0, 0.1) == 4, "the Sea Cow rams");
        Check.that(BeastRules.strike(BeastKind.SEA_ZEBRA, 8.0, true, false, 0.0, 7.0, 0.1) == 5, "the Sea Zebra tosses its head");
        Check.that(BeastRules.strike(BeastKind.SEA_LION, 8.0, true, false, 0.0, 7.0, 0.1) == 1, "the Sea Lion's roar is no strike: it lunges");
        Check.near(BeastRules.contact(lord, 0, 1.32), 0.83, 1e-9, "the bite lands at its contact");
        Check.near(BeastRules.contact(BeastKind.SEA_COW, 4, 2.15), 1.33, 1e-9, "the horn ram lands at its contact");
        Check.that(BeastRules.contact(lord, 3, 2.0) < 0.0, "a roar lands nothing");
        Check.near(BeastRules.breach(0.5, 4.0), 4.0, 1e-9, "a breach is highest at its middle");
        Check.near(BeastRules.breach(1.0, 4.0), 0.0, 1e-9, "and back in the water at its end");
        Check.near(BeastRules.rise(1.0), 1.0, 1e-9, "surfacing ends at the surface");
        Check.that(BeastRules.display(2000, 0, 30.0, 0.1), "it rises to show itself to prey 30 blocks off");
        Check.that(!BeastRules.display(500, 0, 30.0, 0.1), "never twice within a minute");
        Check.that(!BeastRules.display(2000, 0, 5.0, 0.1), "not at prey right on it (it strikes)");
        Check.that(BeastRules.sounds().size() == 4 * BeastRules.CRIES.length, "every beast its eight sounds");
        Check.that(BeastRules.sounds().contains("piece.lord.roar") && BeastRules.sounds().contains("piece.sea_cow.bite"),
            "the Lord keeps its sounds, the new ones have theirs");
    }

    static String src(String path) throws Exception {
        return Files.readString(Path.of(path));
    }

    static void wiring() throws Exception {
        String main = "src/main/java/com/hexhaki/piece/";
        for (String gone : new String[] {"lord/LordRules.java", "lord/LordTrail.java", "npc/LordOfTheCoast.java", "npc/LordPart.java",
            "server/LordServer.java", "client/npc/LordRenderer.java"}) {
            Check.that(!Files.exists(Path.of(main + gone)), "the old Lord is gone: " + gone);
        }
        Check.that(!Files.exists(Path.of("input/lordofthecoast")) && !Files.exists(Path.of("src/main/resources/assets/hexhaki/lord")),
            "the old Lord's model and its input are gone");
        String entities = src(main + "PieceEntities.java");
        for (String id : new String[] {"LORD", "SEA_COW", "SEA_LION", "SEA_ZEBRA"}) {
            Check.that(entities.contains("RegistryObject<EntityType<com.hexhaki.piece.npc.SeaBeast>> " + id + " = beast("), id + " registered");
            Check.that(entities.contains("event.put(" + id + ".get(), com.hexhaki.piece.npc.SeaBeast.attributes("), id + " has its attributes");
        }
        String renderer = src(main + "client/npc/SeaBeastRenderer.java");
        for (BeastKind kind : BeastKind.values()) {
            Check.that(renderer.contains("new SeaBeastRenderer(c, \"" + kind.model + "\")"), kind + " drawn with its own model");
        }
        Check.that(renderer.contains("FormHurt.overlay()") && renderer.contains("FormHurt.of(beast)"), "it flashes red when hurt (4.9.2)");
        Check.that(renderer.contains("value = Dist.CLIENT"), "the renderer only on the client");
        String beast = src(main + "npc/SeaBeast.java");
        Check.that(beast.contains("placeParts();") && beast.contains("isMultipartEntity()"), "its body's boxes laid every tick");
        Check.that(beast.contains("BeastRules.contact(this.kind, this.action, length)") && beast.contains("land(level, t)"),
            "the hit lands at the clip's contact (Integration.txt: \"Trigger damage server-side at jaw contact\")");
        Check.that(beast.contains("\"drown\".equals(id)"), "it never drowns");
        Check.that(beast.contains("unstunned();"), "nothing stuns it");
        Check.that(beast.contains("void avoided(ServerLevel level)") && beast.contains("void scares(ServerLevel level, long now)"),
            "mobs avoid it, the sea's people run from it");
        for (String file : new String[] {"server/HakiFalls.java", "server/ConquerorRelease.java"}) {
            Check.that(src(main + file).contains("SeaBeastServer.immune(body)") || src(main + file).contains("BossGuard.immovable(body)"),
                file + " never stuns a sea beast (6.1.2: the bosses' guard, boss/BossGuard, covers them)");
        }
        Check.that(src(main + "server/ConquerorGust.java").contains("SeaBeastServer.awed(player, body)"), "a strong gust spooks it");
        Check.that(src(main + "server/SeaTalkServer.java").contains("SeaBeastServer.about(npc)"), "the sea's talk is afraid near one");
        Check.that(src(main + "PieceSounds.java").contains("BeastRules.sounds()"), "its sounds registered");
        String sounds = src("src/main/resources/assets/hexhaki/sounds.json");
        String lang = src("src/main/resources/assets/hexhaki/lang/en_us.json");
        for (String name : BeastRules.sounds()) {
            Check.that(sounds.contains("\"" + name + "\": {"), name + " in sounds.json");
            Check.that(lang.contains("\"subtitles.hexhaki." + name + "\""), name + " has its subtitle");
        }
        for (BeastKind kind : BeastKind.values()) {
            Check.that(lang.contains("\"entity.hexhaki." + kind.id + "\""), kind + " has its name");
        }
        // 5.6.6 (the owner's one /hp): the test spawns went with /hexpiece; the sea beasts come by the sea alone
        String commands = src(main + "server/PieceCommands.java");
        Check.that(!commands.contains("Commands.m_82127_(\"spawn\")") && !commands.contains("SeaBeastServer.summon"),
            "no sea beast summoned by a command");
    }
}
