package com.p1nero.iss_ponder.compat;

import com.p1nero.iss_ponder.ISSPonderMod;
import com.p1nero.iss_ponder.api.AdapterFailures;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.compat.support.GuardedAdapter;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public abstract class CompatModule {
    private final Set<String> versions;
    private final Map<String, Map<String, Rule>> rules = new HashMap<>();

    protected CompatModule(String forgeVersion, String neoForgeVersion) {
        versions = switch (SharedConstants.getCurrentVersion().getName()) {
            case "1.20.1" -> Set.of(forgeVersion.split(","));
            case "1.21.1" -> Set.of(neoForgeVersion.split(","));
            default -> Set.of();
        };
    }

    public final boolean supports(String version) {
        return versions.contains(version);
    }

    protected final void rule(String spellId, String implementation, SpellPreviewAdapter adapter) {
        rule(spellId, implementation, () -> adapter);
    }

    protected final void rule(String spellId, String implementation, Supplier<SpellPreviewAdapter> factory) {
        Map<String, Rule> implementations = rules.computeIfAbsent(spellId, ignored -> new HashMap<>());
        if (implementations.putIfAbsent(implementation, new Rule(factory)) != null) {
            throw new IllegalArgumentException("Duplicate preview rule: " + spellId + " / " + implementation);
        }
    }

    final boolean hasRule(String path) {
        return rules.containsKey(path);
    }

    @Nullable
    public final SpellPreviewAdapter find(ResourceLocation spellId, @Nullable AbstractSpell spell) {
        if (spell == null) {
            return null;
        }
        Map<String, Rule> implementations = rules.get(spellId.getPath());
        if (implementations == null) {
            return null;
        }
        Rule rule = implementations.get(spell.getClass().getName());
        if (rule == null) {
            throw new IllegalStateException("Unexpected spell implementation: " + spell.getClass().getName());
        }
        return rule.resolve(spellId);
    }

    private static final class Rule {
        private final Supplier<SpellPreviewAdapter> factory;
        private GuardedAdapter adapter;
        private boolean unavailable;

        private Rule(Supplier<SpellPreviewAdapter> factory) {
            this.factory = factory;
        }

        private synchronized SpellPreviewAdapter resolve(ResourceLocation spellId) {
            if (unavailable) return null;
            if (adapter == null) {
                try {
                    adapter = new GuardedAdapter(spellId, factory.get());
                } catch (Exception | LinkageError failure) {
                    Throwable cause = AdapterFailures.cause(failure);
                    unavailable = true;
                    ISSPonderMod.LOGGER.warn("Stopped preview adapter registration for {} ({} {}): {}", spellId,
                            spellId.getNamespace(), AdapterFailures.version(spellId.getNamespace()), cause.toString());
                    return null;
                }
            }
            return adapter.failed() ? null : adapter;
        }
    }
}
