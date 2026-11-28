package com.vlados63k.powergridoc.oc.component;

import com.vlados63k.powergridoc.PowerGridOC;
import com.vlados63k.powergridoc.powergrid.ConnectorLink;
import com.vlados63k.powergridoc.powergrid.VoltageSourceTracker;
import com.vlados63k.powergridoc.registry.ModDataComponents;
import li.cil.oc.api.Network;
import li.cil.oc.api.UnrecoverablePersistanceException;
import li.cil.oc.api.driver.DeviceInfo;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.EnvironmentHost;
import li.cil.oc.api.network.Visibility;
import li.cil.oc.api.prefab.AbstractManagedEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.MutableDataComponentHolder;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ElectricBehaviour;
import org.patryk3211.powergrid.electricity.sim.ElectricalNetwork;
import org.patryk3211.powergrid.electricity.sim.node.OwnedFloatingNode;
import org.patryk3211.powergrid.electricity.sim.node.ProvidedVoltageSourceCoupling;

import java.util.Map;

/**
 * Lua component exposed by the creative voltage source card.
 *
 * <p>The component injects an ideal voltage source (with a tiny internal
 * resistance, mirroring Power Grid's own creative voltage source) between the
 * two terminals of the device connector attached to the computer. The solver
 * then treats those terminals as a fixed voltage, i.e. the card drives the
 * connected grid through the connector.</p>
 */
public class CreativeVoltageSourceComponent extends AbstractManagedEnvironment implements DeviceInfo {
    public static final String COMPONENT_NAME = "powergrid_creative_voltage";

    /**
     * Same internal resistance Power Grid uses for its creative voltage source.
     */
    private static final float INTERNAL_RESISTANCE = 1.0e-4f;

    /**
     * OpenComputers' creative case uses {@code Tier.Five}, which is also the
     * value the case itself uses to decide whether it is creative.
     */
    private static final int CREATIVE_TIER = 4;

    private final EnvironmentHost host;

    private float outputVoltage = 0.0f;

    @Nullable
    private ProvidedVoltageSourceCoupling coupling;
    @Nullable
    private OwnedFloatingNode positiveNode;
    @Nullable
    private OwnedFloatingNode negativeNode;

    public CreativeVoltageSourceComponent(EnvironmentHost host) {
        this.host = host;
        setNode(Network.newNode(this, Visibility.Network).withComponent(COMPONENT_NAME).create());
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void update() {
        Level level = host.getEnvironmentLevel();
        if (level == null || level.isClientSide) {
            return;
        }
        long now = serverTick(level);
        VoltageSourceTracker.heartbeat(this, now);
        refresh(level);
    }

    private static long serverTick(Level level) {
        MinecraftServer server = level.getServer();
        return server != null ? server.getTickCount() : 0L;
    }

    private BlockPos hostPos() {
        return BlockPos.containing(host.xPosition(), host.yPosition(), host.zPosition());
    }

    /**
     * Makes sure the injected voltage source sits in the connector's current
     * network and carries the configured voltage. Safe to call every tick.
     */
    private void refresh(Level level) {
        ConnectorLink.Connected connected = ConnectorLink.find(level, hostPos());
        if (connected == null) {
            detach();
            return;
        }
        ElectricBehaviour behaviour = connected.connector().getElectricBehaviour();
        if (behaviour == null || !behaviour.hasTerminal(0) || !behaviour.hasTerminal(1)) {
            detach();
            return;
        }
        OwnedFloatingNode positive = behaviour.getTerminal(0);
        OwnedFloatingNode negative = behaviour.getTerminal(1);
        if (positive == null || negative == null) {
            detach();
            return;
        }
        ElectricalNetwork network = positive.getNetwork();
        if (network == null) {
            detach();
            return;
        }

        if (coupling == null || positiveNode != positive || negativeNode != negative || coupling.getNetwork() != network) {
            detach();
            coupling = new ProvidedVoltageSourceCoupling(positive, negative, INTERNAL_RESISTANCE);
            positiveNode = positive;
            negativeNode = negative;
            network.addNode(coupling);
        }
        coupling.setVoltage(outputVoltage);
    }

    /**
     * Removes the injected source (if any) from the electrical network.
     */
    public void detach() {
        if (coupling != null) {
            try {
                ElectricalNetwork network = coupling.getNetwork();
                if (network != null) {
                    network.removeNode(coupling);
                }
            } catch (RuntimeException exception) {
                PowerGridOC.LOGGER.debug("Failed to remove creative voltage source from electrical network", exception);
            }
            coupling = null;
        }
        positiveNode = null;
        negativeNode = null;
    }

    private void applyVoltage() {
        Level level = host.getEnvironmentLevel();
        if (level != null && !level.isClientSide) {
            VoltageSourceTracker.heartbeat(this, serverTick(level));
            refresh(level);
        }
        host.markChanged();
    }

    @Callback(value = "setVoltage", doc = "Sets the voltage (V) applied to the grid through the attached device connector.")
    public Object[] setVoltage(Context context, Arguments arguments) {
        double value = arguments.checkDouble(0);
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("voltage must be a finite number");
        }
        outputVoltage = (float) value;
        applyVoltage();
        return new Object[]{(double) outputVoltage};
    }

    @Callback(value = "getVoltage", doc = "Returns the voltage (V) this card is configured to apply.")
    public Object[] getVoltage(Context context, Arguments arguments) {
        return new Object[]{(double) outputVoltage};
    }

    @Callback(value = "getActualVoltage", doc = "Returns the voltage (V) currently measured across the attached device connector's terminals.")
    public Object[] getActualVoltage(Context context, Arguments arguments) {
        Level level = host.getEnvironmentLevel();
        if (level == null) {
            return new Object[]{0.0};
        }
        ConnectorLink.Connected connected = ConnectorLink.find(level, hostPos());
        if (connected == null) {
            return new Object[]{0.0};
        }
        return new Object[]{ConnectorLink.measureVoltage(connected.connector())};
    }

    @Callback(value = "isConnected", doc = "Returns true if a Create: Power Grid device connector is attached to this computer.")
    public Object[] isConnected(Context context, Arguments arguments) {
        Level level = host.getEnvironmentLevel();
        return new Object[]{level != null && ConnectorLink.find(level, hostPos()) != null};
    }

    @Override
    public void loadData(DataComponentHolder holder) throws UnrecoverablePersistanceException {
        super.loadData(holder);
        Float stored = holder.get(ModDataComponents.OUTPUT_VOLTAGE.get());
        if (stored != null && Float.isFinite(stored)) {
            outputVoltage = stored;
        }
    }

    @Override
    public void saveData(MutableDataComponentHolder holder) {
        super.saveData(holder);
        holder.set(ModDataComponents.OUTPUT_VOLTAGE.get(), outputVoltage);
    }

    @Override
    public Map<String, String> getDeviceInfo() {
        return Map.of(
                DeviceInfo.DeviceAttribute.Description, "Create: Power Grid creative voltage source",
                DeviceInfo.DeviceAttribute.Vendor, "VladOS63K",
                DeviceInfo.DeviceAttribute.Product, "Creative Voltage Source Card");
    }
}