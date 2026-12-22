package us.mudkip989.mods.nbs_extensions.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import us.mudkip989.mods.nbs_extensions.NBSExtensions;

public class MessageUtil {

    public static void send(String message) {
        send(message, MessageType.INFO);
    }

    public static void send(String message, MessageType messageType) {
        if (NBSExtensions.MC.player == null) return;

        NBSExtensions.MC.player.sendSystemMessage(
                Component.literal("» ").withStyle(s -> s.withColor(messageType.formatting).withBold(true))
                        .append(Component.literal(message).withStyle(s -> s.withColor(ChatFormatting.WHITE).withBold(false)))
        );

        if (messageType == MessageType.ERROR)
            NBSExtensions.MC.player.playSound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.0F, 0.5F);
    }
}
