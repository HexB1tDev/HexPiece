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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The bound journals' pages, read once from {@code assets/hexhaki/talk/journals.txt}: a tale of the sea a line. Pure. */
public final class SeaTales {
    public static final String PATH = "/assets/hexhaki/talk/journals.txt";
    /** The longest a page may be (letters): it is read under the crosshair. */
    public static final int LONGEST = 150;

    private static SeaTales loaded;
    public final List<String> pages;

    SeaTales(List<String> pages) {
        this.pages = pages;
    }

    public static SeaTales read(InputStream stream) throws IOException {
        List<String> out = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String raw;
            while ((raw = in.readLine()) != null) {
                String line = raw.strip();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    out.add(line);
                }
            }
        }
        return new SeaTales(out);
    }

    /** The pages from the jar (none if they cannot be read). */
    public static synchronized SeaTales get() {
        if (loaded == null) {
            try (InputStream in = SeaTales.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new SeaTales(List.of()) : read(in);
            } catch (IOException failure) {
                loaded = new SeaTales(List.of());
            }
        }
        return loaded;
    }

    public String page(int roll) {
        return this.pages.isEmpty() ? "The pages are blank" : this.pages.get(Math.floorMod(roll, this.pages.size()));
    }
}
