package electrolyte.greate.content.kinetics.fan;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.infrastructure.config.AllConfigs;
import electrolyte.greate.content.kinetics.fan.processing.GreateFanProcessingTypes;
import electrolyte.greate.content.kinetics.fan.processing.GreateFanProcessingTypes.TieredHauntingType;
import electrolyte.greate.content.kinetics.fan.processing.GreateFanProcessingTypes.TieredSplashingType;
import electrolyte.greate.infrastructure.config.GreateConfigs;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class TieredFanProcessing {

    public static boolean canProcess(ItemEntity entity, FanProcessingType type, TieredEncasedFanBlockEntity fan) {
        return canProcess(entity.getItem(), entity.level(), type, fan);
    }

    private static boolean canProcess(ItemStack stack, Level level, FanProcessingType type, TieredEncasedFanBlockEntity fan) {
        if (type instanceof TieredHauntingType haunting) {
            return haunting.canProcess(stack, level, fan.getTier());
        }
        if (type instanceof TieredSplashingType splashing) {
            return splashing.canProcess(stack, level, fan);
        }
        return type.canProcess(stack, level);
    }

    public static boolean applyProcessing(float speed, ItemEntity entity, FanProcessingType type, TieredEncasedFanBlockEntity fan) {
        if(decrementProcessingTime(speed, entity, type) != 0) return false;
        List<ItemStack> stacks;
        if(type instanceof TieredHauntingType th) {
            stacks = th.process(entity.getItem(), entity.level(), fan.getTier());
        } else if(type instanceof TieredSplashingType ts) {
            stacks = ts.process(entity.getItem(), entity.level(), fan);
        } else {
            stacks = type.process(entity.getItem(), entity.level());
        }
        if(stacks == null) return false;
        if(stacks.isEmpty()) {
            entity.discard();
            return false;
        }
        entity.setItem(stacks.getFirst());
        for (ItemStack additional : stacks.subList(1, stacks.size())) {
            ItemEntity entityIn = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), additional);
            entityIn.setDeltaMovement(entity.getDeltaMovement());
            entity.level().addFreshEntity(entityIn);
        }
        return true;
    }

    public static TransportedResult applyProcessing(float speed, TransportedItemStack transported, Level level, FanProcessingType type, TieredEncasedFanBlockEntity fan) {
        TransportedResult ignore = TransportedResult.doNothing();
        if(transported.processedBy != type) {
            transported.processedBy = type;
            transported.processingTime = getProcessingTime(transported.stack.getCount(), speed);
            if (!canProcess(transported.stack, level, type, fan)) {
                transported.processingTime = -1;
            }
            return ignore;
        }
        if (transported.processingTime < -1) {
            return ignore;
        }
        if (transported.processingTime == -1) {
            if (canProcess(transported.stack, level, type, fan)) {
                transported.processingTime = getProcessingTime(transported.stack.getCount(), speed);
            }
            return ignore;
        }
        if(transported.processingTime-- > 0) return ignore;

        List<ItemStack> stacks;
        if(type instanceof TieredHauntingType th) {
            stacks = th.process(transported.stack, level, fan.getTier());
        } else if(type instanceof TieredSplashingType ts) {
            stacks = ts.process(transported.stack, level, fan);
        } else {
            stacks = type.process(transported.stack, level);
        }
        if (stacks == null) {
            transported.processingTime = -1;
            return ignore;
        }

        List<TransportedItemStack> transportedItemStacks = new ArrayList<>();
        for(ItemStack additional : stacks) {
            TransportedItemStack newTransported = transported.getSimilar();
            newTransported.stack = additional.copy();
            newTransported.processingTime = -2;
            transportedItemStacks.add(newTransported);
        }
        return TransportedResult.convertTo(transportedItemStacks);
    }

    private static int decrementProcessingTime(float speed, ItemEntity entity, FanProcessingType type) {
        CompoundTag nbt = entity.getPersistentData();

        if (!nbt.contains("CreateData"))
            nbt.put("CreateData", new CompoundTag());
        CompoundTag createData = nbt.getCompound("CreateData");

        if (!createData.contains("Processing"))
            createData.put("Processing", new CompoundTag());
        CompoundTag processing = createData.getCompound("Processing");

        if (!processing.contains("Type") || (AllFanProcessingTypes.parseLegacy(processing.getString("Type")) != type && GreateFanProcessingTypes.parseLegacy(processing.getString("Type")) != type)) {
            ResourceLocation key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
            if(key == null) {
                throw new IllegalArgumentException("Could not get id for FanProcessingType " + type + "!");
            }
            processing.putString("Type", key.toString());
            int processingTime = getProcessingTime(entity.getItem().getCount(), speed);
            processing.putInt("Time", processingTime);
        }

        int remaining = processing.getInt("Time");
        if (remaining <= 0) {
            return -1;
        }
        int value = remaining - 1;
        processing.putInt("Time", value);
        return value;
    }

    private static int getProcessingTime(int entityCount, float speed) {
        int timeModifierForStackSize = ((entityCount - 1) / 16) + 1;
        int timeModifierForSpeed = (int) (Math.abs(speed) * GreateConfigs.server().kinetics.fanSpeedMultiplier.get());
        return Math.max(1, ((AllConfigs.server().kinetics.fanProcessingTime.get() - timeModifierForSpeed) * timeModifierForStackSize) + 1);
    }
}
