package com.steam.steamcore.integration.jade;

import com.steam.steamcore.SteamCore;
import com.steam.steamcore.block.KineticGeneratorBlock;
import com.steam.steamcore.block.KineticGeneratorBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public final class SteamCoreJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(GeneratorProvider.INSTANCE, KineticGeneratorBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(GeneratorProvider.INSTANCE, KineticGeneratorBlock.class);
    }

    private enum GeneratorProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        private static final String DATA = "steamcore_generator";
        private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SteamCore.MODID, "kinetic_generator");

        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof KineticGeneratorBlockEntity generator) {
                tag.put(DATA, generator.diagnostics().save());
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData();
            if (data.contains(DATA)) {
                var diagnostics = KineticGeneratorBlockEntity.Diagnostics.load(data.getCompound(DATA));
                diagnostics.lines().forEach(tooltip::add);
            }
        }

        @Override
        public ResourceLocation getUid() {
            return ID;
        }
    }
}
