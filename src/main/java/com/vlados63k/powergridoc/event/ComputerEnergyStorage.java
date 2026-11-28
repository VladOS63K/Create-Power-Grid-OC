package com.vlados63k.powergridoc.event;

import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Receive-only, zero-capacity FE facade exposed by OpenComputers computer cases.
 *
 * <p>Create: Power Grid's device connector only attaches to blocks that expose
 * an FE storage willing to receive energy. Accepting nothing means the connector
 * stays nearly idle (its internal resistance rises to the maximum once its
 * buffer is full), so attaching one to a computer for measurement barely loads
 * the grid, and the computer never actually gains FE energy.</p>
 */
public final class ComputerEnergyStorage implements IEnergyStorage {
    public static final ComputerEnergyStorage INSTANCE = new ComputerEnergyStorage();

    private ComputerEnergyStorage() {
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return 0;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return 0;
    }

    @Override
    public int getMaxEnergyStored() {
        return 0;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}