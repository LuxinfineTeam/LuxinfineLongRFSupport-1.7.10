package team.luxinfine.longrfsupport.api;

import net.minecraftforge.common.util.ForgeDirection;

public interface ILEnergyProvider {
    long extractLEnergy(ForgeDirection side, long amount, boolean simulate);

    long getLEnergyStored(ForgeDirection side);

    long getMaxLEnergyStored(ForgeDirection side);
}
