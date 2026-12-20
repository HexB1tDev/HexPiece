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
import com.hexhaki.piece.pika.SolarArt;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** The Pika Pika no Mi's visual rework (6.7.8): HexB1tDev's Light pack in the game, its moves and their logic unchanged. */
public final class PikaTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final List<String> EFFECTS = List.of("scatter", "heel", "sunburst", "echo", "strike", "pin", "transit", "cinders", "mirror",
        "cut", "bead", "corona");
    static final List<String> TEXTURES = List.of("crumbs", "needle", "flash", "gleam", "halo", "arc", "sun", "ring", "diamond");

    private PikaTests() {
    }

    public static void main(String[] args) throws Exception {
        wiring();
        resources();
        meshes();
        lifetimes();
        Check.done("PikaTests");
    }

    static boolean inJar(String name) throws Exception {
        try (InputStream in = PikaTests.class.getClassLoader().getResourceAsStream(name)) {
            return in != null;
        }
    }

    /** The client draws the new art from the same events; the server, the moves and their timing are left as they were. */
    static void wiring() throws Exception {
        String fx = Files.readString(SRC.resolve("client/pika/PikaFx.java"));
        Check.that(fx.contains("SolarPhoton.event(m, at, a, clock);"), "every Light event cues its Photon accent");
        Check.that(fx.contains("PrismPass.begin(FireMesh.quality);") && fx.contains("PrismPass.finish(buffers, pose);"),
            "the glow pass opens and closes with the Light renderer, at the client's effect quality");
        Check.that(!fx.contains("LightArt.laser(") && !fx.contains("LightArt.beam(") && !fx.contains("LightArt.burst(")
            && !fx.contains("LightArt.slash(") && !fx.contains("LightArt.trail(") && !fx.contains("LightArt.charge("),
            "every Light draw goes through the reworked art");
        Check.that(fx.contains("SolarArt.kick(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, 3.2, age, (int) s.born + step);")
            && fx.split("SolarArt\\.kick\\(", -1).length == 2, "the launching kick's blow drawn once, on its step-8 contact");
        Check.that(fx.contains("// The KICK packet already supplies the contact point. LIGHT_KICK tracks only the launch."),
            "the launch only follows the kicked body");
        Check.that(fx.contains("case PikaMoves.BEAD -> SolarArt.beadHit("), "a light bead's landing has its own flash");
        Check.that(Files.readString(SRC.resolve("client/pika/PikaClient.java")).contains("com.hexhaki.piece.pika.SolarArt.blade(")
            && Files.readString(SRC.resolve("pika/LightClone.java")).contains("com.hexhaki.piece.pika.SolarArt.blade("),
            "the new sword in the hand and on every clone");
        String moves = Files.readString(SRC.resolve("server/PikaMoves.java"));
        Check.that(!moves.contains("SolarArt") && !moves.contains("Prism") && !moves.contains("SolarPhoton"),
            "the server's moves never touch the client's art");
        Check.that(moves.contains("ConquerorAura"), "the Conqueror's lightning still thrown by the Light moves");
    }

    /** Every Photon effect and texture in the jar, the glow atlas once, the editor files left out. */
    static void resources() throws Exception {
        String photon = Files.readString(SRC.resolve("client/pika/SolarPhoton.java")) + Files.readString(SRC.resolve("client/pika/PikaFx.java"));
        for (String name : EFFECTS) {
            Check.that(photon.contains("\"" + name + "\""), "the effect " + name + " is played");
            Check.that(inJar("assets/hexpiece/fx/pika_gold/" + name + ".fx"), "pika_gold/" + name + ".fx in the jar");
        }
        for (String texture : TEXTURES) {
            Check.that(inJar("assets/hexpiece/textures/particle/pika_gold/" + texture + ".png"), "the particle texture " + texture);
        }
        Check.that(inJar("assets/hexpiece/textures/particle/radiance/aurora.png"), "the shared glow atlas");
        Check.that(!inJar("Photon-Projects/heel.fxproj") && !inJar("install.py") && !inJar("tests/check.py"),
            "the Photon projects, the installer and the pack's tests stay out of the jar");
    }

    interface Draw {
        void at(FireMesh.Sink sink, double age);
    }

    static final double[] TRAIL = {0, 1, 4, 0, 1, 3, 0, 1.1, 2, 0.1, 1.2, 1, 0.2, 1.2, 0};

    static Draw[] draws() {
        return new Draw[] {
            (f, t) -> SolarArt.laser(f, -0.35, 1.45, 0.6, 1, 1, 20, 0.25, t, 3),
            (f, t) -> SolarArt.beam(f, -0.35, 1.45, 0.6, 0, 1, 24, 1.2, t, 3),
            (f, t) -> SolarArt.charge(f, -0.35, 1.45, 0.6, t, Math.min(1, t / 40), 3),
            (f, t) -> SolarArt.burst(f, 0, 1, 16, 4, t, 3),
            (f, t) -> SolarArt.bullet(f, 0, 3, 8, 0.4, -0.6, 2, 0.5, t, 3),
            (f, t) -> SolarArt.beadHit(f, 0, 0.3, 8, 1.4, t, 3),
            (f, t) -> SolarArt.dodge(f, 0, 1, 2, 1, t, 3),
            (f, t) -> SolarArt.kick(f, 0, 1, 2, 0, 0.15, 1, 3.2, t, 3),
            (f, t) -> SolarArt.impact(f, 0, 1, 2, 1.6, t, 3),
            (f, t) -> SolarArt.reflect(f, 0, 1, 6, 0, 0, -1, 1, t, 3),
            (f, t) -> SolarArt.flare(f, 0, 1, 2, 1.6, t, 3),
            (f, t) -> SolarArt.mirror(f, 0, 1.3, 0.55, 0, 0, 1, t, 3),
            (f, t) -> SolarArt.palm(f, -0.35, 1.45, 0.6, t, 3),
            (f, t) -> SolarArt.ankle(f, 0.15, 0.15, 0.6, t, Math.min(1, t / 40), 3),
            (f, t) -> SolarArt.slash(f, 0, 1.2, 0.4, 0.3, 0.9, -0.3, 2.4, -2.2, 3.2, t),
            (f, t) -> SolarArt.wave(f, 0, 1, 4, 0, 1, 3, Math.max(0, 1 - t / 20)),
            (f, t) -> SolarArt.echo(f, 0, 1, 3, t, 1),
            (f, t) -> SolarArt.path(f, 0, 1.3, 0.5, 4, 1, 24, t, 3),
            (f, t) -> SolarArt.head(f, 0, 1, 3, 0, 0, 1, t, 3),
            (f, t) -> SolarArt.ribbon(f, TRAIL, 5, 0.8, 1),
            (f, t) -> SolarArt.trail(f, TRAIL, 5, 0.6, 1),
            (f, t) -> SolarArt.rush(f, 0, 0, 1, t, 3),
            (f, t) -> SolarArt.blade(f, 1.6, 0.12, 0.5 + 0.5 * Math.sin(t))};
    }

    /** Every draw: finite and near, drawing something over its life, within the draw budget. */
    static void meshes() {
        long[] count = {0};
        boolean[] finite = {true};
        FireMesh.Sink sink = (xyz, argb) -> {
            for (double x : xyz) {
                if (!Double.isFinite(x) || Math.abs(x) >= 80) {
                    finite[0] = false;
                }
            }
            count[0]++;
        };
        Draw[] draws = draws();
        int most = 0;
        for (int i = 0; i < draws.length; i++) {
            long before = count[0];
            for (double t = 0; t < 30; t += 0.5) {
                long n = count[0];
                draws[i].at(sink, t);
                most = Math.max(most, (int) (count[0] - n));
            }
            Check.that(count[0] > before, "draw " + i + " draws");
        }
        Check.that(finite[0], "every vertex finite and within 80 blocks");
        Check.that(most < 12000, "at most 12000 quads a draw a frame: " + most);
    }

    /** Beams, bursts and blows end: nothing is drawn after their lives. */
    static void lifetimes() {
        long[] count = {0};
        FireMesh.Sink sink = (xyz, argb) -> count[0]++;
        Draw[] ended = {
            (f, t) -> SolarArt.laser(f, -0.35, 1.45, 0.6, 1, 1, 20, 0.25, t, 3),
            (f, t) -> SolarArt.beam(f, -0.35, 1.45, 0.6, 0, 1, 24, 1.2, t, 3),
            (f, t) -> SolarArt.beadHit(f, 0, 0.3, 8, 1.4, t, 3),
            (f, t) -> SolarArt.dodge(f, 0, 1, 2, 1, t, 3),
            (f, t) -> SolarArt.kick(f, 0, 1, 2, 0, 0.15, 1, 3.2, t, 3),
            (f, t) -> SolarArt.impact(f, 0, 1, 2, 1.6, t, 3),
            (f, t) -> SolarArt.reflect(f, 0, 1, 6, 0, 0, -1, 1, t, 3),
            (f, t) -> SolarArt.echo(f, 0, 1, 3, t, 1)};
        double[] lives = {6, 12, 8.5, 9.5, 15, 9, 10, 26};
        for (int i = 0; i < ended.length; i++) {
            count[0] = 0;
            ended[i].at(sink, lives[i] + 0.01);
            ended[i].at(sink, lives[i] + 5);
            Check.that(count[0] == 0, "effect " + i + " ends after " + lives[i] + " ticks");
        }
    }
}
