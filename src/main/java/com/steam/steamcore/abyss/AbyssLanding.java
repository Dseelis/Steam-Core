package com.steam.steamcore.abyss;

import com.steam.steamcore.SteamCore;
import com.steam.steamcore.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.phys.Vec3;

import java.util.List;

record AbyssLanding(Vec3 position, boolean needsCloud, boolean clearRock) {
    private static final TagKey<Block> CLEARABLE_ROCK = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "abyss_clearable_rock"));
    private static final int HORIZONTAL_RADIUS = 3;
    private static final int VERTICAL_RADIUS = 48;

    static AbyssLanding find(ServerPlayer player, ServerLevel destination, AbyssRoutes.Route route) {
        int minY = destination.getMinBuildHeight() + 1;
        int maxY = destination.getMaxBuildHeight() - 2;
        if (minY > maxY || !destination.getWorldBorder().isWithinBounds(player.getX(), player.getZ())) return null;

        int preferredY = Mth.clamp(route.toY(), minY, maxY);
        var outgoingRoutes = AbyssRoutes.from(route.to());
        var origin = new BlockPos(player.getBlockX(), preferredY, player.getBlockZ());
        AbyssLanding cloudFallback = null;
        for (int distance = 0; distance <= VERTICAL_RADIUS; distance++) {
            for (int y = preferredY - distance; y <= preferredY + distance; y += Math.max(1, distance * 2)) {
                if (y < minY || y > maxY || isTriggerHeight(outgoingRoutes, y)) continue;

                for (BlockPos column : BlockPos.spiralAround(origin, HORIZONTAL_RADIUS, Direction.EAST, Direction.SOUTH)) {
                    BlockPos feet = column.atY(y);
                    if (!destination.getWorldBorder().isWithinBounds(feet)) continue;
                    BlockPos below = feet.below();
                    var floor = destination.getBlockState(below);
                    boolean canStand = floor.isFaceSturdy(destination, below, Direction.UP)
                            && floor.getFluidState().isEmpty() && !floor.is(Blocks.MAGMA_BLOCK)
                            && !floor.is(Blocks.CACTUS) && !floor.is(BlockTags.CAMPFIRES)
                            && !floor.is(ModBlocks.ABYSS_CLOUD.get());
                    boolean canPlaceCloud = route.cloudPlatform() && cloudFallback == null && floor.isAir();
                    if (!canStand && !canPlaceCloud) continue;

                    Vec3 arrival = feet.getX() == origin.getX() && feet.getZ() == origin.getZ()
                            ? new Vec3(player.getX(), y, player.getZ()) : Vec3.atBottomCenterOf(feet);
                    if (!hasHeadroom(player, destination, feet, arrival)) {
                        arrival = Vec3.atBottomCenterOf(feet);
                        if (!hasHeadroom(player, destination, feet, arrival)
                                && (!route.clearRock() || !canExcavateArrival(player, destination, feet, arrival))) continue;
                    }
                    if (canStand) return new AbyssLanding(arrival, false, route.clearRock());
                    cloudFallback = new AbyssLanding(arrival, true, route.clearRock());
                }
            }
        }
        return cloudFallback;
    }

    private static boolean isTriggerHeight(List<AbyssRoutes.Route> routes, int y) {
        return routes.stream().anyMatch(route -> route.contains(y));
    }

    private static boolean hasHeadroom(ServerPlayer player, ServerLevel level, BlockPos feet, Vec3 arrival) {
        if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) return false;
        var bounds = player.getDimensions(Pose.STANDING).makeBoundingBox(arrival);
        return level.getWorldBorder().isWithinBounds(bounds)
                && level.noCollision(player, bounds) && !level.containsAnyLiquid(bounds);
    }

    private static boolean canExcavateArrival(ServerPlayer player, ServerLevel level, BlockPos feet, Vec3 arrival) {
        var bounds = player.getDimensions(Pose.STANDING).makeBoundingBox(arrival);
        return level.getWorldBorder().isWithinBounds(bounds)
                && level.getEntityCollisions(player, bounds).isEmpty()
                && (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir())
                && !(level.getBlockState(feet.above(2)).getBlock() instanceof FallingBlock)
                && canOpen(level, feet) && canOpen(level, feet.above());
    }

    private static boolean canOpen(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).isAir() || canClearRock(level, pos);
    }

    private static boolean canClearRock(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (!state.is(CLEARABLE_ROCK) || state.hasBlockEntity() || !state.getFluidState().isEmpty()
                || !level.getWorldBorder().isWithinBounds(pos)) return false;

        for (Direction direction : Direction.values()) {
            if (!level.getFluidState(pos.relative(direction)).isEmpty()) return false;
        }
        return true;
    }

    void prepare(ServerLevel level) {
        BlockPos feet = BlockPos.containing(position);
        if (clearRock) {
            for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-1, 0, -1), feet.offset(1, 1, 1))) {
                if (!(level.getBlockState(pos.atY(feet.getY() + 2)).getBlock() instanceof FallingBlock)
                        && canClearRock(level, pos)) {
                    level.removeBlock(pos, false);
                }
            }
        }
        if (!needsCloud) return;

        BlockPos center = feet.below();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            if (level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).isAir()) {
                level.setBlock(pos, ModBlocks.ABYSS_CLOUD.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
