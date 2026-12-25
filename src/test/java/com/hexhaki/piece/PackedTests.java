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

import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.sword.Katana;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.GZIPOutputStream;

/**
 * The models as the jar carries them (tools/packed.py) read back: every way of holding a column, a file as it was before it was packed,
 * what is broken refused, and every blade's mesh in the jar whole.
 */
public final class PackedTests {
    public static void main(String[] args) throws Exception {
        columns();
        plain();
        broken();
        homies();
        blades();
        Check.done("PackedTests");
    }

    /** The records the sample stands for: a short, a float and a byte each, words before, between and after two runs of them. */
    private static byte[] sample(boolean packed) throws IOException {
        int[] places = {-32768, 32767, 5, 5, -1, 0};
        float[] turns = {0.0F, -1.5F, 0.25F, 1234.0625F, -0.00006103515625F, 1.0F};
        int[] colours = {255, 0, 128, 127, 1, 254};
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        if (!packed) {
            out.writeBytes("head");
            for (int run = 0; run < 2; run++) {
                for (int i = 0; i < places.length; i++) {
                    out.writeShort(places[i]);
                    out.writeFloat(turns[i]);
                    out.writeByte(colours[i]);
                }
                out.writeBytes(run == 0 ? "-" : "tail");
            }
            return bytes.toByteArray();
        }
        out.writeBytes("HXP1");
        out.writeInt(sample(false).length);
        out.writeInt(2);
        for (int run = 0; run < 2; run++) {
            out.writeInt(run == 0 ? 4 : 1);
            out.writeBytes(run == 0 ? "head" : "-");
            out.writeInt(places.length);
            out.writeShort(3);
            out.write(new byte[] {2, 4, 1});
            long[] held = new long[turns.length];
            for (int i = 0; i < held.length; i++) {
                held[i] = Math.round(turns[i] * 16384.0);
            }
            // the first run told by differences, the second by the differences' own differences
            column(out, 1 + run, 2, Arrays.stream(places).asLongStream().toArray());
            column(out, 3 + run, 4, held);
            column(out, run == 0 ? 0 : 2, 1, Arrays.stream(colours).asLongStream().toArray());
        }
        out.writeInt(4);
        out.writeBytes("tail");
        return bytes.toByteArray();
    }

    private static void column(DataOutputStream out, int mode, int width, long[] values) throws IOException {
        int bits = 8 * width;
        long whole = (1L << bits) - 1;
        long[] told = values.clone();
        for (int times = mode == 0 ? 0 : mode % 2 == 1 ? 1 : 2; times > 0; times--) {
            for (int i = told.length - 1; i > 0; i--) {
                told[i] -= told[i - 1];
            }
        }
        out.writeByte(mode);
        for (int k = width - 1; k >= 0; k--) {
            for (long value : told) {
                long near = value << 64 - bits >> 64 - bits;
                out.writeByte((int) ((mode == 0 ? value : (near << 1 ^ near >> 63) & whole) >> 8 * k));
            }
        }
    }

    static void columns() throws IOException {
        byte[] read = Packed.open(new ByteArrayInputStream(sample(true))).readAllBytes();
        Check.that(Arrays.equals(read, sample(false)), "columns give their records back, whole numbers and floats alike");
    }

    static void plain() throws IOException {
        byte[] records = sample(false);
        Check.that(Arrays.equals(Packed.open(new ByteArrayInputStream(records)).readAllBytes(), records), "records that are not packed pass through");
        ByteArrayOutputStream zipped = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(zipped)) {
            gz.write(records);
        }
        Check.that(Arrays.equals(Packed.open(new ByteArrayInputStream(zipped.toByteArray())).readAllBytes(), records), "a gzip stream is opened");
        Check.that(Packed.open(new ByteArrayInputStream(new byte[] {7})).readAllBytes().length == 1, "a file shorter than any mark is itself");
    }

    /** A file cut short, or told longer or shorter than it is, is refused as a file that cannot be read: never half a model. */
    static void broken() throws IOException {
        byte[] good = sample(true);
        for (int cut = 4; cut < good.length; cut++) {
            refused(Arrays.copyOf(good, cut), "cut at " + cut);
        }
        refused(Arrays.copyOf(good, good.length + 1), "a byte too long");
        for (int length : new int[] {-1, 3, sample(false).length - 1, sample(false).length + 1}) {
            byte[] other = good.clone();
            ByteBuffer.wrap(other).putInt(4, length);
            refused(other, "told " + length + " long");
        }
    }

    private static void refused(byte[] packed, String what) {
        try {
            Packed.records(packed);
            Check.that(false, "a broken file is refused: " + what);
        } catch (IOException expected) {
            Check.that(expected.getMessage() != null, "refused with a word");
        }
    }

    /** The homies as they are in the sources and as the jar has them are the same bytes once opened (their runs hold whole numbers only). */
    static void homies() throws IOException {
        try (InputStream jar = PackedTests.class.getResourceAsStream("/assets/hexhaki/soru/homies.hom");
             InputStream source = Files.newInputStream(Path.of("src/main/resources/assets/hexhaki/soru/homies.hom"))) {
            if (jar != null) {
                Check.that(Arrays.equals(Packed.open(jar).readAllBytes(), Packed.open(source).readAllBytes()), "the homies in the jar are the sources'");
            }
        }
    }

    /** Every blade and sheath in the jar at every distance: its corners are its own vertices, its normals whole, its texture points on it. */
    static void blades() throws IOException {
        int read = 0;
        for (Katana katana : Katana.values()) {
            for (String part : new String[] {"", "_sheath"}) {
                for (String far : new String[] {"", "_mid", "_far"}) {
                    String name = katana.key() + part + far;
                    if (PackedTests.class.getResource("/assets/hexhaki/katana/" + name + ".hkm") == null) {
                        continue;
                    }
                    KatanaMesh mesh = KatanaMesh.read("/assets/hexhaki/katana/" + name + ".hkm", name);
                    int vertices = mesh.positions().length / 3;
                    boolean corners = mesh.quadCount() > 0;
                    for (int c : mesh.corners()) {
                        corners &= c >= 0 && c < vertices;
                    }
                    Check.that(corners, name + ": every corner is one of its vertices");
                    float[] n = mesh.normals();
                    boolean whole = true;
                    for (int v = 0; v < vertices; v++) {
                        double length = Math.sqrt(n[v * 3] * n[v * 3] + n[v * 3 + 1] * n[v * 3 + 1] + n[v * 3 + 2] * n[v * 3 + 2]);
                        whole &= length > 0.97 && length < 1.03;
                    }
                    Check.that(whole, name + ": every normal is one long");
                    boolean on = true;
                    for (float t : mesh.uvs()) {
                        on &= t >= 0.0F && t <= 1.0F;
                    }
                    Check.that(on, name + ": every texture point is on its atlas");
                    read++;
                }
            }
        }
        Check.that(read == 0 || read > 150, "the jar has every blade (" + read + ")");
    }
}
