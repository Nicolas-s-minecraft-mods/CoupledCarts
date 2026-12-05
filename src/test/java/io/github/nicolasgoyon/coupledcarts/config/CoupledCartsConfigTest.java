package io.github.nicolasgoyon.coupledcarts.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceMinecarts;
import io.github.nicolasgoyon.coupledcarts.rail.LocomotiveStats;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CoupledCartsConfigTest {
    private static final List<String> REMOVED = List.of("rails.wagonMass", "rails.cargoMass", "rails.friction",
            "rails.slopeForce", "rails.furnaceLocomotive.pullingForce", "rails.furnaceLocomotive.mass",
            "rails.heavyLocomotive.pullingForce", "rails.heavyLocomotive.mass");

    /**
     * The server config file of version 0.5.2 loads. The correction removes the keys that have no effect, adds the
     * acceleration of each locomotive and the section of the furnace minecart with their default values, and keeps the
     * other values of the file.
     */
    @Test
    void configFileOfVersion052Loads() throws IOException {
        CommentedConfig config = read("/config/coupledcarts-server-0.5.2.toml");
        for (String key : REMOVED) {
            assertTrue(config.contains(key), "The test file has no key " + key);
        }
        List<String> removed = new ArrayList<>();

        CoupledCartsConfig.SPEC.correct(config, (action, path, incorrect, corrected) -> {
            if (corrected == null) {
                removed.add(String.join(".", path));
            }
        });

        assertTrue(CoupledCartsConfig.SPEC.isCorrect(config), "The corrected file is not correct");
        assertEquals(REMOVED.stream().sorted().toList(), removed.stream().sorted().toList());
        for (String key : REMOVED) {
            assertFalse(config.contains(key), "The key " + key + " stays");
        }
        assertEquals(LocomotiveStats.FURNACE_DEFAULTS.acceleration(),
                config.<Double>get("rails.furnaceLocomotive.acceleration"));
        assertEquals(LocomotiveStats.HEAVY_DEFAULTS.acceleration(),
                config.<Double>get("rails.heavyLocomotive.acceleration"));
        assertEquals(FurnaceMinecarts.DEFAULTS.maxSpeed(), config.<Double>get("rails.furnaceMinecart.maxSpeed"));
        assertEquals(FurnaceMinecarts.DEFAULTS.acceleration(),
                config.<Double>get("rails.furnaceMinecart.acceleration"));
        assertEquals(20, config.<Integer>get("rails.maxCarts"));
        assertEquals(0.35, config.<Double>get("rails.furnaceLocomotive.maxSpeed"));
    }

    private static CommentedConfig read(String resource) throws IOException {
        try (InputStream in = CoupledCartsConfigTest.class.getResourceAsStream(resource)) {
            assertNotNull(in, "No resource " + resource);
            return TomlFormat.instance().createParser().parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
}
