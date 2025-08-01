package team.luxinfine.longrfsupport.api;

public interface ILEnergyStorage {
    long receiveLEnergy(long amount, boolean simulate);

    long extractLEnergy(long amount, boolean simulate);

    long getLEnergyStored();

    long getMaxLEnergyStored();
}
