package com.hexhaki.piece.lord;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 4.2.4: the owner's five animations of the Lord of the Coast (idle_ambient, swim, bite, lunge, jump), as tools/lord_bake.py samples
 * them from their Blockbench file ({@code RATE} frames a second, catmull-rom as Blockbench plays them): each frame each bone's rotation
 * (degrees, Euler ZYX) and position (px) added to its rest. Pure; {@link #sample} reads a moment between frames.
 */
public final class LordAnims {
    public static final String PATH = "/assets/hexhaki/lord/lord_anims.bin";
    public static final int IDLE = 0;
    public static final int SWIM = 1;
    public static final int BITE = 2;
    public static final int LUNGE = 3;
    public static final int JUMP = 4;
    /** Frames a second in the file. */
    public static final double RATE = 20.0;
    public final String[] names;
    public final double[] length;
    public final boolean[] loop;
    public final int[] frames;
    final int bones;
    final float[][] data;
    private static LordAnims loaded;

    private LordAnims(DataInputStream in) throws IOException {
        byte[] magic = new byte[4];
        in.readFully(magic);
        if (!new String(magic, StandardCharsets.US_ASCII).equals("HKLA") || in.readInt() != 1) {
            throw new IOException("not the Lord of the Coast's animations");
        }
        int n = in.readInt();
        names = new String[n];
        length = new double[n];
        loop = new boolean[n];
        frames = new int[n];
        data = new float[n][];
        int b = 0;
        for (int a = 0; a < n; a++) {
            byte[] name = new byte[in.readUnsignedShort()];
            in.readFully(name);
            names[a] = new String(name, StandardCharsets.UTF_8);
            length[a] = in.readFloat();
            loop[a] = in.readByte() != 0;
            frames[a] = in.readInt();
            b = in.readInt();
            data[a] = new float[frames[a] * b * 6];
            for (int i = 0; i < data[a].length; i++) {
                data[a][i] = in.readFloat();
            }
        }
        bones = b;
    }

    /** Seconds {@code anim} lasts. */
    public double seconds(int anim) {
        return length[anim];
    }

    /**
     * {@code anim} {@code seconds} in (a loop wraps, a one-shot holds its last frame), added into {@code out} (bones x 6: rotation x, y,
     * z degrees, position x, y, z px) times {@code weight}.
     */
    public void sample(int anim, double seconds, double weight, double[] out) {
        if (weight <= 0.0) {
            return;
        }
        double t = seconds;
        if (loop[anim]) {
            t = ((t % length[anim]) + length[anim]) % length[anim];
        } else {
            t = Math.max(0.0, Math.min(length[anim], t));
        }
        double f = t * RATE;
        int last = frames[anim] - 1;
        int i = Math.min(last, (int) Math.floor(f));
        int j = Math.min(last, i + 1);
        if (loop[anim] && i == last) {
            j = 0;
        }
        double u = Math.max(0.0, Math.min(1.0, f - i));
        float[] d = data[anim];
        int stride = bones * 6;
        for (int k = 0; k < stride; k++) {
            out[k] += weight * (d[i * stride + k] + (d[j * stride + k] - d[i * stride + k]) * u);
        }
    }

    public static LordAnims read(InputStream stream) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(stream, 1 << 16))) {
            return new LordAnims(in);
        }
    }

    /** The baked animations from the jar (once), or null if they cannot be read. */
    public static synchronized LordAnims get() {
        if (loaded == null) {
            try (InputStream stream = LordAnims.class.getResourceAsStream(PATH)) {
                if (stream != null) {
                    loaded = read(stream);
                }
            } catch (IOException failure) {
                loaded = null;
            }
        }
        return loaded;
    }
}
