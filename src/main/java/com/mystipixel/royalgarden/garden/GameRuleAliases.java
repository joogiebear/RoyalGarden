package com.mystipixel.royalgarden.garden;

import java.util.Locale;
import java.util.Map;

/**
 * Pre-26.3 gamerule names that no longer resolve by a plain camelCase to snake_case rename, so configs written
 * for older servers keep working. {@code doFireTick} became an int radius: false is 0 (no fire spread), true the
 * vanilla default 128.
 */
final class GameRuleAliases {

    static final int FIRE_SPREAD_DEFAULT = 128;

    private static final Map<String, String> RENAMED = Map.of(
            "domobspawning", "spawn_mobs",
            "doinsomnia", "spawn_phantoms",
            "dopatrolspawning", "spawn_patrols",
            "dotraderspawning", "spawn_wandering_traders",
            "dofiretick", "fire_spread_radius_around_player",
            "dodaylightcycle", "advance_time");

    private GameRuleAliases() {
    }

    /** The current id for an old name, or the key unchanged. */
    static String id(String key) {
        return RENAMED.getOrDefault(key.toLowerCase(Locale.ROOT), key);
    }

    /** True when the old name was a boolean and the new rule is the fire-spread radius. */
    static boolean isFireTick(String key) {
        return key.equalsIgnoreCase("doFireTick");
    }

    static int fireTickRadius(boolean on) {
        return on ? FIRE_SPREAD_DEFAULT : 0;
    }
}
