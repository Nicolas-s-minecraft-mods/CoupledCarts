package io.github.nicolasgoyon.coupledcarts.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFilesTest {
    private static final String SAVED = "[rails]\n\tmaxCarts = 20\n";

    @Test
    void copiesTheSavedFileWhenTheFileIsMissing(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("railhold-server.toml"), SAVED);

        assertTrue(ConfigFiles.copySavedFile(folder));

        assertEquals(SAVED, Files.readString(folder.resolve("coupledcarts-server.toml")));
        assertTrue(Files.exists(folder.resolve("railhold-server.toml")), "The saved file stays");
    }

    @Test
    void keepsAnExistingFile(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("railhold-server.toml"), SAVED);
        Files.writeString(folder.resolve("coupledcarts-server.toml"), "[rails]\n");

        assertFalse(ConfigFiles.copySavedFile(folder));

        assertEquals("[rails]\n", Files.readString(folder.resolve("coupledcarts-server.toml")));
    }

    @Test
    void doesNothingWithNoSavedFile(@TempDir Path folder) {
        assertFalse(ConfigFiles.copySavedFile(folder));

        assertFalse(Files.exists(folder.resolve("coupledcarts-server.toml")));
    }

    @Test
    void doesNothingWithNoFolder(@TempDir Path folder) {
        assertFalse(ConfigFiles.copySavedFile(folder.resolve("missing")));
    }
}
