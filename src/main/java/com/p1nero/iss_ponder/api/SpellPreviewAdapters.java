package com.p1nero.iss_ponder.api;

import com.p1nero.iss_ponder.compat.ExperimentalCompat;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Public registry for add-ons that need to correct a spell's automated preview. */
public final class SpellPreviewAdapters {
    private static final SpellPreviewAdapter DEFAULT = new SpellPreviewAdapter() {
    };
    private static final Map<ResourceLocation, Registration> ADAPTERS = new ConcurrentHashMap<>();

    private record Registration(SpellPreviewAdapter adapter, SafePreviewAdapter guarded) {
    }

    private SpellPreviewAdapters() {
    }

    public static void register(ResourceLocation spellId, SpellPreviewAdapter adapter) {
        Objects.requireNonNull(spellId);
        ADAPTERS.put(spellId, new Registration(adapter, new SafePreviewAdapter(spellId, adapter)));
    }

    public static SpellPreviewAdapter get(ResourceLocation spellId) {
        Registration registered = ADAPTERS.get(spellId);
        if (registered != null) {
            return registered.adapter();
        }
        SpellPreviewAdapter experimental = ExperimentalCompat.find(spellId);
        return experimental != null ? experimental : DEFAULT;
    }

    public static SpellPreviewAdapter forSimulation(ResourceLocation spellId, AbstractSpell spell) {
        Registration registered = ADAPTERS.get(spellId);
        if (registered != null) {
            return registered.guarded();
        }
        SpellPreviewAdapter experimental = ExperimentalCompat.find(spellId, spell);
        return experimental != null ? experimental : DEFAULT;
    }
}
