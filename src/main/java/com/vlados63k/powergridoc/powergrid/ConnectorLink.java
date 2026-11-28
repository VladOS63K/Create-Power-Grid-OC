package com.vlados63k.powergridoc.powergrid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ElectricBehaviour;
import org.patryk3211.powergrid.electricity.deviceconnector.DeviceConnectorBlockEntity;
import org.patryk3211.powergrid.electricity.sim.node.OwnedFloatingNode;

/**
 * Locates the Create: Power Grid device connector attached to a computer case
 * and reads values from its electric circuit.
 */
public final class ConnectorLink {
    /**
     * @param connector the device connector block entity
     * @param side      the side of the computer the connector sits on
     */
    public record Connected(DeviceConnectorBlockEntity connector, Direction side) {
    }

    /**
     * Finds the device connector attached to {@code computerPos}. A connector is
     * considered attached when its {@code FACING} property points back at the
     * computer.
     */
    @Nullable
    public static Connected find(Level level, BlockPos computerPos) {
        for (Direction side : Direction.values()) {
            BlockPos connectorPos = computerPos.relative(side);
            if (!level.hasChunkAt(connectorPos)) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(connectorPos);
            if (!(blockEntity instanceof DeviceConnectorBlockEntity connector)) {
                continue;
            }
            BlockState state = connector.getBlockState();
            if (!state.hasProperty(BlockStateProperties.FACING)) {
                continue;
            }
            if (state.getValue(BlockStateProperties.FACING) != side.getOpposite()) {
                continue;
            }
            return new Connected(connector, side);
        }
        return null;
    }

    /**
     * Returns the potential difference (in volts) between the connector's two
     * terminals. Terminal 0 is the positive terminal for all Power Grid blocks.
     */
    public static double measureVoltage(@Nullable DeviceConnectorBlockEntity connector) {
        if (connector == null) {
            return 0.0;
        }
        return measureVoltage(connector.getElectricBehaviour());
    }

    public static double measureVoltage(@Nullable ElectricBehaviour behaviour) {
        if (behaviour == null || !behaviour.hasTerminal(0) || !behaviour.hasTerminal(1)) {
            return 0.0;
        }
        OwnedFloatingNode positive = behaviour.getTerminal(0);
        OwnedFloatingNode negative = behaviour.getTerminal(1);
        if (positive == null || negative == null) {
            return 0.0;
        }
        // Terminal 0 is positive by convention, but a connector can be wired in
        // reverse; report the magnitude the way Power Grid's gauges do.
        return Math.abs(positive.getVoltage() - negative.getVoltage());
    }

    private ConnectorLink() {
    }
}