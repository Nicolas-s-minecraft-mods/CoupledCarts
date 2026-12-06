# Coupled Carts

<img src="docs/coupledcarts_logo.png" alt="Logo of Coupled Carts" width="128">

NeoForge mod: trains of minecarts with chain links, locomotives and storage minecarts.

[![Build](https://img.shields.io/github/actions/workflow/status/Nicolas-s-minecraft-mods/CoupledCarts/build.yml?branch=develop&label=build)](https://github.com/Nicolas-s-minecraft-mods/CoupledCarts/actions/workflows/build.yml)
[![CurseForge](https://img.shields.io/curseforge/dt/1825643?logo=curseforge&label=curseforge)](https://www.curseforge.com/projects/1825643)
![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1-E68C37)
[![License: MIT](https://img.shields.io/github/license/Nicolas-s-minecraft-mods/CoupledCarts)](LICENSE)

## State

The player links minecarts with a chain to make a train:

- **Chain links**: a chain links two minecarts. The train moves as one unit, and the minecarts do not push each other. A player can ride a minecart of the train.
- **Furnace locomotive** and **heavy locomotive**: they pull the train with a fuel. Each locomotive gets its top speed with all the train lengths and loads. The heavy locomotive accelerates more, is faster and burns blocks of coal. The action bar shows the fuel.
- **Speed tiers**: tier 1 is the vanilla furnace minecart, tier 2 the furnace locomotive and tier 3 the heavy locomotive. They are different only in their acceleration and their top speed. The configuration gives these values. The defaults are in blocks per tick. Tier 1 accelerates by 0.01 each tick to 0.2. Tier 2 accelerates by 0.02 to 0.4. Tier 3 accelerates by 0.04 to 0.6.
- **Stop**: a right click with an empty hand stops a vanilla furnace minecart or a locomotive at the destination, with or without sneak. The fuel does not burn. The same action, or fuel, starts it again.
- **Storage minecarts**: the double chest minecart (54 slots), the shulker box minecart (keeps its items when it breaks) and the ender chest minecart.
- **Copper powered rail**: a powered rail with a lower push and a lower top speed. Two recipes: 6 rails from copper ingots, or 1 rail and 1 copper ingot.
- **Speed**: a train slows down before a curve or a slope, so that it does not leave the rails.
- **Chunk loading** (option, off by default): a locomotive that moves loads the chunks of its train and the chunks in front of it. It burns more fuel.

The mod needs no other mod. The rules and the configuration are in [docs/design.md](docs/design.md).

## Right click on a minecart

The same rules apply to all the minecarts. The "traction" minecarts are the vanilla furnace minecart, the furnace locomotive and the heavy locomotive.

| Item in the hand | Traction minecart | Other minecart |
| --- | --- | --- |
| Chain | Link: first minecart, then second minecart | Link |
| Shears | Remove a link | Remove a link |
| Fuel of the minecart | Add fuel and start | Vanilla action |
| Empty hand | Stop or start, with or without sneak | Vanilla action: ride, open |
| Empty hand and sneak | Stop or start | Remove a link |
| Other item | Vanilla action | Vanilla action |

- Shears, or an empty hand and sneak, on a minecart with no link give the vanilla action.
- A player who rides a minecart can also stop or start a traction minecart with an empty hand.
- Sneak while the player rides a minecart dismounts the player. It does not stop the train.

## Saved worlds

A saved world with the ids `railhold:*` or `folkhold_balance:*` opens with Coupled Carts and keeps its trains, its locomotives, its storage minecarts and its recipe book. When the `serverconfig` folder of a world has no file `coupledcarts-server.toml`, the mod copies the file `railhold-server.toml` to this name. The details are in [docs/design.md](docs/design.md#saved-worlds).

## Contribute

Read [CONTRIBUTING.md](CONTRIBUTING.md) for the workflow, the build, the tests and the versions.

## License

[MIT](LICENSE)
