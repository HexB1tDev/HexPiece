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
package com.hexhaki.piece.fleet;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.9.5: a ship's clips from the pack (assets/hexpiece/animations/&lt;id&gt;.animation.json), sampled here and laid on her bones by the
 * renderer (client/fleet/FleetModel) the way GeckoLib plays them: keyframes linear, rotation in degrees with X and Y mirrored, position
 * in model pixels, scale as given. Driving them by hand lets each part follow her state smoothly (sails deployed by how far they are
 * set, the anchor by how far it is down, the rocking blended by her speed) instead of jumping from clip to clip. Pure.
 */
public final class ShipClips {
    /** One channel of one bone: keyframe times (seconds) and values. */
    public record Channel(double[] times, double[][] values) {
        /** The value at {@code t} seconds (held before the first and after the last keyframe), into out[0..2]. */
        public void sample(double t, double[] out) {
            int n = this.times.length;
            if (t <= this.times[0]) {
                System.arraycopy(this.values[0], 0, out, 0, 3);
                return;
            }
            for (int i = 1; i < n; i++) {
                if (t <= this.times[i]) {
                    double u = (t - this.times[i - 1]) / Math.max(1e-9, this.times[i] - this.times[i - 1]);
                    double[] a = this.values[i - 1];
                    double[] b = this.values[i];
                    for (int k = 0; k < 3; k++) {
                        out[k] = a[k] + (b[k] - a[k]) * u;
                    }
                    return;
                }
            }
            System.arraycopy(this.values[n - 1], 0, out, 0, 3);
        }
    }

    /** One bone's channels in a clip (null where the clip leaves it). */
    public record Track(String bone, Channel rotation, Channel position, Channel scale) {
    }

    /** A clip: its length (seconds), whether it loops, and its tracks. */
    public record Clip(String name, double length, boolean loop, List<Track> tracks) {
        /** The clip's own time for {@code seconds} played (wrapped if it loops, held at its end if not). */
        public double time(double seconds) {
            if (this.loop && this.length > 0) {
                double t = seconds % this.length;
                return t < 0 ? t + this.length : t;
            }
            return Math.max(0.0, Math.min(this.length, seconds));
        }
    }

    private static final Map<String, Map<String, Clip>> LOADED = new HashMap<>();

    private ShipClips() {
    }

    /** A ship type's clips by short name (idle_float, deploy_sails, port_1_fire, ...), loaded from the jar once. */
    public static synchronized Map<String, Clip> get(String id) {
        Map<String, Clip> clips = LOADED.get(id);
        if (clips == null) {
            try (InputStream in = ShipClips.class.getResourceAsStream("/assets/hexpiece/animations/" + id + ".animation.json")) {
                if (in == null) {
                    throw new IllegalStateException("the jar has no assets/hexpiece/animations/" + id + ".animation.json");
                }
                clips = parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException failure) {
                throw new IllegalStateException("cannot read ship clips " + id, failure);
            }
            LOADED.put(id, clips);
        }
        return clips;
    }

    public static Map<String, Clip> parse(String json) {
        Map<String, Object> root = ShipTypes.obj(MiniJson.parse(json), "animations");
        Map<String, Clip> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : ShipTypes.obj(root.get("animations"), "animations").entrySet()) {
            String full = e.getKey();
            String name = full.substring(full.lastIndexOf('.') + 1);
            Map<String, Object> a = ShipTypes.obj(e.getValue(), full);
            double length = a.get("animation_length") instanceof Double d ? d : 0.0;
            boolean loop = Boolean.TRUE.equals(a.get("loop"));
            List<Track> tracks = new java.util.ArrayList<>();
            if (a.get("bones") instanceof Map<?, ?>) {
                for (Map.Entry<String, Object> b : ShipTypes.obj(a.get("bones"), full).entrySet()) {
                    Map<String, Object> ch = ShipTypes.obj(b.getValue(), b.getKey());
                    tracks.add(new Track(b.getKey(), channel(ch.get("rotation"), b.getKey()), channel(ch.get("position"), b.getKey()),
                        channel(ch.get("scale"), b.getKey())));
                }
            }
            out.put(name, new Clip(name, length, loop, tracks));
        }
        return out;
    }

    static Channel channel(Object o, String what) {
        if (o == null) {
            return null;
        }
        if (o instanceof List<?>) {
            return new Channel(new double[] {0.0}, new double[][] {ShipTypes.vec(o, what)});
        }
        Map<String, Object> keys = ShipTypes.obj(o, what);
        double[] times = new double[keys.size()];
        double[][] values = new double[keys.size()][];
        int i = 0;
        for (Map.Entry<String, Object> k : keys.entrySet()) {
            times[i] = Double.parseDouble(k.getKey());
            values[i] = k.getValue() instanceof Double d ? new double[] {d, d, d} : ShipTypes.vec(k.getValue(), what);
            i++;
        }
        // keyframes in time order (JSON keeps them so, but nothing promises it)
        for (int x = 1; x < times.length; x++) {
            for (int y = x; y > 0 && times[y - 1] > times[y]; y--) {
                double t = times[y];
                times[y] = times[y - 1];
                times[y - 1] = t;
                double[] v = values[y];
                values[y] = values[y - 1];
                values[y - 1] = v;
            }
        }
        return new Channel(times, values);
    }
}
