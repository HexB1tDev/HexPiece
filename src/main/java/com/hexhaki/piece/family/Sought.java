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
package com.hexhaki.piece.family;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * A family looked for in a world's saved people (pure files and bytes, on a thread of its own; server/FamilyRoll starts it). A world keeps
 * whoever stands in a part of it nobody is near in its "entities" region files: 32 by 32 chunks to a file, a table of where each begins,
 * each packed on its own. One of a player's family carries that player's id in their own data, so a chunk is unpacked and searched for those
 * bytes, and only one that holds them is read any further. Nothing is written, and nothing is loaded into the world.
 */
public final class Sought {
    /** A chunk larger than this is no crowd of people (bytes, packed). */
    static final int LARGEST = 8 << 20;
    static final int SECTOR = 4096;

    private Sought() {
    }

    /** The bytes of a text called {@code name} with the value {@code text} as the game saves it: what is looked for. */
    public static byte[] text(String name, String text) {
        byte[] key = name.getBytes(StandardCharsets.UTF_8);
        byte[] value = text.getBytes(StandardCharsets.UTF_8);
        byte[] out = new byte[1 + 2 + key.length + 2 + value.length];
        out[0] = 8;
        out[1] = (byte) (key.length >> 8);
        out[2] = (byte) key.length;
        System.arraycopy(key, 0, out, 3, key.length);
        out[3 + key.length] = (byte) (value.length >> 8);
        out[4 + key.length] = (byte) value.length;
        System.arraycopy(value, 0, out, 5 + key.length, value.length);
        return out;
    }

    /** Whether {@code in} holds any of {@code marks}. */
    public static boolean holds(byte[] in, List<byte[]> marks) {
        for (byte[] mark : marks) {
            int last = in.length - mark.length;
            for (int i = 0; i <= last; i++) {
                if (in[i] != mark[0]) {
                    continue;
                }
                int k = 1;
                while (k < mark.length && in[i + k] == mark[k]) {
                    k++;
                }
                if (k == mark.length) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Every chunk in the region files of {@code folder} that holds any of {@code marks}, unpacked, to {@code found}; until {@code stop}. A file
     * or a chunk that cannot be read is passed over. How many chunks were looked at.
     */
    public static int through(Path folder, List<byte[]> marks, Consumer<byte[]> found, BooleanSupplier stop) {
        if (!Files.isDirectory(folder)) {
            return 0;
        }
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> all = Files.newDirectoryStream(folder, "r.*.mca")) {
            all.forEach(files::add);
        } catch (IOException | java.nio.file.DirectoryIteratorException failure) {
            return 0; // a folder that cannot be listed holds nobody
        }
        int looked = 0;
        for (Path file : files) {
            if (stop.getAsBoolean()) {
                break;
            }
            looked += file(file, marks, found, stop);
        }
        return looked;
    }

    private static int file(Path file, List<byte[]> marks, Consumer<byte[]> found, BooleanSupplier stop) {
        int looked = 0;
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r")) {
            if (in.length() < SECTOR) {
                return 0;
            }
            byte[] table = new byte[SECTOR];
            in.readFully(table);
            for (int i = 0; i < 1024 && !stop.getAsBoolean(); i++) {
                int at = (table[i * 4] & 0xFF) << 16 | (table[i * 4 + 1] & 0xFF) << 8 | table[i * 4 + 2] & 0xFF;
                if (at < 2 || (long) at * SECTOR + 5 > in.length()) {
                    continue;
                }
                byte[] chunk = chunk(in, at);
                if (chunk != null) {
                    looked++;
                    if (holds(chunk, marks)) {
                        found.accept(chunk);
                    }
                }
            }
        } catch (IOException failure) {
            return looked; // the rest of this file is unreadable: what it held is not found
        }
        return looked;
    }

    /** The chunk at sector {@code at}, unpacked; null if it cannot be. */
    private static byte[] chunk(RandomAccessFile in, int at) {
        try {
            in.seek((long) at * SECTOR);
            int length = in.readInt() - 1;
            int packed = in.readByte();
            if (length <= 0 || length > LARGEST || in.getFilePointer() + length > in.length()) {
                return null;
            }
            byte[] raw = new byte[length];
            in.readFully(raw);
            return switch (packed) {
                case 1 -> all(new GZIPInputStream(new ByteArrayInputStream(raw)));
                case 2 -> all(new InflaterInputStream(new ByteArrayInputStream(raw)));
                case 3 -> raw;
                default -> null;
            };
        } catch (IOException failure) {
            return null; // half written, or not a chunk: passed over
        }
    }

    private static byte[] all(InputStream packed) throws IOException {
        try (InputStream in = packed) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(16384);
            in.transferTo(out);
            return out.toByteArray();
        }
    }
}
