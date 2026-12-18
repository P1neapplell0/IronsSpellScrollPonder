package com.p1nero.iss_ponder.api;

import com.p1nero.iss_ponder.ISSPonderMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class SafePreviewAdapter implements SpellPreviewAdapter {
    private final ResourceLocation spellId;
    private final SpellPreviewAdapter delegate;
    private final AtomicBoolean failed = new AtomicBoolean();

    protected SafePreviewAdapter(ResourceLocation spellId, SpellPreviewAdapter delegate) {
        this.spellId = Objects.requireNonNull(spellId);
        this.delegate = Objects.requireNonNull(delegate);
    }

    public final boolean failed() {
        return failed.get();
    }

    protected boolean enabled() {
        return true;
    }

    private <T> T invoke(Supplier<T> operation, T fallback) {
        if (failed()) {
            return fallback;
        }
        try {
            return enabled() ? Objects.requireNonNull(operation.get()) : fallback;
        } catch (Exception | LinkageError failure) {
            Throwable cause = AdapterFailures.cause(failure);
            if (failed.compareAndSet(false, true)) {
                ISSPonderMod.LOGGER.warn("Stopped preview adapter for {} ({} {}): {}", spellId,
                        spellId.getNamespace(), AdapterFailures.version(spellId.getNamespace()), cause.toString());
            }
            return fallback;
        }
    }

    private void invoke(Runnable operation) {
        invoke(() -> {
            operation.run();
            return true;
        }, false);
    }

    @Override
    public boolean needsSecondaryTargets() {
        return invoke(() -> delegate.needsSecondaryTargets(), false);
    }

    @Override
    public boolean allowsSimulation() {
        return invoke(() -> delegate.allowsSimulation(), false);
    }

    @Override
    public io.redspace.ironsspellbooks.api.spells.CastSource castSource() {
        return invoke(() -> delegate.castSource(), io.redspace.ironsspellbooks.api.spells.CastSource.COMMAND);
    }

    @Override
    public EntityType<? extends LivingEntity> primaryTargetType() {
        return invoke(() -> delegate.primaryTargetType(), EntityType.ZOMBIE);
    }

    @Override
    public Map<BlockPos, BlockState> initialBlocks(SpellPreviewContext context) {
        return invoke(() -> delegate.initialBlocks(context), Map.of());
    }

    @Override
    public void onSceneReady(SpellPreviewContext context) {
        invoke(() -> delegate.onSceneReady(context));
    }

    @Override
    public void onCastCompleted(SpellPreviewContext context) {
        invoke(() -> delegate.onCastCompleted(context));
    }

    @Override
    public void beforeCast(SpellPreviewContext context) {
        invoke(() -> delegate.beforeCast(context));
    }

    @Override
    public Action tickAfterCast(SpellPreviewContext context) {
        return invoke(() -> delegate.tickAfterCast(context), Action.COMPLETE);
    }

    @Override
    public void beforeRecast(SpellPreviewContext context) {
        invoke(() -> delegate.beforeRecast(context));
    }

    @Override
    public void onSessionClosed(SpellPreviewContext context) {
        invoke(() -> delegate.onSessionClosed(context));
    }
}
