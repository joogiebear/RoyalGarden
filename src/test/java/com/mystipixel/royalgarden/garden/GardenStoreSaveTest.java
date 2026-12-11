package com.mystipixel.royalgarden.garden;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A save that does not reach the disk must say so, so a paid change can be refunded.
class GardenStoreSaveTest {

    private static final Logger LOGGER = Logger.getLogger("test");

    @TempDir
    Path data;

    @BeforeEach
    void layout() {
        GardenLayout.configure(5, 96, 100);
    }

    @Test
    void saveReportsWhetherTheFileWasWritten() throws IOException {
        YamlWriter writer = new YamlWriter(LOGGER);
        GardenStore store = new GardenStore(data.toFile(), LOGGER, writer);
        GardenState state = store.get(UUID.randomUUID());
        assertTrue(store.save(state));

        Files.walk(data.resolve("gardens")).sorted((a, b) -> b.compareTo(a)).forEach(path -> path.toFile().delete());
        assertFalse(store.save(state));
        writer.close();
    }

    @Test
    void lockUndoesAnUnlockAndKeepsItsDebris() {
        GardenState state = new GardenState(UUID.randomUUID());
        state.setOvergrowth(1, 2, 40);
        assertTrue(state.unlock(1, 2));
        assertTrue(state.isClearing(1, 2));

        assertTrue(state.lock(1, 2));                        // what GardenWorlds.unlock does when the save fails
        assertFalse(state.isUnlocked(1, 2));
        assertTrue(state.isOvergrown(1, 2));
        assertEquals(0, state.purchasedCount());
        assertTrue(state.unlock(1, 2));
        assertEquals(40, state.clearingTotal(1, 2));
    }

    @Test
    void plotsCanBeReadWhileTheyChange() throws InterruptedException {
        GardenState state = new GardenState(UUID.randomUUID());
        Thread reader = new Thread(() -> {
            for (int i = 0; i < 20_000; i++) {
                state.plots();
            }
        });
        reader.start();
        for (int i = 0; i < 2_000; i++) {
            state.unlock(1, 2);
            state.lock(1, 2);
        }
        reader.join();
        assertEquals(1, state.unlockedCount());
    }
}
