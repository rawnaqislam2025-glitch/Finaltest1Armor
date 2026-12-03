package net.example.infinityarmor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class InfinityArmorMod implements ModInitializer {
    public static final String MOD_ID = "infinityarmor";

    public static final Item INFINITY_HELMET = registerItem(
            "infinity_helmet",
            new InfinityArmorItem(InfinityArmorMaterial.INSTANCE, EquipmentSlot.HEAD, createSettings())
    );
    public static final Item INFINITY_CHESTPLATE = registerItem(
            "infinity_chestplate",
            new InfinityArmorItem(InfinityArmorMaterial.INSTANCE, EquipmentSlot.CHEST, createSettings())
    );
    public static final Item INFINITY_LEGGINGS = registerItem(
            "infinity_leggings",
            new InfinityArmorItem(InfinityArmorMaterial.INSTANCE, EquipmentSlot.LEGS, createSettings())
    );
    public static final Item INFINITY_BOOTS = registerItem(
            "infinity_boots",
            new InfinityArmorItem(InfinityArmorMaterial.INSTANCE, EquipmentSlot.FEET, createSettings())
    );

    private static Item.Settings createSettings() {
        return new Item.Settings().group(ItemGroup.COMBAT).fireproof();
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registry.ITEM, new Identifier(MOD_ID, name), item);
    }

    public static boolean hasFullSet(PlayerEntity player) {
        if (player == null) {
            return false;
        }
        return player.getEquippedStack(EquipmentSlot.HEAD).getItem() == INFINITY_HELMET
                && player.getEquippedStack(EquipmentSlot.CHEST).getItem() == INFINITY_CHESTPLATE
                && player.getEquippedStack(EquipmentSlot.LEGS).getItem() == INFINITY_LEGGINGS
                && player.getEquippedStack(EquipmentSlot.FEET).getItem() == INFINITY_BOOTS;
    }

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (PlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (hasFullSet(player)) {
                    player.setHealth(player.getMaxHealth());
                    player.getHungerManager().setFoodLevel(20);
                    player.getHungerManager().setSaturationLevel(20.0f);
                    player.extinguish();

                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, false, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 260, 0, false, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 260, 0, false, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 1, false, false, false));

                    if (!player.abilities.allowFlying) {
                        player.abilities.allowFlying = true;
                        player.sendAbilitiesUpdate();
                    }
                } else if (!player.isCreative() && !player.isSpectator() && player.abilities.allowFlying) {
                    player.abilities.allowFlying = false;
                    player.abilities.flying = false;
                    player.sendAbilitiesUpdate();
                }
            }
        });
    }
}
