package io.github.nicolasgoyon.coupledcarts.config;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.registry.WorldAliases;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The server config file of a world. The mod reads the file {@link #FILE_NAME}. When this file does not exist, the mod
 * copies a saved file with a name of {@link #SAVED_FILE_NAMES} to this name before the server reads its config. The
 * saved file stays in its folder.
 */
public final class ConfigFiles {
    /** The name of the server config file. */
    public static final String FILE_NAME = CoupledCarts.MOD_ID + "-server.toml";
    /** The names of the saved server config files with the same sections, in the order of preference. */
    public static final List<String> SAVED_FILE_NAMES = List.of(WorldAliases.RAILHOLD + "-server.toml");

    private ConfigFiles() {
    }

    /**
     * Copies a saved server config file to {@link #FILE_NAME} in a folder. The method does nothing when the folder
     * contains {@link #FILE_NAME} or contains no saved file.
     *
     * @param folder the folder of the server config files, for example the folder {@code serverconfig} of a world
     * @return true when the method copied a file
     */
    public static boolean copySavedFile(Path folder) {
        Path target = folder.resolve(FILE_NAME);
        if (Files.exists(target)) {
            return false;
        }
        for (String name : SAVED_FILE_NAMES) {
            Path saved = folder.resolve(name);
            if (Files.isRegularFile(saved)) {
                try {
                    Files.copy(saved, target);
                    CoupledCarts.LOGGER.info("Copied the config file {} to {}", saved, target);
                    return true;
                } catch (IOException e) {
                    CoupledCarts.LOGGER.error("Cannot copy the config file {} to {}", saved, target, e);
                    return false;
                }
            }
        }
        return false;
    }
}
