# Create Power Grid (OC integration)

An addon for **Create: Power Grid** and **OpenComputers: Rebooted** on NeoForge 1.21.1.

Mod id: `powergridoc`

It adds two OpenComputers cards that talk to a Power Grid **Device Connector**
mounted on the computer case.

## How it works

Power Grid's device connector attaches to a block that exposes a Forge Energy
storage that is willing to receive energy. This mod exposes a receive-only,
zero-capacity FE facade on OpenComputers computer cases, so a device connector
can be placed against a computer (exactly like against any other FE machine).
The connector then becomes the physical interface between the computer and the
electrical grid.

## Voltage Card

Craftable card. The computer sees a Lua component named `powergrid_voltage`:

```lua
local component = require("component")
local card = component.powergrid_voltage

print(card.isConnected())   -- true when a device connector is attached
print(card.getSide())       -- "north", "up", ... or nil
print(card.getVoltage())    -- voltage (V) across the connector terminals
```

The measurement is read directly from the connector's electric terminals, so it
reflects the live simulated grid voltage (including when the connector is
bridging into another machine).

## Creative Voltage Source Card

Creative-only card. It injects an ideal voltage source (with the same tiny
internal resistance Power Grid uses for its own creative voltage source)
between the connector's terminals, turning the connector into a computer
controlled voltage source for the connected grid.

The computer sees a Lua component named `powergrid_creative_voltage`:

```lua
local component = require("component")
local source = component.powergrid_creative_voltage

source.setVoltage(120)        -- apply 120 V through the device connector
print(source.getVoltage())    -- configured voltage
print(source.getActualVoltage()) -- currently measured voltage
```

The card **can only be installed in a creative computer case** (OpenComputers
tier 5 / `Tier.Five`). Insertion into normal cases is blocked.

## Requirements

- Minecraft 1.21.1 / NeoForge 21.1+
- Create 6.0.9 – 6.0.x
- Create: Power Grid 0.6.0+
- OpenComputers: Rebooted 1.9.x (release or dev builds such as `1.9.4-dev.426`)

## Building

```bash
./gradlew build
```

The resulting jar is written to `build/libs/`.

## License

MIT