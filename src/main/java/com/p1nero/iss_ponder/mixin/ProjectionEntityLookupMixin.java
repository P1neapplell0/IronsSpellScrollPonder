package com.p1nero.iss_ponder.mixin;

import com.p1nero.iss_ponder.client.PreviewProjection;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WrappedLevel.class)
public abstract class ProjectionEntityLookupMixin {
    @Inject(method = "getEntity(I)Lnet/minecraft/world/entity/Entity;", at = @At("HEAD"), cancellable = true)
    private void issPonder$resolveOwner(int id, CallbackInfoReturnable<Entity> callback) {
        if ((Object) this instanceof PonderLevel level && PreviewProjection.isProjectionLevel(level)) {
            callback.setReturnValue(PreviewProjection.findEntity(id));
        }
    }
}
