package com.p1nero.iss_ponder.compat.support;

import com.p1nero.iss_ponder.api.SafePreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.config.CompatConfig;
import net.minecraft.resources.ResourceLocation;

public final class GuardedAdapter extends SafePreviewAdapter {
    private final String modId;

    public GuardedAdapter(ResourceLocation spellId, SpellPreviewAdapter delegate) {
        super(spellId, delegate);
        modId = spellId.getNamespace();
    }

    @Override
    protected boolean enabled() {
        return CompatConfig.enabled(modId);
    }
}
