package com.steam.steamcore.client.gui;

import com.steam.steamcore.Config;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClothConfigScreen {
    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("title.steamcore.config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        // GENERAL CATEGORY
        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("steamcore.configuration.general"));

        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.showMenuButton"), Config.SHOW_MENU_BUTTON.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("steamcore.configuration.showMenuButton.tooltip"))
                .setSaveConsumer(Config.SHOW_MENU_BUTTON::set)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.enableUpdateNotifications"), Config.ENABLE_UPDATE_NOTIFICATIONS.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("steamcore.configuration.enableUpdateNotifications.tooltip"))
                .setSaveConsumer(Config.ENABLE_UPDATE_NOTIFICATIONS::set)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.enablePortals"), Config.ENABLE_PORTALS.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("steamcore.configuration.enablePortals.tooltip"))
                .setSaveConsumer(Config.ENABLE_PORTALS::set)
                .build());

        general.addEntry(entryBuilder.startDoubleField(Component.translatable("steamcore.configuration.disassemblyFailChance"), Config.DISASSEMBLY_FAIL_CHANCE.get())
                .setDefaultValue(0.15)
                .setMin(0.0)
                .setMax(1.0)
                .setTooltip(Component.translatable("steamcore.configuration.disassemblyFailChance.tooltip"))
                .setSaveConsumer(Config.DISASSEMBLY_FAIL_CHANCE::set)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.enableDisassemblySound"), Config.ENABLE_DISASSEMBLY_SOUND.get())
                .setDefaultValue(true)
                .setSaveConsumer(Config.ENABLE_DISASSEMBLY_SOUND::set)
                .build());

        ConfigCategory structures = builder.getOrCreateCategory(Component.translatable("steamcore.configuration.structures"));
        structures.addEntry(entryBuilder.startStrList(Component.translatable("steamcore.configuration.disabledStructures"),
                        new ArrayList<>(Config.DISABLED_STRUCTURES.getRaw()))
                .setDefaultValue(List.copyOf(Config.DISABLED_STRUCTURES.getDefault()))
                .setTooltip(Component.translatable("steamcore.configuration.disabledStructures.tooltip"))
                .setCellErrorSupplier(id -> Config.isStructureId(id) ? Optional.empty()
                        : Optional.of(Component.translatable("steamcore.configuration.disabledStructures.invalidId")))
                .setSaveConsumer(Config.DISABLED_STRUCTURES::set)
                .build());

        // DEBUG CATEGORY
        ConfigCategory debug = builder.getOrCreateCategory(Component.translatable("steamcore.configuration.debug"));

        debug.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.enableSteamDebugCommand"), Config.ENABLE_STEAMDEBUG_COMMAND.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("steamcore.configuration.enableSteamDebugCommand.tooltip"))
                .setSaveConsumer(Config.ENABLE_STEAMDEBUG_COMMAND::set)
                .build());

        // DEV CATEGORY
        ConfigCategory dev = builder.getOrCreateCategory(Component.translatable("steamcore.configuration.dev"));

        dev.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.enableWipItems"), Config.ENABLE_WIP_ITEMS.get())
                .setDefaultValue(true)
                .setTooltip(Component.translatable("steamcore.configuration.enableWipItems.tooltip"))
                .setSaveConsumer(Config.ENABLE_WIP_ITEMS::set)
                .build());

        dev.addEntry(entryBuilder.startBooleanToggle(Component.translatable("steamcore.configuration.enableAbyss"), Config.ENABLE_ABYSS.get())
                .setDefaultValue(Config.ENABLE_ABYSS.getDefault())
                .setTooltip(Component.translatable("steamcore.configuration.enableAbyss.tooltip"))
                .setSaveConsumer(Config.ENABLE_ABYSS::set)
                .build());

        builder.setSavingRunnable(() -> {
            Config.SPEC.save();
        });

        return builder.build();
    }
}
