package com.p1nero.iss_ponder.compat;

import com.p1nero.iss_ponder.ISSPonderMod;
import com.p1nero.iss_ponder.api.AdapterFailures;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.config.CompatConfig;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ExperimentalCompat {
    private static final Map.Entry<String, String> ILLAGE_RAIN = Map.entry("ias_spellbooks", "illage.IllageRainCompat");
    private static final Map<String, String> PROVIDERS = Map.ofEntries(
            Map.entry("ias_spellbooks", "illage.IllageCompat"),
            Map.entry("legendary_spellbooks", "legendary.LegendaryCompat"),
            Map.entry("traveloptics", "traveloptics.TravelOpticsCompat"),
            Map.entry("cataclysm_spellbooks", "cataclysm.CataclysmCompat"),
            Map.entry("alshanex_familiars", "familiars.FamiliarsCompat"),
            Map.entry("hazennstuff", "hazen.HazenCompat"),
            Map.entry("gametechbcs_spellbooks", "gtbc.GtbcCompat"),
            Map.entry("gtbcs_geomancy_plus", "geomancy.GeomancyCompat"),
            Map.entry("alexs_caves_spellbooks", "alexscaves.AlexsCavesCompat"));
    private static final Map<String, Optional<CompatModule>> MODULES = new ConcurrentHashMap<>();
    private static final Set<ResourceLocation> SKIPPED = ConcurrentHashMap.newKeySet();

    private ExperimentalCompat() {
    }

    @Nullable
    public static SpellPreviewAdapter find(ResourceLocation spellId) {
        return find(spellId, null);
    }

    @Nullable
    public static SpellPreviewAdapter find(ResourceLocation spellId, @Nullable AbstractSpell spell) {
        String modId = spellId.getNamespace();
        if (!PROVIDERS.containsKey(modId) || SKIPPED.contains(spellId)) {
            return null;
        }
        try {
            if (!CompatConfig.enabled(modId) || !ModList.get().isLoaded(modId)) {
                return null;
            }
            CompatModule module = MODULES.computeIfAbsent(modId, ExperimentalCompat::load).orElse(null);
            if (module == null || !module.hasRule(spellId.getPath())) {
                return null;
            }
            return module.find(spellId, spell != null ? spell : SpellRegistry.getSpell(spellId));
        } catch (Exception | LinkageError failure) {
            Throwable cause = AdapterFailures.cause(failure);
            if (SKIPPED.add(spellId)) {
                ISSPonderMod.LOGGER.warn("Stopped preview adapter for {} ({} {}): {}", spellId, modId,
                        AdapterFailures.version(modId), cause.toString());
            }
            return null;
        }
    }

    private static Optional<CompatModule> load(String modId) {
        String version = AdapterFailures.version(modId);
        if (modId.equals(ILLAGE_RAIN.getKey()) && version.equals("1.5.0-1.20.1")) {
            return discover(modId, version, "com.p1nero.iss_ponder.compat." + ILLAGE_RAIN.getValue());
        }
        return discover(modId, version, "com.p1nero.iss_ponder.compat." + PROVIDERS.get(modId));
    }

    private static Optional<CompatModule> discover(String modId, String version, String provider) {
        try {
            CompatModule module = Class.forName(provider)
                    .asSubclass(CompatModule.class).getDeclaredConstructor().newInstance();
            if (!module.supports(version)) {
                ISSPonderMod.LOGGER.warn("Skipping experimental {} adapters: unaudited version {}", modId, version);
                return Optional.empty();
            }
            ISSPonderMod.LOGGER.info("Loaded experimental preview rules for {} {}", modId, version);
            return Optional.of(module);
        } catch (Exception | LinkageError failure) {
            ISSPonderMod.LOGGER.warn("Stopped preview adapter discovery for {} {}: {}", modId, version,
                    AdapterFailures.cause(failure).toString());
            return Optional.empty();
        }
    }
}
