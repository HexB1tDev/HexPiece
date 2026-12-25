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

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.zip.GZIPInputStream;

/**
 * The models as the jar carries them. The build lays a model's equal records out by columns, each column as the differences from record to
 * record in byte planes (tools/packed.py, "HXP1"): neighbouring numbers are close, so the planes deflate to about half of the records'
 * own size. This gives the records back as they were written, for the model's reader; a gzip stream or plain records pass through.
 */
public final class Packed {
    /** A float in mode 3 or 4 is held in these parts of one (tools/packed.py FIXED). */
    private static final float FIXED = 16384.0F;

    private Packed() {
    }

    /** The records in {@code raw}, whichever way they are packed. Nothing is closed but what the caller closes. */
    public static InputStream open(InputStream raw) throws IOException {
        BufferedInputStream in = new BufferedInputStream(raw, 1 << 16);
        in.mark(4);
        byte[] magic = in.readNBytes(4);
        in.reset();
        if (magic.length == 4 && magic[0] == 'H' && magic[1] == 'X' && magic[2] == 'P' && magic[3] == '1') {
            return new ByteArrayInputStream(records(in.readAllBytes()));
        }
        if (magic.length >= 2 && magic[0] == (byte) 0x1F && magic[1] == (byte) 0x8B) {
            return new BufferedInputStream(new GZIPInputStream(in), 1 << 16);
        }
        return in;
    }

    /** "HXP1" read back: the plain bytes between the runs as they are, each run's columns put back into their records. */
    public static byte[] records(byte[] packed) throws IOException {
        try {
            ByteBuffer in = ByteBuffer.wrap(packed);
            in.position(4);
            byte[] out = new byte[in.getInt()];
            int at = 0;
            for (int section = in.getInt(); section > 0; section--) {
                int plain = in.getInt();
                in.get(out, at, plain);
                at += plain;
                int count = in.getInt();
                int[] widths = new int[in.getShort()];
                int size = 0;
                for (int f = 0; f < widths.length; f++) {
                    widths[f] = in.get();
                    size += widths[f];
                }
                int field = at;
                for (int width : widths) {
                    int mode = in.get();
                    int planes = in.position();
                    column(packed, planes, count, width, mode, out, field, size);
                    in.position(planes + count * width);
                    field += width;
                }
                at += count * size;
            }
            int rest = in.getInt();
            in.get(out, at, rest);
            if (at + rest != out.length || in.hasRemaining()) {
                throw new IOException("a packed model of another length");
            }
            return out;
        } catch (RuntimeException broken) {
            throw new IOException("a broken packed model", broken);
        }
    }

    /** One field of {@code count} records, {@code size} bytes apart from {@code to} on, out of its {@code width} byte planes. */
    private static void column(byte[] in, int planes, int count, int width, int mode, byte[] out, int to, int size) {
        int differences = mode == 0 ? 0 : (mode & 1) == 1 ? 1 : 2;
        int value = 0;
        int slope = 0;
        for (int i = 0; i < count; i++) {
            int z = 0;
            for (int k = 0; k < width; k++) {
                z = z << 8 | in[planes + k * count + i] & 0xFF;
            }
            if (differences == 0) {
                value = z;
            } else {
                int d = z >>> 1 ^ -(z & 1);
                slope = differences == 1 ? d : slope + d;
                value += slope;
            }
            int bits = mode >= 3 ? Float.floatToRawIntBits(value / FIXED) : value;
            for (int k = width - 1; k >= 0; k--) {
                out[to + k] = (byte) bits;
                bits >>>= 8;
            }
            to += size;
        }
    }
}
