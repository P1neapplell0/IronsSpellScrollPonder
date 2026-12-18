package com.p1nero.iss_ponder.mixin;

import com.p1nero.iss_ponder.client.PreviewProjection;
import net.createmod.catnip.levelWrappers.WrappedClientLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WrappedClientLevel.class)
public abstract class ProjectionParticleMixin {
    @Inject(method = {"addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZDDDDDD)V",
            "addAlwaysVisibleParticle(Lnet/minecraft/core/particles/ParticleOptions;ZDDDDDD)V"},
            at = @At("HEAD"), cancellable = true)
    private void issPonder$emitLocalParticle(ParticleOptions particle, boolean forced, double x, double y, double z,
                                             double dx, double dy, double dz, CallbackInfo callback) {
        if (!PreviewProjection.isProjectedClientLevel(this)) return;
        ((ClientLevel) (Object) this).addParticle(particle, x, y, z, dx, dy, dz);
        callback.cancel();
    }
}
