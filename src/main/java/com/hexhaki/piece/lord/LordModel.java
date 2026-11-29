package com.hexhaki.piece.lord;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 4.2.4: the owner's Lord of the Coast as tools/lord_bake.py bakes it from their Blockbench file (pure; client and server read it):
 * the 48 bones of its armature (a parent, the offset from it, the rest rotation, the rest world origin: model px, Blockbench's own
 * frame), every vertex (rest position, normal, uv on the owner's texture, up to four bones' weights), every triangle with its part
 * ({@link #BODY}, {@link #HEAD}, {@link #INSIDE} the mouth), and the frames the game places it by: the swim's middle and forward, the
 * coiled poses' middle and forward (the way the lunge strikes), the point between the jaws in the skull's frame.
 */
public final class LordModel {
    public static final String PATH = "/assets/hexhaki/lord/lord.bin";
    public static final int BODY = 0;
    public static final int HEAD = 1;
    public static final int INSIDE = 2;
    public final double[] swimMiddle = new double[3];
    public final double[] swimForward = new double[3];
    public final double[] coilMiddle = new double[3];
    public final double[] coilForward = new double[3];
    public final double[] bitePoint = new double[3];
    public final String[] names;
    public final int[] parent;
    public final double[] offset;
    public final double[] restRotation;
    public final double[] restOrigin;
    public final float[] position;
    public final float[] normal;
    public final float[] uv;
    public final byte[] count;
    public final short[] bone;
    public final float[] weight;
    public final int[] triangles;
    public final byte[] part;
    private static LordModel loaded;

    private LordModel(DataInputStream in) throws IOException {
        byte[] magic = new byte[4];
        in.readFully(magic);
        if (!new String(magic, StandardCharsets.US_ASCII).equals("HKLD")) {
            throw new IOException("not a Lord of the Coast model");
        }
        int version = in.readInt();
        if (version != 2) {
            throw new IOException("Lord model version " + version);
        }
        read(in, swimMiddle);
        read(in, swimForward);
        read(in, coilMiddle);
        read(in, coilForward);
        read(in, bitePoint);
        int bones = in.readInt();
        names = new String[bones];
        parent = new int[bones];
        offset = new double[bones * 3];
        restRotation = new double[bones * 3];
        restOrigin = new double[bones * 3];
        for (int i = 0; i < bones; i++) {
            byte[] name = new byte[in.readUnsignedShort()];
            in.readFully(name);
            names[i] = new String(name, StandardCharsets.UTF_8);
            parent[i] = in.readInt();
            for (int k = 0; k < 3; k++) {
                offset[i * 3 + k] = in.readFloat();
            }
            for (int k = 0; k < 3; k++) {
                restRotation[i * 3 + k] = in.readFloat();
            }
            for (int k = 0; k < 3; k++) {
                restOrigin[i * 3 + k] = in.readFloat();
            }
        }
        int vertices = in.readInt();
        position = new float[vertices * 3];
        normal = new float[vertices * 3];
        uv = new float[vertices * 2];
        count = new byte[vertices];
        bone = new short[vertices * 4];
        weight = new float[vertices * 4];
        for (int v = 0; v < vertices; v++) {
            for (int k = 0; k < 3; k++) {
                position[v * 3 + k] = in.readFloat();
            }
            for (int k = 0; k < 3; k++) {
                normal[v * 3 + k] = in.readFloat();
            }
            uv[v * 2] = in.readFloat();
            uv[v * 2 + 1] = in.readFloat();
            int n = in.readUnsignedByte();
            count[v] = (byte) n;
            for (int k = 0; k < n; k++) {
                bone[v * 4 + k] = in.readShort();
                weight[v * 4 + k] = in.readFloat();
            }
        }
        int tris = in.readInt();
        triangles = new int[tris * 3];
        part = new byte[tris];
        for (int t = 0; t < tris; t++) {
            triangles[t * 3] = in.readInt();
            triangles[t * 3 + 1] = in.readInt();
            triangles[t * 3 + 2] = in.readInt();
            part[t] = in.readByte();
        }
    }

    private static void read(DataInputStream in, double[] into) throws IOException {
        for (int k = 0; k < into.length; k++) {
            into[k] = in.readFloat();
        }
    }

    public int bones() {
        return names.length;
    }

    public int vertices() {
        return count.length;
    }

    public int triangleCount() {
        return part.length;
    }

    /** The bone called {@code name}, or -1. */
    public int bone(String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    public static LordModel read(InputStream stream) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(stream, 1 << 16))) {
            return new LordModel(in);
        }
    }

    /** The baked model from the jar (once), or null if it cannot be read. */
    public static synchronized LordModel get() {
        if (loaded == null) {
            try (InputStream stream = LordModel.class.getResourceAsStream(PATH)) {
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
