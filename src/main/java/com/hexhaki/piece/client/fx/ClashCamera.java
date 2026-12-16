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
package com.hexhaki.piece.client.fx;

import java.io.File;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Properties;
import net.minecraft.client.Minecraft;

/**
 * 6.2.6 (THE WILL OF BATTLE): how strongly clashes move the camera on this client, the player's own choice: {@code clashCamera} in
 * {@code config/hexpiece-camera.properties} (written with its default the first time), 0 (no shake, no impact frame veil) to 1.5; 1 by
 * default. Every clash camera effect scales by it: the impact frame's veil and size ({@code ClashFx}), the clash kick, the Conqueror's
 * clash shake ({@code client/haki/ConquerorClashFx}). Read once, then kept.
 */
public final class ClashCamera {
    public static final String FILE = "hexpiece-camera.properties";
    public static final String KEY = "clashCamera";
    public static final double DEFAULT = 1.0;
    public static final double MOST = 1.5;
    private static double intensity = -1.0;

    private ClashCamera() {
    }

    /** The camera intensity (0 to {@link #MOST}). */
    public static double intensity() {
        if (intensity < 0.0) {
            intensity = load();
        }
        return intensity;
    }

    /** {@code text} (a properties value) as an intensity: bounded, the default when it is not a number. */
    public static double parse(String text) {
        if (text == null) {
            return DEFAULT;
        }
        try {
            double v = Double.parseDouble(text.trim());
            return Double.isNaN(v) ? DEFAULT : Math.max(0.0, Math.min(MOST, v));
        } catch (NumberFormatException failure) {
            return DEFAULT;
        }
    }

    static double load() {
        try {
            File dir = new File(Minecraft.m_91087_().f_91069_, "config");
            File file = new File(dir, FILE);
            Properties properties = new Properties();
            if (file.isFile()) {
                try (Reader in = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                    properties.load(in);
                }
                return parse(properties.getProperty(KEY));
            }
            dir.mkdirs();
            properties.setProperty(KEY, Double.toString(DEFAULT));
            try (Writer out = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
                properties.store(out, "HexPiece: how strongly clashes move the camera, 0 (not at all) to 1.5 (1 is the default)");
            }
        } catch (Exception failure) {
            return DEFAULT; // a setting that cannot be read is the default
        }
        return DEFAULT;
    }
}
