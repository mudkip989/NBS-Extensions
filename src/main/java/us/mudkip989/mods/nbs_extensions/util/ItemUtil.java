package us.mudkip989.mods.nbs_extensions.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import us.mudkip989.mods.nbs_extensions.NBSExtensions;

public class ItemUtil {
    public static void giveCreativeItem(ItemStack item, boolean preferHand) {
        Minecraft mc = NBSExtensions.MC;
        if (mc.player == null || mc.gameMode == null) return;
        NonNullList<ItemStack> inv = mc.player.getInventory().getNonEquipmentItems();


        if (preferHand) {
            if (mc.player.getMainHandItem().isEmpty()) {
//                mc.interactionManager.clickCreativeStack(item, mc.player.getInventory().getSelectedSlot());
                mc.player.getInventory().setItem(mc.player.getInventory().getSelectedSlot(), item);
                mc.getConnection().send(new ServerboundSetCarriedItemPacket(mc.player.getInventory().getSelectedSlot()));
                return;
            }
        }

        for (int index = 0; index < inv.size(); index++) {
            ItemStack i = inv.get(index);
            ItemStack compareItem = i.copy();
            compareItem.setCount(item.getCount());
            if (item == compareItem) {
                while (i.getCount() < i.getMaxStackSize() && item.getCount() > 0) {
                    i.setCount(i.getCount() + 1);
                    item.setCount(item.getCount() - 1);
                }
            } else {
                if (i.getItem() == Items.AIR) {
                    if (index < 9) {
//                        mc.interactionManager.clickCreativeStack(item, index);
                        mc.player.getInventory().setItem(index, item);
                        mc.getConnection().send(new ServerboundSetCarriedItemPacket(index));
                    }
                    inv.set(index, item);

                    return;
                }
            }
        }
    }

}