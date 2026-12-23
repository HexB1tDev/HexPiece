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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.Dodge;
import com.hexhaki.piece.haki.DodgeArt;
import com.hexhaki.piece.haki.DodgeRules;

/**
 * Visual Haki's dodges (haki/Dodge, haki/DodgeArt) in FxPreview: {@code |vdodge:tick:NAME[:x[:y]]} a dodge {@code tick} ticks in, its body on
 * its way from the middle toward where it goes (a shot's: the shot passing {@code x} to its right at the height {@code y}).
 */
public final class DodgeShots {
    private DodgeShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].equals("vdodge")) {
            return false;
        }
        double t = Double.parseDouble(move[1]);
        Dodge d = Dodge.valueOf(move[2]);
        double x = 0;
        double y = 0;
        double z = 0;
        if (d.part()) {
            double px = move.length > 3 ? Double.parseDouble(move[3]) : 0.0;
            double py = move.length > 4 ? Double.parseDouble(move[4]) : 1.6;
            // facing +z, their right is -x; the shot flies at them, toward -z
            DodgeArt.passed(sink, -px - eye[0], py - eye[1], -eye[2], 180.0, t);
        } else {
            double[] reach = DodgeRules.reach(d, DodgeRules.Weight.MIDDLING, 0, 2.2);
            double part = t / d.ticks;
            double along = DodgeRules.along(d, part);
            double bow = DodgeRules.bow(d, part) * (d.left() ? -1 : 1);
            x = -(reach[0] * along + reach[1] * bow);
            z = reach[1] * along - reach[0] * bow;
            y = reach[2] * DodgeRules.up(part);
            DodgeArt.left(sink, -eye[0], -eye[1], -eye[2], x - eye[0], y - eye[1], z - eye[2], -reach[0], reach[1], t, d.ticks, 5, false);
        }
        learn(d.clip());
        IronShots.user(sink, d.clip(), Math.max(t, 0.01), eye[0] - x, eye[1] - y, eye[2] - z);
        return true;
    }

    private static final java.util.List<String> PARTS = java.util.List.of("body", "head", "rightArm", "leftArm", "rightLeg", "leftLeg");
    private static final java.util.List<String> CHANNELS = java.util.List.of("x", "y", "z", "pitch", "yaw", "roll", "bend");
    private static final java.util.List<String> EASES = java.util.List.of("linear", "constant", "insine", "outsine", "inoutsine", "inquad",
        "outquad", "inoutquad", "incubic", "outcubic", "inoutcubic", "inexpo", "outexpo", "inoutexpo", "inback", "outback", "inoutback");

    /** The clip read from its file into the poser the figure is drawn with (its own tables hold the clips the crew plays alone). */
    @SuppressWarnings("unchecked")
    private static void learn(String clip) {
        try {
            java.lang.reflect.Field f = com.hexhaki.piece.client.npc.StylePoser.class.getDeclaredField("CACHE");
            f.setAccessible(true);
            java.util.Map<String, float[]> cache = (java.util.Map<String, float[]>) f.get(null);
            if (cache.containsKey(clip)) {
                return;
            }
            String json = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json"));
            java.util.Map<Integer, java.util.List<Float>> keys = new java.util.TreeMap<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "\"tick\":\\s*(\\d+),\\s*\"easing\":\\s*\"(\\w+)\",\\s*\"(\\w+)\":\\s*\\{\\s*\"(\\w+)\":\\s*([-\\d.]+)").matcher(json);
            while (m.find()) {
                if (PARTS.contains(m.group(3))) {
                    keys.computeIfAbsent(PARTS.indexOf(m.group(3)) * 10 + CHANNELS.indexOf(m.group(4)), k -> new java.util.ArrayList<>())
                        .addAll(java.util.List.of(Float.parseFloat(m.group(1)), Float.parseFloat(m.group(5)),
                            (float) EASES.indexOf(m.group(2))));
                }
            }
            java.util.List<Float> out = new java.util.ArrayList<>();
            keys.forEach((k, v) -> {
                out.addAll(java.util.List.of((float) (k / 10), (float) (k % 10), (float) (v.size() / 3)));
                out.addAll(v);
            });
            float[] data = new float[out.size()];
            for (int i = 0; i < data.length; i++) {
                data[i] = out.get(i);
            }
            cache.put(clip, data);
        } catch (java.io.IOException | ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
