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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gear.NikaDawn;
import com.hexhaki.piece.gear.NikaGiant;
import com.hexhaki.piece.gear.NikaGoof;
import com.hexhaki.piece.gear.StarArt;
import com.hexhaki.piece.gear.StarClock;
import com.hexhaki.piece.gomu.GomuClock;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Gear 5's kit: Star Gun (gear/StarClock, gear/StarArt, server/StarGun, client/gear/StarBend), the giant, the Haki coats and the rules. */
public final class GearFiveTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    /** Limbs of a body 1.8 high: feet, knees, hips, hands, shoulders, head (right, up, ahead of its feet). */
    static final double[][] BODY = {{0.12, 0.0, 0.0}, {-0.12, 0.4, 0.05}, {0.1, 0.75, -0.1}, {0.36, 0.8, 0.0}, {-0.36, 1.35, 0.1}, {0.0, 1.8, 0.0}, {0.2, 1.6, -0.2}};

    private GearFiveTests() {
    }

    public static void main(String[] args) throws Exception {
        star();
        bend();
        light();
        giant();
        coats();
        clips();
        wiring();
        Check.done("GearFiveTests");
    }

    /** Drawn back behind the shoulder, thrown without a break, out to where it goes, held, through, and home. */
    static void star() {
        double[] at = new double[3];
        StarClock.drawn(StarClock.WIND, at);
        Check.that(at[0] > 2.0, "the fist is drawn back well behind its shoulder: " + at[0]);
        double swell = 0.0;
        for (double t = 0.0; t <= StarClock.WIND; t += 0.25) {
            double r = StarClock.swelling(t);
            Check.that(r >= swell - 1.0E-9, "it only ever swells: " + t);
            swell = r;
        }
        Check.that(Math.abs(swell - StarClock.WOUND) < 1.0E-9, "wound up full");
        for (double reach : new double[] {1.0, 4.0, 12.0, 30.0, StarClock.RANGE}) {
            double out = StarClock.out(reach);
            Check.that(Math.abs(StarClock.fist(0.0, reach) + at[0]) < 1.0E-9, "thrown from where it was drawn back");
            Check.that(Math.abs(StarClock.fist(out, reach) - reach) < 1.0E-9, "it goes all the way: " + reach);
            double before = -at[0];
            for (double t = 0.0; t <= out; t += 0.05) {
                double far = StarClock.fist(t, reach);
                Check.that(far >= before - 0.02 && far - before < 1.0, "straight out, never a leap: " + reach + " at " + t + " " + (far - before));
                before = far;
            }
            Check.that(StarClock.turning(0.0) == 1.0 && StarClock.turning(StarClock.SNAP) == 0.0, "from pointing back to pointing ahead");
            double most = 0.0;
            for (double past : new double[] {StarClock.PAST, 0.25}) {
                Check.that(Math.abs(StarClock.gone(0.0, reach, past) - reach) < 1.0E-9, "through from where it was");
                Check.that(Math.abs(StarClock.gone(StarClock.THROUGH, reach, past) - reach - past) < 1.0E-9, "past it");
                double last = StarClock.gone(0.0, reach, past);
                for (double t = 0.0; t <= StarClock.off(reach); t += 0.05) {
                    double far = StarClock.gone(t, reach, past);
                    most = Math.max(most, Math.abs(far - last));
                    last = far;
                }
                Check.that(Math.abs(last) < 1.0, "home at the end: " + last);
            }
            Check.that(most < 1.3, "never a leap on the way back: " + reach + " " + most);
        }
        double deep = 0.0;
        for (int t = 5; t <= StarClock.BEND; t += 5) {
            double now = StarClock.pressed(t);
            Check.that(now > deep, "pressed in further and further: " + t);
            deep = now;
        }
        Check.that(deep > StarClock.DEEP * 0.9 && deep < StarClock.DEEP * 1.1, "to its whole depth: " + deep);
        Check.that(StarClock.BEND >= 40, "it takes its time (the original's held a body 17 ticks)");
    }

    /** The struck body folds round the fist and comes back to itself: its middle carried in, head and feet left behind, nothing torn. */
    static void bend() {
        double tall = 1.8;
        double at = tall * 0.64;
        for (double[] point : BODY) {
            double[] still = point.clone();
            StarClock.fold(-1.0, at, tall, still);
            Check.that(same(still, point), "nothing bends before the blow");
            double[] last = point.clone();
            for (double t = 0.0; t <= StarClock.BEND; t += 0.05) {
                double[] p = point.clone();
                StarClock.fold(t, at, tall, p);
                Check.that(finite(p) && distance(p, point) < 3.5, "the body holds together at " + t);
                Check.that(t == 0.0 || distance(p, last) < 0.25, "never a leap at " + t + ": " + distance(p, last));
                last = p;
            }
            double[] after = point.clone();
            StarClock.wobble(StarClock.WOBBLE, tall, after);
            Check.that(same(after, point), "itself again once flung");
            for (double t = 0.0; t < StarClock.WOBBLE; t += 0.05) {
                double[] p = point.clone();
                StarClock.wobble(t, tall, p);
                Check.that(finite(p) && distance(p, point) < 1.8, "drawn out, not torn, at " + t);
            }
        }
        double[] middle = {0.0, at, 0.0};
        double[] head = {0.0, 1.8, 0.0};
        double[] feet = {0.0, 0.0, 0.0};
        StarClock.fold(StarClock.BEND, at, tall, middle);
        StarClock.fold(StarClock.BEND, at, tall, head);
        StarClock.fold(StarClock.BEND, at, tall, feet);
        Check.that(middle[2] - head[2] > 0.35 && middle[2] - feet[2] > 0.8, "wrapped round the fist: head " + (middle[2] - head[2]) + " feet " + (middle[2] - feet[2]));
        for (double high : new double[] {0.4, 0.9, 3.0, 8.0}) { // whatever its size
            for (double u = 0.0; u <= 1.0; u += 0.1) {
                double[] p = {0.1 * high, high * u, 0.05 * high};
                StarClock.fold(StarClock.BEND, high * 0.64, high, p);
                Check.that(finite(p) && distance(p, new double[] {0.1 * high, high * u, 0.05 * high}) < 2.5 + high, "a body " + high + " high holds together");
            }
        }
    }

    /** Star Gun's light: there while it should be, gone when it should be, and never more than a move may cost. */
    static void light() {
        int[] quads = {0};
        FireMesh.Sink sink = new FireMesh.Sink() {
            @Override
            public void quad(double[] xyz, int[] argb) {
                for (double v : xyz) {
                    Check.that(Double.isFinite(v), "every corner somewhere");
                }
                quads[0]++;
            }
        };
        for (boolean haki : new boolean[] {false, true}) {
            int most = 0;
            for (double t = 0.0; t <= StarClock.WIND; t += 1.0) {
                quads[0] = 0;
                StarArt.gather(sink, 0.4, 1.3, -2.0, 0, 0, -1, t, StarClock.swelling(t), 1.0, haki, 5);
                most = Math.max(most, quads[0]);
            }
            Check.that(most > 0 && most < 12000, "the wind-up's light: " + most);
            most = 0;
            for (double t = 0.0; t <= StarClock.out(30.0) + 12.0; t += 0.5) {
                quads[0] = 0;
                StarArt.flight(sink, 0.4, 1.3, 0.0, 0, 0, 1, t, 30.0, haki, 5);
                most = Math.max(most, quads[0]);
            }
            Check.that(most > 0 && most < 12000, "the flight's: " + most);
            most = 0;
            for (double t = 0.0; t <= StarClock.BEND; t += 1.0) {
                quads[0] = 0;
                StarArt.press(sink, 0, 1.2, 12.0, 0, 0, 1, t, haki, 5);
                most = Math.max(most, quads[0]);
            }
            Check.that(most > 0 && most < 12000, "the press's: " + most);
            for (boolean body : new boolean[] {true, false}) {
                most = 0;
                for (double t = 0.0; t < StarArt.BURST_LIFE; t += 1.0) {
                    quads[0] = 0;
                    StarArt.burst(sink, 0, 1.2, 12.0, 0, 0, 1, t, body, haki, 5);
                    most = Math.max(most, quads[0]);
                }
                Check.that(most > 0 && most < 16000, "the burst's: " + most);
                quads[0] = 0;
                StarArt.burst(sink, 0, 1.2, 12.0, 0, 0, 1, StarArt.BURST_LIFE + 0.1, body, haki, 5);
                Check.that(quads[0] == 0, "and it is over");
            }
        }
    }

    static void giant() {
        Check.that(NikaGiant.along(0, 6.5, 0, 0, 0, 1, 0, 5.5, 8, 0.6, 1.8) > 0.0, "what stands before the giant's eye is struck");
        Check.that(NikaGiant.along(0, 6.5, 0, 0, 0, 1, 0, 5.5, -8, 0.6, 1.8) < 0.0, "what stands behind is not");
        Check.that(NikaGiant.along(0, 6.5, 0, 0, 0, 1, 0, 5.5, NikaGiant.REACH + 3.0, 0.6, 1.8) < 0.0, "nor what stands out of reach");
        double down = -Math.sin(Math.toRadians(45));
        double on = Math.cos(Math.toRadians(45));
        Check.that(NikaGiant.along(0, 6.5, 0, 0, down, on, 0, 0, 6.0, 0.6, 1.8) > 0.0, "a body on the ground, looked down at");
        Check.that(NikaGiant.SLOW >= 0.5, "the giant is far slower");
    }

    /** With Haki the arms' ends are black, without it the skin's own; the rim is drawn into the light alone. */
    static void coats() {
        int[] black = {0};
        int[] bare = {0};
        for (boolean coated : new boolean[] {false, true}) {
            black[0] = 0;
            bare[0] = 0;
            int[] rim = {0};
            for (double age = 4.0; age < 30.0; age += 1.0) {
                NikaGoof.limbs((xyz, uv, argb, nx, ny, nz) -> {
                    for (int k = 0; k < 8; k++) {
                        Check.that(uv[k] >= 0.0F && uv[k] <= 1.0F, "on the skin");
                    }
                    if (argb == 0xFFFFFFFF) {
                        bare[0]++;
                    } else {
                        black[0]++;
                    }
                }, null, 0.4, 0.9, 3.0, age, 7, false, coated, 0xFF3018);
                NikaGoof.limbs(null, new FireMesh.Sink() {
                    @Override
                    public void quad(double[] xyz, int[] argb) {
                        Check.that((argb[0] & 0xFFFFFF) == 0xFF3018, "the Ryou's own colour");
                        rim[0]++;
                    }
                }, 0.4, 0.9, 3.0, age, 7, false, coated, 0xFF3018);
            }
            Check.that(bare[0] > 0 && black[0] > 0 == coated && rim[0] > 0 == coated, "Goof Ball's fists, Haki " + coated + ": " + black[0] + " black, " + rim[0] + " rim");
        }
        Check.that(NikaDawn.BARE == 0xFFFFFF && (NikaDawn.COAT & 0xFF) < 0x20, "Dawn Whip's leg: the skin's own, or black");
    }

    static void clips() throws Exception {
        for (String name : new String[] {"nika_star_wind", "nika_star_throw", "nika_star_press", "nika_star_through"}) {
            for (String side : new String[] {"", "_left"}) {
                try (InputStream in = GearFiveTests.class.getClassLoader().getResourceAsStream("assets/hexhaki/player_animation/" + name + side + ".json")) {
                    Check.that(in != null, name + side + " is there");
                    String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    Check.that(json.contains("\"" + name + side + "\""), "under its own name");
                    for (String part : new String[] {"head", "rightLeg", "leftLeg"}) {
                        Check.that(!json.contains("\"" + part + "\""), name + side + " leaves the " + part + " to the player");
                    }
                }
            }
        }
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    /** The first person of Gear 5 keeps its hands: standing and running are clips of the body alone, and no skin is made over twice. */
    static void firstPerson() throws Exception {
        for (String clip : com.hexhaki.piece.gear.GearClips.BODY_ONLY) {
            try (InputStream in = GearFiveTests.class.getClassLoader().getResourceAsStream("assets/hexhaki/player_animation/" + clip + ".json")) {
                Check.that(in != null, clip + " is a clip of the mod's");
            }
        }
        for (String own : new String[] {"gear5_stance", "gear5_run"}) {
            Check.that(com.hexhaki.piece.gear.GearClips.BODY_ONLY.contains(own), own + " never puts the player's hands away");
        }
        Check.that(source("client/PieceHooks.java").contains("GearClips.BODY_ONLY.contains(clip)"), "the clips of the body alone leave the first person to the game");
        String hand = source("client/FirstPersonHand.java");
        Check.that(hand.contains("playerAnimator_prepForFirstPersonRender()") && source("client/haki/RyouHands.java").contains("FirstPersonHand.straight(player);"),
            "the hand in first person hangs straight, with Haki and without");
        Check.that(!source("client/gear/NikaWhipClient.java").contains("GearJacketSkin.resolve(") && source("client/haki/HakiSkin.java").contains("COPIES"),
            "the whip's arms wear the player's skin as it is drawn, never one made over twice");
        String hud = source("client/AbilityHud.java");
        String giant = hud.substring(hud.indexOf("NikaKeys.giant()"), hud.indexOf("Dawn Whip", hud.indexOf("NikaKeys.giant()")));
        Check.that(giant.contains("GearAbility.GIANT.display + \" (end)\"") && giant.contains("Gear 5 (end)"), "the giant's panel names the key it shrinks back with");
    }

    static void wiring() throws Exception {
        Check.that(GomuClock.STAR_OFF <= GomuClock.LAST && GomuClock.STAR_WIND > GomuClock.FX + 10, "Star Gun's messages reach the client");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("{\"com/hexhaki/dongun/DonGunServer\", \"start\", \"(Lnet/minecraft/server/level/ServerPlayer;)V\", \"com/hexhaki/piece/server/StarGun\", \"start\"}"),
            "Star Gun is the expansion's own");
        String star = source("server/StarGun.java");
        Check.that(star.contains("BossGuard.immovable(body)") && star.contains("Knockdowns.knocked(body, thrown)") && star.contains("ConquerorAura.exploded("),
            "a boss is never held or thrown; anyone else is knocked off their feet; the lightning breaks out of the burst");
        String able = star.substring(star.indexOf("static boolean able("), star.indexOf("// ----", star.indexOf("static boolean able(")));
        Check.that(able.contains("GearData.flag(player, \"gear5\")") && !able.contains("!GearData.flag(player, \"gear5\")") && !star.contains("GomuMoves.ready("),
            "Star Gun is Gear 5's: never asked for by the base form's rule");
        String turn = source("server/NikaAwakening.java");
        Check.that(patch.contains("\"com/hexhaki/piece/server/NikaAwakening\", \"toggle\"}") && patch.contains("\"com/hexhaki/piece/server/NikaAwakening\", \"settle\"}")
            && turn.contains("animate(player, \"nika_turn\"") && !turn.contains("gear5_awaken")
            && !Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/gear5_awaken.json")), "Gear 5 takes hold in one burst, never the old change");
        Check.that(patch.contains("\"lethalLastStand\"") && patch.contains("PiecePatch::noLastStand"), "no last stand: a death is a death");
        Check.that(patch.contains("RemoteGearStates\", 3}") && patch.contains("RemoteHakiStates\", 2}") && source("client/PlayClock.java").contains("m_91104_()"),
            "nothing is forgotten while the game is paused");
        String rules = source("server/NikaRules.java");
        Check.that(rules.contains("!StarGun.busy(player)") && rules.contains("GiantRules"), "one move at a time, and none but its own for the giant");
        Check.that(source("server/SwordServer.java").contains("NikaRules.alone(") && source("server/CombatActions.java").contains("NikaRules.alone("),
            "no sword and no style in Gear 5");
        Check.that(source("mixin/client/RubberBodyMixin.java").contains("StarBend.open(body, pose, partial)"), "the struck body is drawn bent");
        String world = source("client/gear/RubberWorldDraw.java");
        Check.that(world.contains("public static boolean play(S2CGearFx message)") && patch.contains("\"play\", \"(Lcom/hexhaki/network/msg/S2CGearFx;)Z\""),
            "Rubber World without its white ring");
        String jump = source("server/NikaJump.java");
        firstPerson();
        Check.that(jump.contains("!RubberJump.ripples(peak, y)") && !jump.contains("HOP") && !source("client/gear/NikaJumpClient.java").contains("false, size(player)"),
            "no jump ripples the ground by itself");
    }

    static boolean same(double[] a, double[] b) {
        return distance(a, b) < 1.0E-9;
    }

    static boolean finite(double[] p) {
        return Double.isFinite(p[0]) && Double.isFinite(p[1]) && Double.isFinite(p[2]);
    }

    static double distance(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }
}
