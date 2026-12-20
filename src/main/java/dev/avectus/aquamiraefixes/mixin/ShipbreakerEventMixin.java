package dev.avectus.aquamiraefixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.avectus.aquamiraefixes.Config;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Aquamirae issue #54: the Shipbreaker deals Float.MAX_VALUE damage. Any mod that multiplies
 * that damage turns it into Infinity, and vanilla's absorption math then does
 * Infinity - Infinity = NaN, which breaks the player instead of killing them.
 * Use a huge but finite amount: still lethal, but it can't overflow.
 */
@Pseudo
@Mixin(targets = "dev.obscuria.aquamirae.server.event.ShipbreakerEvent", remap = false)
public abstract class ShipbreakerEventMixin {

    private static final float LETHAL_DAMAGE = 1.0E30F;

    @WrapOperation(
            method = "killEntitiesNear",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
                    remap = true),
            require = 0)
    private boolean aquamirae_fixes$finiteDamage(LivingEntity entity, DamageSource source, float amount, Operation<Boolean> original) {
        if (Config.get(Config.NAN_HEALTH_FIX) && amount > LETHAL_DAMAGE) amount = LETHAL_DAMAGE;
        return original.call(entity, source, amount);
    }
}
