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

import com.hexhaki.piece.beast.BeastRig;
import com.hexhaki.piece.boss.BossPose;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.ui.BossIntroView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 5.6.2: the owner's legendary bosses: their models and clips as the game plays them (boss/BossPose over the owner's GeckoLib packs:
 * every clip each boss plays there, each strike landing where its body is at that moment), their numbers (boss/BossRules: the owner's
 * "at least 1700 HP each", past Minecraft's cap), their sounds (the roars the owner's, silent until they come), their intro's timing
 * (ui/BossIntroView) and the wiring.
 */
public final class BossTests {
    private BossTests() {
    }

    public static void main(String[] args) throws Exception {
        clips();
        strikes();
        rules();
        intro();
        wiring();
        rework();
        Check.done("BossTests");
    }

    static final String[][] PLAYED = {
        {"kraken", "dive", "surface", "exposed_idle", "beak_lunge", "all_arm_slam", "defeat"},
        {"kraken_tentacle", "emerge", "idle", "slam", "hurt", "repelled"},
        {"red_dragon", "ground_idle", "walk", "fly", "glide", "bite", "fire_breath", "hover", "fast_flight", "dive", "takeoff", "landing",
            "look_left", "look_right", "look_up", "look_down"}};

    /** Every clip each boss plays is in its pack; every bone it strikes from is in its geo. */
    static void clips() {
        for (String[] row : PLAYED) {
            Map<String, ShipClips.Clip> clips = ShipClips.get(row[0]);
            BossPose pose = new BossPose(row[0]);
            for (int i = 1; i < row.length; i++) {
                Check.that(clips.containsKey(row[i]) && pose.length(row[i]) > 0.0, row[0] + ": its clip " + row[i]);
            }
            double[][] p = pose.compute(row[1], 0.3, null, 0.0, -1.0);
            for (double[] bone : p) {
                for (double v : bone) {
                    Check.that(Double.isFinite(v), row[0] + ": a finite pose");
                }
            }
        }
        Check.that(BeastRig.get("kraken_tentacle").index("arm_07") >= 0 && BeastRig.get("kraken").index("beak") >= 0
            && BeastRig.get("red_dragon").index("jaw") >= 0 && BeastRig.get("red_dragon").index("fire_socket") >= 0
            && BeastRig.get("red_dragon").index("head") >= 0 && BeastRig.get("red_dragon").index("wing_l") >= 0, "the bones it strikes from");
        // the strikes' moments within their clips; the flame's spit as long as the jaws are open
        BossPose t = new BossPose("kraken_tentacle");
        BossPose k = new BossPose("kraken");
        BossPose d = new BossPose("red_dragon");
        Check.that(com.hexhaki.piece.npc.KrakenTentacle.IMPACT < t.length("slam"), "the slam lands within its clip");
        Check.that(com.hexhaki.piece.npc.Kraken.BEAK_AT < k.length("beak_lunge") && com.hexhaki.piece.npc.Kraken.ARMS_AT < k.length("all_arm_slam"),
            "the beak and the arms within theirs");
        Check.that(com.hexhaki.piece.npc.RedDragon.BITE_AT < d.length("bite") && com.hexhaki.piece.npc.RedDragon.BREATH_TO < d.length("fire_breath"),
            "the bite and the breath within theirs");
        Check.that(com.hexhaki.piece.npc.RedDragon.BREATH_FROM < com.hexhaki.piece.npc.RedDragon.BREATH_TO, "its jaws open, then the fire pours");
        // a fade from the clip before: at its start the old pose, at its end the new
        double[][] before = copy(d.compute("ground_idle", 1.0, null, 0.0, -1.0));
        double[][] now = copy(d.compute("bite", 0.0, "ground_idle", 1.0, -1.0));
        Check.near(now[d.rig().index("jaw")][0], before[d.rig().index("jaw")][0], 1e-6, "a clip fades in from the one before");
        // the wing slap: the wings swept (the dragon's own: no clip of the pack)
        double rest = d.compute("ground_idle", 1.0, null, 0.0, -1.0)[d.rig().index("wing_l")][2];
        double swept = d.compute("ground_idle", 1.0, null, 0.0, BossPose.SLAP * 0.55)[d.rig().index("wing_l")][2];
        Check.that(Math.abs(swept - rest) > 0.5, "the wing slap sweeps the wings");
    }

    static double[][] copy(double[][] a) {
        double[][] out = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i].clone();
        }
        return out;
    }

    /** Where each strike lands, in its model frame (blocks): the slam far out and down at the sea, the beak before the Kraken, the bite at the jaws. */
    static void strikes() {
        double[] tip = at("kraken_tentacle", "slam", com.hexhaki.piece.npc.KrakenTentacle.IMPACT, "arm_07");
        double[] up = at("kraken_tentacle", "idle", 0.5, "arm_07");
        Check.that(tip[1] < up[1] - 6.0, "the slam brings its tip down from on high: " + tip[1] + " from " + up[1]);
        Check.that(Math.hypot(tip[0], tip[2]) > 6.0 && Math.hypot(tip[0], tip[2]) < 20.0, "the slam lands well out from its root: " + Math.hypot(tip[0], tip[2]));
        Check.that(tip[2] < 0.0, "the slam lands before it (its head toward -Z)");
        Check.that(tip[1] < 4.0, "the slam's tip comes down to the sea: " + tip[1]);
        double[] beak = at("kraken", "beak_lunge", com.hexhaki.piece.npc.Kraken.BEAK_AT, "beak");
        double[] beakRest = at("kraken", "exposed_idle", 0.5, "beak");
        Check.that(beak[2] < beakRest[2], "the beak lunges forward");
        double[] socket = at("red_dragon", "fire_breath", 2.0, "fire_socket");
        double[] head = at("red_dragon", "fire_breath", 2.0, "head");
        Check.that(socket[2] < head[2], "its flame pours forward from its head");
        lunge();
    }

    /**
     * 5.7.0 (the owner: "comes down, lowers its head and bites the player"): Pyrrhax's bite lunges down to its foe (its jaws close under
     * 3 blocks up, they closed at 4.7 by its clip alone; never into the ground), its feet stay where they stood, and no bone turns past
     * the deepest any of the owner's clips turns it.
     */
    static void lunge() {
        double rt = com.hexhaki.piece.npc.RedDragon.BITE_AT;
        double[] jaw = at("red_dragon", "bite", rt, "jaw");
        Check.that(jaw[1] < 3.0 && jaw[1] > 1.5, "its jaws close on its foe, not over its head: " + jaw[1]);
        // and never into the ground: its jaw's and head's lowest corners over it all through the bite
        BossPose bp = new BossPose("red_dragon");
        BeastRig br = bp.rig();
        for (double t = 0.0; t <= 1.65; t += 0.02) {
            double[][] mats = new double[br.size()][12];
            br.solve(bp.compute("bite", t, null, 0.0, -1.0), mats);
            for (String bone : new String[] {"jaw", "head"}) {
                int i = br.index(bone);
                for (int k = 0; k < 8; k++) {
                    double[] m = new double[3];
                    BeastRig.apply(mats[i], (k & 1) == 0 ? br.lo[i][0] : br.hi[i][0], (k & 2) == 0 ? br.lo[i][1] : br.hi[i][1],
                        (k & 4) == 0 ? br.lo[i][2] : br.hi[i][2], m);
                    Check.that(m[1] > 0.0, "its " + bone + " never goes into the ground at " + t + ": " + m[1]);
                }
            }
        }
        Check.that(at("red_dragon", "bite", 0.5, "jaw")[1] > 7.0, "it rears back first (its clip's own wind-up)");
        Check.that(com.hexhaki.piece.boss.BossMotion.lungeAt(0.0) == 0.0 && com.hexhaki.piece.boss.BossMotion.lungeAt(1.65) == 0.0,
            "it starts and ends as its clip does");
        for (String foot : new String[] {"foot_front_l", "foot_front_r", "foot_hind_l", "foot_hind_r"}) {
            double[] still = at("red_dragon", "bite", 0.1, foot);
            for (double t = 0.1; t < 1.65; t += 0.05) {
                double[] now = at("red_dragon", "bite", t, foot);
                Check.that(Math.abs(now[0] - still[0]) + Math.abs(now[1] - still[1]) + Math.abs(now[2] - still[2]) < 0.02,
                    foot + " stays where it stood at " + t);
            }
        }
        // the deepest each bone is turned about x in any of the owner's clips
        java.util.Map<String, double[]> range = new java.util.HashMap<>();
        double[] v = new double[3];
        for (com.hexhaki.piece.fleet.ShipClips.Clip c : com.hexhaki.piece.fleet.ShipClips.get("red_dragon").values()) {
            for (com.hexhaki.piece.fleet.ShipClips.Track track : c.tracks()) {
                double[] r = range.computeIfAbsent(track.bone() + (track.rotation() != null ? "" : "?"), b -> new double[] {0.0, 0.0});
                for (double t = 0.0; t <= c.length() && track.rotation() != null; t += 0.01) {
                    track.rotation().sample(t, v);
                    r[0] = Math.min(r[0], v[0]);
                    r[1] = Math.max(r[1], v[0]);
                }
            }
        }
        BossPose d = new BossPose("red_dragon");
        BeastRig rig = d.rig();
        for (double t = 0.0; t <= 1.65; t += 0.025) {
            double[][] p = d.compute("bite", t, null, 0.0, -1.0);
            for (int i = 0; i < rig.size(); i++) {
                double[] r = range.getOrDefault(rig.names[i], new double[] {0.0, 0.0});
                double g = -Math.toDegrees(p[i][0]);
                Check.that(g >= r[0] - 0.05 && g <= r[1] + 0.05, rig.names[i] + " within the owner's clips at " + t + ": " + g + " in " + r[0]
                    + ".." + r[1]);
            }
        }
    }

    static double[] at(String model, String clip, double seconds, String bone) {
        BossPose pose = new BossPose(model);
        BeastRig rig = pose.rig();
        double[][] mats = new double[rig.size()][12];
        rig.solve(pose.compute(clip, seconds, null, 0.0, -1.0), mats);
        int i = rig.index(bone);
        double[] c = rig.centre(i);
        double[] m = new double[3];
        BeastRig.apply(mats[i], c[0], c[1], c[2], m);
        return m;
    }

    /** The numbers: astronomical health past Minecraft's cap, toughness, the breath's cone, cannon fire on a tentacle, the chest. */
    static void rules() {
        Check.that(BossRules.TENTACLE_HEALTH >= 1700 && BossRules.KRAKEN_HEALTH >= 1700 && BossRules.DRAGON_HEALTH >= 1700,
            "the owner: \"at least 1700 HP each\"");
        Check.that(BossRules.REAL_MOST <= 1024.0, "what Minecraft keeps, within its cap");
        Check.near(BossRules.scale(1700) * BossRules.REAL_MOST, 1700, 1e-9, "a tentacle's whole health fought through");
        Check.near(BossRules.scale(500), 1.0, 1e-9, "under the cap: no divisor");
        Check.that(BossRules.toughness(1) == 1.0 && BossRules.toughness(3) == 2.0 && BossRules.toughness(50) == 4.0, "toughness by hands");
        // 5.7.0 (the owner: "each tentacle on the first phase should require 3 Canon balls ... Less damage to the main body but still
        // relevant"): three balls fell a tentacle, two never; the body loses a share of its health to each, less, still felt
        for (double most : new double[] {BossRules.TENTACLE_HEALTH, BossRules.TENTACLE_HEALTH * BossRules.toughness(4)}) {
            float ball = BossRules.cannonDamage(most, true);
            Check.that(3 * ball >= most && 2 * ball < most, "three cannonballs fell a tentacle of " + most + ", two do not");
        }
        float body = BossRules.cannonDamage(BossRules.KRAKEN_HEALTH, false);
        Check.that(body < BossRules.cannonDamage(BossRules.KRAKEN_HEALTH, true) && body >= BossRules.KRAKEN_HEALTH / 40.0
            && body <= BossRules.KRAKEN_HEALTH / 10.0, "a ball on the Kraken's body: less than on a tentacle, still felt (" + body + ")");
        Check.that(BossRules.inCone(0, 10, 0, 15, 32) && !BossRules.inCone(10, 0, 0, 15, 32) && !BossRules.inCone(0, -10, 0, 15, 32)
            && !BossRules.inCone(0, 20, 0, 15, 32), "the breath's cone: ahead, near");
        Check.that(BossRules.CHEST.size() <= 6, "the chest's stores and its scroll fit one crate");
        Check.that(BossRules.SLAM_HULL * 20 < 1.0 && BossRules.ARMS_HULL * 10 < 1.0, "a ship takes many slaps to sink (the owner)");
        Check.that(!BossRules.DRAGON.equals(BossRules.KRAKEN) && BossRules.LEGENDARY.equals("LEGENDARY"), "their names");
    }

    /** The intro: the bars slide in, the words after, both out before it ends; nothing outside it. */
    static void intro() {
        double len = BossRules.INTRO / 20.0;
        Check.that(BossIntroView.bars(-0.1, len) == 0.0 && BossIntroView.bars(len + 0.1, len) == 0.0, "nothing outside it");
        Check.that(BossIntroView.bars(BossIntroView.SLIDE, len) == 1.0 && BossIntroView.bars(len / 2, len) == 1.0, "the bars in");
        Check.that(BossIntroView.words(0.1, len) == 0.0 && BossIntroView.words(len / 2, len) == 1.0 && BossIntroView.words(len - 0.2, len) == 0.0,
            "the words after the bars, gone before them");
        double last = 0.0;
        for (double a = 0.0; a <= BossIntroView.SLIDE; a += 0.01) {
            double b = BossIntroView.bars(a, len);
            Check.that(b >= last - 1e-9, "the bars slide in smoothly");
            last = b;
        }
    }

    static void wiring() throws Exception {
        String src = "src/main/java/com/hexhaki/piece/";
        Check.that(Files.readString(Path.of(src + "server/ProgressServer.java")).contains("\"boss:\" + boss.bossId()"), "a boss beaten counts");
        Check.that(com.hexhaki.piece.quest.QuestBook.get("lt_kraken") != null && com.hexhaki.piece.quest.QuestBook.get("lt_dragon") != null,
            "their one-time quests");
        String cmd = Files.readString(Path.of(src + "server/PieceCommands.java"));
        Check.that(cmd.contains("Commands.m_82127_(\"kraken\")") && cmd.contains("Commands.m_82127_(\"dragon\")"), "/hp kraken, /hp dragon");
        String entities = Files.readString(Path.of(src + "PieceEntities.java"));
        Check.that(entities.contains("KRAKEN.get(), com.hexhaki.piece.npc.Kraken.attributes()") && entities.contains("RED_DRAGON.get()")
            && entities.contains("KRAKEN_TENTACLE.get()"), "registered, with their attributes");
        String net = Files.readString(Path.of(src + "network/PieceNetwork.java"));
        Check.that(net.contains("registerMessage(69, S2CBossIntro.class") && net.contains("registerMessage(70, S2CBossShake.class"), "their packets");
        String build = Files.readString(Path.of("build.py"));
        Check.that(!build.contains("\"red_dragon_flame\": [") && Files.readString(Path.of(src + "client/dragon/UoFx.java")).contains(
            "UoFire.breath(SINK, BOSS_AIM"), "Pyrrhax breathes the dragon fruit's own fire (the pack's flame a placeholder, left out)");
        Check.that(build.contains("HexPiece_-_Kraken_-_GeckoLib_Rotation_Fix.zip") && build.contains("HexPiece_-_Pyrrhax_Rework.zip")
            && !build.contains("HexPiece_-_Red_Dragon_-_GeckoLib_Rotation_Fix.zip")
            && build.contains("boss_assets()"), "the owner's fixed packs packed");
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String[] e : BossSounds.EVENTS) {
            Check.that(sounds.contains("\"" + e[0] + "\""), "its sound listed: " + e[0]);
        }
        // 5.8.7 (the owner's labelled sounds and themes): the roars are the owner's own files, levelled, never made up; the themes loop
        // streamed while their boss lives (client/boss/BossTheme)
        for (String[] roar : new String[][] {{"piece.kraken.roar", "boss/kraken_roar"}, {"piece.dragon.roar", "boss/pyrrhax_roar_1"},
            {"piece.dragon.roar", "boss/pyrrhax_roar_2"}, {"piece.itsu.roar", "boss/itsumade_roar"}}) {
            Check.that(sounds.contains("\"" + roar[0] + "\"") && sounds.contains("\"hexhaki:piece/" + roar[1] + "\""), "the owner's roar: " + roar[1]);
            Check.that(Files.size(Path.of("src/main/resources/assets/hexhaki/sounds/piece/" + roar[1] + ".ogg")) > 10_000, "its file: " + roar[1]);
        }
        for (String theme : new String[] {"pyrrhax", "kraken"}) {
            Check.that(sounds.matches("(?s).*\"piece\\.boss\\.theme_" + theme + "\": \\{.*?\"name\": \"hexhaki:piece/theme/" + theme
                + "\",\\s*\"stream\": true.*"), "its theme streamed: " + theme);
            Check.that(Files.size(Path.of("src/main/resources/assets/hexhaki/sounds/piece/theme/" + theme + ".ogg")) > 200_000, "its theme: " + theme);
        }
        Check.that(BossSounds.THEME_PYRRHAX.equals("piece.boss.theme_pyrrhax") && BossSounds.THEME_KRAKEN.equals("piece.boss.theme_kraken"),
            "the themes' events");
        String theme = Files.readString(Path.of(src + "client/boss/BossTheme.java"));
        Check.that(theme.contains("SoundSource.MUSIC") && theme.contains("this.f_119578_ = true") && theme.contains("Attenuation.NONE")
            && theme.contains("BossSounds.THEME_PYRRHAX") && theme.contains("BossSounds.THEME_KRAKEN"), "each boss's theme looped as music");
        Check.that(theme.contains("minecraft.m_91397_().m_120186_()"), "the game's own music held off under a theme");
        // 5.8.9: it rises from silence, which the engine allows only a sound that says so (else no theme ever played); the Kraken's
        // tentacles (bosses too, nearer than its body) play its theme; one the engine drops is asked for again
        Check.that(theme.contains("public boolean m_7784_() {\n        return true;"), "a theme may start silent (canStartSilent)");
        Check.that(theme.contains("boss instanceof Kraken || boss instanceof KrakenTentacle ? BossSounds.THEME_KRAKEN"),
            "the Kraken's tentacles play its theme");
        Check.that(theme.contains("!minecraft.m_91106_().m_120403_(playing)"), "a dropped theme asked for again");
        String pieceSounds = Files.readString(Path.of(src + "PieceSounds.java"));
        Check.that(pieceSounds.contains("com.hexhaki.piece.boss.BossSounds.EVENTS"), "their sounds registered");
    }

    /**
     * 5.8.7 (Pyrrhax's rework): its look turns its neck and head toward its mark no further than its own look clips do; its
     * paw slam, roar and breath from the air are made of its own clips (its slam's forepaws on the ground as they strike, its jaws as
     * wide as its fire breath opens them); its entrance, flight and fireballs are wired.
     */
    static void rework() throws Exception {
        BossPose d = new BossPose("red_dragon");
        BeastRig rig = d.rig();
        for (String clip : com.hexhaki.piece.boss.BossMotion.PYRRHAX_CLIPS) {
            Check.that(d.has(clip) && d.length(clip) > 0.0, "Pyrrhax: its clip " + clip);
        }
        int head = rig.index("head");
        int mouth = rig.index("fire_socket");
        // its look: with its mark to one side, above, below, its snout turns toward it, never past its look clips' own turn
        double[] rest = snout(d, "ground_idle", 1.0, 0.0, 0.0, 0.0, 0.0);
        for (double[] mark : new double[][] {{-9.0, 4.0, -14.0}, {9.0, 4.0, -14.0}, {0.0, 22.0, -14.0}, {0.0, -1.0, -12.0}}) {
            double[] looked = snout(d, "ground_idle", 1.0, mark[0], mark[1], mark[2], 1.0);
            double[] want = {mark[0] - looked[0], mark[1] - looked[1], mark[2] - looked[2]};
            double[] was = {mark[0] - rest[0], mark[1] - rest[1], mark[2] - rest[2]};
            Check.that(angle(looked, 3, want) < angle(rest, 3, was) - 0.05, "it looks toward its mark " + java.util.Arrays.toString(mark));
            // and no bone turned further than the look clips turn it (one across and one up or down at most)
            BossPose.Look look = d.looks();
            d.life.markX = mark[0];
            d.life.markY = mark[1];
            d.life.markZ = mark[2];
            d.life.look = 1.0;
            double[][] p = copy(d.compute("ground_idle", 1.0, null, 0.0, -1.0));
            d.life.look = 0.0;
            double[][] q = d.compute("ground_idle", 1.0, null, 0.0, -1.0);
            for (int i = 0; i < rig.size(); i++) {
                for (int j = 0; j < 3; j++) {
                    double most = Math.max(Math.abs(look.turn()[0][i][j]), Math.abs(look.turn()[1][i][j]))
                        + Math.max(Math.abs(look.turn()[2][i][j]), Math.abs(look.turn()[3][i][j]));
                    Check.that(Math.abs(p[i][j] - q[i][j]) <= most + 1e-9, rig.names[i] + " turned within its look clips");
                }
            }
        }
        d.life.look = 0.0;
        // its paw slam: its forepaws come down to the ground as they strike, from a spring off it
        double[] paw = at("red_dragon", "paw_slam", com.hexhaki.piece.boss.BossMotion.SLAM_HIT, "foot_front_l");
        double[] stood = at("red_dragon", "ground_idle", 1.0, "foot_front_l");
        Check.near(paw[1], stood[1], 0.35, "its forepaws on the ground as they strike");
        double raised = 0.0;
        for (double t = com.hexhaki.piece.boss.BossMotion.SLAM_SPRING - 0.2; t < com.hexhaki.piece.boss.BossMotion.SLAM_HIT; t += 0.02) {
            raised = Math.max(raised, at("red_dragon", "paw_slam", t, "foot_front_l")[1]);
        }
        Check.that(raised > stood[1] + 0.4, "its forepaws up before they come down: " + raised);
        Check.near(d.length("paw_slam"), com.hexhaki.piece.boss.BossMotion.SLAM_SPRING + com.hexhaki.piece.boss.BossMotion.LANDED
            - com.hexhaki.piece.boss.BossMotion.SLAM_FALL, 1e-9, "its slam's length");
        // its roar: its head thrown up and its jaws wide, as far as its own clips take them; back to standing at its end
        int jaw = rig.index("jaw");
        double[][] roar = copy(d.compute("roar", 1.2, null, 0.0, -1.0));
        double[][] idle = copy(d.compute("ground_idle", 1.2, null, 0.0, -1.0));
        Check.near(roar[jaw][0], d.jawWide(), 1e-6, "its jaws as wide as its fire breath opens them");
        Check.that(roar[rig.index("head")][0] > idle[rig.index("head")][0] + Math.toRadians(5.0), "its head thrown up");
        Check.that(at("red_dragon", "roar", 1.2, "fire_socket")[1] > at("red_dragon", "ground_idle", 1.2, "fire_socket")[1] + 0.5, "its jaws raised");
        double[][] end = d.compute("roar", com.hexhaki.piece.boss.BossMotion.ROAR_LENGTH, null, 0.0, -1.0);
        Check.near(end[jaw][0], d.compute("ground_idle", com.hexhaki.piece.boss.BossMotion.ROAR_LENGTH, null, 0.0, -1.0)[jaw][0], 1e-6,
            "its roar ends standing");
        // its breath from the air: its jaws open while its flame pours
        Check.near(d.compute("hover_breath", com.hexhaki.piece.boss.BossMotion.AIR_BREATH_FROM + 0.5, null, 0.0, -1.0)[jaw][0], d.jawWide(), 1e-6,
            "its jaws wide as it breathes from the air");
        Check.that(com.hexhaki.piece.boss.BossMotion.HOVER_BREATH > com.hexhaki.piece.boss.BossMotion.AIR_BREATH_FROM
            + com.hexhaki.piece.npc.RedDragon.AIR_BREATH / 20.0, "its flame pours within its breath");
        Check.that(head >= 0 && mouth >= 0, "its head and mouth");
        // wired: its entrance however it comes, its fireballs drawn, its flight
        String src = "src/main/java/com/hexhaki/piece/";
        String server = Files.readString(Path.of(src + "server/BossServer.java"));
        Check.that(server.contains("dragon.enter(") && !server.contains("y + 8.0, z + 0.5"), "it comes in from the sky, found or called");
        String fx = Files.readString(Path.of(src + "client/dragon/UoFx.java"));
        Check.that(fx.contains("case S2CUoFx.PYRE -> UoFire.fireball(") && fx.contains("shot.kind != S2CUoFx.PYRE"), "its fireballs drawn, no line behind");
        String dragon = Files.readString(Path.of(src + "npc/RedDragon.java"));
        Check.that(dragon.contains("this.play(\"takeoff\")") && dragon.contains("this.play(\"hover\")") && dragon.contains("this.shoot(level")
            && dragon.contains("this.play(\"hover_breath\")") && dragon.contains("this.quake(level)") && dragon.contains("this.roarShow()"),
            "it takes off, hovers, shoots or breathes, slams and roars");
        Check.that(com.hexhaki.piece.boss.BossRules.FIREBALL_SPEED <= 0.7 && com.hexhaki.piece.boss.BossRules.QUAKE_SHAKE >= 5.0,
            "its fireballs slow enough to dodge, its quake shaking hard");
    }

    /** Its snout's tip and way (x, y, z, then the way) in its frame, {@code clip} at {@code t}, its mark at (mx, my, mz), its look {@code look}. */
    static double[] snout(BossPose d, String clip, double t, double mx, double my, double mz, double look) {
        d.life.markX = mx;
        d.life.markY = my;
        d.life.markZ = mz;
        d.life.look = look;
        BeastRig rig = d.rig();
        double[][] mats = new double[rig.size()][12];
        rig.solve(d.compute(clip, t, null, 0.0, -1.0), mats);
        int m = rig.index("fire_socket");
        int h = rig.index("head");
        double[] tip = new double[3];
        double[] back = new double[3];
        BeastRig.apply(mats[m], rig.pivot[m][0], rig.pivot[m][1], rig.pivot[m][2], tip);
        BeastRig.apply(mats[h], rig.pivot[h][0], rig.pivot[h][1], rig.pivot[h][2], back);
        d.life.look = 0.0;
        return new double[] {tip[0], tip[1], tip[2], tip[0] - back[0], tip[1] - back[1], tip[2] - back[2]};
    }

    /** The angle between the way held at {@code a[from..from+2]} and {@code b} (radians). */
    static double angle(double[] a, int from, double[] b) {
        double la = Math.sqrt(a[from] * a[from] + a[from + 1] * a[from + 1] + a[from + 2] * a[from + 2]);
        double lb = Math.sqrt(b[0] * b[0] + b[1] * b[1] + b[2] * b[2]);
        return Math.acos(Math.max(-1.0, Math.min(1.0, (a[from] * b[0] + a[from + 1] * b[1] + a[from + 2] * b[2]) / (la * lb))));
    }
}
