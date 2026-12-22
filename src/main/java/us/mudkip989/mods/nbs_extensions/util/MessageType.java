package us.mudkip989.mods.nbs_extensions.util;

import net.minecraft.ChatFormatting;

public enum MessageType {
    SUCCESS(ChatFormatting.GREEN),
    INFO(ChatFormatting.AQUA),
    ERROR(ChatFormatting.RED);

    public final ChatFormatting formatting;

    MessageType(ChatFormatting formatting) {
        this.formatting = formatting;
    }
}
