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

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Locale;

/**
 * What a shader loader (Oculus, or Iris through its Forge ports) says about the frame, read through its public interface by name:
 * HexPiece neither needs nor bundles one. Without a shader loader every answer is no.
 */
public final class Shaders {
    private static final MethodHandle IN_USE = api("isShaderPackInUse");
    private static final MethodHandle SHADOW = api("isRenderingShadowPass");
    private static final MethodHandle PACK = packName();

    private static String judged;
    private static boolean dimmed;

    private Shaders() {
    }

    /** Whether a shader pack draws the world now. */
    public static boolean inUse() {
        return ask(IN_USE);
    }

    /** Whether the shadow map is being drawn now. */
    public static boolean shadowPass() {
        return ask(SHADOW);
    }

    /**
     * Whether the pack in use shades plain coloured quads as overlays: the Photon shader pack draws every see-through one at a quarter
     * of its strength and in one flat colour, and an effect made of them all but vanishes there. Its textured quads keep both.
     */
    public static boolean plainQuadsDimmed() {
        if (PACK == null || !inUse()) {
            return false;
        }
        try {
            String name = (String) PACK.invokeExact();
            if (name != judged) {
                judged = name;
                dimmed = dims(name);
            }
            return dimmed;
        } catch (Throwable absent) {
            return false;
        }
    }

    /** Whether a pack of this file name is the Photon shader pack or an edit of it. */
    static boolean dims(String pack) {
        return pack != null && pack.toLowerCase(Locale.ROOT).contains("photon");
    }

    private static boolean ask(MethodHandle question) {
        if (question == null) {
            return false;
        }
        try {
            return (boolean) question.invokeExact();
        } catch (Throwable absent) {
            return false;
        }
    }

    private static MethodHandle api(String question) {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            return MethodHandles.publicLookup().findVirtual(api, question, MethodType.methodType(boolean.class)).bindTo(instance);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException absent) {
            return null;
        }
    }

    private static MethodHandle packName() {
        for (String iris : new String[] {"net.irisshaders.iris.Iris", "net.coderbot.iris.Iris"}) {
            try {
                return MethodHandles.publicLookup().findStatic(Class.forName(iris), "getCurrentPackName", MethodType.methodType(String.class));
            } catch (ReflectiveOperationException | LinkageError | RuntimeException absent) {
                // the other name, or no shader loader at all
            }
        }
        return null;
    }
}
