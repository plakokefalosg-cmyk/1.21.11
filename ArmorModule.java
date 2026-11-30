package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorModule extends Module {
   private static final EquipmentSlot[] ARMOR_SLOTS = {
      EquipmentSlot.HEAD,
      EquipmentSlot.CHEST,
      EquipmentSlot.LEGS,
      EquipmentSlot.FEET
   };

   public ArmorModule() {
      super("armor", "Armor HUD", true, 4, 50);
   }

   @Override
   public void render(Draw d) {
      if (d.mc.player == null) {
         return;
      }
      List<ItemStack> stacks = new ArrayList<>();
      for (EquipmentSlot slot : ARMOR_SLOTS) {
         ItemStack stack = d.mc.player.getEquippedStack(slot);
         if (!stack.isEmpty()) {
            stacks.add(stack);
         }
      }
      int yOffset = 0;
      for (ItemStack stack : stacks) {
         d.item(stack, 0, yOffset);
         if (stack.isDamageable()) {
            int rem = stack.getMaxDamage() - stack.getDamage();
            d.text(String.valueOf(rem), 20, yOffset + 4, this.col());
         }
         yOffset += 18;
      }
   }

   @Override
   public int width(Draw d) {
      return 52;
   }

   @Override
   public int height(Draw d) {
      return 74;
   }
}
