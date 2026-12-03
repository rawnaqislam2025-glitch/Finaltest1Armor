package net.example.infinityarmor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Quaternion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class InfinityArmorClient implements ClientModInitializer {
    public static final String MOD_ID = "infinityarmor";
    public static final ModelIdentifier ARMOR_MODEL_ID =
            new ModelIdentifier("infinityarmor:anglerfish_armor#inventory");
    public static final Identifier ANGLERFISH_TEXTURE =
            new Identifier("infinityarmor", "textures/block/anglerfish_armor.png");

    private static final Random QUAD_RANDOM = new Random();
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

            List<BakedQuad> quads = new ArrayList<>();
            for (Direction dir : Direction.values()) {
                QUAD_RANDOM.setSeed(42L);
                quads.addAll(bakedModel.getQuads(null, dir, QUAD_RANDOM));
            }
            QUAD_RANDOM.setSeed(42L);
            quads.addAll(bakedModel.getQuads(null, null, QUAD_RANDOM));

            if (quads.isEmpty()) {
                return;
            }

            VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ANGLERFISH_TEXTURE));

            matrices.push();
            if (entity.isInSneakingPose()) {
                matrices.translate(0.0, 0.2, 0.0);
            }
            matrices.multiply(new Quaternion(180.0f, 0.0f, 0.0f, true));
            matrices.translate(-0.5, -1.5, -0.5);

            MatrixStack.Entry entry = matrices.peek();
            for (BakedQuad quad : quads) {
                consumer.quad(entry, quad, 1.0f, 1.0f, 1.0f, light, OverlayTexture.DEFAULT_UV);
            }
            matrices.pop();
        }
    }
}
