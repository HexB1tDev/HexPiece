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

import com.hexhaki.HexHaki;
import com.hexhaki.piece.sword.SwordSounds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 2.2.9: HexPiece's own sound events ({@code hexhaki:piece.*}, defined in the merged {@code sounds.json}): the Swordsman's, from the
 * web (CC0, OpenGameArt: {@link SwordSounds}); the clashes' and (2.4.6) the evil Conqueror's, the owner's own; (2.6.0) the Conqueror's
 * release explosion, from the web (CC0). Played on the server for everyone near.
 */
public final class PieceSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HexPiece.MODID);
    private static final Map<String, RegistryObject<SoundEvent>> BY_NAME = new HashMap<>();
    /** The Observation rework's dodge (server/ObservationServer.dodge). */
    public static final String DODGE = "piece.haki.dodge";

    static {
        for (String name : SwordSounds.ALL) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 2.3.6: two blows meeting (the owner's own clash sounds, from HexGhoul)
        String clash = com.hexhaki.piece.clash.ClashRules.SOUND;
        BY_NAME.put(clash, SOUNDS.register(clash, () -> SoundEvent.m_262824_(HexHaki.id(clash))));
        // the Rage's roar, a man's and a woman's (haki/RageRoar)
        for (String name : com.hexhaki.piece.haki.RageRoar.SOUNDS) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 2.6.0: the Conqueror's release explosion (CC0 recordings from the web, haki/ConquerorMix); 2.9.5: its charge, held
        for (String explosion : new String[] {com.hexhaki.piece.haki.ConquerorMix.EXPLOSION, com.hexhaki.piece.haki.ConquerorMix.CHARGE,
            com.hexhaki.piece.haki.ConquerorMix.CHARGE_HOLD}) {
            BY_NAME.put(explosion, SOUNDS.register(explosion, () -> SoundEvent.m_262824_(HexHaki.id(explosion))));
        }
        // 4.2.6: the Love Kibble's (Minecraft's sounds, tools/vanilla_sounds.py KIBBLE)
        for (String name : com.hexhaki.piece.haki.ConquerorMix.CLASH) { // 4.4.6: the clash's own
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Conqueror's gust (G tapped: server/ConquerorGust; tools/fruit_sounds.py gust)
        String gust = com.hexhaki.piece.haki.GustRules.SOUND;
        BY_NAME.put(gust, SOUNDS.register(gust, () -> SoundEvent.m_262824_(HexHaki.id(gust))));
        // the Observation rework: the dodge's swish (a CC0 recording, tools/observation_sounds.py)
        BY_NAME.put(DODGE, SOUNDS.register(DODGE, () -> SoundEvent.m_262824_(HexHaki.id(DODGE))));
        // the owner's Progression list: a level gained (progress/ProgressRules.SOUND)
        String levelUp = com.hexhaki.piece.progress.ProgressRules.SOUND;
        BY_NAME.put(levelUp, SOUNDS.register(levelUp, () -> SoundEvent.m_262824_(HexHaki.id(levelUp))));
        for (String name : com.hexhaki.piece.family.KibbleRules.SOUNDS) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // what love sounds like, and a baby's voice (tools/vanilla_sounds.py LOVE)
        for (String name : com.hexhaki.piece.cosy.LoveSounds.ALL) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 5.4.6: the giant sea beasts' (Minecraft's sounds, tools/vanilla_sounds.py BEASTS)
        for (String name : com.hexhaki.piece.beast.BeastRules.sounds()) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 4.6.7: the full forms' cries when hurt (Minecraft's sounds, tools/vanilla_sounds.py FORMS; client/FormPainSounds)
        for (String name : FormPain.SOUNDS) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Mera Mera no Mi's (mera/MeraSounds)
        for (String[] event : com.hexhaki.piece.mera.MeraSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Yami Yami no Mi's (yami/YamiSounds: Minecraft's sounds, tools/vanilla_sounds.py YAMI)
        for (String[] event : com.hexhaki.piece.yami.YamiSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Suna Suna no Mi's (HexB1tDev's Suna pack, input/suna: suna/Suna.SOUNDS)
        for (String name : com.hexhaki.piece.suna.Suna.SOUNDS) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Ryu Ryu no Mi, Model: Allosaurus's own (allo/AlloSounds)
        for (String[] event : com.hexhaki.piece.allo.AlloSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Neko Neko no Mi, Model: Leopard's own (lucci/LucciSounds)
        for (String[] event : com.hexhaki.piece.lucci.LucciSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Ushi Ushi no Mi, Model: Giraffe's own (ushi/UshiSounds)
        for (String[] event : com.hexhaki.piece.ushi.UshiSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Tori Tori no Mi, Model: Phoenix's own (phoenix/ToriSounds)
        for (String[] event : com.hexhaki.piece.phoenix.ToriSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Jiki Jiki no Mi's: its own, and Damned Punk's recordings (jiki/JikiSounds)
        for (String[] event : com.hexhaki.piece.jiki.JikiSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        for (String name : com.hexhaki.piece.jiki.JikiSounds.PUNK) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Gates of Control's (server/WillGates: Minecraft's own sounds, pitched)
        for (String name : com.hexhaki.piece.server.WillGates.SOUNDS) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 4.9.5: the fleet's (fleet/FleetSounds: the cannon a CC0 recording, tools/fleet_sounds.py; the rest Minecraft's own)
        for (String name : com.hexhaki.piece.fleet.FleetSounds.ALL) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Uo Uo no Mi's own, and those other powers play too (dragon/UoSounds)
        for (String[] event : com.hexhaki.piece.dragon.UoSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        for (String name : com.hexhaki.piece.dragon.UoSounds.SHARED) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Pika Pika no Mi's (HexPiece's own, sounds/piece/pika, pika/PikaSounds)
        for (String[] event : com.hexhaki.piece.pika.PikaSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Gura Gura no Mi's (HexPiece's own sounds in piece/quake, under them HexB1tDev's quake recordings: gura/GuraSounds)
        for (String[] event : com.hexhaki.piece.gura.GuraSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 6.1.9: the wildlife's voices (HexPiece's own, sounds/piece/wild, wild/WildSounds)
        for (String name : com.hexhaki.piece.wild.WildSounds.events()) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.1.3: the Magu Magu no Mi's (CC0 recordings from Freesound.org, magu/MaguSounds)
        for (String[] event : com.hexhaki.piece.magu.MaguSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Hie Hie no Mi's (CC0 recordings from Freesound.org, and HexPiece's own in sounds/piece/ice: hie/HieSounds)
        for (String[] event : java.util.stream.Stream.concat(java.util.Arrays.stream(com.hexhaki.piece.hie.HieSounds.EVENTS),
            java.util.Arrays.stream(com.hexhaki.piece.hie.HieSounds.OWN)).toArray(String[][]::new)) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the vaults of the old world (vault/VaultSounds)
        for (String[] event : com.hexhaki.piece.vault.VaultSounds.EVENTS) {
            BY_NAME.put(event[0], SOUNDS.register(event[0], () -> SoundEvent.m_262824_(HexHaki.id(event[0]))));
        }
        // 3.3.4: the Noro Noro no Mi's (CC0 recordings from Freesound.org, noro/NoroSounds)
        for (String[] event : com.hexhaki.piece.noro.NoroSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.3.5: the Supa Supa no Mi's (CC0 recordings from Freesound.org, supa/SupaSounds)
        for (String[] event : com.hexhaki.piece.supa.SupaSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.3.6: the Horo Horo no Mi's (CC0 recordings from Freesound.org, horo/HoroSounds)
        for (String[] event : com.hexhaki.piece.horo.HoroSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.3.7: the Ito Ito no Mi's (CC0 recordings from Freesound.org, ito/ItoSounds)
        for (String[] event : com.hexhaki.piece.ito.ItoSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.5.8: Iron Fist's (ironfist/IronSounds)
        for (String[] event : com.hexhaki.piece.ironfist.IronSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 6.0.5: the fighting styles' own (style/FightSounds)
        for (String[] event : com.hexhaki.piece.style.FightSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.5.5: the Mochi Mochi no Mi's (CC0 recordings from Freesound.org, mochi/MochiSounds)
        for (String[] event : com.hexhaki.piece.mochi.MochiSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 3.8.8: the guns' (CC0 recordings from the web, gun/GunSounds)
        for (String[] event : com.hexhaki.piece.gun.GunSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Kuku Kuku no Mi's (kuku/KukuSounds)
        for (String[] event : com.hexhaki.piece.kuku.KukuSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // the Beri Beri no Mi's (beri/BerrySounds)
        for (String[] event : com.hexhaki.piece.beri.BerrySounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 5.0.7: the lesser fruits' (each one of Minecraft's own: LesserSounds)
        for (String[] event : LesserSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 5.6.2: the legendary bosses' (boss/BossSounds: the roars the owner's, silent until their files come)
        for (String[] event : com.hexhaki.piece.boss.BossSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 5.2.8: the Soru Soru no Mi's (each one of Minecraft's own: soru/SoruSounds)
        for (String[] event : com.hexhaki.piece.soru.SoruSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // 5.0.2: the owner's own recordings' new events (OwnerSounds, tools/owner_sounds.py)
        for (String name : OwnerSounds.ALL) {
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
        // Gear 5's song (HexB1tDev's own music, tools/nika_song.py)
        BY_NAME.put(com.hexhaki.piece.gear.GearSounds.SONG,
            SOUNDS.register(com.hexhaki.piece.gear.GearSounds.SONG, () -> SoundEvent.m_262824_(HexHaki.id(com.hexhaki.piece.gear.GearSounds.SONG))));
        // 3.2.3: the Nika fruit's transformation drums (CC0 recordings from Freesound.org, gear/GearSounds)
        for (String[] event : com.hexhaki.piece.gear.GearSounds.EVENTS) {
            String name = event[0];
            BY_NAME.put(name, SOUNDS.register(name, () -> SoundEvent.m_262824_(HexHaki.id(name))));
        }
    }

    /** 2.8.6: one of HexPiece's own sound events by name, or null (not one of ours, or not registered yet). */
    public static SoundEvent event(String name) {
        RegistryObject<SoundEvent> sound = BY_NAME.get(name);
        return sound == null ? null : sound.get();
    }

    private PieceSounds() {
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }

    /** One beat of a sword ({@link SwordSounds.Beat}) heard where {@code user} is. */
    public static void play(LivingEntity user, SwordSounds.Beat beat) {
        play(user, beat.sound(), beat.volume(), beat.pitch());
    }

    /** 2.3.6: {@code name} heard at a point ({@code near}'s world), by everyone near, at {@code volume} and about {@code pitch}. */
    public static void playAt(LivingEntity near, double x, double y, double z, String name, float volume, float pitch) {
        RegistryObject<SoundEvent> sound = BY_NAME.get(name);
        if (sound == null || near == null) {
            return;
        }
        float vary = 0.95F + near.m_217043_().m_188501_() * 0.1F;
        near.m_9236_().m_6263_(null, x, y, z, sound.get(), SoundSource.PLAYERS, volume, pitch * vary);
    }

    /** {@code name} heard at a place of {@code level}, no one's: by everyone near, at just that pitch. */
    public static void at(net.minecraft.world.level.Level level, double x, double y, double z, String name, float volume, float pitch) {
        RegistryObject<SoundEvent> sound = BY_NAME.get(name);
        if (sound != null) {
            level.m_6263_(null, x, y, z, sound.get(), SoundSource.BLOCKS, volume, pitch);
        }
    }

    /**
     * 2.4.6: {@code name} heard where {@code user} is, by everyone near, at {@code volume} and its own pitch (a voice line is never
     * varied: a varied pitch is another voice).
     */
    public static void voice(LivingEntity user, String name, float volume) {
        RegistryObject<SoundEvent> sound = BY_NAME.get(name);
        if (sound == null || user == null) {
            return;
        }
        user.m_9236_().m_6263_(null, user.m_20185_(), user.m_20186_() + 1.4, user.m_20189_(), sound.get(), SoundSource.PLAYERS, volume, 1.0F);
    }

    /** {@code name} heard where {@code user} is, by everyone near, at {@code volume} and about {@code pitch} (a little varied). */
    public static void play(LivingEntity user, String name, float volume, float pitch) {
        tone(user, name, volume, user == null ? pitch : pitch * (0.95F + user.m_217043_().m_188501_() * 0.1F));
    }

    /** ... at just that pitch: a note of a tune is not varied. */
    public static void tone(LivingEntity user, String name, float volume, float pitch) {
        RegistryObject<SoundEvent> sound = BY_NAME.get(name);
        if (sound == null || user == null) {
            return;
        }
        user.m_9236_().m_6263_(null, user.m_20185_(), user.m_20186_() + 1.0, user.m_20189_(), sound.get(), SoundSource.PLAYERS, volume, pitch);
    }
}
