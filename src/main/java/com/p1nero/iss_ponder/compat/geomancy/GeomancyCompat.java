package com.p1nero.iss_ponder.compat.geomancy;

import com.p1nero.iss_ponder.PreviewArena;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewContext;
import com.p1nero.iss_ponder.compat.CompatModule;
import com.p1nero.iss_ponder.compat.support.PreviewActions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;

/**
 * Upstream: GeoConductorSpell/TremorSpikeSpell#onCast add timed RecastInstance state; do not dismiss Solar Chorus.
 * Audited release JARs and exact implementation paths: docs/compatibility/releases.json and SPELL_AUDIT.md.
 */
public final class GeomancyCompat extends CompatModule {
    public GeomancyCompat() {
        super("2.0.0-1.20.1", "1.1.0-1.21.1");
        rule("geo_conductor", "com.gametechbc.gtbcs_geomancy_plus.spells.geo.GeoConductorSpell", GeomancyCompat::groundResonators);
        rule("tremor_spike", "com.gametechbc.gtbcs_geomancy_plus.spells.geo.TremorSpikeSpell", () -> PreviewActions.recasts(6, 12));
        rule("petrivise", "com.gametechbc.gtbcs_geomancy_plus.spells.geo.PetriviseSpell", new SpellPreviewAdapter() {
            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                return context.ticksSinceLastCast() < 36 ? Action.WAIT : Action.COMPLETE;
            }
        });
        rule("seismic_surf", "com.gametechbc.gtbcs_geomancy_plus.spells.geo.SeismicSurfSpell", new SpellPreviewAdapter() {
            @Override
            public void onCastCompleted(SpellPreviewContext context) {
                var caster = context.caster();
                var ride = ResourceLocation.parse("gtbcs_geomancy_plus:seismic_ride");
                for (var mount : context.level().getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(5))) {
                    if (BuiltInRegistries.ENTITY_TYPE.getKey(mount.getType()).equals(ride)
                            && mount.interact(caster, InteractionHand.MAIN_HAND).consumesAction()) {
                        mount.addTag(PreviewArena.PROJECTED_MOUNT_TAG);
                        break;
                    }
                }
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                return context.ticksSinceLastCast() < 148 ? Action.WAIT : Action.COMPLETE;
            }
        });
    }

    private static SpellPreviewAdapter groundResonators() {
        SpellPreviewAdapter sequence = PreviewActions.recasts(8, 12);
        return new SpellPreviewAdapter() {
            @Override
            public void beforeCast(SpellPreviewContext context) {
                context.caster().setXRot(25);
                context.rotateCaster(30 * (context.completedCasts() % 3 - 1));
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                return sequence.tickAfterCast(context);
            }
        };
    }
}
