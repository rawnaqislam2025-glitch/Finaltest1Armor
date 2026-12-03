package net.example.infinityarmor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class InfinityArmorClient implements ClientModInitializer {
    public static final String MOD_ID = "infinityarmor";
    public static final Identifier ARMOR_TEXTURE =
            new Identifier("minecraft", "textures/models/armor/infinity_layer_1.png");
    public static final Identifier LEGS_TEXTURE =
            new Identifier("minecraft", "textures/models/armor/infinity_layer_2.png");

    @Override
    public void onInitializeClient() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof LivingEntityRenderer<?, ?>) {
                LivingEntityRenderer<?, ?> livingRenderer = (LivingEntityRenderer<?, ?>) entityRenderer;
                if (livingRenderer.getModel() instanceof BipedEntityModel<?>) {
                    @SuppressWarnings("unchecked")
                    FeatureRendererContext<LivingEntity, BipedEntityModel<LivingEntity>> bipedContext =
                            (FeatureRendererContext<LivingEntity, BipedEntityModel<LivingEntity>>) livingRenderer;
                    registrationHelper.register(new AnglerfishArmorFeatureRenderer<>(bipedContext));
                }
            }
        });
    }

    public static boolean isInfinityArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof InfinityArmorItem;
    }

    public static class AnglerfishArmorFeatureRenderer<T extends LivingEntity, M extends BipedEntityModel<T>>
            extends FeatureRenderer<T, M> {

        private final InfinityArmorModel<T> mainArmorModel = new InfinityArmorModel<>(0.5F, 64, 32);
        private final InfinityArmorModel<T> leggingsModel = new InfinityArmorModel<>(0.25F, 64, 32);

        public AnglerfishArmorFeatureRenderer(FeatureRendererContext<T, M> context) {
            super(context);
        }

        @Override
        public void render(
                MatrixStack matrices,
                VertexConsumerProvider vertexConsumers,
                int light,
                T entity,
                float limbAngle,
                float limbDistance,
                float tickDelta,
                float animationProgress,
                float headYaw,
                float headPitch
        ) {
            renderArmorSlot(matrices, vertexConsumers, entity, EquipmentSlot.CHEST, light);
            renderArmorSlot(matrices, vertexConsumers, entity, EquipmentSlot.LEGS, light);
            renderArmorSlot(matrices, vertexConsumers, entity, EquipmentSlot.FEET, light);
            renderArmorSlot(matrices, vertexConsumers, entity, EquipmentSlot.HEAD, light);
        }

        private void renderArmorSlot(
                MatrixStack matrices,
                VertexConsumerProvider vertexConsumers,
                T entity,
                EquipmentSlot slot,
                int light
        ) {
            ItemStack stack = entity.getEquippedStack(slot);
            if (!isInfinityArmor(stack)) {
                return;
            }

            boolean isLegs = (slot == EquipmentSlot.LEGS);
            InfinityArmorModel<T> armorModel = isLegs ? leggingsModel : mainArmorModel;
            Identifier texture = isLegs ? LEGS_TEXTURE : ARMOR_TEXTURE;

            this.getContextModel().setAttributes(armorModel);
            armorModel.setSlotVisibility(slot);

            int fullBright = 15728880;
            VertexConsumer consumer = ItemRenderer.getArmorGlintConsumer(
                    vertexConsumers,
                    RenderLayer.getArmorCutoutNoCull(texture),
                    false,
                    stack.hasGlint()
            );

            armorModel.render(matrices, consumer, fullBright, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
