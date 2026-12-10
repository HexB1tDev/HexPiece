package com.hexhaki.piece.server;

import com.hexhaki.data.HakiData;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * The owner's Progression list, phase 4 (the owner: "Level 25 — Normal Armament. Level 50 — Visual Haki. Level 100 — Conqueror's Haki.
 * Level 175 — Ryou. Level 250 — Advanced Visual. Level 350 — Advanced Conqueror's Haki ... Reaching the required level does not
 * automatically unlock the power"): each power shut until its quest chain's last stage is done (quest/QuestBook.chain). Armament's switch
 * and the Conqueror's charge refused at the original's own start (PiecePatch's gates: HakiServerController.toggleArmament and
 * beginConqueror), Observation's hold (ObservationServer.hold), the Conqueror's tap (ConquerorGust.begin), Ryou with Armament
 * (RyouServer.afterArmament), the Conqueror's full-power release (ConquerorRelease), Future Sight's extra dodge (ObservationServer.chance);
 * each refusal says which quest opens it. An operator's op mode opens every one.
 */
public final class HakiGates {
    /** When each player was last told a power is shut (not again for a few seconds). */
    private static final Map<UUID, Long> TOLD = new HashMap<>();
    static final long TELL_EVERY = 60L;

    private HakiGates() {
    }

    /** Whether {@code power} (QuestBook's) is open to {@code player}. */
    public static boolean open(ServerPlayer player, String power) {
        if (OpMode.on(player)) {
            return true;
        }
        QuestDef q = QuestBook.unlocking(power);
        return q == null || Quests.done(player).contains(q.id());
    }

    /** True (and told why, now and then) if {@code power} is shut to {@code player}. */
    public static boolean refuse(ServerPlayer player, String power) {
        if (open(player, power)) {
            return false;
        }
        long now = player.m_9236_().m_46467_();
        Long last = TOLD.get(player.m_20148_());
        if (last == null || now - last >= TELL_EVERY || now < last) {
            TOLD.put(player.m_20148_(), now);
            QuestDef first = QuestBook.first(power);
            String name = first == null ? power : first.about().substring(first.about().lastIndexOf('(') + 1, first.about().indexOf(','));
            player.m_5661_(Component.m_237113_("§c" + name + " is not yours yet:§r its quests open at level "
                + (first == null ? 1 : first.level()) + " (your log, P: Quests)."), true);
        }
        return true;
    }

    /** PiecePatch, the head of the original's toggleArmament: true stops it (switching Armament off is always allowed). */
    public static boolean armamentLocked(ServerPlayer player) {
        return !HakiData.flag(player, "armamentOn") && refuse(player, QuestBook.ARMAMENT);
    }

    /** PiecePatch, the head of the original's beginConqueror: true stops the charge. */
    public static boolean conquerorLocked(ServerPlayer player) {
        return refuse(player, QuestBook.CONQUEROR);
    }
}
