# RedstoneTweaks

**RedstoneTweaks** isolates Carpet Mod, Carpet Extra, Carpet TIS Addition, and Carpet AMS redstone, piston, TNT, block-update, and micro-timing mechanics into a single focused module for Minecraft `26.4.1` / NeoForge `26.4.1.5-beta` on top of **RollingGate `1.2.0`** and **AnvilLib `2.0.1`**.

**RedstoneTweaks** 将 Carpet / Extra / TIS / AMS 的红石、活塞、TNT、方块更新与微时序机制独立集中到 Minecraft `26.4.1` / NeoForge `26.4.1.5-beta` 模块中，基于 **RollingGate `1.2.0`** 与 **AnvilLib `2.0.1`** 构建。

## Rules (`/rg category redstone_tweaks`) — 34 Rules

- **Piston & Movement**: `pushLimit`, `railPowerLimit`, `quasiConnectivity`, `movableBlockEntities`, `movableAmethyst`, `chainStone`, `rotatorBlock`, `pistonRedirectsRedstone`, `doubleRetraction`, `customMovableBlock`
- **Redstone Components**: `variableWoodDelays`, `repeaterHalfDelay`, `repeaterPriorityFix`, `comparatorReadsClock`, `comparatorBetterItemFrames`, `observerNoDetection`, `redstoneDustRandomUpdateOrder`, `sculkSensorRange`
- **Block Updates**: `fillUpdates`, `interactionUpdates`, `totallyNoBlockUpdate`, `yeetUpdateSuppressionCrash`, `maxChainUpdateDepth`, `structureBlockLimit`, `liquidDamageDisabled`
- **TNT & Explosions**: `tntDoNotUpdate`, `tntRandomRange`, `tntPrimerMomentumRemoved`, `tntFuseDuration`, `optimizedTNT`, `mergeTNT`, `tooledTNT`, `explosionNoBlockDamage`
- **MicroTiming**: `microTiming` (Wool + End Rod marker)

## Commands / 命令

- `/customMovableBlock add|remove|list`
- `/microtiming on|off|radius <blocks>`

## License

LGPL-3.0 — see [LICENSE](LICENSE).
