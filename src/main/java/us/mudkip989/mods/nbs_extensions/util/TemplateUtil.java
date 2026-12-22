package us.mudkip989.mods.nbs_extensions.util;

import us.mudkip989.mods.nbs_extensions.NBSExtensions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class TemplateUtil {

    public static final int VERSION = 1;

    public static void applyRawTemplateNBT(ItemStack stack, String name, String author, String codeData) {
        applyRawTemplateNBT(stack, Component.literal(name).withStyle(u -> u.withItalic(false)), author, codeData, VERSION);
    }

    public static void applyRawTemplateNBT(ItemStack stack, Component name, String author, String codeData) {
        applyRawTemplateNBT(stack, name, author, codeData, VERSION);
    }

    public static void applyRawTemplateNBT(ItemStack stack, Component name, String author, String codeData, int version) {
        CompoundTag publicBukkitNBT = new CompoundTag();
        CompoundTag itemNBT = new CompoundTag();
        CompoundTag codeNBT = new CompoundTag();


        codeNBT.putString("name", name.getString());
        codeNBT.putString("author", author);
        codeNBT.putString("code", codeData);
        codeNBT.putInt("version", version);

        // Apply the template data to the item.
        publicBukkitNBT.putString("hypercube:codetemplatedata", codeNBT.toString());

        // Assign the bukkit container to the item. (Contains the template data)
        itemNBT.put("PublicBukkitValues", publicBukkitNBT);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(itemNBT));
        stack.set(DataComponents.CUSTOM_NAME, name);

//        stack.set(itemNBT);
//        stack.setCustomName(name);

    }


    public static void compressTemplateNBT(ItemStack stack, String name, String author, String template) {
        try {
            byte[] b64 = CompressionUtil.toBase64(CompressionUtil.toGZIP(template.getBytes(StandardCharsets.UTF_8)));
            String exported = new String(b64);
            applyRawTemplateNBT(stack, name, author, exported);
        } catch (IOException e) {
            NBSExtensions.LOGGER.error("Failed to compress template data", e);
        }

    }

//    public static JsonObject read(ItemStack stack) {
//        NbtCompound tag = stack.getNbt();
//        NbtCompound publicBukkitNBT = tag.getCompound("PublicBukkitValues");
//        String template = publicBukkitNBT.getString("hypercube:codetemplatedata");
//        return JsonParser.parseString(template).getAsJsonObject();
//    }

//    public static boolean isTemplate(ItemStack stack) {
//        if (stack == null || stack.isEmpty()) {
//            return false;
//        }
//
//        NbtCompound tag = stack.getNbt();
//        if (tag == null) {
//            return false;
//        }
//
//        NbtCompound publicBukkitNBT = tag.getCompound("PublicBukkitValues");
//        if (publicBukkitNBT == null) {
//            return false;
//        }
//
//        return publicBukkitNBT.getString("hypercube:codetemplatedata").length() > 0;
//    }
}
