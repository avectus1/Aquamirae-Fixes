package dev.avectus.aquamiraefixes.mixin;

import dev.avectus.aquamiraefixes.Config;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Safety net for Aquamirae issue #54 (and any other mod that sends infinite/NaN damage):
 * never store NaN/infinite absorption or NaN health, and repair players already saved that way.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityNaNGuardMixin {

    @Shadow public abstract float getHealth();
    @Shadow public abstract float getMaxHealth();
    @Shadow public abstract float getAbsorptionAmount();
    @Shadow public abstract void setAbsorptionAmount(float amount);
    @Shadow public abstract void setHealth(float health);

    @ModifyVariable(method = "setAbsorptionAmount", at = @At("HEAD"), argsOnly = true)
    private float aquamirae_fixes$finiteAbsorption(float amount) {
        if (!Float.isFinite(amount) && Config.get(Config.NAN_HEALTH_FIX)) return 0.0F;
        return amount;
    }

    @ModifyVariable(method = "setHealth", at = @At("HEAD"), argsOnly = true)
    private float aquamirae_fixes$noNaNHealth(float health) {
        if (Float.isNaN(health) && Config.get(Config.NAN_HEALTH_FIX)) {
            float current = getHealth();
            return Float.isNaN(current) ? getMaxHealth() : current;
        }
        return health;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void aquamirae_fixes$repairLoaded(CompoundTag tag, CallbackInfo ci) {
        if (!Config.get(Config.NAN_HEALTH_FIX)) return;
        if (!Float.isFinite(getAbsorptionAmount())) setAbsorptionAmount(0.0F);
        if (Float.isNaN(getHealth())) setHealth(getMaxHealth());
    }
}
