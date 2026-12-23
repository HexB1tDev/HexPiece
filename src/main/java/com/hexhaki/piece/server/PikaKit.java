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
package com.hexhaki.piece.server;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.FruitServer;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

/**
 * 2.7.8 (the owner: "better the Lightfruit in every way, make it cooler, more dramatic, better animations, fix broken areas of it (its
 * terrible in every single way). Do a deep research about Kizaru One piece, copy his moves and how he uses them exactly."): the Pika
 * Pika no Mi rebuilt after Borsalino, in place of the original's LightKit (HexPiece registers it over it). His moves as he uses them:
 * kicks at the speed of light, lasers from a fingertip, Yata no Kagami (light formed between the hands, and he goes along it),
 * Yasakani no Magatama (up in the air, arms crossed, a torrent of light from both hands), Ama no Murakumo (a sword of solid light),
 * "have you ever been kicked at the speed of light?", and Egghead's clones of light. Keys as the owner set them for every fruit (Z X
 * C V B, the attack and use buttons). The Logia body (blows pass through as light unless coated in Armament) is the original's
 * FruitServer's; this kit adds the flash and the moves (server/PikaMoves); 2.9.9: no flight (only Z, as light).
 */
public final class PikaKit extends FruitKit {
    public static final FruitMove LASER = new FruitMove("Laser", "[RMB]", 0, "pika_laser",
        "A laser off the fingertip that blows up where it strikes. Held, a beam that burns through everything in its way.");
    public static final FruitMove YATA = new FruitMove("Yata no Kagami", "[Z] hold", 0, "pika_yata",
        "The body becomes light and goes as a beam, reflected off every block and the sea, for as long as Z is held. Whoever it"
            + " meets is kicked out of the light and knocked down.");
    public static final FruitMove YASAKANI = new FruitMove("Yasakani no Magatama", "[X] hold", 0, "pika_yasakani",
        "Held, up into the air: a torrent of slugs of light bursts over the ground in sight. Sneak brings it all down on one"
            + " foe.");
    public static final FruitMove MURAKUMO = new FruitMove("Ama no Murakumo", "[C]", 0, "pika_lunge",
        "A sword of solid light and a flight straight through the foe in sight, cutting everyone the blade passes and ending in"
            + " a wave of light.");
    public static final FruitMove LIGHT_KICK = new FruitMove("Speed of Light Kick", "[V] hold", 0, "pika_light_kick",
        "Gone as light and out of it behind the foe in sight, with a kick that sends them across the field. Held longer, it"
            + " lands harder. With no foe there, a beam leaves the leg.");
    public static final FruitMove CLONES = new FruitMove("Yasakani no Magatama: Clones", "[B]", 0, "pika_clones",
        "As at Egghead: the light thrown out of the body and every bead of it a Borsalino of light, each flying at someone near with a"
            + " sword of light, cutting, and bursting.");
    public static final FruitMove BODY = new FruitMove("Body of Light", "passive", 0, null,
        "A Logia: blows and shots without Armament pass through as light, and no fall ever hurts. The sea takes it away.");
    public static final List<FruitMove> MOVES = List.of(LASER, YATA, YASAKANI, MURAKUMO, LIGHT_KICK, CLONES, BODY);

    @Override
    public Fruit fruit() {
        return Fruit.PIKA;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    /** {@code kind}: 0 a quick key down, 1 up, 2 the attack button (again every 5 ticks while held), 3 the use button down, 4 up. */
    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        switch (kind) {
            case 0 -> PikaMoves.press(player, ability, flags);
            case 1 -> PikaMoves.release(player, ability);
            case 2 -> PikaMoves.attack(player, flags);
            case 3 -> PikaMoves.use(player, flags);
            case 4 -> PikaMoves.useUp(player);
            default -> {
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        PikaMoves.tick(player);
    }

    /**
     * The flight the original gave the Light fruit (double-tap jump). 2.9.9 (the owner: "why can light fly? The only flight should be
     * through Z."): never given any more; called with false to take away what an older version gave.
     */
    static void flight(ServerPlayer player, boolean on) {
        if (player.m_7500_() || player.m_5833_()) {
            return;
        }
        var abilities = player.m_150110_();
        if (abilities.f_35936_ == on) {
            return;
        }
        abilities.f_35936_ = on;
        if (!on) {
            abilities.f_35935_ = false;
        }
        abilities.m_35943_(on ? 0.075F : 0.05F);
        player.m_6885_();
    }

    @Override
    public void granted(ServerPlayer player) {
        flight(player, false);
    }

    @Override
    public void removed(ServerPlayer player) {
        PikaMoves.forget(player);
        flight(player, false);
    }

    @Override
    public void cancel(ServerPlayer player) {
        PikaMoves.forget(player);
    }

    /** A blow passed through the body of light: a flash where it went through. */
    @Override
    public void dodged(ServerPlayer player, DamageSource source) {
        PikaMoves.dodged(player, source);
    }

    /** Light takes no fall and no wall. */
    @Override
    public boolean immune(ServerPlayer player, DamageSource source) {
        return source.m_276093_(DamageTypes.f_268671_) || source.m_276093_(DamageTypes.f_268576_);
    }

    @Override
    public void reset() {
        PikaMoves.clear();
    }
}
