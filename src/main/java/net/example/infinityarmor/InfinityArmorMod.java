package net.example.infinityarmor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class InfinityArmorMod implements ModInitializer {
    public static final String MOD_ID = "infinityarmor";

    public static final Item INFINITY_HELMET = new InfinityArmorItem(
            InfinityArmorMaterial.INSTANCE, EquipmentSlot.HEAD,
            new Item.Settings().group(ItemGroup.COMBAT).fireproof());
    public static final Item INFINITY_CHESTPLATE = new InfinityArmorItem(
            InfinityArmorMaterial.INSTANCE, EquipmentSlot.CHEST,
            new Item.Settings().group(ItemGroup.COMBAT).fireproof());
    public static final Item INFINITY_LEGGINGS = new InfinityArmorItem(
            InfinityArmorMaterial.INSTANCE, EquipmentSlot.LEGS,
            new Item.Settings().group(ItemGroup.COMBAT).fireproof());
    public static final Item INFINITY_BOOTS = new InfinityArmorItem(
            InfinityArmorMaterial.INSTANCE, EquipmentSlot.FEET,
            new Item.Settings().group(ItemGroup.COMBAT).fireproof());

    @Override
    public void onInitialize() {
        Registry.register(Registry.ITEM, new Identifier(MOD_ID, "infinity_helmet"), INFINITY_HELMET);
        Registry.register(Registry.ITEM, new Identifier(MOD_ID, "infinity_chestplate"), INFINITY_CHESTPLATE);
        Registry.register(Registry.ITEM, new Identifier(MOD_ID, "infinity_leggings"), INFINITY_LEGGINGS);
        Registry.register(Registry.ITEM, new Identifier(MOD_ID, "infinity_boots"), INFINITY_BOOTS);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (hasFullSet(player)) {
                    if (player.getHealth() < player.getMaxHealth()) {
                        player.setHealth(player.getMaxHealth());
                    }
                    player.getHungerManager().setFoodLevel(20);
                    player.getHungerManager().setSaturationLevel(20.0F);
                    player.extinguish();

                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 300, 0, true, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 40, 0, true, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, true, false, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 40, 1, true, false, false));

                    if (!player.abilities.allowFlying) {
                        player.abilities.allowFlying = true;
                        player.sendAbilitiesUpdate();
                    }
                }
            }
        });
    }

    public static boolean hasFullSet(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.HEAD).getItem() == INFINITY_HELMET
                && player.getEquippedStack(EquipmentSlot.CHEST).getItem() == INFINITY_CHESTPLATE
                && player.getEquippedStack(EquipmentSlot.LEGS).getItem() == INFINITY_LEGGINGS
                && player.getEquippedStack(EquipmentSlot.FEET).getItem() == INFINITY_BOOTS;
    }
}
