package com.mystipixel.royalgarden.garden;

import com.mystipixel.royalgarden.config.GardenConfig;
import com.mystipixel.royalskyblock.world.IslandWorldService;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Unloads Gardens nobody is in, and saves the ones in use now and then. The host's unloader only walks island
 * worlds, so without this every Garden opened since boot stays in memory.
 *
 * <p>An empty Garden is saved at once, then unloaded after {@code world.unload-grace-seconds}, so a quick trip
 * out and back doesn't pay for a save and a load. A Garden with a build still queued waits for it.
 */
public final class GardenUnloader {

    private final Plugin plugin;
    private final GardenConfig config;
    private final IslandWorldService worlds;
    private final GardenWorlds gardens;
    private final BuildQueue queue;
    private final Logger logger;

    // world name to when it was first seen empty; present only while empty
    private final Map<String, Long> emptySince = new ConcurrentHashMap<>();
    private final Set<String> unloading = ConcurrentHashMap.newKeySet();
    private long lastAutosave = System.currentTimeMillis();

    public GardenUnloader(Plugin plugin, GardenConfig config, IslandWorldService worlds, GardenWorlds gardens,
                          BuildQueue queue, Logger logger) {
        this.plugin = plugin;
        this.config = config;
        this.worlds = worlds;
        this.gardens = gardens;
        this.queue = queue;
        this.logger = logger;
    }

    /** Main thread, once a second. */
    public void tick() {
        long now = System.currentTimeMillis();
        long graceMillis = config.unloadGraceSeconds() * 1000L;
        long autosaveMillis = config.autosaveMinutes() * 60_000L;
        boolean autosave = autosaveMillis > 0 && now - lastAutosave >= autosaveMillis;
        if (autosave) {
            lastAutosave = now;
        }
        List<World> ready = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            if (!GardenWorlds.isGarden(world)) {
                continue;
            }
            String name = world.getName();
            if (unloading.contains(name)) {
                continue;
            }
            if (!world.getPlayers().isEmpty()) {
                emptySince.remove(name);
                if (autosave) {
                    save(name);
                }
                continue;
            }
            if (queue.isBuilding(name)) {
                emptySince.remove(name);    // a paste is still writing; start the clock once it is done
                continue;
            }
            Long since = emptySince.get(name);
            if (since == null) {
                emptySince.put(name, now);
                save(name);                 // just emptied: a crash during the grace period loses nothing
                continue;
            }
            if (now - since >= graceMillis) {
                ready.add(world);
            }
        }
        ready.sort(Comparator.comparingLong(world -> emptySince.getOrDefault(world.getName(), now)));
        int budget = config.maxUnloadsPerTick();
        for (int i = 0; i < Math.min(budget, ready.size()); i++) {
            unload(ready.get(i));
        }
    }

    private void save(String name) {
        worlds.saveIsland(name).exceptionally(error -> {
            logger.warning("Could not save Garden '" + name + "': " + error.getMessage());
            return null;
        });
    }

    private void unload(World world) {
        String name = world.getName();
        UUID owner = GardenWorlds.ownerOf(world);
        unloading.add(name);
        worlds.unloadIsland(name, true).whenComplete((ignored, error) -> Bukkit.getScheduler().runTask(plugin, () -> {
            unloading.remove(name);
            emptySince.remove(name);
            if (error != null) {
                // someone walked in meanwhile, or the save failed: it stays loaded and is tried again later
                logger.warning("Could not unload Garden '" + name + "': " + error.getMessage());
                return;
            }
            if (owner != null) {
                gardens.forget(owner);
            }
        }));
    }
}
