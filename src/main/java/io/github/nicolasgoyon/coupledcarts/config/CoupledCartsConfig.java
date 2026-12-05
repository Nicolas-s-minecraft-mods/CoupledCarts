package io.github.nicolasgoyon.coupledcarts.config;

import io.github.nicolasgoyon.coupledcarts.rail.Coupling;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceMinecarts;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import io.github.nicolasgoyon.coupledcarts.rail.LocomotiveStats;
import io.github.nicolasgoyon.coupledcarts.rail.Traction;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server configuration of Coupled Carts: file {@code coupledcarts-server.toml} in the {@code serverconfig}
 * folder of each world.
 */
public final class CoupledCartsConfig {
    static final String KEY_PREFIX = "coupledcarts.configuration.";

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue CHAIN_BUFFER_GAP;
    public static final ModConfigSpec.DoubleValue CHAIN_REST_GAP;
    public static final ModConfigSpec.DoubleValue CHAIN_MAX_GAP;
    public static final ModConfigSpec.DoubleValue CHAIN_BREAK_GAP;
    public static final ModConfigSpec.IntValue CHAIN_BREAK_TICKS;
    public static final ModConfigSpec.DoubleValue CHAIN_STIFFNESS;
    public static final ModConfigSpec.DoubleValue CHAIN_DAMPING;
    public static final ModConfigSpec.IntValue TRAIN_MAX_CARTS;
    public static final ModConfigSpec.DoubleValue POWERED_RAIL_FORCE;
    public static final ModConfigSpec.DoubleValue BRAKE_FORCE;
    public static final ModConfigSpec.DoubleValue COPPER_RAIL_FORCE;
    public static final ModConfigSpec.DoubleValue COPPER_RAIL_MAX_SPEED;
    /** The default speed cap of a minecart on a copper powered rail, in blocks per tick. */
    public static final double COPPER_RAIL_MAX_SPEED_DEFAULT = 0.25;
    public static final ModConfigSpec.DoubleValue CURVE_SPEED;
    public static final ModConfigSpec.IntValue LOOK_AHEAD;
    public static final ModConfigSpec.BooleanValue TRAIN_LOAD_CHUNKS;
    public static final ModConfigSpec.IntValue TRAIN_MAX_LOADING;
    public static final ModConfigSpec.DoubleValue FURNACE_MINECART_MAX_SPEED;
    public static final ModConfigSpec.DoubleValue FURNACE_MINECART_ACCELERATION;
    private static final LocomotiveValues FURNACE;
    private static final LocomotiveValues HEAVY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        Coupling defaults = Coupling.DEFAULTS;

        builder.comment("Trains: minecarts that a chain links.")
                .translation(KEY_PREFIX + "rails")
                .push("rails");
        CHAIN_BUFFER_GAP = builder
                .comment("Smallest gap in blocks between two linked minecarts: the distance between the ends that",
                        "face each other. Below this gap, the back minecart slows down: linked minecarts do not push",
                        "each other as vanilla minecarts do.")
                .translation(KEY_PREFIX + "bufferGap")
                .defineInRange("bufferGap", defaults.bufferGap(), 0.0, 2.0);
        CHAIN_REST_GAP = builder
                .comment("Gap in blocks between two linked minecarts when the chain is not stretched. Below this",
                        "gap, the chain does not pull. The value must be at least bufferGap.")
                .translation(KEY_PREFIX + "restGap")
                .defineInRange("restGap", defaults.restGap(), 0.05, 2.0);
        CHAIN_MAX_GAP = builder
                .comment("Largest gap in blocks of a stretched chain. Above this gap, the back minecart follows the",
                        "front minecart as with a rigid bar. A player links two minecarts only at this gap or",
                        "nearer. The value must be at least restGap.")
                .translation(KEY_PREFIX + "maxGap")
                .defineInRange("maxGap", defaults.maxGap(), 0.1, 6.0);
        CHAIN_BREAK_GAP = builder
                .comment("A link breaks when the gap stays above this value in blocks for breakTicks ticks.",
                        "The value must be at least maxGap.")
                .translation(KEY_PREFIX + "breakGap")
                .defineInRange("breakGap", defaults.breakGap(), 0.25, 14.0);
        CHAIN_BREAK_TICKS = builder
                .comment("Number of ticks (20 ticks = 1 second) above breakGap before a link breaks. This",
                        "tolerance keeps the train together after a lag of some ticks.")
                .translation(KEY_PREFIX + "breakTicks")
                .defineInRange("breakTicks", defaults.breakTicks(), 1, 1200);
        CHAIN_STIFFNESS = builder
                .comment("Force of the spring: the speed in blocks per tick that the back minecart gets each tick",
                        "for each block of stretch above restGap.")
                .translation(KEY_PREFIX + "stiffness")
                .defineInRange("stiffness", defaults.stiffness(), 0.0, 1.0);
        CHAIN_DAMPING = builder
                .comment("Damping of the spring: the part of the speed difference between the two minecarts that",
                        "the back minecart gets back each tick while the chain is stretched.")
                .translation(KEY_PREFIX + "damping")
                .defineInRange("damping", defaults.damping(), 0.0, 1.0);
        TRAIN_MAX_CARTS = builder
                .comment("Largest number of minecarts in one train. A locomotive gets its top speed with all the",
                        "train lengths up to this number.")
                .translation(KEY_PREFIX + "maxCarts")
                .defineInRange("maxCarts", 16, 2, 256);
        Traction traction = Traction.DEFAULTS;
        POWERED_RAIL_FORCE = builder
                .comment("Push of a powered rail with power for a train with a locomotive: the speed in blocks per",
                        "tick that the train gets each tick, divided by the number of minecarts in the train, for each",
                        "minecart on such a rail.")
                .translation(KEY_PREFIX + "poweredRailForce")
                .defineInRange("poweredRailForce", traction.poweredRailForce(), 0.0, 1.0);
        BRAKE_FORCE = builder
                .comment("Brake of a powered rail with no power for a train with a locomotive: the speed in blocks per",
                        "tick that the train loses each tick, divided by the number of minecarts in the train, for",
                        "each minecart on such a rail.")
                .translation(KEY_PREFIX + "brakeForce")
                .defineInRange("brakeForce", traction.brakeForce(), 0.0, 10.0);
        COPPER_RAIL_FORCE = builder
                .comment("Push of a copper powered rail with power: the speed in blocks per tick that a minecart gets",
                        "each tick. A train with a locomotive gets this speed divided by the number of minecarts in",
                        "the train, for each minecart on such a rail. The push of the powered rail is 0.06.")
                .translation(KEY_PREFIX + "copperRailForce")
                .defineInRange("copperRailForce", traction.copperRailForce(), 0.0, 1.0);
        COPPER_RAIL_MAX_SPEED = builder
                .comment("Speed cap in blocks per tick of a minecart on a copper powered rail. The cap of the",
                        "powered rail is 0.4.")
                .translation(KEY_PREFIX + "copperRailMaxSpeed")
                .defineInRange("copperRailMaxSpeed", COPPER_RAIL_MAX_SPEED_DEFAULT, 0.01, Locomotive.RAIL_SPEED_CAP);

        CURVE_SPEED = builder
                .comment("Speed cap in blocks per tick of a train with a locomotive in a curve, on a slope and at the",
                        "end of the rails. The train slows down to this speed before it gets there. 0.4 is the speed",
                        "cap of the vanilla rails: above it, a minecart can leave a curve.")
                .translation(KEY_PREFIX + "curveSpeed")
                .defineInRange("curveSpeed", Locomotive.RAIL_SPEED_CAP, 0.05, Locomotive.RAIL_SPEED_CAP);
        LOOK_AHEAD = builder
                .comment("Number of blocks that each minecart of a train with a locomotive examines on the rails in",
                        "front of it. A curve, a slope or the end of the rails in this distance sets the speed cap",
                        "of the train to curveSpeed.")
                .translation(KEY_PREFIX + "lookAhead")
                .defineInRange("lookAhead", 3, 2, 16);
        TRAIN_LOAD_CHUNKS = builder
                .comment("A locomotive that runs, has fuel and moves loads the chunks of its train and the chunks on",
                        "a straight line 32 blocks in front of it. These chunks tick their entities, so the train does",
                        "not stop at the edge of the loaded area. Around each of these chunks, a 3 x 3 area of chunks",
                        "ticks its blocks (random ticks, crops, redstone). While it loads chunks, the locomotive burns",
                        "its fuel as at its maximum speed, also when it does not move. A train that waits at the edge",
                        "for more than 200 ticks (for example after a restart) continues when a player comes near.",
                        "False: the train stops at the edge of the loaded area and waits.")
                .translation(KEY_PREFIX + "loadChunks")
                .define("loadChunks", false);
        TRAIN_MAX_LOADING = builder
                .comment("Largest number of locomotives on the server that load chunks at the same time, for all",
                        "the players and all the dimensions. First come, first served.")
                .translation(KEY_PREFIX + "maxLoadingTrains")
                .defineInRange("maxLoadingTrains", 8, 1, 64);
        builder.comment("The vanilla furnace minecart: tier 1 of the train speeds. The furnace locomotive is tier 2, the",
                        "heavy locomotive is tier 3. The tiers are different only in their acceleration and their",
                        "maximum speed.")
                .translation(KEY_PREFIX + "furnaceMinecart")
                .push("furnaceMinecart");
        FURNACE_MINECART_MAX_SPEED = builder
                .comment("Largest speed in blocks per tick of a vanilla furnace minecart with fuel, "
                                + Locomotive.RAIL_SPEED_CAP + " at most.",
                        "The vanilla furnace minecart has a speed of 0.2.")
                .translation(KEY_PREFIX + "maxSpeed")
                .defineInRange("maxSpeed", FurnaceMinecarts.DEFAULTS.maxSpeed(), 0.01, Locomotive.RAIL_SPEED_CAP);
        FURNACE_MINECART_ACCELERATION = builder
                .comment("Speed in blocks per tick that a vanilla furnace minecart with fuel gets each tick until it",
                        "is at its maximum speed. The number of minecarts in the train and their cargo do not change",
                        "the acceleration or the speed.")
                .translation(KEY_PREFIX + "acceleration")
                .defineInRange("acceleration", FurnaceMinecarts.DEFAULTS.acceleration(), 0.001,
                        Locomotive.RAIL_SPEED_CAP);
        builder.pop();
        FURNACE = locomotive(builder, "furnaceLocomotive", "The furnace locomotive. It burns the fuels of the furnace.",
                LocomotiveStats.FURNACE_DEFAULTS, Locomotive.RAIL_SPEED_CAP, "200 blocks for 1 coal");
        HEAVY = locomotive(builder, "heavyLocomotive", "The heavy locomotive. It burns blocks of coal.",
                LocomotiveStats.HEAVY_DEFAULTS, Locomotive.MAX_SPEED, "1000 blocks for 1 block of coal");
        builder.pop();

        SPEC = builder.build();
    }

    /**
     * The coupling from the values of the section {@code rails}. Each gap is at least the gap before it in the order
     * buffer, rest, maximum, break.
     */
    public static Coupling coupling() {
        double buffer = CHAIN_BUFFER_GAP.get();
        double rest = Math.max(buffer, CHAIN_REST_GAP.get());
        double max = Math.max(rest, CHAIN_MAX_GAP.get());
        double breakGap = Math.max(max, CHAIN_BREAK_GAP.get());
        return new Coupling(buffer, rest, max, breakGap, CHAIN_BREAK_TICKS.get(), CHAIN_STIFFNESS.get(),
                CHAIN_DAMPING.get());
    }

    /** The effect of the powered rails on the trains, from the values of the section {@code rails}. */
    public static Traction traction() {
        return new Traction(POWERED_RAIL_FORCE.get(), BRAKE_FORCE.get(), COPPER_RAIL_FORCE.get());
    }

    /**
     * The movement of the vanilla furnace minecart, from the section {@code rails.furnaceMinecart}. Before the server
     * loads the configuration, the default values.
     */
    public static FurnaceMinecarts.Stats furnaceMinecart() {
        return SPEC.isLoaded()
                ? new FurnaceMinecarts.Stats(FURNACE_MINECART_MAX_SPEED.get(), FURNACE_MINECART_ACCELERATION.get())
                : FurnaceMinecarts.DEFAULTS;
    }

    /** The stats of the furnace locomotive, from the section {@code rails.furnaceLocomotive}. */
    public static LocomotiveStats furnaceLocomotive() {
        return FURNACE.stats();
    }

    /** The stats of the heavy locomotive, from the section {@code rails.heavyLocomotive}. */
    public static LocomotiveStats heavyLocomotive() {
        return HEAVY.stats();
    }

    /** Defines the section of a type of locomotive in the section {@code rails}. */
    private static LocomotiveValues locomotive(ModConfigSpec.Builder builder, String name, String comment,
                                               LocomotiveStats defaults, double speedLimit, String fuelUse) {
        builder.comment(comment).translation(KEY_PREFIX + name).push(name);
        LocomotiveValues values = new LocomotiveValues(
                builder.comment("Largest speed in blocks per tick on straight and flat rails, " + speedLimit + " at most.",
                                speedLimit < Locomotive.MAX_SPEED ? "The heavy locomotive is faster."
                                        : "Above this speed, a minecart can leave the rails.")
                        .translation(KEY_PREFIX + "maxSpeed")
                        .defineInRange("maxSpeed", defaults.maxSpeed(), 0.01, speedLimit),
                builder.comment("Speed in blocks per tick that the locomotive gets each tick until it is at the speed",
                                "cap of the train. A stopped locomotive brakes with the same value. The number of",
                                "minecarts in the train and their cargo do not change the acceleration or the speed.")
                        .translation(KEY_PREFIX + "acceleration")
                        .defineInRange("acceleration", defaults.acceleration(), 0.001, speedLimit),
                builder.comment("Largest quantity of fuel, in ticks of furnace fuel (1 coal = 1600).")
                        .translation(KEY_PREFIX + "fuelCapacity")
                        .defineInRange("fuelCapacity", defaults.fuelCapacity(), 1, 1_000_000),
                builder.comment("Fuel that the locomotive burns for each block that it moves while it runs. The",
                                "default gives about " + fuelUse + ".")
                        .translation(KEY_PREFIX + "fuelPerBlock")
                        .defineInRange("fuelPerBlock", defaults.fuelPerBlock(), 0.0, 1000.0));
        builder.pop();
        return values;
    }

    /** The configuration values of a type of locomotive. */
    private record LocomotiveValues(ModConfigSpec.DoubleValue maxSpeed, ModConfigSpec.DoubleValue acceleration,
                                    ModConfigSpec.IntValue fuelCapacity, ModConfigSpec.DoubleValue fuelPerBlock) {
        LocomotiveStats stats() {
            return new LocomotiveStats(maxSpeed.get(), acceleration.get(), fuelCapacity.get(), fuelPerBlock.get());
        }
    }

    private CoupledCartsConfig() {
    }
}
