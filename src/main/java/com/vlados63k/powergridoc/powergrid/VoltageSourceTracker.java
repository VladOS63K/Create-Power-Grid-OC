package com.vlados63k.powergridoc.powergrid;

import com.vlados63k.powergridoc.oc.component.CreativeVoltageSourceComponent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Keeps track of live creative voltage source cards.
 *
 * <p>Every updating component sends a heartbeat. When a card is pulled out of a
 * computer (or the computer is broken) its component stops updating; the sweep
 * below then removes the injected voltage source from the electrical network so
 * no phantom source is left behind.</p>
 */
public final class VoltageSourceTracker {
    private static final int HEARTBEAT_TIMEOUT_TICKS = 3;
    private static final Map<CreativeVoltageSourceComponent, Long> ACTIVE = new HashMap<>();

    public static void heartbeat(CreativeVoltageSourceComponent component, long serverTick) {
        ACTIVE.put(component, serverTick);
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        long now = event.getServer().getTickCount();
        Iterator<Map.Entry<CreativeVoltageSourceComponent, Long>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<CreativeVoltageSourceComponent, Long> entry = iterator.next();
            if (now - entry.getValue() > HEARTBEAT_TIMEOUT_TICKS) {
                entry.getKey().detach();
                iterator.remove();
            }
        }
    }

    private VoltageSourceTracker() {
    }
}