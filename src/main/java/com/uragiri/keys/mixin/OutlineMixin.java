package com.uragiri.keys.mixin;

import com.uragiri.keys.Impersonation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class OutlineMixin {
    @Inject(method = "hasOutline", at = @At("RETURN"), cancellable = true, require = 0)
    private void uragiri$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            return;
        }
        MinecraftClient mc = (MinecraftClient) (Object) this;
        if (mc.player == null || !Impersonation.inTraitorTeam(mc.player)) {
            return;
        }
        if (entity instanceof WanderingTraderEntity && entity.hasCustomName()
                && "闇商人".equals(entity.getCustomName().getString())) {
            cir.setReturnValue(true);
        }
    }
}
