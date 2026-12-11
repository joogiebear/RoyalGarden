package com.mystipixel.royalgarden.hooks;

import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoyalMayorsHookTest {

    @Test
    void noServerMeansNoModifier() {
        RoyalMayorsHook hook = new RoyalMayorsHook(Logger.getLogger("RoyalMayorsHookTest"));
        assertEquals(1.0, hook.serverMultiplier("garden_pest_rate"));
        assertEquals(1.0, hook.multiplier(UUID.randomUUID(), "garden_visitor_timer"));
    }

    @Test
    void clampKeepsValuesInRange() {
        assertEquals(0.5, RoyalMayorsHook.clamp(0.1, 0.5, 1.0));
        assertEquals(1.0, RoyalMayorsHook.clamp(1.7, 0.5, 1.0));
        assertEquals(0.8, RoyalMayorsHook.clamp(0.8, 0.5, 1.0));
        assertEquals(1.0, RoyalMayorsHook.clamp(Double.NaN, 0.25, 2.0));
        assertEquals(1.0, RoyalMayorsHook.clamp(-3, 0.25, 2.0));
    }
}
