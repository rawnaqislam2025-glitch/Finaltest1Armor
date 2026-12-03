package net.example.infinityarmor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class InfinityArmorClient implements ClientModInitializer {
    public static final String MOD_ID = "infinityarmor";
    public static final Identifier ARMOR_MODEL_ID =
            new Identifier(MOD_ID, "item/anglerfish_armor");
    public static final Identifier ARMOR_TEXTURE_ID =
            new Identifier(MOD_ID, "textures/block/anglerfish_armor.png");

    @Override
    public void onInitializeClient() {
        // Ensures the standalone item/anglerfish_armor JSON is baked by BakedModelManager
        ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, out) -> out.accept(ARMOR_MODEL_ID));

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer) {
                @SuppressWarnings("unchecked")
                FeatureRendererContext<LivingEntity, BipedEntityModel<LivingEntity>> bipedContext =
                        (FeatureRendererContext<LivingEntity, BipedEntityModel<LivingEntity>>) entityRenderer;
                registrationHelper.register(new AnglerfishArmorFeatureRenderer<>(bipedContext));
            }
        });
    }

    public static boolean isInfinityArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof InfinityArmorItem;
    }

    public static class AnglerfishArmorFeatureRenderer<T extends LivingEntity, M extends BipedEntityModel<T>>
            extends FeatureRenderer<T, M> {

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
            boolean hasHead = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.HEAD));
            boolean hasChest = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.CHEST));
            boolean hasLegs = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.LEGS));
            boolean hasFeet = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.FEET));

            if (!hasHead && !hasChest && !hasLegs && !hasFeet) {
                return;
            }

            BakedModel bakedModel = MinecraftClient.getInstance().getBakedModelManager().getModel(ARMOR_MODEL_ID);
            if (bakedModel == null) {
                return;
            }

            VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ARMOR_TEXTURE_ID));

            matrices.push();
            // Align Blockbench 0..16 model space (y from -1 to 32) onto player model space
            matrices.scale(1.0f / 16.0f, 1.0f / 16.0f, 1.0f / 16.0f);
            matrices.multiply(Vector3f.POSITIVE_Z.getDegreesQuaternion(180.0f));
            matrices.translate(-8.0f, -24.0f, -8.0f);

            MinecraftClient.getInstance().getBlockRenderManager().getModelRenderer().render(
                    matrices.peek(),
                    consumer,
                    null,
                    bakedModel,
                    1.0f,
                    1.0f,
                    1.0f,
                    light,
                    OverlayTexture.DEFAULT_UV
            );
            matrices.pop();
        }
    }
}
