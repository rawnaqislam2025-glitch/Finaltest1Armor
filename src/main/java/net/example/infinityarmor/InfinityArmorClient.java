package net.example.infinityarmor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Quaternion;

public class InfinityArmorClient implements ClientModInitializer {
    public static final String MOD_ID = "infinityarmor";
    public static final ModelIdentifier ARMOR_MODEL_ID =
            new ModelIdentifier(new Identifier(MOD_ID, "item/anglerfish_armor"), "inventory");

    private static boolean loggedMissingModel = false;

    @Override
    public void onInitializeClient() {
        ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, out) -> out.accept(ARMOR_MODEL_ID));
    }

    public static boolean isInfinityArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof InfinityArmorItem;
    }

    public static BakedModel getArmorBakedModel() {
        MinecraftClient client = MinecraftClient.getInstance();
        BakedModel missing = client.getBakedModelManager().getMissingModel();
        BakedModel model = client.getBakedModelManager().getModel(ARMOR_MODEL_ID);
        if (model == null || model == missing) {
            if (!loggedMissingModel) {
                loggedMissingModel = true;
                System.err.println("[InfinityArmor] Missing baked model: " + ARMOR_MODEL_ID);
            }
            return null;
        }
        return model;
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
            boolean equipped = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.HEAD))
                    || isInfinityArmor(entity.getEquippedStack(EquipmentSlot.CHEST))
                    || isInfinityArmor(entity.getEquippedStack(EquipmentSlot.LEGS))
                    || isInfinityArmor(entity.getEquippedStack(EquipmentSlot.FEET));

            if (!equipped) {
                return;
            }

            BakedModel bakedModel = getArmorBakedModel();
            if (bakedModel == null) {
                return;
            }

            VertexConsumer consumer = vertexConsumers.getBuffer(TexturedRenderLayers.getEntityCutout());

            matrices.push();
            if (entity.isInSneakingPose()) {
                matrices.translate(0.0, 0.2, 0.0);
            }
            matrices.scale(1.0f / 16.0f, 1.0f / 16.0f, 1.0f / 16.0f);
            matrices.multiply(new Quaternion(0.0f, 0.0f, 180.0f, true));
            matrices.translate(-8.0f, -24.0f, -8.0f);

            MinecraftClient.getInstance().getItemRenderer().renderBakedItemModel(
                    bakedModel,
                    ItemStack.EMPTY,
                    light,
                    OverlayTexture.DEFAULT_UV,
                    matrices,
                    consumer
            );
            matrices.pop();
        }
    }
}
