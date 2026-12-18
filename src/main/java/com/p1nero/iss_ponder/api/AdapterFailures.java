package com.p1nero.iss_ponder.api;

import net.minecraftforge.fml.ModList;

import java.util.HashSet;
import java.util.Set;

public final class AdapterFailures {
    private AdapterFailures() {
    }

    public static String version(String modId) {
        try {
            return ModList.get().getModContainerById(modId)
                    .map(container -> container.getModInfo().getVersion().toString()).orElse("unknown");
        } catch (Exception | LinkageError failure) {
            return "unknown (" + cause(failure) + ")";
        }
    }

    public static Throwable cause(Throwable failure) {
        Throwable cause = failure;
        Set<Throwable> visited = new HashSet<>();
        while (visited.add(cause)) {
            if (cause instanceof Error error && !(error instanceof LinkageError)) {
                throw error;
            }
            if (cause.getCause() == null || cause.getCause() == cause) {
                return cause;
            }
            cause = cause.getCause();
        }
        return cause;
    }
}
