package com.uragiri.keys.mixin;

import com.uragiri.keys.Impersonation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class SkinMixin {
    private static final SkinTextures GAG_A = new SkinTextures(
            Identifier.of("uragiri_keys", "textures/skin/gag_a.png"), null, null, null,
            SkinTextures.Model.WIDE, false);
    private static final SkinTextures GAG_B = new SkinTextures(
            Identifier.of("uragiri_keys", "textures/skin/gag_b.png"), null, null, null,
            SkinTextures.Model.WIDE, false);

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true, require = 0)
    private void uragiri$skin(CallbackInfoReturnable<SkinTextures> cir) {
        int gag = Impersonation.gagSkin();
        if (gag > 0) {
            cir.setReturnValue(gag == 2 ? GAG_B : GAG_A);
            return;
        }
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        AbstractClientPlayerEntity target = Impersonation.findTarget(self);
        if (target == null) {
            return;
        }
        ClientPlayNetworkHandler handler = MinecraftClient.getInstance().getNetworkHandler();
        if (handler == null) {
            return;
        }
        PlayerListEntry entry = handler.getPlayerListEntry(target.getUuid());
        if (entry != null) {
            cir.setReturnValue(entry.getSkinTextures());
        }
    }
}
