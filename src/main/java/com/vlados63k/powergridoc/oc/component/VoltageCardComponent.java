package com.vlados63k.powergridoc.oc.component;

import com.vlados63k.powergridoc.powergrid.ConnectorLink;
import li.cil.oc.api.Network;
import li.cil.oc.api.driver.DeviceInfo;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.EnvironmentHost;
import li.cil.oc.api.network.Visibility;
import li.cil.oc.api.prefab.AbstractManagedEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Lua component exposed by the voltage card.
 *
 * <p>Values are read lazily on each call, so no per-tick work is required: the
 * electrical network is already simulated by Create: Power Grid.</p>
 */
public class VoltageCardComponent extends AbstractManagedEnvironment implements DeviceInfo {
    public static final String COMPONENT_NAME = "powergrid_voltage";

    private final EnvironmentHost host;

    public VoltageCardComponent(EnvironmentHost host) {
        this.host = host;
        setNode(Network.newNode(this, Visibility.Network).withComponent(COMPONENT_NAME).create());
    }

    private BlockPos hostPos() {
        return BlockPos.containing(host.xPosition(), host.yPosition(), host.zPosition());
    }

    @Nullable
    private ConnectorLink.Connected findConnector() {
        Level level = host.getEnvironmentLevel();
        if (level == null) {
            return null;
        }
        return ConnectorLink.find(level, hostPos());
    }

    @Callback(value = "getVoltage", doc = "Returns the voltage (V) measured across the device connector attached to this computer. Returns 0 when no connector is attached.")
    public Object[] getVoltage(Context context, Arguments arguments) {
        ConnectorLink.Connected connected = findConnector();
        if (connected == null) {
            return new Object[]{0.0};
        }
        return new Object[]{ConnectorLink.measureVoltage(connected.connector())};
    }

    @Callback(value = "isConnected", doc = "Returns true if a Create: Power Grid device connector is attached to this computer.")
    public Object[] isConnected(Context context, Arguments arguments) {
        return new Object[]{findConnector() != null};
    }

    @Callback(value = "getSide", doc = "Returns the side of the computer the device connector is attached to, or nil if there is none.")
    public Object[] getSide(Context context, Arguments arguments) {
        ConnectorLink.Connected connected = findConnector();
        if (connected == null) {
            return new Object[]{null};
        }
        Direction side = connected.side();
        return new Object[]{side.getSerializedName()};
    }

    @Override
    public Map<String, String> getDeviceInfo() {
        return Map.of(
                DeviceInfo.DeviceAttribute.Description, "Create: Power Grid voltage sensor",
                DeviceInfo.DeviceAttribute.Vendor, "VladOS63K",
                DeviceInfo.DeviceAttribute.Product, "Voltage Card");
    }
}