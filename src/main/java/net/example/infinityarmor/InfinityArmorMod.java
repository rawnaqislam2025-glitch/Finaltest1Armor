package net.example.infinityarmor;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class InfinityArmorMaterial implements ArmorMaterial {
    public static final InfinityArmorMaterial INSTANCE = new InfinityArmorMaterial();
    private static final int[] BASE_DURABILITY = new int[]{13, 15, 16, 11};
    // Indexed by EquipmentSlot.getEntitySlotId(): 0=FEET, 1=LEGS, 2=CHEST, 3=HEAD
    private static final int[] PROTECTION_VALUES = new int[]{10, 20, 16, 10};

    @Override
    public int getDurability(EquipmentSlot slot) {
        return BASE_DURABILITY[slot.getEntitySlotId()] * 100;
    }

    @Override
    public int getProtectionAmount(EquipmentSlot slot) {
        return PROTECTION_VALUES[slot.getEntitySlotId()];
    }

    @Override
    public int getEnchantability() {
        return 30;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.ofItems(Items.NETHER_STAR);
    }

    @Override
    public String getName() {
        return "infinity";
    }

    @Override
    public float getToughness() {
        return 10.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 1.0F;
    }
}
