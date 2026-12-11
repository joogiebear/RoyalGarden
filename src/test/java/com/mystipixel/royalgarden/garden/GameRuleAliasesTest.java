package com.mystipixel.royalgarden.garden;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameRuleAliasesTest {

    @Test
    void oldNamesMapToCurrentIds() {
        assertEquals("spawn_mobs", GameRuleAliases.id("doMobSpawning"));
        assertEquals("spawn_phantoms", GameRuleAliases.id("doInsomnia"));
        assertEquals("spawn_patrols", GameRuleAliases.id("doPatrolSpawning"));
        assertEquals("spawn_wandering_traders", GameRuleAliases.id("doTraderSpawning"));
        assertEquals("fire_spread_radius_around_player", GameRuleAliases.id("doFireTick"));
    }

    @Test
    void currentIdsAndPlainRenamesPassThrough() {
        assertEquals("spawn_mobs", GameRuleAliases.id("spawn_mobs"));
        assertEquals("keepInventory", GameRuleAliases.id("keepInventory"));
    }

    @Test
    void fireTickBooleanBecomesRadius() {
        assertTrue(GameRuleAliases.isFireTick("doFireTick"));
        assertFalse(GameRuleAliases.isFireTick("fire_spread_radius_around_player"));
        assertEquals(0, GameRuleAliases.fireTickRadius(false));
        assertEquals(128, GameRuleAliases.fireTickRadius(true));
    }
}
