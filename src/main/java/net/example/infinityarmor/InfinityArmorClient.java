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
            List<BakedQuad> chestQuads = new ArrayList<>();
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
                avgX *= 0.25f; // 0..1 block space (0.5 = center)
                avgY *= 0.25f; // 0..2 block space (1.5 = neck, 0.75 = waist)

                // Blockbench model Y: head is 21..32 (1.31..2.0), chest/shoulders 11..28 (0.68..1.75), legs -1..13 (-0.06..0.81)
                if (avgY >= 1.38f && avgX >= 0.15f && avgX <= 0.85f) {
                    headQuads.add(quad);
                } else if (avgY >= 0.72f) {
                    chestQuads.add(quad);
                } else if (avgX >= 0.5f) {
                    rightLegQuads.add(quad);
                } else {
                    leftLegQuads.add(quad);
                }
            }

            VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(ANGLERFISH_TEXTURE));
            M model = this.getContextModel();

            if (hasHead) {
                renderPartQuads(matrices, consumer, model.head, headQuads, 0.0, 1.5, 0.0, light);
            }
            if (hasChest) {
                renderPartQuads(matrices, consumer, model.torso, chestQuads, 0.0, 1.5, 0.0, light);
            }
            if (hasLegs || hasFeet) {
                renderPartQuads(matrices, consumer, model.rightLeg, rightLegQuads, 0.125, 0.75, 0.0, light);
                renderPartQuads(matrices, consumer, model.leftLeg, leftLegQuads, -0.125, 0.75, 0.0, light);
            }
        }

        private void renderPartQuads(
                MatrixStack matrices,
                VertexConsumer consumer,
                ModelPart bone,
                List<BakedQuad> quads,
                double pivotX,
                double pivotY,
                double pivotZ,
                int light
        ) {
            if (quads.isEmpty()) {
                return;
            }
            matrices.push();
            bone.rotate(matrices);
            // Convert from bone-local space back to Blockbench world-origin space (1.5 = 24px neck, 0.75 = 12px hip)
            matrices.multiply(new Quaternion(180.0f, 0.0f, 0.0f, true));
            matrices.translate(-0.5 + pivotX, -pivotY, -0.5 + pivotZ);

            MatrixStack.Entry entry = matrices.peek();
            for (BakedQuad quad : quads) {
                consumer.quad(entry, quad, 1.0f, 1.0f, 1.0f, light, OverlayTexture.DEFAULT_UV);
            }
            matrices.pop();
        }
    }
}
