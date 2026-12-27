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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.SailPaint;
import com.hexhaki.piece.fleet.ShipLook;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 5.0.5: each painted ship's own texture (fleet/ShipLook: her atlas with her paint and her flag): made on the render thread when her
 * look changes (her atlas's few painted swatches and her ensign; a few milliseconds), at most every {@link #EVERY_MS} while the hammer's
 * menu tries colours on her, registered as a texture of its own and released when replaced or when she is gone. A ship as built draws
 * the pack's atlas. Her sails with a colour of their own have a sheet beside it ({@link #sails}, fleet/SailPaint).
 */
public final class ShipTextures {
    /** The quickest a ship's texture is remade while her look keeps changing (a colour being dragged). */
    static final long EVERY_MS = 60;

    private record Made(ResourceLocation location, String key, long at) {
    }

    private static final Map<Integer, Made> MADE = new HashMap<>();

    /** The sheet her coloured sails are drawn from (fleet/SailPaint): each one's bone to its cell and its tile, how many cells, the texture; her atlas's size. */
    record Sails(Map<String, int[]> cells, int count, ResourceLocation sheet, int atlasW, int atlasH) {
    }

    private record Sewn(Sails sails, String key, long at) {
    }

    private static final Map<Integer, Sewn> SEWN = new HashMap<>();
    private static final Map<String, int[]> BASE = new HashMap<>();
    private static final Map<String, int[]> SIZE = new HashMap<>();
    private static int serial;

    private ShipTextures() {
    }

    /** Her texture: her own painted one, or {@code plain} (the pack's atlas) when she looks as built or it cannot be made. */
    public static ResourceLocation of(FleetShip ship, ResourceLocation plain) {
        int[] paint = ship.drawnPaint();
        byte[] flag = ship.drawnFlag();
        // 5.1.3: her livery (the pack's alternate atlas) and her sail cloth (plain canvas over the heraldic tile)
        int livery = ShipLook.validCloth(ship.type.bare, ship.livery, ShipLook.HERALDIC) ? ship.livery : ShipLook.STANDARD;
        int sails = ShipLook.validCloth(ship.type.bare, ShipLook.STANDARD, ship.sails) ? ship.sails : ShipLook.HERALDIC;
        Made made = MADE.get(ship.m_19879_());
        // 5.1.4: her name on her stern's plate (a ship with a plate and a name of her own is drawn by her own texture)
        String name = ship.type.bare.namePlate != null && ship.name != null ? ship.name : "";
        if (ShipLook.plain(paint, flag) && sails == ShipLook.HERALDIC && name.isEmpty()) {
            if (made != null) {
                unpaint(ship.m_19879_());
            }
            // as built, or the alternate livery as the pack gives it: its own file
            return livery == ShipLook.STANDARD ? plain : ResourceLocation.m_214293_(plain.m_135827_(), "textures/entity/ship/"
                + com.hexhaki.piece.fleet.ShipTypes.atlas(ship.type.id) + "_" + ship.type.bare.liveries.get(livery) + ".png");
        }
        String key = ship.type.id + "|" + livery + "|" + sails + "|" + java.util.Arrays.hashCode(paint) + "|" + java.util.Arrays.hashCode(flag) + "|"
            + name;
        long now = System.currentTimeMillis();
        if (made != null && (made.key.equals(key) || now - made.at < EVERY_MS)) {
            return made.location;
        }
        String atlas = atlasName(ship.type.id, ship.type.bare.liveries.get(livery));
        int[] base = base(atlas);
        if (base == null) {
            return made != null ? made.location : plain;
        }
        int[] wh = SIZE.get(atlas);
        ResourceLocation location = register(ShipLook.compose(base, wh[0], wh[1], ship.type.bare, paint, flag, sails, name), wh[0], wh[1],
            "ship_paint/" + ship.m_19879_());
        if (made != null) {
            Minecraft.m_91087_().m_91097_().m_118513_(made.location);
        }
        MADE.put(ship.m_19879_(), new Made(location, key, now));
        return location;
    }

    private static ResourceLocation register(int[] argb, int w, int h, String name) {
        NativeImage image = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                image.m_84988_(x, y, swap(argb[y * w + x]));
            }
        }
        ResourceLocation location = ResourceLocation.m_214293_("hexpiece", name + "_" + (serial++));
        Minecraft.m_91087_().m_91097_().m_118495_(location, new DynamicTexture(image));
        return location;
    }

    /** What her coloured sails are drawn from, made again as her look changes as her own texture is; null: every sail is as built. */
    static Sails sails(FleetShip ship) {
        int id = ship.m_19879_();
        int[] each = ship.drawnSails();
        java.util.List<Integer> cells = SailPaint.plain(each) ? java.util.List.of() : SailPaint.cells(ship.type, ship.rig, each);
        if (cells.isEmpty()) {
            unsew(id);
            return null;
        }
        com.hexhaki.piece.fleet.ShipType bare = ship.type.bare;
        int livery = ShipLook.validCloth(bare, ship.livery, ShipLook.HERALDIC) ? ship.livery : ShipLook.STANDARD;
        int cloth = ShipLook.validCloth(bare, ShipLook.STANDARD, ship.sails) ? ship.sails : ShipLook.HERALDIC;
        byte[] flag = ship.drawnFlag();
        String key = ship.type.id + "|" + ship.rig + "|" + livery + "|" + cloth + "|" + java.util.Arrays.hashCode(each) + "|" + java.util.Arrays.hashCode(flag);
        Sewn sewn = SEWN.get(id);
        long now = System.currentTimeMillis();
        if (sewn != null && (sewn.key.equals(key) || now - sewn.at < EVERY_MS)) {
            return sewn.sails;
        }
        String atlas = atlasName(ship.type.id, bare.liveries.get(livery));
        int[] base = base(atlas);
        if (base == null) {
            return sewn != null ? sewn.sails : null;
        }
        int[] wh = SIZE.get(atlas);
        Map<String, int[]> where = new HashMap<>();
        for (int c = 0; c < cells.size(); c++) {
            com.hexhaki.piece.fleet.ShipType.Sail sail = bare.sails.get(cells.get(c));
            int[] t = sail.tile();
            where.put(sail.bone(), new int[] {c, t[0], t[1], t[2], t[3]});
        }
        ResourceLocation sheet = register(SailPaint.sheet(base, wh[0], wh[1], bare, cells, each, flag, cloth), SailPaint.width(cells.size()),
            SailPaint.height(), "ship_sails/" + id);
        unsew(id);
        Sails made = new Sails(where, cells.size(), sheet, wh[0], wh[1]);
        SEWN.put(id, new Sewn(made, key, now));
        return made;
    }

    private static void unsew(int shipId) {
        Sewn sewn = SEWN.remove(shipId);
        if (sewn != null) {
            Minecraft.m_91087_().m_91097_().m_118513_(sewn.sails.sheet);
        }
    }

    /** Her textures let go (she is gone, or plain again). */
    public static void release(int shipId) {
        unsew(shipId);
        unpaint(shipId);
    }

    private static void unpaint(int shipId) {
        Made made = MADE.remove(shipId);
        if (made != null) {
            Minecraft.m_91087_().m_91097_().m_118513_(made.location);
        }
    }

    /** Every ship's painted texture let go whose ship is no longer in the level (called now and then by FleetClient). */
    public static void sweep(java.util.function.IntPredicate alive) {
        java.util.Set<Integer> all = new java.util.HashSet<>(MADE.keySet());
        all.addAll(SEWN.keySet());
        for (Integer id : all) {
            if (!alive.test(id)) {
                release(id);
            }
        }
    }

    /** 5.1.3: the name of a hull's atlas in a livery: "vermilion_wyrm", "vermilion_wyrm_alternate". */
    public static String atlasName(String type, String livery) {
        String own = com.hexhaki.piece.fleet.ShipTypes.atlas(type);
        return livery == null || "standard".equals(livery) ? own : own + "_" + livery;
    }

    /** The pack's atlas of {@code type} as ARGB (read once from the jar), or null if it cannot be read. */
    public static int[] base(String type) {
        if (BASE.containsKey(type)) {
            return BASE.get(type);
        }
        int[] argb = null;
        try (InputStream in = ShipTextures.class.getResourceAsStream("/assets/hexpiece/textures/entity/ship/" + type + ".png")) {
            if (in != null) {
                NativeImage image = NativeImage.m_85058_(in);
                try {
                    int w = image.m_84982_();
                    int h = image.m_85084_();
                    argb = new int[w * h];
                    for (int y = 0; y < h; y++) {
                        for (int x = 0; x < w; x++) {
                            argb[y * w + x] = swap(image.m_84985_(x, y));
                        }
                    }
                    SIZE.put(type, new int[] {w, h});
                } finally {
                    image.close();
                }
            }
        } catch (Exception | LinkageError e) {
            HexPiece.LOGGER.error("HexPiece: the ship {}'s atlas could not be read for her paint", type, e);
            argb = null;
        }
        BASE.put(type, argb);
        return argb;
    }

    /** Her atlas's width and height (after {@link #base}). */
    public static int[] size(String type) {
        return SIZE.get(type);
    }

    /** NativeImage's ABGR to ARGB and back. */
    static int swap(int c) {
        return c & 0xFF00FF00 | c >> 16 & 0xFF | (c & 0xFF) << 16;
    }
}
