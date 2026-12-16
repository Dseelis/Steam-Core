package com.steam.steamcore;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // GENERAL
    public static final ModConfigSpec.BooleanValue SHOW_MENU_BUTTON;
    public static final ModConfigSpec.BooleanValue ENABLE_UPDATE_NOTIFICATIONS;
    public static final ModConfigSpec.BooleanValue ENABLE_ABYSS;
    public static final ModConfigSpec.BooleanValue ENABLE_PORTALS;
    public static final ModConfigSpec.DoubleValue DISASSEMBLY_FAIL_CHANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_DISASSEMBLY_SOUND;

    // DEBUG
    public static final ModConfigSpec.BooleanValue ENABLE_STEAMDEBUG_COMMAND;

    // DEV
    public static final ModConfigSpec.BooleanValue ENABLE_WIP_ITEMS;

    static {

        // GENERAL
        BUILDER.push("general");

        SHOW_MENU_BUTTON = BUILDER
                .comment("Show the SteamCreate 2 info button on the main menu")
                .define("showMenuButton", true);

        ENABLE_UPDATE_NOTIFICATIONS = BUILDER
                .comment("Show update notifications when a new version is available")
                .define("enableUpdateNotifications", true);

        ENABLE_PORTALS = BUILDER
                .comment("Allow Nether portals")
                .define("enablePortals", false);

        DISASSEMBLY_FAIL_CHANCE = BUILDER
                .comment("Chance of failed disassembly (0.0 - 1.0)")
                .defineInRange("disassemblyFailChance", 0.15, 0.0, 1.0);

        ENABLE_DISASSEMBLY_SOUND = BUILDER
                .comment("Enable disassembly table sound")
                .define("enableDisassemblySound", true);

        BUILDER.pop();


        // DEBUG
        BUILDER.push("debug");

        ENABLE_STEAMDEBUG_COMMAND = BUILDER
                .comment("Enable /steamdebug")
                .define("enableSteamDebugCommand", true);

        BUILDER.pop();

        // DEV
        BUILDER.push("dev");

        ENABLE_WIP_ITEMS = BUILDER
                .comment("Enable Work In Progress items/features")
                .define("enableWipItems", true);

        ENABLE_ABYSS = BUILDER
                .comment("Enable height-based dimension routes from data/simplystacked/config")
                .define("enableAbyss", true);

        BUILDER.pop();

    }

    public static final ModConfigSpec SPEC = BUILDER.build();
}
