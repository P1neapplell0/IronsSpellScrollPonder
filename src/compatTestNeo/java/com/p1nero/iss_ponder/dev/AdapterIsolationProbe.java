package com.p1nero.iss_ponder.dev;

import com.p1nero.iss_ponder.api.AdapterFailures;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewAdapters;
import com.p1nero.iss_ponder.compat.CompatModule;
import com.p1nero.iss_ponder.compat.ExperimentalCompat;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.resources.ResourceLocation;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public final class AdapterIsolationProbe {
    private AdapterIsolationProbe() {
    }

    public static final class PartialProvider extends CompatModule {
        public PartialProvider() {
            super("test", "test");
            rule("first", "unused", () -> new SpellPreviewAdapter() {});
            throw new NoSuchMethodError("iss_probe missing constructor dependency");
        }
    }

    public static void verify() throws ReflectiveOperationException {
        var discover = ExperimentalCompat.class.getDeclaredMethod("discover", String.class, String.class, String.class);
        discover.setAccessible(true);
        for (String provider : new String[]{"iss_probe.Missing", PartialProvider.class.getName()}) {
            require(((Optional<?>) discover.invoke(null, "iss_probe", "test", provider)).isEmpty());
        }
        var spell = SpellRegistry.getSpell(ResourceLocation.parse("irons_spellbooks:fireball"));
        String implementation = spell.getClass().getName();
        AtomicInteger factories = new AtomicInteger();
        AtomicInteger hooks = new AtomicInteger();
        CompatModule module = new CompatModule("test", "test") {{
            rule("iss_probe_factory", implementation, () -> {
                factories.incrementAndGet();
                throw new NoClassDefFoundError("removed API");
            });
            rule("iss_probe_hook", implementation, () -> new SpellPreviewAdapter() {
                @Override
                public boolean allowsSimulation() {
                    hooks.incrementAndGet();
                    throw new AbstractMethodError("changed ABI");
                }
            });
            rule("iss_probe_ok", implementation, () -> new SpellPreviewAdapter() {});
        }};
        require(!module.supports("future"));
        require(ExperimentalCompat.find(ResourceLocation.parse("legendary_spellbooks:flame_eater")) == null);
        var factoryId = ResourceLocation.parse("legendary_spellbooks:iss_probe_factory");
        var hookId = ResourceLocation.parse("legendary_spellbooks:iss_probe_hook");
        require(module.find(factoryId, spell) == null && module.find(factoryId, spell) == null && factories.get() == 1);
        var broken = module.find(hookId, spell);
        require(!broken.allowsSimulation() && !broken.allowsSimulation() && hooks.get() == 1);
        require(module.find(hookId, spell) == null);
        require(module.find(ResourceLocation.parse("legendary_spellbooks:iss_probe_ok"), spell).allowsSimulation());
        var explicit = ResourceLocation.parse("iss_probe:explicit");
        var adapter = new SpellPreviewAdapter() {
            @Override
            public boolean allowsSimulation() {
                throw new IllegalArgumentException("incompatible hook");
            }
        };
        SpellPreviewAdapters.register(explicit, adapter);
        require(SpellPreviewAdapters.get(explicit) == adapter);
        require(!SpellPreviewAdapters.forSimulation(explicit, spell).allowsSimulation());
        StackOverflowError fatal = new StackOverflowError("iss_probe synthetic fatal");
        try {
            AdapterFailures.cause(new InvocationTargetException(fatal));
            throw new IllegalStateException("Fatal error swallowed");
        } catch (StackOverflowError propagated) {
            if (propagated != fatal) throw propagated;
        }
    }

    private static void require(boolean condition) {
        if (!condition) throw new IllegalStateException("Adapter isolation assertion failed");
    }
}
