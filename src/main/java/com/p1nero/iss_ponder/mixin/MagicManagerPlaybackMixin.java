package com.p1nero.iss_ponder.mixin;

import com.p1nero.iss_ponder.server.PreviewSessionManager;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Consumer;

@Mixin(value = MagicManager.class, remap = false)
public abstract class MagicManagerPlaybackMixin {
    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"), index = 0, require = 0)
    private Consumer<Player> issPonder$skipPausedCasters(Consumer<Player> advance) {
        if (!PreviewSessionManager.hasPausedSession()) return advance;
        return player -> {
            if (!PreviewSessionManager.isPausedEntity(player)) advance.accept(player);
        };
    }
}
