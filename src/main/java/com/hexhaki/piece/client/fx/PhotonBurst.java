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

import com.hexhaki.piece.HexPiece;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

/**
 * Plays one of HexPiece's own Photon effect files (assets/hexpiece/fx) at a point of the world, through Photon's FXRuntime by name, so
 * the offline build stays independent of it. Only methods are kept: a resource reload may replace every effect.
 *
 * <p>Two failures are told apart. When Photon's methods are not there, nothing is asked of it again. When one effect cannot be played
 * (a broken file, a resource pack's edit), that effect alone is left out and named once; every other one plays on.
 */
public final class PhotonBurst {
    private static Method get;
    private static Method make;
    private static Method root;
    private static Method position;
    private static Method emit;
    private static Constructor<?> vector;
    private static Class<?> effect;
    private static boolean bound;
    private static boolean absent;
    /** The effects that could not be played, each named once in the log. */
    private static final Set<String> BROKEN = new HashSet<>();

    private PhotonBurst() {
    }

    /** Whether Photon's effects can be played at all. */
    public static boolean ready() {
        if (!bound && !absent) {
            try {
                bind();
                bound = true;
            } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
                absent = true;
                HexPiece.LOGGER.error("HexPiece: Photon's effect files cannot be played; the moves keep their own geometry", failure);
            }
        }
        return bound;
    }

    private static void bind() throws ReflectiveOperationException {
        String photon = "com.lowdragmc.photon.client.";
        Class<?> point = Class.forName("org.joml.Vector3f");
        vector = point.getConstructor(float.class, float.class, float.class);
        effect = Class.forName(photon + "fx.IEffect");
        get = Class.forName(photon + "fx.FXHelper").getMethod("getFX", ResourceLocation.class);
        make = get.getReturnType().getMethod("createRuntime");
        root = make.getReturnType().getMethod("getRoot");
        position = Class.forName(photon + "gameobject.IFXObject").getMethod("updatePos", point);
        emit = make.getReturnType().getMethod("emmit", effect);
    }

    /** Plays assets/hexpiece/fx/{@code path}.fx once at (x, y, z). */
    public static void play(ClientLevel level, String path, double x, double y, double z) {
        if (BROKEN.contains(path) || !ready()) {
            return;
        }
        try {
            Object fx = get.invoke(null, ResourceLocation.m_214293_("hexpiece", path));
            if (fx == null) {
                broken(path, "no such effect");
                return;
            }
            Object runtime = make.invoke(fx);
            position.invoke(root.invoke(runtime), vector.newInstance((float) x, (float) y, (float) z));
            emit.invoke(runtime, anchor(level, path));
        } catch (InvocationTargetException failure) {
            broken(path, String.valueOf(failure.getCause()));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            broken(path, failure.toString());
        }
    }

    /** What an effect is bound to: the level alone. */
    private static Object anchor(ClientLevel level, String path) {
        return Proxy.newProxyInstance(effect.getClassLoader(), new Class<?>[] {effect}, (self, method, args) -> switch (method.getName()) {
            case "getLevel" -> level;
            case "hashCode" -> System.identityHashCode(self);
            case "equals" -> self == args[0];
            case "toString" -> "HexPiece " + path;
            default -> null;
        });
    }

    private static void broken(String path, String why) {
        if (BROKEN.add(path)) {
            HexPiece.LOGGER.error("HexPiece: the Photon effect {} is left out: {}", path, why);
        }
    }

    /** Leaving a world: the next one may come with other resource packs, so the effects left out are tried again. */
    public static void reloaded() {
        BROKEN.clear();
    }
}
