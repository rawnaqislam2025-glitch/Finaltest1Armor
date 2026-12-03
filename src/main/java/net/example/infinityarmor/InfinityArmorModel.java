package net.example.infinityarmor;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;

public class InfinityArmorModel<T extends LivingEntity> extends BipedEntityModel<T> {
    public InfinityArmorModel(float dilation, int textureWidth, int textureHeight) {
        super(dilation, 0.0F, textureWidth, textureHeight);

        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;

        // Head + crown crest + side fins
        this.head = new ModelPart(this, 0, 0);
        this.head.setPivot(0.0F, 0.0F, 0.0F);
        this.head.addCuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, dilation + 0.6F);
        this.head.setTextureOffset(32, 0).addCuboid(-1.5F, -11.0F, -3.0F, 3.0F, 3.0F, 7.0F, dilation + 0.2F);
        this.head.setTextureOffset(0, 16).addCuboid(-5.5F, -7.0F, -2.0F, 1.5F, 5.0F, 5.0F, dilation);
        this.head.setTextureOffset(0, 16).addCuboid(4.0F, -7.0F, -2.0F, 1.5F, 5.0F, 5.0F, dilation, true);

        // Chestplate + chest core + back dorsal fins
        this.body = new ModelPart(this, 16, 16);
        this.body.setPivot(0.0F, 0.0F, 0.0F);
        this.body.addCuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, dilation + 0.65F);
        this.body.setTextureOffset(16, 32).addCuboid(-3.5F, 1.5F, -3.2F, 7.0F, 6.0F, 1.2F, dilation);
        this.body.setTextureOffset(40, 16).addCuboid(-6.5F, 0.5F, 2.2F, 5.0F, 9.0F, 1.0F, dilation);
        this.body.setTextureOffset(40, 16).addCuboid(1.5F, 0.5F, 2.2F, 5.0F, 9.0F, 1.0F, dilation, true);

        // Right arm + shoulder pauldron
        this.rightArm = new ModelPart(this, 40, 16);
        this.rightArm.setPivot(-5.0F, 2.0F, 0.0F);
        this.rightArm.addCuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation + 0.55F);
        this.rightArm.setTextureOffset(0, 32).addCuboid(-4.2F, -3.0F, -2.8F, 5.5F, 4.5F, 5.6F, dilation + 0.3F);

        // Left arm + shoulder pauldron
        this.leftArm = new ModelPart(this, 40, 16);
        this.leftArm.mirror = true;
        this.leftArm.setPivot(5.0F, 2.0F, 0.0F);
        this.leftArm.addCuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation + 0.55F);
        this.leftArm.setTextureOffset(0, 32).addCuboid(-1.3F, -3.0F, -2.8F, 5.5F, 4.5F, 5.6F, dilation + 0.3F, true);

        // Right leg + greave
        this.rightLeg = new ModelPart(this, 0, 16);
        this.rightLeg.setPivot(-1.9F, 12.0F, 0.0F);
        this.rightLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation + 0.5F);
        this.rightLeg.setTextureOffset(0, 48).addCuboid(-2.4F, 4.0F, -2.6F, 4.8F, 5.0F, 5.2F, dilation + 0.2F);

        // Left leg + greave
        this.leftLeg = new ModelPart(this, 0, 16);
        this.leftLeg.mirror = true;
        this.leftLeg.setPivot(1.9F, 12.0F, 0.0F);
        this.leftLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation + 0.5F);
        this.leftLeg.setTextureOffset(0, 48).addCuboid(-2.4F, 4.0F, -2.6F, 4.8F, 5.0F, 5.2F, dilation + 0.2F, true);
    }

    public void setSlotVisibility(EquipmentSlot slot) {
        this.setVisible(false);
        switch (slot) {
            case HEAD:
                this.head.visible = true;
                break;
            case CHEST:
                this.body.visible = true;
                this.rightArm.visible = true;
                this.leftArm.visible = true;
                break;
            case LEGS:
                this.body.visible = true;
                this.rightLeg.visible = true;
                this.leftLeg.visible = true;
                break;
            case FEET:
                this.rightLeg.visible = true;
                this.leftLeg.visible = true;
                break;
            default:
                break;
        }
    }
}
