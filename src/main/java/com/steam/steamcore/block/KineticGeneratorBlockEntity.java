package com.steam.steamcore.block;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.steam.steamcore.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.List;
import java.util.Locale;

public class KineticGeneratorBlockEntity extends KineticBlockEntity {

    public static final double CONVERSION_RATE = 0.5;

    private final ModEnergyStorage energyStorage = new ModEnergyStorage(10000, 1000);
    private int generatedLastTick;
    private int deliveredLastTick;
    private int pulledSinceLastTick;
    private Status status = Status.STOPPED;
    private Diagnostics lastSync;
    private long nextSync;

    public KineticGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide) return;

        int previousEnergy = energyStorage.getEnergyStored();
        int requested = (int) (Math.abs(getSpeed()) * CONVERSION_RATE);
        energyStorage.addEnergyInternal(requested);
        generatedLastTick = energyStorage.getEnergyStored() - previousEnergy;

        deliveredLastTick = pulledSinceLastTick;
        pulledSinceLastTick = 0;
        boolean hasReceiver = false;
        if (energyStorage.getEnergyStored() > 0) {
            for (Direction direction : Direction.values()) {
                if (energyStorage.getEnergyStored() == 0) break;
                IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                        worldPosition.relative(direction), direction.getOpposite());
                if (neighbor == null || !neighbor.canReceive()) continue;

                hasReceiver = true;
                int sent = neighbor.receiveEnergy(Math.min(energyStorage.getEnergyStored(), 500), false);
                energyStorage.extractEnergyInternal(sent);
                deliveredLastTick += sent;
            }
        }

        if (deliveredLastTick > 0) status = Status.DELIVERING;
        else if (energyStorage.getEnergyStored() > 0) status = hasReceiver ? Status.BLOCKED : Status.NO_RECEIVER;
        else if (isOverStressed()) status = Status.OVERSTRESSED;
        else if (getSpeed() == 0) status = Status.STOPPED;
        else status = Status.TOO_SLOW;

        if (energyStorage.getEnergyStored() != previousEnergy) setChanged();
        if (level.getGameTime() >= nextSync) {
            nextSync = level.getGameTime() + 10;
            Diagnostics current = diagnostics();
            if (!current.equals(lastSync)) {
                lastSync = current;
                sendData();
            }
        }
    }

    public Diagnostics diagnostics() {
        return new Diagnostics(Math.abs(getSpeed()), generatedLastTick, deliveredLastTick,
                energyStorage.getEnergyStored(), energyStorage.getMaxEnergyStored(), status);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        tooltip.addAll(diagnostics().lines());
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energyStorage.getEnergyStored());
        if (clientPacket) tag.put("GeneratorDiagnostics", diagnostics().save());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energyStorage.setEnergyDirectly(tag.getInt("Energy"));
        if (clientPacket) {
            var current = Diagnostics.load(tag.getCompound("GeneratorDiagnostics"));
            generatedLastTick = current.generated();
            deliveredLastTick = current.delivered();
            status = current.status();
        }
    }

    @Override
    public float calculateStressApplied() {
        return 8.0F;
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.KINETIC_GENERATOR_BE_TYPE.get(),
                (be, side) -> be.energyStorage
        );
    }

    public enum Status { STOPPED, TOO_SLOW, OVERSTRESSED, NO_RECEIVER, BLOCKED, DELIVERING }

    public record Diagnostics(float rpm, int generated, int delivered, int stored, int capacity, Status status) {
        public List<Component> lines() {
            String prefix = "tooltip.steamcore.kinetic_generator.";
            float roundedRpm = Math.round(rpm * 10) / 10f;
            return List.of(
                    Component.translatable(prefix + "motion", roundedRpm, generated),
                    Component.translatable(prefix + "buffer", stored, capacity, delivered),
                    Component.translatable(prefix + status.name().toLowerCase(Locale.ROOT)));
        }

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("rpm", rpm);
            tag.putInt("generated", generated);
            tag.putInt("delivered", delivered);
            tag.putInt("stored", stored);
            tag.putInt("capacity", capacity);
            tag.putInt("status", status.ordinal());
            return tag;
        }

        public static Diagnostics load(CompoundTag tag) {
            Status[] states = Status.values();
            int index = tag.getInt("status");
            Status state = index >= 0 && index < states.length ? states[index] : Status.STOPPED;
            return new Diagnostics(tag.getFloat("rpm"), tag.getInt("generated"), tag.getInt("delivered"),
                    tag.getInt("stored"), tag.getInt("capacity"), state);
        }
    }

    private class ModEnergyStorage implements IEnergyStorage {

        private int energy;

        private final int capacity;
        private final int maxExtract;

        public ModEnergyStorage(int capacity, int maxExtract) {
            this.capacity = capacity;
            this.maxExtract = maxExtract;
        }

        public void addEnergyInternal(int amount) {
            this.energy = Math.min(capacity, this.energy + amount);
        }

        public void setEnergyDirectly(int amount) {
            this.energy = Math.max(0, Math.min(capacity, amount));
        }

        public void extractEnergyInternal(int amount) {
            this.energy = Math.max(0, this.energy - amount);
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {

            int extracted = Math.min(
                    this.energy,
                    Math.min(maxExtract, this.maxExtract)
            );

            if (!simulate && extracted > 0) {
                this.energy -= extracted;
                pulledSinceLastTick += extracted;
                setChanged();
            }

            return extracted;
        }

        @Override
        public int getEnergyStored() {
            return energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return capacity;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return false;
        }
    }
}
