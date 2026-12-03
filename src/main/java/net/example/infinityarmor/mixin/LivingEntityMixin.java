package net.example.infinityarmor.mixin;

import net.example.infinityarmor.InfinityArmorMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void infinityarmor$cancelDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) (Object) this;
            if (InfinityArmorMod.hasFullSet(player)) {
                player.setVelocity(0.0, 0.0, 0.0);
                player.velocityModified = true;
                player.fallDistance = 0.0F;
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "takeKnockback", at = @At("HEAD"), cancellable = true)
    private void infinityarmor$cancelKnockback(float strength, double x, double z, CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) (Object) this;
            if (InfinityArmorMod.hasFullSet(player)) {
                player.setVelocity(0.0, 0.0, 0.0);
                player.velocityModified = true;
                ci.cancel();
            }
        }
    }

    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void infinityarmor$cancelKill(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) (Object) this;
            if (InfinityArmorMod.hasFullSet(player)) {
                player.setHealth(player.getMaxHealth());
                ci.cancel();
            }
        }
    }
}
