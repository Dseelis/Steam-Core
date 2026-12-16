package electrolyte.greate.content.kinetics.simpleRelays;

import electrolyte.greate.GreateValues;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;

public interface ITieredBlock {

    int getTier();

    void setTier(int tier);

    static float maxSpeedForTier(int tier) {
        if (tier < 0 || tier >= GreateValues.TM.length) {
            return Float.POSITIVE_INFINITY;
        }
        return GreateValues.TM[tier].getProperty(GreatePropertyKeys.KINETIC).getMaxSpeed();
    }

    default float getMaxSpeed() {
        return maxSpeedForTier(getTier());
    }
}
