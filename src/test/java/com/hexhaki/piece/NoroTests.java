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
import com.hexhaki.piece.noro.NoroMirror;
import com.hexhaki.piece.noro.NoroSounds;
import com.hexhaki.piece.noro.PhotonArt;
import com.hexhaki.piece.server.NoroKit;
import com.hexhaki.piece.server.NoroMoves;
import com.hexhaki.piece.server.NoroSlow;
import com.hexhaki.piece.style.HandMoves;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Noro Noro no Mi: its nine clips (nobody stooping, no leg or head keyed, a hand move each, their moments the server's own), its twelve
 * sounds, X and V pressed again (the mirror sent off, the field called back) asked before the rests, Time's Up reaching the nearest first and
 * its bursts feeding the next, the mirror's geometry, and its photons finite, within their reach, light and gone when they are over.
 */
public final class NoroTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final List<String> CLIPS = List.of("noro_photon", "noro_beam", "noro_spread", "noro_end", "noro_mirror", "noro_send", "noro_snap",
        "noro_field", "noro_fold");

    private NoroTests() {
    }

    public static void main(String[] args) throws Exception {
        clips();
        sounds();
        again();
        timesUp();
        mirror();
        kinds();
        meshes();
        Check.done("NoroTests");
    }

    static String read(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    /** Its own clips: played by the moves, upright, the first-person hand moving with each. */
    static void clips() throws Exception {
        Clips.upright("noro_", 9);
        String moves = read("server/NoroMoves.java");
        Matcher played = Pattern.compile("animate\\(player, \"(\\w+)\"\\)").matcher(moves);
        int n = 0;
        while (played.find()) {
            n++;
            Check.that(CLIPS.contains(played.group(1)), "a clip of its own: " + played.group(1));
        }
        Check.that(n >= 9, "every move plays one: " + n);
        for (String clip : CLIPS) {
            Check.that(moves.contains("\"" + clip + "\""), clip + " is played");
            Check.that(HandMoves.moves(clip), "the first-person hand moves with " + clip);
            Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json")), clip + " in the jar");
        }
    }

    static void sounds() throws Exception {
        Check.that(NoroSounds.EVENTS.length == 12, "twelve sounds");
        Check.that(read("PieceSounds.java").contains("com.hexhaki.piece.noro.NoroSounds.EVENTS"), "registered");
        String heard = read("server/NoroMoves.java") + read("server/NoroSlow.java") + read("client/noro/NoroFx.java");
        for (String name : new String[] {"PHOTON", "BEAM", "SPREAD", "SLOW", "STORE", "RELEASE", "MIRROR", "STRIKE", "SHATTER", "FIELD", "FOLD", "SNAP"}) {
            Check.that(heard.contains("NoroSounds." + name), "played: " + name);
        }
        String fx = read("client/noro/NoroFx.java");
        Check.that(fx.contains("LoopSound.play(NoroSounds.BEAM,") && fx.contains("LoopSound.play(NoroSounds.SPREAD,"), "the beam and the wave heard for as long as they pour");
        Check.that(Arrays.stream(NoroSounds.EVENTS).allMatch(e -> e[0].startsWith("piece.noro.") && e.length > 1), "each with clips of its own");
    }

    /** X and V pressed again: before the rests refuse the key, never at once, and only what still stands. */
    static void again() throws Exception {
        String moves = read("server/NoroMoves.java");
        Check.that(moves.contains("|| again(player, s, slot, now)) {\n            return;"), "asked before the move itself, and so before its rest");
        Check.that(NoroMoves.MIRROR_READY == 6 && NoroMoves.FIELD_READY == 14, "neither within the press that made it");
        Check.that(moves.contains("s.mirror != null && !s.mirror.sent") && moves.contains("s.field != null && s.field.fold < 0"), "each once");
        Check.that(NoroMoves.FIELD_FOLD == (int) PhotonArt.FOLD, "the field falls in as long as it is drawn falling in");
        Check.that(moves.contains("LIVE.add(field)") && moves.contains("if (s != null && s.field == this) {\n                    s.field = null;"), "a field over is forgotten");
        Check.that(moves.contains("boolean wall = fly(m, now);\n                if (wall || now >= m.until) {\n                    broken(m, wall);"), "a mirror sent off breaks at a wall or at its flight's end");
        Check.that(moves.contains("body.m_6478_(net.minecraft.world.entity.MoverType.SELF,"), "whoever is drawn in is moved as they walk: never through a wall");
        Check.that(moves.split("BossGuard\\.immovable\\(", -1).length >= 2, "a boss is never drawn in");
        for (var move : NoroKit.MOVES) {
            Check.that(!move.description().matches("(?i).*\\bai\\b.*") && move.description().length() > 20, move.name() + ": described");
        }
    }

    /** Time's Up: the shell of light goes from the nearest to the farthest, and a burst's share reaches as far as it is drawn, no farther. */
    static void timesUp() throws Exception {
        int last = 0;
        for (double away = 0; away < 80; away += 1.5) {
            int when = NoroSlow.when(away);
            Check.that(when >= 1 && when >= last && when <= 16, "Time's Up reaches " + away + " blocks at " + when);
            last = when;
        }
        Check.that(NoroSlow.when(3) < NoroSlow.when(12), "the nearest first");
        for (double size = 0.25; size <= 1.0; size += 0.25) {
            Check.that(NoroSlow.shockReach(size) <= PhotonArt.releaseReach(size) + 0.01, "a burst strikes no farther than it is drawn: " + NoroSlow.shockReach(size) + " of "
                + PhotonArt.releaseReach(size));
        }
        String slow = read("server/NoroSlow.java");
        Check.that(slow.contains("boolean held = slowed(near);") && slow.contains("if (!held && "), "whoever is slowed holds a burst's share back and is not thrown by it");
        Check.that(slow.contains("if (SLOWED.get(s.body.m_19879_()) == s) {\n                    end(s, true);"), "one already over is not ended twice");
        Check.that(slow.indexOf("releasing = false;\n        }\n        body.m_20334_") > 0 && slow.indexOf("shock(user, body, middle") > slow.indexOf("releasing = false;"),
            "a burst's share is a blow of its own: held back by the slowed");
    }

    /** The mirror: met where it stands, missed past its edge, a way turned back as a mirror does. */
    static void mirror() {
        NoroMirror m = new NoroMirror(0, 0, 5, 0, 0, -1);
        double t = m.hit(0, 0, 0, 0, 0, 1, 20);
        Check.that(Math.abs(t - 5) < 1.0E-9, "the mirror is met where it stands (" + t + ")");
        Check.that(m.hit(3, 0, 0, 0, 0, 1, 20) < 0, "a way past the mirror's edge misses it");
        double[] d = {0.3, 0, 0.95};
        m.reflect(d);
        Check.that(Math.abs(d[2] + 0.95) < 1.0E-9 && Math.abs(d[0] - 0.3) < 1.0E-9, "the mirror turns a way back as a mirror does");
    }

    /** What the server tells and what the client draws of it. */
    static void kinds() throws Exception {
        String fx = read("client/noro/NoroFx.java");
        for (String kind : new String[] {"SHOT", "POP", "BEAM_ON", "BEAM_OFF", "SLOW", "UNSLOW", "STORE", "RELEASE", "MIRROR", "MIRROR_OFF", "MIRROR_SENT", "FIELD",
            "FOLD", "REFLECT", "SNAP", "CONE_ON", "CONE_OFF"}) {
            Check.that(Pattern.compile("NoroMoves\\." + kind + "\\b").matcher(fx).find(), "the client knows " + kind);
        }
        Check.that(NoroMoves.FOLD < 200 && NoroMoves.SHOT == 180 && read("client/dragon/UoFx.java").contains("m.kind() >= 180 && m.kind() < 200"), "its kinds routed to it");
        for (String table : new String[] {"SHOTS", "BEAMS", "CONES", "SLOWED", "MIRRORS", "DOMES", "SPOTS"}) {
            Check.that(fx.substring(fx.indexOf("static void clear()")).contains(table + ".clear()"), table + " emptied on leaving a world");
        }
    }

    private static long quads;
    private static double farthest;
    private static boolean finite;
    private static final FireMesh.Sink COUNT = (xyz, argb) -> {
        quads++;
        for (int k = 0; k < 4; k++) {
            finite &= Double.isFinite(xyz[k * 3]) && Double.isFinite(xyz[k * 3 + 1]) && Double.isFinite(xyz[k * 3 + 2]);
            farthest = Math.max(farthest, Math.hypot(xyz[k * 3], xyz[k * 3 + 2] - 14.0));
        }
    };

    interface Shown {
        void at(double t);
    }

    /** One effect over its life, seen from 14 blocks off: finite, within {@code reach} of its middle, at most {@code most} pieces a frame. */
    private static void whole(String name, double life, boolean ends, double reach, int most, Shown one) {
        quads = 0;
        farthest = 0;
        finite = true;
        long top = 0;
        for (double t = 0.0; t < life; t += 0.7) {
            long before = quads;
            one.at(t);
            top = Math.max(top, quads - before);
        }
        Check.that(quads > 0 && finite, name + ": drawn, every corner finite");
        Check.that(farthest <= reach, name + ": within its reach: " + farthest);
        Check.that(top <= most, name + ": at most " + most + " pieces a frame: " + top);
        if (ends) {
            long before = quads;
            one.at(life + 0.01);
            Check.that(quads == before, name + ": gone when it is over");
        }
    }

    static void meshes() {
        FireMesh.quality = 1.0;
        double z = 14.0;
        NoroMirror g = new NoroMirror(0, 0, z, 0, 0, -1);
        whole("a burst flying", 20, false, 5, 700, t -> PhotonArt.shot(COUNT, 0, 0, z, 1, 0, 0, t * 1.8, t, 5));
        whole("its end", PhotonArt.POP_LIFE, true, 3, 500, t -> PhotonArt.pop(COUNT, 0, 0, z, t, true, 5));
        whole("the beam", 60, false, NoroMoves.BEAM_RANGE + 1, 2600, t -> PhotonArt.beam(COUNT, 0, 0, z, NoroMoves.BEAM_RANGE, 0, z, 0, false, t, 5));
        whole("the beam from its user's own eyes", 60, false, 34, 3000, t -> PhotonArt.beam(COUNT, 0, -0.35, 0.7, 0, -0.35, 30, 0, true, t, 5));
        whole("Noroma Spread", NoroMoves.CONE_MOST, false, NoroMoves.CONE_RANGE * 1.25, 3200,
            t -> PhotonArt.spread(COUNT, 0, 0, z, 1, 0, 0, NoroMoves.CONE_RANGE, NoroMoves.CONE_DEGREES, 1, false, t, 5));
        whole("the mirror", NoroMoves.MIRROR_LIFE, false, 3.5, 900, t -> PhotonArt.mirror(COUNT, 0, 0, z, g, t, NoroMoves.MIRROR_LIFE, -1, 5));
        whole("the mirror sent off", NoroMoves.MIRROR_FLIGHT, false, 5, 1100, t -> PhotonArt.mirror(COUNT, 0, 0, z, g, 30 + t, 100, t, 5));
        whole("a strike on it", PhotonArt.STRIKE_LIFE, true, 3.5, 400, t -> PhotonArt.strike(COUNT, 0, 0, z, 0, 0, -1, t, 5));
        whole("the mirror broken", PhotonArt.SHATTER_LIFE, true, 7, 700, t -> PhotonArt.shatter(COUNT, 0, 0, z, g, false, t, 5));
        for (double size : new double[] {0.35, 0.7, 1.0}) {
            whole("the held blows landing, " + size, PhotonArt.releaseLife(size), true, PhotonArt.releaseReach(size) * 2.2, 5200, t -> PhotonArt.release(COUNT, 0, 0, z, size, t, 5));
        }
        whole("the Slow Field", NoroMoves.FIELD_LIFE, false, NoroMoves.FIELD_RADIUS * 1.6, 2600,
            t -> PhotonArt.field(COUNT, 0, -1.6, z, NoroMoves.FIELD_RADIUS, t, NoroMoves.FIELD_LIFE, -1, 5));
        whole("the Slow Field called back", PhotonArt.FOLD, true, NoroMoves.FIELD_RADIUS * 1.6, 3200,
            t -> PhotonArt.field(COUNT, 0, -1.6, z, NoroMoves.FIELD_RADIUS, 40 + t, NoroMoves.FIELD_LIFE, t, 5));
        whole("Time's Up", PhotonArt.SNAP_LIFE, true, PhotonArt.SNAP_REACH + 1, 1600, t -> PhotonArt.snap(COUNT, 0, 0, z, 0, 1, false, t, 5));
        // twenty slowed bodies, each holding six blows back
        whole("twenty slowed bodies", 40, false, 11, 7500, t -> {
            for (int b = 0; b < 20; b++) {
                PhotonArt.slowed(COUNT, -10 + b, -1.6, z, 0.6, 1.8, 1 - t / 600, t, b);
                for (int i = 0; i < 6; i++) {
                    PhotonArt.held(COUNT, -10 + b, -1.6, z, 0, -1, i, 6, 0.6, 1.8, 20 + t, t);
                }
            }
        });
    }
}
