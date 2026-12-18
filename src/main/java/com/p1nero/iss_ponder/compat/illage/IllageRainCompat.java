package com.p1nero.iss_ponder.compat.illage;

import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewContext;
import com.p1nero.iss_ponder.compat.CompatModule;

public final class IllageRainCompat extends CompatModule {
    public IllageRainCompat() {
        super("1.5.0-1.20.1", "unavailable");
        rule("restorative_rain", "com.gametechbc.iasspellbooks.spells.evocation.RestorativeRainSpell", new SpellPreviewAdapter() {
            @Override
            public void onSceneReady(SpellPreviewContext context) {
                context.caster().getFoodData().setFoodLevel(16);
                context.caster().setHealth(context.caster().getMaxHealth() / 2);
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                return context.ticksSinceLastCast() < 48 ? Action.WAIT : Action.COMPLETE;
            }
        });
    }
}
