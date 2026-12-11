package com.mystipixel.royalgarden.upgrade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A level that could not be saved is put back, so the refunded player does not keep it until restart.
class UpgradeStoreSaveTest {

    @TempDir
    Path data;

    @Test
    void failedSaveLeavesTheLevelAsItWas() {
        UpgradeStore store = new UpgradeStore(data.toFile(), Logger.getLogger("test"));
        UUID player = UUID.randomUUID();
        assertTrue(store.set(player, "wheat", 1));
        assertEquals(1, store.level(player, "wheat"));

        assertTrue(data.resolve("upgrades").resolve(player + ".yml").toFile().delete());
        assertTrue(data.resolve("upgrades").toFile().delete());
        assertFalse(store.set(player, "wheat", 2));
        assertEquals(1, store.level(player, "wheat"));
        assertFalse(store.set(player, "carrot", 1));
        assertEquals(0, store.level(player, "carrot"));
    }
}
