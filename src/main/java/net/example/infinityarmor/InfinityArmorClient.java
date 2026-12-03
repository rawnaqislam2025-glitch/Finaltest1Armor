package net.example.infinityarmor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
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
            boolean hasHead = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.HEAD));
            boolean hasChest = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.CHEST));
            boolean hasLegs = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.LEGS));
            boolean hasFeet = isInfinityArmor(entity.getEquippedStack(EquipmentSlot.FEET));

            if (!hasHead && !hasChest && !hasLegs && !hasFeet) {
                return;
            }

            BakedModel bakedModel = getArmorBakedModel();
            if (bakedModel == null) {
                return;
            }

            List<BakedQuad> allQuads = new ArrayList<>();
            for (Direction dir : Direction.values()) {
                QUAD_RANDOM.setSeed(42L);
                allQuads.addAll(bakedModel.getQuads(null, dir, QUAD_RANDOM));
            }
            QUAD_RANDOM.setSeed(42L);
            allQuads.addAll(bakedModel.getQuads(null, null, QUAD_RANDOM));

            if (allQuads.isEmpty()) {
                return;
            }

            List<BakedQuad> headQuads = new ArrayList<>();
            List<BakedQuad> bodyQuads = new ArrayList<>();
            List<BakedQuad> rightLegQuads = new ArrayList<>();
            List<BakedQuad> leftLegQuads = new ArrayList<>();

            for (BakedQuad quad : allQuads) {
                int[] data = quad.getVertexData();
                float avgX = 0f;
                float avgY = 0f;
                for (int i = 0; i < 4; i++) {
                    int offset = i * 8;
                    avgX += Float.intBitsToFloat(data[offset]);
                    avgY += Float.intBitsToFloat(data[offset + 1]);
                }
                avgX *= 0.25f;
                avgY *= 0.25f;

                if (avgY >= 1.35f) {
                    headQuads.add(quad);
                } else if (avgY >= 0.75f) {
                    bodyQuads.add(quad);
                } else if (avgX >= 0.5f) {
                    rightLegQuads.add(quad);
                } else {
                    leftLegQuads.add(quad);
                }
            }

            VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ANGLERFISH_TEXTURE));
            M model = this.getContextModel();

            // ModelPart space uses 16 units per block, with Y down and origin at bone pivot
            if (hasHead) {
                renderBoneQuads(matrices, consumer, model.head, headQuads, -8.0, -24.0, -8.0, light);
            }
            if (hasChest) {
                renderBoneQuads(matrices, consumer, model.body, bodyQuads, -8.0, -24.0, -8.0, light);
            }
            if (hasLegs || hasFeet) {
                renderBoneQuads(matrices, consumer, model.rightLeg, rightLegQuads, -6.0, -12.0, -8.0, light);
                renderBoneQuads(matrices, consumer, model.leftLeg, leftLegQuads, -10.0, -12.0, -8.0, light);
            }
        }

        private void renderBoneQuads(
                MatrixStack matrices,
                VertexConsumer consumer,
                ModelPart bone,
                List<BakedQuad> quads,
                double pixelOffsetX,
                double pixelOffsetY,
                double pixelOffsetZ,
                int light
        ) {
            if (quads.isEmpty()) {
                return;
            }
            matrices.push();
            bone.rotate(matrices);
            // BakedQuad vertices are in block units (0..1); scale to 16px model units and flip Y
            matrices.scale(16.0f, -16.0f, 16.0f);
            matrices.translate(pixelOffsetX / 16.0, pixelOffsetY / 16.0, pixelOffsetZ / 16.0);

            MatrixStack.Entry entry = matrices.peek();
            for (BakedQuad quad : quads) {
                consumer.quad(entry, quad, 1.0f, 1.0f, 1.0f, light, OverlayTexture.DEFAULT_UV);
            }
            matrices.pop();
        }
    }
}
