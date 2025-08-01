package team.luxinfine.longrfsupport.api;

import net.minecraft.item.ItemStack;

public interface ILEnergyContainerItem {
    long receiveLEnergy(ItemStack var1, long amount, boolean simulate);

    long extractLEnergy(ItemStack var1, long amount, boolean simulate);

    long getLEnergyStored(ItemStack var1);

    long getMaxLEnergyStored(ItemStack var1);
}
