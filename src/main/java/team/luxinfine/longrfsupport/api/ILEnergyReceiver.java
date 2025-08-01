package team.luxinfine.longrfsupport.api;

import net.minecraftforge.common.util.ForgeDirection;

public interface ILEnergyReceiver {
    long receiveLEnergy(ForgeDirection side, long amount, boolean simulate);

    long getLEnergyStored(ForgeDirection side);

    long getMaxLEnergyStored(ForgeDirection side);
}
