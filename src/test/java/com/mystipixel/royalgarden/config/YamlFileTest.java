package com.mystipixel.royalgarden.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A typo in a config file must not swap the server back to the shipped values: on a reload the last
// good copy stays, and the first read reports itself broken so the extension can refuse to start.
class YamlFileTest {

    private static final Logger LOG = Logger.getAnonymousLogger();

    @Test
    void keepsTheLastGoodCopyWhenAReloadFailsToParse(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("custom.yml");
        Files.writeString(file, "layout:\n  grid: 7\n");
        YamlFile yaml = new YamlFile(dir.toFile(), "custom.yml", LOG);
        assertFalse(yaml.isBroken());
        assertEquals(7, yaml.yaml().getInt("layout.grid"));

        Files.writeString(file, "layout:\n\tgrid: 9\n");      // a tab: not valid YAML
        yaml.reload();
        assertTrue(yaml.isBroken());
        assertEquals(7, yaml.yaml().getInt("layout.grid"), "the last good value stays in use");

        Files.writeString(file, "layout:\n  grid: 9\n");
        yaml.reload();
        assertFalse(yaml.isBroken());
        assertEquals(9, yaml.yaml().getInt("layout.grid"));
    }

    @Test
    void reportsABrokenFirstRead(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("custom.yml"), "layout:\n\tgrid: 7\n");
        YamlFile yaml = new YamlFile(dir.toFile(), "custom.yml", LOG);
        assertTrue(yaml.isBroken());
        assertEquals("custom.yml", yaml.fileName());
        assertTrue(new File(dir.toFile(), "custom.yml").exists(), "the broken file is left as it is");
    }
}
