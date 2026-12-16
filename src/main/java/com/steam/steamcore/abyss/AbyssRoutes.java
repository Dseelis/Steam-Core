package com.steam.steamcore.abyss;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.steam.steamcore.SteamCore;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class AbyssRoutes extends SimplePreparableReloadListener<Map<ResourceLocation, List<AbyssRoutes.Route>>> {
    private static final FileToIdConverter FILES = FileToIdConverter.json("config");
    private static volatile Map<ResourceLocation, List<Route>> routes = Map.of();

    static List<Route> from(ResourceLocation dimension) {
        return routes.getOrDefault(dimension, List.of());
    }

    @Override
    protected Map<ResourceLocation, List<Route>> prepare(ResourceManager resources, ProfilerFiller profiler) {
        var byDimension = new HashMap<ResourceLocation, List<Route>>();
        var files = FILES.listMatchingResourcesFromNamespace(resources, "simplystacked");
        for (var file : files.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            ResourceLocation id = FILES.fileToId(file.getKey());
            try (var reader = file.getValue().openAsReader()) {
                Route route = Route.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
                if (!route.enabled()) continue;
                if (route.from().equals(route.to()) || route.minY() > route.maxY()) {
                    SteamCore.LOGGER.warn("Invalid Abyss route {}: dimensions must differ and min Y must be at most max Y", id);
                    continue;
                }
                byDimension.computeIfAbsent(route.from(), ignored -> new ArrayList<>()).add(route);
            } catch (IOException | RuntimeException e) {
                SteamCore.LOGGER.warn("Could not read Abyss route {}: {}", id, e.getMessage());
            }
        }
        byDimension.replaceAll((dimension, entries) -> List.copyOf(entries));
        return Map.copyOf(byDimension);
    }

    @Override
    protected void apply(Map<ResourceLocation, List<Route>> loaded, ResourceManager resources, ProfilerFiller profiler) {
        routes = loaded;
    }

    record Route(ResourceLocation from, ResourceLocation to, int minY, int maxY, int toY,
                 boolean cloudPlatform, boolean enabled, int protectionTicks, boolean clearRock) {
        static final Codec<Route> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("from").forGetter(Route::from),
                ResourceLocation.CODEC.fieldOf("to").forGetter(Route::to),
                Codec.INT.fieldOf("from_y_min").forGetter(Route::minY),
                Codec.INT.fieldOf("from_y_max").forGetter(Route::maxY),
                Codec.INT.fieldOf("to_y").forGetter(Route::toY),
                Codec.BOOL.optionalFieldOf("cloud_platform", false).forGetter(Route::cloudPlatform),
                Codec.BOOL.optionalFieldOf("enabled", true).forGetter(Route::enabled),
                Codec.intRange(0, 600).optionalFieldOf("protection_ticks", 0).forGetter(Route::protectionTicks),
                Codec.BOOL.optionalFieldOf("clear_rock", false).forGetter(Route::clearRock)
        ).apply(instance, Route::new));

        boolean contains(double y) {
            return y >= minY && y <= maxY;
        }
    }
}
